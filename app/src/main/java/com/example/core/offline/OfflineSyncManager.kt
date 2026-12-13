package com.example.core.offline

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.example.core.common.PreferencesRepository
import com.example.core.database.DictionaryEntryEntity
import com.example.core.database.EduLingoDatabase
import com.example.core.database.LanguagePackEntity
import com.example.core.database.LessonProgressEntity
import com.example.core.database.LexiconPackCatalog
import com.example.core.database.OfflineLessonEntity
import com.example.core.database.PendingSyncOpEntity
import com.example.core.firebase.CloudSyncRepository
import com.example.core.network.FirestorePublishedDictionaryProvider
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.theme.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ConnectivityObserver(context: Context) {
    private val appCtx = context.applicationContext
    private val cm = appCtx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isOnline = MutableStateFlow(checkCurrentlyOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = checkCurrentlyOnline()
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentlyOnline()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _isOnline.value = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }

    init {
        try {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, callback)
        } catch (_: Exception) {
        }
    }

    fun checkCurrentlyOnline(): Boolean {
        return try {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    fun unregister() {
        try {
            cm.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }
    }
}

class OfflinePackRepository(
    private val context: Context,
    private val db: EduLingoDatabase
) {
    private val packDao = db.languagePackDao()
    private val dictDao = db.dictionaryDao()
    private val lessonDao = db.offlineLessonDao()
    private val cloudDictProvider = FirestorePublishedDictionaryProvider(context)
    private val cloudSyncRepo = CloudSyncRepository(context)
    private val packJobs = mutableMapOf<String, Job>()

    fun observePacks(): Flow<List<LanguagePackEntity>> = packDao.observePacks()

    suspend fun refreshCloudPackCatalog() = withContext(Dispatchers.IO) {
        val cloudPacks = cloudSyncRepo.fetchPublishedPacks().getOrNull().orEmpty()
        cloudPacks.forEach { cloud ->
            val local = packDao.getPack(cloud.packId)
            if (local == null) {
                packDao.upsert(
                    LanguagePackEntity(
                        packId = cloud.packId,
                        languageCode = cloud.languageCode,
                        title = cloud.title,
                        description = cloud.description,
                        entryCount = cloud.entryCount,
                        sizeMb = cloud.sizeMb,
                        status = "NOT_DOWNLOADED",
                        progress = 0f,
                        version = cloud.version,
                        installedVersion = 0,
                        packType = cloud.packType
                    )
                )
            } else {
                val nextStatus = if (local.status == "DOWNLOADED" && cloud.version > local.installedVersion) {
                    "UPDATE_AVAILABLE"
                } else local.status
                packDao.upsert(
                    local.copy(
                        title = cloud.title.ifBlank { local.title },
                        description = cloud.description.ifBlank { local.description },
                        entryCount = maxOf(local.entryCount, cloud.entryCount),
                        sizeMb = if (cloud.sizeMb > 0f) cloud.sizeMb else local.sizeMb,
                        version = cloud.version,
                        status = nextStatus
                    )
                )
            }
        }
    }

    fun startOrResumePack(
        scope: CoroutineScope,
        pack: LanguagePackEntity,
        onDone: (String) -> Unit
    ) {
        packJobs[pack.packId]?.cancel()
        packJobs[pack.packId] = scope.launch(Dispatchers.IO) {
            try {
                val startProgress = if (pack.status == "PAUSED") pack.progress.coerceIn(0f, 0.85f) else 0.05f
                packDao.updatePackState(pack.packId, "DOWNLOADING", startProgress, pack.installedVersion, System.currentTimeMillis())

                val catalogEntries = LexiconPackCatalog.entriesForPack(pack.packId)
                val cloudEntries = cloudDictProvider.fetchPublishedEntries(limitCount = 120)
                    .getOrNull()
                    .orEmpty()
                    .filter { it.packId == pack.packId || pack.packId == "full_4lang" }

                val combinedEntries = (catalogEntries + cloudEntries).distinctBy { it.id }
                val existingMap = dictDao.getAllSnapshot().associateBy { it.id }

                val chunks = combinedEntries.chunked(3).ifEmpty { listOf(emptyList()) }
                chunks.forEachIndexed { idx, chunk ->
                    val mergedChunk = chunk.map { entry ->
                        val old = existingMap[entry.id]
                        if (old != null) {
                            entry.copy(
                                isSaved = old.isSaved,
                                collectionName = old.collectionName,
                                userNote = old.userNote,
                                masteryLevel = old.masteryLevel,
                                isDifficult = old.isDifficult,
                                reviewCount = old.reviewCount,
                                nextReviewAtMillis = old.nextReviewAtMillis,
                                lastReviewedAtMillis = old.lastReviewedAtMillis
                            )
                        } else entry
                    }
                    if (mergedChunk.isNotEmpty()) {
                        dictDao.insertAll(mergedChunk)
                    }
                    val progress = ((idx + 1).toFloat() / chunks.size.toFloat()).coerceIn(0.15f, 0.92f)
                    packDao.updatePackState(pack.packId, "DOWNLOADING", progress, pack.installedVersion, System.currentTimeMillis())
                    delay(180L)
                }

                // Cache offline curriculum lessons bundle if full bundle or lessons pack
                if (pack.packType == "FULL_BUNDLE" || pack.packType == "LESSONS" || pack.packId == "en" || pack.packId == "bn") {
                    val sampleCurriculum = CurriculumCatalog.buildCurriculum(
                        com.example.core.common.LanguagePair(AppLanguage.ENGLISH, AppLanguage.ARABIC)
                    )
                    val lessons = sampleCurriculum.worlds.flatMap { w ->
                        w.units.flatMap { u ->
                            u.lessons.map { l ->
                                OfflineLessonEntity(
                                    lessonId = l.id,
                                    worldId = w.id,
                                    unitId = u.id,
                                    title = l.title,
                                    subtitle = l.subtitle,
                                    nodeType = l.nodeType.name,
                                    categoriesCsv = l.categories.joinToString(","),
                                    difficulty = l.difficulty,
                                    xpReward = l.xpReward,
                                    exerciseTypesCsv = l.exerciseTypes.joinToString(",") { it.name },
                                    packId = pack.packId,
                                    version = pack.version,
                                    published = true
                                )
                            }
                        }
                    }
                    lessonDao.upsertAll(lessons)
                }

                packDao.updatePackState(
                    packId = pack.packId,
                    status = "DOWNLOADED",
                    progress = 1f,
                    installedVersion = pack.version,
                    updatedAt = System.currentTimeMillis()
                )
                onDone("${pack.title} ready offline (${combinedEntries.size} entries)")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                packDao.updatePackState(pack.packId, "PAUSED", pack.progress, pack.installedVersion, System.currentTimeMillis())
                onDone("Paused ${pack.title}: ${e.localizedMessage ?: "network error"}")
            }
        }
    }

    suspend fun pausePack(pack: LanguagePackEntity) = withContext(Dispatchers.IO) {
        packJobs[pack.packId]?.cancel()
        packDao.updatePackState(pack.packId, "PAUSED", pack.progress, pack.installedVersion, System.currentTimeMillis())
    }

    suspend fun cancelPack(pack: LanguagePackEntity) = withContext(Dispatchers.IO) {
        packJobs[pack.packId]?.cancel()
        dictDao.deletePackEntries(pack.packId)
        lessonDao.deleteByPack(pack.packId)
        packDao.updatePackState(pack.packId, "NOT_DOWNLOADED", 0f, 0, System.currentTimeMillis())
    }

    suspend fun removePack(pack: LanguagePackEntity): Boolean = withContext(Dispatchers.IO) {
        if (pack.packId == "en" || pack.packId == "bn") {
            return@withContext false
        }
        packJobs[pack.packId]?.cancel()
        dictDao.deletePackEntries(pack.packId)
        lessonDao.deleteByPack(pack.packId)
        packDao.updatePackState(pack.packId, "NOT_DOWNLOADED", 0f, 0, System.currentTimeMillis())
        true
    }
}

class SyncOutboxManager(context: Context) {
    private val appCtx = context.applicationContext
    private val db = EduLingoDatabase.getInstance(appCtx)
    private val syncDao = db.pendingSyncDao()
    private val cloudRepo = CloudSyncRepository(appCtx)
    private val prefsRepo = PreferencesRepository(appCtx)

    val pendingCount: Flow<Int> = syncDao.observePendingCount()

    suspend fun enqueueLessonReward(
        claimId: String,
        courseId: String,
        lessonId: String,
        xpEarned: Int,
        gemsEarned: Int,
        isPerfect: Boolean
    ) {
        val json = JSONObject().apply {
            put("claimId", claimId)
            put("courseId", courseId)
            put("lessonId", lessonId)
            put("xpEarned", xpEarned)
            put("gemsEarned", gemsEarned)
            put("isPerfect", isPerfect)
        }.toString()
        syncDao.enqueueIgnoreDuplicate(
            PendingSyncOpEntity(
                opId = "reward_$claimId",
                opType = "LESSON_REWARD",
                payloadJson = json
            )
        )
        scheduleBackgroundSync()
    }

    suspend fun enqueueLessonProgress(compositeKey: String) {
        syncDao.upsert(
            PendingSyncOpEntity(
                opId = "progress_$compositeKey",
                opType = "LESSON_PROGRESS",
                payloadJson = JSONObject().put("compositeKey", compositeKey).toString()
            )
        )
        scheduleBackgroundSync()
    }

    suspend fun enqueueSavedWord(wordId: String) {
        syncDao.upsert(
            PendingSyncOpEntity(
                opId = "saved_$wordId",
                opType = "SAVED_WORD",
                payloadJson = JSONObject().put("wordId", wordId).toString()
            )
        )
        scheduleBackgroundSync()
    }

    suspend fun enqueueProfileSync() {
        syncDao.upsert(
            PendingSyncOpEntity(
                opId = "profile_latest",
                opType = "PROFILE_SYNC",
                payloadJson = "{}"
            )
        )
        scheduleBackgroundSync()
    }

    suspend fun enqueueWordReport(entryId: String, wordText: String, languageCode: String, reason: String) {
        val opId = "report_${entryId}_${System.currentTimeMillis()}"
        val json = JSONObject().apply {
            put("entryId", entryId)
            put("wordText", wordText)
            put("languageCode", languageCode)
            put("reason", reason)
        }.toString()
        syncDao.enqueueIgnoreDuplicate(
            PendingSyncOpEntity(
                opId = opId,
                opType = "WORD_REPORT",
                payloadJson = json
            )
        )
        scheduleBackgroundSync()
    }

    suspend fun flushPendingOps(): Int = withContext(Dispatchers.IO) {
        if (Firebase.auth.currentUser == null) return@withContext 0
        val ops = syncDao.getAllPendingOps()
        var flushed = 0
        for (op in ops) {
            try {
                val ok = when (op.opType) {
                    "PROFILE_SYNC" -> {
                        val prefs = prefsRepo.preferencesFlow.first()
                        cloudRepo.syncUserProfile(prefs).isSuccess
                    }
                    "LESSON_PROGRESS" -> {
                        val key = JSONObject(op.payloadJson).optString("compositeKey")
                        val entity: LessonProgressEntity? = db.progressDao().getProgress(key)
                        if (entity != null) cloudRepo.syncLessonProgress(entity).isSuccess else true
                    }
                    "SAVED_WORD" -> {
                        val wordId = JSONObject(op.payloadJson).optString("wordId")
                        val entry: DictionaryEntryEntity? = db.dictionaryDao().getEntryById(wordId)
                        if (entry != null) cloudRepo.syncSavedWord(entry).isSuccess else true
                    }
                    "LESSON_REWARD" -> {
                        val obj = JSONObject(op.payloadJson)
                        cloudRepo.submitLessonRewardIdempotent(
                            claimId = obj.optString("claimId"),
                            courseId = obj.optString("courseId"),
                            lessonId = obj.optString("lessonId"),
                            xpEarned = obj.optInt("xpEarned"),
                            gemsEarned = obj.optInt("gemsEarned"),
                            isPerfect = obj.optBoolean("isPerfect")
                        ).isSuccess
                    }
                    "WORD_REPORT" -> {
                        val obj = JSONObject(op.payloadJson)
                        cloudRepo.submitWordReport(
                            entryId = obj.optString("entryId"),
                            wordText = obj.optString("wordText"),
                            languageCode = obj.optString("languageCode"),
                            reason = obj.optString("reason")
                        ).isSuccess
                    }
                    else -> true
                }
                if (ok) {
                    syncDao.deleteById(op.opId)
                    flushed++
                } else {
                    syncDao.markRetry(op.opId, "Remote sync returned failure")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                syncDao.markRetry(op.opId, e.localizedMessage ?: "Retry scheduled")
            }
        }
        flushed
    }

    fun scheduleBackgroundSync() {
        try {
            val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
            val component = ComponentName(appCtx, SyncJobService::class.java)
            val jobInfo = JobInfo.Builder(SYNC_JOB_ID, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(15_000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .setPersisted(false)
                .build()
            scheduler.schedule(jobInfo)
        } catch (e: Exception) {
            Log.w("SyncOutboxManager", "Unable to schedule JobScheduler sync: ${e.message}")
        }
    }

    companion object {
        private const val SYNC_JOB_ID = 4102
    }
}

class SyncJobService : JobService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartJob(params: JobParameters?): Boolean {
        serviceScope.launch {
            var needsReschedule = false
            try {
                val outbox = SyncOutboxManager(applicationContext)
                outbox.flushPendingOps()
                val remaining = EduLingoDatabase.getInstance(applicationContext)
                    .pendingSyncDao()
                    .getAllPendingOps()
                needsReschedule = remaining.isNotEmpty()
            } catch (_: Exception) {
                needsReschedule = true
            } finally {
                jobFinished(params, needsReschedule)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
