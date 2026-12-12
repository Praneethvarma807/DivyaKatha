package com.example.data

import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AudioProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DevotionalDao
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DownloadedStoryEntity
import com.example.data.local.DownloadedWallpaperEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MantraSessionEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PrayerJournalEntryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.RecentlyPlayedEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.local.VrathamRecordEntity
import com.example.model.AnimatedStory
import com.example.model.AppLanguage
import com.example.model.BhaktiSevaItem
import com.example.model.DailyDevotionalContent
import com.example.model.DeityGalleryImage
import com.example.model.DeityGallerySection
import com.example.model.DevotionalSong
import com.example.model.FestivalItem
import com.example.model.MantraItem
import com.example.model.PoojaDeity
import com.example.model.QuizItem
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.TempleItem
import com.example.model.TempleRecord
import com.example.model.WallpaperItem
import com.example.service.MultilingualSearchResults
import com.example.service.MultilingualSearchService
import com.example.service.QuoteSearchHit
import com.example.service.RecommendationService
import com.example.service.StoryRecommendations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DevotionalRepository(private val dao: DevotionalDao) {

    val categories: List<StoryCategory> = StoryCatalogExpanded.expandedCategories
    val stories: List<Story> = StoryCatalogExpanded.allStories.map(StoryParts::expand)
    val balalaBhaktiStories: List<Story> = stories.filter { it.categoryId == "cat_balala_bhakti" }
    val kidsStories: List<Story> = stories.filter { it.isKidsFriendly }
    val songs: List<DevotionalSong> = SongLibrary.hydrateWithBundledAudio(DevotionalExtrasCatalog.devotionalSongs)
    val mantras: List<MantraItem> = DevotionalExtrasCatalog.mantras
    val poojaDeities: List<PoojaDeity> = DevotionalExtrasCatalog.poojaDeities
    val bhaktiSevalu: List<BhaktiSevaItem> = BhaktiSevaluCatalog.sevalu
    val festivals: List<FestivalItem> = DevotionalExtrasCatalog.festivals
    val templeRecords: List<TempleRecord> = TempleDirectoryCatalog.allTempleRecords
    val temples: List<TempleItem> = TempleDirectoryCatalog.allTempleItems
    val wallpapers: List<WallpaperItem> = DevotionalExtrasCatalog.wallpapers
    val deityGallerySections: List<DeityGallerySection> = DeityGalleryCatalog.deitySections
    val deityGalleryImages: List<DeityGalleryImage> = DeityGalleryCatalog.galleryImages
    val quizzes: List<QuizItem> = DevotionalExtrasCatalog.quizzes
    val animatedStories: List<AnimatedStory> = DevotionalExtrasCatalog.animatedStories

    val searchableQuotes: List<QuoteSearchHit> = listOf(
        QuoteSearchHit("q_1", "ధర్మో రక్షతి రక్షితః — ధర్మాన్ని మనం రక్షిస్తే, ఆ ధర్మమే మనలను సదా రక్షిస్తుంది.", "శ్రీమద్ రామాయణం", "story_ramayanam", "ram_sundara_1", 0),
        QuoteSearchHit("q_2", "కర్మణ్యేవాధికారస్తే మా ఫలేషు కదాచన — నీ కర్తవ్యాన్ని శ్రద్ధగా నిర్వర్తించు.", "శ్రీమద్భగవద్గీత (2.47)", "story_bhagavad_gita", "gita_ep1", 0),
        QuoteSearchHit("q_3", "ఎందుగలడు అందులేడని సందేహము వలదు — పరమాత్మ సర్వాంతర్యామి.", "శ్రీమద్భాగవతం — పోతన", "story_prahlada_charitra", "prahlada_ep1", 0),
        QuoteSearchHit("q_4", "ఓం నమః శివాయ — మంగళకరుడైన పరమశివునికి భక్తిపూర్వక ప్రణామములు.", "శివ పురాణం", "story_shiva_puranam", "shiva_ep1", 0),
        QuoteSearchHit("q_5", "శ్రద్ధ (నమ్మకం) మరియు సబూరీ (సహనం) జీవితంలోని చీకట్లను తొలగిస్తాయి.", "షిర్డీ సాయిబాబా", "story_sai_baba_kathalu", "sai_ep1", 0)
    )

    fun getTodayDevotional(): DailyDevotionalContent {
        val base = DevotionalExtrasCatalog.getTodayDevotional()
        return base.copy(
            dailySlokamTelugu = if (base.dailySlokamTelugu.isNotBlank()) base.dailySlokamTelugu else "శుక్లాంబరధరం విష్ణుం శశివర్ణం చతుర్భుజం | ప్రసన్నవదనం ధ్యాయేత్ సర్వవిఘ్నోపశాంతయే ||",
            dailyDeityTelugu = if (base.dailyDeityTelugu.isNotBlank()) base.dailyDeityTelugu else "శ్రీ సీతారామచంద్ర స్వామి & శ్రీమన్నారాయణుడు",
            dailySpiritualMessageTelugu = if (base.dailySpiritualMessageTelugu.isNotBlank()) base.dailySpiritualMessageTelugu else base.dailyMantraMeaningTelugu,
            upcomingFestivalNoteTelugu = festivals.firstOrNull()?.let { "${it.nameTelugu} (${it.dateLabelTelugu})" }.orEmpty()
        )
    }

    fun getStoryById(storyId: String): Story? = stories.find { it.id == storyId }

    fun getSongById(songId: String): DevotionalSong? = songs.find { it.id == songId }

    fun getTempleById(templeId: String): TempleItem? {
        val canonical = TempleDirectoryCatalog.resolveCanonicalId(templeId)
        return temples.find { it.id == canonical }
    }

    fun getTempleRecordById(templeId: String): TempleRecord? = TempleDirectoryCatalog.getRecordById(templeId)

    fun getBhaktiSevaById(sevaId: String): BhaktiSevaItem? = BhaktiSevaluCatalog.getById(sevaId)

    fun getAnimatedStoryById(storyId: String): AnimatedStory? = animatedStories.find { it.id == storyId }

    fun getGalleryImagesForDeity(deityKey: String): List<DeityGalleryImage> =
        DeityGalleryCatalog.imagesForDeity(deityKey)

    fun searchAll(query: String): MultilingualSearchResults {
        return MultilingualSearchService.search(
            rawQuery = query,
            stories = stories,
            songs = songs,
            mantras = mantras,
            temples = temples,
            festivals = festivals,
            quotes = searchableQuotes
        )
    }

    fun getRecommendationsForStory(story: Story): StoryRecommendations {
        return RecommendationService.recommendForStory(
            story = story,
            allStories = stories,
            allSongs = songs,
            allMantras = mantras
        )
    }

    // Reactive Local Persistence (Room On-Device Storage — Zero Authentication Required)
    val favorites: Flow<List<FavoriteEntity>> = dao.observeFavorites()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val readingProgress: Flow<List<ReadingProgressEntity>> = dao.observeReadingProgress()
    val audioProgress: Flow<List<AudioProgressEntity>> = dao.observeAudioProgress()
    val mantraSessions: Flow<List<MantraSessionEntity>> = dao.observeMantraSessions()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val downloadedStories: Flow<List<DownloadedStoryEntity>> = dao.observeDownloadedStories()
    val downloadedAudio: Flow<List<DownloadedAudioEntity>> = dao.observeDownloadedAudio()
    val downloadedWallpapers: Flow<List<DownloadedWallpaperEntity>> = dao.observeDownloadedWallpapers()
    val recentlyPlayed: Flow<List<RecentlyPlayedEntity>> = dao.observeRecentlyPlayed()
    val playlists: Flow<List<PlaylistEntity>> = dao.observePlaylists()
    val searchHistory: Flow<List<SearchHistoryEntity>> = dao.observeSearchHistory()
    val userSettings: Flow<UserSettingsEntity> = dao.observeSettings().map { it ?: UserSettingsEntity() }
    val prayerJournalEntries: Flow<List<PrayerJournalEntryEntity>> = dao.observePrayerJournalEntries()
    val vrathams: Flow<List<VrathamRecordEntity>> = dao.observeVrathams()
    val aiChatMessages: Flow<List<AiChatMessageEntity>> = dao.observeAiChatMessages()

    suspend fun getAiChatMessagesOnce(): List<AiChatMessageEntity> = dao.getAiChatMessagesOnce()

    suspend fun saveAiChatMessage(entity: AiChatMessageEntity) = dao.upsertAiChatMessage(entity)

    suspend fun clearAiChatMessages() = dao.clearAiChatMessages()

    suspend fun toggleFavorite(
        itemId: String,
        itemType: String,
        titleTelugu: String,
        subtitleTelugu: String,
        currentlyFavorite: Boolean,
        parentStoryId: String? = null
    ) {
        if (currentlyFavorite) {
            dao.deleteFavorite(itemId)
        } else {
            dao.upsertFavorite(
                FavoriteEntity(
                    itemId = itemId,
                    itemType = itemType,
                    titleTelugu = titleTelugu,
                    subtitleTelugu = subtitleTelugu,
                    parentStoryId = parentStoryId
                )
            )
        }
    }

    suspend fun toggleBookmark(
        storyId: String,
        chapterId: String,
        episodeId: String,
        storyTitleTelugu: String,
        episodeTitleTelugu: String,
        currentlyBookmarked: Boolean
    ) {
        val key = "$storyId:$episodeId"
        if (currentlyBookmarked) {
            dao.deleteBookmark(key)
        } else {
            dao.upsertBookmark(
                BookmarkEntity(
                    id = key,
                    storyId = storyId,
                    chapterId = chapterId,
                    episodeId = episodeId,
                    storyTitleTelugu = storyTitleTelugu,
                    episodeTitleTelugu = episodeTitleTelugu
                )
            )
        }
    }

    suspend fun saveReadingProgress(
        storyId: String,
        chapterId: String,
        episodeId: String,
        storyTitleTelugu: String,
        episodeTitleTelugu: String,
        progressPercent: Float
    ) {
        dao.upsertReadingProgress(
            ReadingProgressEntity(
                storyId = storyId,
                chapterId = chapterId,
                episodeId = episodeId,
                storyTitleTelugu = storyTitleTelugu,
                episodeTitleTelugu = episodeTitleTelugu,
                progressPercent = progressPercent.coerceIn(0f, 1f)
            )
        )
    }

    suspend fun saveAudioProgress(
        trackId: String,
        itemType: String,
        titleTelugu: String,
        subtitleTelugu: String,
        storyId: String?,
        episodeId: String?,
        sentenceIndex: Int,
        totalSentences: Int,
        positionMs: Long = 0L,
        durationMs: Long = 0L,
        playbackSpeed: Float = 1.0f
    ) {
        dao.upsertAudioProgress(
            AudioProgressEntity(
                trackId = trackId,
                itemType = itemType,
                titleTelugu = titleTelugu,
                subtitleTelugu = subtitleTelugu,
                storyId = storyId,
                episodeId = episodeId,
                sentenceIndex = sentenceIndex,
                totalSentences = totalSentences,
                positionMs = positionMs,
                durationMs = durationMs,
                playbackSpeed = playbackSpeed
            )
        )
    }

    suspend fun recordMantraSession(
        mantraId: String,
        mantraNameTelugu: String,
        beadCount: Int,
        completedMalas: Int,
        dateKey: String
    ) {
        dao.insertMantraSession(
            MantraSessionEntity(
                mantraId = mantraId,
                mantraNameTelugu = mantraNameTelugu,
                beadCount = beadCount,
                completedMalas = completedMalas,
                dateKey = dateKey
            )
        )
    }

    suspend fun recordQuizAttempt(quizId: String, quizTitleTelugu: String, score: Int, totalQuestions: Int) {
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                quizId = quizId,
                quizTitleTelugu = quizTitleTelugu,
                score = score,
                totalQuestions = totalQuestions
            )
        )
    }

    suspend fun toggleDownloadStory(story: Story, currentlyDownloaded: Boolean) {
        if (currentlyDownloaded) {
            dao.deleteDownloadedStory(story.id)
        } else {
            val totalParagraphs = story.chapters.sumOf { ch -> ch.episodes.sumOf { it.paragraphsTelugu.size } }
            val estimatedKb = (totalParagraphs * 14).coerceAtLeast(36)
            val catName = categories.find { it.id == story.categoryId }?.titleTelugu ?: "భక్తి కథలు"
            dao.upsertDownloadedStory(
                DownloadedStoryEntity(
                    storyId = story.id,
                    titleTelugu = story.titleTelugu,
                    categoryTitleTelugu = catName,
                    sizeKb = estimatedKb,
                    itemType = "story"
                )
            )
        }
    }

    suspend fun deleteDownload(storyId: String) = dao.deleteDownloadedStory(storyId)

    suspend fun clearAllDownloads() = dao.clearAllDownloads()

    suspend fun saveDownloadedAudio(entity: DownloadedAudioEntity) = dao.upsertDownloadedAudio(entity)

    suspend fun deleteDownloadedAudio(songId: String) = dao.deleteDownloadedAudio(songId)

    suspend fun getDownloadedAudio(songId: String): DownloadedAudioEntity? = dao.getDownloadedAudio(songId)

    // Full Playlist CRUD: Create, Rename, Delete, Add Song, Remove Song, Reorder Songs
    suspend fun createPlaylist(nameTelugu: String, songIds: List<String>) {
        val trimmed = nameTelugu.trim()
        if (trimmed.isEmpty()) return
        dao.upsertPlaylist(
            PlaylistEntity(
                nameTelugu = trimmed,
                songIdsCsv = songIds.distinct().joinToString(",")
            )
        )
    }

    suspend fun renamePlaylist(playlist: PlaylistEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        dao.upsertPlaylist(playlist.copy(nameTelugu = trimmed))
    }

    suspend fun addSongToPlaylist(playlist: PlaylistEntity, songId: String) {
        val current = playlist.songIdsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
        if (!current.contains(songId)) {
            current.add(songId)
            dao.upsertPlaylist(playlist.copy(songIdsCsv = current.joinToString(",")))
        }
    }

    suspend fun removeSongFromPlaylist(playlist: PlaylistEntity, songId: String) {
        val updated = playlist.songIdsCsv.split(",").filter { it.isNotBlank() && it != songId }
        dao.upsertPlaylist(playlist.copy(songIdsCsv = updated.joinToString(",")))
    }

    suspend fun reorderSongInPlaylist(playlist: PlaylistEntity, fromIndex: Int, toIndex: Int) {
        val list = playlist.songIdsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        dao.upsertPlaylist(playlist.copy(songIdsCsv = list.joinToString(",")))
    }

    suspend fun deletePlaylist(playlistId: Long) = dao.deletePlaylist(playlistId)

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.upsertSearchQuery(SearchHistoryEntity(query = trimmed))
        }
    }

    suspend fun clearSearchHistory() = dao.clearSearchHistory()

    suspend fun clearReadingProgress() = dao.clearReadingProgress()

    suspend fun clearAudioProgress() = dao.clearAudioProgress()

    suspend fun saveSettings(settings: UserSettingsEntity) = dao.upsertSettings(settings)

    suspend fun updateSelectedLanguage(current: UserSettingsEntity, language: AppLanguage) {
        dao.upsertSettings(current.copy(selectedLanguageCode = language.code))
    }

    suspend fun updateNarrationLanguage(current: UserSettingsEntity, language: AppLanguage) {
        dao.upsertSettings(current.copy(narrationLanguageCode = language.code))
    }

    suspend fun savePrayerJournalEntry(entry: PrayerJournalEntryEntity) {
        dao.upsertPrayerJournalEntry(entry)
    }

    suspend fun deletePrayerJournalEntry(entryId: Long) {
        dao.deletePrayerJournalEntry(entryId)
    }

    suspend fun saveVratham(record: VrathamRecordEntity) {
        dao.upsertVratham(record)
    }

    suspend fun deleteVratham(recordId: Long) {
        dao.deleteVratham(recordId)
    }

    suspend fun recordDownloadedWallpaper(
        wallpaperId: String,
        titleTelugu: String,
        deityKey: String,
        imageRes: Int,
        savedUri: String,
        categoryTelugu: String = ""
    ) {
        val resolvedCategory = categoryTelugu.ifBlank {
            DeityGalleryCatalog.deitySections.find { it.deityKey == deityKey }?.nameTelugu ?: deityKey
        }
        dao.upsertDownloadedWallpaper(
            DownloadedWallpaperEntity(
                wallpaperId = wallpaperId,
                titleTelugu = titleTelugu,
                deityKey = deityKey,
                categoryTelugu = resolvedCategory,
                imageRes = imageRes,
                savedUri = savedUri
            )
        )
    }

    suspend fun deleteDownloadedWallpaper(wallpaperId: String) {
        dao.deleteDownloadedWallpaper(wallpaperId)
    }

    suspend fun recordRecentlyPlayed(
        itemId: String,
        itemType: String,
        titleTelugu: String,
        subtitleTelugu: String,
        deityKey: String = ""
    ) {
        dao.upsertRecentlyPlayed(
            RecentlyPlayedEntity(
                contentId = itemId,
                contentType = itemType,
                titleTelugu = titleTelugu,
                subtitleTelugu = subtitleTelugu,
                deityKey = deityKey
            )
        )
    }

    suspend fun clearRecentlyPlayed() = dao.clearRecentlyPlayed()

    suspend fun updatePreferredDeity(current: UserSettingsEntity, deityKey: String) {
        dao.upsertSettings(current.copy(preferredDeityKey = deityKey.ifBlank { "all" }))
    }
}
