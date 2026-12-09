package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        BookmarkEntity::class,
        ReadingProgressEntity::class,
        AudioProgressEntity::class,
        MantraSessionEntity::class,
        QuizAttemptEntity::class,
        DownloadedStoryEntity::class,
        PlaylistEntity::class,
        SearchHistoryEntity::class,
        UserSettingsEntity::class,
        RecentlyViewedTempleEntity::class,
        CachedTemplePhotoEntity::class,
        ImportedTempleEntity::class,
        PrayerJournalEntryEntity::class,
        VrathamRecordEntity::class,
        DownloadedWallpaperEntity::class,
        RecentlyPlayedEntity::class,
        UserAccountEntity::class,
        UserSessionEntity::class,
        AiChatMessageEntity::class,
        ApiCacheEntity::class,
        DownloadedAudioEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class DivyaKathaluDatabase : RoomDatabase() {
    abstract fun devotionalDao(): DevotionalDao

    companion object {
        const val CURRENT_VERSION = 9

        /**
         * Non-destructive migration from v8 -> v9 preserving 100% of existing user data
         * (accounts, sessions, favorites, bookmarks, progress, journal, vrathams, playlists, AI chats)
         * while adding persistent Open API response caching and offline downloaded song storage.
         */
        val MIGRATION_8_9: Migration = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `api_response_cache` (
                        `cacheKey` TEXT NOT NULL,
                        `serviceName` TEXT NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `etag` TEXT NOT NULL,
                        `cachedAt` INTEGER NOT NULL,
                        `expiresAt` INTEGER NOT NULL,
                        PRIMARY KEY(`cacheKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `downloaded_audio` (
                        `songId` TEXT NOT NULL,
                        `titleTelugu` TEXT NOT NULL,
                        `artistTelugu` TEXT NOT NULL,
                        `localFilePath` TEXT NOT NULL,
                        `sizeKb` INTEGER NOT NULL,
                        `sourceUri` TEXT NOT NULL,
                        `downloadedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`songId`)
                    )
                    """.trimIndent()
                )
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_8_9)

        @Volatile
        private var INSTANCE: DivyaKathaluDatabase? = null

        fun getInstance(context: Context): DivyaKathaluDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DivyaKathaluDatabase::class.java,
                    "divya_kathalu_db"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
