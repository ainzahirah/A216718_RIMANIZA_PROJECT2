package com.example.a216718_rimaniza_lab1

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWellness(entity: WellnessEntity)
    @Update
    suspend fun updateWellness(entity: WellnessEntity)
    @Query("SELECT * FROM wellness WHERE userId = :userId ORDER BY id")
    fun observeWellness(userId: String): Flow<List<WellnessEntity>>
    @Query("SELECT * FROM wellness WHERE userId = :userId ORDER BY id")
    suspend fun readWellness(userId: String): List<WellnessEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSleep(entity: SleepEntity)
    @Update
    suspend fun updateSleep(entity: SleepEntity)
    @Query("SELECT * FROM sleep_records WHERE userId = :userId ORDER BY id")
    fun observeSleep(userId: String): Flow<List<SleepEntity>>
    @Query("SELECT * FROM sleep_records WHERE userId = :userId ORDER BY id")
    suspend fun readSleep(userId: String): List<SleepEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMood(entity: MoodEntity)
    @Update
    suspend fun updateMood(entity: MoodEntity)
    @Query("SELECT * FROM mood_records WHERE userId = :userId ORDER BY id")
    fun observeMood(userId: String): Flow<List<MoodEntity>>
    @Query("SELECT * FROM mood_records WHERE userId = :userId ORDER BY id")
    suspend fun readMood(userId: String): List<MoodEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertActivity(entity: ActivityEntity)
    @Update
    suspend fun updateActivity(entity: ActivityEntity)
    @Query("SELECT * FROM activity_records WHERE userId = :userId ORDER BY id")
    fun observeActivity(userId: String): Flow<List<ActivityEntity>>
    @Query("SELECT * FROM activity_records WHERE userId = :userId ORDER BY id")
    suspend fun readActivity(userId: String): List<ActivityEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReminder(entity: ReminderEntity)
    @Update
    suspend fun updateReminder(entity: ReminderEntity)
    @Query("SELECT * FROM reminders WHERE userId = :userId ORDER BY id")
    fun observeReminder(userId: String): Flow<List<ReminderEntity>>
    @Query("SELECT * FROM reminders WHERE userId = :userId ORDER BY id")
    suspend fun readReminder(userId: String): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWaterRecord(entity: WaterRecordEntity)
    @Update
    suspend fun updateWaterRecord(entity: WaterRecordEntity)
    @Query("SELECT * FROM water_records WHERE userId = :userId ORDER BY number")
    fun observeWaterRecord(userId: String): Flow<List<WaterRecordEntity>>
    @Query("SELECT * FROM water_records WHERE userId = :userId ORDER BY number")
    suspend fun readWaterRecord(userId: String): List<WaterRecordEntity>

    @Query("DELETE FROM water_records WHERE userId = :userId AND number = :number")
    suspend fun deleteWater(userId: String, number: Int)
    @Query("DELETE FROM water_records WHERE userId = :userId")
    suspend fun clearWater(userId: String)
    @Insert
    suspend fun insertHistory(entity: HistoryEntity)
    @Query("SELECT * FROM wellness_history WHERE userId = :userId ORDER BY id DESC")
    fun getHistory(userId: String): Flow<List<HistoryEntity>>
    @Query("DELETE FROM wellness_history WHERE userId = :userId")
    suspend fun clearHistory(userId: String)
}
