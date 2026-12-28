package com.example.a216718_rimaniza_lab1

import kotlin.math.roundToInt

// Each wellness activity has its own data class.
data class SleepData(val sleepStartMinutes: Int = 23 * 60, val wakeMinutes: Int = 6 * 60 + 30) {
    val sleepMinutes: Int get() = (wakeMinutes - sleepStartMinutes + 1440) % 1440
    val sleepHours: Double get() = sleepMinutes / 60.0
    val sleepProgress: Int get() = (sleepMinutes * 100.0 / 480).roundToInt().coerceIn(0, 100)
}

data class WaterData(val waterGlasses: Int = 0, val waterGoal: Int = 8) {
    val waterProgress: Int get() = if (waterGoal > 0) (waterGlasses * 100.0 / waterGoal).roundToInt().coerceIn(0, 100) else 0
}

data class ActivityData(val steps: Int = 0, val stepGoal: Int = 8000) {
    val stepProgress: Int get() = if (stepGoal > 0) (steps * 100.0 / stepGoal).roundToInt().coerceIn(0, 100) else 0
    val distanceKm: Double get() = steps * 0.70 / 1000.0
}

data class MoodData(val mood: String = "Happy")

data class ProfileData(val name: String = "Ain Zahirah", val activityLevel: String = "Light", val about: String = "")

// A combined read-only snapshot for the existing Home, Summary and Profile UI.
// All editable state belongs to WellnessViewModel.
data class WellnessData(
    val sleep: SleepData = SleepData(),
    val water: WaterData = WaterData(),
    val activity: ActivityData = ActivityData(),
    val moodData: MoodData = MoodData()
) {
    val sleepStartMinutes get() = sleep.sleepStartMinutes
    val wakeMinutes get() = sleep.wakeMinutes
    val sleepMinutes get() = sleep.sleepMinutes
    val sleepHours get() = sleep.sleepHours
    val sleepProgress get() = sleep.sleepProgress
    val waterGlasses get() = water.waterGlasses
    val waterGoal get() = water.waterGoal
    val waterProgress get() = water.waterProgress
    val steps get() = activity.steps
    val stepGoal get() = activity.stepGoal
    val stepProgress get() = activity.stepProgress
    val distanceKm get() = activity.distanceKm
    val mood get() = moodData.mood
    val wellnessScore: Int get() = ((sleepProgress + waterProgress + stepProgress) / 3.0).roundToInt()
}


 data class WaterRecord(val number: Int, val glasses: Int = 1, val date: String? = null, val time: String? = null)


data class DailyReminder(val title: String, val time: String, val enabled: Boolean = false)
data class WellnessHistory(val timestamp: Long, val data: WellnessData)
