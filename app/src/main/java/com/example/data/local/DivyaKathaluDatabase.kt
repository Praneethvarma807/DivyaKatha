package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
        AiChatMessageEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class DivyaKathaluDatabase : RoomDatabase() {
    abstract fun devotionalDao(): DevotionalDao

    companion object {
        @Volatile
        private var INSTANCE: DivyaKathaluDatabase? = null

        fun getInstance(context: Context): DivyaKathaluDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DivyaKathaluDatabase::class.java,
                    "divya_kathalu_db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
