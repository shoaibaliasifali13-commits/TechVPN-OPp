package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdUnits
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WifiProtectedSetup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SpeedUnit
import com.example.data.VpnSettings
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun SettingsScreen(
    settings: VpnSettings,
    onOpenProtocolSheet: () -> Unit,
    onOpenDnsSheet: () -> Unit,
    onOpenSplitTunnelSheet: () -> Unit,
    onOpenAbout: () -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onToggleAutoConnectLaunch: (Boolean) -> Unit,
    onToggleAutoConnectWifi: (Boolean) -> Unit,
    onToggleIpv6Protection: (Boolean) -> Unit,
    onToggleAdBlocker: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSpeedUnit: (SpeedUnit) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(scroll),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "All Turbo VPN privacy & tunnel options — 100% Free",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldPrimary
                )
            }

            // Connection Section
            SectionLabel("CONNECTION")
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Dns,
                    title = "VPN Protocol",
                    subtitle = settings.protocol.subtitle,
                    trailingValue = settings.protocol.displayName,
                    onClick = onOpenProtocolSheet,
                    testTag = "settings_protocol_row"
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Security,
                    title = "Kill Switch",
                    subtitle = "Block leak attempts if tunnel drops",
                    checked = settings.killSwitchEnabled,
                    onCheckedChange = onToggleKillSwitch,
                    testTag = "settings_kill_switch_toggle"
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Power,
                    title = "Auto-Connect on Launch",
                    subtitle = "Connect automatically when opening app",
                    checked = settings.autoConnectOnLaunch,
                    onCheckedChange = onToggleAutoConnectLaunch,
                    testTag = "settings_auto_launch_toggle"
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.WifiProtectedSetup,
                    title = "Auto-Connect on Wi-Fi",
                    subtitle = "Protect on public or unsecured Wi-Fi",
                    checked = settings.autoConnectUnsafeWifi,
                    onCheckedChange = onToggleAutoConnectWifi,
                    testTag = "settings_auto_wifi_toggle"
                )
            }

            // Privacy & Security
            SectionLabel("PRIVACY & SECURITY")
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.AltRoute,
                    title = "Split Tunneling",
                    subtitle = if (settings.splitTunnelEnabled) {
                        "${settings.splitTunnelRules.count { it.bypassVpn }} categories bypassing VPN"
                    } else {
                        "Route all app traffic through selected proxy"
                    },
                    trailingValue = if (settings.splitTunnelEnabled) "ON" else "OFF",
                    onClick = onOpenSplitTunnelSheet,
                    testTag = "settings_split_tunnel_row"
                )
                RowDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Shield,
                    title = "DNS Server",
                    subtitle = settings.customDns.ifBlank { settings.dnsProvider.description },
                    trailingValue = settings.customDns.ifBlank { settings.dnsProvider.label },
                    onClick = onOpenDnsSheet,
                    testTag = "settings_dns_row"
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.AdUnits,
                    title = "Ad & Tracker Blocker",
                    subtitle = "DNS-level filtering for cleaner browsing",
                    checked = settings.adTrackerBlocker,
                    onCheckedChange = onToggleAdBlocker,
                    testTag = "settings_ad_block_toggle"
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Verified,
                    title = "IPv6 Leak Protection",
                    subtitle = "Prevent unencrypted IPv6 leaks",
                    checked = settings.ipv6LeakProtection,
                    onCheckedChange = onToggleIpv6Protection,
                    testTag = "settings_ipv6_toggle"
                )
                RowDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "Clear Connection History",
                    subtitle = "${settings.history.size} local session records saved",
                    trailingValue = null,
                    onClick = onClearHistory,
                    testTag = "settings_clear_history_row"
                )
            }

            // Preferences
            SectionLabel("PREFERENCES")
            SettingsGroupCard {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Notifications,
                    title = "VPN Status Notification",
                    subtitle = "Show connected proxy name in status bar",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    testTag = "settings_notifications_toggle"
                )
                RowDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Speed,
                    title = "Speed Unit",
                    subtitle = "Switch between Mbps and MB/s",
                    trailingValue = settings.speedUnit.label,
                    onClick = {
                        val next = if (settings.speedUnit == SpeedUnit.MBPS) SpeedUnit.MBS else SpeedUnit.MBPS
                        onToggleSpeedUnit(next)
                    },
                    testTag = "settings_speed_unit_row"
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Haptic Feedback",
                    subtitle = "Vibrate when connecting or disconnecting",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    testTag = "settings_haptics_toggle"
                )
            }

            // About
            SectionLabel("ABOUT")
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    title = "About techVPN",
                    subtitle = "v1.0.0 · 100% Free · No Ads · Tunnel Mode Info",
                    trailingValue = "Free",
                    onClick = onOpenAbout,
                    testTag = "settings_about_row"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = EmeraldPrimary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
    ) {
        content()
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = ObsidianBorder.copy(alpha = 0.65f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingValue: String?,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        if (trailingValue != null) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldBright,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) EmeraldPrimary else TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnEmerald,
                checkedTrackColor = EmeraldPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ObsidianBorderStrong,
                uncheckedBorderColor = ObsidianBorderStrong
            )
        )
    }
}
