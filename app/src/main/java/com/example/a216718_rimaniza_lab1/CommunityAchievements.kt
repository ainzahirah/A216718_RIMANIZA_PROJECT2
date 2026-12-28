package com.example.a216718_rimaniza_lab1

// The cloud receives only these choices, not a Room entity or personal history.
enum class CommunityCategory(val key: String, val title: String, val description: String) {
    WATER("water", "Water Goal Achieved", "Reached my personal water goal."),
    ACTIVITY("activity", "Activity Goal Achieved", "Reached my personal step goal."),
    SLEEP("sleep", "Sleep Routine Recorded", "Recorded my sleep routine."),
    WELLNESS("wellness", "Wellness Progress", "Shared my wellness progress score.");

    companion object {
        fun fromKey(key: String?) = entries.firstOrNull { it.key == key }
    }
}

data class CommunityAchievement(
    val category: CommunityCategory,
    val localDetail: String,
    val available: Boolean,
    val score: Int? = null
)

data class CommunityPostDraft(
    val category: CommunityCategory,
    val displayName: String,
    val score: Int? = null
)

internal const val DEFAULT_COMMUNITY_NAME = "Community member"
internal const val MAX_COMMUNITY_NAME_LENGTH = 24
internal fun validCommunityName(name: String) =
    name.matches(Regex("[A-Za-z0-9 _-]{1,24}")) && name == name.trim()

internal fun communityDisplayName(input: String): String =
    input.trim().ifBlank { DEFAULT_COMMUNITY_NAME }

// The same saved aggregate used by Summary and Recommendations is observed in Community.
// Goals are compared as entered by the user, not as health recommendations.
internal fun buildCommunityAchievements(state: WellnessState): List<CommunityAchievement> {
    val data = state.values.toData()
    val waterLogged = state.water.isNotEmpty() && data.waterGlasses > 0
    val movementLogged = data.steps > 0
    val sleepLogged = state.sleep.date != null &&
        state.sleep.sleepStartMinutes in 0..1439 && state.sleep.wakeMinutes in 0..1439 &&
        state.sleep.sleepStartMinutes != state.sleep.wakeMinutes
    val scoreAvailable = sleepLogged && (waterLogged || movementLogged)

    return listOf(
        CommunityAchievement(
            CommunityCategory.WATER,
            "${data.waterGlasses} / ${data.waterGoal} glasses recorded",
            waterLogged && data.waterGoal > 0 && data.waterGlasses >= data.waterGoal
        ),
        CommunityAchievement(
            CommunityCategory.ACTIVITY,
            "${data.steps} / ${data.stepGoal} steps recorded",
            movementLogged && data.stepGoal > 0 && data.steps >= data.stepGoal
        ),
        CommunityAchievement(
            CommunityCategory.SLEEP,
            if (sleepLogged) "Sleep routine saved" else "Save a sleep record first",
            sleepLogged
        ),
        CommunityAchievement(
            CommunityCategory.WELLNESS,
            if (scoreAvailable) "Current app progress score: ${data.wellnessScore}/100"
            else "Save sleep and record water or steps first",
            scoreAvailable,
            if (scoreAvailable) data.wellnessScore else null
        )
    )
}

internal fun CommunityAchievement.toDraft(displayName: String): CommunityPostDraft? {
    val name = communityDisplayName(displayName)
    if (!available || !validCommunityName(name)) return null
    return CommunityPostDraft(category, name, score)
}

internal fun CommunityPostDraft.isValid() =
    validCommunityName(displayName) &&
        (if (category == CommunityCategory.WELLNESS) score != null && score in 0..100
        else score == null)
