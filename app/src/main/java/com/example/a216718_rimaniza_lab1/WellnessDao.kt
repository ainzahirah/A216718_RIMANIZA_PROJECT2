package com.example.a216718_rimaniza_lab1

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWellness(entity: WellnessEntity)
    @Update
    suspend fun updateWellness(entity: WellnessEntity)
    @Query("SELECT * FROM wellness ORDER BY id")
    fun observeWellness(): Flow<List<WellnessEntity>>
    @Query("SELECT * FROM wellness ORDER BY id")
    suspend fun readWellness(): List<WellnessEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSleep(entity: SleepEntity)
    @Update
    suspend fun updateSleep(entity: SleepEntity)
    @Query("SELECT * FROM sleep_records ORDER BY id")
    fun observeSleep(): Flow<List<SleepEntity>>
    @Query("SELECT * FROM sleep_records ORDER BY id")
    suspend fun readSleep(): List<SleepEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMood(entity: MoodEntity)
    @Update
    suspend fun updateMood(entity: MoodEntity)
    @Query("SELECT * FROM mood_records ORDER BY id")
    fun observeMood(): Flow<List<MoodEntity>>
    @Query("SELECT * FROM mood_records ORDER BY id")
    suspend fun readMood(): List<MoodEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertActivity(entity: ActivityEntity)
    @Update
    suspend fun updateActivity(entity: ActivityEntity)
    @Query("SELECT * FROM activity_records ORDER BY id")
    fun observeActivity(): Flow<List<ActivityEntity>>
    @Query("SELECT * FROM activity_records ORDER BY id")
    suspend fun readActivity(): List<ActivityEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReminder(entity: ReminderEntity)
    @Update
    suspend fun updateReminder(entity: ReminderEntity)
    @Query("SELECT * FROM reminders ORDER BY id")
    fun observeReminder(): Flow<List<ReminderEntity>>
    @Query("SELECT * FROM reminders ORDER BY id")
    suspend fun readReminder(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWaterRecord(entity: WaterRecordEntity)
    @Update
    suspend fun updateWaterRecord(entity: WaterRecordEntity)
    @Query("SELECT * FROM water_records ORDER BY number")
    fun observeWaterRecord(): Flow<List<WaterRecordEntity>>
    @Query("SELECT * FROM water_records ORDER BY number")
    suspend fun readWaterRecord(): List<WaterRecordEntity>

    @Query("DELETE FROM water_records WHERE number = :number")
    suspend fun deleteWater(number: Int)
    @Query("DELETE FROM water_records")
    suspend fun clearWater()
    @Insert
    suspend fun insertHistory(entity: HistoryEntity)
    @Query("SELECT * FROM wellness_history ORDER BY id DESC")
    fun getHistory(): Flow<List<HistoryEntity>>
    @Query("DELETE FROM wellness_history")
    suspend fun clearHistory()
}
