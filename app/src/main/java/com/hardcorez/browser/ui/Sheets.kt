package com.hardcorez.browser.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CodeOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Https
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnLock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hardcorez.browser.browser.AddressBarPosition
import com.hardcorez.browser.browser.AppLanguage
import com.hardcorez.browser.browser.BookmarkItem
import com.hardcorez.browser.browser.BrowserDataCodec
import com.hardcorez.browser.browser.BrowserSettings
import com.hardcorez.browser.browser.BrowserTab
import com.hardcorez.browser.browser.DohProvider
import com.hardcorez.browser.browser.DownloadItem
import com.hardcorez.browser.browser.HistoryItem
import com.hardcorez.browser.browser.SearchEngine
import com.hardcorez.browser.browser.ThemePreference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.engine.TorState
import com.hardcorez.browser.engine.TorStatus
import com.hardcorez.browser.engine.UBlockStatus
import com.hardcorez.browser.engine.UrlSanitizer
import com.hardcorez.browser.ui.i18n.LocalAppStrings
import com.hardcorez.browser.ui.theme.HardcorezMotion
import com.hardcorez.browser.ui.theme.HardcorezRadii
import com.hardcorez.browser.ui.theme.LocalHardcorezExtraColors

private val SheetScrimColor = Color(0xBF050508)

@Composable
internal fun StatusDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun SheetDragHandle() {
    val extraColors = LocalHardcorezExtraColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(extraColors.controlBorder.copy(alpha = 0.45f)),
        )
    }
}

@Composable
private fun hardcorezSwitchColors(): SwitchColors {
    val extraColors = LocalHardcorezExtraColors.current
    return SwitchDefaults.colors(
        checkedThumbColor = extraColors.onBrandAccent,
        checkedTrackColor = extraColors.brandAccent,
        checkedBorderColor = extraColors.brandAccent,
        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
        uncheckedTrackColor = MaterialTheme.colorScheme.surface,
        uncheckedBorderColor = extraColors.controlBorder,
        disabledCheckedThumbColor = extraColors.onBrandAccent.copy(alpha = 0.7f),
        disabledCheckedTrackColor = extraColors.brandAccent.copy(alpha = 0.55f),
        disabledUncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
        disabledUncheckedTrackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShieldSheet(
    activeMode: PrivacyMode,
    activeTab: BrowserTab,
    httpsOnlyEnabled: Boolean,
    blockPopupsEnabled: Boolean,
    uBlockStatus: UBlockStatus,
    dohProvider: DohProvider,
    torStatus: TorStatus,
    onSelectMode: (PrivacyMode) -> Unit,
    onToggleHttpsOnly: () -> Unit,
    onToggleBlockPopups: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleJavascript: () -> Unit,
    onRetryUBlock: () -> Unit,
    onToggleTor: (Boolean) -> Unit,
    onRetryTor: () -> Unit,
    onNewTorIdentity: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val modeDotColor by animateColorAsState(
        targetValue = if (activeMode == PrivacyMode.HARDCORE) {
            extraColors.shieldHardcore
        } else {
            extraColors.shieldVerified
        },
        animationSpec = tween(HardcorezMotion.FastMs),
        label = "shieldModeDot",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.shieldTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = if (activeTab.url.isBlank()) {
                            s.shieldReadySubtitle
                        } else {
                            UrlSanitizer.displayHost(activeTab.url)
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(HardcorezRadii.Stamp),
                        color = extraColors.surfaceTrough,
                        border = BorderStroke(1.dp, extraColors.hairline),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusDot(color = modeDotColor)
                            Text(
                                text = s.modeTitle(activeMode),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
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
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            ModeSegmentedSelector(
                selectedMode = activeMode,
                onSelectMode = onSelectMode,
            )

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatCell(
                        label = s.metricTrackers,
                        value = activeTab.blockedCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    StatDivider(extraColors.hairline)
                    StatCell(
                        label = s.metricParams,
                        value = activeTab.strippedParamsCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    StatDivider(extraColors.hairline)
                    StatCell(
                        label = s.metricAntiScreenshot,
                        value = if (activeMode == PrivacyMode.HARDCORE) s.stateOn else s.stateOff,
                        accentColor = if (activeMode == PrivacyMode.HARDCORE) {
                            extraColors.shieldHardcore
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            val uBlockDotColor = when (uBlockStatus) {
                UBlockStatus.ACTIVE -> extraColors.shieldVerified
                UBlockStatus.INSTALLING -> extraColors.warning
                UBlockStatus.FAILED -> MaterialTheme.colorScheme.error
            }
            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Control),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(enabled = uBlockStatus == UBlockStatus.FAILED) { onRetryUBlock() },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatusDot(color = uBlockDotColor)
                    Text(
                        text = when (uBlockStatus) {
                            UBlockStatus.ACTIVE -> s.uBlockActiveLine
                            UBlockStatus.INSTALLING -> s.uBlockInstallingLine
                            UBlockStatus.FAILED -> s.uBlockFailedLine
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            val torEngaged = torStatus.state != TorState.OFF
            val torSubtitle = when (torStatus.state) {
                TorState.OFF -> s.torOffSubtitle
                TorState.STARTING -> s.torStartingSubtitle(torStatus.bootstrapProgress)
                TorState.CONNECTED -> s.torConnectedSubtitle
                TorState.ERROR -> s.torErrorSubtitle
            }
            val dohDotColor = when {
                torEngaged -> extraColors.shieldVerified
                dohProvider.isEnabled -> extraColors.shieldVerified
                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            }
            val dohStatusLine = if (torEngaged) {
                s.dohViaTorLine
            } else {
                "${s.dohProviderTitle} · ${s.dohProviderLabel(dohProvider)}"
            }
            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(
                    1.dp,
                    if (torStatus.state == TorState.ERROR) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                    } else if (torStatus.state == TorState.CONNECTED) {
                        extraColors.shieldVerified.copy(alpha = 0.45f)
                    } else {
                        extraColors.hairline
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ShieldSwitchRow(
                        icon = Icons.Outlined.VpnLock,
                        title = s.torModeTitle,
                        subtitle = torSubtitle,
                        checked = torEngaged,
                        onCheckedChange = onToggleTor,
                    )
                    if (torStatus.state == TorState.STARTING) {
                        if (torStatus.bootstrapProgress > 0) {
                            LinearProgressIndicator(
                                progress = { (torStatus.bootstrapProgress / 100f).coerceIn(0f, 1f) },
                                color = extraColors.brandAccent,
                                trackColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 12.dp)
                                    .height(3.dp),
                            )
                        } else {
                            LinearProgressIndicator(
                                color = extraColors.brandAccent,
                                trackColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 12.dp)
                                    .height(3.dp),
                            )
                        }
                    }
                    if (torStatus.state == TorState.CONNECTED) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = extraColors.hairline,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onNewTorIdentity() }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shuffle,
                                contentDescription = null,
                                tint = extraColors.shieldVerified,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = s.torNewCircuitAction,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    if (torStatus.state == TorState.ERROR) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = extraColors.hairline,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        ) {
                            TextButton(
                                onClick = { onToggleTor(false) },
                                shape = RoundedCornerShape(HardcorezRadii.Nested),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(s.torTurnOffAction)
                            }
                            FilledTonalButton(
                                onClick = onRetryTor,
                                shape = RoundedCornerShape(HardcorezRadii.Nested),
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = extraColors.brandAccent,
                                    contentColor = extraColors.onBrandAccent,
                                ),
                            ) {
                                Text(s.torRetryAction)
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onOpenSettings)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Dns,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        StatusDot(color = dohDotColor)
                        Text(
                            text = dohStatusLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ShieldSwitchRow(
                        icon = Icons.Outlined.Https,
                        title = s.httpsOnlyTitle,
                        subtitle = s.httpsOnlySubtitle,
                        checked = httpsOnlyEnabled,
                        onCheckedChange = { onToggleHttpsOnly() },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.Block,
                        title = s.blockPopupsTitle,
                        subtitle = if (activeMode == PrivacyMode.HARDCORE) {
                            s.blockPopupsLockedSubtitle
                        } else {
                            s.blockPopupsSubtitle
                        },
                        checked = activeMode == PrivacyMode.HARDCORE || blockPopupsEnabled,
                        enabled = activeMode != PrivacyMode.HARDCORE,
                        onCheckedChange = { onToggleBlockPopups() },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.DesktopWindows,
                        title = s.desktopSiteTitle,
                        subtitle = s.desktopSiteSubtitle,
                        checked = activeTab.desktopMode,
                        onCheckedChange = { onToggleDesktopMode() },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.CodeOff,
                        title = s.allowJsTitle,
                        subtitle = s.allowJsSubtitle,
                        checked = activeTab.javascriptEnabled,
                        onCheckedChange = { onToggleJavascript() },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabsSheet(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: (PrivacyMode) -> Unit,
    onBurnAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = s.openTabsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = tabs.size.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                FilledTonalButton(
                    onClick = onBurnAll,
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.burnAllAction)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(tabs, key = { it.id }) { tab ->
                    val isSelected = tab.id == activeTabId
                    val isHardcore = tab.mode == PrivacyMode.HARDCORE
                    val cardBorder = when {
                        isSelected && isHardcore -> extraColors.brandAccent
                        isSelected -> MaterialTheme.colorScheme.outline
                        else -> extraColors.hairline
                    }
                    val dotColor = if (isHardcore) {
                        extraColors.shieldHardcore
                    } else {
                        extraColors.shieldVerified
                    }

                    Surface(
                        shape = RoundedCornerShape(HardcorezRadii.Control),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            extraColors.surfaceTrough
                        },
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clickable {
                                onSelectTab(tab.id)
                                onDismiss()
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusDot(color = dotColor)
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                imageVector = if (isHardcore) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Shield
                                },
                                contentDescription = s.modeTitle(tab.mode),
                                tint = if (isSelected && isHardcore) {
                                    extraColors.brandAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier
                                    .size(20.dp)
                                    .alpha(if (tab.isHibernated) 0.55f else 1f),
                            )
                            Spacer(Modifier.width(12.dp))
                            val resolvedTitle = s.resolveTabTitle(tab.title, tab.mode)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = resolvedTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val hostText = if (tab.url.isBlank()) {
                                    s.startPageLabel
                                } else {
                                    UrlSanitizer.displayHost(tab.url)
                                }
                                Text(
                                    text = buildString {
                                        append(s.modeTitle(tab.mode)).append(" · ").append(hostText)
                                        if (tab.isHibernated) append(" · ").append(s.tabSleepingTag)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { onCloseTab(tab.id) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = s.formatCloseTabDesc(resolvedTitle),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onNewTab(PrivacyMode.BALANCED)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    border = BorderStroke(1.dp, extraColors.controlBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.modeBalancedTitle)
                }
                Button(
                    onClick = {
                        onNewTab(PrivacyMode.HARDCORE)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extraColors.brandAccent,
                        contentColor = extraColors.onBrandAccent,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.modeHardcoreTitle)
                }
            }
        }
    }
}

@Composable
fun ModeSegmentedSelector(
    selectedMode: PrivacyMode,
    onSelectMode: (PrivacyMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
    ) {
        PrivacyMode.entries.forEachIndexed { index, mode ->
            val isSelected = selectedMode == mode
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = PrivacyMode.entries.size,
                    baseShape = RoundedCornerShape(HardcorezRadii.Nested),
                ),
                selected = isSelected,
                onClick = { onSelectMode(mode) },
                border = SegmentedButtonDefaults.borderStroke(
                    color = extraColors.hairline,
                    width = 1.dp,
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = extraColors.surfaceTrough,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                icon = {
                    Icon(
                        imageVector = if (mode == PrivacyMode.HARDCORE) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Shield
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            ) {
                Text(
                    text = s.modeTitle(mode),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StatDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(color),
    )
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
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
            color = accentColor,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ShieldSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .alpha(if (enabled) 1f else 0.55f)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            colors = hardcorezSwitchColors(),
            onCheckedChange = onCheckedChange,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: BrowserSettings,
    onUpdateSettings: ((BrowserSettings) -> BrowserSettings) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = s.settingsLabel,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = s.settingsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SettingsSectionLabel(s.sectionAppearance)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.languageTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OptionSegmentedSelector(
                    options = AppLanguage.entries,
                    selected = settings.language,
                    labelFor = { it.label },
                    onSelect = { choice -> onUpdateSettings { it.copy(language = choice) } },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.themeTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OptionSegmentedSelector(
                    options = ThemePreference.entries,
                    selected = settings.theme,
                    labelFor = { s.themeLabel(it) },
                    onSelect = { choice -> onUpdateSettings { it.copy(theme = choice) } },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.addressBarPosTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OptionSegmentedSelector(
                    options = AddressBarPosition.entries,
                    selected = settings.addressBarPosition,
                    labelFor = { s.barPositionLabel(it) },
                    onSelect = { choice -> onUpdateSettings { it.copy(addressBarPosition = choice) } },
                )
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ShieldSwitchRow(
                    icon = Icons.Outlined.GridView,
                    title = s.showQuickBookmarksTitle,
                    subtitle = s.showQuickBookmarksSubtitle,
                    checked = settings.showQuickBookmarks,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(showQuickBookmarks = checked) }
                    },
                )
            }

            HorizontalDivider(color = extraColors.hairline)

            SettingsSectionLabel(s.sectionSearchDefaults)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.searchEngineTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(HardcorezRadii.Container),
                    color = extraColors.surfaceTrough,
                    border = BorderStroke(1.dp, extraColors.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SearchEngine.entries.forEachIndexed { index, engine ->
                            val isSelected = settings.searchEngine == engine
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clickable {
                                        onUpdateSettings { it.copy(searchEngine = engine) }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    StatusDot(
                                        color = if (isSelected) {
                                            extraColors.brandAccent
                                        } else {
                                            extraColors.hairline
                                        },
                                    )
                                    Text(
                                        text = engine.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (engine.supportsAutoAi) {
                                        val isAutoAiActive = isSelected && settings.autoAiSearchSummary
                                        Surface(
                                            shape = RoundedCornerShape(HardcorezRadii.Stamp),
                                            color = if (isAutoAiActive) {
                                                extraColors.brandAccent.copy(alpha = 0.14f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (isAutoAiActive) {
                                                    extraColors.brandAccent.copy(alpha = 0.35f)
                                                } else {
                                                    extraColors.hairline
                                                },
                                            ),
                                        ) {
                                            Text(
                                                text = s.searchEngineAutoAiBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isAutoAiActive) {
                                                    extraColors.brandAccent
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = s.selectedDesc,
                                        tint = extraColors.brandAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            if (index < SearchEngine.entries.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = extraColors.hairline,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ShieldSwitchRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = s.autoAiSearchTitle,
                    subtitle = if (settings.searchEngine.supportsAutoAi) {
                        s.autoAiSearchActiveSubtitle
                    } else {
                        s.autoAiSearchInactiveEngineSubtitle
                    },
                    checked = settings.searchEngine.supportsAutoAi && settings.autoAiSearchSummary,
                    onCheckedChange = { checked ->
                        onUpdateSettings { current ->
                            if (checked) {
                                current.copy(
                                    searchEngine = SearchEngine.BRAVE,
                                    autoAiSearchSummary = true,
                                )
                            } else {
                                current.copy(autoAiSearchSummary = false)
                            }
                        }
                    },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.startupModeTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ModeSegmentedSelector(
                    selectedMode = settings.defaultMode,
                    onSelectMode = { mode ->
                        onUpdateSettings { it.copy(defaultMode = mode) }
                    },
                )
            }

            HorizontalDivider(color = extraColors.hairline)

            SettingsSectionLabel(s.sectionPrivacySecurity)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.dohProviderTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(HardcorezRadii.Container),
                    color = extraColors.surfaceTrough,
                    border = BorderStroke(1.dp, extraColors.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        DohProvider.entries.forEachIndexed { index, provider ->
                            val isSelected = settings.dohProvider == provider
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clickable {
                                        onUpdateSettings { it.copy(dohProvider = provider) }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    StatusDot(
                                        color = if (isSelected) {
                                            extraColors.brandAccent
                                        } else {
                                            extraColors.hairline
                                        },
                                    )
                                    Text(
                                        text = s.dohProviderLabel(provider),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = s.selectedDesc,
                                        tint = extraColors.brandAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            if (index < DohProvider.entries.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = extraColors.hairline,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ShieldSwitchRow(
                        icon = Icons.Outlined.Https,
                        title = s.httpsOnlyTitle,
                        subtitle = s.httpsOnlySubtitle,
                        checked = settings.httpsOnly,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(httpsOnly = checked) }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.Block,
                        title = s.blockPopupsTitle,
                        subtitle = s.blockPopupsSubtitle,
                        checked = settings.blockPopups,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(blockPopups = checked) }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.LinkOff,
                        title = s.stripTrackingTitle,
                        subtitle = s.stripTrackingSubtitle,
                        checked = settings.stripTrackingParams,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(stripTrackingParams = checked) }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.History,
                        title = s.saveHistoryTitle,
                        subtitle = s.saveHistorySubtitle,
                        checked = settings.saveHistory,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(saveHistory = checked) }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    ShieldSwitchRow(
                        icon = Icons.Outlined.LocalFireDepartment,
                        title = s.confirmBurnTitle,
                        subtitle = s.confirmBurnSubtitle,
                        checked = settings.confirmBeforeBurn,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(confirmBeforeBurn = checked) }
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onResetDefaults,
                    shape = RoundedCornerShape(HardcorezRadii.Nested),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = s.resetDefaultsAction,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun <T> OptionSegmentedSelector(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
    ) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size,
                    baseShape = RoundedCornerShape(HardcorezRadii.Nested),
                ),
                selected = selected == option,
                onClick = { onSelect(option) },
                border = SegmentedButtonDefaults.borderStroke(
                    color = extraColors.hairline,
                    width = 1.dp,
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = extraColors.surfaceTrough,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text(
                    text = labelFor(option),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserMenuSheet(
    activeMode: PrivacyMode,
    pageTitle: String,
    pageUrl: String,
    hasActivePage: Boolean,
    isBookmarked: Boolean,
    desktopMode: Boolean,
    bookmarkCount: Int,
    historyCount: Int,
    downloadCount: Int,
    onToggleBookmark: () -> Unit,
    onCopyUrl: () -> Unit,
    onShareUrl: () -> Unit,
    onFindInPage: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenDownloads: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val modeDotColor = if (activeMode == PrivacyMode.HARDCORE) {
        extraColors.shieldHardcore
    } else {
        extraColors.shieldVerified
    }
    val contextLabel = if (hasActivePage) {
        pageTitle.trim().ifEmpty { UrlSanitizer.displayHost(pageUrl) }
    } else {
        s.menuStartPageContext
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusDot(color = modeDotColor)
                Text(
                    text = contextLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MenuQuickTile(
                    icon = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    label = if (isBookmarked) s.actionSaved else s.actionBookmark,
                    enabled = hasActivePage,
                    iconTint = if (isBookmarked && hasActivePage) {
                        extraColors.brandAccent
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    onClick = {
                        onToggleBookmark()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                )
                MenuQuickTile(
                    icon = Icons.Outlined.ContentCopy,
                    label = s.actionCopy,
                    enabled = hasActivePage,
                    onClick = {
                        onCopyUrl()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                )
                MenuQuickTile(
                    icon = Icons.Outlined.Share,
                    label = s.actionShare,
                    enabled = hasActivePage,
                    onClick = {
                        onShareUrl()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                )
                MenuQuickTile(
                    icon = Icons.Outlined.FindInPage,
                    label = s.actionFind,
                    enabled = hasActivePage,
                    onClick = {
                        onDismiss()
                        onFindInPage()
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuActionRow(
                        icon = Icons.Outlined.Bookmarks,
                        title = s.menuLibraryTitle,
                        trailing = "${bookmarkCount + historyCount}",
                        onClick = {
                            onDismiss()
                            onOpenLibrary()
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    MenuActionRow(
                        icon = Icons.Outlined.Download,
                        title = s.menuDownloadsTitle,
                        trailing = if (downloadCount > 0) downloadCount.toString() else null,
                        onClick = {
                            onDismiss()
                            onOpenDownloads()
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable(enabled = hasActivePage) {
                                onToggleDesktopMode()
                                onDismiss()
                            }
                            .alpha(if (hasActivePage) 1f else 0.48f)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DesktopWindows,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = s.desktopSiteTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = desktopMode,
                            enabled = hasActivePage,
                            colors = hardcorezSwitchColors(),
                            onCheckedChange = {
                                onToggleDesktopMode()
                                onDismiss()
                            },
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    MenuActionRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = s.menuGuideTitle,
                        trailing = null,
                        onClick = {
                            onDismiss()
                            onOpenGuide()
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = extraColors.hairline,
                    )
                    MenuActionRow(
                        icon = Icons.Outlined.Settings,
                        title = s.settingsLabel,
                        trailing = null,
                        onClick = {
                            onDismiss()
                            onOpenSettings()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuQuickTile(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val extraColors = LocalHardcorezExtraColors.current
    Surface(
        shape = RoundedCornerShape(HardcorezRadii.Control),
        color = extraColors.surfaceTrough,
        border = BorderStroke(1.dp, extraColors.hairline),
        modifier = modifier
            .heightIn(min = 66.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    title: String,
    trailing: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySheet(
    initialTab: Int,
    bookmarks: List<BookmarkItem>,
    history: List<HistoryItem>,
    activePageUrl: String,
    activePageBookmarked: Boolean,
    onBookmarkCurrentPage: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenInNewTab: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString().trim().lowercase()

    val filteredBookmarks = if (query.isEmpty()) {
        bookmarks
    } else {
        bookmarks.filter { it.title.lowercase().contains(query) || it.url.lowercase().contains(query) }
    }
    val filteredHistory = if (query.isEmpty()) {
        history
    } else {
        history.filter { it.title.lowercase().contains(query) || it.url.lowercase().contains(query) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.libraryTitle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                if (selectedTab == 1 && history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        shape = RoundedCornerShape(HardcorezRadii.Nested),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.clearAllAction,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else if (selectedTab == 0 && activePageUrl.isNotBlank() && !activePageBookmarked) {
                    TextButton(
                        onClick = onBookmarkCurrentPage,
                        shape = RoundedCornerShape(HardcorezRadii.Nested),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(s.savePageAction)
                    }
                }
            }

            OptionSegmentedSelector(
                options = listOf(0, 1),
                selected = selectedTab,
                labelFor = { tabIdx ->
                    if (tabIdx == 0) {
                        s.formatBookmarkTabLabel(bookmarks.size)
                    } else {
                        s.formatHistoryTabLabel(history.size)
                    }
                },
                onSelect = { selectedTab = it },
            )

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Control),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (searchState.text.isEmpty()) {
                            Text(
                                text = s.librarySearchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            state = searchState,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchState.text.isNotEmpty()) {
                        IconButton(
                            onClick = { searchState.edit { replace(0, length, "") } },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = s.clearFilterDesc,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (filteredBookmarks.isEmpty()) {
                    LibraryEmptyState(
                        message = if (bookmarks.isEmpty()) {
                            s.emptyBookmarksMsg
                        } else {
                            s.noMatchingBookmarksMsg
                        },
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filteredBookmarks, key = { it.id }) { item ->
                            LibraryRow(
                                badge = BrowserDataCodec.badgeFor(item.title, item.url),
                                title = item.title,
                                subtitle = UrlSanitizer.displayHost(item.url),
                                onClick = {
                                    onOpenUrl(item.url)
                                    onDismiss()
                                },
                                onOpenNewTab = {
                                    onOpenInNewTab(item.url)
                                    onDismiss()
                                },
                                onDelete = { onRemoveBookmark(item.id) },
                            )
                        }
                    }
                }
            } else {
                if (filteredHistory.isEmpty()) {
                    LibraryEmptyState(
                        message = if (history.isEmpty()) {
                            s.emptyHistoryMsg
                        } else {
                            s.noMatchingHistoryMsg
                        },
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filteredHistory, key = { it.id }) { item ->
                            LibraryRow(
                                badge = BrowserDataCodec.badgeFor(item.title, item.url),
                                title = item.title,
                                subtitle = "${UrlSanitizer.displayHost(item.url)} · ${formatShortTime(item.visitedAt)}",
                                onClick = {
                                    onOpenUrl(item.url)
                                    onDismiss()
                                },
                                onOpenNewTab = {
                                    onOpenInNewTab(item.url)
                                    onDismiss()
                                },
                                onDelete = { onRemoveHistory(item.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryRow(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onOpenNewTab: () -> Unit,
    onDelete: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(HardcorezRadii.Control),
        color = extraColors.surfaceTrough,
        border = BorderStroke(1.dp, extraColors.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(34.dp),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onOpenNewTab,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = s.openInNewTabDesc,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = s.formatDeleteItemDesc(title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun LibraryEmptyState(message: String) {
    val extraColors = LocalHardcorezExtraColors.current
    Surface(
        shape = RoundedCornerShape(HardcorezRadii.Container),
        color = extraColors.surfaceTrough,
        border = BorderStroke(1.dp, extraColors.hairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsSheet(
    downloads: List<DownloadItem>,
    onOpenSystemDownloads: () -> Unit,
    onClearList: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.formatDownloadsTitle(downloads.size),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                if (downloads.isNotEmpty()) {
                    TextButton(
                        onClick = onClearList,
                        shape = RoundedCornerShape(HardcorezRadii.Nested),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = s.clearListAction,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (downloads.isEmpty()) {
                LibraryEmptyState(
                    message = s.emptyDownloadsMsg,
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(downloads, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(HardcorezRadii.Control),
                            color = extraColors.surfaceTrough,
                            border = BorderStroke(1.dp, extraColors.hairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    tint = extraColors.shieldVerified,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.fileName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${UrlSanitizer.displayHost(item.url)} · ${formatShortTime(item.timestamp)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenSystemDownloads()
                },
                shape = RoundedCornerShape(HardcorezRadii.Nested),
                border = BorderStroke(1.dp, extraColors.controlBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(s.openSystemDownloadsAction)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideSheet(
    onDismiss: () -> Unit,
) {
    val extraColors = LocalHardcorezExtraColors.current
    val s = LocalAppStrings.current
    val guideIcons = listOf(
        Icons.Outlined.Shield,
        Icons.Outlined.VerifiedUser,
        Icons.Outlined.LocalFireDepartment,
        Icons.Outlined.Bookmarks,
        Icons.Outlined.Memory,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = HardcorezRadii.Sheet, topEnd = HardcorezRadii.Sheet),
        scrimColor = SheetScrimColor,
        dragHandle = { SheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = s.guideTitle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = s.guideSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = RoundedCornerShape(HardcorezRadii.Container),
                color = extraColors.surfaceTrough,
                border = BorderStroke(1.dp, extraColors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    s.guideItems.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = guideIcons.getOrElse(index) { Icons.AutoMirrored.Outlined.HelpOutline },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (index < s.guideItems.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = extraColors.hairline,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatShortTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    return fmt.format(Date(epochMillis))
}
