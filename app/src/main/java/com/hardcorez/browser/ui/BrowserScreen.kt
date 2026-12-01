package com.hardcorez.browser.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.hardcorez.browser.R
import com.hardcorez.browser.browser.BrowserController
import com.hardcorez.browser.browser.BrowserTab
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.engine.UrlSanitizer
import com.hardcorez.browser.ui.theme.LocalHardcorezExtraColors
import kotlinx.coroutines.launch
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

private data class QuickBookmark(
    val label: String,
    val url: String,
)

private val QuickBookmarks = listOf(
    QuickBookmark("DuckDuckGo", "https://duckduckgo.com"),
    QuickBookmark("Wikipedia", "https://id.wikipedia.org"),
    QuickBookmark("Cover Your Tracks", "https://coveryourtracks.eff.org"),
    QuickBookmark("PrivacyTests", "https://privacytests.org"),
)

@Composable
fun BrowserScreen(controller: BrowserController) {
    val activeTab = controller.activeTab
    val activeMode = controller.activeMode
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var isEditingUrl by remember { mutableStateOf(false) }
    var addressField by remember { mutableStateOf(TextFieldValue("")) }
    var showShieldSheet by remember { mutableStateOf(false) }
    var showTabsSheet by remember { mutableStateOf(false) }
    var showBurnConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab.id, activeTab.url, isEditingUrl) {
        if (!isEditingUrl) {
            addressField = TextFieldValue(activeTab.url)
        }
    }

    val pendingPopupUrl = controller.pendingBlockedPopupUrl
    LaunchedEffect(pendingPopupUrl) {
        if (pendingPopupUrl != null) {
            controller.consumeBlockedPopupPrompt()
            val result = snackbarHostState.showSnackbar(
                message = "Pop-up diblokir",
                actionLabel = "Buka",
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

    BackHandler(
        enabled = controller.isFullScreen || isEditingUrl || activeTab.canGoBack || activeTab.url.isNotBlank(),
    ) {
        when {
            controller.isFullScreen -> controller.exitFullScreen()
            isEditingUrl -> {
                isEditingUrl = false
                focusManager.clearFocus()
            }
            else -> controller.goBack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (activeTab.url.isBlank()) {
                    StartPage(
                        activeMode = activeMode,
                        onSelectMode = controller::switchMode,
                        onOpenUrl = { url ->
                            isEditingUrl = false
                            controller.navigate(url)
                        },
                    )
                } else {
                    GeckoSessionViewport(
                        session = activeTab.session,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (!controller.isFullScreen) {
                BottomBrowserDock(
                    activeTab = activeTab,
                    activeMode = activeMode,
                    tabCount = controller.tabs.size,
                    isEditingUrl = isEditingUrl,
                    addressField = addressField,
                    onAddressChange = { addressField = it },
                    onStartEditing = {
                        addressField = TextFieldValue(
                            text = activeTab.url,
                            selection = TextRange(0, activeTab.url.length),
                        )
                        isEditingUrl = true
                    },
                    onCancelEditing = {
                        isEditingUrl = false
                        focusManager.clearFocus()
                    },
                    onSubmitUrl = {
                        val query = addressField.text
                        isEditingUrl = false
                        focusManager.clearFocus()
                        controller.navigate(query)
                    },
                    onOpenShield = { showShieldSheet = true },
                    onReloadOrStop = controller::reloadOrStop,
                    onBack = controller::goBack,
                    onForward = controller::goForward,
                    onToggleMode = {
                        val next = if (activeMode == PrivacyMode.BALANCED) {
                            PrivacyMode.HARDCORE
                        } else {
                            PrivacyMode.BALANCED
                        }
                        controller.switchMode(next)
                    },
                    onOpenTabs = { showTabsSheet = true },
                    onBurnClick = { showBurnConfirm = true },
                )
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
            onSelectMode = controller::switchMode,
            onToggleHttpsOnly = controller::toggleHttpsOnly,
            onToggleBlockPopups = controller::toggleBlockPopups,
            onToggleDesktopMode = controller::toggleDesktopMode,
            onToggleJavascript = controller::toggleJavascript,
            onRetryUBlock = controller::retryInstallUBlock,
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
                showBurnConfirm = true
            },
            onDismiss = { showTabsSheet = false },
        )
    }

    if (showBurnConfirm) {
        AlertDialog(
            onDismissRequest = { showBurnConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { Text("Musnahkan semua sesi?") },
            text = {
                Text("Semua tab, cookie, cache, dan riwayat sementara akan dihapus seketika.")
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        showBurnConfirm = false
                        controller.burnAll {
                            scope.launch {
                                snackbarHostState.showSnackbar("Semua tab & data berhasil dimusnahkan")
                            }
                        }
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Bakar Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBurnConfirm = false }) {
                    Text("Batal")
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartPage(
    activeMode: PrivacyMode,
    onSelectMode: (PrivacyMode) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(48.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_brand_orbit_void),
                    contentDescription = "Logo HardcorezBrowser",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column {
                Text(
                    text = "HardcorezBrowser",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = if (activeMode == PrivacyMode.HARDCORE) {
                        "Mode Ekstrem aktif"
                    } else {
                        "Mode Seimbang aktif"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ModeSegmentedSelector(
                selectedMode = activeMode,
                onSelectMode = onSelectMode,
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = activeMode.shortSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Uji Privasi & Akses Cepat",
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickBookmarks.forEach { bookmark ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onOpenUrl(bookmark.url) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = bookmark.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBrowserDock(
    activeTab: BrowserTab,
    activeMode: PrivacyMode,
    tabCount: Int,
    isEditingUrl: Boolean,
    addressField: TextFieldValue,
    onAddressChange: (TextFieldValue) -> Unit,
    onStartEditing: () -> Unit,
    onCancelEditing: () -> Unit,
    onSubmitUrl: () -> Unit,
    onOpenShield: () -> Unit,
    onReloadOrStop: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onToggleMode: () -> Unit,
    onOpenTabs: () -> Unit,
    onBurnClick: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingUrl) {
        if (isEditingUrl) {
            focusRequester.requestFocus()
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (activeTab.isLoading) {
                LinearProgressIndicator(
                    progress = { (activeTab.progress.coerceIn(5, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                                Badge {
                                    Text(
                                        text = if (activeTab.blockedCount > 99) "99+" else activeTab.blockedCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                    )
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = "Perisai privasi",
                            tint = if (activeMode == PrivacyMode.HARDCORE) {
                                extraColors.shieldHardcore
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isEditingUrl) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(enabled = !isEditingUrl) { onStartEditing() },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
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
                                value = addressField,
                                onValueChange = onAddressChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go,
                                ),
                                keyboardActions = KeyboardActions(onGo = { onSubmitUrl() }),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester),
                            )
                            if (addressField.text.isNotEmpty()) {
                                IconButton(
                                    onClick = { onAddressChange(TextFieldValue("")) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Hapus teks alamat",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = if (activeTab.url.isBlank()) {
                                    "Cari atau ketik alamat..."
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
                        }
                    }
                }

                IconButton(
                    onClick = if (isEditingUrl) onCancelEditing else onReloadOrStop,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = when {
                            isEditingUrl -> Icons.Outlined.Close
                            activeTab.isLoading -> Icons.Outlined.Close
                            else -> Icons.Outlined.Refresh
                        },
                        contentDescription = when {
                            isEditingUrl -> "Batal ketik alamat"
                            activeTab.isLoading -> "Hentikan muat halaman"
                            else -> "Muat ulang halaman"
                        },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 8.dp),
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
                        contentDescription = "Kembali",
                    )
                }

                IconButton(
                    onClick = onForward,
                    enabled = activeTab.canGoForward,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Maju",
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (activeMode == PrivacyMode.HARDCORE) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onToggleMode() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (activeMode == PrivacyMode.HARDCORE) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Shield
                            },
                            contentDescription = "Ganti mode privasi",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = activeMode.title,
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
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.8.dp, MaterialTheme.colorScheme.onSurface),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tabCount.coerceAtMost(99).toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                ),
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
                        contentDescription = "Musnahkan semua tab dan data",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
