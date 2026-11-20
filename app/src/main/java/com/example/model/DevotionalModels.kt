package com.example.model

import androidx.annotation.DrawableRes

enum class BottomNavTab(val labelTelugu: String, val routeId: String) {
    HOME("హోమ్", "home"),
    STORIES("కథలు", "stories"),
    SONGS("పాటలు", "songs"),
    PANCHANGAM("పంచాంగం", "panchangam"),
    PROFILE("ప్రొఫైల్", "profile")
}

sealed class AppRoute(val routeId: String) {
    data object Home : AppRoute("home")
    data class Stories(val initialCategoryId: String? = null) : AppRoute("stories")
    data class StoryDetail(
        val storyId: String,
        val initialChapterId: String? = null,
        val initialEpisodeId: String? = null
    ) : AppRoute("story_detail")
    data object Songs : AppRoute("songs")
    data object Panchangam : AppRoute("panchangam")
    data object Profile : AppRoute("profile")
    data object Japamala : AppRoute("japamala")
    data object DailyPooja : AppRoute("daily_pooja")
    data object AiAssistant : AppRoute("ai_assistant")
    data object TempleExplorer : AppRoute("temple_explorer")
    data object KidsMode : AppRoute("kids_mode")
    data object AnimatedStories : AppRoute("animated_stories")
    data object Wallpapers : AppRoute("wallpapers")
    data object Quizzes : AppRoute("quizzes")
    data object Search : AppRoute("search")
}

data class StoryCategory(
    val id: String,
    val titleTelugu: String,
    val subtitleTelugu: String,
    val searchAliases: List<String>,
    @DrawableRes val imageRes: Int
)

data class StoryEpisode(
    val id: String,
    val episodeNumber: Int,
    val titleTelugu: String,
    val summaryTelugu: String,
    val paragraphsTelugu: List<String>,
    val moralTelugu: String,
    val estimatedMinutes: Int
)

data class StoryChapter(
    val id: String,
    val chapterNumber: Int,
    val titleTelugu: String,
    val subtitleTelugu: String,
    val episodes: List<StoryEpisode>
)

data class Story(
    val id: String,
    val categoryId: String,
    val titleTelugu: String,
    val subtitleTelugu: String,
    val introTelugu: String,
    val searchKeywords: List<String>,
    @DrawableRes val imageRes: Int,
    val chapters: List<StoryChapter>,
    val isKidsFriendly: Boolean = false
)

enum class SongCategory(val titleTelugu: String) {
    ALL("అన్నీ"),
    ANNAMAYYA("అన్నమయ్య కీర్తనలు"),
    TYAGARAJA("త్యాగరాజ కీర్తనలు"),
    BHAJANS("తెలుగు భజనలు"),
    SUPRABHATAM("సుప్రభాతం"),
    RAMA("శ్రీరామ గీతాలు"),
    KRISHNA("శ్రీకృష్ణ గీతాలు"),
    SHIVA("శివ స్తోత్రాలు"),
    HANUMAN("హనుమాన్ గీతాలు"),
    DEVI("దేవీ స్తుతులు"),
    INSTRUMENTAL("వాయిద్య భక్తి")
}

data class DevotionalSong(
    val id: String,
    val titleTelugu: String,
    val artistOrComposerTelugu: String,
    val category: SongCategory,
    val durationLabel: String,
    val lyricsTelugu: List<String>,
    val meaningTelugu: String,
    val searchKeywords: List<String>,
    @DrawableRes val imageRes: Int,
    val droneBaseFreqHz: Float = 146.83f
)

data class MantraItem(
    val id: String,
    val nameTelugu: String,
    val mantraTextTelugu: String,
    val deityTelugu: String,
    val benefitTelugu: String,
    val recommendedCount: Int = 108,
    val searchKeywords: List<String> = emptyList()
)

data class PoojaStep(
    val stepNumber: Int,
    val titleTelugu: String,
    val slokaTelugu: String,
    val instructionTelugu: String
)

data class PoojaDeity(
    val id: String,
    val nameTelugu: String,
    val mantraTelugu: String,
    val morningSteps: List<PoojaStep>,
    val eveningSteps: List<PoojaStep>,
    val dailySlokas: List<String>,
    val aartiTelugu: List<String>,
    @DrawableRes val imageRes: Int
)

data class PanchangamCity(
    val id: String,
    val nameTelugu: String,
    val stateTelugu: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double = 5.5
)

data class PanchangamData(
    val city: PanchangamCity,
    val englishDateFormatted: String,
    val teluguDateFormatted: String,
    val vaaramTelugu: String,
    val teluguMasam: String,
    val pakshamTelugu: String,
    val tithiTelugu: String,
    val nakshatramTelugu: String,
    val yogamTelugu: String,
    val karanamTelugu: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val rahukalam: String,
    val yamagandam: String,
    val gulikaKalam: String,
    val abhijitMuhurtam: String,
    val specialFestivalNote: String?,
    val sourceAttribution: String,
    val lastUpdatedFormatted: String
)

data class FestivalItem(
    val id: String,
    val nameTelugu: String,
    val dateLabelTelugu: String,
    val monthTagTelugu: String,
    val significanceTelugu: String,
    val storyTelugu: String,
    val poojaInstructionsTelugu: List<String>,
    val specialSongsTelugu: List<String>,
    val searchKeywords: List<String>
)

data class TempleItem(
    val id: String,
    val nameTelugu: String,
    val deityTelugu: String,
    val locationTelugu: String,
    val addressTelugu: String,
    val historyTelugu: String,
    val timingsReferenceTelugu: String,
    val majorFestivalsTelugu: List<String>,
    val latitude: Double,
    val longitude: Double,
    val searchKeywords: List<String>,
    @DrawableRes val imageRes: Int
)

data class WallpaperItem(
    val id: String,
    val titleTelugu: String,
    val categoryTelugu: String,
    val blessingQuoteTelugu: String,
    @DrawableRes val imageRes: Int,
    val isDailyFeatured: Boolean = false
)

data class QuizQuestion(
    val id: String,
    val questionTelugu: String,
    val optionsTelugu: List<String>,
    val correctIndex: Int,
    val explanationTelugu: String
)

data class QuizItem(
    val id: String,
    val titleTelugu: String,
    val categoryTelugu: String,
    val isDailyQuiz: Boolean = false,
    val questions: List<QuizQuestion>
)

data class AnimatedScene(
    val sceneNumber: Int,
    val titleTelugu: String,
    val narrationTelugu: String,
    val moodType: String,
    val accentSubtitleTelugu: String
)

data class AnimatedStory(
    val id: String,
    val titleTelugu: String,
    val categoryTelugu: String,
    @DrawableRes val imageRes: Int,
    val scenes: List<AnimatedScene>
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val textTelugu: String,
    val timestampMillis: Long,
    val isSampleResponse: Boolean = false
)

data class AudioPlaybackTrack(
    val id: String,
    val itemType: String, // "story", "song", "mantra", "animated"
    val titleTelugu: String,
    val subtitleTelugu: String,
    val sentences: List<String>,
    @DrawableRes val imageRes: Int,
    val storyId: String? = null,
    val episodeId: String? = null,
    val playTanpuraDrone: Boolean = false,
    val droneFreqHz: Float = 146.83f
)

data class DailyDevotionalContent(
    val quoteTelugu: String,
    val quoteSourceTelugu: String,
    val dailyMantraTelugu: String,
    val dailyMantraMeaningTelugu: String,
    val featuredStoryId: String,
    val featuredEpisodeId: String,
    @DrawableRes val imageRes: Int
)
