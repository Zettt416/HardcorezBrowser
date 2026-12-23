package com.hardcorez.browser.ui

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.hardcorez.browser.R
import com.hardcorez.browser.browser.AddressBarPosition
import com.hardcorez.browser.browser.BookmarkItem
import com.hardcorez.browser.browser.BrowserController
import com.hardcorez.browser.browser.BrowserDataCodec
import com.hardcorez.browser.browser.BrowserTab
import com.hardcorez.browser.browser.DohProvider
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.engine.TorState
import com.hardcorez.browser.engine.TorStatus
import com.hardcorez.browser.engine.UBlockStatus
import com.hardcorez.browser.engine.UrlSanitizer
import com.hardcorez.browser.ui.i18n.LocalAppStrings
import com.hardcorez.browser.ui.theme.HardcorezMotion
import com.hardcorez.browser.ui.theme.HardcorezRadii
import com.hardcorez.browser.ui.theme.LocalHardcorezExtraColors
import kotlinx.coroutines.launch
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

@Composable
fun BrowserScreen(controller: BrowserController) {
    val activeTab = controller.activeTab
    val activeMode = controller.activeMode
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    var isEditingUrl by remember { mutableStateOf(false) }
    val addressState = rememberTextFieldState()
    var showShieldSheet by remember { mutableStateOf(false) }
    var showTabsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showGuideSheet by remember { mutableStateOf(false) }
    var showLibrarySheet by remember { mutableStateOf(false) }
    var libraryInitialTab by remember { mutableIntStateOf(0) }
    var showDownloadsSheet by remember { mutableStateOf(false) }
    var showBurnConfirm by remember { mutableStateOf(false) }
    var lastTorState by remember { mutableStateOf(controller.torStatus.state) }

    LaunchedEffect(controller.torStatus.state) {
        val current = controller.torStatus.state
        if (lastTorState != TorState.CONNECTED && current == TorState.CONNECTED) {
            snackbarHostState.showSnackbar(s.torConnectedBannerMsg)
        }
        lastTorState = current
    }

    val executeBurn: () -> Unit = {
        controller.burnAll {
            scope.launch {
                snackbarHostState.showSnackbar(s.burnDoneMsg)
            }
        }
    }
    val triggerBurn: () -> Unit = {
        if (controller.settings.confirmBeforeBurn) {
            showBurnConfirm = true
        } else {
            executeBurn()
        }
    }
    val showToast: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(activeTab.id, activeTab.url, isEditingUrl) {
        if (!isEditingUrl) {
            addressState.setTextAndPlaceCursorAtEnd(activeTab.url)
        }
    }

    val pendingPopupUrl = controller.pendingBlockedPopupUrl
    LaunchedEffect(pendingPopupUrl) {
        if (pendingPopupUrl != null) {
            controller.consumeBlockedPopupPrompt()
            val result = snackbarHostState.showSnackbar(
                message = s.popupBlockedMsg,
                actionLabel = s.popupOpenAction,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                controller.openTab(
                    mode = controller.activeMode,
                    initialUrl = pendingPopupUrl,
                    select = true,
                )
            }
        }
    }

    val pendingDownloadNotice = controller.pendingDownloadNotice
    LaunchedEffect(pendingDownloadNotice) {
        if (pendingDownloadNotice != null) {
            controller.consumeDownloadNotice()
            val result = snackbarHostState.showSnackbar(
                message = s.formatDownloadNotice(
                    fileName = pendingDownloadNotice.fileName,
                    failed = pendingDownloadNotice.failed,
                    blockedByTor = pendingDownloadNotice.blockedByTor,
                ),
                actionLabel = s.viewAction,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                showDownloadsSheet = true
            }
        }
    }

    BackHandler(
        enabled = controller.isFullScreen ||
            controller.isFindingInPage ||
            isEditingUrl ||
            activeTab.canGoBack ||
            activeTab.url.isNotBlank(),
    ) {
        when {
            controller.isFullScreen -> controller.exitFullScreen()
            controller.isFindingInPage -> controller.closeFindInPage()
            isEditingUrl -> {
                isEditingUrl = false
                focusManager.clearFocus()
            }
            else -> controller.goBack()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                    actionColor = extraColors.brandAccent,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (controller.isFullScreen) {
                        Modifier
                    } else {
                        Modifier.padding(innerPadding).imePadding()
                    }
                ),
        ) {
            val startEditingUrl: () -> Unit = {
                addressState.edit {
                    replace(0, length, activeTab.url)
                    selection = TextRange(0, length)
                }
                isEditingUrl = true
            }
            val cancelEditingUrl: () -> Unit = {
                isEditingUrl = false
                focusManager.clearFocus()
            }
            val submitUrl: () -> Unit = {
                val query = addressState.text.toString()
                isEditingUrl = false
                focusManager.clearFocus()
                controller.navigate(query)
            }
            val toggleMode: () -> Unit = {
                val next = if (activeMode == PrivacyMode.BALANCED) {
                    PrivacyMode.HARDCORE
                } else {
                    PrivacyMode.BALANCED
                }
                controller.switchMode(next)
            }
            val barPosition = controller.settings.addressBarPosition
            val suggestions = if (isEditingUrl && !controller.isFullScreen) {
                controller.searchSuggestions(addressState.text.toString())
            } else {
                emptyList()
            }
            val openSuggestion: (String) -> Unit = { url ->
                isEditingUrl = false
                focusManager.clearFocus()
                controller.navigate(url)
            }

            if (!controller.isFullScreen && barPosition == AddressBarPosition.TOP) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AddressBarStrip(
                            activeTab = activeTab,
                            activeMode = activeMode,
                            isEditingUrl = isEditingUrl,
                            addressState = addressState,
                            progressAtTop = false,
                            onStartEditing = startEditingUrl,
                            onCancelEditing = cancelEditingUrl,
                            onSubmitUrl = submitUrl,
                            onOpenShield = { showShieldSheet = true },
                            onReloadOrStop = controller::reloadOrStop,
                            onOpenMenu = { showMenuSheet = true },
                        )
                        if (suggestions.isNotEmpty()) {
                            UrlSuggestionsPanel(
                                suggestions = suggestions,
                                onSelectSuggestion = openSuggestion,
                            )
                        }
                    }
                }
            }

            if (!controller.isFullScreen && (controller.torStatus.state == TorState.STARTING || controller.torStatus.state == TorState.ERROR)) {
                TorFailClosedBanner(
                    torStatus = controller.torStatus,
                    onRetry = controller::retryTor,
                    onTurnOff = { controller.setTorEnabled(false) },
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (activeTab.url.isBlank()) {
                    StartPage(
                        activeMode = activeMode,
                        uBlockStatus = controller.uBlockStatus,
                        dohProvider = controller.settings.dohProvider,
                        torStatus = controller.torStatus,
                        showQuickBookmarks = controller.settings.showQuickBookmarks,
                        bookmarks = controller.bookmarks.take(6),
                        tabCount = controller.tabs.size,
                        totalBlocked = controller.tabs.sumOf { it.blockedCount },
                        totalStripped = controller.tabs.sumOf { it.strippedParamsCount },
                        onSelectMode = controller::switchMode,
                        onOpenUrl = openSuggestion,
                        onOpenLibrary = {
                            libraryInitialTab = 0
                            showLibrarySheet = true
                        },
                        onOpenSettings = { showSettingsSheet = true },
                    )
                } else {
                    GeckoSessionViewport(
                        session = activeTab.session,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (!controller.isFullScreen) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (controller.isFindingInPage) {
                            FindInPageBar(
                                matchCurrent = controller.findMatchCurrent,
                                matchTotal = controller.findMatchTotal,
                                onQueryChange = controller::updateFindQuery,
                                onPrevious = controller::findPrevious,
                                onNext = controller::findNext,
                                onClose = controller::closeFindInPage,
                            )
                        }
                        if (barPosition == AddressBarPosition.BOTTOM) {
                            if (suggestions.isNotEmpty()) {
                                UrlSuggestionsPanel(
                                    suggestions = suggestions,
                                    onSelectSuggestion = openSuggestion,
                                )
                            }
                            AddressBarStrip(
                                activeTab = activeTab,
                                activeMode = activeMode,
                                isEditingUrl = isEditingUrl,
                                addressState = addressState,
                                progressAtTop = true,
                                onStartEditing = startEditingUrl,
                                onCancelEditing = cancelEditingUrl,
                                onSubmitUrl = submitUrl,
                                onOpenShield = { showShieldSheet = true },
                                onReloadOrStop = controller::reloadOrStop,
                                onOpenMenu = { showMenuSheet = true },
                            )
                        }
                        NavActionStrip(
                            activeTab = activeTab,
                            activeMode = activeMode,
                            tabCount = controller.tabs.size,
                            showTopDivider = barPosition == AddressBarPosition.TOP,
                            onBack = controller::goBack,
                            onForward = controller::goForward,
                            onToggleMode = toggleMode,
                            onOpenTabs = { showTabsSheet = true },
                            onBurnClick = triggerBurn,
                        )
                    }
                }
            }
        }
    }

    if (showShieldSheet) {
        ShieldSheet(
            activeMode = activeMode,
            activeTab = activeTab,
            httpsOnlyEnabled = controller.httpsOnlyEnabled,
            blockPopupsEnabled = controller.blockPopupsEnabled,
            uBlockStatus = controller.uBlockStatus,
            dohProvider = controller.settings.dohProvider,
            torStatus = controller.torStatus,
            onSelectMode = controller::switchMode,
            onToggleHttpsOnly = controller::toggleHttpsOnly,
            onToggleBlockPopups = controller::toggleBlockPopups,
            onToggleDesktopMode = controller::toggleDesktopMode,
            onToggleJavascript = controller::toggleJavascript,
            onRetryUBlock = controller::retryInstallUBlock,
            onToggleTor = controller::setTorEnabled,
            onRetryTor = controller::retryTor,
            onNewTorIdentity = {
                controller.requestNewTorIdentity { ok ->
                    showToast(if (ok) s.torNewCircuitDoneMsg else s.torNewCircuitFailedMsg)
                }
            },
            onOpenSettings = {
                showShieldSheet = false
                showSettingsSheet = true
            },
            onDismiss = { showShieldSheet = false },
        )
    }

    if (showTabsSheet) {
        TabsSheet(
            tabs = controller.tabs,
            activeTabId = activeTab.id,
            onSelectTab = controller::selectTab,
            onCloseTab = controller::closeTab,
            onNewTab = { mode -> controller.openTab(mode = mode) },
            onBurnAll = {
                showTabsSheet = false
                triggerBurn()
            },
            onDismiss = { showTabsSheet = false },
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            settings = controller.settings,
            onUpdateSettings = controller::updateSettings,
            onResetDefaults = controller::resetSettings,
            onDismiss = { showSettingsSheet = false },
        )
    }

    if (showMenuSheet) {
        val hasPage = activeTab.url.isNotBlank()
        BrowserMenuSheet(
            activeMode = activeMode,
            pageTitle = s.resolveTabTitle(activeTab.title, activeTab.mode),
            pageUrl = activeTab.url,
            hasActivePage = hasPage,
            isBookmarked = controller.isBookmarked(activeTab.url),
            desktopMode = activeTab.desktopMode,
            bookmarkCount = controller.bookmarks.size,
            historyCount = controller.history.size,
            downloadCount = controller.downloads.size,
            onToggleBookmark = {
                val added = controller.toggleBookmarkForActiveTab()
                showToast(if (added) s.bookmarkAddedMsg else s.bookmarkRemovedMsg)
            },
            onCopyUrl = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("URL", activeTab.url))
                showToast(s.linkCopiedMsg)
            },
            onShareUrl = {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, s.resolveTabTitle(activeTab.title, activeTab.mode))
                    putExtra(Intent.EXTRA_TEXT, activeTab.url)
                }
                context.startActivity(Intent.createChooser(sendIntent, s.shareChooserTitle))
            },
            onFindInPage = controller::openFindInPage,
            onOpenLibrary = {
                libraryInitialTab = 0
                showLibrarySheet = true
            },
            onOpenDownloads = { showDownloadsSheet = true },
            onToggleDesktopMode = controller::toggleDesktopMode,
            onOpenGuide = { showGuideSheet = true },
            onOpenSettings = { showSettingsSheet = true },
            onDismiss = { showMenuSheet = false },
        )
    }

    if (showGuideSheet) {
        GuideSheet(onDismiss = { showGuideSheet = false })
    }

    if (showLibrarySheet) {
        LibrarySheet(
            initialTab = libraryInitialTab,
            bookmarks = controller.bookmarks,
            history = controller.history,
            activePageUrl = activeTab.url,
            activePageBookmarked = controller.isBookmarked(activeTab.url),
            onBookmarkCurrentPage = {
                controller.toggleBookmarkForActiveTab()
                showToast(s.bookmarkAddedMsg)
            },
            onOpenUrl = { url -> controller.navigate(url) },
            onOpenInNewTab = { url ->
                controller.openTab(mode = activeMode, initialUrl = url, select = true)
            },
            onRemoveBookmark = controller::removeBookmark,
            onRemoveHistory = controller::removeHistoryItem,
            onClearHistory = controller::clearHistory,
            onDismiss = { showLibrarySheet = false },
        )
    }

    if (showDownloadsSheet) {
        DownloadsSheet(
            downloads = controller.downloads,
            onOpenSystemDownloads = {
                runCatching {
                    context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
                }.onFailure {
                    showToast(s.downloadsOpenErrorMsg)
                }
            },
            onClearList = controller::clearDownloadHistory,
            onDismiss = { showDownloadsSheet = false },
        )
    }

    if (showBurnConfirm) {
        AlertDialog(
            onDismissRequest = { showBurnConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(HardcorezRadii.Card),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp),
                )
            },
            title = {
                Text(
                    text = s.burnTitle,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = s.burnMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        showBurnConfirm = false
                        executeBurn()
                    },
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(s.burnConfirmAction)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showBurnConfirm = false },
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(s.cancelAction)
                }
            },
        )
    }
}

@Composable
private fun GeckoSessionViewport(
    session: GeckoSession,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            GeckoView(context).apply {
                setSession(session)
            }
        },
        update = { geckoView ->
            if (geckoView.session !== session) {
                geckoView.releaseSession()
                geckoView.setSession(session)
            }
        },
        onRelease = { geckoView ->
            geckoView.releaseSession()
        },
    )
}

@Composable
private fun TorFailClosedBanner(
    torStatus: TorStatus,
    onRetry: () -> Unit,
    onTurnOff: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val isError = torStatus.state == TorState.ERROR

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatusDot(
                    color = if (isError) MaterialTheme.colorScheme.error else extraColors.warning,
                )
                Text(
                    text = if (isError) {
                        s.torErrorSubtitle
                    } else {
                        s.torStartingSubtitle(torStatus.bootstrapProgress)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (isError) {
                    TextButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(HardcorezRadii.Nested),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(s.torRetryAction)
                    }
                }
                TextButton(
                    onClick = onTurnOff,
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = s.torTurnOffAction,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!isError) {
                if (torStatus.bootstrapProgress > 0) {
                    LinearProgressIndicator(
                        progress = { (torStatus.bootstrapProgress / 100f).coerceIn(0f, 1f) },
                        color = extraColors.brandAccent,
                        trackColor = extraColors.surfaceTrough,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                    )
                } else {
                    LinearProgressIndicator(
                        color = extraColors.brandAccent,
                        trackColor = extraColors.surfaceTrough,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                    )
                }
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
            }
        }
    }
}

@Composable
private fun StartPage(
    activeMode: PrivacyMode,
    uBlockStatus: UBlockStatus,
    dohProvider: DohProvider,
    torStatus: TorStatus,
    showQuickBookmarks: Boolean,
    bookmarks: List<BookmarkItem>,
    tabCount: Int,
    totalBlocked: Int,
    totalStripped: Int,
    onSelectMode: (PrivacyMode) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val scrollState = rememberScrollState()

    val statusDotColor by animateColorAsState(
        targetValue = when {
            torStatus.state == TorState.CONNECTED -> extraColors.shieldVerified
            torStatus.state == TorState.STARTING -> extraColors.warning
            torStatus.state == TorState.ERROR -> MaterialTheme.colorScheme.error
            activeMode == PrivacyMode.HARDCORE -> extraColors.brandAccent
            uBlockStatus == UBlockStatus.FAILED -> MaterialTheme.colorScheme.error
            uBlockStatus == UBlockStatus.INSTALLING -> extraColors.warning
            else -> extraColors.shieldVerified
        },
        animationSpec = tween(HardcorezMotion.FastMs),
        label = "startStatusDot",
    )
    val postureBorderColor by animateColorAsState(
        targetValue = if (activeMode == PrivacyMode.HARDCORE) {
            extraColors.brandAccent.copy(alpha = 0.45f)
        } else {
            extraColors.hairline
        },
        animationSpec = tween(HardcorezMotion.StandardMs),
        label = "postureBorder",
    )

    val statusLine = when {
        torStatus.state == TorState.CONNECTED -> s.statusTorConnected
        torStatus.state == TorState.STARTING -> s.statusTorConnecting(torStatus.bootstrapProgress)
        torStatus.state == TorState.ERROR -> s.statusTorError
        activeMode == PrivacyMode.HARDCORE -> s.statusHardcore
        uBlockStatus == UBlockStatus.ACTIVE -> s.statusUBlockActive
        uBlockStatus == UBlockStatus.INSTALLING -> s.statusUBlockInstalling
        else -> s.statusUBlockFailed
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .heightIn(min = viewportHeight)
                .padding(start = 24.dp, end = 24.dp, top = 36.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(HardcorezRadii.Card),
                    border = BorderStroke(1.dp, extraColors.hairline),
                    modifier = Modifier.size(56.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_logo),
                        contentDescription = s.brandLogoDesc,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "HardcorezBrowser",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusDot(color = statusDotColor)
                        Text(
                            text = statusLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = s.settingsLabel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Surface(
                    shape = RoundedCornerShape(HardcorezRadii.Card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, postureBorderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PostureMetric(
                                value = totalBlocked.toString(),
                                label = s.metricTrackers,
                                modifier = Modifier.weight(1f),
                            )
                            PostureMetricDivider(extraColors.hairline)
                            PostureMetric(
                                value = totalStripped.toString(),
                                label = s.metricParams,
                                modifier = Modifier.weight(1f),
                            )
                            PostureMetricDivider(extraColors.hairline)
                            PostureMetric(
                                value = tabCount.toString(),
                                label = s.metricTabs,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        HorizontalDivider(color = extraColors.hairline)

                        ModeSegmentedSelector(
                            selectedMode = activeMode,
                            onSelectMode = onSelectMode,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InlineCapabilityStatus(
                                dotColor = when (uBlockStatus) {
                                    UBlockStatus.ACTIVE -> extraColors.shieldVerified
                                    UBlockStatus.INSTALLING -> extraColors.warning
                                    UBlockStatus.FAILED -> MaterialTheme.colorScheme.error
                                },
                                label = s.capUBlock,
                                modifier = Modifier.weight(1f),
                            )
                            InlineCapabilityStatus(
                                dotColor = when {
                                    torStatus.state == TorState.CONNECTED -> extraColors.shieldVerified
                                    torStatus.state == TorState.STARTING -> extraColors.warning
                                    torStatus.state == TorState.ERROR -> MaterialTheme.colorScheme.error
                                    dohProvider.isEnabled -> extraColors.shieldVerified
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                },
                                label = if (torStatus.state != TorState.OFF) s.capTor else s.capDoh,
                                modifier = Modifier.weight(1f),
                            )
                            InlineCapabilityStatus(
                                dotColor = if (activeMode == PrivacyMode.HARDCORE) {
                                    extraColors.brandAccent
                                } else {
                                    extraColors.shieldVerified
                                },
                                label = if (activeMode == PrivacyMode.HARDCORE) {
                                    s.capAntiCapture
                                } else {
                                    s.capEtpStandard
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (showQuickBookmarks) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.quickAccessTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() },
                            )
                            TextButton(
                                onClick = onOpenLibrary,
                                shape = RoundedCornerShape(HardcorezRadii.Nested),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = s.libraryActionLabel,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (bookmarks.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(HardcorezRadii.Control),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extraColors.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenLibrary),
                            ) {
                                Text(
                                    text = s.emptyBookmarksHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                bookmarks.chunked(2).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        rowItems.forEach { bookmark ->
                                            QuickBookmarkTile(
                                                bookmark = bookmark,
                                                onClick = { onOpenUrl(bookmark.url) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostureMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun PostureMetricDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(color),
    )
}

@Composable
private fun InlineCapabilityStatus(
    dotColor: Color,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        StatusDot(color = dotColor)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickBookmarkTile(
    bookmark: BookmarkItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = LocalHardcorezExtraColors.current
    Surface(
        shape = RoundedCornerShape(HardcorezRadii.Control),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extraColors.hairline),
        modifier = modifier
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = BrowserDataCodec.badgeFor(bookmark.title, bookmark.url),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookmark.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = UrlSanitizer.displayHost(bookmark.url),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AddressBarStrip(
    activeTab: BrowserTab,
    activeMode: PrivacyMode,
    isEditingUrl: Boolean,
    addressState: TextFieldState,
    progressAtTop: Boolean,
    onStartEditing: () -> Unit,
    onCancelEditing: () -> Unit,
    onSubmitUrl: () -> Unit,
    onOpenShield: () -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingUrl) {
        if (isEditingUrl) {
            focusRequester.requestFocus()
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (activeTab.progress.coerceIn(5, 100)) / 100f,
        animationSpec = tween(HardcorezMotion.FastMs),
        label = "dockProgress",
    )
    val urlBorderColor by animateColorAsState(
        targetValue = when {
            isEditingUrl && activeMode == PrivacyMode.HARDCORE -> extraColors.brandAccent
            isEditingUrl -> MaterialTheme.colorScheme.primary
            activeMode == PrivacyMode.HARDCORE -> extraColors.brandAccent.copy(alpha = 0.55f)
            else -> extraColors.hairline
        },
        animationSpec = tween(HardcorezMotion.FastMs),
        label = "urlBorder",
    )

    val progressSlot: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
        ) {
            if (activeTab.isLoading) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = if (activeMode == PrivacyMode.HARDCORE) {
                        extraColors.brandAccent
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    trackColor = extraColors.surfaceTrough,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                HorizontalDivider(color = extraColors.hairline)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (progressAtTop) {
            progressSlot()
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onOpenShield,
                modifier = Modifier.size(48.dp),
            ) {
                BadgedBox(
                    badge = {
                        if (activeTab.blockedCount > 0) {
                            Badge(
                                containerColor = if (activeMode == PrivacyMode.HARDCORE) {
                                    extraColors.brandAccent
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                contentColor = if (activeMode == PrivacyMode.HARDCORE) {
                                    extraColors.onBrandAccent
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                            ) {
                                Text(
                                    text = if (activeTab.blockedCount > 99) "99+" else activeTab.blockedCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = s.shieldDesc,
                        tint = if (activeMode == PrivacyMode.HARDCORE) {
                            extraColors.shieldHardcore
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Control),
                color = extraColors.surfaceTrough,
                border = BorderStroke(if (isEditingUrl) 1.5.dp else 1.dp, urlBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable(enabled = !isEditingUrl) { onStartEditing() },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val leadingIcon = when {
                        isEditingUrl || activeTab.url.isBlank() -> Icons.Outlined.Search
                        activeTab.isSecure -> Icons.Outlined.Lock
                        else -> Icons.Outlined.WarningAmber
                    }
                    val leadingTint = when {
                        isEditingUrl || activeTab.url.isBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
                        activeTab.isSecure -> extraColors.shieldVerified
                        else -> extraColors.warning
                    }

                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = leadingTint,
                        modifier = Modifier.size(18.dp),
                    )

                    if (isEditingUrl) {
                        BasicTextField(
                            state = addressState,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(
                                if (activeMode == PrivacyMode.HARDCORE) {
                                    extraColors.brandAccent
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Go,
                            ),
                            onKeyboardAction = { onSubmitUrl() },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                        )
                        if (addressState.text.isNotEmpty()) {
                            IconButton(
                                onClick = { addressState.edit { replace(0, length, "") } },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = s.clearUrlDesc,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = if (activeTab.url.isBlank()) {
                                s.urlPlaceholder
                            } else {
                                UrlSanitizer.displayHost(activeTab.url)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (activeTab.url.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (activeTab.url.isNotBlank()) {
                            IconButton(
                                onClick = onReloadOrStop,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = if (activeTab.isLoading) {
                                        Icons.Outlined.Close
                                    } else {
                                        Icons.Outlined.Refresh
                                    },
                                    contentDescription = if (activeTab.isLoading) {
                                        s.stopLoadingDesc
                                    } else {
                                        s.reloadDesc
                                    },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = if (isEditingUrl) onCancelEditing else onOpenMenu,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = if (isEditingUrl) Icons.Outlined.Close else Icons.Outlined.MoreVert,
                    contentDescription = if (isEditingUrl) s.cancelEditDesc else s.menuDesc,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (!progressAtTop) {
            progressSlot()
        }
    }
}

@Composable
private fun UrlSuggestionsPanel(
    suggestions: List<Pair<String, String>>,
    onSelectSuggestion: (String) -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        suggestions.forEach { (title, url) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onSelectSuggestion(url) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = UrlSanitizer.displayHost(url),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(color = extraColors.hairline)
        }
    }
}

@Composable
private fun FindInPageBar(
    matchCurrent: Int,
    matchTotal: Int,
    onQueryChange: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val findState = rememberTextFieldState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    LaunchedEffect(findState.text) {
        onQueryChange(findState.text.toString())
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = extraColors.hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Nested),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (findState.text.isEmpty()) {
                            Text(
                                text = s.findInPagePlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            state = findState,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                        )
                    }
                    if (findState.text.isNotEmpty()) {
                        Text(
                            text = "$matchCurrent/$matchTotal",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            IconButton(
                onClick = onPrevious,
                enabled = matchTotal > 0,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = s.findPrevDesc,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onNext,
                enabled = matchTotal > 0,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = s.findNextDesc,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = s.findCloseDesc,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun NavActionStrip(
    activeTab: BrowserTab,
    activeMode: PrivacyMode,
    tabCount: Int,
    showTopDivider: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onToggleMode: () -> Unit,
    onOpenTabs: () -> Unit,
    onBurnClick: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val modePillBg by animateColorAsState(
        targetValue = if (activeMode == PrivacyMode.HARDCORE) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            extraColors.surfaceTrough
        },
        animationSpec = tween(HardcorezMotion.StandardMs),
        label = "modePillBg",
    )
    val modePillBorder by animateColorAsState(
        targetValue = if (activeMode == PrivacyMode.HARDCORE) {
            extraColors.brandAccent.copy(alpha = 0.55f)
        } else {
            extraColors.hairline
        },
        animationSpec = tween(HardcorezMotion.StandardMs),
        label = "modePillBorder",
    )
    val modeDotColor by animateColorAsState(
        targetValue = if (activeMode == PrivacyMode.HARDCORE) {
            extraColors.brandAccent
        } else {
            extraColors.shieldVerified
        },
        animationSpec = tween(HardcorezMotion.FastMs),
        label = "modeDotColor",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showTopDivider) {
            HorizontalDivider(color = extraColors.hairline)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                enabled = activeTab.canGoBack || activeTab.url.isNotBlank(),
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.backDesc,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(
                onClick = onForward,
                enabled = activeTab.canGoForward,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = s.forwardDesc,
                    modifier = Modifier.size(22.dp),
                )
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Nested),
                color = modePillBg,
                border = BorderStroke(1.dp, modePillBorder),
                modifier = Modifier
                    .height(48.dp)
                    .clickable { onToggleMode() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusDot(color = modeDotColor)
                    Text(
                        text = s.modeTitle(activeMode),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            IconButton(
                onClick = onOpenTabs,
                modifier = Modifier.size(48.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(HardcorezRadii.Stamp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(22.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = tabCount.coerceAtMost(99).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            IconButton(
                onClick = onBurnClick,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = s.burnDesc,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
