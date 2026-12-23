package com.hardcorez.browser.ui.i18n

import com.hardcorez.browser.browser.AddressBarPosition
import com.hardcorez.browser.browser.AppLanguage
import com.hardcorez.browser.browser.DohProvider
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
        assertTrue(id.formatDownloadNotice("file.apk", failed = true, blockedByTor = true).contains("Tor"))
        assertEquals("Downloading file.apk", en.formatDownloadNotice("file.apk", failed = false))
        assertEquals("Failed to start download: file.apk", en.formatDownloadNotice("file.apk", failed = true))
        assertTrue(en.formatDownloadNotice("file.apk", failed = true, blockedByTor = true).contains("Tor"))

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

    @Test
    fun autoAiSearchStringsArePopulatedInBothLanguages() {
        listOf(IndonesianStrings, EnglishStrings).forEach { strings ->
            assertTrue(strings.searchEngineAutoAiBadge.isNotBlank())
            assertTrue(strings.autoAiSearchTitle.isNotBlank())
            assertTrue(strings.autoAiSearchActiveSubtitle.isNotBlank())
            assertTrue(strings.autoAiSearchInactiveEngineSubtitle.isNotBlank())
        }
    }

    @Test
    fun dohAndTorStringsArePopulatedAndLocalized() {
        val id = appStringsFor(AppLanguage.INDONESIAN)
        val en = appStringsFor(AppLanguage.ENGLISH)

        assertEquals("DNS Sistem (Mati)", id.dohProviderLabel(DohProvider.OFF))
        assertEquals("System DNS (Off)", en.dohProviderLabel(DohProvider.OFF))
        assertEquals("Cloudflare 1.1.1.1", id.dohProviderLabel(DohProvider.CLOUDFLARE))
        assertTrue(id.torStartingSubtitle(42).contains("42%"))
        assertTrue(en.torStartingSubtitle(42).contains("42%"))
        assertTrue(id.statusTorConnecting(70).contains("70%"))
        assertTrue(en.statusTorConnecting(70).contains("70%"))

        listOf(id, en).forEach { strings ->
            assertTrue(strings.dohProviderTitle.isNotBlank())
            assertTrue(strings.dohViaTorLine.isNotBlank())
            assertTrue(strings.torModeTitle.isNotBlank())
            assertTrue(strings.torOffSubtitle.isNotBlank())
            assertTrue(strings.torConnectedSubtitle.isNotBlank())
            assertTrue(strings.torErrorSubtitle.isNotBlank())
            assertTrue(strings.torNewCircuitAction.isNotBlank())
            assertTrue(strings.torRetryAction.isNotBlank())
            assertTrue(strings.torTurnOffAction.isNotBlank())
            assertTrue(strings.torConnectedBannerMsg.isNotBlank())
            assertTrue(strings.statusTorConnected.isNotBlank())
            assertTrue(strings.statusTorError.isNotBlank())
        }
    }
}
