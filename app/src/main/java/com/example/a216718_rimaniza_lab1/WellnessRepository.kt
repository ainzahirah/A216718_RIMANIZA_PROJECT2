package com.example.a216718_rimaniza_lab1

import androidx.room.withTransaction
import kotlinx.coroutines.flow.*

class WellnessRepository(private val database: WellNestDatabase) {
    private val dao = database.wellnessDao()
    val history = dao.getHistory()
    val waterRecords = dao.observeWaterRecord()
    private val core = combine(dao.observeWellness(), dao.observeSleep(), dao.observeMood(), dao.observeActivity()) { w, s, m, a ->
        if (w.isEmpty() || s.isEmpty() || m.isEmpty() || a.isEmpty()) null
        else WellnessState(w.first(), s.first(), m.first(), a.first(), emptyList(), emptyList())
    }
    val wellness = combine(core, waterRecords, dao.observeReminder()) { state, water, reminders ->
        if (state == null || reminders.size != 3) emptyList()
        else listOf(state.copy(water = water, reminders = reminders))
    }
    suspend fun initialize(initialName: String) = database.withTransaction {
        if (dao.readWellness().isEmpty()) dao.insertWellness(WellnessEntity(name = initialName))
        if (dao.readSleep().isEmpty()) dao.insertSleep(SleepEntity())
        if (dao.readMood().isEmpty()) dao.insertMood(MoodEntity())
        if (dao.readActivity().isEmpty()) dao.insertActivity(ActivityEntity())
        val existing = dao.readReminder().map { it.id }.toSet()
        listOf(ReminderEntity(0, "Drink water", "09:00"), ReminderEntity(1, "Exercise", "17:00"),
            ReminderEntity(2, "Prepare for sleep", "22:00")).filter { it.id !in existing }.forEach { dao.insertReminder(it) }
    }
    suspend fun update(change: (WellnessEntity) -> WellnessEntity) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateWellness(change(dao.readWellness().first()).copy(date = stamp.date, time = stamp.time))
    }
    suspend fun saveSleep(start: Int, end: Int) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateSleep(dao.readSleep().first().copy(sleepStartMinutes = start, wakeMinutes = end, date = stamp.date, time = stamp.time))
    }
    suspend fun saveMood(mood: String) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateMood(dao.readMood().first().copy(mood = mood, date = stamp.date, time = stamp.time))
    }
    suspend fun updateActivity(change: (ActivityEntity) -> ActivityEntity) = database.withTransaction {
        val stamp = databaseStamp()
        dao.updateActivity(change(dao.readActivity().first()).copy(date = stamp.date, time = stamp.time))
    }
    suspend fun saveReminder(index: Int, time: String, enabled: Boolean) = database.withTransaction {
        val stamp = databaseStamp()
        val row = dao.readReminder().first { it.id == index }
        dao.updateReminder(row.copy(reminderTime = time, enabled = enabled, date = stamp.date, time = stamp.time))
    }
    suspend fun changeWater(delta: Int) = database.withTransaction {
        val stamp = databaseStamp()
        val rows = dao.readWaterRecord()
        if (delta > 0 && rows.size < 1000) dao.insertWaterRecord(WaterRecordEntity((rows.lastOrNull()?.number ?: 0) + 1, date = stamp.date, time = stamp.time))
        if (delta < 0 && rows.isNotEmpty()) dao.deleteWater(rows.last().number)
    }
    suspend fun resetWater() = dao.clearWater()
    suspend fun saveHistory() = database.withTransaction {
        val state = WellnessState(dao.readWellness().first(), dao.readSleep().first(), dao.readMood().first(),
            dao.readActivity().first(), dao.readWaterRecord(), dao.readReminder())
        val now = System.currentTimeMillis()
        val stamp = databaseStamp(now)
        dao.insertHistory(HistoryEntity(timestamp = now, date = stamp.date, time = stamp.time, values = state.values))
    }
    suspend fun clearHistory() = dao.clearHistory()
}
