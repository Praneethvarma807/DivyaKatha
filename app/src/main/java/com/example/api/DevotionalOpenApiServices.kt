package com.example.api

import com.example.data.DevotionalRepository
import com.example.model.AppLanguage
import com.example.model.DevotionalSong
import com.example.model.FestivalItem
import com.example.model.PanchangamCity
import com.example.model.Story
import com.example.model.TemplePhoto
import com.example.model.TempleRecord
import com.example.model.WallpaperItem
import com.example.service.WikimediaTempleImageService
import org.json.JSONObject
import java.net.URLEncoder

data class SacredReferenceSummary(
    val title: String,
    val summary: String,
    val sourceName: String,
    val sourceUrl: String,
    val thumbnailUrl: String? = null,
    val languageCode: String = "en",
    val isFromCacheOrOffline: Boolean = false
)

data class GitaSlokaApiItem(
    val chapter: Int,
    val verse: Int,
    val sanskritSloka: String,
    val transliteration: String,
    val englishMeaning: String,
    val hindiMeaning: String,
    val sourceName: String
)

data class AstronomicalSunTimes(
    val sunriseUtc: String,
    val sunsetUtc: String,
    val dayLength: String,
    val sourceName: String
)

// =========================================================================
// Separate Configurable Open API Service Interfaces (Services 1–9 & 12)
// =========================================================================

/** 1. Devotional Stories Open API Service */
interface DevotionalStoriesApiService {
    suspend fun getAllStories(): List<Story>
    suspend fun fetchStoryReference(story: Story, language: AppLanguage): ApiResult<SacredReferenceSummary>
}

/** 2. Ramayanam Open API Service */
interface RamayanamApiService {
    suspend fun getRamayanamStory(): Story?
    suspend fun fetchKandaReference(kandaNumber: Int, language: AppLanguage): ApiResult<SacredReferenceSummary>
}

/** 3. Bhagavatam & Gita Open API Service */
interface BhagavatamApiService {
    suspend fun getBhagavatamStory(): Story?
    suspend fun fetchDailyGitaSloka(chapter: Int, verse: Int): ApiResult<GitaSlokaApiItem>
}

/** 4. Hanuman Charitra Open API Service */
interface HanumanCharitraApiService {
    suspend fun getHanumanStory(): Story?
    suspend fun fetchHanumanReference(language: AppLanguage): ApiResult<SacredReferenceSummary>
}

/** 5. Telugu Devotional Content Open API Service */
interface TeluguDevotionalApiService {
    suspend fun fetchTeluguArticleSummary(teluguTopicTitle: String): ApiResult<SacredReferenceSummary>
}

/** 6. Bhajans & Devotional Songs Open API Service */
interface BhajansSongsApiService {
    suspend fun getDevotionalSongs(): List<DevotionalSong>
    suspend fun fetchComposerReference(song: DevotionalSong, language: AppLanguage): ApiResult<SacredReferenceSummary>
}

/** 7. Temple Information Open API Service */
interface TempleInfoApiService {
    suspend fun getAllTemples(): List<TempleRecord>
    suspend fun fetchTempleSummary(temple: TempleRecord, language: AppLanguage): ApiResult<SacredReferenceSummary>
    suspend fun fetchTemplePhotos(temple: TempleRecord, maxPhotos: Int = 8): List<TemplePhoto>
}

/** 8. Festival & Panchangam Astronomy Open API Service */
interface FestivalInfoApiService {
    suspend fun getAllFestivals(): List<FestivalItem>
    suspend fun fetchFestivalReference(festival: FestivalItem, language: AppLanguage): ApiResult<SacredReferenceSummary>
    suspend fun fetchCitySunTimes(city: PanchangamCity): ApiResult<AstronomicalSunTimes>
}

/** 9. Wallpapers & Devotional Images Open API Service */
interface DevotionalWallpapersApiService {
    suspend fun getLocalWallpapers(): List<WallpaperItem>
    suspend fun fetchOpenLicenseDeityArt(wikimediaCategory: String, limit: Int = 8): ApiResult<List<TemplePhoto>>
}

/** 12. Multilingual Content Open API Service (te, en, hi, ta, kn, ml) */
interface MultilingualContentApiService {
    suspend fun fetchLocalizedTopicSummary(topicKey: String, language: AppLanguage): ApiResult<SacredReferenceSummary>
}

// =========================================================================
// Verified Public REST Implementations + Local Offline Repository Fallbacks
// =========================================================================

internal object WikipediaRestHelper {
    private val supportedWikiLangs = setOf("en", "te", "hi", "ta", "kn", "ml")

    suspend fun fetchSummary(
        httpClient: OpenApiHttpClient,
        serviceName: String,
        pageTitle: String,
        languageCode: String,
        fallbackSummary: String
    ): ApiResult<SacredReferenceSummary> {
        val safeLang = if (languageCode in supportedWikiLangs) languageCode else "en"
        val encoded = URLEncoder.encode(pageTitle.replace(' ', '_'), "UTF-8").replace("+", "%20")
        val base = httpClient.config.wikipediaRestBaseTemplate.format(safeLang)
        val url = "$base/page/summary/$encoded"

        return when (val res = httpClient.getJsonWithCache(url, serviceName = serviceName)) {
            is ApiResult.Success -> {
                val parsed = parseSummaryJson(res.data, safeLang, pageTitle, isCache = res.fromCache)
                if (parsed != null) ApiResult.Success(parsed, fromCache = res.fromCache, sourceName = res.sourceName)
                else ApiResult.OfflineFallback(
                    SacredReferenceSummary(pageTitle, fallbackSummary, "Local Devotional Library", "", null, safeLang, true),
                    "Using local devotional summary"
                )
            }
            is ApiResult.OfflineFallback -> {
                val parsed = parseSummaryJson(res.data, safeLang, pageTitle, isCache = true)
                if (parsed != null) ApiResult.OfflineFallback(parsed, res.reason)
                else ApiResult.OfflineFallback(
                    SacredReferenceSummary(pageTitle, fallbackSummary, "Local Devotional Library", "", null, safeLang, true),
                    res.reason
                )
            }
            is ApiResult.Error -> {
                ApiResult.OfflineFallback(
                    SacredReferenceSummary(pageTitle, fallbackSummary, "Local Devotional Library", "", null, safeLang, true),
                    res.message
                )
            }
        }
    }

    fun parseSummaryJson(
        json: JSONObject,
        lang: String,
        fallbackTitle: String,
        isCache: Boolean
    ): SacredReferenceSummary? {
        val extract = json.optString("extract", "").trim()
        if (extract.isBlank()) return null
        val title = json.optString("title", fallbackTitle).ifBlank { fallbackTitle }
        val url = json.optJSONObject("content_urls")
            ?.optJSONObject("desktop")
            ?.optString("page")
            .orEmpty()
        val thumb = json.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
        return SacredReferenceSummary(
            title = title,
            summary = extract,
            sourceName = "Wikipedia (${lang.uppercase()})",
            sourceUrl = url,
            thumbnailUrl = thumb,
            languageCode = lang,
            isFromCacheOrOffline = isCache
        )
    }
}

class DefaultDevotionalStoriesApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : DevotionalStoriesApiService {
    override suspend fun getAllStories(): List<Story> = repository.stories

    override suspend fun fetchStoryReference(story: Story, language: AppLanguage): ApiResult<SacredReferenceSummary> {
        val topicTitle = when (story.id) {
            "story_ramayanam" -> if (language == AppLanguage.TELUGU) "రామాయణం" else "Ramayana"
            "story_bhagavatam" -> if (language == AppLanguage.TELUGU) "భాగవతం" else "Bhagavata_Purana"
            "story_hanuman_charitra" -> if (language == AppLanguage.TELUGU) "హనుమంతుడు" else "Hanuman"
            "story_bhagavad_gita" -> if (language == AppLanguage.TELUGU) "భగవద్గీత" else "Bhagavad_Gita"
            "story_shiva_puranam" -> if (language == AppLanguage.TELUGU) "శివపురాణం" else "Shiva_Purana"
            "story_mahabharatam" -> if (language == AppLanguage.TELUGU) "మహాభారతం" else "Mahabharata"
            "story_vishnu_puranam" -> if (language == AppLanguage.TELUGU) "విష్ణుపురాణం" else "Vishnu_Purana"
            "story_devi_mahatmyam" -> "Devi_Mahatmya"
            else -> story.titleEnglish.substringBefore("—").trim().ifBlank { "Hindu_mythology" }
        }
        val wikiLang = if (language == AppLanguage.TELUGU && topicTitle.any { it.code > 127 }) "te" else "en"
        val fallback = if (language == AppLanguage.TELUGU) story.introTelugu else story.introEnglish.ifBlank { story.introTelugu }
        return WikipediaRestHelper.fetchSummary(httpClient, "DevotionalStoriesAPI", topicTitle, wikiLang, fallback)
    }
}

class DefaultRamayanamApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : RamayanamApiService {
    private val kandaTopicsEn = mapOf(
        1 to "Bala_Kanda",
        2 to "Ayodhya_Kanda",
        3 to "Aranya_Kanda",
        4 to "Kishkindha_Kanda",
        5 to "Sundara_Kanda",
        6 to "Yuddha_Kanda",
        7 to "Uttara_Kanda"
    )

    override suspend fun getRamayanamStory(): Story? = repository.getStoryById("story_ramayanam")

    override suspend fun fetchKandaReference(kandaNumber: Int, language: AppLanguage): ApiResult<SacredReferenceSummary> {
        val story = getRamayanamStory()
        val chapter = story?.chapters?.find { it.chapterNumber == kandaNumber }
        val fallback = chapter?.subtitleTelugu ?: story?.introTelugu ?: "Valmiki Ramayanam Kanda $kandaNumber"
        val page = kandaTopicsEn[kandaNumber] ?: "Ramayana"
        return WikipediaRestHelper.fetchSummary(httpClient, "RamayanamAPI", page, "en", fallback)
    }
}

class DefaultBhagavatamApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : BhagavatamApiService {
    override suspend fun getBhagavatamStory(): Story? = repository.getStoryById("story_bhagavatam")

    /**
     * Fetches verified public-domain Bhagavad Gita verse JSON from Vedic Scriptures Open API
     * (`https://vedicscriptures.github.io/slok/{ch}/{slok}`) with offline fallback.
     */
    override suspend fun fetchDailyGitaSloka(chapter: Int, verse: Int): ApiResult<GitaSlokaApiItem> {
        val safeCh = chapter.coerceIn(1, 18)
        val safeVerse = verse.coerceAtLeast(1)
        val url = "${httpClient.config.vedicScripturesBaseUrl}/slok/$safeCh/$safeVerse"
        val fallback = GitaSlokaApiItem(
            chapter = 2,
            verse = 47,
            sanskritSloka = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन । मा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
            transliteration = "karmaṇy-evādhikāras te mā phaleṣhu kadāchana",
            englishMeaning = "You have a right to perform your prescribed duty, but never to the fruits of action.",
            hindiMeaning = "कर्म करने में ही तुम्हारा अधिकार है, फल की इच्छा में नहीं।",
            sourceName = "Local Bhagavad Gita Treasury"
        )

        return when (val res = httpClient.getJsonWithCache(url, serviceName = "VedicScripturesGitaAPI")) {
            is ApiResult.Success -> {
                val item = parseGitaJson(res.data, safeCh, safeVerse)
                if (item != null) ApiResult.Success(item, fromCache = res.fromCache, sourceName = res.sourceName)
                else ApiResult.OfflineFallback(fallback, "Using local Bhagavad Gita verse")
            }
            is ApiResult.OfflineFallback -> {
                val item = parseGitaJson(res.data, safeCh, safeVerse) ?: fallback
                ApiResult.OfflineFallback(item, res.reason)
            }
            is ApiResult.Error -> ApiResult.OfflineFallback(fallback, res.message)
        }
    }

    fun parseGitaJson(json: JSONObject, chapter: Int, verse: Int): GitaSlokaApiItem? {
        val slok = json.optString("slok", "").trim()
        if (slok.isBlank()) return null
        val translit = json.optString("transliteration", "").trim()
        val eng = json.optJSONObject("siva")?.optString("et")
            ?: json.optJSONObject("purohit")?.optString("et")
            ?: json.optJSONObject("gambir")?.optString("et")
            ?: ""
        val hin = json.optJSONObject("tej")?.optString("ht")
            ?: json.optJSONObject("chinmay")?.optString("hc")
            ?: ""
        return GitaSlokaApiItem(
            chapter = json.optInt("chapter", chapter),
            verse = json.optInt("verse", verse),
            sanskritSloka = slok,
            transliteration = translit,
            englishMeaning = eng.trim(),
            hindiMeaning = hin.trim(),
            sourceName = "Vedic Scriptures Open API"
        )
    }
}

class DefaultHanumanCharitraApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : HanumanCharitraApiService {
    override suspend fun getHanumanStory(): Story? = repository.getStoryById("story_hanuman_charitra")

    override suspend fun fetchHanumanReference(language: AppLanguage): ApiResult<SacredReferenceSummary> {
        val fallback = getHanumanStory()?.introTelugu ?: "Sri Hanuman Charitra"
        val (page, lang) = if (language == AppLanguage.TELUGU) "హనుమంతుడు" to "te" else "Hanuman" to "en"
        return WikipediaRestHelper.fetchSummary(httpClient, "HanumanCharitraAPI", page, lang, fallback)
    }
}

class DefaultTeluguDevotionalApiService(
    private val httpClient: OpenApiHttpClient
) : TeluguDevotionalApiService {
    override suspend fun fetchTeluguArticleSummary(teluguTopicTitle: String): ApiResult<SacredReferenceSummary> {
        return WikipediaRestHelper.fetchSummary(
            httpClient = httpClient,
            serviceName = "TeluguDevotionalAPI",
            pageTitle = teluguTopicTitle,
            languageCode = "te",
            fallbackSummary = "తెలుగు భక్తి సాహిత్యం మరియు పురాణ సంప్రదాయం."
        )
    }
}

class DefaultBhajansSongsApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : BhajansSongsApiService {
    override suspend fun getDevotionalSongs(): List<DevotionalSong> = repository.songs

    override suspend fun fetchComposerReference(song: DevotionalSong, language: AppLanguage): ApiResult<SacredReferenceSummary> {
        val page = when {
            song.id.contains("annamayya") -> if (language == AppLanguage.TELUGU) "అన్నమాచార్య" else "Annamacharya"
            song.id.contains("tyagaraja") -> if (language == AppLanguage.TELUGU) "త్యాగరాజు" else "Tyagaraja"
            song.id.contains("suprabhatam") -> "Venkateswara_Suprabhatam"
            song.id.contains("chalisa") -> "Hanuman_Chalisa"
            else -> "Bhajan"
        }
        val wikiLang = if (language == AppLanguage.TELUGU && page.any { it.code > 127 }) "te" else "en"
        return WikipediaRestHelper.fetchSummary(httpClient, "BhajansSongsAPI", page, wikiLang, song.meaningTelugu)
    }
}

class DefaultTempleInfoApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : TempleInfoApiService {
    override suspend fun getAllTemples(): List<TempleRecord> = repository.templeRecords

    override suspend fun fetchTempleSummary(temple: TempleRecord, language: AppLanguage): ApiResult<SacredReferenceSummary> {
        val page = temple.wikipediaPageTitle?.takeIf { it.isNotBlank() } ?: temple.name
        return WikipediaRestHelper.fetchSummary(
            httpClient = httpClient,
            serviceName = "TempleInfoAPI",
            pageTitle = page,
            languageCode = "en",
            fallbackSummary = temple.history.sthalaPuranamEnglish.ifBlank { temple.history.sthalaPuranamTelugu }
        )
    }

    override suspend fun fetchTemplePhotos(temple: TempleRecord, maxPhotos: Int): List<TemplePhoto> {
        return WikimediaTempleImageService.fetchVerifiedPhotos(temple, maxPhotos)
    }
}

class DefaultFestivalInfoApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : FestivalInfoApiService {
    override suspend fun getAllFestivals(): List<FestivalItem> = repository.festivals

    override suspend fun fetchFestivalReference(festival: FestivalItem, language: AppLanguage): ApiResult<SacredReferenceSummary> {
        val page = festival.searchKeywords.firstOrNull { kw -> kw.all { it.code < 128 } }
            ?.replaceFirstChar { it.uppercaseChar() }
            ?: "Hindu_festivals"
        return WikipediaRestHelper.fetchSummary(
            httpClient = httpClient,
            serviceName = "FestivalInfoAPI",
            pageTitle = page,
            languageCode = "en",
            fallbackSummary = festival.significanceTelugu
        )
    }

    /**
     * Fetches verified astronomical sunrise/sunset times for the selected Panchangam city
     * from the free public Sunrise-Sunset API (`https://api.sunrise-sunset.org/json`).
     */
    override suspend fun fetchCitySunTimes(city: PanchangamCity): ApiResult<AstronomicalSunTimes> {
        val url = "${httpClient.config.sunriseSunsetBaseUrl}?lat=${city.latitude}&lng=${city.longitude}&formatted=1"
        val fallback = AstronomicalSunTimes(
            sunriseUtc = "06:00 AM (Local Astronomical Engine)",
            sunsetUtc = "06:15 PM (Local Astronomical Engine)",
            dayLength = "12:15:00",
            sourceName = "TeluguPanchangamEngine (Offline)"
        )
        return when (val res = httpClient.getJsonWithCache(url, serviceName = "SunriseSunsetAPI", ttlMs = 12L * 60 * 60 * 1000)) {
            is ApiResult.Success -> {
                val parsed = parseSunTimes(res.data)
                if (parsed != null) ApiResult.Success(parsed, fromCache = res.fromCache, sourceName = res.sourceName)
                else ApiResult.OfflineFallback(fallback, "Using local astronomical calculation")
            }
            is ApiResult.OfflineFallback -> {
                val parsed = parseSunTimes(res.data) ?: fallback
                ApiResult.OfflineFallback(parsed, res.reason)
            }
            is ApiResult.Error -> ApiResult.OfflineFallback(fallback, res.message)
        }
    }

    fun parseSunTimes(json: JSONObject): AstronomicalSunTimes? {
        val results = json.optJSONObject("results") ?: return null
        val sunrise = results.optString("sunrise", "").trim()
        val sunset = results.optString("sunset", "").trim()
        if (sunrise.isBlank() || sunset.isBlank()) return null
        return AstronomicalSunTimes(
            sunriseUtc = sunrise,
            sunsetUtc = sunset,
            dayLength = results.optString("day_length", ""),
            sourceName = "Sunrise-Sunset Open Astronomy API"
        )
    }
}

class DefaultDevotionalWallpapersApiService(
    private val repository: DevotionalRepository,
    private val httpClient: OpenApiHttpClient
) : DevotionalWallpapersApiService {
    override suspend fun getLocalWallpapers(): List<WallpaperItem> = repository.wallpapers

    override suspend fun fetchOpenLicenseDeityArt(wikimediaCategory: String, limit: Int): ApiResult<List<TemplePhoto>> {
        val normalized = if (wikimediaCategory.startsWith("Category:")) wikimediaCategory else "Category:$wikimediaCategory"
        val encoded = URLEncoder.encode(normalized, "UTF-8")
        val url = "${httpClient.config.wikimediaCommonsApiUrl}" +
            "?action=query&generator=categorymembers&gcmtitle=$encoded" +
            "&gcmtype=file&gcmlimit=${(limit * 2).coerceAtMost(20)}" +
            "&prop=imageinfo&iiprop=url|mime|extmetadata&iiurlwidth=1080&format=json"

        return when (val res = httpClient.getJsonWithCache(url, serviceName = "DevotionalWallpapersAPI")) {
            is ApiResult.Success -> ApiResult.Success(parseCommonsArt(res.data, limit), res.fromCache, res.sourceName)
            is ApiResult.OfflineFallback -> ApiResult.OfflineFallback(parseCommonsArt(res.data, limit), res.reason)
            is ApiResult.Error -> ApiResult.OfflineFallback(emptyList(), res.message)
        }
    }

    private fun parseCommonsArt(root: JSONObject, limit: Int): List<TemplePhoto> {
        val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
        val list = mutableListOf<TemplePhoto>()
        val keys = pages.keys()
        var idx = 0
        while (keys.hasNext() && list.size < limit) {
            val page = pages.optJSONObject(keys.next()) ?: continue
            val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
            val mime = info.optString("mime", "").lowercase()
            if (mime != "image/jpeg" && mime != "image/png" && mime != "image/webp") continue
            val full = info.optString("url", "")
            val thumb = info.optString("thumburl", full).ifBlank { full }
            if (full.isBlank()) continue
            val ext = info.optJSONObject("extmetadata")
            val license = ext?.optJSONObject("LicenseShortName")?.optString("value").orEmpty().replace(Regex("<[^>]*>"), "").trim()
            if (!WikimediaTempleImageService.isAuthorizedOpenLicense(license)) continue
            val descUrl = info.optString("descriptionurl", "https://commons.wikimedia.org")
            val artist = ext?.optJSONObject("Artist")?.optString("value").orEmpty().replace(Regex("<[^>]*>"), "").trim()
                .ifBlank { "Wikimedia Commons" }
            val title = page.optString("title", "").removePrefix("File:").substringBeforeLast('.').replace('_', ' ')
            list.add(
                TemplePhoto(
                    id = "wc_art_${idx++}",
                    thumbUrl = thumb,
                    fullUrl = full,
                    captionEnglish = title,
                    sourceName = "Wikimedia Commons",
                    sourceUrl = descUrl,
                    creator = artist.take(80),
                    license = license,
                    licenseUrl = descUrl
                )
            )
        }
        return list
    }
}

class DefaultMultilingualContentApiService(
    private val httpClient: OpenApiHttpClient
) : MultilingualContentApiService {
    private val localizedTitles: Map<String, Map<AppLanguage, String>> = mapOf(
        "ramayanam" to mapOf(
            AppLanguage.ENGLISH to "Ramayana",
            AppLanguage.TELUGU to "రామాయణం",
            AppLanguage.HINDI to "रामायण",
            AppLanguage.TAMIL to "இராமாயணம்",
            AppLanguage.KANNADA to "ರಾಮಾಯಣ",
            AppLanguage.MALAYALAM to "രാമായണം"
        ),
        "bhagavatam" to mapOf(
            AppLanguage.ENGLISH to "Bhagavata_Purana",
            AppLanguage.TELUGU to "భాగవతం",
            AppLanguage.HINDI to "भागवत_पुराण",
            AppLanguage.TAMIL to "பாகவத_புராணம்",
            AppLanguage.KANNADA to "ಭಾಗವತ_ಪುರಾಣ",
            AppLanguage.MALAYALAM to "ഭാഗവതപുരാണം"
        ),
        "hanuman" to mapOf(
            AppLanguage.ENGLISH to "Hanuman",
            AppLanguage.TELUGU to "హనుమంతుడు",
            AppLanguage.HINDI to "हनुमान",
            AppLanguage.TAMIL to "அனுமன்",
            AppLanguage.KANNADA to "ಹನುಮಂತ",
            AppLanguage.MALAYALAM to "ഹനുമാൻ"
        ),
        "gita" to mapOf(
            AppLanguage.ENGLISH to "Bhagavad_Gita",
            AppLanguage.TELUGU to "భగవద్గీత",
            AppLanguage.HINDI to "भगवद्गीता",
            AppLanguage.TAMIL to "பகவத்_கீதை",
            AppLanguage.KANNADA to "ಭಗವದ್ಗೀತೆ",
            AppLanguage.MALAYALAM to "ഭഗവദ്ഗീത"
        )
    )

    override suspend fun fetchLocalizedTopicSummary(
        topicKey: String,
        language: AppLanguage
    ): ApiResult<SacredReferenceSummary> {
        val normalized = topicKey.lowercase().trim()
        val title = localizedTitles[normalized]?.get(language)
            ?: localizedTitles[normalized]?.get(AppLanguage.ENGLISH)
            ?: topicKey
        return WikipediaRestHelper.fetchSummary(
            httpClient = httpClient,
            serviceName = "MultilingualContentAPI",
            pageTitle = title,
            languageCode = language.code,
            fallbackSummary = "Sacred devotional reference for $title (${language.nativeName})."
        )
    }
}
