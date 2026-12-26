package com.lume.tracker.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object TxKind {
    const val EXPENSE = "expense"
    const val SELF_TRANSFER = "self_transfer"
    const val REFUND = "refund"
}

enum class Sector(val key: String, val label: String, val defaultBudgetInr: Double) {
    FOOD("Food", "Food & Dining", 18000.0),
    TRANSPORT("Transport", "Transport", 6500.0),
    SHOPPING("Shopping", "Shopping", 10000.0),
    BILLS("Bills", "Bills & Rent", 45000.0),
    ENTERTAINMENT("Entertainment", "Entertainment", 4500.0),
    HEALTH("Health", "Health", 6000.0);

    companion object {
        fun fromKey(key: String): Sector = entries.firstOrNull {
            it.key.equals(key, ignoreCase = true)
        } ?: SHOPPING
    }
}

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["fingerprint"], unique = true)]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val merchant: String,
    val amount: Double,
    val sector: String,
    val source: String,          // e.g. "Auto · UPI", "Auto · SMS", "Auto · Card", "Manual"
    val kind: String = TxKind.EXPENSE,
    val recurring: Boolean = false,
    val fingerprint: String
)

@Entity(tableName = "merchant_rules")
data class MerchantRuleEntity(
    @PrimaryKey val pattern: String,
    val sector: String
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "dateKey"]
)
data class HabitLogEntity(
    val habitId: Long,
    val dateKey: String,         // YYYY-MM-DD
    val completed: Boolean = true
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Personal",
    val priority: String = "Normal",   // High | Normal | Low
    val dueLabel: String = "Today",
    val completed: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey val dateKey: String,
    val bedtimeLabel: String = "11:30 PM",
    val wakeLabel: String = "07:00 AM",
    val totalMinutes: Int,
    val deepPct: Int = 22,
    val corePct: Int = 46,
    val remPct: Int = 24,
    val awakePct: Int = 8,
    val qualityScore: Int,
    val source: String = "Manual Override"
)

@Entity(tableName = "app_limits")
data class AppLimitEntity(
    @PrimaryKey val packageName: String,
    val limitMinutes: Int
)
