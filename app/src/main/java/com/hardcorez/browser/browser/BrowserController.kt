package com.hardcorez.browser.browser

import android.app.DownloadManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.webkit.URLUtil
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hardcorez.browser.engine.GeckoEngine
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.engine.TorManager
import com.hardcorez.browser.engine.TorProxyBridge
import com.hardcorez.browser.engine.TorProxyConfig
import com.hardcorez.browser.engine.TorProxyMode
import com.hardcorez.browser.engine.TorState
import com.hardcorez.browser.engine.TorStatus
import com.hardcorez.browser.engine.UBlockStatus
import com.hardcorez.browser.engine.UrlSanitizer
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.WebResponse
import java.util.UUID

data class DownloadNotice(
    val fileName: String,
    val failed: Boolean = false,
    val blockedByTor: Boolean = false,
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val mode: PrivacyMode,
    val session: GeckoSession,
    val url: String = "",
    val title: String = "",
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val isSecure: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedCount: Int = 0,
    val strippedParamsCount: Int = 0,
    val desktopMode: Boolean = false,
    val javascriptEnabled: Boolean = true,
    val lastAccessedAt: Long = 0L,
    val isHibernated: Boolean = false,
    val savedState: GeckoSession.SessionState? = null,
)

/**
 * Mengelola daftar tab, sesi GeckoView, perpindahan mode privasi, dan aksi Burn.
 */
class BrowserController(
    private val runtime: GeckoRuntime,
    initialUrl: String? = null,
    private val appContext: Context? = null,
    private val settingsStore: BrowserSettingsStore? = null,
    private val dataStore: BrowserDataStore? = null,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val initialSettings = settingsStore?.load() ?: BrowserSettings()
    private val torProxyBridge = TorProxyBridge()
    private var torManager: TorManager? = null
    private var reloadPendingAfterTorConnect = false
    private var accessSeq = 0L

    var settings by mutableStateOf(initialSettings)
        private set

    val tabs = mutableStateListOf<BrowserTab>()
    val bookmarks = mutableStateListOf<BookmarkItem>()
    val history = mutableStateListOf<HistoryItem>()
    val downloads = mutableStateListOf<DownloadItem>()

    var activeTabId by mutableStateOf("")
        private set

    var activeMode by mutableStateOf(initialSettings.defaultMode)
        private set

    var httpsOnlyEnabled by mutableStateOf(initialSettings.httpsOnly)
        private set

    var blockPopupsEnabled by mutableStateOf(initialSettings.blockPopups)
        private set

    var pendingBlockedPopupUrl by mutableStateOf<String?>(null)
        private set

    var pendingDownloadNotice by mutableStateOf<DownloadNotice?>(null)
        private set

    var isFullScreen by mutableStateOf(false)
        private set

    var isFindingInPage by mutableStateOf(false)
        private set

    var findQuery by mutableStateOf("")
        private set

    var findMatchCurrent by mutableIntStateOf(0)
        private set

    var findMatchTotal by mutableIntStateOf(0)
        private set

    var uBlockStatus by mutableStateOf(UBlockStatus.INSTALLING)
        private set

    var torStatus by mutableStateOf(TorStatus())
        private set

    var torProxyBridgeReady by mutableStateOf(false)
        private set

    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()

    init {
        dataStore?.let { store ->
            bookmarks.addAll(store.loadBookmarks())
            history.addAll(store.loadHistory())
            downloads.addAll(store.loadDownloads())
        } ?: bookmarks.addAll(BrowserDataCodec.defaultBookmarks())

        GeckoEngine.applyPreferredColorScheme(runtime, initialSettings.theme)
        GeckoEngine.applyMode(runtime, activeMode, httpsOnlyEnabled)
        GeckoEngine.applyNetworkPrivacy(
            runtime = runtime,
            dohProvider = initialSettings.dohProvider,
            torActiveOrStarting = false,
        )
        installTorProxyBridge()
        torManager = appContext?.let { TorManager(it, ::handleTorStatusUpdate) }
        installUBlockOrigin()
        openTab(mode = activeMode, initialUrl = initialUrl)
    }

    fun retryInstallUBlock() {
        uBlockStatus = UBlockStatus.INSTALLING
        installUBlockOrigin()
    }

    private fun installUBlockOrigin() {
        GeckoEngine.ensureUBlockOriginInstalled(runtime) { status ->
            uBlockStatus = status
        }
    }

    private fun installTorProxyBridge() {
        GeckoEngine.ensureTorProxyBridgeInstalled(runtime, torProxyBridge) { ready ->
            torProxyBridgeReady = ready
        }
    }

    fun setTorEnabled(enabled: Boolean) {
        if (enabled) {
            if (!torProxyBridgeReady) {
                installTorProxyBridge()
            }
            reloadPendingAfterTorConnect = activeTab.url.isNotBlank()
            GeckoEngine.applyNetworkPrivacy(
                runtime = runtime,
                dohProvider = settings.dohProvider,
                torActiveOrStarting = true,
            )
            // Fail-closed: blokir lalu lintas langsung sebelum Tor bootstrap dimulai.
            torProxyBridge.updateConfig(TorProxyConfig(TorProxyMode.BLOCK))
            torManager?.start()
        } else {
            reloadPendingAfterTorConnect = false
            torManager?.stop()
        }
    }

    fun retryTor() {
        torManager?.stop()
        setTorEnabled(true)
    }

    fun requestNewTorIdentity(onResult: (Boolean) -> Unit) {
        torManager?.requestNewIdentity(onResult)
    }

    private fun handleTorStatusUpdate(status: TorStatus) {
        val previous = torStatus
        torStatus = status
        val torEngaged = status.state != TorState.OFF
        GeckoEngine.applyNetworkPrivacy(
            runtime = runtime,
            dohProvider = settings.dohProvider,
            torActiveOrStarting = torEngaged,
        )
        when (status.state) {
            TorState.OFF -> torProxyBridge.updateConfig(TorProxyConfig(TorProxyMode.DIRECT))
            TorState.STARTING, TorState.ERROR -> torProxyBridge.updateConfig(TorProxyConfig(TorProxyMode.BLOCK))
            TorState.CONNECTED -> {
                if (status.socksPort in 1..65535) {
                    torProxyBridge.updateConfig(
                        TorProxyConfig(TorProxyMode.SOCKS, "127.0.0.1", status.socksPort)
                    )
                } else {
                    torProxyBridge.updateConfig(TorProxyConfig(TorProxyMode.BLOCK))
                }
            }
        }
        if (previous.state != TorState.CONNECTED && status.state == TorState.CONNECTED) {
            val shouldReload = reloadPendingAfterTorConnect || activeTab.url.isNotBlank()
            reloadPendingAfterTorConnect = false
            if (shouldReload) {
                mainHandler.postDelayed(
                    {
                        val tab = tabs.firstOrNull { it.id == activeTabId }
                        if (
                            torStatus.state == TorState.CONNECTED &&
                            tab != null &&
                            tab.url.isNotBlank() &&
                            !tab.isHibernated
                        ) {
                            tab.session.reload()
                        }
                    },
                    150L,
                )
            }
        }
    }

    fun openTab(
        mode: PrivacyMode = activeMode,
        initialUrl: String? = null,
        select: Boolean = true,
        openImmediately: Boolean = true,
    ): BrowserTab {
        val id = UUID.randomUUID().toString()
        val session = GeckoEngine.createSession(
            runtime = runtime,
            mode = mode,
            desktopMode = false,
            allowJavascript = true,
            openImmediately = openImmediately,
        )
        val accessOrder = if (select) ++accessSeq else accessSeq
        val tab = BrowserTab(
            id = id,
            mode = mode,
            session = session,
            url = if (!openImmediately) initialUrl.orEmpty() else "",
            title = "",
            lastAccessedAt = accessOrder,
        )
        attachDelegates(id, session)
        tabs.add(tab)
        if (select) {
            activeTabId = id
            switchActiveModeIfNeeded(mode)
            syncActiveTabState()
            enforceTabMemoryBudget()
        }
        if (openImmediately && !initialUrl.isNullOrBlank()) {
            loadUrlInTab(id, initialUrl)
        }
        return tab
    }

    fun selectTab(tabId: String) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        closeFindInPage()
        activeTabId = target.id
        isFullScreen = false
        updateTab(target.id) { it.copy(lastAccessedAt = ++accessSeq) }
        wakeTabIfNeeded(target.id)
        switchActiveModeIfNeeded(target.mode)
        syncActiveTabState()
        enforceTabMemoryBudget()
    }

    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return

        if (tabId == activeTabId) {
            closeFindInPage()
        }
        val removed = tabs.removeAt(index)
        closeSessionSafely(removed.session)
        isFullScreen = false

        if (tabs.isEmpty()) {
            openTab(mode = activeMode)
        } else if (activeTabId == tabId) {
            val next = tabs[index.coerceAtMost(tabs.lastIndex)]
            activeTabId = next.id
            updateTab(next.id) { it.copy(lastAccessedAt = ++accessSeq) }
            wakeTabIfNeeded(next.id)
            switchActiveModeIfNeeded(next.mode)
            syncActiveTabState()
            enforceTabMemoryBudget()
        }
    }

    fun switchMode(newMode: PrivacyMode) {
        if (activeMode == newMode && activeTab.mode == newMode) return
        closeFindInPage()
        activeMode = newMode
        GeckoEngine.applyMode(runtime, newMode, httpsOnlyEnabled)

        val current = activeTab
        if (current.mode == newMode) return

        val existing = tabs.lastOrNull { it.mode == newMode }
        if (existing != null) {
            activeTabId = existing.id
            updateTab(existing.id) { it.copy(lastAccessedAt = ++accessSeq) }
            wakeTabIfNeeded(existing.id)
            syncActiveTabState()
            enforceTabMemoryBudget()
        } else {
            openTab(mode = newMode, select = true)
        }
    }

    fun onTrimMemory(level: Int) {
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND ->
                enforceTabMemoryBudget(maxLiveTabs = 1)
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ->
                enforceTabMemoryBudget(maxLiveTabs = 2)
        }
    }

    private fun syncActiveTabState() {
        val extController = runtime.webExtensionController
        tabs.forEach { tab ->
            if (!tab.isHibernated && tab.session.isOpen) {
                val isActive = tab.id == activeTabId
                tab.session.setActive(isActive)
                tab.session.setPriorityHint(
                    if (isActive) GeckoSession.PRIORITY_HIGH else GeckoSession.PRIORITY_DEFAULT,
                )
                extController.setTabActive(tab.session, isActive)
            }
        }
    }

    private fun wakeTabIfNeeded(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        if (!tab.isHibernated) return

        val newSession = GeckoEngine.createSession(
            runtime = runtime,
            mode = tab.mode,
            desktopMode = tab.desktopMode,
            allowJavascript = tab.javascriptEnabled,
            openImmediately = true,
        )
        attachDelegates(tab.id, newSession)
        updateTab(tab.id) {
            it.copy(
                session = newSession,
                isHibernated = false,
                isLoading = it.url.isNotBlank(),
            )
        }
        val state = tab.savedState
        if (state != null) {
            newSession.restoreState(state)
        } else if (tab.url.isNotBlank()) {
            newSession.loadUri(tab.url)
        }
    }

    private fun enforceTabMemoryBudget(maxLiveTabs: Int = TabMemoryPolicy.DEFAULT_MAX_LIVE_TABS) {
        val candidates = tabs.map {
            TabMemoryCandidate(
                id = it.id,
                lastAccessedAt = it.lastAccessedAt,
                isOpen = it.session.isOpen,
                isHibernated = it.isHibernated,
            )
        }
        val toHibernate = TabMemoryPolicy.selectTabIdsToHibernate(
            candidates = candidates,
            activeTabId = activeTabId,
            maxLiveTabs = maxLiveTabs,
        )
        toHibernate.forEach { id ->
            val tab = tabs.firstOrNull { it.id == id } ?: return@forEach
            closeSessionSafely(tab.session)
            updateTab(id) {
                it.copy(
                    isHibernated = true,
                    isLoading = false,
                )
            }
        }
    }

    fun navigate(rawInput: String) {
        loadUrlInTab(activeTab.id, rawInput)
    }

    fun goBack() {
        val tab = activeTab
        if (tab.canGoBack) {
            tab.session.goBack()
        } else if (tab.url.isNotBlank()) {
            // Kembali ke halaman awal tab secara bersih.
            tab.session.stop()
            updateTab(tab.id) {
                it.copy(
                    url = "",
                    title = "",
                    isLoading = false,
                    progress = 0,
                    canGoBack = false,
                )
            }
        }
    }

    fun goForward() {
        if (activeTab.canGoForward) {
            activeTab.session.goForward()
        }
    }

    fun reloadOrStop() {
        val tab = activeTab
        if (tab.isLoading) {
            tab.session.stop()
        } else if (tab.url.isNotBlank()) {
            tab.session.reload()
        }
    }

    fun updateSettings(transform: (BrowserSettings) -> BrowserSettings) {
        val previous = settings
        val next = transform(previous)
        if (next == previous) return

        settings = next
        settingsStore?.save(next)

        httpsOnlyEnabled = next.httpsOnly
        blockPopupsEnabled = next.blockPopups

        if (previous.httpsOnly != next.httpsOnly) {
            GeckoEngine.applyMode(runtime, activeMode, next.httpsOnly)
        }
        if (previous.theme != next.theme) {
            GeckoEngine.applyPreferredColorScheme(runtime, next.theme)
        }
        if (previous.dohProvider != next.dohProvider) {
            GeckoEngine.applyNetworkPrivacy(
                runtime = runtime,
                dohProvider = next.dohProvider,
                torActiveOrStarting = torStatus.state != TorState.OFF,
            )
        }
    }

    fun resetSettings() {
        updateSettings { BrowserSettings() }
    }

    fun toggleHttpsOnly() {
        updateSettings { it.copy(httpsOnly = !it.httpsOnly) }
    }

    fun toggleBlockPopups() {
        updateSettings { it.copy(blockPopups = !it.blockPopups) }
    }

    fun consumeBlockedPopupPrompt() {
        pendingBlockedPopupUrl = null
    }

    fun consumeDownloadNotice() {
        pendingDownloadNotice = null
    }

    fun isBookmarked(url: String): Boolean {
        if (url.isBlank()) return false
        val key = BrowserDataCodec.normalizeUrlKey(url)
        return bookmarks.any { BrowserDataCodec.normalizeUrlKey(it.url) == key }
    }

    fun toggleBookmarkForActiveTab(): Boolean {
        val tab = activeTab
        if (tab.url.isBlank()) return false
        val key = BrowserDataCodec.normalizeUrlKey(tab.url)
        val existingIdx = bookmarks.indexOfFirst { BrowserDataCodec.normalizeUrlKey(it.url) == key }
        return if (existingIdx != -1) {
            bookmarks.removeAt(existingIdx)
            dataStore?.saveBookmarks(bookmarks.toList())
            false
        } else {
            val cleanTitle = tab.title.trim().ifEmpty { UrlSanitizer.displayHost(tab.url) }
            bookmarks.add(
                0,
                BookmarkItem(
                    id = UUID.randomUUID().toString(),
                    title = cleanTitle,
                    url = tab.url,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            dataStore?.saveBookmarks(bookmarks.toList())
            true
        }
    }

    fun removeBookmark(id: String) {
        if (bookmarks.removeAll { it.id == id }) {
            dataStore?.saveBookmarks(bookmarks.toList())
        }
    }

    fun removeHistoryItem(id: String) {
        if (history.removeAll { it.id == id }) {
            dataStore?.saveHistory(history.toList())
        }
    }

    fun clearHistory() {
        history.clear()
        dataStore?.saveHistory(emptyList())
    }

    fun clearDownloadHistory() {
        downloads.clear()
        dataStore?.saveDownloads(emptyList())
    }

    fun searchSuggestions(query: String, limit: Int = 4): List<Pair<String, String>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val seen = HashSet<String>()
        val results = ArrayList<Pair<String, String>>(limit)

        fun tryAdd(title: String, url: String) {
            if (results.size >= limit) return
            val key = BrowserDataCodec.normalizeUrlKey(url)
            if (seen.contains(key)) return
            if (title.lowercase().contains(q) || url.lowercase().contains(q)) {
                seen.add(key)
                results.add(title to url)
            }
        }

        bookmarks.forEach { tryAdd(it.title, it.url) }
        history.forEach { tryAdd(it.title, it.url) }
        return results
    }

    fun openFindInPage() {
        if (activeTab.url.isBlank()) return
        isFindingInPage = true
        runFinder(findQuery, 0)
    }

    fun updateFindQuery(query: String) {
        findQuery = query
        if (isFindingInPage) {
            runFinder(query, 0)
        }
    }

    fun findNext() {
        if (findQuery.isNotEmpty()) {
            runFinder(findQuery, 0)
        }
    }

    fun findPrevious() {
        if (findQuery.isNotEmpty()) {
            runFinder(findQuery, GeckoSession.FINDER_FIND_BACKWARDS)
        }
    }

    fun closeFindInPage() {
        if (!isFindingInPage && findQuery.isEmpty()) return
        isFindingInPage = false
        findQuery = ""
        findMatchCurrent = 0
        findMatchTotal = 0
        tabs.firstOrNull { it.id == activeTabId }?.session?.finder?.clear()
    }

    private fun runFinder(query: String, flags: Int) {
        val session = tabs.firstOrNull { it.id == activeTabId }?.session ?: return
        if (query.isEmpty()) {
            session.finder.clear()
            findMatchCurrent = 0
            findMatchTotal = 0
            return
        }
        session.finder.displayFlags = GeckoSession.FINDER_DISPLAY_HIGHLIGHT_ALL
        session.finder.find(query, flags).then<Void>(
            { result ->
                mainHandler.post {
                    if (isFindingInPage && findQuery == query) {
                        findMatchCurrent = if (result != null && result.found) result.current else 0
                        findMatchTotal = result?.total ?: 0
                    }
                }
                null
            },
            {
                mainHandler.post {
                    findMatchCurrent = 0
                    findMatchTotal = 0
                }
                null
            },
        )
    }

    fun exitFullScreen() {
        if (isFullScreen) {
            activeTab.session.exitFullScreen()
            isFullScreen = false
        }
    }

    fun toggleDesktopMode() {
        val tab = activeTab
        val next = !tab.desktopMode
        tab.session.settings.userAgentMode = if (next) {
            GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.USER_AGENT_MODE_MOBILE
        }
        updateTab(tab.id) { it.copy(desktopMode = next) }
        if (tab.url.isNotBlank()) {
            tab.session.reload()
        }
    }

    fun toggleJavascript() {
        val tab = activeTab
        val next = !tab.javascriptEnabled
        tab.session.settings.allowJavascript = next
        updateTab(tab.id) { it.copy(javascriptEnabled = next) }
        if (tab.url.isNotBlank()) {
            tab.session.reload()
        }
    }

    fun burnAll(onDone: () -> Unit) {
        val modeAfterBurn = activeMode
        closeFindInPage()
        isFullScreen = false
        clearHistory()
        if (torStatus.state == TorState.CONNECTED) {
            torManager?.requestNewIdentity {}
        }
        val freshId = UUID.randomUUID().toString()
        val freshSession = GeckoEngine.createSession(
            runtime = runtime,
            mode = modeAfterBurn,
            desktopMode = false,
            allowJavascript = true,
            openImmediately = true,
        )
        val freshTab = BrowserTab(
            id = freshId,
            mode = modeAfterBurn,
            session = freshSession,
            lastAccessedAt = ++accessSeq,
        )
        attachDelegates(freshId, freshSession)

        val oldTabs = tabs.toList()
        tabs.clear()
        tabs.add(freshTab)
        activeTabId = freshId
        oldTabs.forEach { closeSessionSafely(it.session) }
        syncActiveTabState()

        GeckoEngine.clearAllBrowsingData(runtime) {
            onDone()
        }
    }

    fun releaseSessions() {
        mainHandler.removeCallbacksAndMessages(null)
        torManager?.release()
        torProxyBridge.resetAndDetach()
        GeckoEngine.applyNetworkPrivacy(
            runtime = runtime,
            dohProvider = settings.dohProvider,
            torActiveOrStarting = false,
        )
        tabs.forEach { closeSessionSafely(it.session) }
        tabs.clear()
    }

    private fun closeSessionSafely(session: GeckoSession) {
        session.contentDelegate = null
        session.progressDelegate = null
        session.navigationDelegate = null
        session.permissionDelegate = null
        session.promptDelegate = null
        session.contentBlockingDelegate = null
        if (session.isOpen) {
            session.close()
        }
    }

    private fun switchActiveModeIfNeeded(mode: PrivacyMode) {
        if (activeMode != mode) {
            activeMode = mode
            GeckoEngine.applyMode(runtime, mode, httpsOnlyEnabled)
        }
    }

    private fun loadUrlInTab(tabId: String, rawInput: String) {
        val sanitized = UrlSanitizer.resolveInput(
            raw = rawInput,
            searchBaseUrl = settings.searchEngine.queryUrl,
            searchSuffix = settings.searchEngine.querySuffix(settings.autoAiSearchSummary),
            stripTracking = settings.stripTrackingParams,
        )
        if (sanitized.url.isBlank()) return

        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        if (tab.isHibernated) {
            wakeTabIfNeeded(tabId)
        }
        val liveTab = tabs.firstOrNull { it.id == tabId } ?: return
        updateTab(tabId) {
            it.copy(
                url = sanitized.url,
                strippedParamsCount = it.strippedParamsCount + sanitized.strippedParamsCount,
                isLoading = true,
            )
        }
        liveTab.session.loadUri(sanitized.url)
    }

    private fun attachDelegates(tabId: String, session: GeckoSession) {
        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                val cleanTitle = title?.trim().orEmpty()
                if (cleanTitle.isNotEmpty()) {
                    updateTab(tabId) { it.copy(title = cleanTitle) }
                    val tab = tabs.firstOrNull { it.id == tabId }
                    val tabUrl = tab?.url.orEmpty()
                    val top = history.firstOrNull()
                    if (
                        tab != null &&
                        tab.mode == PrivacyMode.BALANCED &&
                        settings.saveHistory &&
                        torStatus.state == TorState.OFF &&
                        tabUrl.isNotBlank() &&
                        top != null &&
                        BrowserDataCodec.normalizeUrlKey(top.url) == BrowserDataCodec.normalizeUrlKey(tabUrl) &&
                        top.title != cleanTitle
                    ) {
                        history[0] = top.copy(title = cleanTitle)
                        dataStore?.saveHistory(history.toList())
                    }
                }
            }

            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                if (tabId == activeTabId) {
                    isFullScreen = fullScreen
                }
            }

            override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                val uri = response.uri
                val lower = uri.lowercase()
                if (!lower.startsWith("http://") && !lower.startsWith("https://")) return

                val disposition = response.headers.entries
                    .firstOrNull { it.key.equals("content-disposition", ignoreCase = true) }
                    ?.value
                val mimeType = response.headers.entries
                    .firstOrNull { it.key.equals("content-type", ignoreCase = true) }
                    ?.value
                val fileName = URLUtil.guessFileName(uri, disposition, mimeType)

                mainHandler.post {
                    enqueueDownload(uri = uri, fileName = fileName, mimeType = mimeType)
                }
            }
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                updateTab(tabId) {
                    it.copy(
                        url = if (url == "about:blank") it.url else url,
                        isLoading = true,
                        progress = 10,
                    )
                }
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                updateTab(tabId) { it.copy(isLoading = false, progress = 100) }
                if (success) {
                    val tab = tabs.firstOrNull { it.id == tabId }
                    if (
                        tab != null &&
                        tab.mode == PrivacyMode.BALANCED &&
                        settings.saveHistory &&
                        torStatus.state == TorState.OFF
                    ) {
                        recordHistory(tab.url, tab.title)
                    }
                }
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                updateTab(tabId) { it.copy(progress = progress) }
            }

            override fun onSecurityChange(
                session: GeckoSession,
                securityInfo: GeckoSession.ProgressDelegate.SecurityInformation,
            ) {
                updateTab(tabId) { it.copy(isSecure = securityInfo.isSecure) }
            }

            override fun onSessionStateChange(
                session: GeckoSession,
                sessionState: GeckoSession.SessionState,
            ) {
                updateTab(tabId) { it.copy(savedState = sessionState) }
            }
        }

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            private var lastStrippedRedirect: String? = null

            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
                hasUserGesture: Boolean,
            ) {
                val nextUrl = url ?: return
                if (nextUrl == "about:blank") return
                updateTab(tabId) { it.copy(url = nextUrl) }
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                updateTab(tabId) { it.copy(canGoBack = canGoBack) }
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                updateTab(tabId) { it.copy(canGoForward = canGoForward) }
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest,
            ): GeckoResult<AllowOrDeny> {
                val uri = request.uri
                val lower = uri.lowercase()
                val allowedScheme = lower.startsWith("https://") ||
                    lower.startsWith("http://") ||
                    lower.startsWith("about:") ||
                    lower.startsWith("blob:") ||
                    lower.startsWith("data:")

                if (!allowedScheme) {
                    updateTab(tabId) { it.copy(blockedCount = it.blockedCount + 1) }
                    return GeckoResult.deny()
                }

                if (
                    request.target == GeckoSession.NavigationDelegate.TARGET_WINDOW_NEW &&
                    shouldBlockPopup(tabId)
                ) {
                    recordBlockedPopup(tabId, uri)
                    return GeckoResult.deny()
                }

                if (
                    settings.stripTrackingParams &&
                    request.target == GeckoSession.NavigationDelegate.TARGET_WINDOW_CURRENT &&
                    !request.isRedirect &&
                    uri != lastStrippedRedirect
                ) {
                    val sanitized = UrlSanitizer.stripTrackingParams(uri)
                    if (sanitized.strippedParamsCount > 0 && sanitized.url != uri) {
                        lastStrippedRedirect = sanitized.url
                        updateTab(tabId) {
                            it.copy(strippedParamsCount = it.strippedParamsCount + sanitized.strippedParamsCount)
                        }
                        session.loadUri(sanitized.url)
                        return GeckoResult.deny()
                    }
                }

                return GeckoResult.allow()
            }

            override fun onNewSession(
                session: GeckoSession,
                uri: String,
            ): GeckoResult<GeckoSession> {
                if (shouldBlockPopup(tabId)) {
                    recordBlockedPopup(tabId, uri)
                    return GeckoResult.fromValue(null)
                }

                val tabMode = tabs.firstOrNull { it.id == tabId }?.mode ?: activeMode
                // GeckoView mewajibkan session hasil onNewSession dalam kondisi belum di-open.
                val newTab = openTab(
                    mode = tabMode,
                    initialUrl = uri.ifBlank { "about:blank" },
                    select = true,
                    openImmediately = false,
                )
                return GeckoResult.fromValue(newTab.session)
            }
        }

        session.permissionDelegate = object : GeckoSession.PermissionDelegate {
            override fun onContentPermissionRequest(
                session: GeckoSession,
                perm: GeckoSession.PermissionDelegate.ContentPermission,
            ): GeckoResult<Int> {
                val tabMode = tabs.firstOrNull { it.id == tabId }?.mode ?: activeMode
                val decision = when (perm.permission) {
                    GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_AUDIBLE,
                    GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_INAUDIBLE,
                    -> GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW

                    GeckoSession.PermissionDelegate.PERMISSION_MEDIA_KEY_SYSTEM_ACCESS -> {
                        if (tabMode == PrivacyMode.HARDCORE) {
                            GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
                        } else {
                            GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                        }
                    }

                    else -> GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
                }
                return GeckoResult.fromValue(decision)
            }
        }

        session.promptDelegate = object : GeckoSession.PromptDelegate {
            override fun onPopupPrompt(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.PopupPrompt,
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                val block = shouldBlockPopup(tabId)
                if (block) {
                    recordBlockedPopup(tabId, prompt.targetUri.orEmpty())
                }
                return GeckoResult.fromValue(
                    prompt.confirm(if (block) AllowOrDeny.DENY else AllowOrDeny.ALLOW)
                )
            }

            override fun onRedirectPrompt(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.RedirectPrompt,
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                val block = shouldBlockPopup(tabId)
                if (block) {
                    recordBlockedPopup(tabId, prompt.targetUri.orEmpty())
                }
                return GeckoResult.fromValue(
                    prompt.confirm(if (block) AllowOrDeny.DENY else AllowOrDeny.ALLOW)
                )
            }

            override fun onAlertPrompt(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.AlertPrompt,
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                return GeckoResult.fromValue(prompt.dismiss())
            }

            override fun onBeforeUnloadPrompt(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.BeforeUnloadPrompt,
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                return GeckoResult.fromValue(prompt.confirm(AllowOrDeny.ALLOW))
            }

            override fun onButtonPrompt(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.ButtonPrompt,
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                return GeckoResult.fromValue(prompt.dismiss())
            }
        }

        session.contentBlockingDelegate = object : ContentBlocking.Delegate {
            override fun onContentBlocked(
                session: GeckoSession,
                event: ContentBlocking.BlockEvent,
            ) {
                updateTab(tabId) { it.copy(blockedCount = it.blockedCount + 1) }
            }
        }
    }

    private fun shouldBlockPopup(tabId: String): Boolean {
        val tabMode = tabs.firstOrNull { it.id == tabId }?.mode ?: activeMode
        return tabMode == PrivacyMode.HARDCORE || blockPopupsEnabled
    }

    private fun recordBlockedPopup(tabId: String, uri: String) {
        updateTab(tabId) { it.copy(blockedCount = it.blockedCount + 1) }
        if (uri.isNotBlank() && uri != "about:blank") {
            pendingBlockedPopupUrl = uri
        }
    }

    private fun recordHistory(url: String, title: String) {
        val snapshot = history.toList()
        val updated = BrowserDataCodec.recordHistoryEntry(
            current = snapshot,
            url = url,
            title = title,
            now = System.currentTimeMillis(),
        )
        if (updated !== snapshot) {
            history.clear()
            history.addAll(updated)
            dataStore?.saveHistory(updated)
        }
    }

    private fun enqueueDownload(
        uri: String,
        fileName: String,
        mimeType: String?,
    ) {
        if (torStatus.state != TorState.OFF) {
            // Anti-leak: Android DownloadManager tidak melewati proxy SOCKS5 Tor.
            pendingDownloadNotice = DownloadNotice(
                fileName = fileName,
                failed = true,
                blockedByTor = true,
            )
            return
        }
        val ctx = appContext
        val dm = ctx?.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        if (ctx != null && dm != null) {
            val request = DownloadManager.Request(Uri.parse(uri)).apply {
                setTitle(fileName)
                setDescription(UrlSanitizer.displayHost(uri))
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                if (!mimeType.isNullOrBlank()) {
                    setMimeType(mimeType.substringBefore(';').trim())
                }
                try {
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                } catch (_: Exception) {
                    setDestinationInExternalFilesDir(ctx, Environment.DIRECTORY_DOWNLOADS, fileName)
                }
            }
            try {
                dm.enqueue(request)
                downloads.add(
                    0,
                    DownloadItem(
                        id = UUID.randomUUID().toString(),
                        fileName = fileName,
                        url = uri,
                        timestamp = System.currentTimeMillis(),
                    ),
                )
                if (downloads.size > 50) {
                    downloads.removeRange(50, downloads.size)
                }
                dataStore?.saveDownloads(downloads.toList())
                pendingDownloadNotice = DownloadNotice(fileName = fileName, failed = false)
            } catch (_: Exception) {
                pendingDownloadNotice = DownloadNotice(fileName = fileName, failed = true)
            }
        }
    }

    private fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index != -1) {
            tabs[index] = transform(tabs[index])
        }
    }
}
