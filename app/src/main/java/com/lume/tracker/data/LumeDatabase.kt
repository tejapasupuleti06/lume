package com.lume.tracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.time.LocalDate

@Database(
    entities = [
        TransactionEntity::class,
        MerchantRuleEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        TaskEntity::class,
        SleepLogEntity::class,
        AppLimitEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LumeDatabase : RoomDatabase() {
    abstract fun dao(): LumeDao

    companion object {
        @Volatile
        private var INSTANCE: LumeDatabase? = null

        fun get(context: Context): LumeDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumeDatabase::class.java,
                    "lume_local.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }

        suspend fun seedIfNeeded(database: LumeDatabase) {
            val dao = database.dao()
            if (dao.countRules() > 0) return

            // Starter auto-classification rules for popular merchants (India + Global)
            val rules = listOf(
                "swiggy" to "Food", "zomato" to "Food", "starbucks" to "Food", "coffee" to "Food",
                "cafe" to "Food", "restaurant" to "Food", "blinkit" to "Food", "zepto" to "Food",
                "instamart" to "Food", "bigbasket" to "Food", "dominos" to "Food", "bakery" to "Food",
                "uber" to "Transport", "ola" to "Transport", "rapido" to "Transport", "metro" to "Transport",
                "irctc" to "Transport", "petrol" to "Transport", "fuel" to "Transport", "hpcl" to "Transport",
                "amazon" to "Shopping", "flipkart" to "Shopping", "myntra" to "Shopping", "ajio" to "Shopping",
                "zara" to "Shopping", "uniqlo" to "Shopping", "ikea" to "Shopping", "mall" to "Shopping",
                "rent" to "Bills", "electric" to "Bills", "bescom" to "Bills", "jio" to "Bills",
                "airtel" to "Bills", "broadband" to "Bills", "wifi" to "Bills", "water" to "Bills",
                "netflix" to "Entertainment", "spotify" to "Entertainment", "bookmyshow" to "Entertainment",
                "cinema" to "Entertainment", "prime" to "Entertainment", "hotstar" to "Entertainment",
                "pharmacy" to "Health", "apollo" to "Health", "1mg" to "Health", "hospital" to "Health",
                "clinic" to "Health", "gym" to "Health", "cult" to "Health", "lab" to "Health"
            )
            rules.forEach { (pattern, sector) -> dao.upsertRule(MerchantRuleEntity(pattern, sector)) }

            if (dao.getAllHabits().isEmpty()) {
                val habits = listOf(
                    HabitEntity(name = "Drink 2.5L Water", colorHex = "#1D7874"),
                    HabitEntity(name = "Morning Walk (30m)", colorHex = "#679289"),
                    HabitEntity(name = "Read 20 Minutes", colorHex = "#F4C095"),
                    HabitEntity(name = "Evening Stretch", colorHex = "#47A396"),
                    HabitEntity(name = "No Phone After 11 PM", colorHex = "#EE2E31")
                )
                habits.forEach { dao.insertHabit(it) }
            }

            if (dao.getAllTasks().isEmpty()) {
                dao.insertTask(
                    TaskEntity(
                        title = "Grant Usage & Notification Access in Settings",
                        category = "Personal",
                        priority = "High",
                        dueLabel = "Setup"
                    )
                )
            }

            val today = LocalDate.now()
            val sampleMins = listOf(410, 435, 390, 470, 425, 485, 444)
            sampleMins.forEachIndexed { idx, mins ->
                val date = today.minusDays((6 - idx).toLong()).toString()
                val quality = (56 + ((mins - 240) / 360.0) * 40).toInt().coerceIn(52, 96)
                dao.upsertSleep(
                    SleepLogEntity(
                        dateKey = date,
                        totalMinutes = mins,
                        qualityScore = quality,
                        source = "Baseline"
                    )
                )
            }
        }
    }
}
