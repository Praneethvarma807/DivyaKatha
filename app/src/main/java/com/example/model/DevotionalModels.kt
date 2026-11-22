package com.example.model

import androidx.annotation.DrawableRes

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val localeTag: String
) {
    TELUGU("te", "తెలుగు", "Telugu", "te-IN"),
    ENGLISH("en", "English", "English", "en-IN"),
    HINDI("hi", "हिंदी", "Hindi", "hi-IN"),
    TAMIL("ta", "தமிழ்", "Tamil", "ta-IN"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "kn-IN"),
    MALAYALAM("ml", "മലയാളം", "Malayalam", "ml-IN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class BottomNavTab(val labelTelugu: String, val routeId: String) {
    HOME("హోమ్", "home"),
    STORIES("కథలు", "stories"),
    SONGS("పాటలు", "songs"),
    SEARCH("వెతకండి", "search"),
    FAVORITES("ఇష్టమైనవి", "favorites")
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
    data object Search : AppRoute("search")
    data object Favorites : AppRoute("favorites")
    data object Settings : AppRoute("settings")
    data object Panchangam : AppRoute("panchangam")
    data object Profile : AppRoute("profile")
    data object Japamala : AppRoute("japamala")
    data object DailyPooja : AppRoute("daily_pooja")
    data object AiAssistant : AppRoute("ai_assistant")
    data object TempleExplorer : AppRoute("temple_explorer")
    data class TempleDetail(val templeId: String) : AppRoute("temple_detail")
    data object KidsMode : AppRoute("kids_mode")
    data object DrushyaKathaluList : AppRoute("drushya_kathalu_list")
    data class AnimatedStories(val initialStoryId: String? = null) : AppRoute("animated_stories")
    data object BhaktiSevaluList : AppRoute("bhakti_sevalu_list")
    data class BhaktiSevaDetail(val sevaId: String) : AppRoute("bhakti_seva_detail")
    data class DeityGallery(val initialDeityKey: String? = null) : AppRoute("deity_gallery")
    data object Wallpapers : AppRoute("wallpapers")
    data object Quizzes : AppRoute("quizzes")
    data object PrayerJournal : AppRoute("prayer_journal")
    data object VrathamTracker : AppRoute("vratham_tracker")
    data class Login(val prefilledIdentifier: String = "") : AppRoute("login")
    data object Register : AppRoute("register")
    data class ForgotPassword(val prefilledIdentifier: String = "") : AppRoute("forgot_password")
    data object BhakthiAll : AppRoute("bhakthi_all")
    data class BhakthiDetail(val itemId: String) : AppRoute("bhakthi_detail")
    data object SadhanaiAll : AppRoute("sadhanai_all")
    data class SadhanaiDetail(val activityId: String) : AppRoute("sadhanai_detail")
}

data class StoryCategory(
    val id: String,
    val titleTelugu: String,
    val subtitleTelugu: String,
    val searchAliases: List<String>,
    @DrawableRes val imageRes: Int,
    val titleEnglish: String = titleTelugu,
    val deityKey: String = ""
)

data class StoryEpisode(
    val id: String,
    val episodeNumber: Int,
    val titleTelugu: String,
    val summaryTelugu: String,
    val paragraphsTelugu: List<String>,
    val moralTelugu: String,
    val estimatedMinutes: Int,
    val titleEnglish: String = "",
    val summaryEnglish: String = "",
    val paragraphsEnglish: List<String> = emptyList(),
    val moralEnglish: String = "",
    val audioUrl: String? = null,
    val narrationLanguage: AppLanguage = AppLanguage.TELUGU
)

data class StoryChapter(
    val id: String,
    val chapterNumber: Int,
    val titleTelugu: String,
    val subtitleTelugu: String,
    val episodes: List<StoryEpisode>,
    val titleEnglish: String = ""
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
    val isKidsFriendly: Boolean = false,
    val deityKey: String = "",
    val deityDisplayTelugu: String = "",
    val titleEnglish: String = "",
    val subtitleEnglish: String = "",
    val introEnglish: String = "",
    val availableLanguages: List<AppLanguage> = listOf(AppLanguage.TELUGU),
    val sourceReference: String = "సంప్రదాయ భక్తి కథా పునఃకథనం (Traditional Devotional Retelling)",
    val relatedStoryIds: List<String> = emptyList()
)

enum class SongCategory(val titleTelugu: String, val titleEnglish: String, val deityKey: String = "") {
    ALL("అన్నీ", "All", ""),
    HANUMAN("హనుమాన్ గీతాలు", "Hanuman Songs", "hanuman"),
    SHIVA("శివ స్తోత్రాలు", "Shiva Songs", "shiva"),
    KRISHNA("శ్రీకృష్ణ గీతాలు", "Krishna Songs", "krishna"),
    RAMA("శ్రీరామ గీతాలు", "Rama Songs", "rama"),
    GANESHA("గణేశ గీతాలు", "Ganesha Songs", "ganesha"),
    VENKATESWARA("వేంకటేశ్వర గీతాలు", "Venkateswara Songs", "venkateswara"),
    DEVI("దుర్గా & లక్ష్మీ స్తుతులు", "Durga & Lakshmi Songs", "durga"),
    SARASWATI("సరస్వతీ స్తుతులు", "Saraswati Songs", "saraswati"),
    SAI_BABA("సాయిబాబా భజనలు", "Sai Baba Songs", "sai"),
    ANNAMAYYA("అన్నమయ్య కీర్తనలు", "Annamayya Keerthanas", "venkateswara"),
    TYAGARAJA("త్యాగరాజ కీర్తనలు", "Tyagaraja Krithis", "rama"),
    BHAJANS("తెలుగు భజనలు", "Telugu Bhajans", ""),
    SUPRABHATAM("సుప్రభాతం", "Suprabhatam", "venkateswara"),
    INSTRUMENTAL("వాయిద్య భక్తి", "Instrumental Devotional", "")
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
    val droneBaseFreqHz: Float = 146.83f,
    val titleEnglish: String = "",
    val deityKey: String = "",
    val language: AppLanguage = AppLanguage.TELUGU,
    val audioUrl: String? = null
) {
    val isAudioAvailable: Boolean
        get() = !audioUrl.isNullOrBlank()
}

data class MantraItem(
    val id: String,
    val nameTelugu: String,
    val mantraTextTelugu: String,
    val deityTelugu: String,
    val benefitTelugu: String,
    val recommendedCount: Int = 108,
    val searchKeywords: List<String> = emptyList(),
    val deityKey: String = ""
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
    @DrawableRes val imageRes: Int,
    val deityKey: String = ""
)

data class BhaktiSevaItem(
    val id: String,
    val titleTelugu: String,
    val titleEnglish: String,
    val categoryTelugu: String,
    val deityKey: String,
    val deityDisplayTelugu: String,
    val shortDescriptionTelugu: String,
    val completeExplanationTelugu: String,
    val requiredMaterialsTelugu: List<String>,
    val stepsTelugu: List<String>,
    val mantrasTelugu: List<String>,
    val bestTimeTelugu: String,
    @DrawableRes val imageRes: Int,
    val relatedStoryIds: List<String> = emptyList(),
    val relatedSongIds: List<String> = emptyList(),
    val searchKeywords: List<String> = emptyList()
)

data class DeityGallerySection(
    val deityKey: String,
    val nameTelugu: String,
    val nameEnglish: String,
    val mantraTelugu: String,
    val descriptionTelugu: String,
    @DrawableRes val primaryImageRes: Int,
    val relatedStoryIds: List<String> = emptyList()
)

data class DeityGalleryImage(
    val id: String,
    val deityKey: String,
    val deityNameTelugu: String,
    val titleTelugu: String,
    val captionTelugu: String,
    val resolutionLabel: String,
    @DrawableRes val imageRes: Int,
    val attributionNote: String = "Divya Kathalu Original Devotional Artwork"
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
    val searchKeywords: List<String>,
    val deityKey: String = "",
    val relatedStoryIds: List<String> = emptyList(),
    val relatedSongIds: List<String> = emptyList()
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
    @DrawableRes val imageRes: Int,
    val stateEnglish: String = "",
    val deityKey: String = "",
    val religiousSignificanceTelugu: String = "",
    val architectureSummaryTelugu: String = "",
    val sevaDetailsTelugu: String = "",
    val officialWebsite: String = "",
    val isFamous: Boolean = true,
    val relatedStoryIds: List<String> = emptyList(),
    val relatedSongIds: List<String> = emptyList()
)

data class WallpaperItem(
    val id: String,
    val titleTelugu: String,
    val categoryTelugu: String,
    val blessingQuoteTelugu: String,
    @DrawableRes val imageRes: Int,
    val isDailyFeatured: Boolean = false,
    val deityKey: String = "",
    val resolutionLabel: String = "1080p HD",
    val searchKeywords: List<String> = emptyList()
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
    val scenes: List<AnimatedScene>,
    val deityKey: String = "",
    val deityDisplayTelugu: String = "",
    val descriptionTelugu: String = "",
    val moralTelugu: String = "",
    val relatedStoryId: String? = null,
    val searchKeywords: List<String> = emptyList()
) {
    val moodType: String
        get() = scenes.firstOrNull()?.moodType ?: "golden_aura"

    fun moodTypeForScene(sceneIndex: Int): String =
        scenes.getOrNull(sceneIndex)?.moodType ?: moodType
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val textTelugu: String,
    val timestampMillis: Long,
    val isSampleResponse: Boolean = false
)

data class StoryNarrationTrack(
    val id: String,
    val storyId: String,
    val episodeId: String,
    val episodeNumber: Int,
    val title: String,
    val storyTitle: String,
    val sentences: List<String>,
    @DrawableRes val imageRes: Int,
    val language: AppLanguage = AppLanguage.TELUGU,
    val recordedAudioUrl: String? = null,
    val playTanpuraDrone: Boolean = false,
    val droneFreqHz: Float = 146.83f
)

data class AudioPlaybackTrack(
    val id: String,
    val itemType: String, // "story", "balala_bhakti", "drushya_katha", "bhakti_seva", "temple", "mantra"
    val titleTelugu: String,
    val subtitleTelugu: String,
    val sentences: List<String>,
    @DrawableRes val imageRes: Int,
    val storyId: String? = null,
    val episodeId: String? = null,
    val episodeNumber: Int = 1,
    val language: AppLanguage = AppLanguage.TELUGU,
    val recordedAudioUrl: String? = null,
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
    @DrawableRes val imageRes: Int,
    val dailySlokamTelugu: String = "",
    val dailyDeityTelugu: String = "",
    val dailySpiritualMessageTelugu: String = "",
    val upcomingFestivalNoteTelugu: String = ""
)
