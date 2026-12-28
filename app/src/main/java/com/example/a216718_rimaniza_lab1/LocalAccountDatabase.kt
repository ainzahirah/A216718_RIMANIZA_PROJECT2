package com.example.a216718_rimaniza_lab1

import android.content.Context
import androidx.room.*

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class LocalUserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    // PBKDF2 hash and unique random salt, never the original password.
    val passwordHash: ByteArray,
    val passwordSalt: ByteArray,
    val passwordAlgorithm: String,
    val passwordIterations: Int,
    val createdAt: Long
)

@Entity(
    tableName = "login_session",
    foreignKeys = [ForeignKey(
        entity = LocalUserEntity::class,
        parentColumns = ["id"],
        childColumns = ["accountId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["accountId"])]
)
data class LocalSessionEntity(
    @PrimaryKey val id: Int = 1,
    val accountId: String,
    val loginAt: Long = System.currentTimeMillis()
)

@Dao
interface LocalAccountDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: LocalUserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: LocalSessionEntity)

    @Query("SELECT users.id AS accountId, users.name, users.email FROM users INNER JOIN login_session ON users.id = login_session.accountId WHERE login_session.id = 1 LIMIT 1")
    suspend fun currentUser(): AccountSession?

    @Query("DELETE FROM login_session")
    suspend fun clearSession()
}

@Database(entities = [LocalUserEntity::class, LocalSessionEntity::class], version = 1, exportSchema = false)
abstract class LocalAccountDatabase : RoomDatabase() {
    abstract fun accountDao(): LocalAccountDao

    companion object {
        @Volatile private var instance: LocalAccountDatabase? = null

        fun getDatabase(context: Context): LocalAccountDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, LocalAccountDatabase::class.java, "wellnest_accounts"
            ).build().also { instance = it }
        }
    }
}
