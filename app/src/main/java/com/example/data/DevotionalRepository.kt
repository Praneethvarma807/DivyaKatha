package com.example.data

import com.example.data.local.AudioProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DevotionalDao
import com.example.data.local.DownloadedStoryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MantraSessionEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserSettingsEntity
import com.example.model.AnimatedStory
import com.example.model.DailyDevotionalContent
import com.example.model.DevotionalSong
import com.example.model.FestivalItem
import com.example.model.MantraItem
import com.example.model.PoojaDeity
import com.example.model.QuizItem
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.TempleItem
import com.example.model.WallpaperItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DevotionalRepository(private val dao: DevotionalDao) {

    val categories: List<StoryCategory> = StoryCatalogBhagavatamAndClassics.categories
    val stories: List<Story> = StoryCatalogBhagavatamAndClassics.allStories
    val kidsStories: List<Story> = stories.filter { it.isKidsFriendly }
    val songs: List<DevotionalSong> = DevotionalExtrasCatalog.devotionalSongs
    val mantras: List<MantraItem> = DevotionalExtrasCatalog.mantras
    val poojaDeities: List<PoojaDeity> = DevotionalExtrasCatalog.poojaDeities
    val festivals: List<FestivalItem> = DevotionalExtrasCatalog.festivals
    val temples: List<TempleItem> = DevotionalExtrasCatalog.temples
    val wallpapers: List<WallpaperItem> = DevotionalExtrasCatalog.wallpapers
    val quizzes: List<QuizItem> = DevotionalExtrasCatalog.quizzes
    val animatedStories: List<AnimatedStory> = DevotionalExtrasCatalog.animatedStories

    fun getTodayDevotional(): DailyDevotionalContent = DevotionalExtrasCatalog.getTodayDevotional()

    fun getStoryById(storyId: String): Story? = stories.find { it.id == storyId }

    fun getSongById(songId: String): DevotionalSong? = songs.find { it.id == songId }

    // Reactive Local Persistence (Room Guest / Offline Storage)
    val favorites: Flow<List<FavoriteEntity>> = dao.observeFavorites()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val readingProgress: Flow<List<ReadingProgressEntity>> = dao.observeReadingProgress()
    val audioProgress: Flow<List<AudioProgressEntity>> = dao.observeAudioProgress()
    val mantraSessions: Flow<List<MantraSessionEntity>> = dao.observeMantraSessions()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val downloadedStories: Flow<List<DownloadedStoryEntity>> = dao.observeDownloadedStories()
    val playlists: Flow<List<PlaylistEntity>> = dao.observePlaylists()
    val searchHistory: Flow<List<SearchHistoryEntity>> = dao.observeSearchHistory()
    val userSettings: Flow<UserSettingsEntity> = dao.observeSettings().map { it ?: UserSettingsEntity() }

    suspend fun toggleFavorite(
        itemId: String,
        itemType: String,
        titleTelugu: String,
        subtitleTelugu: String,
        currentlyFavorite: Boolean
    ) {
        if (currentlyFavorite) {
            dao.deleteFavorite(itemId)
        } else {
            dao.upsertFavorite(
                FavoriteEntity(
                    itemId = itemId,
                    itemType = itemType,
                    titleTelugu = titleTelugu,
                    subtitleTelugu = subtitleTelugu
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
        totalSentences: Int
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
                totalSentences = totalSentences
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
                    sizeKb = estimatedKb
                )
            )
        }
    }

    suspend fun deleteDownload(storyId: String) = dao.deleteDownloadedStory(storyId)

    suspend fun clearAllDownloads() = dao.clearAllDownloads()

    suspend fun createPlaylist(nameTelugu: String, songIds: List<String>) {
        dao.upsertPlaylist(
            PlaylistEntity(
                nameTelugu = nameTelugu.trim(),
                songIdsCsv = songIds.joinToString(",")
            )
        )
    }

    suspend fun addSongToPlaylist(playlist: PlaylistEntity, songId: String) {
        val current = playlist.songIdsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
        if (!current.contains(songId)) {
            current.add(songId)
            dao.upsertPlaylist(playlist.copy(songIdsCsv = current.joinToString(",")))
        }
    }

    suspend fun deletePlaylist(playlistId: Long) = dao.deletePlaylist(playlistId)

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.upsertSearchQuery(SearchHistoryEntity(query = trimmed))
        }
    }

    suspend fun clearSearchHistory() = dao.clearSearchHistory()

    suspend fun saveSettings(settings: UserSettingsEntity) = dao.upsertSettings(settings)
}
