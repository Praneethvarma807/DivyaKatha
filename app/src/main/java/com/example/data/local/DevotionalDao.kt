package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DevotionalDao {
    // Favorites
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun deleteFavorite(itemId: String)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(item: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    // Reading Progress
    @Query("SELECT * FROM reading_progress ORDER BY lastReadAt DESC")
    fun observeReadingProgress(): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(item: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress")
    suspend fun clearReadingProgress()

    // Audio Progress
    @Query("SELECT * FROM audio_progress ORDER BY lastPlayedAt DESC")
    fun observeAudioProgress(): Flow<List<AudioProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioProgress(item: AudioProgressEntity)

    @Query("DELETE FROM audio_progress")
    suspend fun clearAudioProgress()

    // Mantra Sessions
    @Query("SELECT * FROM mantra_sessions ORDER BY timestamp DESC")
    fun observeMantraSessions(): Flow<List<MantraSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMantraSession(session: MantraSessionEntity)

    // Quiz Attempts
    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    // Downloaded Stories (Offline Mode)
    @Query("SELECT * FROM downloaded_stories ORDER BY downloadedAt DESC")
    fun observeDownloadedStories(): Flow<List<DownloadedStoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedStory(story: DownloadedStoryEntity)

    @Query("DELETE FROM downloaded_stories WHERE storyId = :storyId")
    suspend fun deleteDownloadedStory(storyId: String)

    @Query("DELETE FROM downloaded_stories")
    suspend fun clearAllDownloads()

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    // Search History
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 15")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchQuery(item: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    // User Settings
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)

    // Recently Viewed Temples
    @Query("SELECT * FROM recently_viewed_temples ORDER BY viewedAt DESC LIMIT 20")
    fun observeRecentlyViewedTemples(): Flow<List<RecentlyViewedTempleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentlyViewedTemple(item: RecentlyViewedTempleEntity)

    // Cached Authorized Temple Photographs (Wikimedia Commons / Verified Sources)
    @Query("SELECT * FROM cached_temple_photos WHERE templeId = :templeId ORDER BY cachedAt ASC")
    suspend fun getCachedPhotosForTemple(templeId: String): List<CachedTemplePhotoEntity>

    @Query("SELECT * FROM cached_temple_photos ORDER BY cachedAt ASC")
    fun observeAllCachedTemplePhotos(): Flow<List<CachedTemplePhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedTemplePhotos(photos: List<CachedTemplePhotoEntity>)

    // Dynamically Imported Temple Records (Extensible Content Pipeline)
    @Query("SELECT * FROM imported_temples ORDER BY importedAt DESC")
    fun observeImportedTemples(): Flow<List<ImportedTempleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertImportedTemple(item: ImportedTempleEntity)

    // Prayer Journal
    @Query("SELECT * FROM prayer_journal_entries ORDER BY updatedAt DESC")
    fun observePrayerJournalEntries(): Flow<List<PrayerJournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerJournalEntry(entry: PrayerJournalEntryEntity)

    @Query("DELETE FROM prayer_journal_entries WHERE id = :id")
    suspend fun deletePrayerJournalEntry(id: Long)

    // Vratham Tracker
    @Query("SELECT * FROM vratham_records ORDER BY createdAt DESC")
    fun observeVrathams(): Flow<List<VrathamRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVratham(record: VrathamRecordEntity)

    @Query("DELETE FROM vratham_records WHERE id = :id")
    suspend fun deleteVratham(id: Long)

    // Downloaded Wallpapers (Offline Gallery)
    @Query("SELECT * FROM downloaded_wallpapers ORDER BY downloadedAt DESC")
    fun observeDownloadedWallpapers(): Flow<List<DownloadedWallpaperEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedWallpaper(item: DownloadedWallpaperEntity)

    @Query("DELETE FROM downloaded_wallpapers WHERE wallpaperId = :wallpaperId")
    suspend fun deleteDownloadedWallpaper(wallpaperId: String)

    // Recently Played (Stories, Drushya Kathalu, Bhakti Sevalu, Songs, Temples)
    @Query("SELECT * FROM recently_played ORDER BY playedAt DESC LIMIT 40")
    fun observeRecentlyPlayed(): Flow<List<RecentlyPlayedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentlyPlayed(item: RecentlyPlayedEntity)

    @Query("DELETE FROM recently_played")
    suspend fun clearRecentlyPlayed()

    // User Accounts & Sessions (Authentication)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUserAccount(account: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserAccount(account: UserAccountEntity)

    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE emailNormalized = :emailNormalized LIMIT 1")
    suspend fun getUserByEmail(emailNormalized: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE mobileNormalized = :mobileNormalized AND mobileNormalized != '' LIMIT 1")
    suspend fun getUserByMobile(mobileNormalized: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE firebaseUid = :firebaseUid LIMIT 1")
    suspend fun getUserByFirebaseUid(firebaseUid: String): UserAccountEntity?

    @Query("SELECT * FROM user_sessions WHERE id = 1 LIMIT 1")
    fun observeActiveSession(): Flow<UserSessionEntity?>

    @Query("SELECT * FROM user_sessions WHERE id = 1 LIMIT 1")
    suspend fun getActiveSession(): UserSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveSession(session: UserSessionEntity)

    @Query("DELETE FROM user_sessions")
    suspend fun clearActiveSession()

    // AI Bhakti Chat History
    @Query("SELECT * FROM ai_chat_messages ORDER BY timestampMillis ASC")
    fun observeAiChatMessages(): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages ORDER BY timestampMillis ASC")
    suspend fun getAiChatMessagesOnce(): List<AiChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiChatMessage(message: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAiChatMessages()

    // Open API Persistent Response Cache (Offline-first TTL cache)
    @Query("SELECT * FROM api_response_cache WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getApiCache(cacheKey: String): ApiCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApiCache(entry: ApiCacheEntity)

    @Query("DELETE FROM api_response_cache WHERE expiresAt < :nowMillis")
    suspend fun pruneExpiredApiCache(nowMillis: Long)

    @Query("DELETE FROM api_response_cache")
    suspend fun clearApiCache()

    // Offline Downloaded Devotional Songs
    @Query("SELECT * FROM downloaded_audio ORDER BY downloadedAt DESC")
    fun observeDownloadedAudio(): Flow<List<DownloadedAudioEntity>>

    @Query("SELECT * FROM downloaded_audio WHERE songId = :songId LIMIT 1")
    suspend fun getDownloadedAudio(songId: String): DownloadedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedAudio(audio: DownloadedAudioEntity)

    @Query("DELETE FROM downloaded_audio WHERE songId = :songId")
    suspend fun deleteDownloadedAudio(songId: String)
}
