package com.hardcorez.browser.engine

import com.hardcorez.browser.browser.BrowserSettings
import com.hardcorez.browser.browser.DohProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TorBootstrapParserTest {

    @Test
    fun parseProgress_extractsAndClampsValues() {
        assertEquals(0, TorBootstrapParser.parseProgress("NOTICE BOOTSTRAP PROGRESS=0 TAG=starting"))
        assertEquals(45, TorBootstrapParser.parseProgress("NOTICE BOOTSTRAP PROGRESS=45 TAG=loading_descriptors"))
        assertEquals(100, TorBootstrapParser.parseProgress("NOTICE BOOTSTRAP PROGRESS=100 TAG=done"))
        assertEquals(100, TorBootstrapParser.parseProgress("PROGRESS=150"))
        assertNull(TorBootstrapParser.parseProgress(null))
        assertNull(TorBootstrapParser.parseProgress(""))
        assertNull(TorBootstrapParser.parseProgress("NOTICE NO_PROGRESS_FIELD"))
    }

    @Test
    fun parseSocksPort_handlesQuotedAndMultipleListeners() {
        assertEquals(9050, TorBootstrapParser.parseSocksPort("\"127.0.0.1:9050\""))
        assertEquals(41234, TorBootstrapParser.parseSocksPort("127.0.0.1:41234"))
        assertEquals(9050, TorBootstrapParser.parseSocksPort("\"127.0.0.1:9050\" \"127.0.0.1:9051\""))
        assertNull(TorBootstrapParser.parseSocksPort(""))
        assertNull(TorBootstrapParser.parseSocksPort(null))
        assertNull(TorBootstrapParser.parseSocksPort("127.0.0.1:0"))
        assertNull(TorBootstrapParser.parseSocksPort("127.0.0.1:70000"))
        assertNull(TorBootstrapParser.parseSocksPort("unix:/data/socks"))
    }

    @Test
    fun torProxyConfig_failsClosedOnInvalidSocksPort() {
        val valid = TorProxyConfig(TorProxyMode.SOCKS, "127.0.0.1", 9050)
        assertEquals(TorProxyMode.SOCKS, valid.effectiveMode)
        assertEquals(9050, valid.effectivePort)

        val invalidZero = TorProxyConfig(TorProxyMode.SOCKS, "127.0.0.1", 0)
        assertEquals(TorProxyMode.BLOCK, invalidZero.effectiveMode)
        assertEquals(0, invalidZero.effectivePort)

        val invalidHigh = TorProxyConfig(TorProxyMode.SOCKS, "127.0.0.1", 70000)
        assertEquals(TorProxyMode.BLOCK, invalidHigh.effectiveMode)
        assertEquals(0, invalidHigh.effectivePort)

        val direct = TorProxyConfig(TorProxyMode.DIRECT)
        assertEquals(TorProxyMode.DIRECT, direct.effectiveMode)
        assertEquals("direct", direct.effectiveMode.wireValue)
    }

    @Test
    fun dohProvider_defaultsToCloudflareIpLiteral() {
        val defaults = BrowserSettings()
        assertEquals(DohProvider.CLOUDFLARE, defaults.dohProvider)
        assertTrue(DohProvider.CLOUDFLARE.isEnabled)
        assertTrue(DohProvider.CLOUDFLARE.uri.startsWith("https://1.1.1.1/"))
        assertTrue(DohProvider.QUAD9.uri.startsWith("https://9.9.9.9/"))
        assertTrue(DohProvider.ADGUARD.uri.startsWith("https://94.140.14.14/"))
        assertFalse(DohProvider.OFF.isEnabled)
    }
}
