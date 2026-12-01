package com.hardcorez.browser.browser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hardcorez.browser.engine.GeckoEngine
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.engine.UBlockStatus
import com.hardcorez.browser.engine.UrlSanitizer
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import java.util.UUID

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val mode: PrivacyMode,
    val session: GeckoSession,
    val url: String = "",
    val title: String = "Tab Baru",
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val isSecure: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedCount: Int = 0,
    val strippedParamsCount: Int = 0,
    val desktopMode: Boolean = false,
    val javascriptEnabled: Boolean = true,
)

/**
 * Mengelola daftar tab, sesi GeckoView, perpindahan mode privasi, dan aksi Burn.
 */
class BrowserController(
    private val runtime: GeckoRuntime,
    initialUrl: String? = null,
) {
    val tabs = mutableStateListOf<BrowserTab>()

    var activeTabId by mutableStateOf("")
        private set

    var activeMode by mutableStateOf(PrivacyMode.BALANCED)
        private set

    var httpsOnlyEnabled by mutableStateOf(true)
        private set

    var blockPopupsEnabled by mutableStateOf(true)
        private set

    var pendingBlockedPopupUrl by mutableStateOf<String?>(null)
        private set

    var isFullScreen by mutableStateOf(false)
        private set

    var uBlockStatus by mutableStateOf(UBlockStatus.INSTALLING)
        private set

    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()

    init {
        GeckoEngine.applyMode(runtime, activeMode, httpsOnlyEnabled)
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
        val tab = BrowserTab(
            id = id,
            mode = mode,
            session = session,
            url = if (!openImmediately) initialUrl.orEmpty() else "",
            title = if (mode == PrivacyMode.HARDCORE) "Tab Ekstrem" else "Tab Baru",
        )
        attachDelegates(id, session)
        tabs.add(tab)
        if (select) {
            activeTabId = id
            switchActiveModeIfNeeded(mode)
            syncActiveWebExtensionTab()
        }
        if (openImmediately && !initialUrl.isNullOrBlank()) {
            loadUrlInTab(id, initialUrl)
        }
        return tab
    }

    fun selectTab(tabId: String) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        activeTabId = target.id
        isFullScreen = false
        switchActiveModeIfNeeded(target.mode)
        syncActiveWebExtensionTab()
    }

    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return

        val removed = tabs.removeAt(index)
        if (removed.session.isOpen) {
            removed.session.close()
        }
        isFullScreen = false

        if (tabs.isEmpty()) {
            openTab(mode = activeMode)
        } else if (activeTabId == tabId) {
            val next = tabs[index.coerceAtMost(tabs.lastIndex)]
            activeTabId = next.id
            switchActiveModeIfNeeded(next.mode)
            syncActiveWebExtensionTab()
        }
    }

    fun switchMode(newMode: PrivacyMode) {
        if (activeMode == newMode && activeTab.mode == newMode) return
        activeMode = newMode
        GeckoEngine.applyMode(runtime, newMode, httpsOnlyEnabled)

        val current = activeTab
        if (current.mode == newMode) return

        val existing = tabs.lastOrNull { it.mode == newMode }
        if (existing != null) {
            activeTabId = existing.id
            syncActiveWebExtensionTab()
        } else {
            openTab(mode = newMode, select = true)
        }
    }

    private fun syncActiveWebExtensionTab() {
        val extController = runtime.webExtensionController
        tabs.forEach { tab ->
            if (tab.session.isOpen) {
                extController.setTabActive(tab.session, tab.id == activeTabId)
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
                    title = if (it.mode == PrivacyMode.HARDCORE) "Tab Ekstrem" else "Tab Baru",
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

    fun toggleHttpsOnly() {
        httpsOnlyEnabled = !httpsOnlyEnabled
        GeckoEngine.applyMode(runtime, activeMode, httpsOnlyEnabled)
    }

    fun toggleBlockPopups() {
        blockPopupsEnabled = !blockPopupsEnabled
    }

    fun consumeBlockedPopupPrompt() {
        pendingBlockedPopupUrl = null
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
        isFullScreen = false
        val oldTabs = tabs.toList()
        tabs.clear()
        oldTabs.forEach {
            if (it.session.isOpen) it.session.close()
        }

        GeckoEngine.clearAllBrowsingData(runtime) {
            openTab(mode = modeAfterBurn, select = true)
            onDone()
        }
    }

    fun releaseSessions() {
        tabs.forEach {
            if (it.session.isOpen) it.session.close()
        }
        tabs.clear()
    }

    private fun switchActiveModeIfNeeded(mode: PrivacyMode) {
        if (activeMode != mode) {
            activeMode = mode
            GeckoEngine.applyMode(runtime, mode, httpsOnlyEnabled)
        }
    }

    private fun loadUrlInTab(tabId: String, rawInput: String) {
        val sanitized = UrlSanitizer.resolveInput(rawInput)
        if (sanitized.url.isBlank()) return

        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        updateTab(tabId) {
            it.copy(
                url = sanitized.url,
                strippedParamsCount = it.strippedParamsCount + sanitized.strippedParamsCount,
                isLoading = true,
            )
        }
        tab.session.loadUri(sanitized.url)
    }

    private fun attachDelegates(tabId: String, session: GeckoSession) {
        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                val cleanTitle = title?.trim().orEmpty()
                if (cleanTitle.isNotEmpty()) {
                    updateTab(tabId) { it.copy(title = cleanTitle) }
                }
            }

            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                if (tabId == activeTabId) {
                    isFullScreen = fullScreen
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

    private fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index != -1) {
            tabs[index] = transform(tabs[index])
        }
    }
}
