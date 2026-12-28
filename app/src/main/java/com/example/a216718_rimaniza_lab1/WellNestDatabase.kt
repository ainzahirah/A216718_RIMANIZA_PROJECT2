package com.example.a216718_rimaniza_lab1

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// One Room database and one instance for accounts AND all users' wellness data.
@Database(
    entities = [LocalUserEntity::class, LocalSessionEntity::class,
        WellnessEntity::class, SleepEntity::class, MoodEntity::class,
        ActivityEntity::class, ReminderEntity::class, WaterRecordEntity::class,
        HistoryEntity::class],
    version = 3, exportSchema = false
)
abstract class WellNestDatabase : RoomDatabase() {
    abstract fun accountDao(): LocalAccountDao
    abstract fun wellnessDao(): WellnessDao

    companion object {
        // Reuse the original account filename to preserve users and login sessions,
        // and avoid opening Lab 5's unrelated wellnest_database file.
        const val DATABASE_NAME = "wellnest_accounts"

        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN firebaseUid TEXT")
            }
        }

        internal fun sharedMigration(context: Context) = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE `wellness` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `activityLevel` TEXT NOT NULL, `about` TEXT NOT NULL, `darkMode` INTEGER NOT NULL, `waterGoal` INTEGER NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE `sleep_records` (`id` INTEGER NOT NULL, `sleepStartMinutes` INTEGER NOT NULL, `wakeMinutes` INTEGER NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE `mood_records` (`id` INTEGER NOT NULL, `mood` TEXT NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE `activity_records` (`id` INTEGER NOT NULL, `steps` INTEGER NOT NULL, `stepGoal` INTEGER NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE `reminders` (`id` INTEGER NOT NULL, `title` TEXT NOT NULL, `reminderTime` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, PRIMARY KEY(`userId`, `id`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE `water_records` (`number` INTEGER NOT NULL, `glasses` INTEGER NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, PRIMARY KEY(`userId`, `number`), FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE `wellness_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `sleepStartMinutes` INTEGER NOT NULL, `wakeMinutes` INTEGER NOT NULL, `waterGlasses` INTEGER NOT NULL, `waterGoal` INTEGER NOT NULL, `steps` INTEGER NOT NULL, `stepGoal` INTEGER NOT NULL, `mood` TEXT NOT NULL, `date` TEXT, `time` TEXT, `userId` TEXT NOT NULL, `userEmail` TEXT NOT NULL, FOREIGN KEY(`userId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wellness_history_userId` ON `wellness_history` (`userId`)")
                // Room wraps migration in a transaction. If any old database cannot
                // be read, migration fails rather than silently losing records.
                LegacyWellnessImport.copyAll(context, db)
            }
        }

        @Volatile private var instance: WellNestDatabase? = null

        fun getDatabase(context: Context): WellNestDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, WellNestDatabase::class.java, DATABASE_NAME
            ).addMigrations(MIGRATION_1_2, sharedMigration(context.applicationContext))
                .build().also { instance = it }
        }
    }
}
