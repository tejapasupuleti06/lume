package com.lume.tracker.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.lume.tracker.ui.theme.LocalGlass
import com.lume.tracker.ui.theme.LumePalette
import kotlin.math.abs

fun fmtMins(mins: Int): String {
    val h = mins / 60
    val m = mins % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun fmtMoney(currency: String, amount: Double, compact: Boolean = false): String {
    if (compact && abs(amount) >= 1000.0) {
        return "$currency${"%.1f".format(amount / 1000.0)}k"
    }
    return if (currency == "₹") {
        "$currency${"%.0f".format(amount)}"
    } else {
        "$currency${"%.2f".format(amount)}"
    }
}

@Composable
fun LumeScreenHeader(
    eyebrow: String,
    title: String,
    onOpenSettings: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    val g = LocalGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(eyebrow, fontSize = 12.sp, color = g.muted)
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = g.text)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (trailing != null) trailing()
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(g.glassFill)
                    .border(1.dp, g.glassBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = g.text,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val g = LocalGlass.current
    val shape = CircleShape
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) g.chipActiveBg else g.glassFill)
            .border(1.dp, if (selected) g.chipActiveBg else g.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) g.chipActiveText else g.muted
        )
    }
}

@Composable
fun PulseRing(score: Int, size: Dp = 80.dp) {
    val g = LocalGlass.current
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = 7.dp.toPx()
            val inset = stroke / 2f
            drawArc(
                color = g.divider,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.linearGradient(
                    listOf(LumePalette.MyrtleGreen, LumePalette.Wintergreen, LumePalette.PeachCrayola)
                ),
                startAngle = -90f,
                sweepAngle = (score.coerceIn(0, 100) / 100f) * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(score.toString(), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = g.text)
            Text("Pulse", fontSize = 11.sp, color = g.muted)
        }
    }
}

@Composable
fun SectorDonutChart(
    slices: List<Pair<String, Double>>,
    selectedSector: String?,
    centerTitle: String,
    centerSub: String,
    size: Dp = 108.dp
) {
    val g = LocalGlass.current
    val total = slices.sumOf { it.second }.coerceAtLeast(0.01)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = 12.dp.toPx()
            val inset = stroke / 2f
            if (slices.isEmpty()) {
                drawArc(
                    color = g.divider,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - stroke, this.size.height - stroke),
                    style = Stroke(stroke)
                )
            } else {
                var start = -90f
                slices.forEach { (sec, value) ->
                    val sweep = ((value / total) * 360.0).toFloat()
                    val alpha = if (selectedSector == null || selectedSector == sec) 1f else 0.25f
                    drawArc(
                        color = LumePalette.sectorColor(sec).copy(alpha = alpha),
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width - stroke, this.size.height - stroke),
                        style = Stroke(stroke)
                    )
                    start += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = g.text)
            Text(centerSub, fontSize = 11.sp, color = g.subtle)
        }
    }
}

/**
 * Renders the REAL original installed app icon from PackageManager (YouTube, Instagram, etc.).
 */
@Composable
fun RealAppIcon(
    drawable: Drawable?,
    label: String,
    size: Dp = 36.dp
) {
    val bitmap = remember(drawable) {
        drawable?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = label,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(11.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(11.dp))
                .background(LumePalette.MyrtleGreen.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.take(2).uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = LumePalette.PeachCrayola
            )
        }
    }
}

@Composable
fun GlassProgressBar(
    progress: Float,
    color: Color,
    height: Dp = 6.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.22f))
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(height)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
