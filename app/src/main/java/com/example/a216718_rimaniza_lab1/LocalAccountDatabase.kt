package com.example.a216718_rimaniza_lab1

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [LocalUserEntity::class, LocalSessionEntity::class], version = 2, exportSchema = false)
abstract class LocalAccountDatabase : RoomDatabase() {
    abstract fun accountDao(): LocalAccountDao

    companion object {
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN firebaseUid TEXT")
            }
        }

        @Volatile private var instance: LocalAccountDatabase? = null

        fun getDatabase(context: Context): LocalAccountDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, LocalAccountDatabase::class.java, "wellnest_accounts"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
