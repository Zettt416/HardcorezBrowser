package com.hardcorez.browser.engine

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class SanitizedUrl(
    val url: String,
    val strippedParamsCount: Int,
)

/**
 * Membersihkan parameter pelacak di URL dan mengubah input address bar menjadi URL valid atau pencarian.
 */
object UrlSanitizer {
    private val trackingExactKeys = setOf(
        "fbclid",
        "gclid",
        "dclid",
        "msclkid",
        "twclid",
        "yclid",
        "mc_cid",
        "mc_eid",
        "igsh",
        "igshid",
        "si",
        "ref_src",
        "ref_url",
        "_hsenc",
        "_hsmi",
        "mkt_tok",
        "vero_id",
    )

    private val localHosts = setOf("localhost", "127.0.0.1")

    fun resolveInput(
        raw: String,
        searchBaseUrl: String = "https://duckduckgo.com/?q=",
        searchSuffix: String = "",
        stripTracking: Boolean = true,
    ): SanitizedUrl {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return SanitizedUrl("", 0)

        val lower = trimmed.lowercase()
        if (lower.startsWith("about:")) {
            return SanitizedUrl(trimmed, 0)
        }

        val hasHttpScheme = lower.startsWith("http://") || lower.startsWith("https://")
        val looksLikeHost = !trimmed.contains(' ') && (
            (trimmed.contains('.') && !trimmed.startsWith('.') && !trimmed.endsWith('.')) ||
                lower == "localhost" ||
                lower.startsWith("localhost:") ||
                lower.startsWith("127.0.0.1:")
            )

        if (!hasHttpScheme && !looksLikeHost) {
            val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
            return SanitizedUrl("$searchBaseUrl$encoded$searchSuffix", 0)
        }

        val withScheme = when {
            lower.startsWith("https://") -> trimmed
            lower.startsWith("http://") -> {
                val host = extractHostQuietly(trimmed)
                if (host in localHosts) trimmed else "https://" + trimmed.substring(7)
            }
            else -> {
                val host = trimmed.substringBefore('/').substringBefore(':')
                val scheme = if (host.lowercase() in localHosts) "http://" else "https://"
                scheme + trimmed
            }
        }

        return if (stripTracking) stripTrackingParams(withScheme) else SanitizedUrl(withScheme, 0)
    }

    fun stripTrackingParams(url: String): SanitizedUrl {
        val uri = runCatching { URI(url) }.getOrNull() ?: return SanitizedUrl(url, 0)
        val rawQuery = uri.rawQuery
        if (rawQuery.isNullOrEmpty()) return SanitizedUrl(url, 0)

        val kept = mutableListOf<String>()
        var stripped = 0

        for (pair in rawQuery.split('&')) {
            if (pair.isEmpty()) continue
            val rawKey = pair.substringBefore('=')
            val key = runCatching {
                URLDecoder.decode(rawKey, StandardCharsets.UTF_8.name())
            }.getOrDefault(rawKey).lowercase()

            if (isTrackingParam(key)) {
                stripped++
            } else {
                kept.add(pair)
            }
        }

        if (stripped == 0) return SanitizedUrl(url, 0)

        val rebuilt = buildString {
            uri.scheme?.let { append(it).append(':') }
            uri.rawAuthority?.let { append("//").append(it) }
            uri.rawPath?.let { append(it) }
            if (kept.isNotEmpty()) {
                append('?').append(kept.joinToString("&"))
            }
            uri.rawFragment?.let { append('#').append(it) }
        }
        return SanitizedUrl(rebuilt, stripped)
    }

    fun displayHost(url: String): String {
        if (url.isBlank()) return ""
        if (url.startsWith("about:", ignoreCase = true)) return url
        val host = extractHostQuietly(url)
        return if (host.isNotEmpty()) host.removePrefix("www.") else url
    }

    private fun isTrackingParam(key: String): Boolean {
        return key.startsWith("utm_") || key in trackingExactKeys
    }

    private fun extractHostQuietly(url: String): String {
        return runCatching { URI(url).host.orEmpty() }.getOrDefault("")
    }
}
