package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "story", "episode", "song", "sloka", "wallpaper"
    val titleTelugu: String,
    val subtitleTelugu: String,
    val parentStoryId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "$storyId:$episodeId"
    val storyId: String,
    val chapterId: String,
    val episodeId: String,
    val storyTitleTelugu: String,
    val episodeTitleTelugu: String,
    val paragraphIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val storyId: String,
    val chapterId: String,
    val episodeId: String,
    val storyTitleTelugu: String,
    val episodeTitleTelugu: String,
    val progressPercent: Float,
    val lastReadAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audio_progress")
data class AudioProgressEntity(
    @PrimaryKey val trackId: String,
    val itemType: String, // "story_tts", "story_audio", "music", "story"
    val titleTelugu: String,
    val subtitleTelugu: String,
    val storyId: String?,
    val episodeId: String?,
    val sentenceIndex: Int,
    val totalSentences: Int,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mantra_sessions")
data class MantraSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mantraId: String,
    val mantraNameTelugu: String,
    val beadCount: Int,
    val completedMalas: Int,
    val dateKey: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: String,
    val quizTitleTelugu: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_stories")
data class DownloadedStoryEntity(
    @PrimaryKey val storyId: String,
    val titleTelugu: String,
    val categoryTitleTelugu: String,
    val sizeKb: Int,
    val itemType: String = "story", // "story" or "song"
    val localFilePath: String? = null,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameTelugu: String,
    val songIdsCsv: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Devotee",
    val selectedLanguageCode: String = "en",
    val narrationLanguageCode: String = "te",
    val customMantraText: String = "",
    val fontSizeScale: Float = 1.0f,
    val ttsSpeed: Float = 1.0f,
    val ttsVoiceGender: String = "default", // "default", "female", "male"
    val darkThemeEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val dailyMantraGoal: Int = 108,
    val morningPoojaReminder: Boolean = true,
    val eveningPoojaReminder: Boolean = true,
    val dailyMantraReminder: Boolean = true,
    val dailyStoryReminder: Boolean = false,
    val festivalReminder: Boolean = true,
    val selectedCityId: String = "hyderabad",
    val kidsParentPin: String = "1080",
    val readingStreakDays: Int = 1,
    val chantingStreakDays: Int = 1,
    val lastActiveDateKey: String = "",
    val preferredDeityKey: String = "all"
)

@Entity(tableName = "recently_viewed_temples")
data class RecentlyViewedTempleEntity(
    @PrimaryKey val templeId: String,
    val nameTelugu: String,
    val nameEnglish: String,
    val locationLabel: String,
    val deityLabel: String,
    val viewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_temple_photos")
data class CachedTemplePhotoEntity(
    @PrimaryKey val id: String,
    val templeId: String,
    val thumbUrl: String,
    val fullUrl: String,
    val caption: String,
    val category: String,
    val creator: String,
    val license: String,
    val licenseUrl: String,
    val sourceName: String,
    val sourceUrl: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imported_temples")
data class ImportedTempleEntity(
    @PrimaryKey val templeId: String,
    val payloadJson: String,
    val importedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_journal_entries")
data class PrayerJournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val moodTag: String = "భక్తి",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vratham_records")
data class VrathamRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameTelugu: String,
    val scheduleDateLabel: String,
    val pujaStepsText: String,
    val reminderEnabled: Boolean = true,
    val completedCount: Int = 0,
    val lastCompletedDateKey: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_wallpapers")
data class DownloadedWallpaperEntity(
    @PrimaryKey val wallpaperId: String,
    val titleTelugu: String,
    val deityKey: String,
    val categoryTelugu: String,
    val savedUri: String,
    val imageRes: Int,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_played")
data class RecentlyPlayedEntity(
    @PrimaryKey val contentId: String,
    val contentType: String, // "story", "drushya_katha", "bhakti_seva", "song", "temple"
    val titleTelugu: String,
    val subtitleTelugu: String,
    val deityKey: String = "",
    val parentStoryId: String? = null,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val email: String,
    val emailNormalized: String,
    val mobileNumber: String,
    val mobileNormalized: String,
    val passwordHash: String,
    val passwordSalt: String,
    val authProvider: String = "local", // "local" or "google"
    val firebaseUid: String? = null,
    val acceptedTerms: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_sessions")
data class UserSessionEntity(
    @PrimaryKey val id: Int = 1,
    val userId: String,
    val accessToken: String,
    val refreshToken: String = "",
    val rememberMe: Boolean = true,
    val authProvider: String = "local",
    val fullName: String,
    val email: String,
    val mobileNumber: String,
    val issuedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 60L * 60 * 1000,
    val refreshExpiresAt: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
)

@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey val id: String,
    val isUser: Boolean,
    val text: String,
    val languageCode: String = "te",
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "api_response_cache")
data class ApiCacheEntity(
    @PrimaryKey val cacheKey: String,
    val serviceName: String,
    val payloadJson: String,
    val etag: String = "",
    val cachedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 24L * 60 * 60 * 1000
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val songId: String,
    val titleTelugu: String,
    val artistTelugu: String,
    val localFilePath: String,
    val sizeKb: Int,
    val sourceUri: String,
    val downloadedAt: Long = System.currentTimeMillis()
)
