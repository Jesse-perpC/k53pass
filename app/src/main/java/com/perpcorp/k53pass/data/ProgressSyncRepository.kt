package com.perpcorp.k53pass.data

import android.content.Context
import android.util.Log
import com.perpcorp.k53pass.R
import com.perpcorp.k53pass.data.local.K53LocalDao
import com.perpcorp.k53pass.data.local.K53LocalDatabase
import com.perpcorp.k53pass.data.local.LocalProfileEntity
import com.perpcorp.k53pass.data.local.LocalSignMasteryEntity
import com.perpcorp.k53pass.data.local.LocalTestAttemptEntity
import com.perpcorp.k53pass.model.MasteryStatus
import com.perpcorp.k53pass.model.RoadSign
import com.perpcorp.k53pass.model.SignMastery
import com.perpcorp.k53pass.model.TestAttempt
import com.perpcorp.k53pass.model.UserProfile
import com.perpcorp.k53pass.model.VehicleCode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

data class SaveAttemptOutcome(
    val id: String,
    val savedToCloud: Boolean
)

class ProgressSyncRepository(
    private val localDao: K53LocalDao,
    private val db: FirebaseFirestore? = null,
    private val auth: FirebaseAuth? = null
) {
    constructor(context: Context, useCloud: Boolean) : this(
        localDao = K53LocalDatabase.getInstance(context.applicationContext).localDao(),
        db = if (useCloud) {
            FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
        } else {
            null
        },
        auth = if (useCloud) Firebase.auth else null
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user Firestore access." }
        }
        return uid
    }

    fun observeProfile(userId: String?): Flow<UserProfile?> {
        if (userId.isNullOrBlank() || db == null) {
            return localDao.observeProfile().map { it?.toDomain() }
        }
        val path = "users/$userId/profile/main"
        return db.collection("users")
            .document(userId)
            .collection("profile")
            .document("main")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    suspend fun ensureUserProfile(userId: String?, rawDisplayName: String): Result<Unit> {
        if (userId.isNullOrBlank() || db == null) {
            return try {
                if (localDao.getProfileOnce() == null) {
                    localDao.upsertProfile(LocalProfileEntity())
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val path = "users/$userId/profile/main"
        return try {
            requireUserId(userId)
            val docRef = db.collection("users").document(userId).collection("profile").document("main")
            val existing = withTimeoutOrNull(CLOUD_TIMEOUT_MS) { docRef.get().await() }
            if (existing != null && !existing.exists()) {
                val localProfile = localDao.getProfileOnce()
                val safeName = rawDisplayName.trim().take(80).ifBlank { "K53 Learner" }
                val payload = mapOf(
                    "userId" to userId,
                    "selectedCode" to VehicleCode.fromWire(localProfile?.selectedCode).wireValue,
                    "displayName" to safeName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                withTimeoutOrNull(CLOUD_TIMEOUT_MS) { docRef.set(payload).await() }
            }
            syncPendingOfflineDataToCloud(userId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedCode(userId: String?, code: VehicleCode): Result<Unit> {
        return try {
            localDao.upsertProfile(
                LocalProfileEntity(
                    id = LocalProfileEntity.GUEST_PROFILE_ID,
                    selectedCode = code.wireValue,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            if (userId.isNullOrBlank() || db == null) {
                return Result.success(Unit)
            }
            val path = "users/$userId/profile/main"
            try {
                requireUserId(userId)
                val docRef = db.collection("users").document(userId).collection("profile").document("main")
                val snapshot = withTimeoutOrNull(CLOUD_TIMEOUT_MS) { docRef.get().await() }
                if (snapshot == null || !snapshot.exists()) {
                    val safeName = (auth?.currentUser?.displayName ?: "K53 Learner").trim().take(80)
                    withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                        docRef.set(
                            mapOf(
                                "userId" to userId,
                                "selectedCode" to code.wireValue,
                                "displayName" to safeName,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                } else {
                    withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                        docRef.update(
                            mapOf(
                                "selectedCode" to code.wireValue,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, path)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeTestAttempts(userId: String?): Flow<List<TestAttempt>> {
        if (userId.isNullOrBlank() || db == null) {
            return localDao.observeTestAttempts().map { entities -> entities.map { it.toDomain() } }
        }
        val path = "users/$userId/testAttempts"
        return db.collection("users")
            .document(userId)
            .collection("testAttempts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun saveTestAttempt(userId: String?, attempt: TestAttempt): Result<SaveAttemptOutcome> {
        val safeTotalQuestions = attempt.totalQuestions.coerceIn(1, 68)
        val safeTotalCorrect = attempt.totalCorrect.coerceIn(0, safeTotalQuestions)
        val safeRulesTotal = attempt.rulesTotal.coerceIn(0, 30)
        val safeRulesCorrect = attempt.rulesCorrect.coerceIn(0, safeRulesTotal)
        val safeSignsTotal = attempt.signsTotal.coerceIn(0, 30)
        val safeSignsCorrect = attempt.signsCorrect.coerceIn(0, safeSignsTotal)
        val safeControlsTotal = attempt.controlsTotal.coerceIn(0, 15)
        val safeControlsCorrect = attempt.controlsCorrect.coerceIn(0, safeControlsTotal)
        val safeDuration = attempt.durationSeconds.coerceIn(0, 7200)
        val safeSectionFilter = attempt.sectionFilter.takeIf {
            it in setOf("ALL", "RULES", "SIGNS", "CONTROLS")
        }.orEmpty().ifBlank { "ALL" }
        val safeCode = attempt.vehicleCodeEnum().wireValue
        val safeMode = attempt.practiceModeEnum().wireValue

        if (userId.isNullOrBlank() || db == null) {
            return try {
                val localId = UUID.randomUUID().toString()
                localDao.insertTestAttempt(
                    LocalTestAttemptEntity(
                        id = localId,
                        vehicleCode = safeCode,
                        mode = safeMode,
                        sectionFilter = safeSectionFilter,
                        rulesCorrect = safeRulesCorrect,
                        rulesTotal = safeRulesTotal,
                        signsCorrect = safeSignsCorrect,
                        signsTotal = safeSignsTotal,
                        controlsCorrect = safeControlsCorrect,
                        controlsTotal = safeControlsTotal,
                        totalCorrect = safeTotalCorrect,
                        totalQuestions = safeTotalQuestions,
                        passed = attempt.passed,
                        durationSeconds = safeDuration,
                        createdAtMillis = System.currentTimeMillis(),
                        syncedToCloud = false
                    )
                )
                Result.success(SaveAttemptOutcome(id = localId, savedToCloud = false))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        var path = "users/$userId/testAttempts"
        return try {
            requireUserId(userId)
            val docRef = db.collection("users").document(userId).collection("testAttempts").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to userId,
                "vehicleCode" to safeCode,
                "mode" to safeMode,
                "sectionFilter" to safeSectionFilter,
                "rulesCorrect" to safeRulesCorrect,
                "rulesTotal" to safeRulesTotal,
                "signsCorrect" to safeSignsCorrect,
                "signsTotal" to safeSignsTotal,
                "controlsCorrect" to safeControlsCorrect,
                "controlsTotal" to safeControlsTotal,
                "totalCorrect" to safeTotalCorrect,
                "totalQuestions" to safeTotalQuestions,
                "passed" to attempt.passed,
                "durationSeconds" to safeDuration,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val synced = withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                docRef.set(payload).await()
                true
            } ?: false
            Result.success(SaveAttemptOutcome(id = docRef.id, savedToCloud = synced))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTestAttempt(userId: String?, attemptId: String): Result<Unit> {
        if (userId.isNullOrBlank() || db == null) {
            return try {
                require(attemptId.isNotBlank()) { "Attempt ID cannot be blank" }
                localDao.deleteTestAttemptById(attemptId)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val path = "users/$userId/testAttempts/$attemptId"
        return try {
            requireUserId(userId)
            require(attemptId.isNotBlank()) { "Attempt ID cannot be blank" }
            localDao.deleteTestAttemptById(attemptId)
            withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                db.collection("users")
                    .document(userId)
                    .collection("testAttempts")
                    .document(attemptId)
                    .delete()
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeSignMastery(userId: String?): Flow<Map<String, SignMastery>> {
        if (userId.isNullOrBlank() || db == null) {
            return localDao.observeSignMastery().map { entities ->
                entities.associate { it.signId to it.toDomain() }
            }
        }
        val path = "users/$userId/signMastery"
        return db.collection("users")
            .document(userId)
            .collection("signMastery")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SignMastery::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .associateBy { it.signId.ifBlank { it.id } }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun recordSignReview(userId: String?, sign: RoadSign, mastered: Boolean): Result<Unit> {
        if (userId.isNullOrBlank() || db == null) {
            return try {
                require(sign.id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Invalid signId format" }
                val existing = localDao.getSignMasteryById(sign.id)
                val nextCount = ((existing?.reviewCount ?: 0) + 1).coerceIn(1, 9999)
                val newStatus = if (mastered) MasteryStatus.MASTERED.wireValue else MasteryStatus.LEARNING.wireValue
                localDao.upsertSignMastery(
                    LocalSignMasteryEntity(
                        signId = sign.id,
                        category = sign.category.wireValue,
                        status = newStatus,
                        reviewCount = nextCount,
                        updatedAtMillis = System.currentTimeMillis(),
                        syncedToCloud = false
                    )
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val path = "users/$userId/signMastery/${sign.id}"
        return try {
            requireUserId(userId)
            require(sign.id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Invalid signId format" }
            val docRef = db.collection("users")
                .document(userId)
                .collection("signMastery")
                .document(sign.id)

            val newStatus = if (mastered) MasteryStatus.MASTERED.wireValue else MasteryStatus.LEARNING.wireValue
            val existing = withTimeoutOrNull(CLOUD_TIMEOUT_MS) { docRef.get().await() }
            if (existing == null || !existing.exists()) {
                withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                    docRef.set(
                        mapOf(
                            "userId" to userId,
                            "signId" to sign.id,
                            "category" to sign.category.wireValue,
                            "status" to newStatus,
                            "reviewCount" to 1,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                val currentCount = (existing.getLong("reviewCount") ?: 0L).toInt().coerceIn(0, 9999)
                withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                    docRef.update(
                        mapOf(
                            "status" to newStatus,
                            "reviewCount" to (currentCount + 1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncPendingOfflineDataToCloud(userId: String) {
        val firestore = db ?: return
        try {
            requireUserId(userId)
            val unsyncedAttempts = localDao.getUnsyncedTestAttempts()
            for (local in unsyncedAttempts) {
                val docRef = firestore.collection("users")
                    .document(userId)
                    .collection("testAttempts")
                    .document(local.id)
                val safeTotalQ = local.totalQuestions.coerceIn(1, 68)
                val safeTotalC = local.totalCorrect.coerceIn(0, safeTotalQ)
                val safeRulesT = local.rulesTotal.coerceIn(0, 30)
                val safeRulesC = local.rulesCorrect.coerceIn(0, safeRulesT)
                val safeSignsT = local.signsTotal.coerceIn(0, 30)
                val safeSignsC = local.signsCorrect.coerceIn(0, safeSignsT)
                val safeControlsT = local.controlsTotal.coerceIn(0, 15)
                val safeControlsC = local.controlsCorrect.coerceIn(0, safeControlsT)
                val payload = mapOf(
                    "userId" to userId,
                    "vehicleCode" to VehicleCode.fromWire(local.vehicleCode).wireValue,
                    "mode" to local.mode,
                    "sectionFilter" to local.sectionFilter.takeIf {
                        it in setOf("ALL", "RULES", "SIGNS", "CONTROLS")
                    }.orEmpty().ifBlank { "ALL" },
                    "rulesCorrect" to safeRulesC,
                    "rulesTotal" to safeRulesT,
                    "signsCorrect" to safeSignsC,
                    "signsTotal" to safeSignsT,
                    "controlsCorrect" to safeControlsC,
                    "controlsTotal" to safeControlsT,
                    "totalCorrect" to safeTotalC,
                    "totalQuestions" to safeTotalQ,
                    "passed" to local.passed,
                    "durationSeconds" to local.durationSeconds.coerceIn(0, 7200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val completed = withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                    docRef.set(payload).await()
                    true
                } ?: false
                if (completed) {
                    localDao.markAttemptSynced(local.id)
                }
            }

            val unsyncedSigns = localDao.getUnsyncedSignMastery()
            for (localSign in unsyncedSigns) {
                if (!localSign.signId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) continue
                val docRef = firestore.collection("users")
                    .document(userId)
                    .collection("signMastery")
                    .document(localSign.signId)
                val existing = withTimeoutOrNull(CLOUD_TIMEOUT_MS) { docRef.get().await() }
                if (existing != null) {
                    val completed = if (!existing.exists()) {
                        withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                            docRef.set(
                                mapOf(
                                    "userId" to userId,
                                    "signId" to localSign.signId,
                                    "category" to localSign.category,
                                    "status" to localSign.status,
                                    "reviewCount" to localSign.reviewCount.coerceIn(1, 9999),
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                            true
                        } ?: false
                    } else {
                        val cloudCount = (existing.getLong("reviewCount") ?: 0L).toInt().coerceIn(0, 9999)
                        val mergedCount = maxOf(cloudCount, localSign.reviewCount).coerceIn(1, 9999)
                        withTimeoutOrNull(CLOUD_TIMEOUT_MS) {
                            docRef.update(
                                mapOf(
                                    "status" to localSign.status,
                                    "reviewCount" to mergedCount,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                            true
                        } ?: false
                    }
                    if (completed) {
                        localDao.markSignMasterySynced(localSign.signId)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Deferred offline-to-cloud sync will retry next session: ${e.message}")
        }
    }

    private companion object {
        const val TAG = "ProgressSyncRepo"
        const val CLOUD_TIMEOUT_MS = 4000L
    }
}
