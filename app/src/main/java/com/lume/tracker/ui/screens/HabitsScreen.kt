package com.lume.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lume.tracker.data.HabitEntity
import com.lume.tracker.data.HabitLogEntity
import com.lume.tracker.data.SleepLogEntity
import com.lume.tracker.ui.components.LumeScreenHeader
import com.lume.tracker.ui.components.fmtMins
import com.lume.tracker.ui.theme.GlassCard
import com.lume.tracker.ui.theme.LocalGlass
import com.lume.tracker.ui.theme.LumePalette
import java.time.LocalDate

@Composable
fun HabitsScreen(
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    sleepLogs: List<SleepLogEntity>,
    onToggleHabit: (Long) -> Unit,
    onAddHabit: (String) -> Unit,
    onUpdateSleep: (Float) -> Unit,
    onOpenSettings: () -> Unit
) {
    val g = LocalGlass.current
    var editingSleep by remember { mutableStateOf(false) }
    var newHabit by remember { mutableStateOf("") }
    val today = LocalDate.now()
    val last7Dates = remember { (6 downTo 0).map { today.minusDays(it.toLong()).toString() } }
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    val todayDone = habits.count { h -> habitLogs.any { it.habitId == h.id && it.dateKey == today.toString() && it.completed } }
    val latestSleep = sleepLogs.firstOrNull()
    val sleepHours = (latestSleep?.totalMinutes ?: 444) / 60f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LumeScreenHeader(
                eyebrow = "Rest & consistency",
                title = "Sleep & Habits",
                onOpenSettings = onOpenSettings,
                trailing = {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(g.glassFill)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("$todayDone/${habits.size}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = g.text)
                    }
                }
            )
        }

        // Sleep glass card (manual slider hidden unless Edit is tapped)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true, cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                        Column {
                            Text(latestSleep?.source ?: "Health Sync Ready", fontSize = 12.sp, color = g.muted)
                            Text(fmtMins(latestSleep?.totalMinutes ?: 444), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = g.text)
                            Text("${latestSleep?.bedtimeLabel ?: "11:30 PM"} → ${latestSleep?.wakeLabel ?: "07:00 AM"}", fontSize = 11.sp, color = g.subtle)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${latestSleep?.qualityScore ?: 88}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = g.accent)
                            Text(
                                if (editingSleep) "Done" else "Edit",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = g.accent,
                                modifier = Modifier.clickable { editingSleep = !editingSleep }
                            )
                        }
                    }

                    // Sleep stage bar using exact palette
                    Row(
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(Modifier.weight(22f).fillMaxSize().background(LumePalette.MyrtleGreen))
                        Box(Modifier.weight(46f).fillMaxSize().background(LumePalette.Wintergreen))
                        Box(Modifier.weight(24f).fillMaxSize().background(LumePalette.PeachCrayola))
                        Box(Modifier.weight(8f).fillMaxSize().background(LumePalette.RedPigment))
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Deep 22%", fontSize = 11.sp, color = g.subtle)
                        Text("Core 46%", fontSize = 11.sp, color = g.subtle)
                        Text("REM 24%", fontSize = 11.sp, color = g.subtle)
                        Text("Awake 8%", fontSize = 11.sp, color = g.subtle)
                    }

                    if (editingSleep) {
                        HorizontalDivider(color = g.divider)
                        Column {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Manual override", fontSize = 12.sp, color = g.muted)
                                Text("${"%.1f".format(sleepHours)}h", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = g.text)
                            }
                            Slider(
                                value = sleepHours,
                                onValueChange = onUpdateSleep,
                                valueRange = 4f..10f,
                                colors = SliderDefaults.colors(
                                    thumbColor = LumePalette.PeachCrayola,
                                    activeTrackColor = LumePalette.MyrtleGreen
                                )
                            )
                        }
                    }

                    // 7-day sleep mini bars
                    Row(
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val sorted = sleepLogs.sortedBy { it.dateKey }.takeLast(7)
                        sorted.forEachIndexed { idx, log ->
                            val frac = (log.totalMinutes / 560f).coerceIn(0.18f, 1f)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((frac * 36).dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (idx == sorted.lastIndex) LumePalette.PeachCrayola
                                            else LumePalette.Wintergreen.copy(alpha = 0.55f)
                                        )
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(dayLetters[idx % 7], fontSize = 10.sp, color = g.subtle)
                            }
                        }
                    }
                }
            }
        }

        // One-tap habits
        items(habits, key = { it.id }) { habit ->
            val accent = LumePalette.parseHex(habit.colorHex)
            val doneToday = habitLogs.any { it.habitId == habit.id && it.dateKey == today.toString() && it.completed }
            val streak = last7Dates.reversed().takeWhile { d ->
                habitLogs.any { it.habitId == habit.id && it.dateKey == d && it.completed }
            }.size

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleHabit(habit.id) },
                strong = doneToday,
                cornerRadius = 20.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (doneToday) accent else Color.Transparent)
                            .border(2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (doneToday) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(habit.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = g.text)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            last7Dates.forEach { d ->
                                val on = habitLogs.any { it.habitId == habit.id && it.dateKey == d && it.completed }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (on) accent else g.divider)
                                )
                            }
                        }
                    }
                    Text("${streak}d", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = g.muted)
                }
            }
        }

        // Quick-add habit row
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newHabit,
                        onValueChange = { newHabit = it },
                        placeholder = { Text("Add a habit…", color = g.subtle, fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = g.text,
                            unfocusedTextColor = g.text,
                            focusedBorderColor = g.accent,
                            unfocusedBorderColor = g.divider
                        )
                    )
                    Button(
                        onClick = {
                            if (newHabit.isNotBlank()) {
                                onAddHabit(newHabit)
                                newHabit = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LumePalette.MyrtleGreen)
                    ) {
                        Text("Add", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
