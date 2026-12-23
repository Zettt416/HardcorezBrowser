package com.hardcorez.browser.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.hardcorez.browser.browser.DohProvider
import com.hardcorez.browser.browser.ThemePreference
import org.json.JSONObject
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.ExperimentalGeckoViewApi
import org.mozilla.geckoview.GeckoPreferenceController
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebExtensionController

enum class UBlockStatus {
    INSTALLING,
    ACTIVE,
    FAILED,
}

enum class TorProxyMode(val wireValue: String) {
    DIRECT("direct"),
    BLOCK("block"),
    SOCKS("socks"),
}

data class TorProxyConfig(
    val mode: TorProxyMode,
    val host: String = "127.0.0.1",
    val port: Int = 0,
) {
    val effectiveMode: TorProxyMode
        get() = if (mode == TorProxyMode.SOCKS && port !in 1..65535) {
            TorProxyMode.BLOCK
        } else {
            mode
        }

    val effectivePort: Int
        get() = if (effectiveMode == TorProxyMode.SOCKS) port else 0

    fun toJson(): JSONObject = JSONObject()
        .put("mode", effectiveMode.wireValue)
        .put("host", host.ifBlank { "127.0.0.1" })
        .put("port", effectivePort)
}

/**
 * Jembatan pesan native ke WebExtension tor_proxy agar mode Tor selalu fail-closed.
 */
class TorProxyBridge {
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var latestConfig = TorProxyConfig(TorProxyMode.DIRECT)

    @Volatile
    private var activePort: WebExtension.Port? = null

    @Volatile
    var isReady: Boolean = false
        private set

    fun updateConfig(config: TorProxyConfig) {
        latestConfig = config
        val port = activePort ?: return
        mainHandler.post {
            runCatching { port.postMessage(config.toJson()) }
        }
    }

    fun resetAndDetach() {
        val direct = TorProxyConfig(TorProxyMode.DIRECT)
        latestConfig = direct
        val port = activePort
        activePort = null
        isReady = false
        mainHandler.removeCallbacksAndMessages(null)
        if (port != null) {
            val sendAndDisconnect = {
                runCatching { port.postMessage(direct.toJson()) }
                runCatching { port.disconnect() }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                sendAndDisconnect()
            } else {
                mainHandler.post { sendAndDisconnect() }
            }
        }
    }

    fun attach(
        extension: WebExtension,
        onReadyChanged: (Boolean) -> Unit,
    ) {
        extension.setMessageDelegate(
            object : WebExtension.MessageDelegate {
                override fun onConnect(port: WebExtension.Port) {
                    activePort = port
                    isReady = true
                    port.setDelegate(object : WebExtension.PortDelegate {
                        override fun onPortMessage(message: Any, port: WebExtension.Port) {
                            Log.d(TAG, "Tor proxy ack: $message")
                        }

                        override fun onDisconnect(port: WebExtension.Port) {
                            if (activePort === port) {
                                activePort = null
                                isReady = false
                                mainHandler.post { onReadyChanged(false) }
                            }
                        }
                    })
                    mainHandler.post {
                        onReadyChanged(true)
                        runCatching { port.postMessage(latestConfig.toJson()) }
                    }
                }
            },
            NATIVE_APP_NAME,
        )
    }

    companion object {
        const val NATIVE_APP_NAME = "hardcorezTorProxy"
        private const val TAG = "HardcorezEngine"
    }
}

/**
 * Mengelola satu instance GeckoRuntime per proses serta konfigurasi privasi/keamanan.
 */
object GeckoEngine {
    private const val TAG = "HardcorezEngine"
    private const val UBLOCK_ORIGIN_ID = "uBlock0@raymondhill.net"
    private const val UBLOCK_ORIGIN_XPI_URL =
        "https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi"
    private const val TOR_PROXY_EXT_ID = "tor-proxy@hardcorez.browser"
    private const val TOR_PROXY_EXT_URI = "resource://android/assets/extensions/tor_proxy/"

    @Volatile
    private var runtime: GeckoRuntime? = null

    fun getRuntime(context: Context): GeckoRuntime {
        return runtime ?: synchronized(this) {
            runtime ?: createRuntime(context.applicationContext).also { runtime = it }
        }
    }

    private fun createRuntime(appContext: Context): GeckoRuntime {
        val blocking = ContentBlocking.Settings.Builder()
            .antiTracking(
                ContentBlocking.AntiTracking.DEFAULT or
                    ContentBlocking.AntiTracking.CRYPTOMINING
            )
            .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS)
            .cookieBehaviorPrivateMode(ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS)
            .safeBrowsing(ContentBlocking.SafeBrowsing.DEFAULT)
            .enhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.DEFAULT)
            .strictSocialTrackingProtection(false)
            .build()

        val settings = GeckoRuntimeSettings.Builder()
            .contentBlocking(blocking)
            .allowInsecureConnections(GeckoRuntimeSettings.HTTPS_ONLY)
            .extensionsProcessEnabled(true)
            .build()

        return GeckoRuntime.create(appContext, settings)
    }

    fun ensureUBlockOriginInstalled(
        runtime: GeckoRuntime,
        onStatus: (UBlockStatus) -> Unit,
    ) {
        val mainHandler = Handler(Looper.getMainLooper())
        val controller = runtime.webExtensionController

        controller.setPromptDelegate(object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>,
                dataCollectionPermissions: Array<out String>,
            ): GeckoResult<WebExtension.PermissionPromptResponse> {
                val allowed = extension.id == UBLOCK_ORIGIN_ID
                return GeckoResult.fromValue(
                    WebExtension.PermissionPromptResponse(allowed, allowed, false)
                )
            }

            override fun onUpdatePrompt(
                extension: WebExtension,
                newPermissions: Array<out String>,
                newOrigins: Array<out String>,
                newDataCollectionPermissions: Array<out String>,
            ): GeckoResult<AllowOrDeny> {
                val decision = if (extension.id == UBLOCK_ORIGIN_ID) AllowOrDeny.ALLOW else AllowOrDeny.DENY
                return GeckoResult.fromValue(decision)
            }

            override fun onOptionalPrompt(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>,
                dataCollectionPermissions: Array<out String>,
            ): GeckoResult<AllowOrDeny> {
                val decision = if (extension.id == UBLOCK_ORIGIN_ID) AllowOrDeny.ALLOW else AllowOrDeny.DENY
                return GeckoResult.fromValue(decision)
            }
        })

        fun enablePrivateAndNotify(ext: WebExtension) {
            controller.setAllowedInPrivateBrowsing(ext, true).then<Void>(
                {
                    Log.i(TAG, "uBlock Origin active: ${ext.metaData.version}")
                    mainHandler.post { onStatus(UBlockStatus.ACTIVE) }
                    null
                },
                { err ->
                    Log.w(TAG, "uBlock private mode enable failed", err)
                    mainHandler.post { onStatus(UBlockStatus.ACTIVE) }
                    null
                }
            )
        }

        controller.list().then<Void>(
            { installed ->
                val existing = installed?.firstOrNull { it.id == UBLOCK_ORIGIN_ID }
                if (existing != null) {
                    enablePrivateAndNotify(existing)
                } else {
                    controller.install(UBLOCK_ORIGIN_XPI_URL).then<Void>(
                        { ext ->
                            if (ext != null) {
                                enablePrivateAndNotify(ext)
                            } else {
                                mainHandler.post { onStatus(UBlockStatus.FAILED) }
                            }
                            null
                        },
                        { err ->
                            Log.w(TAG, "uBlock install failed", err)
                            mainHandler.post { onStatus(UBlockStatus.FAILED) }
                            null
                        }
                    )
                }
                null
            },
            { err ->
                Log.w(TAG, "WebExtension list failed", err)
                mainHandler.post { onStatus(UBlockStatus.FAILED) }
                null
            }
        )
    }

    fun ensureTorProxyBridgeInstalled(
        runtime: GeckoRuntime,
        bridge: TorProxyBridge,
        onReadyChanged: (Boolean) -> Unit,
    ) {
        val mainHandler = Handler(Looper.getMainLooper())
        val controller = runtime.webExtensionController
        controller.ensureBuiltIn(TOR_PROXY_EXT_URI, TOR_PROXY_EXT_ID).then<Void>(
            { ext ->
                if (ext == null) {
                    Log.w(TAG, "Tor proxy built-in extension returned null")
                    mainHandler.post { onReadyChanged(false) }
                    return@then null
                }
                controller.setAllowedInPrivateBrowsing(ext, true).then<Void>(
                    { updated ->
                        val target = updated ?: ext
                        Log.i(TAG, "Tor proxy extension active (private allowed): ${target.id}")
                        mainHandler.post { bridge.attach(target, onReadyChanged) }
                        null
                    },
                    { err ->
                        Log.w(TAG, "Failed enabling Tor proxy in private browsing", err)
                        mainHandler.post { bridge.attach(ext, onReadyChanged) }
                        null
                    },
                )
                null
            },
            { err ->
                Log.w(TAG, "Tor proxy built-in extension install failed", err)
                mainHandler.post { onReadyChanged(false) }
                null
            },
        )
    }

    fun applyNetworkPrivacy(
        runtime: GeckoRuntime,
        dohProvider: DohProvider,
        torActiveOrStarting: Boolean,
    ) {
        val settings = runtime.settings
        settings.setDohAutoselectEnabled(false)
        when {
            torActiveOrStarting -> {
                // Anti-DNS-leak: jangan kirim kueri DoH langsung ke luar jaringan Tor.
                settings.setTrustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_DISABLED)
            }
            dohProvider.isEnabled -> {
                settings.setTrustedRecursiveResolverUri(dohProvider.uri)
                settings.setTrustedRecursiveResolverExcludedDomains(listOf("localhost", "127.0.0.1"))
                settings.setTrustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_ONLY)
            }
            else -> {
                settings.setTrustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_OFF)
            }
        }
        applyTransportHardeningPrefs(torActiveOrStarting)
    }

    @androidx.annotation.OptIn(ExperimentalGeckoViewApi::class)
    private fun applyTransportHardeningPrefs(torActiveOrStarting: Boolean) {
        val branch = GeckoPreferenceController.PREF_BRANCH_USER
        val prefs = listOf(
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "media.peerconnection.ice.default_address_only",
                true,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "media.peerconnection.ice.proxy_only_if_behind_proxy",
                true,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "media.peerconnection.ice.no_host",
                true,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "network.dns.echconfig.enabled",
                true,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "network.dns.http3_echconfig.enabled",
                true,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "network.proxy.socks_remote_dns",
                true,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "media.peerconnection.enabled",
                !torActiveOrStarting,
                branch,
            ),
            GeckoPreferenceController.SetGeckoPreference.setBoolPref(
                "network.http.http3.enable",
                !torActiveOrStarting,
                branch,
            ),
        )
        runCatching {
            GeckoPreferenceController.setGeckoPrefs(prefs).then<Void>(
                { result ->
                    Log.i(TAG, "Transport hardening prefs (tor=$torActiveOrStarting): $result")
                    null
                },
                { err ->
                    Log.w(TAG, "Failed applying transport hardening prefs", err)
                    null
                },
            )
        }.onFailure { err ->
            Log.w(TAG, "GeckoPreferenceController.setGeckoPrefs unavailable", err)
        }
    }

    fun applyPreferredColorScheme(
        runtime: GeckoRuntime,
        theme: ThemePreference,
    ) {
        val scheme = when (theme) {
            ThemePreference.SYSTEM -> GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM
            ThemePreference.DARK -> GeckoRuntimeSettings.COLOR_SCHEME_DARK
            ThemePreference.LIGHT -> GeckoRuntimeSettings.COLOR_SCHEME_LIGHT
        }
        runtime.settings.setPreferredColorScheme(scheme)
    }

    fun applyMode(
        runtime: GeckoRuntime,
        mode: PrivacyMode,
        httpsOnly: Boolean,
    ) {
        val isHardcore = mode == PrivacyMode.HARDCORE
        val settings = runtime.settings
        settings.allowInsecureConnections = if (httpsOnly) {
            GeckoRuntimeSettings.HTTPS_ONLY
        } else {
            GeckoRuntimeSettings.ALLOW_ALL
        }
        settings.setGlobalPrivacyControl(true)
        // Matikan baseline/full fingerprinting protection di Mode Seimbang agar tidak memicu false-positive anti-bot.
        settings.setBaselineFingerprintingProtection(isHardcore)
        settings.setFingerprintingProtection(isHardcore)
        settings.setFingerprintingProtectionPrivateBrowsing(true)

        val cb = settings.contentBlocking
        cb.setQueryParameterStrippingEnabled(true)
        cb.setQueryParameterStrippingPrivateBrowsingEnabled(true)
        if (isHardcore) {
            cb.setEnhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.STRICT)
            cb.setAntiTracking(
                ContentBlocking.AntiTracking.STRICT or
                    ContentBlocking.AntiTracking.FINGERPRINTING or
                    ContentBlocking.AntiTracking.CRYPTOMINING or
                    ContentBlocking.AntiTracking.STP
            )
            cb.setStrictSocialTrackingProtection(true)
        } else {
            cb.setEnhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.DEFAULT)
            cb.setAntiTracking(
                ContentBlocking.AntiTracking.DEFAULT or
                    ContentBlocking.AntiTracking.CRYPTOMINING
            )
            cb.setStrictSocialTrackingProtection(false)
        }
    }

    fun createSession(
        runtime: GeckoRuntime,
        mode: PrivacyMode,
        desktopMode: Boolean,
        allowJavascript: Boolean,
        openImmediately: Boolean = true,
    ): GeckoSession {
        val sessionSettings = GeckoSessionSettings.Builder()
            .usePrivateMode(mode == PrivacyMode.HARDCORE)
            .useTrackingProtection(true)
            .userAgentMode(
                if (desktopMode) {
                    GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                } else {
                    GeckoSessionSettings.USER_AGENT_MODE_MOBILE
                }
            )
            .allowJavascript(allowJavascript)
            .build()

        return GeckoSession(sessionSettings).apply {
            if (openImmediately) {
                open(runtime)
            }
        }
    }

    fun clearAllBrowsingData(
        runtime: GeckoRuntime,
        onComplete: () -> Unit,
    ) {
        val mainHandler = Handler(Looper.getMainLooper())
        runtime.storageController
            .clearData(StorageController.ClearFlags.ALL)
            .then<Void>(
                {
                    mainHandler.post(onComplete)
                    null
                },
                {
                    mainHandler.post(onComplete)
                    null
                }
            )
    }
}
