package com.hardcorez.browser.ui.i18n

import com.hardcorez.browser.browser.AddressBarPosition
import com.hardcorez.browser.browser.AppLanguage
import com.hardcorez.browser.browser.ThemePreference
import com.hardcorez.browser.engine.PrivacyMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {

    @Test
    fun appStringsForMapsLanguagesCorrectly() {
        assertEquals(IndonesianStrings, appStringsFor(AppLanguage.INDONESIAN))
        assertEquals(EnglishStrings, appStringsFor(AppLanguage.ENGLISH))
        assertNotEquals(IndonesianStrings.modeBalancedTitle, EnglishStrings.modeBalancedTitle)
    }

    @Test
    fun localizedFormattersRespectSelectedLanguage() {
        val id = appStringsFor(AppLanguage.INDONESIAN)
        val en = appStringsFor(AppLanguage.ENGLISH)

        assertEquals("Seimbang", id.modeTitle(PrivacyMode.BALANCED))
        assertEquals("Balanced", en.modeTitle(PrivacyMode.BALANCED))
        assertEquals("Ekstrem", id.modeTitle(PrivacyMode.HARDCORE))
        assertEquals("Hardcore", en.modeTitle(PrivacyMode.HARDCORE))

        assertEquals("Sistem", id.themeLabel(ThemePreference.SYSTEM))
        assertEquals("System", en.themeLabel(ThemePreference.SYSTEM))
        assertEquals("Bawah", id.barPositionLabel(AddressBarPosition.BOTTOM))
        assertEquals("Bottom", en.barPositionLabel(AddressBarPosition.BOTTOM))

        assertEquals("Tab Baru", id.resolveTabTitle("", PrivacyMode.BALANCED))
        assertEquals("Tab Ekstrem", id.resolveTabTitle("", PrivacyMode.HARDCORE))
        assertEquals("New Tab", en.resolveTabTitle("", PrivacyMode.BALANCED))
        assertEquals("Hardcore Tab", en.resolveTabTitle("", PrivacyMode.HARDCORE))
        assertEquals("Example", en.resolveTabTitle("Example", PrivacyMode.BALANCED))

        assertEquals("Mengunduh file.apk", id.formatDownloadNotice("file.apk", failed = false))
        assertEquals("Gagal memulai unduhan file.apk", id.formatDownloadNotice("file.apk", failed = true))
        assertEquals("Downloading file.apk", en.formatDownloadNotice("file.apk", failed = false))
        assertEquals("Failed to start download: file.apk", en.formatDownloadNotice("file.apk", failed = true))

        assertEquals("Bookmark (3)", en.formatBookmarkTabLabel(3))
        assertEquals("Riwayat (4)", id.formatHistoryTabLabel(4))
        assertEquals("History (4)", en.formatHistoryTabLabel(4))
        assertEquals("Unduhan (2)", id.formatDownloadsTitle(2))
        assertEquals("Downloads (2)", en.formatDownloadsTitle(2))
    }

    @Test
    fun guideItemsArePopulatedInBothLanguages() {
        listOf(IndonesianStrings, EnglishStrings).forEach { strings ->
            assertTrue(strings.guideTitle.isNotBlank())
            assertTrue(strings.guideSubtitle.isNotBlank())
            assertEquals(5, strings.guideItems.size)
            strings.guideItems.forEach { item ->
                assertTrue(item.title.isNotBlank())
                assertTrue(item.body.isNotBlank())
            }
        }
    }
}
