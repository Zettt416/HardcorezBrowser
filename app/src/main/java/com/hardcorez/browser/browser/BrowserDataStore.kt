package com.hardcorez.browser.browser

import android.content.Context
import android.content.SharedPreferences
import com.hardcorez.browser.engine.UrlSanitizer
import java.util.UUID

data class BookmarkItem(
    val id: String,
    val title: String,
    val url: String,
    val createdAt: Long,
)

data class HistoryItem(
    val id: String,
    val title: String,
    val url: String,
    val visitedAt: Long,
)

data class DownloadItem(
    val id: String,
    val fileName: String,
    val url: String,
    val timestamp: Long,
)

object BrowserDataCodec {
    fun defaultBookmarks(now: Long = 0L): List<BookmarkItem> = listOf(
        BookmarkItem("bm_ddg", "DuckDuckGo", "https://duckduckgo.com", now),
        BookmarkItem("bm_wiki", "Wikipedia", "https://id.wikipedia.org", now),
        BookmarkItem("bm_cyt", "Cover Tracks", "https://coveryourtracks.eff.org", now),
        BookmarkItem("bm_pt", "PrivacyTests", "https://privacytests.org", now),
    )

    fun badgeFor(title: String, url: String): String {
        val words = title.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
        if (words.size >= 2) {
            val first = words[0].firstOrNull { it.isLetterOrDigit() }
            val second = words[1].firstOrNull { it.isLetterOrDigit() }
            if (first != null && second != null) {
                return "$first$second".uppercase()
            }
        }
        val single = words.firstOrNull()?.filter { it.isLetterOrDigit() }.orEmpty()
        if (single.isNotEmpty()) {
            return single.take(2).uppercase()
        }
        val host = UrlSanitizer.displayHost(url).filter { it.isLetterOrDigit() }
        return host.take(2).uppercase().ifEmpty { "HZ" }
    }

    fun normalizeUrlKey(url: String): String = url.trim().trimEnd('/').lowercase()

    fun recordHistoryEntry(
        current: List<HistoryItem>,
        url: String,
        title: String,
        now: Long,
        maxItems: Int = 300,
    ): List<HistoryItem> {
        val trimmedUrl = url.trim()
        val lower = trimmedUrl.lowercase()
        if (trimmedUrl.isEmpty() || (!lower.startsWith("http://") && !lower.startsWith("https://"))) {
            return current
        }
        val cleanTitle = title.trim().ifEmpty { UrlSanitizer.displayHost(trimmedUrl) }
        val key = normalizeUrlKey(trimmedUrl)
        val filtered = current.filterNot { normalizeUrlKey(it.url) == key }
        val entry = HistoryItem(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            url = trimmedUrl,
            visitedAt = now,
        )
        return (listOf(entry) + filtered).take(maxItems)
    }

    fun encodeBookmarks(items: List<BookmarkItem>): String =
        encodeRows(items) { listOf(it.id, it.title, it.url, it.createdAt.toString()) }

    fun decodeBookmarks(raw: String): List<BookmarkItem> =
        decodeRows(raw) { cols ->
            BookmarkItem(
                id = cols[0],
                title = cols[1],
                url = cols[2],
                createdAt = cols[3].toLongOrNull() ?: 0L,
            )
        }

    fun encodeHistory(items: List<HistoryItem>): String =
        encodeRows(items) { listOf(it.id, it.title, it.url, it.visitedAt.toString()) }

    fun decodeHistory(raw: String): List<HistoryItem> =
        decodeRows(raw) { cols ->
            HistoryItem(
                id = cols[0],
                title = cols[1],
                url = cols[2],
                visitedAt = cols[3].toLongOrNull() ?: 0L,
            )
        }

    fun encodeDownloads(items: List<DownloadItem>): String =
        encodeRows(items) { listOf(it.id, it.fileName, it.url, it.timestamp.toString()) }

    fun decodeDownloads(raw: String): List<DownloadItem> =
        decodeRows(raw) { cols ->
            DownloadItem(
                id = cols[0],
                fileName = cols[1],
                url = cols[2],
                timestamp = cols[3].toLongOrNull() ?: 0L,
            )
        }

    private fun <T> encodeRows(
        items: List<T>,
        columns: (T) -> List<String>,
    ): String = items.joinToString("\n") { item ->
        columns(item).joinToString("\t") { escape(it) }
    }

    private fun <T> decodeRows(
        raw: String,
        factory: (List<String>) -> T,
    ): List<T> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split('\t').map { unescape(it) }
                if (parts.size == 4) factory(parts) else null
            }
            .toList()
    }

    private fun escape(value: String): String = buildString(value.length) {
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '\t' -> append("\\t")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(ch)
            }
        }
    }

    private fun unescape(value: String): String = buildString(value.length) {
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (value[i + 1]) {
                    '\\' -> append('\\')
                    't' -> append('\t')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    else -> append(value[i + 1])
                }
                i += 2
            } else {
                append(ch)
                i++
            }
        }
    }
}

class BrowserDataStore(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    fun loadBookmarks(): List<BookmarkItem> {
        if (!prefs.getBoolean(KEY_BOOKMARKS_INITIALIZED, false)) {
            val defaults = BrowserDataCodec.defaultBookmarks(System.currentTimeMillis())
            saveBookmarks(defaults)
            return defaults
        }
        return BrowserDataCodec.decodeBookmarks(prefs.getString(KEY_BOOKMARKS, "").orEmpty())
    }

    fun saveBookmarks(items: List<BookmarkItem>) {
        prefs.edit()
            .putBoolean(KEY_BOOKMARKS_INITIALIZED, true)
            .putString(KEY_BOOKMARKS, BrowserDataCodec.encodeBookmarks(items))
            .apply()
    }

    fun loadHistory(): List<HistoryItem> =
        BrowserDataCodec.decodeHistory(prefs.getString(KEY_HISTORY, "").orEmpty())

    fun saveHistory(items: List<HistoryItem>) {
        prefs.edit()
            .putString(KEY_HISTORY, BrowserDataCodec.encodeHistory(items))
            .apply()
    }

    fun loadDownloads(): List<DownloadItem> =
        BrowserDataCodec.decodeDownloads(prefs.getString(KEY_DOWNLOADS, "").orEmpty())

    fun saveDownloads(items: List<DownloadItem>) {
        prefs.edit()
            .putString(KEY_DOWNLOADS, BrowserDataCodec.encodeDownloads(items))
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "hardcorez_browser_data"
        const val KEY_BOOKMARKS_INITIALIZED = "bookmarks_initialized"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_HISTORY = "history"
        const val KEY_DOWNLOADS = "downloads"
    }
}
