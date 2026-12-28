package com.example.a216718_rimaniza_lab1

data class WellnessRecommendation(
    val title: String,
    val measurement: String,
    val status: String,
    val suggestion: String,
    val progress: Int? = null,
    val recorded: String? = null
)

// Pure, deterministic rules: use the SAME observable Room aggregate as Summary.
// No external health service, no diagnosis, and no assumptions that default
// sleep or mood values have actually been recorded by the account.
internal fun buildRecommendations(state: WellnessState): List<WellnessRecommendation> {
    val data = state.values.toData()
    fun timestamp(date: String?, time: String?): String? =
        date?.let { if (time.isNullOrBlank()) it else "$it $time" }
    val lastWater = state.water.lastOrNull()
    val waterReached = data.waterGlasses >= data.waterGoal
    val stepReached = data.steps >= data.stepGoal
    val sleepLogged = state.sleep.date != null
    val moodLogged = state.mood.date != null
    val hours = data.sleepMinutes / 60
    val minutes = data.sleepMinutes % 60
    return listOf(
        WellnessRecommendation(
            "Water",
            "${data.waterGlasses} / ${data.waterGoal} glasses recorded",
            when {
                state.water.isEmpty() -> "No glasses currently recorded"
                waterReached -> "Personal goal reached"
                else -> "${data.waterGoal - data.waterGlasses} glasses to your recorded goal"
            },
            when {
                state.water.isEmpty() -> "Log a water break in Water Tracker when you have one."
                waterReached -> "Your logged total meets your own goal. Follow your individual hydration needs rather than trying to exceed the goal."
                else -> "Consider a water break when appropriate for you; log it to update your progress."
            },
            data.waterProgress, timestamp(lastWater?.date, lastWater?.time)
        ),
        WellnessRecommendation(
            "Sleep",
            if (sleepLogged) "${hours}h ${minutes}m recorded" else "No sleep record yet",
            when {
                !sleepLogged -> "Awaiting your first entry"
                data.sleepMinutes < 480 -> "Below the app's 8-hour reference"
                else -> "At or above the app's 8-hour reference"
            },
            when {
                !sleepLogged -> "Save your bedtime and wake-up time in Sleep Tracker to get a suggestion based on your recorded sleep."
                data.sleepMinutes < 480 -> "Try setting aside time for a relaxing bedtime routine and a regular sleep schedule that suits you."
                else -> "Keep a consistent routine that works for you. A recorded duration alone does not measure sleep quality."
            },
            if (sleepLogged) data.sleepProgress else null,
            timestamp(state.sleep.date, state.sleep.time)
        ),
        WellnessRecommendation(
            "Physical Activity",
            "${data.steps} / ${data.stepGoal} steps recorded",
            when {
                data.steps == 0 -> "No steps currently recorded"
                stepReached -> "Personal goal reached"
                else -> "${data.stepGoal - data.steps} steps to your recorded goal"
            },
            when {
                data.steps == 0 -> "Open Step Tracker and start recording movement if your device supports it. No recorded steps does not necessarily mean you have been inactive."
                stepReached -> "You reached your recorded goal. Take time to rest if needed."
                else -> "If suitable for you, consider gentle movement or a short walk and record it with your tracker."
            },
            data.stepProgress, timestamp(state.activity.date, state.activity.time)
        ),
        WellnessRecommendation(
            "Mood",
            if (moodLogged) "Latest recorded mood: ${data.mood}" else "No mood record yet",
            if (moodLogged) "Based on your latest check-in" else "Awaiting your first entry",
            if (!moodLogged) "Choose and save a mood in Mood Tracker to personalise your suggestion."
            else when (data.mood) {
                "Sad" -> "Give yourself time to pause. Consider reaching out to someone you trust or seeking support if you need it."
                "Okay" -> "Try a relaxing or enjoyable activity that fits your day."
                else -> "Notice what you enjoyed and make time for activities that support your well-being."
            },
            recorded = timestamp(state.mood.date, state.mood.time)
        )
    )
}
