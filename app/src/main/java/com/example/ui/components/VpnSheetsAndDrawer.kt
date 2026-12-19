package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ConnectionState
import com.example.data.ConnectionStatus
import com.example.data.DnsProvider
import com.example.data.VpnProtocol
import com.example.data.VpnSettings
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun TechVpnDrawerContent(
    currentTab: String,
    connection: ConnectionState,
    onNavigateTab: (String) -> Unit,
    onOpenProtocol: () -> Unit,
    onOpenSplitTunnel: () -> Unit,
    onOpenDns: () -> Unit,
    onRunSpeedCheck: () -> Unit,
    onShareApp: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val isConnected = connection.status == ConnectionStatus.CONNECTED
    ModalDrawerSheet(
        drawerContainerColor = ObsidianBg,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            TechVpnLogo(size = 34.dp, showWordmark = true, modifier = Modifier.padding(horizontal = 8.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FreeBadge(label = "100% FREE")
                FreeBadge(label = "NO ADS")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Proxy Status Pill inside drawer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isConnected) EmeraldDim.copy(alpha = 0.75f) else ObsidianCard)
                    .border(
                        1.dp,
                        if (isConnected) EmeraldPrimary.copy(alpha = 0.7f) else ObsidianBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) EmeraldBright else TextTertiary)
                    )
                    Text(
                        text = if (isConnected) "CONNECTED PROXY" else "NOT CONNECTED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isConnected) EmeraldBright else TextTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isConnected && connection.activeServer != null) {
                        "${connection.activeServer.flagEmoji} ${connection.activeServer.proxyName}"
                    } else {
                        "Tap Home to connect free"
                    },
                    fontFamily = if (isConnected) MonoFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ObsidianBorder)
            Spacer(modifier = Modifier.height(8.dp))

            DrawerRow("Home", Icons.Rounded.Home, currentTab == "home") { onNavigateTab("home") }
            DrawerRow("Server Locations", Icons.Rounded.Public, currentTab == "servers") { onNavigateTab("servers") }
            DrawerRow("Connection Stats", Icons.Rounded.BarChart, currentTab == "stats") { onNavigateTab("stats") }
            DrawerRow("Settings", Icons.Rounded.Settings, currentTab == "settings") { onNavigateTab("settings") }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ObsidianBorder)
            Spacer(modifier = Modifier.height(8.dp))

            DrawerRow("VPN Protocol", Icons.Rounded.Dns, false, onOpenProtocol)
            DrawerRow("Split Tunneling", Icons.Rounded.AltRoute, false, onOpenSplitTunnel)
            DrawerRow("DNS Server", Icons.Rounded.Shield, false, onOpenDns)
            DrawerRow("Latency & IP Check", Icons.Rounded.NetworkCheck, false, onRunSpeedCheck)

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ObsidianBorder)
            Spacer(modifier = Modifier.height(8.dp))

            DrawerRow("Share techVPN", Icons.Rounded.Share, false, onShareApp)
            DrawerRow("Help & Support", Icons.Rounded.HeadsetMic, false, onOpenSupport)
            DrawerRow("About techVPN", Icons.Rounded.Info, false, onOpenAbout)
        }
    }
}

@Composable
private fun DrawerRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = EmeraldDim,
            selectedIconColor = EmeraldBright,
            selectedTextColor = EmeraldBright,
            unselectedContainerColor = Color.Transparent,
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextPrimary
        ),
        modifier = Modifier.height(48.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProtocolPickerSheet(
    current: VpnProtocol,
    onSelect: (VpnProtocol) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCardElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Choose VPN Protocol",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "All protocols are free & unlocked",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            VpnProtocol.entries.forEach { protocol ->
                val selected = protocol == current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) EmeraldDim else ObsidianCard)
                        .border(
                            1.dp,
                            if (selected) EmeraldPrimary else ObsidianBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onSelect(protocol)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (selected) EmeraldBright else TextTertiary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = protocol.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${protocol.subtitle} · Port ${protocol.defaultPort}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DnsPickerSheet(
    current: DnsProvider,
    customDns: String,
    onSelectProvider: (DnsProvider) -> Unit,
    onSaveCustomDns: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var customInput by remember(customDns) { mutableStateOf(customDns) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCardElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "DNS Server",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose encrypted DNS for privacy & ad blocking",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            DnsProvider.entries.forEach { provider ->
                val selected = customDns.isBlank() && provider == current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) EmeraldDim else ObsidianCard)
                        .border(
                            1.dp,
                            if (selected) EmeraldPrimary else ObsidianBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onSelectProvider(provider)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (selected) EmeraldBright else TextTertiary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = provider.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = provider.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = provider.address,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldBright
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = customInput,
                onValueChange = { customInput = it },
                label = { Text("Custom DNS IP (optional)") },
                placeholder = { Text("e.g. 94.140.14.14") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSaveCustomDns(customInput)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = OnEmerald
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Custom DNS", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitTunnelSheet(
    settings: VpnSettings,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleRule: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCardElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Split Tunneling",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose categories that bypass the VPN",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = settings.splitTunnelEnabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnEmerald,
                        checkedTrackColor = EmeraldPrimary,
                        uncheckedTrackColor = ObsidianBorderStrong
                    )
                )
            }

            settings.splitTunnelRules.forEach { rule ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                        .clickable(enabled = settings.splitTunnelEnabled) { onToggleRule(rule.id) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rule.appName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (settings.splitTunnelEnabled) TextPrimary else TextTertiary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${rule.category} · ${rule.packageHint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = rule.bypassVpn,
                        enabled = settings.splitTunnelEnabled,
                        onCheckedChange = { onToggleRule(rule.id) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnEmerald,
                            checkedTrackColor = EmeraldPrimary,
                            uncheckedTrackColor = ObsidianBorderStrong
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FeatureInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(body, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = OnEmerald
                )
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun AboutDialog(
    isRealServiceRunning: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        icon = { TechVpnLogo(size = 38.dp, showWordmark = false) },
        title = {
            Text("About techVPN v1.0.0", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "100% Free Forever · Zero Ads · No Subscriptions · No Login Required.",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldBright
                )
                Text(
                    "Includes 32+ countries, 44+ named free proxy nodes, live active proxy name display, speed & latency monitor, custom proxy profiles, Kill Switch, Split Tunneling, DNS selector, and Ad & Tracker DNS Blocker.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Tunnel Mode Notice: ${if (isRealServiceRunning) "Android VpnService indicator is active locally." else "Built-in servers run in safe local demo mode so your internet is never interrupted without a remote VPN server backend."}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
