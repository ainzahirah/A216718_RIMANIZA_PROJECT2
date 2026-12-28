package com.example.a216718_rimaniza_lab1

import androidx.room.withTransaction
import kotlinx.coroutines.flow.*

class WellnessRepository(
    private val database: WellNestDatabase,
    private val userId: String,
    private val userEmail: String
) {
    init {
        require(userId.isNotBlank() && userEmail.isNotBlank())
    }
    private val dao = database.wellnessDao()
    val history = dao.getHistory(userId)
    val waterRecords = dao.observeWaterRecord(userId)
    private val core = combine(dao.observeWellness(userId), dao.observeSleep(userId), dao.observeMood(userId), dao.observeActivity(userId)) { w, s, m, a ->
        if (w.isEmpty() || s.isEmpty() || m.isEmpty() || a.isEmpty()) null
        else WellnessState(w.first(), s.first(), m.first(), a.first(), emptyList(), emptyList())
    }
    val wellness = combine(core, waterRecords, dao.observeReminder(userId)) { state, water, reminders ->
        if (state == null || reminders.size != 3) emptyList()
        else listOf(state.copy(water = water, reminders = reminders))
    }
    suspend fun initialize(initialName: String) = database.withTransaction {
        if (dao.readWellness(userId).isEmpty()) dao.insertWellness(WellnessEntity(name = initialName, userId = userId, userEmail = userEmail))
        if (dao.readSleep(userId).isEmpty()) dao.insertSleep(SleepEntity(userId = userId, userEmail = userEmail))
        if (dao.readMood(userId).isEmpty()) dao.insertMood(MoodEntity(userId = userId, userEmail = userEmail))
        if (dao.readActivity(userId).isEmpty()) dao.insertActivity(ActivityEntity(userId = userId, userEmail = userEmail))
        val existing = dao.readReminder(userId).map { it.id }.toSet()
        listOf(ReminderEntity(0, "Drink water", "09:00", userId = userId, userEmail = userEmail), ReminderEntity(1, "Exercise", "17:00", userId = userId, userEmail = userEmail),
            ReminderEntity(2, "Prepare for sleep", "22:00", userId = userId, userEmail = userEmail)).filter { it.id !in existing }.forEach { dao.insertReminder(it) }
    }
    suspend fun update(change: (WellnessEntity) -> WellnessEntity) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateWellness(change(dao.readWellness(userId).first()).copy(date = stamp.date, time = stamp.time, userId = userId, userEmail = userEmail))
    }
    suspend fun saveSleep(start: Int, end: Int) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateSleep(dao.readSleep(userId).first().copy(sleepStartMinutes = start, wakeMinutes = end, date = stamp.date, time = stamp.time, userId = userId, userEmail = userEmail))
    }
    suspend fun saveMood(mood: String) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateMood(dao.readMood(userId).first().copy(mood = mood, date = stamp.date, time = stamp.time, userId = userId, userEmail = userEmail))
    }
    suspend fun updateActivity(change: (ActivityEntity) -> ActivityEntity) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateActivity(change(dao.readActivity(userId).first()).copy(date = stamp.date, time = stamp.time, userId = userId, userEmail = userEmail))
    }
    suspend fun saveReminder(index: Int, time: String, enabled: Boolean) = database.withTransaction {
        val stamp = databaseStamp()
        val row = dao.readReminder(userId).first { it.id == index }
        dao.updateReminder(row.copy(reminderTime = time, enabled = enabled, date = stamp.date, time = stamp.time, userId = userId, userEmail = userEmail))
    }
    suspend fun changeWater(delta: Int) = database.withTransaction {
        val stamp = databaseStamp()
        val rows = dao.readWaterRecord(userId)
        if (delta > 0 && rows.size < 1000) dao.insertWaterRecord(WaterRecordEntity((rows.lastOrNull()?.number ?: 0) + 1, date = stamp.date, time = stamp.time, userId = userId, userEmail = userEmail))
        if (delta < 0 && rows.isNotEmpty()) dao.deleteWater(userId, rows.last().number)
    }
    suspend fun resetWater() = dao.clearWater(userId)
    suspend fun saveHistory() = database.withTransaction {
        val state = WellnessState(dao.readWellness(userId).first(), dao.readSleep(userId).first(), dao.readMood(userId).first(),
            dao.readActivity(userId).first(), dao.readWaterRecord(userId), dao.readReminder(userId))
        val now = System.currentTimeMillis()
        val stamp = databaseStamp(now)
        dao.insertHistory(HistoryEntity(timestamp = now, date = stamp.date, time = stamp.time, values = state.values, userId = userId, userEmail = userEmail))
    }
    suspend fun clearHistory() = dao.clearHistory(userId)
}
