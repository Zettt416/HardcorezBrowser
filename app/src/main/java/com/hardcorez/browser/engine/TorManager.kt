package com.hardcorez.browser.engine

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import org.torproject.jni.TorService
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

enum class TorState {
    OFF,
    STARTING,
    CONNECTED,
    ERROR,
}

data class TorStatus(
    val state: TorState = TorState.OFF,
    val bootstrapProgress: Int = 0,
    val socksPort: Int = -1,
    val errorMessage: String? = null,
)

/**
 * Helper murni (JVM-testable) untuk mem-parsing output Tor control port.
 */
object TorBootstrapParser {
    private val progressRegex = Regex("""PROGRESS=(\d+)""")
    private val portRegex = Regex(""":(\d+)""")

    fun parseProgress(bootstrapPhase: String?): Int? {
        if (bootstrapPhase.isNullOrBlank()) return null
        val raw = progressRegex.find(bootstrapPhase)?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: return null
        return raw.coerceIn(0, 100)
    }

    fun parseSocksPort(listenerInfo: String?): Int? {
        if (listenerInfo.isNullOrBlank()) return null
        val firstEntry = listenerInfo.trim().split(Regex("""\s+""")).firstOrNull()?.trim('"', ' ')
            ?: return null
        val rawPort = portRegex.findAll(firstEntry).lastOrNull()?.groupValues?.getOrNull(1)
            ?.toIntOrNull()
            ?: return null
        return rawPort.takeIf { it in 1..65535 }
    }
}

/**
 * Mengelola siklus hidup TorService bawaan secara aman di luar Main Thread.
 */
class TorManager(
    context: Context,
    private val onStatusChanged: (TorStatus) -> Unit,
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "HardcorezTorWorker").apply { isDaemon = true }
    }

    @Volatile
    private var torService: TorService? = null

    @Volatile
    private var currentStatus = TorStatus()

    @Volatile
    private var sessionToken = 0L

    private var isBound = false
    private var isReceiverRegistered = false
    private var pollFuture: ScheduledFuture<*>? = null
    private var timeoutFuture: ScheduledFuture<*>? = null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val token = sessionToken
            torService = (binder as? TorService.LocalBinder)?.service
            Log.i(TAG, "Bound to TorService")
            if (currentStatus.state == TorState.STARTING) {
                executor.execute { pollTorStateOnce(token) }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            val token = sessionToken
            torService = null
            if (currentStatus.state == TorState.STARTING || currentStatus.state == TorState.CONNECTED) {
                cancelTimers()
                emitStatusIfCurrent(
                    token,
                    TorStatus(
                        state = TorState.ERROR,
                        errorMessage = "Tor service disconnected",
                    )
                )
            }
        }
    }

    private val statusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val token = sessionToken
            when (intent?.action) {
                TorService.ACTION_STATUS -> {
                    val stateExtra = intent.getStringExtra(TorService.EXTRA_STATUS)
                    Log.i(TAG, "Tor status broadcast: $stateExtra")
                    when (stateExtra) {
                        TorService.STATUS_ON -> {
                            executor.execute { resolveConnectedPortAndEmit(token) }
                        }
                        TorService.STATUS_STARTING -> {
                            if (currentStatus.state == TorState.STARTING) {
                                executor.execute { pollTorStateOnce(token) }
                            }
                        }
                        TorService.STATUS_OFF -> {
                            if (currentStatus.state == TorState.STARTING || currentStatus.state == TorState.CONNECTED) {
                                cancelTimers()
                                emitStatusIfCurrent(
                                    token,
                                    TorStatus(
                                        state = TorState.ERROR,
                                        errorMessage = "Tor stopped unexpectedly",
                                    )
                                )
                            }
                        }
                    }
                }
                TorService.ACTION_ERROR -> {
                    val msg = intent.getStringExtra(Intent.EXTRA_TEXT) ?: "Tor failed to start"
                    Log.w(TAG, "Tor error broadcast: $msg")
                    if (currentStatus.state != TorState.OFF) {
                        cancelTimers()
                        emitStatusIfCurrent(token, TorStatus(state = TorState.ERROR, errorMessage = msg))
                    }
                }
            }
        }
    }

    fun start() {
        if (currentStatus.state == TorState.STARTING || currentStatus.state == TorState.CONNECTED) {
            return
        }
        val token = ++sessionToken
        cancelTimers()
        emitStatusIfCurrent(token, TorStatus(state = TorState.STARTING, bootstrapProgress = 0))

        registerReceiverIfNeeded()
        if (!isBound) {
            val intent = Intent(appContext, TorService::class.java)
            try {
                isBound = appContext.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
            } catch (err: Exception) {
                Log.e(TAG, "Failed to bind TorService", err)
                isBound = false
            }
            if (!isBound) {
                unregisterReceiverIfNeeded()
                emitStatusIfCurrent(
                    token,
                    TorStatus(
                        state = TorState.ERROR,
                        errorMessage = "Unable to bind Tor service",
                    )
                )
                return
            }
        }

        pollFuture = executor.scheduleWithFixedDelay(
            { pollTorStateOnce(token) },
            POLL_INTERVAL_MS,
            POLL_INTERVAL_MS,
            TimeUnit.MILLISECONDS,
        )
        timeoutFuture = executor.schedule(
            {
                if (token == sessionToken && currentStatus.state == TorState.STARTING) {
                    Log.w(TAG, "Tor bootstrap timed out after ${BOOTSTRAP_TIMEOUT_SEC}s")
                    cancelPollOnly()
                    emitStatusIfCurrent(
                        token,
                        TorStatus(
                            state = TorState.ERROR,
                            bootstrapProgress = currentStatus.bootstrapProgress,
                            errorMessage = "Tor connection timed out",
                        )
                    )
                }
            },
            BOOTSTRAP_TIMEOUT_SEC,
            TimeUnit.SECONDS,
        )
    }

    fun requestNewIdentity(onResult: (Boolean) -> Unit) {
        if (executor.isShutdown) {
            mainHandler.post { onResult(false) }
            return
        }
        executor.execute {
            val ok = try {
                val conn = torService?.torControlConnection
                if (conn != null) {
                    conn.signal("NEWNYM")
                    true
                } else {
                    false
                }
            } catch (err: Exception) {
                Log.w(TAG, "NEWNYM signal failed", err)
                false
            }
            mainHandler.post { onResult(ok) }
        }
    }

    fun stop() {
        val token = ++sessionToken
        cancelTimers()
        unregisterReceiverIfNeeded()
        if (isBound) {
            try {
                appContext.unbindService(serviceConnection)
            } catch (err: IllegalArgumentException) {
                Log.w(TAG, "Service was not bound", err)
            }
            isBound = false
        }
        torService = null
        emitStatusIfCurrent(token, TorStatus(state = TorState.OFF))
    }

    fun release() {
        stop()
        executor.shutdownNow()
    }

    private fun pollTorStateOnce(token: Long) {
        if (token != sessionToken || currentStatus.state != TorState.STARTING) return
        val service = torService ?: return
        val phase = try {
            service.getInfo("status/bootstrap-phase")
        } catch (err: Exception) {
            Log.w(TAG, "Bootstrap poll error", err)
            null
        }
        if (token != sessionToken || currentStatus.state != TorState.STARTING) return
        val progress = TorBootstrapParser.parseProgress(phase)
        if (progress != null) {
            if (progress >= 100) {
                resolveConnectedPortAndEmit(token)
                return
            }
            if (progress > currentStatus.bootstrapProgress) {
                emitStatusIfCurrent(
                    token,
                    TorStatus(
                        state = TorState.STARTING,
                        bootstrapProgress = progress,
                    )
                )
            }
        }
    }

    private fun resolveConnectedPortAndEmit(token: Long) {
        if (token != sessionToken || currentStatus.state == TorState.OFF) return
        val service = torService ?: return
        val directPort = runCatching { service.socksPort }.getOrDefault(-1)
        val port = if (directPort in 1..65535) {
            directPort
        } else {
            val listenerInfo = runCatching { service.getInfo("net/listeners/socks") }.getOrNull()
            TorBootstrapParser.parseSocksPort(listenerInfo) ?: -1
        }
        if (token != sessionToken || currentStatus.state == TorState.OFF) return
        if (port in 1..65535) {
            Log.i(TAG, "Tor connected on SOCKS5 127.0.0.1:$port")
            cancelTimers()
            emitStatusIfCurrent(
                token,
                TorStatus(
                    state = TorState.CONNECTED,
                    bootstrapProgress = 100,
                    socksPort = port,
                )
            )
        }
    }

    // tor-android mengirim broadcast status lewat LocalBroadcastManager (lokal dalam proses app).
    @Suppress("DEPRECATION")
    private fun registerReceiverIfNeeded() {
        if (isReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(TorService.ACTION_STATUS)
            addAction(TorService.ACTION_ERROR)
        }
        LocalBroadcastManager.getInstance(appContext).registerReceiver(statusReceiver, filter)
        isReceiverRegistered = true
    }

    @Suppress("DEPRECATION")
    private fun unregisterReceiverIfNeeded() {
        if (!isReceiverRegistered) return
        try {
            LocalBroadcastManager.getInstance(appContext).unregisterReceiver(statusReceiver)
        } catch (_: Exception) {
            // Ignore duplicate unregister.
        }
        isReceiverRegistered = false
    }

    private fun cancelPollOnly() {
        pollFuture?.cancel(false)
        pollFuture = null
    }

    private fun cancelTimers() {
        pollFuture?.cancel(false)
        pollFuture = null
        timeoutFuture?.cancel(false)
        timeoutFuture = null
    }

    private fun emitStatusIfCurrent(token: Long, next: TorStatus) {
        if (token != sessionToken) return
        currentStatus = next
        mainHandler.post {
            if (token == sessionToken) {
                onStatusChanged(next)
            }
        }
    }

    private companion object {
        const val TAG = "HardcorezTor"
        const val POLL_INTERVAL_MS = 500L
        const val BOOTSTRAP_TIMEOUT_SEC = 45L
    }
}
