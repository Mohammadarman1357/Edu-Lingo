package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DictionaryEntryEntity::class,
        LessonProgressEntity::class,
        WordHistoryEntity::class,
        LanguagePackEntity::class,
        PendingSyncOpEntity::class,
        OfflineLessonEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class EduLingoDatabase : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao
    abstract fun progressDao(): ProgressDao
    abstract fun languagePackDao(): LanguagePackDao
    abstract fun pendingSyncDao(): PendingSyncDao
    abstract fun offlineLessonDao(): OfflineLessonDao

    companion object {
        @Volatile
        private var INSTANCE: EduLingoDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN posBangla TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN posArabic TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN posUrdu TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN sensesJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN relatedWordsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN wordFormsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN pluralForm TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN singularForm TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN arabicRoot TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN arabicGender TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN urduGender TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN verbConjugationsJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN audioUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN provenance TEXT NOT NULL DEFAULT 'VERIFIED_LEXICON'")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN confidenceScore REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN isVerified INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN packId TEXT NOT NULL DEFAULT 'core'")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN normalizedSearchIndex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dictionary_entries ADD COLUMN version INTEGER NOT NULL DEFAULT 1")

                db.execSQL("ALTER TABLE language_packs ADD COLUMN version INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE language_packs ADD COLUMN installedVersion INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE language_packs ADD COLUMN packType TEXT NOT NULL DEFAULT 'DICTIONARY'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pending_sync_ops` (
                        `opId` TEXT NOT NULL,
                        `opType` TEXT NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `retryCount` INTEGER NOT NULL,
                        `lastError` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`opId`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `offline_lessons` (
                        `lessonId` TEXT NOT NULL,
                        `worldId` TEXT NOT NULL,
                        `unitId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `nodeType` TEXT NOT NULL,
                        `categoriesCsv` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `xpReward` INTEGER NOT NULL,
                        `exerciseTypesCsv` TEXT NOT NULL,
                        `packId` TEXT NOT NULL,
                        `version` INTEGER NOT NULL,
                        `published` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): EduLingoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EduLingoDatabase::class.java,
                    "edu_lingo_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
