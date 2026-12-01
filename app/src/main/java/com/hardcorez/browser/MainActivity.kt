package com.hardcorez.browser

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.hardcorez.browser.browser.BrowserController
import com.hardcorez.browser.browser.BrowserDataStore
import com.hardcorez.browser.browser.BrowserSettingsStore
import com.hardcorez.browser.browser.ThemePreference
import com.hardcorez.browser.engine.GeckoEngine
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.ui.BrowserScreen
import com.hardcorez.browser.ui.theme.HardcorezTheme

class MainActivity : ComponentActivity() {
    private lateinit var controller: BrowserController

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val runtime = GeckoEngine.getRuntime(applicationContext)
        controller = BrowserController(
            runtime = runtime,
            initialUrl = extractViewUrl(intent),
            appContext = applicationContext,
            settingsStore = BrowserSettingsStore(applicationContext),
            dataStore = BrowserDataStore(applicationContext),
        )

        setContent {
            val mode = controller.activeMode
            val fullScreen = controller.isFullScreen
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (controller.settings.theme) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.DARK -> true
                ThemePreference.LIGHT -> false
            }

            LaunchedEffect(mode) {
                if (mode == PrivacyMode.HARDCORE) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            LaunchedEffect(fullScreen) {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (fullScreen) {
                    insetsController.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    insetsController.show(WindowInsetsCompat.Type.systemBars())
                }
            }

            HardcorezTheme(
                mode = mode,
                darkTheme = darkTheme,
                language = controller.settings.language,
            ) {
                BrowserScreen(controller = controller)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractViewUrl(intent)?.let { url ->
            controller.openTab(mode = controller.activeMode, initialUrl = url, select = true)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::controller.isInitialized) {
            controller.onTrimMemory(level)
        }
    }

    override fun onDestroy() {
        if (isFinishing && ::controller.isInitialized) {
            controller.releaseSessions()
        }
        super.onDestroy()
    }

    private fun extractViewUrl(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        return intent.dataString?.takeIf { it.isNotBlank() }
    }
}
