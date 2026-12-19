package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionState
import com.example.data.ConnectionStatus
import com.example.data.VpnServer
import com.example.data.VpnSettings
import com.example.data.formatDuration
import com.example.ui.components.EmeraldGlobeBadge
import com.example.ui.components.FreeBadge
import com.example.ui.components.TechVpnLogo
import com.example.ui.components.WorldMapBackdrop
import com.example.ui.theme.AmberBolt
import com.example.ui.theme.BlueDevices
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldCore
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.OrangeSupport
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VioletUnlimited

@Composable
fun HomeScreen(
    connection: ConnectionState,
    settings: VpnSettings,
    selectedServer: VpnServer,
    isAutoSelect: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleConnection: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenFastServers: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProtocolSheet: () -> Unit,
    onOpenOtherOptions: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenFeatureInfo: (title: String, body: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isConnected = connection.status == ConnectionStatus.CONNECTED
    val isConnecting = connection.status == ConnectionStatus.CONNECTING
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val activeProxy = connection.activeServer ?: selectedServer

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Dotted emerald world map behind the hero section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter)
        ) {
            WorldMapBackdrop(
                isConnected = isConnected,
                isConnecting = isConnecting
            )
            // Soft bottom fade into obsidian background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianBg)
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open navigation menu",
                            tint = TextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    TechVpnLogo(size = 30.dp, showWordmark = true)
                    FreeBadge(
                        label = "FREE",
                        modifier = Modifier
                            .clickable {
                                onOpenFeatureInfo(
                                    "100% Free & Ad-Free",
                                    "Every server location, protocol option, and privacy tool in techVPN is completely free forever — no ads, no subscriptions, and no speed paywalls."
                                )
                            }
                            .testTag("free_badge_chip")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Central Power / Connect Button
                PowerConnectButton(
                    isConnected = isConnected,
                    isConnecting = isConnecting,
                    onClick = {
                        if (settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onToggleConnection()
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Status Heading
                Text(
                    text = when (connection.status) {
                        ConnectionStatus.CONNECTED -> "Connected"
                        ConnectionStatus.CONNECTING -> "Connecting…"
                        ConnectionStatus.DISCONNECTING -> "Disconnecting…"
                        ConnectionStatus.DISCONNECTED -> "Tap to Connect"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isConnected) EmeraldBright else TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = when (connection.status) {
                        ConnectionStatus.CONNECTED ->
                            "${formatDuration(connection.elapsedSeconds)} · ${connection.activeProtocol.displayName}"
                        ConnectionStatus.CONNECTING ->
                            "Routing to ${activeProxy.proxyName}"
                        else -> "Stay Secure & Private · No Ads"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isConnected) EmeraldPrimary.copy(alpha = 0.9f) else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Prominent Active Proxy Name Banner when connected (explicit user request)
                AnimatedVisibility(
                    visible = isConnected || isConnecting,
                    enter = fadeIn(tween(260)) + expandVertically(spring()),
                    exit = fadeOut(tween(180)) + shrinkVertically()
                ) {
                    ActiveProxyBanner(
                        server = activeProxy,
                        isConnecting = isConnecting,
                        livePingMs = connection.livePingMs,
                        isRealServiceRunning = connection.isRealServiceRunning,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // IP & Location Split Status Card
                IpLocationCard(
                    isConnected = isConnected,
                    displayedIp = if (isConnected) activeProxy.virtualIp else "Not Connected",
                    locationLabel = if (isAutoSelect) {
                        if (isConnected) activeProxy.countryName else "Auto Select"
                    } else {
                        selectedServer.countryName
                    },
                    locationFlag = if (isAutoSelect && !isConnected) null else activeProxy.flagEmoji,
                    onLocationClick = onOpenServers
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Select Server Card
                SelectServerCard(
                    isAutoSelect = isAutoSelect,
                    server = activeProxy,
                    isConnected = isConnected,
                    onClick = onOpenServers
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2x3 Feature Grid matching reference UI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureTile(
                        icon = Icons.Rounded.Bolt,
                        iconTint = AmberBolt,
                        title = "Fast Servers",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenFastServers
                    )
                    FeatureTile(
                        icon = Icons.Rounded.Shield,
                        iconTint = EmeraldPrimary,
                        title = "No Logs",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onOpenFeatureInfo(
                                "Strict No-Logs Policy",
                                "techVPN stores zero browsing activity, DNS queries, or traffic contents remotely. Connection history stays exclusively on your device and can be cleared anytime in Settings."
                            )
                        }
                    )
                    FeatureTile(
                        icon = Icons.Rounded.AllInclusive,
                        iconTint = VioletUnlimited,
                        title = "Unlimited\nBandwidth",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenStats
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureTile(
                        icon = Icons.Rounded.Devices,
                        iconTint = BlueDevices,
                        title = "Multi-Device\nSupport",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onOpenFeatureInfo(
                                "Multi-Device Ready",
                                "Add your custom WireGuard, OpenVPN, or SOCKS5 proxy profiles from any device inside Servers → Add Proxy, completely free with no device limits."
                            )
                        }
                    )
                    FeatureTile(
                        icon = Icons.Rounded.VerifiedUser,
                        iconTint = EmeraldPrimary,
                        title = "Safe & Secure",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onOpenFeatureInfo(
                                "Safe & Private Controls",
                                "Built-in Kill Switch, DNS Leak Protection, IPv6 Leak Guard, Ad & Tracker DNS Blocker, and Split Tunneling are all unlocked free."
                            )
                        }
                    )
                    FeatureTile(
                        icon = Icons.Rounded.HeadsetMic,
                        iconTint = OrangeSupport,
                        title = "24/7 Support",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onOpenFeatureInfo(
                                "Help & Troubleshooting",
                                "Tip: If a proxy feels slow, switch protocol to WireGuard or OpenVPN (TCP) in Settings, or pick a closer country like PK, IN, AE, or SG for lower ping."
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 100% Free Forever Banner (replaces paid Go Premium banner per user request)
                FreeForeverBanner(
                    onClick = {
                        onOpenFeatureInfo(
                            "Completely Free & Ad-Free",
                            "Unlike paid VPN apps, techVPN never shows pop-up ads, countdown timers, or locked VIP countries. All 32+ countries, 44+ proxy nodes, and custom proxy profiles are unlocked for everyone."
                        )
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Menu Options Card
                QuickOptionsCard(
                    protocolLabel = settings.protocol.displayName,
                    onSettingsClick = onOpenSettings,
                    onProtocolClick = onOpenProtocolSheet,
                    onOtherOptionsClick = onOpenOtherOptions,
                    onAboutClick = onOpenAbout
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun PowerConnectButton(
    isConnected: Boolean,
    isConnecting: Boolean,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "power_ring")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "connecting_spin"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_breathe"
    )
    val coreScale by animateFloatAsState(
        targetValue = if (isConnected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "core_scale"
    )

    Box(
        modifier = Modifier
            .size(164.dp)
            .scale(coreScale)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("power_connect_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val outerR = size.minDimension / 2f

            // Soft outer aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldPrimary.copy(alpha = if (isConnected) 0.36f else 0.22f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerR * (if (isConnected) breathe else 1f)
                ),
                radius = outerR
            )

            // Outer thin emerald ring
            drawCircle(
                color = if (isConnected) EmeraldBright.copy(alpha = 0.65f) else EmeraldPrimary.copy(alpha = 0.45f),
                radius = outerR * 0.92f,
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Thick glowing ring
            if (isConnecting) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            EmeraldPrimary.copy(alpha = 0.1f),
                            EmeraldPrimary,
                            EmeraldBright
                        )
                    ),
                    startAngle = spinAngle,
                    sweepAngle = 250f,
                    useCenter = false,
                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
                    topLeft = center.copy(x = center.x - outerR * 0.77f, y = center.y - outerR * 0.77f),
                    size = androidx.compose.ui.geometry.Size(outerR * 1.54f, outerR * 1.54f)
                )
            } else {
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = if (isConnected) {
                            listOf(EmeraldBright, EmeraldCore, EmeraldPrimary)
                        } else {
                            listOf(EmeraldPrimary, EmeraldCore)
                        }
                    ),
                    radius = outerR * 0.77f,
                    style = Stroke(width = 9.dp.toPx())
                )
            }

            // Inner dark obsidian disc
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isConnected) EmeraldDim.copy(alpha = 0.92f) else Color(0xFF0E251B),
                        Color(0xFF050B09)
                    ),
                    center = center,
                    radius = outerR * 0.68f
                ),
                radius = outerR * 0.68f
            )
        }

        Icon(
            imageVector = Icons.Rounded.PowerSettingsNew,
            contentDescription = "Toggle VPN connection",
            tint = if (isConnected) EmeraldBright else TextPrimary,
            modifier = Modifier.size(54.dp)
        )
    }
}

@Composable
private fun ActiveProxyBanner(
    server: VpnServer,
    isConnecting: Boolean,
    livePingMs: Int,
    isRealServiceRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(EmeraldDim.copy(alpha = 0.85f), ObsidianCardElevated)
                )
            )
            .border(
                width = 1.dp,
                color = EmeraldPrimary.copy(alpha = if (isConnecting) 0.45f else 0.85f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("active_proxy_banner"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = server.flagEmoji,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isConnecting) AmberBolt else EmeraldBright)
                )
                Text(
                    text = if (isConnecting) "CONNECTING TO PROXY" else "ACTIVE PROXY",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isConnecting) AmberBolt else EmeraldBright,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = server.proxyName,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("active_proxy_name_text")
            )
            Text(
                text = "${server.countryName} · ${server.city} · ${server.proxyHost}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (livePingMs > 0) livePingMs else server.pingMs} ms",
                fontFamily = MonoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = EmeraldBright
            )
            Text(
                text = if (isRealServiceRunning) "VPN Active" else "Local Mode",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
        }
    }
}

@Composable
private fun IpLocationCard(
    isConnected: Boolean,
    displayedIp: String,
    locationLabel: String,
    locationFlag: String?,
    onLocationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Your IP column
        Row(
            modifier = Modifier.weight(1.08f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(EmeraldDim),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Your IP",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = displayedIp,
                    fontFamily = if (isConnected) MonoFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isConnected) EmeraldBright else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_ip_value")
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(34.dp)
                .background(ObsidianBorderStrong)
        )

        // Location picker column
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onLocationClick)
                .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                .testTag("home_location_selector"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (locationFlag != null) {
                Text(text = locationFlag, fontSize = 22.sp)
            } else {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Location",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = locationLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = "Choose server location",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SelectServerCard(
    isAutoSelect: Boolean,
    server: VpnServer,
    isConnected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("home_select_server_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isAutoSelect && !isConnected) {
            EmeraldGlobeBadge(size = 44.dp)
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ObsidianCardElevated)
                    .border(1.dp, if (isConnected) EmeraldPrimary.copy(alpha = 0.6f) else ObsidianBorderStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = server.flagEmoji, fontSize = 24.sp)
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isConnected) server.countryName else "Select Server",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isAutoSelect && !isConnected) {
                    "Best Performance · ${server.proxyName}"
                } else {
                    "${server.city} · Proxy: ${server.proxyName}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (isConnected) EmeraldPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Open servers",
            tint = TextPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun FeatureTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FreeForeverBanner(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF0A2217), ObsidianCard)
                )
            )
            .border(1.5.dp, EmeraldPrimary.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("free_forever_banner"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(EmeraldDim),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = EmeraldBright,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "100% Free Forever",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldBright,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "No Ads · All Countries Unlocked",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(EmeraldPrimary)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = OnEmerald,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Free",
                style = MaterialTheme.typography.labelLarge,
                color = OnEmerald,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickOptionsCard(
    protocolLabel: String,
    onSettingsClick: () -> Unit,
    onProtocolClick: () -> Unit,
    onOtherOptionsClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
    ) {
        QuickOptionRow(
            icon = Icons.Rounded.Settings,
            title = "Settings",
            trailingText = null,
            onClick = onSettingsClick,
            testTag = "quick_settings_row"
        )
        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 16.dp))
        QuickOptionRow(
            icon = Icons.Rounded.Dns,
            title = "VPN Protocol",
            trailingText = protocolLabel,
            onClick = onProtocolClick,
            testTag = "quick_protocol_row"
        )
        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 16.dp))
        QuickOptionRow(
            icon = Icons.Rounded.Language,
            title = "Other VPN Options",
            trailingText = null,
            onClick = onOtherOptionsClick,
            testTag = "quick_other_options_row"
        )
        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 16.dp))
        QuickOptionRow(
            icon = Icons.Rounded.Info,
            title = "About techVPN",
            trailingText = null,
            onClick = onAboutClick,
            testTag = "quick_about_row"
        )
    }
}

@Composable
private fun QuickOptionRow(
    icon: ImageVector,
    title: String,
    trailingText: String?,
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
            tint = TextPrimary.copy(alpha = 0.85f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
