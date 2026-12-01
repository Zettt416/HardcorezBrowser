package com.hardcorez.browser.engine

/**
 * Dua mode privasi utama HardcorezBrowser.
 */
enum class PrivacyMode(
    val title: String,
    val shortSummary: String,
) {
    BALANCED(
        title = "Seimbang",
        shortSummary = "ETP Standar • Total Cookie Protection • HTTPS-Only",
    ),
    HARDCORE(
        title = "Ekstrem",
        shortSummary = "Private Terisolasi • ETP Ketat • Anti-Fingerprinting • Anti-Screenshot",
    ),
}
