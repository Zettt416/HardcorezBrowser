package com.hardcorez.browser.browser

import android.content.Context
import android.content.SharedPreferences
import com.hardcorez.browser.engine.PrivacyMode

enum class AppLanguage(val label: String) {
    INDONESIAN("Indonesia"),
    ENGLISH("English"),
}

enum class ThemePreference(val label: String) {
    SYSTEM("Sistem"),
    DARK("Gelap"),
    LIGHT("Terang"),
}

enum class AddressBarPosition(val label: String) {
    BOTTOM("Bawah"),
    TOP("Atas"),
}

enum class SearchEngine(
    val label: String,
    val queryUrl: String,
) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?q="),
    BRAVE("Brave Search", "https://search.brave.com/search?q="),
    GOOGLE("Google", "https://www.google.com/search?q="),
}

data class BrowserSettings(
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val addressBarPosition: AddressBarPosition = AddressBarPosition.BOTTOM,
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val defaultMode: PrivacyMode = PrivacyMode.BALANCED,
    val httpsOnly: Boolean = true,
    val blockPopups: Boolean = true,
    val stripTrackingParams: Boolean = true,
    val saveHistory: Boolean = true,
    val showQuickBookmarks: Boolean = true,
    val confirmBeforeBurn: Boolean = true,
)

class BrowserSettingsStore(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    fun load(): BrowserSettings {
        val defaults = BrowserSettings()
        return BrowserSettings(
            language = enumOrDefault(prefs.getString(KEY_LANGUAGE, null), defaults.language),
            theme = enumOrDefault(prefs.getString(KEY_THEME, null), defaults.theme),
            addressBarPosition = enumOrDefault(
                prefs.getString(KEY_ADDRESS_BAR_POSITION, null),
                defaults.addressBarPosition,
            ),
            searchEngine = enumOrDefault(
                prefs.getString(KEY_SEARCH_ENGINE, null),
                defaults.searchEngine,
            ),
            defaultMode = enumOrDefault(
                prefs.getString(KEY_DEFAULT_MODE, null),
                defaults.defaultMode,
            ),
            httpsOnly = prefs.getBoolean(KEY_HTTPS_ONLY, defaults.httpsOnly),
            blockPopups = prefs.getBoolean(KEY_BLOCK_POPUPS, defaults.blockPopups),
            stripTrackingParams = prefs.getBoolean(
                KEY_STRIP_TRACKING_PARAMS,
                defaults.stripTrackingParams,
            ),
            saveHistory = prefs.getBoolean(KEY_SAVE_HISTORY, defaults.saveHistory),
            showQuickBookmarks = prefs.getBoolean(
                KEY_SHOW_QUICK_BOOKMARKS,
                defaults.showQuickBookmarks,
            ),
            confirmBeforeBurn = prefs.getBoolean(
                KEY_CONFIRM_BEFORE_BURN,
                defaults.confirmBeforeBurn,
            ),
        )
    }

    fun save(settings: BrowserSettings) {
        prefs.edit()
            .putString(KEY_LANGUAGE, settings.language.name)
            .putString(KEY_THEME, settings.theme.name)
            .putString(KEY_ADDRESS_BAR_POSITION, settings.addressBarPosition.name)
            .putString(KEY_SEARCH_ENGINE, settings.searchEngine.name)
            .putString(KEY_DEFAULT_MODE, settings.defaultMode.name)
            .putBoolean(KEY_HTTPS_ONLY, settings.httpsOnly)
            .putBoolean(KEY_BLOCK_POPUPS, settings.blockPopups)
            .putBoolean(KEY_STRIP_TRACKING_PARAMS, settings.stripTrackingParams)
            .putBoolean(KEY_SAVE_HISTORY, settings.saveHistory)
            .putBoolean(KEY_SHOW_QUICK_BOOKMARKS, settings.showQuickBookmarks)
            .putBoolean(KEY_CONFIRM_BEFORE_BURN, settings.confirmBeforeBurn)
            .apply()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T {
        if (name == null) return fallback
        return enumValues<T>().firstOrNull { it.name == name } ?: fallback
    }

    private companion object {
        const val PREFS_NAME = "hardcorez_browser_settings"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_ADDRESS_BAR_POSITION = "address_bar_position"
        const val KEY_SEARCH_ENGINE = "search_engine"
        const val KEY_DEFAULT_MODE = "default_mode"
        const val KEY_HTTPS_ONLY = "https_only"
        const val KEY_BLOCK_POPUPS = "block_popups"
        const val KEY_STRIP_TRACKING_PARAMS = "strip_tracking_params"
        const val KEY_SAVE_HISTORY = "save_history"
        const val KEY_SHOW_QUICK_BOOKMARKS = "show_quick_bookmarks"
        const val KEY_CONFIRM_BEFORE_BURN = "confirm_before_burn"
    }
}
