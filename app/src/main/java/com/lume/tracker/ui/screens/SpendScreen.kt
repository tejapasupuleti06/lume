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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lume.tracker.data.LumeSettings
import com.lume.tracker.data.Sector
import com.lume.tracker.data.TransactionEntity
import com.lume.tracker.data.TxKind
import com.lume.tracker.ui.components.GlassChip
import com.lume.tracker.ui.components.GlassProgressBar
import com.lume.tracker.ui.components.LumeScreenHeader
import com.lume.tracker.ui.components.SectorDonutChart
import com.lume.tracker.ui.components.fmtMoney
import com.lume.tracker.ui.theme.GlassCard
import com.lume.tracker.ui.theme.LocalGlass
import com.lume.tracker.ui.theme.LumePalette
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun SpendScreen(
    settings: LumeSettings,
    transactions: List<TransactionEntity>,
    onUpdateSector: (TransactionEntity, String) -> Unit,
    onUpdateKind: (TransactionEntity, String) -> Unit,
    onToggleRecurring: (TransactionEntity) -> Unit,
    onOpenSettings: () -> Unit
) {
    val g = LocalGlass.current
    var typeTab by remember { mutableStateOf("All") }
    var sectorFilter by remember { mutableStateOf<String?>(null) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    val timeFmt = remember { DateTimeFormatter.ofPattern("dd MMM · HH:mm").withZone(ZoneId.systemDefault()) }

    val expensesOnly = transactions.filter { it.kind == TxKind.EXPENSE }
    val netTotal = transactions.sumOf {
        when (it.kind) {
            TxKind.SELF_TRANSFER -> if (settings.excludeTransfers) 0.0 else it.amount
            TxKind.REFUND -> -it.amount
            else -> it.amount
        }
    }.coerceAtLeast(0.0)
    val fixedTotal = expensesOnly.filter { it.recurring }.sumOf { it.amount }
    val flexTotal = transactions.filter { !it.recurring }.sumOf {
        when (it.kind) {
            TxKind.SELF_TRANSFER -> if (settings.excludeTransfers) 0.0 else it.amount
            TxKind.REFUND -> -it.amount
            else -> it.amount
        }
    }.coerceAtLeast(0.0)

    val bySector = Sector.entries.map { sec ->
        sec.key to expensesOnly.filter { it.sector.equals(sec.key, true) }.sumOf { it.amount }
    }
    val nonZeroSlices = bySector.filter { it.second > 0.0 }.sortedByDescending { it.second }
    val warnings = Sector.entries.filter { sec ->
        val used = bySector.firstOrNull { it.first == sec.key }?.second ?: 0.0
        used / sec.defaultBudgetInr >= 0.8
    }

    val shown = transactions.filter { tx ->
        val okType = when (typeTab) {
            "Flexible" -> !tx.recurring
            "Recurring" -> tx.recurring
            else -> true
        }
        val okSec = sectorFilter == null || tx.sector.equals(sectorFilter, true)
        okType && okSec
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LumeScreenHeader(
                eyebrow = "Auto-logged · 6 sectors",
                title = "Expenses",
                onOpenSettings = onOpenSettings
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true, cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SectorDonutChart(
                            slices = nonZeroSlices,
                            selectedSector = sectorFilter,
                            centerTitle = fmtMoney(settings.currency, netTotal, true),
                            centerSub = if (settings.excludeTransfers) "Net" else "All"
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (nonZeroSlices.isEmpty()) {
                                Text("No payments captured yet. Use Settings → Test Payment to preview.", fontSize = 12.sp, color = g.muted)
                            } else {
                                val sliceSum = nonZeroSlices.sumOf { it.second }.coerceAtLeast(1.0)
                                nonZeroSlices.take(4).forEach { (sec, amt) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (sectorFilter == sec) g.activePillFill else Color.Transparent)
                                            .clickable { sectorFilter = if (sectorFilter == sec) null else sec }
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(Modifier.size(8.dp).clip(CircleShape).background(LumePalette.sectorColor(sec)))
                                            Text(sec, fontSize = 12.sp, color = g.text)
                                        }
                                        Text("${((amt / sliceSum) * 100).toInt()}%", fontSize = 12.sp, color = g.muted, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = g.divider)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.14f)).padding(10.dp)) {
                            Column {
                                Text("Fixed / Recurring", fontSize = 11.sp, color = g.subtle)
                                Text(fmtMoney(settings.currency, fixedTotal, true), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = g.text)
                            }
                        }
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.14f)).padding(10.dp)) {
                            Column {
                                Text("Daily Flexible", fontSize = 11.sp, color = g.subtle)
                                Text(fmtMoney(settings.currency, flexTotal, true), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = g.text)
                            }
                        }
                    }
                }
            }
        }

        if (warnings.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(LumePalette.RedPigment))
                        Text(
                            "Budget Alert: " + warnings.joinToString(" · ") { sec ->
                                val used = bySector.first { it.first == sec.key }.second
                                "${sec.key} ${((used / sec.defaultBudgetInr) * 100).toInt()}%"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = g.warnText
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Flexible", "Recurring").forEach { lbl ->
                        GlassChip(lbl, typeTab == lbl) { typeTab = lbl }
                    }
                }
                if (sectorFilter != null) {
                    Text(
                        "Clear",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = g.accent,
                        modifier = Modifier.clickable { sectorFilter = null }
                    )
                }
            }
        }

        if (shown.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Text(
                        "No transactions here yet. Once Notification Access is enabled, every UPI/Card/Bank alert will log itself automatically.",
                        fontSize = 12.sp,
                        color = g.muted,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(shown, key = { it.id }) { tx ->
                val isTransfer = tx.kind == TxKind.SELF_TRANSFER
                val isRefund = tx.kind == TxKind.REFUND
                val sign = if (isRefund) "+" else if (isTransfer) "" else "-"
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingTx = tx },
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(LumePalette.sectorColor(tx.sector).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(LumePalette.sectorColor(tx.sector)))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.merchant, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = g.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                buildString {
                                    append("${tx.sector} · ${tx.source}")
                                    if (tx.recurring) append(" · Fixed")
                                    if (isTransfer) append(" · Excluded")
                                    if (isRefund) append(" · Refund")
                                },
                                fontSize = 11.sp,
                                color = g.subtle
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "$sign${fmtMoney(settings.currency, tx.amount)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRefund) g.accent else g.text
                            )
                            Text(timeFmt.format(Instant.ofEpochMilli(tx.timestampMs)), fontSize = 10.sp, color = g.subtle)
                        }
                    }
                }
            }
        }

        // Monthly Sector Budgets
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SECTOR BUDGETS (MONTHLY)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = g.muted)
                    Sector.entries.forEach { sec ->
                        val used = bySector.firstOrNull { it.first == sec.key }?.second ?: 0.0
                        val pct = ((used / sec.defaultBudgetInr) * 100).toInt()
                        val warn = pct >= 80
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(LumePalette.sectorColor(sec.key)))
                                    Text(sec.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = g.text)
                                    if (warn) Text("($pct%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LumePalette.RedPigment)
                                }
                                Text(
                                    "${fmtMoney(settings.currency, used, true)} / ${fmtMoney(settings.currency, sec.defaultBudgetInr, true)}",
                                    fontSize = 11.sp,
                                    color = g.muted
                                )
                            }
                            GlassProgressBar(
                                progress = (used / sec.defaultBudgetInr).toFloat(),
                                color = if (warn) LumePalette.RedPigment else LumePalette.sectorColor(sec.key)
                            )
                        }
                    }
                }
            }
        }
    }

    editingTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { editingTx = null },
            containerColor = g.sheetFill,
            title = { Text(tx.merchant, color = g.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pick sector (auto-saves a rule for future alerts):", fontSize = 12.sp, color = g.muted)
                    Sector.entries.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { sec ->
                                GlassChip(sec.key, tx.sector.equals(sec.key, true)) {
                                    onUpdateSector(tx, sec.key)
                                    editingTx = tx.copy(sector = sec.key)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = g.divider)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(TxKind.EXPENSE to "Expense", TxKind.SELF_TRANSFER to "Transfer", TxKind.REFUND to "Refund").forEach { (k, lbl) ->
                            GlassChip(lbl, tx.kind == k) {
                                onUpdateKind(tx, k)
                                editingTx = tx.copy(kind = k)
                            }
                        }
                    }
                    TextButton(onClick = {
                        onToggleRecurring(tx)
                        editingTx = tx.copy(recurring = !tx.recurring)
                    }) {
                        Text(
                            if (tx.recurring) "Marked as Fixed Bill (tap to make Flexible)"
                            else "Mark as Fixed / Recurring Bill",
                            color = g.accent,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingTx = null }) {
                    Text("Done", color = g.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}
