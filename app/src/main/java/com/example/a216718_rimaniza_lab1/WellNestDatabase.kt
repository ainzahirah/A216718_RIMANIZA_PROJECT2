package com.example.a216718_rimaniza_lab1

import android.content.Context
import java.security.MessageDigest
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [WellnessEntity::class, HistoryEntity::class, WaterRecordEntity::class, SleepEntity::class, MoodEntity::class, ActivityEntity::class, ReminderEntity::class],
    version = 3, exportSchema = false)
abstract class WellNestDatabase : RoomDatabase() {
    abstract fun wellnessDao(): WellnessDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE `wellness_new` (`id` INTEGER NOT NULL PRIMARY KEY, `name` TEXT NOT NULL, `activityLevel` TEXT NOT NULL, `about` TEXT NOT NULL, `darkMode` INTEGER NOT NULL, `waterGoal` INTEGER NOT NULL, `updatedAt` TEXT)")
                db.execSQL("INSERT INTO wellness_new (id,name,activityLevel,about,darkMode,waterGoal) SELECT id,name,activityLevel,about,darkMode,waterGoal FROM wellness")
                db.execSQL("CREATE TABLE `sleep_records` (`id` INTEGER NOT NULL PRIMARY KEY, `sleepStartMinutes` INTEGER NOT NULL, `wakeMinutes` INTEGER NOT NULL, `updatedAt` TEXT)")
                db.execSQL("INSERT INTO sleep_records (id,sleepStartMinutes,wakeMinutes) SELECT id,sleepStartMinutes,wakeMinutes FROM wellness")
                db.execSQL("CREATE TABLE `mood_records` (`id` INTEGER NOT NULL PRIMARY KEY, `mood` TEXT NOT NULL, `updatedAt` TEXT)")
                db.execSQL("INSERT INTO mood_records (id,mood) SELECT id,mood FROM wellness")
                db.execSQL("CREATE TABLE `activity_records` (`id` INTEGER NOT NULL PRIMARY KEY, `steps` INTEGER NOT NULL, `stepGoal` INTEGER NOT NULL, `updatedAt` TEXT)")
                db.execSQL("INSERT INTO activity_records (id,steps,stepGoal) SELECT id,steps,stepGoal FROM wellness")
                db.execSQL("CREATE TABLE `reminders` (`id` INTEGER NOT NULL PRIMARY KEY, `title` TEXT NOT NULL, `time` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `updatedAt` TEXT)")
                db.execSQL("INSERT INTO reminders (id,title,time,enabled) SELECT 0,'Drink water',waterReminderTime,waterReminderEnabled FROM wellness WHERE id=1")
                db.execSQL("INSERT INTO reminders (id,title,time,enabled) SELECT 1,'Exercise',exerciseReminderTime,exerciseReminderEnabled FROM wellness WHERE id=1")
                db.execSQL("INSERT INTO reminders (id,title,time,enabled) SELECT 2,'Prepare for sleep',sleepReminderTime,sleepReminderEnabled FROM wellness WHERE id=1")
                db.execSQL("CREATE TABLE `water_records_new` (`number` INTEGER NOT NULL PRIMARY KEY, `glasses` INTEGER NOT NULL, `recordedAt` TEXT)")
                db.execSQL("INSERT INTO water_records_new (number,glasses) SELECT number,glasses FROM water_records")
                db.execSQL("DROP TABLE wellness")
                db.execSQL("ALTER TABLE wellness_new RENAME TO wellness")
                db.execSQL("DROP TABLE water_records")
                db.execSQL("ALTER TABLE water_records_new RENAME TO water_records")
                db.execSQL("ALTER TABLE wellness_history ADD COLUMN recordedAt TEXT")
                db.execSQL("UPDATE wellness_history SET recordedAt = strftime('%Y-%m-%dT%H:%M:%fZ', timestamp / 1000.0, 'unixepoch')")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE `wellness_v3` (`id` INTEGER NOT NULL PRIMARY KEY, `name` TEXT NOT NULL, `activityLevel` TEXT NOT NULL, `about` TEXT NOT NULL, `darkMode` INTEGER NOT NULL, `waterGoal` INTEGER NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO wellness_v3 (id,name,activityLevel,about,darkMode,waterGoal,date,time) SELECT id,name,activityLevel,about,darkMode,waterGoal,strftime('%Y-%m-%d',updatedAt,'+8 hours'),strftime('%H:%M:%S',updatedAt,'+8 hours') FROM wellness")
                db.execSQL("DROP TABLE wellness")
                db.execSQL("ALTER TABLE wellness_v3 RENAME TO wellness")
                db.execSQL("CREATE TABLE `sleep_records_v3` (`id` INTEGER NOT NULL PRIMARY KEY, `sleepStartMinutes` INTEGER NOT NULL, `wakeMinutes` INTEGER NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO sleep_records_v3 (id,sleepStartMinutes,wakeMinutes,date,time) SELECT id,sleepStartMinutes,wakeMinutes,strftime('%Y-%m-%d',updatedAt,'+8 hours'),strftime('%H:%M:%S',updatedAt,'+8 hours') FROM sleep_records")
                db.execSQL("DROP TABLE sleep_records")
                db.execSQL("ALTER TABLE sleep_records_v3 RENAME TO sleep_records")
                db.execSQL("CREATE TABLE `mood_records_v3` (`id` INTEGER NOT NULL PRIMARY KEY, `mood` TEXT NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO mood_records_v3 (id,mood,date,time) SELECT id,mood,strftime('%Y-%m-%d',updatedAt,'+8 hours'),strftime('%H:%M:%S',updatedAt,'+8 hours') FROM mood_records")
                db.execSQL("DROP TABLE mood_records")
                db.execSQL("ALTER TABLE mood_records_v3 RENAME TO mood_records")
                db.execSQL("CREATE TABLE `activity_records_v3` (`id` INTEGER NOT NULL PRIMARY KEY, `steps` INTEGER NOT NULL, `stepGoal` INTEGER NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO activity_records_v3 (id,steps,stepGoal,date,time) SELECT id,steps,stepGoal,strftime('%Y-%m-%d',updatedAt,'+8 hours'),strftime('%H:%M:%S',updatedAt,'+8 hours') FROM activity_records")
                db.execSQL("DROP TABLE activity_records")
                db.execSQL("ALTER TABLE activity_records_v3 RENAME TO activity_records")
                db.execSQL("CREATE TABLE `reminders_v3` (`id` INTEGER NOT NULL PRIMARY KEY, `title` TEXT NOT NULL, `reminderTime` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO reminders_v3 (id,title,reminderTime,enabled,date,time) SELECT id,title,time,enabled,strftime('%Y-%m-%d',updatedAt,'+8 hours'),strftime('%H:%M:%S',updatedAt,'+8 hours') FROM reminders")
                db.execSQL("DROP TABLE reminders")
                db.execSQL("ALTER TABLE reminders_v3 RENAME TO reminders")
                db.execSQL("CREATE TABLE `water_records_v3` (`number` INTEGER NOT NULL PRIMARY KEY, `glasses` INTEGER NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO water_records_v3 (number,glasses,date,time) SELECT number,glasses,strftime('%Y-%m-%d',recordedAt,'+8 hours'),strftime('%H:%M:%S',recordedAt,'+8 hours') FROM water_records")
                db.execSQL("DROP TABLE water_records")
                db.execSQL("ALTER TABLE water_records_v3 RENAME TO water_records")
                db.execSQL("CREATE TABLE `wellness_history_v3` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `sleepStartMinutes` INTEGER NOT NULL, `wakeMinutes` INTEGER NOT NULL, `waterGlasses` INTEGER NOT NULL, `waterGoal` INTEGER NOT NULL, `steps` INTEGER NOT NULL, `stepGoal` INTEGER NOT NULL, `mood` TEXT NOT NULL, `date` TEXT, `time` TEXT)")
                db.execSQL("INSERT INTO wellness_history_v3 (id,timestamp,sleepStartMinutes,wakeMinutes,waterGlasses,waterGoal,steps,stepGoal,mood,date,time) SELECT id,timestamp,sleepStartMinutes,wakeMinutes,waterGlasses,waterGoal,steps,stepGoal,mood,strftime('%Y-%m-%d',recordedAt,'+8 hours'),strftime('%H:%M:%S',recordedAt,'+8 hours') FROM wellness_history")
                db.execSQL("DROP TABLE wellness_history")
                db.execSQL("ALTER TABLE wellness_history_v3 RENAME TO wellness_history")
            }
        }
        private val instances = mutableMapOf<String, WellNestDatabase>()

        // The filename is unique to the local account ID, not a human-readable email.
        fun getDatabase(context: Context, accountId: String): WellNestDatabase = synchronized(this) {
            require(accountId.isNotBlank())
            val digest = MessageDigest.getInstance("SHA-256").digest(accountId.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            instances.getOrPut(digest) {
                Room.databaseBuilder(context.applicationContext, WellNestDatabase::class.java,
                    "wellnest_database_$digest").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
            }
        }
    }
}
