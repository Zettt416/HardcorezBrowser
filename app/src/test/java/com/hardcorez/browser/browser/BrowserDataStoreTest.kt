package com.hardcorez.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class BrowserDataStoreTest {
    @Test
    fun bookmarkCodec_roundTripsSpecialCharactersLosslessly() {
        val items = listOf(
            BookmarkItem("1", "Title\tWith\nNewline\\Slash", "https://example.com/a?x=1&y=2", 12345L),
            BookmarkItem("2", "DuckDuckGo", "https://duckduckgo.com", 67890L),
        )
        val encoded = BrowserDataCodec.encodeBookmarks(items)
        val decoded = BrowserDataCodec.decodeBookmarks(encoded)
        assertEquals(items, decoded)
    }

    @Test
    fun recordHistoryEntry_deduplicatesNormalizedUrlAndIgnoresAboutBlank() {
        val initial = BrowserDataCodec.recordHistoryEntry(
            current = emptyList(),
            url = "https://example.com/",
            title = "Example",
            now = 100L,
        )
        assertEquals(1, initial.size)

        val ignored = BrowserDataCodec.recordHistoryEntry(
            current = initial,
            url = "about:blank",
            title = "Blank",
            now = 150L,
        )
        assertEquals(1, ignored.size)

        val updated = BrowserDataCodec.recordHistoryEntry(
            current = initial,
            url = "https://example.com",
            title = "Example Updated",
            now = 200L,
        )
        assertEquals(1, updated.size)
        assertEquals("Example Updated", updated[0].title)
        assertEquals(200L, updated[0].visitedAt)
    }

    @Test
    fun badgeFor_buildsConciseUppercaseMonogram() {
        assertEquals("CT", BrowserDataCodec.badgeFor("Cover Tracks", "https://coveryourtracks.eff.org"))
        assertEquals("DU", BrowserDataCodec.badgeFor("DuckDuckGo", "https://duckduckgo.com"))
        assertEquals("WI", BrowserDataCodec.badgeFor("", "https://www.wikipedia.org"))
    }
}
