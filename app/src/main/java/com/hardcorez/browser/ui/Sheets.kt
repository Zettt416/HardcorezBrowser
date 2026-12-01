package com.hardcorez.browser.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CodeOff
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Https
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hardcorez.browser.browser.BrowserTab
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.engine.UBlockStatus
import com.hardcorez.browser.engine.UrlSanitizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShieldSheet(
    activeMode: PrivacyMode,
    activeTab: BrowserTab,
    httpsOnlyEnabled: Boolean,
    blockPopupsEnabled: Boolean,
    uBlockStatus: UBlockStatus,
    onSelectMode: (PrivacyMode) -> Unit,
    onToggleHttpsOnly: () -> Unit,
    onToggleBlockPopups: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleJavascript: () -> Unit,
    onRetryUBlock: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = "Perisai Privasi",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = if (activeTab.url.isBlank()) "Siap melindungi sesi" else UrlSanitizer.displayHost(activeTab.url),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            ModeSegmentedSelector(
                selectedMode = activeMode,
                onSelectMode = onSelectMode,
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatCell(
                        label = "Pelacak diblokir",
                        value = activeTab.blockedCount.toString(),
                    )
                    StatCell(
                        label = "Parameter dibuang",
                        value = activeTab.strippedParamsCount.toString(),
                    )
                    StatCell(
                        label = "Anti-Screenshot",
                        value = if (activeMode == PrivacyMode.HARDCORE) "Aktif" else "Mati",
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = uBlockStatus == UBlockStatus.FAILED) { onRetryUBlock() },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = when (uBlockStatus) {
                            UBlockStatus.ACTIVE -> MaterialTheme.colorScheme.primary
                            UBlockStatus.INSTALLING -> MaterialTheme.colorScheme.onSurfaceVariant
                            UBlockStatus.FAILED -> MaterialTheme.colorScheme.error
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = when (uBlockStatus) {
                            UBlockStatus.ACTIVE -> "uBlock Origin • Aktif di mode Seimbang & Ekstrem"
                            UBlockStatus.INSTALLING -> "uBlock Origin • Mengunduh & memasang..."
                            UBlockStatus.FAILED -> "uBlock Origin • Gagal memasang (ketuk untuk coba lagi)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            ShieldSwitchRow(
                icon = Icons.Outlined.Https,
                title = "HTTPS-Only Mode",
                subtitle = "Paksa koneksi terenkripsi & peringatkan HTTP",
                checked = httpsOnlyEnabled,
                onCheckedChange = { onToggleHttpsOnly() },
            )
            ShieldSwitchRow(
                icon = Icons.Outlined.Block,
                title = "Blokir Pop-up",
                subtitle = if (activeMode == PrivacyMode.HARDCORE) {
                    "Selalu aktif di Mode Ekstrem"
                } else {
                    "Cegah tab iklan/pop-under otomatis"
                },
                checked = activeMode == PrivacyMode.HARDCORE || blockPopupsEnabled,
                enabled = activeMode != PrivacyMode.HARDCORE,
                onCheckedChange = { onToggleBlockPopups() },
            )
            ShieldSwitchRow(
                icon = Icons.Outlined.DesktopWindows,
                title = "Situs Desktop",
                subtitle = "Minta tampilan versi desktop untuk tab ini",
                checked = activeTab.desktopMode,
                onCheckedChange = { onToggleDesktopMode() },
            )
            ShieldSwitchRow(
                icon = Icons.Outlined.CodeOff,
                title = "Izinkan JavaScript",
                subtitle = "Matikan di situs mencurigakan untuk keamanan ekstra",
                checked = activeTab.javascriptEnabled,
                onCheckedChange = { onToggleJavascript() },
            )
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
    ModalBottomSheet(onDismissRequest = onDismiss) {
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
                    text = "Tab Terbuka (${tabs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                FilledTonalButton(
                    onClick = onBurnAll,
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
                    Text("Bakar Semua")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((tabs.size.coerceAtMost(5) * 68 + 8).dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(tabs, key = { it.id }) { tab ->
                    val isSelected = tab.id == activeTabId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .fillMaxWidth()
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
                            Icon(
                                imageVector = if (tab.mode == PrivacyMode.HARDCORE) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Shield
                                },
                                contentDescription = tab.mode.title,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${tab.mode.title} • " + if (tab.url.isBlank()) {
                                        "Halaman Awal"
                                    } else {
                                        UrlSanitizer.displayHost(tab.url)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = { onCloseTab(tab.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Tutup tab ${tab.title}",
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
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Seimbang")
                }
                Button(
                    onClick = {
                        onNewTab(PrivacyMode.HARDCORE)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(Icons.Outlined.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ekstrem")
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
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        PrivacyMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = PrivacyMode.entries.size,
                ),
                selected = selectedMode == mode,
                onClick = { onSelectMode(mode) },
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
                Text(mode.title)
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
        )
    }
}
