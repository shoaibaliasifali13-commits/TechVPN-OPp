package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BlueDevices
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldCore
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextPrimary

@Composable
fun TechVpnLogo(
    size: Dp = 32.dp,
    showWordmark: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .semantics { contentDescription = "techVPN shield logo" },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = this.size.width
                val h = this.size.height
                val shieldPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.90f, h * 0.22f)
                    lineTo(w * 0.86f, h * 0.56f)
                    quadraticTo(w * 0.78f, h * 0.82f, w * 0.5f, h * 0.95f)
                    quadraticTo(w * 0.22f, h * 0.82f, w * 0.14f, h * 0.56f)
                    lineTo(w * 0.10f, h * 0.22f)
                    close()
                }
                drawPath(
                    path = shieldPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(EmeraldBright, EmeraldCore)
                    ),
                    style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = shieldPath,
                    color = EmeraldPrimary.copy(alpha = 0.22f)
                )
            }
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = EmeraldBright,
                modifier = Modifier.size(size * 0.48f)
            )
        }
        if (showWordmark) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
                        append("tech")
                    }
                    withStyle(SpanStyle(color = EmeraldPrimary, fontWeight = FontWeight.Bold)) {
                        append("VPN")
                    }
                },
                fontFamily = DisplayFontFamily,
                fontSize = 23.sp,
                letterSpacing = (-0.5).sp
            )
        }
    }
}

@Composable
fun FreeBadge(
    label: String = "FREE",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ObsidianCardElevated)
            .border(1.dp, EmeraldPrimary.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldBright,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * Custom vector globe thumbnail matching the Select Server card visual.
 */
@Composable
fun EmeraldGlobeBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(r, r)
            // Ocean sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF42C4FF), BlueDevices, Color(0xFF0A4D8C)),
                    center = Offset(r * 0.7f, r * 0.65f),
                    radius = r * 1.4f
                ),
                radius = r,
                center = c
            )
            // Stylized emerald continents
            val land1 = Path().apply {
                moveTo(r * 0.35f, r * 0.55f)
                cubicTo(r * 0.55f, r * 0.30f, r * 0.95f, r * 0.40f, r * 0.90f, r * 0.85f)
                cubicTo(r * 0.75f, r * 1.05f, r * 0.55f, r * 1.25f, r * 0.45f, r * 1.00f)
                close()
            }
            val land2 = Path().apply {
                moveTo(r * 1.15f, r * 0.45f)
                cubicTo(r * 1.55f, r * 0.38f, r * 1.75f, r * 0.80f, r * 1.50f, r * 1.22f)
                cubicTo(r * 1.25f, r * 1.35f, r * 1.10f, r * 1.02f, r * 1.18f, r * 0.75f)
                close()
            }
            val land3 = Path().apply {
                moveTo(r * 0.65f, r * 1.30f)
                cubicTo(r * 0.95f, r * 1.25f, r * 1.12f, r * 1.62f, r * 0.82f, r * 1.76f)
                cubicTo(r * 0.58f, r * 1.70f, r * 0.52f, r * 1.45f, r * 0.65f, r * 1.30f)
                close()
            }
            drawPath(land1, color = EmeraldPrimary.copy(alpha = 0.92f))
            drawPath(land2, color = EmeraldCore.copy(alpha = 0.95f))
            drawPath(land3, color = EmeraldBright.copy(alpha = 0.88f))
            // Soft outer rim
            drawCircle(
                color = ObsidianBg.copy(alpha = 0.25f),
                radius = r,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
