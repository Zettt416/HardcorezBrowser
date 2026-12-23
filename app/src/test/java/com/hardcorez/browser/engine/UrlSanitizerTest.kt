package com.hardcorez.browser.engine

import com.hardcorez.browser.browser.BrowserSettings
import com.hardcorez.browser.browser.SearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlSanitizerTest {
    @Test
    fun resolveInput_upgradesPlainDomainToHttps() {
        val result = UrlSanitizer.resolveInput("example.com")
        assertEquals("https://example.com", result.url)
        assertEquals(0, result.strippedParamsCount)
    }

    @Test
    fun resolveInput_upgradesHttpExceptLocalhost() {
        assertEquals("https://example.com/news", UrlSanitizer.resolveInput("http://example.com/news").url)
        assertEquals("http://localhost:8080/app", UrlSanitizer.resolveInput("http://localhost:8080/app").url)
        assertEquals("http://127.0.0.1:3000", UrlSanitizer.resolveInput("127.0.0.1:3000").url)
    }

    @Test
    fun resolveInput_convertsSearchPhraseToDuckDuckGoQuery() {
        val result = UrlSanitizer.resolveInput("cara kerja browser")
        assertEquals("https://duckduckgo.com/?q=cara+kerja+browser", result.url)
        assertEquals(0, result.strippedParamsCount)
    }

    @Test
    fun stripTrackingParams_removesTrackersAndKeepsFunctionalParams() {
        val input = "https://example.com/watch?v=abc123&utm_source=ig&fbclid=xyz&gclid=999&si=track&page=2"
        val result = UrlSanitizer.stripTrackingParams(input)
        assertEquals("https://example.com/watch?v=abc123&page=2", result.url)
        assertEquals(4, result.strippedParamsCount)
    }

    @Test
    fun displayHost_returnsCleanHostWithoutWww() {
        assertEquals("wikipedia.org", UrlSanitizer.displayHost("https://www.wikipedia.org/wiki/Android"))
        assertEquals("duckduckgo.com", UrlSanitizer.displayHost("https://duckduckgo.com/?q=test"))
    }

    @Test
    fun resolveInput_usesCustomSearchBaseUrl() {
        val result = UrlSanitizer.resolveInput(
            raw = "privacy browser",
            searchBaseUrl = "https://search.brave.com/search?q=",
        )
        assertEquals("https://search.brave.com/search?q=privacy+browser", result.url)
        assertEquals(0, result.strippedParamsCount)
    }

    @Test
    fun resolveInput_keepsTrackingParamsWhenStripDisabled() {
        val raw = "https://example.com/watch?v=abc&utm_source=ig&fbclid=xyz"
        val result = UrlSanitizer.resolveInput(raw = raw, stripTracking = false)
        assertEquals(raw, result.url)
        assertEquals(0, result.strippedParamsCount)
    }

    @Test
    fun resolveInput_appendsBraveAutoAiSummarySuffix() {
        val result = UrlSanitizer.resolveInput(
            raw = "apa itu kotlin",
            searchBaseUrl = SearchEngine.BRAVE.queryUrl,
            searchSuffix = SearchEngine.BRAVE.querySuffix(true),
        )
        assertEquals("https://search.brave.com/search?q=apa+itu+kotlin&summary=1", result.url)
        assertEquals(0, result.strippedParamsCount)
    }

    @Test
    fun searchEngine_querySuffixAndDefaults() {
        assertEquals("&summary=1", SearchEngine.BRAVE.querySuffix(true))
        assertEquals("&summary=0", SearchEngine.BRAVE.querySuffix(false))
        assertEquals("", SearchEngine.DUCKDUCKGO.querySuffix(true))
        assertEquals("", SearchEngine.STARTPAGE.querySuffix(true))
        assertEquals("", SearchEngine.GOOGLE.querySuffix(true))

        val defaults = BrowserSettings()
        assertEquals(SearchEngine.BRAVE, defaults.searchEngine)
        assertTrue(defaults.autoAiSearchSummary)
    }
}
