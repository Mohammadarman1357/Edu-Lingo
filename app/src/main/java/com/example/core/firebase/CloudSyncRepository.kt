package com.example.core.firebase

import android.content.Context
import com.example.R
import com.example.core.common.UserPreferencesState
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.LessonProgressEntity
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntryDoc>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("optedIn", true)
                .orderBy("weeklyXp", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgressDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$uid/lessonProgress"
        emitAll(
            db.collection("users").document(uid).collection("lessonProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncUserProfile(prefs: UserPreferencesState): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = prefs.displayName.trim().ifBlank { "Learner" }.take(30)
            if (existing.exists()) {
                if (existing.getBoolean("suspended") == true) {
                    return Result.failure(IllegalStateException("Account suspended by administrator"))
                }
                val cloudXp = (existing.getLong("totalXp") ?: 0L).toInt()
                val cloudGems = (existing.getLong("gems") ?: 150L).toInt()
                val cloudStreak = (existing.getLong("currentStreak") ?: 0L).toInt()
                val cloudLongest = (existing.getLong("longestStreak") ?: 0L).toInt()
                val cloudLessons = (existing.getLong("completedLessons") ?: 0L).toInt()

                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "nativeLanguage" to prefs.nativeLanguage.code,
                        "learningLanguage" to prefs.learningLanguage.code,
                        "dailyGoalXp" to prefs.dailyGoalXp.toLong().coerceIn(5L, 200L),
                        "totalXp" to maxOf(cloudXp, prefs.totalXp).toLong().coerceAtLeast(0L),
                        "gems" to maxOf(cloudGems, prefs.gems).toLong().coerceAtLeast(0L),
                        "currentStreak" to maxOf(cloudStreak, prefs.currentStreak).toLong().coerceAtLeast(0L),
                        "longestStreak" to maxOf(cloudLongest, prefs.longestStreak).toLong().coerceAtLeast(0L),
                        "completedLessons" to maxOf(cloudLessons, prefs.completedLessonsCount).toLong().coerceAtLeast(0L),
                        "leaderboardOptIn" to prefs.leaderboardOptIn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "nativeLanguage" to prefs.nativeLanguage.code,
                        "learningLanguage" to prefs.learningLanguage.code,
                        "dailyGoalXp" to prefs.dailyGoalXp.toLong().coerceIn(5L, 200L),
                        "totalXp" to prefs.totalXp.toLong().coerceAtLeast(0L),
                        "gems" to prefs.gems.toLong().coerceAtLeast(0L),
                        "currentStreak" to prefs.currentStreak.toLong().coerceAtLeast(0L),
                        "longestStreak" to prefs.longestStreak.toLong().coerceAtLeast(0L),
                        "completedLessons" to prefs.completedLessonsCount.toLong().coerceAtLeast(0L),
                        "leaderboardOptIn" to prefs.leaderboardOptIn,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            syncLeaderboardEntry(prefs)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncLeaderboardEntry(prefs: UserPreferencesState): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "leaderboard/$uid"
        return try {
            val docRef = db.collection("leaderboard").document(uid)
            val existing = docRef.get().await()
            val safeName = prefs.displayName.trim().ifBlank { "Learner" }.take(30)
            val weeklyXp = prefs.weeklyXpByDay.sum().toLong().coerceAtLeast(0L)
            val league = when {
                prefs.totalXp >= 1500 -> "Diamond"
                prefs.totalXp >= 750 -> "Sapphire"
                prefs.totalXp >= 300 -> "Gold"
                prefs.totalXp >= 100 -> "Silver"
                else -> "Bronze"
            }
            if (existing.exists()) {
                val cloudWeekly = existing.getLong("weeklyXp") ?: 0L
                val cloudTotal = existing.getLong("totalXp") ?: 0L
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "weeklyXp" to maxOf(cloudWeekly, weeklyXp),
                        "totalXp" to maxOf(cloudTotal, prefs.totalXp.toLong()),
                        "league" to league,
                        "activeCourse" to prefs.activePair.id,
                        "optedIn" to prefs.leaderboardOptIn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "weeklyXp" to weeklyXp,
                        "totalXp" to prefs.totalXp.toLong().coerceAtLeast(0L),
                        "league" to league,
                        "activeCourse" to prefs.activePair.id,
                        "optedIn" to prefs.leaderboardOptIn,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncLessonProgress(entity: LessonProgressEntity): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDocId = entity.compositeKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val docPath = "users/$uid/lessonProgress/$safeDocId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("lessonProgress").document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val cloudAcc = (existing.getLong("bestAccuracy") ?: 0L).toInt()
                val cloudXp = (existing.getLong("xpEarned") ?: 0L).toInt()
                val cloudAttempts = (existing.getLong("attempts") ?: 0L).toInt()
                val cloudStatus = existing.getString("status").orEmpty()
                val resolvedStatus = if (cloudStatus == "PERFECT" || entity.status == "PERFECT") "PERFECT"
                else if (cloudStatus == "COMPLETED" || entity.status == "COMPLETED") "COMPLETED"
                else entity.status

                docRef.update(
                    mapOf(
                        "status" to resolvedStatus,
                        "bestAccuracy" to maxOf(cloudAcc, entity.bestAccuracy).toLong().coerceIn(0L, 100L),
                        "xpEarned" to maxOf(cloudXp, entity.xpEarned).toLong().coerceAtLeast(0L),
                        "attempts" to maxOf(cloudAttempts, entity.attempts).toLong().coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "courseId" to entity.courseId,
                        "lessonId" to entity.lessonId,
                        "status" to entity.status,
                        "bestAccuracy" to entity.bestAccuracy.toLong().coerceIn(0L, 100L),
                        "xpEarned" to entity.xpEarned.toLong().coerceAtLeast(0L),
                        "attempts" to entity.attempts.toLong().coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Records a create-once idempotent reward claim in `/users/{uid}/rewardClaims/{claimId}` so
     * offline queue retries never double-credit XP or gems.
     */
    suspend fun submitLessonRewardIdempotent(
        claimId: String,
        courseId: String,
        lessonId: String,
        xpEarned: Int,
        gemsEarned: Int,
        isPerfect: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeClaimId = claimId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val claimRef = db.collection("users").document(uid)
            .collection("rewardClaims").document(safeClaimId)
        return try {
            val snap = claimRef.get().await()
            if (!snap.exists()) {
                claimRef.set(
                    mapOf(
                        "claimId" to safeClaimId,
                        "courseId" to courseId.take(20),
                        "lessonId" to lessonId.take(64),
                        "xpEarned" to xpEarned.coerceIn(0, 200).toLong(),
                        "gemsEarned" to gemsEarned.coerceIn(0, 100).toLong(),
                        "perfect" to isPerfect,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/rewardClaims/$safeClaimId")
            Result.failure(e)
        }
    }

    suspend fun syncSavedWord(entry: DictionaryEntryEntity): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDocId = entry.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val docPath = "users/$uid/savedWords/$safeDocId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("savedWords").document(safeDocId)
            if (!entry.isSaved) {
                docRef.delete().await()
                return Result.success(Unit)
            }
            val existing = docRef.get().await()
            if (existing.exists()) {
                val cloudMastery = (existing.getLong("masteryLevel") ?: 0L).toInt()
                val cloudNote = existing.getString("userNote").orEmpty()
                val mergedNote = entry.userNote.ifBlank { cloudNote }.take(300)
                docRef.update(
                    mapOf(
                        "collectionName" to entry.collectionName.take(40),
                        "userNote" to mergedNote,
                        "masteryLevel" to maxOf(cloudMastery, entry.masteryLevel).toLong().coerceIn(0L, 3L),
                        "difficult" to entry.isDifficult,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "wordId" to entry.id,
                        "englishWord" to entry.englishWord.ifBlank { entry.banglaWord.ifBlank { entry.id } }.take(100),
                        "collectionName" to entry.collectionName.take(40),
                        "userNote" to entry.userNote.take(300),
                        "masteryLevel" to entry.masteryLevel.toLong().coerceIn(0L, 3L),
                        "difficult" to entry.isDifficult,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitWordReport(
        entryId: String,
        wordText: String,
        languageCode: String,
        reason: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Sign in to submit feedback reports"))
        return try {
            val ref = db.collection("word_reports").document()
            ref.set(
                mapOf(
                    "reportId" to ref.id,
                    "userId" to uid,
                    "wordId" to entryId.take(120),
                    "wordText" to wordText.take(120),
                    "languageCode" to languageCode,
                    "reason" to reason.trim().take(500),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "word_reports")
            Result.failure(e)
        }
    }

    suspend fun logAnalyticsEvent(eventType: String, targetLang: String, courseId: String): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
        return try {
            val ref = db.collection("analytics_events").document()
            ref.set(
                mapOf(
                    "eventId" to ref.id,
                    "userId" to uid,
                    "eventType" to eventType.take(64),
                    "languageCode" to targetLang,
                    "courseId" to courseId.take(24),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun fetchAppConfig(): Result<GlobalAppConfig> {
        return try {
            val globalSnap = db.collection("app_config").document("global_settings").get().await()
            val aiSnap = db.collection("app_config").document("ai_tutor_config").get().await()
            val gameSnap = db.collection("app_config").document("gamification_rules").get().await()
            Result.success(
                GlobalAppConfig(
                    wordOfTheDayId = globalSnap.getString("wordOfTheDayId").orEmpty().ifBlank { "peace_greeting" },
                    maintenanceMode = globalSnap.getBoolean("maintenanceMode") ?: false,
                    maintenanceMessage = globalSnap.getString("maintenanceMessage").orEmpty(),
                    announcementBanner = globalSnap.getString("announcementBanner").orEmpty(),
                    aiTutorEnabled = aiSnap.getBoolean("aiTutorEnabled") ?: true,
                    dailyAiLimit = (aiSnap.getLong("dailyAiLimit") ?: 40L).toInt(),
                    freeDictEnabled = globalSnap.getBoolean("freeDictEnabled") ?: true,
                    wiktionaryEnabled = globalSnap.getBoolean("wiktionaryEnabled") ?: true,
                    myMemoryEnabled = globalSnap.getBoolean("myMemoryEnabled") ?: true,
                    baseLessonXp = (gameSnap.getLong("baseLessonXp") ?: 15L).toInt(),
                    perfectBonusXp = (gameSnap.getLong("perfectBonusXp") ?: 10L).toInt()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchPublishedPacks(): Result<List<CloudPackMeta>> {
        return try {
            val snap = db.collection("offline_packs")
                .whereEqualTo("status", "published")
                .get()
                .await()
            val packs = snap.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                CloudPackMeta(
                    packId = (data["packId"] as? String).orEmpty().ifBlank { doc.id },
                    languageCode = (data["languageCode"] as? String).orEmpty().ifBlank { "en" },
                    title = (data["title"] as? String).orEmpty(),
                    description = (data["description"] as? String).orEmpty(),
                    entryCount = (data["entryCount"] as? Number)?.toInt() ?: 0,
                    sizeMb = (data["sizeMb"] as? Number)?.toFloat() ?: 1.0f,
                    version = (data["version"] as? Number)?.toInt() ?: 1,
                    packType = (data["packType"] as? String).orEmpty().ifBlank { "DICTIONARY" },
                    status = "published"
                )
            }
            Result.success(packs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteUserCloudData(): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val progressDocs = db.collection("users").document(uid).collection("lessonProgress").get().await()
            progressDocs.documents.forEach { it.reference.delete().await() }
            val savedDocs = db.collection("users").document(uid).collection("savedWords").get().await()
            savedDocs.documents.forEach { it.reference.delete().await() }
            db.collection("leaderboard").document(uid).delete().await()
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}
