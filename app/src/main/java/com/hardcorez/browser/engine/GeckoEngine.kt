package com.hardcorez.browser.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.hardcorez.browser.browser.ThemePreference
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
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

/**
 * Mengelola satu instance GeckoRuntime per proses serta konfigurasi privasi/keamanan.
 */
object GeckoEngine {
    private const val TAG = "HardcorezEngine"
    private const val UBLOCK_ORIGIN_ID = "uBlock0@raymondhill.net"
    private const val UBLOCK_ORIGIN_XPI_URL =
        "https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi"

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
