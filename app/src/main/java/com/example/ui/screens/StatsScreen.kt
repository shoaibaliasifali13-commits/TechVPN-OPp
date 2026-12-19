package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionRecord
import com.example.data.ConnectionState
import com.example.data.ConnectionStatus
import com.example.data.SpeedSample
import com.example.data.VpnSettings
import com.example.data.formatBytes
import com.example.data.formatDuration
import com.example.data.formatSpeed
import com.example.ui.theme.AmberBolt
import com.example.ui.theme.CyanUpload
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun StatsScreen(
    connection: ConnectionState,
    settings: VpnSettings,
    onRunConnectionCheck: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConnected = connection.status == ConnectionStatus.CONNECTED
    val active = connection.activeServer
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Connection Stats",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live throughput, latency & proxy history",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isConnected) EmeraldDim else ObsidianCard)
                        .border(
                            1.dp,
                            if (isConnected) EmeraldPrimary else ObsidianBorder,
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isConnected) "ONLINE" else "IDLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isConnected) EmeraldBright else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Active Proxy Summary Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (isConnected) {
                                listOf(EmeraldDim.copy(alpha = 0.85f), ObsidianCard)
                            } else {
                                listOf(ObsidianCardElevated, ObsidianCard)
                            }
                        )
                    )
                    .border(
                        1.dp,
                        if (isConnected) EmeraldPrimary.copy(alpha = 0.7f) else ObsidianBorder,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isConnected && active != null) active.flagEmoji else "🛡️",
                            fontSize = 26.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isConnected) "CONNECTED PROXY" else "NO ACTIVE PROXY",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isConnected) EmeraldBright else TextTertiary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isConnected && active != null) active.proxyName else "Tap Home to Connect",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                            if (isConnected && active != null) {
                                Text(
                                    text = "${active.countryName} · ${active.city} · ${active.virtualIp}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniInfoPill(icon = Icons.Rounded.Timer, label = formatDuration(connection.elapsedSeconds))
                    MiniInfoPill(icon = Icons.Rounded.Wifi, label = connection.networkTransport)
                    MiniInfoPill(
                        icon = Icons.Rounded.Public,
                        label = if (isConnected) connection.activeProtocol.displayName else "Public: ${connection.devicePublicIp}"
                    )
                }
            }

            // Live Speed Graph
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Throughput Monitor",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LegendDot(color = EmeraldPrimary, label = "Down")
                        LegendDot(color = CyanUpload, label = "Up")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LiveSpeedChart(
                    samples = connection.speedHistory,
                    isConnected = isConnected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
            }

            // 2x2 KPI Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatKpiCard(
                    title = "Download",
                    value = formatSpeed(connection.downloadMbps, settings.speedUnit),
                    subtitle = "Total: ${formatBytes(connection.totalDownloadBytes)}",
                    icon = Icons.Rounded.ArrowDownward,
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatKpiCard(
                    title = "Upload",
                    value = formatSpeed(connection.uploadMbps, settings.speedUnit),
                    subtitle = "Total: ${formatBytes(connection.totalUploadBytes)}",
                    icon = Icons.Rounded.ArrowUpward,
                    accent = CyanUpload,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatKpiCard(
                    title = "Latency (Ping)",
                    value = if (connection.livePingMs > 0) "${connection.livePingMs} ms" else "—",
                    subtitle = "DNS: ${settings.customDns.ifBlank { settings.dnsProvider.address }}",
                    icon = Icons.Rounded.Speed,
                    accent = AmberBolt,
                    modifier = Modifier.weight(1f)
                )
                StatKpiCard(
                    title = "Packet Loss",
                    value = if (isConnected) String.format("%.1f%%", connection.packetLossPercent) else "—",
                    subtitle = if (settings.adTrackerBlocker) "Ad Block ON" else "Ad Block OFF",
                    icon = Icons.Rounded.NetworkCheck,
                    accent = EmeraldBright,
                    modifier = Modifier.weight(1f)
                )
            }

            // Connection Check Button
            Button(
                onClick = onRunConnectionCheck,
                enabled = !connection.isCheckingSpeed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("run_connection_check_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = OnEmerald
                )
            ) {
                if (connection.isCheckingSpeed) {
                    CircularProgressIndicator(
                        color = OnEmerald,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Checking Network…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.NetworkCheck,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Run Latency & IP Check", fontWeight = FontWeight.Bold)
                }
            }

            connection.lastCheckMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldBright,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Recent Connection History
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Connection History",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (settings.history.isNotEmpty()) {
                    IconButton(onClick = onClearHistory) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear history",
                            tint = TextSecondary
                        )
                    }
                }
            }

            if (settings.history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your recent proxy sessions will appear here after you disconnect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            } else {
                settings.history.take(10).forEach { record ->
                    HistoryRecordCard(record = record)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LiveSpeedChart(
    samples: List<SpeedSample>,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padBottom = 8f
        val drawH = h - padBottom * 2

        // Horizontal grid lines
        for (i in 0..3) {
            val y = padBottom + drawH * (i / 3f)
            drawLine(
                color = ObsidianBorder.copy(alpha = 0.65f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (samples.size < 2 || !isConnected) {
            // Flat baseline
            val midY = h * 0.78f
            drawLine(
                color = EmeraldPrimary.copy(alpha = 0.35f),
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            return@Canvas
        }

        val maxVal = (samples.maxOf { maxOf(it.downloadMbps, it.uploadMbps) } * 1.25f)
            .coerceAtLeast(25f)
        val stepX = w / (samples.size - 1).coerceAtLeast(1)

        fun buildSeriesPath(selector: (SpeedSample) -> Float): Pair<Path, Path> {
            val line = Path()
            val fill = Path()
            samples.forEachIndexed { i, sample ->
                val x = i * stepX
                val y = padBottom + drawH * (1f - (selector(sample) / maxVal).coerceIn(0f, 1f))
                if (i == 0) {
                    line.moveTo(x, y)
                    fill.moveTo(x, h - padBottom)
                    fill.lineTo(x, y)
                } else {
                    val prevX = (i - 1) * stepX
                    val prevY = padBottom + drawH * (1f - (selector(samples[i - 1]) / maxVal).coerceIn(0f, 1f))
                    val cx = (prevX + x) / 2f
                    line.cubicTo(cx, prevY, cx, y, x, y)
                    fill.cubicTo(cx, prevY, cx, y, x, y)
                }
            }
            fill.lineTo(w, h - padBottom)
            fill.close()
            return line to fill
        }

        val (downLine, downFill) = buildSeriesPath { it.downloadMbps }
        val (upLine, _) = buildSeriesPath { it.uploadMbps }

        drawPath(
            path = downFill,
            brush = Brush.verticalGradient(
                colors = listOf(EmeraldPrimary.copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = h
            )
        )
        drawPath(
            path = downLine,
            color = EmeraldBright,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = upLine,
            color = CyanUpload,
            style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun MiniInfoPill(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryRecordCard(record: ConnectionRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = record.flagEmoji, fontSize = 22.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.proxyName,
                fontFamily = MonoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldBright
            )
            Text(
                text = "${record.countryName} · ${record.city} · ${record.protocol}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatDuration(record.durationSeconds),
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                color = TextPrimary
            )
            Text(
                text = formatBytes(record.downloadBytes + record.uploadBytes),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
        }
    }
}
