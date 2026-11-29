package com.perpcorp.k53pass.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.perpcorp.k53pass.model.SignMastery
import com.perpcorp.k53pass.model.TestAttempt
import com.perpcorp.k53pass.model.UserProfile
import com.perpcorp.k53pass.model.VehicleCode
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Entity(tableName = "local_profile")
data class LocalProfileEntity(
    @PrimaryKey val id: String = GUEST_PROFILE_ID,
    val selectedCode: String = VehicleCode.CODE_2.wireValue,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): UserProfile = UserProfile(
        id = id,
        userId = "",
        selectedCode = selectedCode,
        displayName = "Offline Learner",
        createdAt = Timestamp(Date(updatedAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    companion object {
        const val GUEST_PROFILE_ID = "guest"
    }
}

@Entity(tableName = "local_test_attempts")
data class LocalTestAttemptEntity(
    @PrimaryKey val id: String,
    val vehicleCode: String,
    val mode: String,
    val sectionFilter: String,
    val rulesCorrect: Int,
    val rulesTotal: Int,
    val signsCorrect: Int,
    val signsTotal: Int,
    val controlsCorrect: Int,
    val controlsTotal: Int,
    val totalCorrect: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val durationSeconds: Int,
    val createdAtMillis: Long,
    val syncedToCloud: Boolean = false
) {
    fun toDomain(): TestAttempt {
        val ts = Timestamp(Date(createdAtMillis))
        return TestAttempt(
            id = id,
            userId = "",
            vehicleCode = vehicleCode,
            mode = mode,
            sectionFilter = sectionFilter,
            rulesCorrect = rulesCorrect,
            rulesTotal = rulesTotal,
            signsCorrect = signsCorrect,
            signsTotal = signsTotal,
            controlsCorrect = controlsCorrect,
            controlsTotal = controlsTotal,
            totalCorrect = totalCorrect,
            totalQuestions = totalQuestions,
            passed = passed,
            durationSeconds = durationSeconds,
            createdAt = ts,
            updatedAt = ts
        )
    }
}

@Entity(tableName = "local_sign_mastery")
data class LocalSignMasteryEntity(
    @PrimaryKey val signId: String,
    val category: String,
    val status: String,
    val reviewCount: Int,
    val updatedAtMillis: Long,
    val syncedToCloud: Boolean = false
) {
    fun toDomain(): SignMastery {
        val ts = Timestamp(Date(updatedAtMillis))
        return SignMastery(
            id = signId,
            userId = "",
            signId = signId,
            category = category,
            status = status,
            reviewCount = reviewCount,
            createdAt = ts,
            updatedAt = ts
        )
    }
}

@Dao
interface K53LocalDao {
    @Query("SELECT * FROM local_profile WHERE id = 'guest' LIMIT 1")
    fun observeProfile(): Flow<LocalProfileEntity?>

    @Query("SELECT * FROM local_profile WHERE id = 'guest' LIMIT 1")
    suspend fun getProfileOnce(): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalProfileEntity)

    @Query("SELECT * FROM local_test_attempts ORDER BY createdAtMillis DESC")
    fun observeTestAttempts(): Flow<List<LocalTestAttemptEntity>>

    @Query("SELECT * FROM local_test_attempts WHERE syncedToCloud = 0 ORDER BY createdAtMillis ASC")
    suspend fun getUnsyncedTestAttempts(): List<LocalTestAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestAttempt(attempt: LocalTestAttemptEntity)

    @Query("UPDATE local_test_attempts SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markAttemptSynced(id: String)

    @Query("DELETE FROM local_test_attempts WHERE id = :id")
    suspend fun deleteTestAttemptById(id: String)

    @Query("SELECT * FROM local_sign_mastery")
    fun observeSignMastery(): Flow<List<LocalSignMasteryEntity>>

    @Query("SELECT * FROM local_sign_mastery WHERE signId = :signId LIMIT 1")
    suspend fun getSignMasteryById(signId: String): LocalSignMasteryEntity?

    @Query("SELECT * FROM local_sign_mastery WHERE syncedToCloud = 0")
    suspend fun getUnsyncedSignMastery(): List<LocalSignMasteryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSignMastery(mastery: LocalSignMasteryEntity)

    @Query("UPDATE local_sign_mastery SET syncedToCloud = 1 WHERE signId = :signId")
    suspend fun markSignMasterySynced(signId: String)
}

@Database(
    entities = [
        LocalProfileEntity::class,
        LocalTestAttemptEntity::class,
        LocalSignMasteryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class K53LocalDatabase : RoomDatabase() {
    abstract fun localDao(): K53LocalDao

    companion object {
        @Volatile
        private var INSTANCE: K53LocalDatabase? = null

        fun getInstance(context: Context): K53LocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    K53LocalDatabase::class.java,
                    "k53_pass_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
