package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {
    @Query("SELECT * FROM dictionary_entries ORDER BY englishWord ASC")
    fun observeAllEntries(): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT * FROM dictionary_entries WHERE isSaved = 1 ORDER BY englishWord ASC")
    fun observeSavedEntries(): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT * FROM dictionary_entries WHERE isDifficult = 1 OR masteryLevel < 3 ORDER BY nextReviewAtMillis ASC")
    fun observeRevisionQueue(): Flow<List<DictionaryEntryEntity>>

    @Query(
        """
        SELECT * FROM dictionary_entries
        WHERE englishWord LIKE '%' || :query || '%'
           OR banglaWord LIKE '%' || :query || '%'
           OR arabicWord LIKE '%' || :query || '%'
           OR urduWord LIKE '%' || :query || '%'
           OR englishDefinition LIKE '%' || :query || '%'
           OR banglaDefinition LIKE '%' || :query || '%'
           OR arabicDefinition LIKE '%' || :query || '%'
           OR urduDefinition LIKE '%' || :query || '%'
           OR banglaTranslit LIKE '%' || :query || '%'
           OR arabicTranslit LIKE '%' || :query || '%'
           OR urduTranslit LIKE '%' || :query || '%'
           OR normalizedSearchIndex LIKE '%' || :normalizedQuery || '%'
        ORDER BY
            CASE WHEN englishWord LIKE :query || '%' OR banglaWord LIKE :query || '%' OR arabicWord LIKE :query || '%' OR urduWord LIKE :query || '%' THEN 0 ELSE 1 END,
            isVerified DESC,
            englishWord ASC
        """
    )
    fun searchEntries(query: String, normalizedQuery: String = query): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT * FROM dictionary_entries WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: String): DictionaryEntryEntity?

    @Query("SELECT * FROM dictionary_entries")
    suspend fun getAllSnapshot(): List<DictionaryEntryEntity>

    @Query("SELECT COUNT(*) FROM dictionary_entries")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<DictionaryEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DictionaryEntryEntity)

    @Query("DELETE FROM dictionary_entries WHERE packId = :packId AND isSaved = 0")
    suspend fun deletePackEntries(packId: String)

    @Query("UPDATE dictionary_entries SET isSaved = :saved, collectionName = :collectionName WHERE id = :id")
    suspend fun updateSavedState(id: String, saved: Boolean, collectionName: String)

    @Query("UPDATE dictionary_entries SET userNote = :note WHERE id = :id")
    suspend fun updateUserNote(id: String, note: String)

    @Query(
        """
        UPDATE dictionary_entries
        SET masteryLevel = :masteryLevel,
            isDifficult = :isDifficult,
            reviewCount = reviewCount + 1,
            nextReviewAtMillis = :nextReviewAtMillis,
            lastReviewedAtMillis = :reviewedAtMillis
        WHERE id = :id
        """
    )
    suspend fun updateSpacedRepetition(
        id: String,
        masteryLevel: Int,
        isDifficult: Boolean,
        nextReviewAtMillis: Long,
        reviewedAtMillis: Long
    )

    @Query("SELECT h.* FROM word_history h ORDER BY h.timestampMillis DESC LIMIT 25")
    fun observeHistory(): Flow<List<WordHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(item: WordHistoryEntity)

    @Query("DELETE FROM word_history")
    suspend fun clearHistory()
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE courseId = :courseId")
    fun observeCourseProgress(courseId: String): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    fun observeAllProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE compositeKey = :key LIMIT 1")
    suspend fun getProgress(key: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LessonProgressEntity>)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAll()
}

@Dao
interface LanguagePackDao {
    @Query("SELECT * FROM language_packs ORDER BY packId ASC")
    fun observePacks(): Flow<List<LanguagePackEntity>>

    @Query("SELECT * FROM language_packs WHERE packId = :packId LIMIT 1")
    suspend fun getPack(packId: String): LanguagePackEntity?

    @Query("SELECT COUNT(*) FROM language_packs")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(packs: List<LanguagePackEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pack: LanguagePackEntity)

    @Query(
        """
        UPDATE language_packs
        SET status = :status, progress = :progress, installedVersion = :installedVersion, updatedAtMillis = :updatedAt
        WHERE packId = :packId
        """
    )
    suspend fun updatePackState(
        packId: String,
        status: String,
        progress: Float,
        installedVersion: Int,
        updatedAt: Long
    )
}

@Dao
interface PendingSyncDao {
    @Query("SELECT * FROM pending_sync_ops ORDER BY createdAtMillis ASC")
    fun observePendingOps(): Flow<List<PendingSyncOpEntity>>

    @Query("SELECT * FROM pending_sync_ops ORDER BY createdAtMillis ASC")
    suspend fun getAllPendingOps(): List<PendingSyncOpEntity>

    @Query("SELECT COUNT(*) FROM pending_sync_ops")
    fun observePendingCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueueIgnoreDuplicate(op: PendingSyncOpEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(op: PendingSyncOpEntity)

    @Query("DELETE FROM pending_sync_ops WHERE opId = :opId")
    suspend fun deleteById(opId: String)

    @Query("UPDATE pending_sync_ops SET retryCount = retryCount + 1, lastError = :error WHERE opId = :opId")
    suspend fun markRetry(opId: String, error: String)

    @Query("DELETE FROM pending_sync_ops")
    suspend fun clearAll()
}

@Dao
interface OfflineLessonDao {
    @Query("SELECT * FROM offline_lessons WHERE published = 1 ORDER BY worldId ASC, unitId ASC, lessonId ASC")
    fun observeLessons(): Flow<List<OfflineLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<OfflineLessonEntity>)

    @Query("DELETE FROM offline_lessons WHERE packId = :packId")
    suspend fun deleteByPack(packId: String)
}
