package com.lume.tracker.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object LumeExport {
    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())

    fun shareExpensesCsv(context: Context, currency: String, txs: List<TransactionEntity>) {
        val sb = StringBuilder()
        sb.appendLine("Date,Merchant,Sector,Type,Recurring,Amount ($currency),Source")
        txs.forEach { t ->
            val date = fmt.format(Instant.ofEpochMilli(t.timestampMs))
            val merch = t.merchant.replace("\"", "\"\"")
            sb.appendLine("$date,\"$merch\",${t.sector},${t.kind},${if (t.recurring) "Yes" else "No"},${"%.2f".format(t.amount)},${t.source}")
        }
        shareFile(context, "lume-expenses.csv", "text/csv", sb.toString())
    }

    fun shareJsonBackup(
        context: Context,
        txs: List<TransactionEntity>,
        rules: List<MerchantRuleEntity>,
        habits: List<HabitEntity>,
        tasks: List<TaskEntity>
    ) {
        val root = JSONObject()
        root.put("exportedAt", System.currentTimeMillis())

        val txArr = JSONArray()
        txs.forEach { t ->
            txArr.put(
                JSONObject()
                    .put("timestampMs", t.timestampMs)
                    .put("merchant", t.merchant)
                    .put("amount", t.amount)
                    .put("sector", t.sector)
                    .put("source", t.source)
                    .put("kind", t.kind)
                    .put("recurring", t.recurring)
            )
        }
        root.put("transactions", txArr)

        val ruleArr = JSONArray()
        rules.forEach { r ->
            ruleArr.put(JSONObject().put("pattern", r.pattern).put("sector", r.sector))
        }
        root.put("merchantRules", ruleArr)

        val habitArr = JSONArray()
        habits.forEach { h ->
            habitArr.put(JSONObject().put("name", h.name).put("colorHex", h.colorHex))
        }
        root.put("habits", habitArr)

        val taskArr = JSONArray()
        tasks.forEach { tk ->
            taskArr.put(
                JSONObject()
                    .put("title", tk.title)
                    .put("category", tk.category)
                    .put("priority", tk.priority)
                    .put("completed", tk.completed)
            )
        }
        root.put("tasks", taskArr)

        shareFile(context, "lume-backup.json", "application/json", root.toString(2))
    }

    private fun shareFile(context: Context, filename: String, mimeType: String, content: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, filename)
        file.writeText(content)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share $filename").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
