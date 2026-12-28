package com.example.a216718_rimaniza_lab1

import androidx.room.*
import java.text.SimpleDateFormat
import java.util.*

internal data class DatabaseStamp(val date: String, val time: String)

internal fun databaseStamp(ms: Long = System.currentTimeMillis()): DatabaseStamp {
    val zone = TimeZone.getTimeZone("Asia/Kuala_Lumpur")
    fun format(pattern: String) = SimpleDateFormat(pattern, Locale.US).apply {
        timeZone = zone
    }.format(Date(ms))
    return DatabaseStamp(format("yyyy-MM-dd"), format("HH:mm:ss"))
}

data class WellnessValues(
    val sleepStartMinutes: Int = 1380,
    val wakeMinutes: Int = 390,
    val waterGlasses: Int = 0,
    val waterGoal: Int = 8,
    val steps: Int = 0,
    val stepGoal: Int = 8000,
    val mood: String = "Happy"
) {
    fun toData() = WellnessData(SleepData(sleepStartMinutes, wakeMinutes),
        WaterData(waterGlasses, waterGoal), ActivityData(steps, stepGoal), MoodData(mood))
}

@Entity(tableName = "wellness")
data class WellnessEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Ain Zahirah",
    val activityLevel: String = "Light",
    val about: String = "",
    val darkMode: Boolean = false,
    val waterGoal: Int = 8,
    val date: String? = null,
    val time: String? = null
)

@Entity(tableName = "sleep_records")
data class SleepEntity(
    @PrimaryKey val id: Int = 1,
    val sleepStartMinutes: Int = 1380,
    val wakeMinutes: Int = 390,
    val date: String? = null,
    val time: String? = null
)

@Entity(tableName = "mood_records")
data class MoodEntity(
    @PrimaryKey val id: Int = 1,
    val mood: String = "Happy",
    val date: String? = null,
    val time: String? = null
)

@Entity(tableName = "activity_records")
data class ActivityEntity(
    @PrimaryKey val id: Int = 1,
    val steps: Int = 0,
    val stepGoal: Int = 8000,
    val date: String? = null,
    val time: String? = null
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val reminderTime: String,
    val enabled: Boolean = false,
    val date: String? = null,
    val time: String? = null
)

@Entity(tableName = "water_records")
data class WaterRecordEntity(
    @PrimaryKey val number: Int,
    val glasses: Int = 1,
    val date: String? = null,
    val time: String? = null
)

@Entity(tableName = "wellness_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val date: String?,
    val time: String?,
    @Embedded val values: WellnessValues
)

// UI-only aggregate, not a database table.
data class WellnessState(val settings: WellnessEntity, val sleep: SleepEntity,
    val mood: MoodEntity, val activity: ActivityEntity, val water: List<WaterRecordEntity>,
    val reminders: List<ReminderEntity>) {
    val values get() = WellnessValues(sleep.sleepStartMinutes, sleep.wakeMinutes,
        water.sumOf { it.glasses }, settings.waterGoal, activity.steps, activity.stepGoal, mood.mood)
}
