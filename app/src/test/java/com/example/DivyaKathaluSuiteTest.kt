package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.DevotionalRepository
import com.example.data.StoryCatalogExpanded
import com.example.data.local.DivyaKathaluDatabase
import com.example.data.local.UserSettingsEntity
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.model.AudioPlaybackTrack
import com.example.service.LanguageService
import com.example.service.MultilingualSearchService
import com.example.service.MusicPlaybackService
import com.example.service.MusicRepeatMode
import com.example.service.RecommendationService
import com.example.service.StoryNarrationService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DivyaKathaluSuiteTest {

    private lateinit var context: Context
    private lateinit var db: DivyaKathaluDatabase
    private lateinit var repository: DevotionalRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DivyaKathaluDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DevotionalRepository(db.devotionalDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    // 1. Six-language i18n dictionary & persistent Room language switching
    @Test
    fun `all six languages have complete distinct UI labels and persist in Room`() = runBlocking {
        val navHomes = mutableSetOf<String>()
        AppLanguage.entries.forEach { lang ->
            val strings = LanguageService.stringsFor(lang)
            assertEquals(lang, strings.language)
            assertTrue(strings.appTitle.isNotBlank())
            assertTrue(strings.navHome.isNotBlank())
            assertTrue(strings.navStories.isNotBlank())
            assertTrue(strings.navSongs.isNotBlank())
            assertTrue(strings.navSearch.isNotBlank())
            assertTrue(strings.navFavorites.isNotBlank())
            assertTrue(strings.audioNotAvailableTitle.isNotBlank())
            navHomes.add(strings.navHome)
        }
        assertEquals(6, AppLanguage.entries.size)
        assertTrue("Expected distinct localized Home labels", navHomes.size >= 5)

        // Persist language change to Room and verify readback
        val initial = repository.userSettings.first()
        assertEquals("te", initial.selectedLanguageCode)

        repository.updateSelectedLanguage(initial, AppLanguage.HINDI)
        val afterHindi = repository.userSettings.first()
        assertEquals("hi", afterHindi.selectedLanguageCode)

        repository.updateSelectedLanguage(afterHindi, AppLanguage.TAMIL)
        val afterTamil = repository.userSettings.first()
        assertEquals("ta", afterTamil.selectedLanguageCode)
    }

    // 2. Multilingual & Transliteration Search Tests (all required keywords + Indian scripts)
    @Test
    fun `multilingual search handles Siva Shiva Rama Ram Hanuman Anjaneya Krishna Lakshmi Ganesha`() {
        val siva = repository.searchAll("Siva")
        val shiva = repository.searchAll("Shiva")
        assertTrue("Siva should match Shiva Puranam", siva.stories.any { it.id == "story_shiva_puranam" })
        assertTrue("Shiva should match Shiva Puranam", shiva.stories.any { it.id == "story_shiva_puranam" })
        assertTrue("Siva should match Shiva songs", siva.songs.isNotEmpty())
        assertTrue("Siva should match Shiva mantras", siva.mantras.isNotEmpty())

        val rama = repository.searchAll("Rama")
        val ram = repository.searchAll("Ram")
        assertTrue("Rama should match Ramayanam", rama.stories.any { it.id == "story_ramayanam" })
        assertTrue("Ram should match Ramayanam", ram.stories.any { it.id == "story_ramayanam" })

        val hanuman = repository.searchAll("Hanuman")
        val anjaneya = repository.searchAll("Anjaneya")
        assertTrue("Hanuman should match Hanuman Charitra", hanuman.stories.any { it.id == "story_hanuman_charitra" })
        assertTrue("Anjaneya should match Hanuman Charitra", anjaneya.stories.any { it.id == "story_hanuman_charitra" })

        val krishna = repository.searchAll("Krishna")
        assertTrue("Krishna should match Krishna Leelalu or Gita", krishna.stories.any { it.id == "story_krishna_leelalu" || it.id == "story_bhagavad_gita" })

        val lakshmi = repository.searchAll("Lakshmi")
        assertTrue("Lakshmi should match Lakshmi/Devi stories", lakshmi.stories.any { it.id == "story_lakshmi_kathalu" || it.id == "story_devi_mahatmyam" })

        val ganesha = repository.searchAll("Ganesha")
        assertTrue("Ganesha should match Ganesha stories", ganesha.stories.any { it.id == "story_ganesha_kathalu" })

        // Cross-script Indian language queries
        assertTrue(repository.searchAll("శివ").stories.any { it.id == "story_shiva_puranam" })
        assertTrue(repository.searchAll("राम").stories.any { it.id == "story_ramayanam" })
        assertTrue(repository.searchAll("ஹனுமான்").stories.any { it.id == "story_hanuman_charitra" })
        assertTrue(repository.searchAll("ಕೃಷ್ಣ").stories.isNotEmpty())
        assertTrue(repository.searchAll("ലക്ഷ്മി").stories.isNotEmpty())

        // Deduplication check
        assertEquals(siva.stories.size, siva.stories.map { it.id }.toSet().size)
        assertEquals(rama.songs.size, rama.songs.map { it.id }.toSet().size)
        assertTrue(MultilingualSearchService.suggestionsFor("Han").any { it.equals("Hanuman", ignoreCase = true) })
    }

    // 3. Real Music Player: Honest Audio Unavailable state, NEVER invokes TTS, NEVER fakes progress
    @Test
    fun `music playback service honestly reports Audio Not Available when audioUrl is null and never fakes playback`() {
        val musicService = MusicPlaybackService(context)
        try {
            val songWithoutAudio = repository.songs.first()
            assertFalse("Default catalog song should have no fake external MP3 URL", musicService.hasPlayableAudio(songWithoutAudio))

            musicService.playSong(songWithoutAudio, repository.songs)
            val state = musicService.state.value
            assertEquals(songWithoutAudio.id, state.currentSong?.id)
            assertTrue("Must flag isAudioUnavailable=true when no real audio source exists", state.isAudioUnavailable)
            assertFalse("Must NEVER pretend isPlaying=true without real audio", state.isPlaying)
            assertEquals(0L, state.durationMs)
            assertEquals(0L, state.currentPositionMs)

            // Shuffle, repeat, and volume controls update deterministically
            assertFalse(state.shuffleEnabled)
            musicService.toggleShuffle()
            assertTrue(musicService.state.value.shuffleEnabled)

            assertEquals(MusicRepeatMode.OFF, musicService.state.value.repeatMode)
            musicService.cycleRepeatMode()
            assertEquals(MusicRepeatMode.ALL, musicService.state.value.repeatMode)
            musicService.cycleRepeatMode()
            assertEquals(MusicRepeatMode.ONE, musicService.state.value.repeatMode)
            musicService.cycleRepeatMode()
            assertEquals(MusicRepeatMode.OFF, musicService.state.value.repeatMode)

            musicService.setVolume(0.6f)
            assertEquals(0.6f, musicService.state.value.volume, 0.01f)
            musicService.setVolume(2.5f)
            assertEquals(1.0f, musicService.state.value.volume, 0.01f)

            musicService.dismiss()
            assertEquals(null, musicService.state.value.currentSong)
        } finally {
            musicService.release()
        }
    }

    // 4. Story Narration Service: Empty-track error handling, speed clamping, mutual exclusion callback
    @Test
    fun `story narration service handles empty tracks with clear error and respects speed clamping`() {
        var mutualExclusionTriggered = false
        val narrationService = StoryNarrationService(
            context = context,
            onWillStartPlayback = { mutualExclusionTriggered = true }
        )
        try {
            val emptyTrack = AudioPlaybackTrack(
                id = "empty_test",
                itemType = "story",
                titleTelugu = "Empty",
                subtitleTelugu = "Test",
                sentences = emptyList(),
                imageRes = repository.stories.first().imageRes
            )
            narrationService.playTrack(emptyTrack)
            val errState = narrationService.state.value
            assertNotNull("Empty track should produce an explicit error message", errState.errorMessage)
            assertFalse(errState.isPlaying)

            narrationService.setPlaybackSpeed(3.5f)
            assertEquals(2.0f, narrationService.state.value.playbackSpeed, 0.01f)
            narrationService.setPlaybackSpeed(0.1f)
            assertEquals(0.75f, narrationService.state.value.playbackSpeed, 0.01f)

            val validTrack = AudioPlaybackTrack(
                id = "valid_test",
                itemType = "story",
                titleTelugu = "శ్రీమద్ రామాయణం",
                subtitleTelugu = "బాలకాండం",
                sentences = listOf("శ్రీరామ జయం."),
                imageRes = repository.stories.first().imageRes
            )
            narrationService.playTrack(validTrack)
            assertTrue("Mutual exclusion hook must trigger before story playback", mutualExclusionTriggered)
            assertEquals("valid_test", narrationService.state.value.currentTrack?.id)
        } finally {
            narrationService.release()
        }
    }

    // 5. Expanded Story Library preservation & Metadata-based Recommendations
    @Test
    fun `expanded catalog preserves all classics and adds traditional stories with accurate recommendations`() {
        val stories = StoryCatalogExpanded.allStories
        val ids = stories.map { it.id }.toSet()

        // Existing classics preserved
        assertTrue(ids.contains("story_ramayanam"))
        assertTrue(ids.contains("story_bhagavatam"))
        assertTrue(ids.contains("story_hanuman_charitra"))
        assertTrue(ids.contains("story_shiva_puranam"))

        val ramayanam = stories.first { it.id == "story_ramayanam" }
        assertEquals("Ramayanam must keep all 7 Kandas", 7, ramayanam.chapters.size)

        val bhagavatam = stories.first { it.id == "story_bhagavatam" }
        assertEquals("Bhagavatam must keep all 12 Skandhas", 12, bhagavatam.chapters.size)

        val hanuman = stories.first { it.id == "story_hanuman_charitra" }
        assertEquals("Hanuman Charitra must keep 5 Parts", 5, hanuman.chapters.size)
        assertEquals("Hanuman Charitra must keep 48 Episodes", 48, hanuman.chapters.sumOf { it.episodes.size })

        // New expanded stories verified
        listOf(
            "story_vishnu_puranam",
            "story_lakshmi_kathalu",
            "story_prahlada_charitra",
            "story_dhruva_charitra",
            "story_markandeya_charitra",
            "story_alwar_charitra",
            "story_nayanmar_charitra",
            "story_venkateswara",
            "story_subramanya_kathalu",
            "story_navagraha_kathalu",
            "story_sai_baba_kathalu"
        ).forEach { expectedId ->
            assertTrue("Missing expanded story $expectedId", ids.contains(expectedId))
        }

        // Recommendation accuracy check
        val shivaStory = stories.first { it.id == "story_shiva_puranam" }
        val shivaRecs = RecommendationService.recommendForStory(shivaStory, stories, repository.songs, repository.mantras)
        assertTrue("Shiva Puranam should recommend related Shiva/Ganesha/Subrahmanya stories", shivaRecs.relatedStories.isNotEmpty())
        assertFalse("Must never recommend the same story to itself", shivaRecs.relatedStories.any { it.id == shivaStory.id })
        assertTrue("Shiva Puranam should recommend Shiva/related songs", shivaRecs.relatedSongs.isNotEmpty())
        assertTrue("Shiva Puranam should recommend Shiva mantras", shivaRecs.relatedMantras.isNotEmpty())
    }

    // 6. Full Playlist CRUD (Create, Rename, Add, Reorder, Remove, Delete) & Multi-type Favorites
    @Test
    fun `playlist CRUD and multi-type favorites persist cleanly in Room`() = runBlocking {
        val songIds = repository.songs.take(3).map { it.id }
        assertEquals(3, songIds.size)

        repository.createPlaylist("Morning Bhajans", listOf(songIds[0]))
        var list = repository.playlists.first()
        assertEquals(1, list.size)
        assertEquals("Morning Bhajans", list.first().nameTelugu)

        // Rename
        repository.renamePlaylist(list.first(), "Suprabhatam Playlist")
        list = repository.playlists.first()
        assertEquals("Suprabhatam Playlist", list.first().nameTelugu)

        // Add remaining 2 songs
        repository.addSongToPlaylist(list.first(), songIds[1])
        list = repository.playlists.first()
        repository.addSongToPlaylist(list.first(), songIds[2])
        list = repository.playlists.first()
        assertEquals(songIds, list.first().songIdsCsv.split(",").filter { it.isNotBlank() })

        // Reorder song 0 -> index 2
        repository.reorderSongInPlaylist(list.first(), 0, 2)
        list = repository.playlists.first()
        assertEquals(listOf(songIds[1], songIds[2], songIds[0]), list.first().songIdsCsv.split(",").filter { it.isNotBlank() })

        // Remove middle song
        repository.removeSongFromPlaylist(list.first(), songIds[2])
        list = repository.playlists.first()
        assertEquals(listOf(songIds[1], songIds[0]), list.first().songIdsCsv.split(",").filter { it.isNotBlank() })

        // Delete playlist
        repository.deletePlaylist(list.first().id)
        assertTrue(repository.playlists.first().isEmpty())

        // Favorites across Story, Episode, Song, Sloka
        repository.toggleFavorite("story_ramayanam", "story", "శ్రీమద్ రామాయణం", "ఇతిహాసం", currentlyFavorite = false)
        repository.toggleFavorite("ep_story_ramayanam_ram_bala_1", "episode", "శ్రీరామ జననం", "శ్రీమద్ రామాయణం", currentlyFavorite = false, parentStoryId = "story_ramayanam")
        repository.toggleFavorite(songIds[0], "song", "భజన", "అన్నమయ్య", currentlyFavorite = false)
        repository.toggleFavorite("mantra_shiva", "sloka", "పంచాక్షరి", "ఓం నమః శివాయ", currentlyFavorite = false)

        val favs = repository.favorites.first()
        assertEquals(4, favs.size)
        assertEquals(setOf("story", "episode", "song", "sloka"), favs.map { it.itemType }.toSet())
    }

    // 7. Zero Firebase Authentication Verification
    @Test
    fun `firebase authentication SDK is completely absent from runtime classpath`() {
        val firebaseAuthPresent = try {
            Class.forName("com.google.firebase.auth.FirebaseAuth")
            true
        } catch (_: ClassNotFoundException) {
            false
        }
        assertFalse("FirebaseAuth must NOT be bundled or present in the application", firebaseAuthPresent)
    }

    // 8. TempleDetail Route & Repository Temple Lookup Verification
    @Test
    fun `temple detail lookup resolves all catalog temples and handles unknown ids cleanly`() = runBlocking {
        assertTrue("Temple catalog must not be empty", repository.temples.isNotEmpty())
        repository.temples.forEach { temple ->
            val found = repository.getTempleById(temple.id)
            assertNotNull("Expected temple ${temple.id} to resolve via getTempleById", found)
            assertEquals(temple.nameTelugu, found?.nameTelugu)
            val route = AppRoute.TempleDetail(temple.id)
            assertEquals(temple.id, route.templeId)
            assertEquals("temple_detail", route.routeId)
        }
        assertEquals(null, repository.getTempleById("non_existent_temple_id"))

        val firstTemple = repository.temples.first()
        repository.toggleFavorite(
            itemId = firstTemple.id,
            itemType = "temple",
            titleTelugu = firstTemple.nameTelugu,
            subtitleTelugu = firstTemple.locationTelugu,
            currentlyFavorite = false
        )
        assertTrue(repository.favorites.first().any { it.itemId == firstTemple.id && it.itemType == "temple" })
    }
}
