package com.lume.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lume.tracker.data.TaskEntity
import com.lume.tracker.ui.components.GlassChip
import com.lume.tracker.ui.components.GlassProgressBar
import com.lume.tracker.ui.components.LumeScreenHeader
import com.lume.tracker.ui.theme.GlassCard
import com.lume.tracker.ui.theme.LocalGlass
import com.lume.tracker.ui.theme.LumePalette

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    onAddTask: (String, String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onOpenSettings: () -> Unit
) {
    val g = LocalGlass.current
    var filter by remember { mutableStateOf("All") }
    var newTitle by remember { mutableStateOf("") }
    var newCat by remember { mutableStateOf("Personal") }

    val doneCount = tasks.count { it.completed }
    val pct = if (tasks.isEmpty()) 0 else (doneCount * 100 / tasks.size)
    val shown = tasks.filter { filter == "All" || it.category == filter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LumeScreenHeader(
                eyebrow = "Stay uncluttered",
                title = "To-Do List",
                onOpenSettings = onOpenSettings,
                trailing = {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(g.glassFill)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("$pct%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = g.text)
                    }
                }
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true, cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("$doneCount of ${tasks.size} tasks completed", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = g.text)
                        Text("${tasks.size - doneCount} left", fontSize = 12.sp, color = g.subtle)
                    }
                    GlassProgressBar(pct / 100f, LumePalette.PeachCrayola, height = 8.dp)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            placeholder = { Text("Add a new task…", color = g.subtle, fontSize = 13.sp) },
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
                                if (newTitle.isNotBlank()) {
                                    onAddTask(newTitle, newCat)
                                    newTitle = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LumePalette.MyrtleGreen)
                        ) {
                            Text("Add", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Personal", "Finance", "Health").forEach { c ->
                            GlassChip(c, newCat == c) { newCat = c }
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
                listOf("All", "Personal", "Finance", "Health").forEach { f ->
                    GlassChip(f, filter == f) { filter = f }
                }
            }
        }

        items(shown, key = { it.id }) { task ->
            val pColor = when (task.priority) {
                "High" -> LumePalette.RedPigment
                "Low" -> LumePalette.Wintergreen
                else -> LumePalette.MyrtleGreen
            }
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleTask(task) },
                cornerRadius = 18.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (task.completed) LumePalette.MyrtleGreen else Color.Transparent)
                            .border(2.dp, if (task.completed) LumePalette.MyrtleGreen else LumePalette.Wintergreen.copy(alpha = 0.65f), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.completed) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            task.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (task.completed) g.subtle else g.text,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(pColor))
                            Text("${task.category} · ${task.dueLabel}", fontSize = 11.sp, color = g.subtle)
                        }
                    }
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Delete",
                        tint = g.subtle,
                        modifier = Modifier.size(18.dp).clickable { onDeleteTask(task.id) }
                    )
                }
            }
        }
    }
}
