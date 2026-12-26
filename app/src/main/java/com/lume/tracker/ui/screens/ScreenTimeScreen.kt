package com.lume.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lume.tracker.tracking.AppUsageInfo
import com.lume.tracker.tracking.UsageTracker
import com.lume.tracker.ui.components.GlassChip
import com.lume.tracker.ui.components.GlassProgressBar
import com.lume.tracker.ui.components.LumeScreenHeader
import com.lume.tracker.ui.components.RealAppIcon
import com.lume.tracker.ui.components.fmtMins
import com.lume.tracker.ui.theme.GlassCard
import com.lume.tracker.ui.theme.LocalGlass
import com.lume.tracker.ui.theme.LumePalette

@Composable
fun ScreenTimeScreen(
    hasUsagePerm: Boolean,
    appUsage: List<AppUsageInfo>,
    daysBack: Int,
    cooldownEnabled: Boolean,
    onChangeRange: (Int) -> Unit,
    onAddLimit: (String, Int, Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val g = LocalGlass.current
    val context = LocalContext.current
    var selectedCat by remember { mutableStateOf("All") }
    var cooldownApp by remember { mutableStateOf<AppUsageInfo?>(null) }

    val cats = listOf("All", "Social", "Work", "Media", "Utility")
    val filtered = appUsage.filter { selectedCat == "All" || it.category == selectedCat }
    val totalMins = appUsage.sumOf { it.minutes }
    val maxMins = (appUsage.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LumeScreenHeader(
                eyebrow = "Real icons · Every app",
                title = "Screen Time",
                onOpenSettings = onOpenSettings,
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(g.glassFill)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(1 to "Day", 7 to "7D").forEach { (d, lbl) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (daysBack == d) g.chipActiveBg else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable { onChangeRange(d) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (daysBack == d) g.chipActiveText else g.muted)
                            }
                        }
                    }
                }
            )
        }

        if (!hasUsagePerm) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), strong = true, cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Usage Access Required", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = g.text)
                        Text(
                            "Allow Lume to read app usage stats so it can show exact time and real icons for YouTube, Instagram, WhatsApp, and every app on your phone.",
                            fontSize = 13.sp,
                            color = g.muted,
                            lineHeight = 18.sp
                        )
                        Button(
                            onClick = { UsageTracker.openUsageAccessSettings(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = LumePalette.MyrtleGreen)
                        ) {
                            Text("Grant Usage Access", color = g.text)
                        }
                    }
                }
            }
        } else {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), strong = true, cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Bottom) {
                            Column {
                                Text(fmtMins(totalMins), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = g.text)
                                Text(
                                    if (daysBack == 1) "${appUsage.size} apps used today"
                                    else "Daily avg: ${fmtMins(totalMins / daysBack)}",
                                    fontSize = 12.sp,
                                    color = g.muted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(g.glassFill)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("Live", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = g.accent)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cats.forEach { cat ->
                        GlassChip(cat, selectedCat == cat) { selectedCat = cat }
                    }
                }
            }

            items(filtered, key = { it.packageName }) { app ->
                val over = app.minutes > app.limitMinutes
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (cooldownEnabled && over) cooldownApp = app
                        },
                    cornerRadius = 20.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // REAL installed app icon!
                            RealAppIcon(app.icon, app.label, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(app.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = g.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (over) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(LumePalette.RedPigment.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text("Over", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = LumePalette.RedPigment)
                                        }
                                    }
                                }
                                Text("${app.category} · Limit ${fmtMins(app.limitMinutes)}", fontSize = 11.sp, color = g.subtle)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(fmtMins(app.minutes), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = g.text)
                                val pct = if (totalMins > 0) (app.minutes * 100 / totalMins) else 0
                                Text("$pct%", fontSize = 11.sp, color = g.subtle)
                            }
                        }
                        GlassProgressBar(
                            progress = app.minutes.toFloat() / maxMins.toFloat(),
                            color = if (over) LumePalette.RedPigment else LumePalette.Wintergreen
                        )
                    }
                }
            }
        }
    }

    cooldownApp?.let { app ->
        AlertDialog(
            onDismissRequest = { cooldownApp = null },
            containerColor = g.sheetFill,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RealAppIcon(app.icon, app.label, size = 32.dp)
                    Text("Take a gentle breather", color = g.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            },
            text = {
                Text(
                    "You've spent ${fmtMins(app.minutes)} on ${app.label} (limit ${fmtMins(app.limitMinutes)}).",
                    color = g.muted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { cooldownApp = null }) {
                    Text("Close for now", color = g.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    val base = if (daysBack <= 1) app.limitMinutes else app.limitMinutes / daysBack
                    onAddLimit(app.packageName, base, 15)
                    cooldownApp = null
                }) {
                    Text("Add 15 min", color = g.muted)
                }
            }
        )
    }
}
