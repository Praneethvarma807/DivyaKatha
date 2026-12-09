package com.example

import com.example.api.ApiResult
import com.example.api.DefaultCloudTtsApiService
import com.example.api.InMemoryApiCacheStore
import com.example.api.OpenApiConfig
import com.example.api.OpenApiHttpClient
import com.example.data.BalalaBhaktiCatalog
import com.example.data.DevotionalExtrasCatalog
import com.example.data.SongLibrary
import com.example.data.StoryCatalogExpanded
import com.example.data.local.ApiCacheEntity
import com.example.data.local.DivyaKathaluDatabase
import com.example.model.AppLanguage
import com.example.model.BottomNavTab
import com.example.service.LanguageService
import com.example.service.MultilingualSearchService
import com.example.service.TeluguPanchangamEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Production verification suite covering:
 * - Open API client caching, offline stale-cache fallback, and secret placeholder safety
 * - Room v8->v9 non-destructive migration metadata
 * - Complete Story & Episode catalog integrity (Ramayanam 7 Kandas, Bhagavatam 12 Skandhas,
 *   Hanuman Charitra 5 parts / 48 episodes, Balala Bhakti, Drushya Kathalu)
 * - Complete 18-song catalog & raw MP3 mapping integrity
 * - 6-language localization & 4-tab bottom navigation invariants
 * - Multilingual transliteration search & Telugu Panchangam engine stability
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DivyaKathaluProductionUnitTest {

    @Test
    fun `OpenApiConfig rejects placeholder secret and enforces safe production defaults`() {
        val config = OpenApiConfig()
        assertTrue(config.connectTimeoutSec in 5L..30L)
        assertTrue(config.readTimeoutSec in 5L..30L)
        assertTrue(config.maxRetries >= 1)
        assertTrue(config.defaultCacheTtlMs >= 60_000L)
        // Default build without injected user secret must never treat placeholder as active key
        assertNull(config.resolveOptionalOpenAiApiKey())
        assertFalse(config.isOpenAiConfigured)
    }

    @Test
    fun `OpenApiHttpClient serves fresh cache without hitting network`() = runBlocking {
        val cache = InMemoryApiCacheStore()
        val url = "https://en.wikipedia.org/api/rest_v1/page/summary/Ramayana"
        val now = System.currentTimeMillis()
        cache.put(
            ApiCacheEntity(
                cacheKey = url,
                serviceName = "RamayanamAPI",
                payloadJson = """{"title":"Ramayana","extract":"Ancient Sanskrit epic."}""",
                cachedAt = now,
                expiresAt = now + 600_000L
            )
        )
        val client = OpenApiHttpClient(
            cacheStore = cache,
            isOnlineProvider = { false }
        )

        val result = client.getJsonWithCache(url = url, serviceName = "RamayanamAPI")
        assertTrue("Expected cached Success even while offline", result is ApiResult.Success<*>)
        val success = result as ApiResult.Success
        assertTrue(success.fromCache)
        assertEquals("Ramayana", success.data.optString("title"))
    }

    @Test
    fun `OpenApiHttpClient returns stale cache fallback when offline and expired`() = runBlocking {
        val cache = InMemoryApiCacheStore()
        val url = "https://vedicscriptures.github.io/slok/2/47"
        val past = System.currentTimeMillis() - 10_000L
        cache.put(
            ApiCacheEntity(
                cacheKey = url,
                serviceName = "BhagavatamAPI",
                payloadJson = """{"chapter":2,"verse":47,"slok":"Karmanye Vadhikaraste"}""",
                cachedAt = past - 60_000L,
                expiresAt = past
            )
        )
        val client = OpenApiHttpClient(
            cacheStore = cache,
            isOnlineProvider = { false }
        )

        val result = client.getJsonWithCache(url = url, serviceName = "BhagavatamAPI")
        assertTrue("Expected OfflineFallback from stale cache", result is ApiResult.OfflineFallback<*>)
        val fallback = result as ApiResult.OfflineFallback
        assertEquals(2, fallback.data.optInt("chapter"))
        assertEquals(47, fallback.data.optInt("verse"))
    }

    @Test
    fun `OpenApiHttpClient returns graceful Error when offline with no cached response`() = runBlocking {
        val client = OpenApiHttpClient(
            cacheStore = InMemoryApiCacheStore(),
            isOnlineProvider = { false }
        )
        val result = client.getJsonWithCache(
            url = "https://example.invalid/offline-test",
            serviceName = "TestService"
        )
        assertTrue("Expected graceful ApiResult.Error when offline without cache", result is ApiResult.Error)
        assertTrue((result as ApiResult.Error).message.contains("No internet", ignoreCase = true))
    }

    @Test
    fun `CloudTtsApiService reports capability accurately across all 6 languages`() {
        val ttsApi = DefaultCloudTtsApiService(OpenApiConfig())
        AppLanguage.entries.forEach { lang ->
            val installed = ttsApi.describeCapability(lang, isDeviceVoiceInstalled = true)
            assertTrue(installed.isOfflineAvailable)
            assertTrue(installed.fallbackHint.contains("ready offline", ignoreCase = true))

            val missing = ttsApi.describeCapability(lang, isDeviceVoiceInstalled = false)
            assertFalse(missing.isOfflineAvailable)
            assertTrue(missing.fallbackHint.isNotBlank())
        }
    }

    @Test
    fun `Room MIGRATION_8_9 preserves non-destructive version range`() {
        assertEquals(8, DivyaKathaluDatabase.MIGRATION_8_9.startVersion)
        assertEquals(9, DivyaKathaluDatabase.MIGRATION_8_9.endVersion)
    }

    @Test
    fun `Story catalog preserves Ramayanam 7 Kandas, Bhagavatam 12 Skandhas, Hanuman Charitra 48 episodes, and Balala Bhakti`() {
        val stories = StoryCatalogExpanded.allStories
        assertTrue("Expected comprehensive story library", stories.size >= 15)

        val ramayanam = stories.find { it.id == "story_ramayanam" }
        assertNotNull("Ramayanam must exist", ramayanam)
        assertEquals("Ramayanam must have 7 Kandas", 7, ramayanam!!.chapters.size)

        val bhagavatam = stories.find { it.id == "story_bhagavatam" }
        assertNotNull("Bhagavatam must exist", bhagavatam)
        assertEquals("Bhagavatam must have 12 Skandhas", 12, bhagavatam!!.chapters.size)

        val hanuman = stories.find { it.id == "story_hanuman_charitra" }
        assertNotNull("Hanuman Charitra must exist", hanuman)
        assertEquals("Hanuman Charitra must have 5 parts", 5, hanuman!!.chapters.size)
        val hanumanEpisodes = hanuman.chapters.sumOf { it.episodes.size }
        assertEquals("Hanuman Charitra must have 48 episodes", 48, hanumanEpisodes)

        assertTrue("Balala Bhakti must have at least 12 stories", BalalaBhaktiCatalog.stories.size >= 12)

        stories.forEach { story ->
            assertTrue("Story ${story.id} must have chapters", story.chapters.isNotEmpty())
            story.chapters.forEach { ch ->
                assertTrue("Chapter ${ch.id} must have episodes", ch.episodes.isNotEmpty())
                ch.episodes.forEach { ep ->
                    assertTrue("Episode ${ep.id} must have Telugu text", ep.paragraphsTelugu.isNotEmpty())
                }
            }
        }
    }

    @Test
    fun `SongLibrary maps every devotional song to a non-zero bundled raw MP3 resource`() {
        val songs = SongLibrary.hydrateWithBundledAudio(DevotionalExtrasCatalog.devotionalSongs)
        assertEquals("All 18 devotional songs must be preserved", 18, songs.size)
        songs.forEach { song ->
            val rawRes = SongLibrary.songRawResources[song.id]
            assertNotNull("Song ${song.id} must have raw resource mapping", rawRes)
            assertTrue("Song ${song.id} raw resource ID must be valid", rawRes != 0)
            assertTrue("Song ${song.id} must have hydrated audioUrl", !song.audioUrl.isNullOrBlank())
            assertTrue("Song ${song.id} must have Telugu lyrics", song.lyricsTelugu.isNotEmpty())
        }
    }

    @Test
    fun `Bottom navigation has strictly 4 tabs and all 6 languages are complete`() {
        assertEquals(
            listOf(BottomNavTab.HOME, BottomNavTab.STORIES, BottomNavTab.SONGS, BottomNavTab.BHAKTI),
            BottomNavTab.entries
        )
        assertEquals(6, AppLanguage.entries.size)
        AppLanguage.entries.forEach { lang ->
            val strings = LanguageService.stringsFor(lang)
            assertTrue(strings.appTitle.isNotBlank())
            assertTrue(strings.navHome.isNotBlank())
            assertTrue(strings.navStories.isNotBlank())
            assertTrue(strings.navSongs.isNotBlank())
            assertTrue(strings.navBhakti.isNotBlank())
        }
    }

    @Test
    fun `Multilingual search matches English and Telugu queries reliably`() {
        val allStories = StoryCatalogExpanded.allStories
        val allSongs = DevotionalExtrasCatalog.devotionalSongs

        val ramaResult = MultilingualSearchService.search(
            rawQuery = "Rama",
            stories = allStories,
            songs = allSongs,
            mantras = emptyList(),
            temples = emptyList(),
            festivals = emptyList()
        )
        assertTrue("Rama query must return stories", ramaResult.stories.isNotEmpty())
        assertTrue("Rama query must return songs", ramaResult.songs.isNotEmpty())

        val hanumanResult = MultilingualSearchService.search(
            rawQuery = "Anjaneya",
            stories = allStories,
            songs = allSongs,
            mantras = emptyList(),
            temples = emptyList(),
            festivals = emptyList()
        )
        assertTrue(
            "Anjaneya query must match Hanuman stories",
            hanumanResult.stories.any { it.id == "story_hanuman_charitra" }
        )
    }

    @Test
    fun `TeluguPanchangamEngine calculates valid output for all supported cities`() {
        val now = System.currentTimeMillis()
        assertTrue(TeluguPanchangamEngine.supportedCities.isNotEmpty())
        TeluguPanchangamEngine.supportedCities.forEach { city ->
            val data = TeluguPanchangamEngine.calculate(now, city)
            assertTrue(data.tithiTelugu.isNotBlank())
            assertTrue(data.nakshatramTelugu.isNotBlank())
            assertTrue(data.vaaramTelugu.isNotBlank())
            assertTrue(data.sunriseTime.isNotBlank())
            assertTrue(data.sunsetTime.isNotBlank())
        }
    }
}
