package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BhakthiCategory
import com.example.data.BhakthiSadhanaiCatalog
import com.example.data.DeityGalleryCatalog
import com.example.data.DevotionalRepository
import com.example.data.SadhanaiCategory
import com.example.data.SadhanaiPracticeType
import com.example.data.SongLibrary
import com.example.data.StoryCatalogExpanded
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.DivyaKathaluDatabase
import com.example.data.local.PrayerJournalEntryEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.local.VrathamRecordEntity
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.model.AudioPlaybackTrack
import com.example.model.BottomNavTab
import com.example.model.SongCategory
import com.example.service.ActiveAudioChannel
import com.example.service.AuthResult
import com.example.service.AuthService
import com.example.service.FirebaseAIService
import com.example.service.GlobalAudioController
import com.example.service.GlobalAudioStatus
import com.example.service.LanguageService
import com.example.service.MultilingualSearchService
import com.example.service.MusicPlaybackService
import com.example.service.MusicRepeatMode
import com.example.service.PasswordStrength
import com.example.service.RecommendationService
import com.example.service.StoryNarrationService
import com.example.service.StoryPlaybackStatus
import com.example.ui.components.DevotionalGuideCatalog
import com.example.ui.components.DevotionalToolsCatalog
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
            assertTrue(strings.navBhakti.isNotBlank())
            assertTrue(strings.navSearch.isNotBlank())
            assertTrue(strings.navFavorites.isNotBlank())
            assertTrue(strings.audioNotAvailableTitle.isNotBlank())
            navHomes.add(strings.navHome)
        }
        assertEquals(
            listOf(BottomNavTab.HOME, BottomNavTab.STORIES, BottomNavTab.SONGS, BottomNavTab.BHAKTI),
            BottomNavTab.entries
        )
        assertEquals(6, AppLanguage.entries.size)
        assertTrue("Expected distinct localized Home labels", navHomes.size >= 5)

        // Persist language change to Room and verify readback (English is the default)
        val initial = repository.userSettings.first()
        assertEquals("en", initial.selectedLanguageCode)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))

        repository.updateSelectedLanguage(initial, AppLanguage.TELUGU)
        val afterTelugu = repository.userSettings.first()
        assertEquals("te", afterTelugu.selectedLanguageCode)

        repository.updateSelectedLanguage(afterTelugu, AppLanguage.HINDI)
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

    // 3. Real Music Player: Honest Audio Unavailable state when audioUrl is null, NEVER invokes TTS, NEVER fakes progress
    @Test
    fun `music playback service honestly reports Audio Not Available when audioUrl is null and never fakes playback`() {
        val musicService = MusicPlaybackService(context)
        try {
            val songWithoutAudio = repository.songs.first().copy(audioUrl = null)
            assertFalse("Song with null audioUrl should report hasPlayableAudio=false", musicService.hasPlayableAudio(songWithoutAudio))

            musicService.playSong(songWithoutAudio, listOf(songWithoutAudio))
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

    // 7. Authentication Password Strength & Validation Rules Verification
    @Test
    fun `password strength evaluator and input validators enforce security rules`() {
        assertEquals(PasswordStrength.WEAK, AuthService.evaluatePasswordStrength("12345"))
        assertEquals(PasswordStrength.MEDIUM, AuthService.evaluatePasswordStrength("bhakti123"))
        assertEquals(PasswordStrength.STRONG, AuthService.evaluatePasswordStrength("Divya@2026!"))
        assertTrue(AuthService.isValidEmail("devotee@divyakathalu.in"))
        assertFalse(AuthService.isValidEmail("invalid-email"))
        assertEquals("9876543210", AuthService.normalizeMobile("+91 98765-43210"))
        assertTrue(AuthService.isValidMobile("9876543210"))
        assertFalse(AuthService.isValidMobile("12345"))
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

    // 9. Critical Story Playback Switching: Ep 1 -> Ep 2 -> Story 2 -> Rapid 5-Story Switching
    @Test
    fun `story playback switching cleanly invalidates previous sessions and maintains single active track`() {
        val narrationService = StoryNarrationService(context = context)
        try {
            val ramayanam = repository.getStoryById("story_ramayanam")!!
            val ep1 = ramayanam.chapters.first().episodes[0]
            val ep2 = ramayanam.chapters.first().episodes[1]
            val hanuman = repository.getStoryById("story_hanuman_charitra")!!
            val hanumanEp1 = hanuman.chapters.first().episodes[0]

            fun buildTrack(storyId: String, epId: String, title: String, sentences: List<String>) = AudioPlaybackTrack(
                id = "episode_${storyId}_${epId}",
                itemType = "story",
                titleTelugu = title,
                subtitleTelugu = storyId,
                sentences = sentences,
                imageRes = ramayanam.imageRes,
                storyId = storyId,
                episodeId = epId,
                language = AppLanguage.TELUGU
            )

            // Play Story 1 Episode 1
            narrationService.playStory(buildTrack(ramayanam.id, ep1.id, ep1.titleTelugu, ep1.paragraphsTelugu))
            val session1 = narrationService.state.value.playbackSessionId
            assertEquals(ramayanam.id, narrationService.state.value.currentStoryId)
            assertEquals(ep1.id, narrationService.state.value.currentEpisodeId)
            assertEquals(null, narrationService.state.value.errorMessage)

            // Switch to Episode 2 of the same story
            narrationService.switchStory(buildTrack(ramayanam.id, ep2.id, ep2.titleTelugu, ep2.paragraphsTelugu))
            val session2 = narrationService.state.value.playbackSessionId
            assertTrue("Session ID must strictly increment on episode switch", session2 > session1)
            assertEquals(ramayanam.id, narrationService.state.value.currentStoryId)
            assertEquals(ep2.id, narrationService.state.value.currentEpisodeId)
            assertEquals(null, narrationService.state.value.errorMessage)

            // Switch to Story 2 (Hanuman Charitra)
            narrationService.switchStory(buildTrack(hanuman.id, hanumanEp1.id, hanumanEp1.titleTelugu, hanumanEp1.paragraphsTelugu))
            val session3 = narrationService.state.value.playbackSessionId
            assertTrue("Session ID must strictly increment on story switch", session3 > session2)
            assertEquals(hanuman.id, narrationService.state.value.currentStoryId)
            assertEquals(hanumanEp1.id, narrationService.state.value.currentEpisodeId)
            assertEquals(null, narrationService.state.value.errorMessage)

            // Rapid switching across 5 distinct stories
            val fiveStories = repository.stories.take(5)
            var prevSession = session3
            fiveStories.forEach { st ->
                val ep = st.chapters.first().episodes.first()
                narrationService.switchStory(buildTrack(st.id, ep.id, ep.titleTelugu, ep.paragraphsTelugu))
                val curSession = narrationService.state.value.playbackSessionId
                assertTrue("Each rapid switch must allocate a fresh session ID", curSession > prevSession)
                prevSession = curSession
            }
            val lastStory = fiveStories.last()
            val lastEp = lastStory.chapters.first().episodes.first()
            assertEquals(lastStory.id, narrationService.state.value.currentStoryId)
            assertEquals(lastEp.id, narrationService.state.value.currentEpisodeId)
            assertEquals(null, narrationService.state.value.errorMessage)

            // Controls: Seek, Pause, Resume, Volume, Restart, Stop
            narrationService.seekToSentence(1)
            assertEquals(1.coerceAtMost(lastEp.paragraphsTelugu.lastIndex.coerceAtLeast(0)), narrationService.state.value.currentSentenceIndex)

            narrationService.pauseStory()
            assertFalse(narrationService.state.value.isPlaying)
            assertEquals(StoryPlaybackStatus.PAUSED, narrationService.state.value.playbackStatus)

            narrationService.setVolume(0.4f)
            assertEquals(0.4f, narrationService.state.value.volume, 0.01f)
            narrationService.setVolume(5.0f)
            assertEquals(1.0f, narrationService.state.value.volume, 0.01f)

            narrationService.restartStory()
            assertEquals(0, narrationService.state.value.currentSentenceIndex)

            narrationService.stopStory()
            assertFalse(narrationService.state.value.isPlaying)
            assertEquals(StoryPlaybackStatus.IDLE, narrationService.state.value.playbackStatus)
            assertEquals(0, narrationService.state.value.currentSentenceIndex)
        } finally {
            narrationService.dispose()
        }
    }

    // 10. Invalid Audio URL produces explicit ERROR state without faking playback
    @Test
    fun `story narration service rejects invalid recorded audio URL cleanly`() {
        val narrationService = StoryNarrationService(context = context)
        try {
            val badUrlTrack = AudioPlaybackTrack(
                id = "bad_url_track",
                itemType = "story",
                titleTelugu = "Bad Audio",
                subtitleTelugu = "Test",
                sentences = emptyList(),
                imageRes = repository.stories.first().imageRes,
                storyId = "story_ramayanam",
                episodeId = "ep_bad",
                recordedAudioUrl = "ftp://unsupported.example.com/broken.mp3"
            )
            narrationService.playStory(badUrlTrack)
            val st = narrationService.state.value
            assertEquals(StoryPlaybackStatus.ERROR, st.playbackStatus)
            assertNotNull(st.errorMessage)
            assertFalse(st.isPlaying)
        } finally {
            narrationService.dispose()
        }
    }

    // 11. Music Player Queue Management (Add, Remove, Next, Prev) & Session Monotonicity
    @Test
    fun `music service supports queue management and monotonic session tracking`() {
        val musicService = MusicPlaybackService(context)
        try {
            val firstThree = repository.songs.take(3)
            musicService.playSong(firstThree[0], listOf(firstThree[0]))
            val s1 = musicService.state.value.playbackSessionId
            assertEquals(1, musicService.state.value.queue.size)

            musicService.addToQueue(firstThree[1])
            musicService.addToQueue(firstThree[2])
            assertEquals(3, musicService.state.value.queue.size)

            musicService.playNext()
            val s2 = musicService.state.value.playbackSessionId
            assertTrue(s2 > s1)
            assertEquals(firstThree[1].id, musicService.state.value.currentSong?.id)

            musicService.playPrevious()
            assertEquals(firstThree[0].id, musicService.state.value.currentSong?.id)

            musicService.removeFromQueue(firstThree[2].id)
            assertEquals(2, musicService.state.value.queue.size)
            assertFalse(musicService.state.value.queue.any { it.id == firstThree[2].id })
        } finally {
            musicService.release()
        }
    }

    // 12. UI Language vs Story Narration Language Isolation
    @Test
    fun `changing UI language does not overwrite narration language setting`() = runBlocking {
        val initial = repository.userSettings.first()
        assertEquals("en", initial.selectedLanguageCode)
        assertEquals("te", initial.narrationLanguageCode)

        repository.updateSelectedLanguage(initial, AppLanguage.TELUGU)
        val afterUiChange = repository.userSettings.first()
        assertEquals("te", afterUiChange.selectedLanguageCode)
        assertEquals("te", afterUiChange.narrationLanguageCode)

        repository.updateNarrationLanguage(afterUiChange, AppLanguage.ENGLISH)
        val afterNarrationChange = repository.userSettings.first()
        assertEquals("te", afterNarrationChange.selectedLanguageCode)
        assertEquals("en", afterNarrationChange.narrationLanguageCode)
    }

    // 13. Prayer Journal CRUD, Vratham Tracker CRUD, and History Clearing
    @Test
    fun `prayer journal vratham tracker and history clear persist cleanly in Room`() = runBlocking {
        // Prayer Journal CRUD
        repository.savePrayerJournalEntry(
            PrayerJournalEntryEntity(title = "ఉదయ ప్రార్థన", body = "శ్రీరామ రక్షా స్తోత్రం పఠనం.", moodTag = "భక్తి")
        )
        var journal = repository.prayerJournalEntries.first()
        assertEquals(1, journal.size)
        assertEquals("ఉదయ ప్రార్థన", journal.first().title)

        repository.savePrayerJournalEntry(journal.first().copy(title = "సాయంత్ర ప్రార్థన", moodTag = "కృతజ్ఞత"))
        journal = repository.prayerJournalEntries.first()
        assertEquals(1, journal.size)
        assertEquals("సాయంత్ర ప్రార్థన", journal.first().title)

        repository.deletePrayerJournalEntry(journal.first().id)
        assertTrue(repository.prayerJournalEntries.first().isEmpty())

        // Vratham Tracker CRUD & Completion
        repository.saveVratham(
            VrathamRecordEntity(
                nameTelugu = "ఏకాదశి ఉపవాస వ్రతం",
                scheduleDateLabel = "శుక్ల ఏకాదశి",
                pujaStepsText = "విష్ణు సహస్రనామ పారాయణం"
            )
        )
        var vrathams = repository.vrathams.first()
        assertEquals(1, vrathams.size)
        assertEquals(0, vrathams.first().completedCount)

        repository.saveVratham(vrathams.first().copy(completedCount = 1, lastCompletedDateKey = "2026-11-20"))
        vrathams = repository.vrathams.first()
        assertEquals(1, vrathams.first().completedCount)
        assertEquals("2026-11-20", vrathams.first().lastCompletedDateKey)

        repository.deleteVratham(vrathams.first().id)
        assertTrue(repository.vrathams.first().isEmpty())

        // Reading & Audio History Clearing
        repository.saveReadingProgress("story_ramayanam", "ch1", "ep1", "రామాయణం", "బాలకాండం", 0.5f)
        repository.saveAudioProgress("episode_story_ramayanam_ep1", "story_tts", "బాలకాండం", "రామాయణం", "story_ramayanam", "ep1", 2, 10)
        assertTrue(repository.readingProgress.first().isNotEmpty())
        assertTrue(repository.audioProgress.first().isNotEmpty())

        repository.clearReadingProgress()
        repository.clearAudioProgress()
        assertTrue(repository.readingProgress.first().isEmpty())
        assertTrue(repository.audioProgress.first().isEmpty())
    }

    // 14. Centralized GlobalAudioController: Strict Single-Audio Switching Across All Modules
    @Test
    fun `global audio controller stops previous audio immediately across stories drushya bhakti sevalu and songs`() {
        val controller = GlobalAudioController(context = context)
        try {
            val ramayanam = repository.getStoryById("story_ramayanam")!!
            val bhagavatam = repository.getStoryById("story_bhagavatam")!!
            val balala = repository.balalaBhaktiStories.first()
            val drushya = repository.animatedStories.first()
            val seva = repository.bhaktiSevalu.first()
            val song = repository.songs.first()

            fun trackOf(id: String, type: String, title: String, lines: List<String>, img: Int) = AudioPlaybackTrack(
                id = id,
                itemType = type,
                titleTelugu = title,
                subtitleTelugu = type,
                sentences = lines,
                imageRes = img,
                storyId = id,
                episodeId = "ep1"
            )

            // 1. Play Ramayanam
            val t1 = trackOf("ram_1", "story", ramayanam.titleTelugu, ramayanam.chapters.first().episodes.first().paragraphsTelugu, ramayanam.imageRes)
            controller.playNarrationTrack(t1)
            assertEquals("ram_1", controller.storyNarrationService.state.value.currentTrack?.id)
            val s1 = controller.storyNarrationService.state.value.playbackSessionId

            // 2. Switch directly to Bhagavatam
            val t2 = trackOf("bhag_1", "story", bhagavatam.titleTelugu, bhagavatam.chapters.first().episodes.first().paragraphsTelugu, bhagavatam.imageRes)
            controller.playNarrationTrack(t2)
            assertEquals("bhag_1", controller.storyNarrationService.state.value.currentTrack?.id)
            assertTrue(controller.storyNarrationService.state.value.playbackSessionId > s1)
            assertEquals(0, controller.storyNarrationService.state.value.currentSentenceIndex)

            // 3. Switch directly to Balala Bhakti
            val t3 = trackOf("balala_1", "balala_bhakti", balala.titleTelugu, balala.chapters.first().episodes.first().paragraphsTelugu, balala.imageRes)
            controller.playNarrationTrack(t3)
            assertEquals("balala_1", controller.storyNarrationService.state.value.currentTrack?.id)

            // 4. Switch directly to Drushya Katha
            val t4 = trackOf("drushya_1", "drushya_katha", drushya.titleTelugu, drushya.scenes.map { it.narrationTelugu }, drushya.imageRes)
            controller.playNarrationTrack(t4)
            assertEquals("drushya_1", controller.storyNarrationService.state.value.currentTrack?.id)

            // 5. Switch directly to Bhakti Seva
            val t5 = trackOf("seva_1", "bhakti_seva", seva.titleTelugu, seva.stepsTelugu, seva.imageRes)
            controller.playNarrationTrack(t5)
            assertEquals("seva_1", controller.storyNarrationService.state.value.currentTrack?.id)

            // 6. Switch to Devotional Song -> MUST immediately stop active story narration & resolve bundled MP3!
            controller.playSong(song, repository.songs)
            assertFalse("Story narration must stop immediately when a song is selected", controller.storyNarrationService.state.value.isPlaying)
            assertEquals(StoryPlaybackStatus.IDLE, controller.storyNarrationService.state.value.playbackStatus)
            assertEquals(song.id, controller.musicService.state.value.currentSong?.id)
            assertFalse("Bundled devotional song must have playable real MP3 audio", controller.musicService.state.value.isAudioUnavailable)

            // 7. Switch back to Ramayanam from Song -> Music must stop immediately
            controller.playNarrationTrack(t1)
            assertEquals("ram_1", controller.storyNarrationService.state.value.currentTrack?.id)
            assertFalse(controller.musicService.state.value.isPlaying)

            // 8. StopAll clears active playback cleanly
            controller.stopAll()
            assertFalse(controller.storyNarrationService.state.value.isPlaying)
            assertFalse(controller.musicService.state.value.isPlaying)
            assertEquals(ActiveAudioChannel.NONE, controller.globalState.value.activeChannel)
            assertEquals(GlobalAudioStatus.IDLE, controller.globalState.value.status)
        } finally {
            controller.release()
        }
    }

    // 15. Balala Bhakti: 12 Full-Length Children's Stories Verification
    @Test
    fun `balala bhakti contains 12 complete stories with full paragraphs moral and valid deity artwork`() {
        val balala = repository.balalaBhaktiStories
        assertEquals("Balala Bhakti must contain exactly 12 stories", 12, balala.size)
        assertEquals("All 12 Balala Bhakti story IDs must be unique", 12, balala.map { it.id }.toSet().size)

        balala.forEach { story ->
            assertEquals("cat_balala_bhakti", story.categoryId)
            assertTrue("${story.id} must be kids-friendly", story.isKidsFriendly)
            assertTrue("${story.id} must have non-zero imageRes", story.imageRes != 0)
            val parts = story.chapters.flatMap { it.episodes }
            assertTrue("${story.id} must have a premium continuation", parts.size >= 3)
            assertTrue(parts.all { it.paragraphsTelugu.isNotEmpty() && it.paragraphsEnglish.isNotEmpty() })
            assertTrue("${story.id} must have at least 5 full Telugu paragraphs", parts.sumOf { it.paragraphsTelugu.size } >= 5)
            assertTrue("${story.id} must have at least 5 full English paragraphs", parts.sumOf { it.paragraphsEnglish.size } >= 5)
            assertTrue("${story.id} must end with a moral", parts.last().moralTelugu.isNotBlank())
        }
    }

    // 16. Drushya Kathalu (10), Bhakthi Sevalu (12), and Devotional Songs (18 across all categories)
    @Test
    fun `drushya kathalu bhakti sevalu and devotional songs catalogs are complete`() {
        val drushya = repository.animatedStories
        assertTrue("Drushya Kathalu must contain at least 10 visual stories", drushya.size >= 10)
        assertEquals(drushya.size, drushya.map { it.id }.toSet().size)
        drushya.forEach { story ->
            assertTrue("${story.id} must have at least 4 scenes", story.scenes.size >= 4)
            assertTrue("${story.id} must have valid imageRes", story.imageRes != 0)
            assertNotNull(repository.getAnimatedStoryById(story.id))
        }

        val sevalu = repository.bhaktiSevalu
        assertTrue("Bhakti Sevalu must contain at least 12 complete services", sevalu.size >= 12)
        assertEquals(sevalu.size, sevalu.map { it.id }.toSet().size)
        sevalu.forEach { seva ->
            assertTrue("${seva.id} must include required materials", seva.requiredMaterialsTelugu.isNotEmpty())
            assertTrue("${seva.id} must include step-by-step instructions", seva.stepsTelugu.size >= 4)
            assertTrue("${seva.id} must include mantras", seva.mantrasTelugu.isNotEmpty())
            assertTrue("${seva.id} must include best time", seva.bestTimeTelugu.isNotBlank())
            assertNotNull(repository.getBhaktiSevaById(seva.id))
        }

        val songs = repository.songs
        assertTrue("Devotional songs catalog must contain at least 18 songs", songs.size >= 18)
        assertEquals(songs.size, songs.map { it.id }.toSet().size)
        val coveredCategories = songs.map { it.category }.toSet()
        SongCategory.entries.filter { it != SongCategory.ALL }.forEach { expectedCat ->
            assertTrue("Songs catalog must cover category $expectedCat", expectedCat in coveredCategories)
        }
    }

    // 17. Expanded Pan-India Sacred Temples Directory (31 Verified Temples & Legacy Compatibility)
    @Test
    fun `pan india temple directory contains 31 verified temples across major Indian states`() {
        val temples = repository.temples
        assertEquals("Pan-India temple directory must contain 31 temples", 31, temples.size)
        assertEquals(31, temples.map { it.id }.toSet().size)

        val states = temples.map { it.stateEnglish }.toSet()
        listOf(
            "Andhra Pradesh",
            "Telangana",
            "Tamil Nadu",
            "Karnataka",
            "Kerala",
            "Maharashtra",
            "Uttar Pradesh",
            "Gujarat",
            "Rajasthan",
            "Uttarakhand"
        ).forEach { expectedState ->
            assertTrue("Expected state $expectedState in temple directory", expectedState in states)
        }

        // Verify iconic temples are present
        val ids = temples.map { it.id }.toSet()
        listOf(
            "tirumala_venkateswara",
            "srisailam_mallikarjuna",
            "vijayawada_kanaka_durga",
            "simhachalam_narasimha",
            "annavaram_satyanarayana",
            "yadadri_lakshmi_narasimha",
            "bhadrachalam_sitaramachandra",
            "vemulawada_rajarajeswara",
            "ramappa_rudreswara",
            "varanasi_kashi_vishwanath",
            "somnath_jyotirlinga",
            "kedarnath_temple",
            "badrinath_temple",
            "madurai_meenakshi",
            "rameswaram_ramanathaswamy",
            "guruvayur_sri_krishna",
            "udupi_sri_krishna"
        ).forEach { id ->
            assertTrue("Missing expected sacred temple $id", id in ids)
            assertNotNull("TempleRecord must resolve for $id", repository.getTempleRecordById(id))
        }

        // Verify legacy ID compatibility (e.g. temple_tirumala -> tirumala_venkateswara)
        val legacyResolved = repository.getTempleById("temple_tirumala")
        assertNotNull("Legacy temple_tirumala ID must resolve", legacyResolved)
        assertEquals("tirumala_venkateswara", legacyResolved?.id)
    }

    // 18. Strict Deity-Wise Image Gallery & HD Wallpapers Accuracy (Zero Cross-Deity Mismatches)
    @Test
    fun `deity gallery and HD wallpapers enforce strict deity to image drawable accuracy`() {
        val requiredDeities = listOf(
            "hanuman", "shiva", "krishna", "rama", "ganesha",
            "durga", "lakshmi", "saraswati", "venkateswara"
        )
        assertEquals(requiredDeities.size, repository.deityGallerySections.size)

        requiredDeities.forEach { deityKey ->
            val expectedDrawable = DeityGalleryCatalog.drawableForDeity(deityKey)
            val section = repository.deityGallerySections.find { it.deityKey == deityKey }
            assertNotNull("Gallery section missing for $deityKey", section)
            assertEquals("Section primary image mismatch for $deityKey", expectedDrawable, section!!.primaryImageRes)

            val images = repository.getGalleryImagesForDeity(deityKey)
            assertTrue("Gallery for $deityKey must have at least 3 images", images.size >= 3)
            images.forEach { img ->
                assertEquals("Gallery image deityKey mismatch", deityKey, img.deityKey)
                assertEquals("STRICT DEITY ACCURACY VIOLATION for ${img.id}", expectedDrawable, img.imageRes)
            }
        }

        // Verify all 12 HD wallpapers match their declared deity drawable
        val wallpapers = repository.wallpapers
        assertTrue("HD Wallpapers catalog must have at least 12 wallpapers", wallpapers.size >= 12)
        wallpapers.forEach { wp ->
            if (wp.deityKey in requiredDeities) {
                val expected = DeityGalleryCatalog.drawableForDeity(wp.deityKey)
                assertEquals("Wallpaper ${wp.id} must use exact drawable for ${wp.deityKey}", expected, wp.imageRes)
            }
        }
    }

    // 19. Room v5 Persistence: Downloaded Wallpapers, Recently Played, and Preferred Deity
    @Test
    fun `room v5 persists downloaded wallpapers recently played and preferred deity cleanly`() = runBlocking {
        // Downloaded wallpaper round-trip
        repository.recordDownloadedWallpaper(
            wallpaperId = "wp_hanuman_hd",
            titleTelugu = "వీర హనుమాన్ HD",
            deityKey = "hanuman",
            imageRes = R.drawable.img_deity_hanuman_1795255342124,
            savedUri = "content://media/external/images/media/108"
        )
        val savedWps = repository.downloadedWallpapers.first()
        assertEquals(1, savedWps.size)
        assertEquals("wp_hanuman_hd", savedWps.first().wallpaperId)
        assertEquals("hanuman", savedWps.first().deityKey)

        repository.deleteDownloadedWallpaper("wp_hanuman_hd")
        assertTrue(repository.downloadedWallpapers.first().isEmpty())

        // Recently played round-trip
        repository.recordRecentlyPlayed(
            itemId = "anim_hanuman_lanka",
            itemType = "drushya_katha",
            titleTelugu = "సుందరకాండ: లంకా దహనం",
            subtitleTelugu = "హనుమాన్ చరిత్ర",
            deityKey = "hanuman"
        )
        val recent = repository.recentlyPlayed.first()
        assertEquals(1, recent.size)
        assertEquals("anim_hanuman_lanka", recent.first().contentId)
        assertEquals("drushya_katha", recent.first().contentType)

        repository.clearRecentlyPlayed()
        assertTrue(repository.recentlyPlayed.first().isEmpty())

        // Preferred deity persistence
        val initialSettings = repository.userSettings.first()
        repository.updatePreferredDeity(initialSettings, "hanuman")
        val updatedSettings = repository.userSettings.first()
        assertEquals("hanuman", updatedSettings.preferredDeityKey)
    }

    // 20. Auth Test 1 & 2: Register New User (Hashed Password) + Login via Email & Mobile + Active Session (/me)
    @Test
    fun `auth register hashes password securely and login works with both email and mobile number`() = runBlocking {
        val auth = AuthService(db.devotionalDao())
        val rawPassword = "SriRama@108"

        val regResult = auth.register(
            fullName = "రామకృష్ణ శర్మ",
            email = "Rama.Devotee@Example.com",
            mobileNumber = "+91 98480 12345",
            password = rawPassword,
            confirmPassword = rawPassword,
            acceptedTerms = true
        )
        assertTrue("Registration should succeed", regResult is AuthResult.Success)
        val createdAccount = (regResult as AuthResult.Success).data
        assertTrue("Stored hash must use PBKDF2WithHmacSHA256 format", createdAccount.passwordHash.startsWith("pbkdf2_sha256\$"))
        assertFalse("Plain-text password must NEVER be stored", createdAccount.passwordHash.contains(rawPassword))
        assertTrue("Per-user salt must be non-blank", createdAccount.passwordSalt.isNotBlank())

        // Login with email (case-insensitive)
        val emailLogin = auth.login("rama.devotee@example.com", rawPassword, rememberMe = true)
        assertTrue("Email login must succeed", emailLogin is AuthResult.Success)
        val sessionUser = (emailLogin as AuthResult.Success).data
        assertEquals("రామకృష్ణ శర్మ", sessionUser.fullName)
        assertEquals(3, sessionUser.accessToken.split(".").size) // JWT header.payload.signature
        assertEquals(sessionUser.userId, auth.getCurrentUser()?.userId)

        // Logout then login via mobile number
        auth.logout()
        assertEquals(null, auth.getCurrentUser())

        val mobileLogin = auth.login("9848012345", rawPassword, rememberMe = false)
        assertTrue("Mobile login must succeed", mobileLogin is AuthResult.Success)
        assertEquals(sessionUser.userId, auth.getCurrentUser()?.userId)
    }

    // 21. Auth Test 3 & 4: Incorrect Credentials & Duplicate Email / Duplicate Mobile Rejection
    @Test
    fun `auth rejects wrong credentials and blocks duplicate email or duplicate mobile registration`() = runBlocking {
        val auth = AuthService(db.devotionalDao())
        val firstReg = auth.register(
            fullName = "సీతాలక్ష్మి",
            email = "sita@example.com",
            mobileNumber = "9000112233",
            password = "Bhakti#2026",
            confirmPassword = "Bhakti#2026",
            acceptedTerms = true
        )
        assertTrue(firstReg is AuthResult.Success)

        // Duplicate email check
        val dupEmail = auth.register(
            fullName = "మరొకరు",
            email = "SITA@EXAMPLE.COM",
            mobileNumber = "9000998877",
            password = "Bhakti#2026",
            confirmPassword = "Bhakti#2026",
            acceptedTerms = true
        )
        assertTrue("Duplicate email must be rejected", dupEmail is AuthResult.Error)

        // Duplicate mobile check
        val dupMobile = auth.register(
            fullName = "మరొకరు",
            email = "other@example.com",
            mobileNumber = "+91 90001-12233",
            password = "Bhakti#2026",
            confirmPassword = "Bhakti#2026",
            acceptedTerms = true
        )
        assertTrue("Duplicate mobile must be rejected", dupMobile is AuthResult.Error)

        // Terms unchecked rejected
        val noTerms = auth.register(
            fullName = "భక్తుడు",
            email = "terms@example.com",
            mobileNumber = "9123456789",
            password = "Bhakti#2026",
            confirmPassword = "Bhakti#2026",
            acceptedTerms = false
        )
        assertTrue("Unchecked terms must be rejected", noTerms is AuthResult.Error)

        // Wrong password rejected
        val wrongPwd = auth.login("sita@example.com", "WrongPass99", rememberMe = true)
        assertTrue("Wrong password must fail", wrongPwd is AuthResult.Error)
        assertEquals(null, auth.getCurrentUser())

        // Unknown account rejected
        val unknownUser = auth.login("nobody@example.com", "Bhakti#2026", rememberMe = true)
        assertTrue("Unknown user must fail", unknownUser is AuthResult.Error)
    }

    // 22. Auth Test 5 & 6: Forgot Password Reset + Logout & Session Teardown
    @Test
    fun `auth forgot password updates hash invalidates old password and logout clears session`() = runBlocking {
        val auth = AuthService(db.devotionalDao())
        auth.register(
            fullName = "హనుమ భక్తుడు",
            email = "hanuma@example.com",
            mobileNumber = "9988776655",
            password = "OldPass@123",
            confirmPassword = "OldPass@123",
            acceptedTerms = true
        )
        assertTrue(auth.login("hanuma@example.com", "OldPass@123", true) is AuthResult.Success)
        assertNotNull(auth.getCurrentUser())

        val reset = auth.forgotPasswordReset(
            identifier = "9988776655",
            newPassword = "NewSacred@456",
            confirmPassword = "NewSacred@456"
        )
        assertTrue("Password reset should succeed", reset is AuthResult.Success)
        assertEquals("Password reset must clear prior session", null, auth.getCurrentUser())

        // Old password must now fail
        assertTrue(auth.login("hanuma@example.com", "OldPass@123", true) is AuthResult.Error)

        // New password must succeed
        assertTrue(auth.login("hanuma@example.com", "NewSacred@456", true) is AuthResult.Success)
        assertNotNull(auth.getCurrentUser())

        // Logout clears session cleanly
        auth.logout()
        assertEquals(null, auth.getCurrentUser())
    }

    // 23. Bhakthi — See All Completeness, Search, Category Filters & Individual Item Resolution
    @Test
    fun `bhakthi see all catalog contains every single repository item with working search and filters`() {
        val allBhakthi = BhakthiSadhanaiCatalog.buildAllBhakthiItems(repository)
        val expectedTotal = repository.stories.size +
            repository.animatedStories.size +
            repository.bhaktiSevalu.size +
            repository.songs.size +
            repository.temples.size +
            repository.festivals.size +
            repository.deityGallerySections.size +
            repository.wallpapers.size

        assertEquals("Bhakthi See All must display ALL items with zero truncation", expectedTotal, allBhakthi.size)
        assertEquals("All Bhakthi See All item IDs must be unique", allBhakthi.size, allBhakthi.map { it.id }.toSet().size)

        // Verify every category has items
        BhakthiCategory.entries.filter { it != BhakthiCategory.ALL }.forEach { cat ->
            val catItems = BhakthiSadhanaiCatalog.filterBhakthiItems(allBhakthi, cat, "")
            assertTrue("Expected non-empty items for Bhakthi category $cat", catItems.isNotEmpty())
        }

        // Verify search query across categories
        val hanumanHits = BhakthiSadhanaiCatalog.filterBhakthiItems(allBhakthi, BhakthiCategory.ALL, "hanuman")
        assertTrue("Expected multiple Hanuman hits across stories/songs/gallery/wallpapers", hanumanHits.size >= 4)

        // Verify route construction for BhakthiAll & BhakthiDetail
        assertEquals("bhakthi_all", AppRoute.BhakthiAll.routeId)
        val firstDetailRoute = AppRoute.BhakthiDetail(allBhakthi.first().id)
        assertEquals("bhakthi_detail", firstDetailRoute.routeId)
        assertEquals(allBhakthi.first().id, firstDetailRoute.itemId)
    }

    // 24. Sadhanai — See All Completeness, Guided Meditation, Mantras, Sevalu, Search & Filters
    @Test
    fun `sadhanai see all catalog includes japamala mantras pooja sevalu meditation stotras and trackers`() {
        val allSadhanai = BhakthiSadhanaiCatalog.buildAllSadhanaiActivities(repository)
        assertTrue("Sadhanai See All must include 25+ complete activities", allSadhanai.size >= 25)
        assertEquals("All Sadhanai IDs must be unique", allSadhanai.size, allSadhanai.map { it.id }.toSet().size)

        // Verify all practice types are represented
        val types = allSadhanai.map { it.practiceType }.toSet()
        listOf(
            SadhanaiPracticeType.JAPAMALA,
            SadhanaiPracticeType.MANTRA_CHANT,
            SadhanaiPracticeType.DAILY_POOJA,
            SadhanaiPracticeType.BHAKTI_SEVA,
            SadhanaiPracticeType.MEDITATION_TIMER,
            SadhanaiPracticeType.STOTRA_RECITATION,
            SadhanaiPracticeType.PRAYER_JOURNAL,
            SadhanaiPracticeType.VRATHAM_TRACKER,
            SadhanaiPracticeType.PANCHANGAM,
            SadhanaiPracticeType.QUIZ
        ).forEach { expectedType ->
            assertTrue("Missing Sadhanai practice type $expectedType", expectedType in types)
        }

        // Verify all repository mantras and all 12 bhakti sevalu are included
        val mantraCount = allSadhanai.count { it.practiceType == SadhanaiPracticeType.MANTRA_CHANT }
        assertEquals("All repository mantras must appear in Sadhanai See All", repository.mantras.size, mantraCount)
        val sevaCount = allSadhanai.count { it.practiceType == SadhanaiPracticeType.BHAKTI_SEVA }
        assertEquals("All 12 Bhakti Sevalu must appear in Sadhanai See All", repository.bhaktiSevalu.size, sevaCount)

        // Category filters & search
        SadhanaiCategory.entries.filter { it != SadhanaiCategory.ALL }.forEach { cat ->
            val catItems = BhakthiSadhanaiCatalog.filterSadhanaiActivities(allSadhanai, cat, "")
            assertTrue("Expected non-empty Sadhanai activities for $cat", catItems.isNotEmpty())
        }
        val dhyanaHits = BhakthiSadhanaiCatalog.filterSadhanaiActivities(allSadhanai, SadhanaiCategory.DHYANA, "meditation")
        assertTrue("Expected guided meditation practices", dhyanaHits.size >= 3)

        // Verify route construction for SadhanaiAll & SadhanaiDetail
        assertEquals("sadhanai_all", AppRoute.SadhanaiAll.routeId)
        val detailRoute = AppRoute.SadhanaiDetail(allSadhanai.first().id)
        assertEquals("sadhanai_detail", detailRoute.routeId)
        assertEquals(allSadhanai.first().id, detailRoute.activityId)
    }

    // 25. Fresh Launch Behavior: Defaults to English & Unauthenticated Login Gate
    @Test
    fun `fresh launch defaults to English UI and requires login when no session exists`() = runBlocking {
        val freshSettings = repository.userSettings.first()
        assertEquals("Fresh launch must default to English ('en')", "en", freshSettings.selectedLanguageCode)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(freshSettings.selectedLanguageCode))

        val strings = LanguageService.stringsForCode(freshSettings.selectedLanguageCode)
        assertEquals("Divya Kathalu", strings.appTitle)
        assertEquals("Home", strings.navHome)
        assertEquals("Settings & Offline", strings.settingsTitle)

        val auth = AuthService(db.devotionalDao())
        assertEquals("Fresh launch must have no active session so Login is displayed", null, auth.restoreOrRefreshSession())
    }

    // 26. Optional Mobile Registration + Persistent Session Across App Restarts
    @Test
    fun `registration with optional mobile succeeds and login session persists across app restart`() = runBlocking {
        val authFirstLaunch = AuthService(db.devotionalDao())
        val reg = authFirstLaunch.register(
            fullName = "Ananya Devi",
            email = "ananya@divyakathalu.org",
            mobileNumber = "", // Optional mobile left blank
            password = "Sacred@2026",
            confirmPassword = "Sacred@2026",
            acceptedTerms = true
        )
        assertTrue("Registration without mobile number must succeed", reg is AuthResult.Success)

        val login = authFirstLaunch.login("ananya@divyakathalu.org", "Sacred@2026", rememberMe = true)
        assertTrue("Login must succeed", login is AuthResult.Success)
        val loggedIn = (login as AuthResult.Success).data
        assertTrue("Access token must be issued", loggedIn.accessToken.isNotBlank())
        assertTrue("Refresh token must be issued", loggedIn.refreshToken.isNotBlank())

        // Simulate app close & reopen with a brand-new AuthService instance against the same Room DB
        val authAfterRestart = AuthService(db.devotionalDao())
        val restored = authAfterRestart.restoreOrRefreshSession()
        assertNotNull("Valid session must persist across app restart so Home opens directly", restored)
        assertEquals(loggedIn.userId, restored?.userId)
        assertEquals("ananya@divyakathalu.org", restored?.email)
    }

    // 27. Automatic Access Token Refresh vs Full Refresh Expiry Redirect to Login
    @Test
    fun `expired access token auto refreshes while valid refresh token exists and full expiry clears session`() = runBlocking {
        val auth = AuthService(db.devotionalDao())
        auth.register(
            fullName = "Prasad Rao",
            email = "prasad@example.com",
            mobileNumber = "9876501234",
            password = "OmNamah@108",
            confirmPassword = "OmNamah@108",
            acceptedTerms = true
        )
        val loginRes = auth.login("prasad@example.com", "OmNamah@108", rememberMe = true) as AuthResult.Success
        val originalSession = loginRes.data
        val originalAccessToken = originalSession.accessToken

        // Advance time past 1-hour access token TTL but well within 30-day refresh token TTL
        val afterAccessExpiry = originalSession.expiresAt + 5 * 60 * 1000L
        val refreshed = auth.restoreOrRefreshSession(nowMillis = afterAccessExpiry)
        assertNotNull("Session must stay authenticated via silent access token refresh", refreshed)
        assertTrue("Access token must rotate upon silent refresh", refreshed!!.accessToken != originalAccessToken)
        assertTrue("Refreshed access token expiry must move forward", refreshed.expiresAt > afterAccessExpiry)
        assertEquals(originalSession.refreshToken, refreshed.refreshToken)

        // Advance time past full refresh token expiration -> must clear session and return null
        val afterRefreshExpiry = originalSession.refreshExpiresAt + 1000L
        val expiredResult = auth.restoreOrRefreshSession(nowMillis = afterRefreshExpiry)
        assertEquals("Fully expired session must clear and return null for Login redirect", null, expiredResult)
        assertEquals("Expired session row must be deleted from Room", null, db.devotionalDao().getActiveSession())
    }

    // 28. Manual Language Switch Persists Across Restart AND Across Logout
    @Test
    fun `switching language to Telugu persists across restart and remains Telugu after logout`() = runBlocking {
        val auth = AuthService(db.devotionalDao())
        auth.register(
            fullName = "Lakshmi Narayana",
            email = "lakshmi@example.com",
            mobileNumber = "",
            password = "Govinda@108",
            confirmPassword = "Govinda@108",
            acceptedTerms = true
        )
        assertTrue(auth.login("lakshmi@example.com", "Govinda@108", rememberMe = true) is AuthResult.Success)
        assertNotNull(auth.getCurrentUser())

        // Starts in English
        val initialSettings = repository.userSettings.first()
        assertEquals("en", initialSettings.selectedLanguageCode)

        // User manually switches to Telugu
        repository.updateSelectedLanguage(initialSettings, AppLanguage.TELUGU)

        // Simulate app restart with a fresh Repository & AuthService
        val restartedRepo = DevotionalRepository(db.devotionalDao())
        val restartedAuth = AuthService(db.devotionalDao())
        assertEquals("te", restartedRepo.userSettings.first().selectedLanguageCode)
        assertNotNull("User stays logged in after restart", restartedAuth.restoreOrRefreshSession())

        // User explicitly logs out -> session cleared, but Telugu language MUST remain intact
        restartedAuth.logout()
        assertEquals("Session must be cleared after logout", null, restartedAuth.restoreOrRefreshSession())
        assertEquals(
            "Selected language (Telugu) must NOT reset on logout so Login screen appears in Telugu",
            "te",
            restartedRepo.userSettings.first().selectedLanguageCode
        )

        // Re-login succeeds cleanly
        assertTrue(restartedAuth.login("lakshmi@example.com", "Govinda@108", rememberMe = true) is AuthResult.Success)
        assertNotNull(restartedAuth.restoreOrRefreshSession())
    }

    // 29. Google Sign-In OAuth Web Client ID resource resolution & parity with Firebase config
    @Test
    fun `google web client id resolves cleanly from dedicated resource without colliding with Firebase default_web_client_id`() {
        val resolvedClientId = AuthService.resolveGoogleWebClientId(context)
        assertEquals(resolvedClientId.isNotBlank(), AuthService.isGoogleSignInConfigured(context))

        val firebaseDefaultIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (firebaseDefaultIdRes != 0) {
            val firebaseDefaultClientId = context.getString(firebaseDefaultIdRes).trim()
            assertTrue(
                "Firebase generated default_web_client_id must be a valid Google OAuth client ID",
                firebaseDefaultClientId.endsWith(".apps.googleusercontent.com")
            )
            assertEquals(
                "Dedicated google_web_client_id resource must match Firebase OAuth Web Client ID (client_type 3)",
                firebaseDefaultClientId,
                resolvedClientId
            )
            assertTrue("Google Sign-In must report configured when google-services.json provides client_type 3", AuthService.isGoogleSignInConfigured(context))
        }
    }

    // 30. All 18 Devotional Songs have real bundled MP3s in res/raw and switch cleanly without overlap
    @Test
    fun `all 18 devotional songs resolve to bundled MP3 raw resources and switch cleanly`() {
        val songs = repository.songs
        assertEquals("Expected all 18 devotional songs", 18, songs.size)
        val musicService = MusicPlaybackService(context)
        try {
            songs.forEach { song ->
                assertTrue("Song ${song.id} must have playable audio", musicService.hasPlayableAudio(song))
                val resId = SongLibrary.resolveRawResIdFromUri(song.audioUrl)
                assertNotNull("Song ${song.id} must resolve to a valid R.raw MP3 resource", resId)
                val afd = context.resources.openRawResourceFd(resId!!)
                assertTrue("MP3 asset for ${song.id} must be non-empty", afd.length > 10_000L)
                afd.close()
            }

            // Switch Song A -> Song B -> Song C
            musicService.playSong(songs[0], songs)
            val s1 = musicService.state.value.playbackSessionId
            assertEquals(songs[0].id, musicService.state.value.currentSong?.id)
            assertFalse(musicService.state.value.isAudioUnavailable)

            musicService.playSong(songs[1], songs)
            val s2 = musicService.state.value.playbackSessionId
            assertTrue("Session ID must increment on song switch", s2 > s1)
            assertEquals(songs[1].id, musicService.state.value.currentSong?.id)
            assertEquals(0L, musicService.state.value.currentPositionMs)
        } finally {
            musicService.release()
        }
    }

    // 31. Story Narration estimated duration, 0.75x-1.5x speed scaling, ms seek, pause position preservation & auto-next
    @Test
    fun `story narration computes duration supports speed scaling ms seek and auto next toggle`() {
        val narration = StoryNarrationService(context)
        try {
            val ramayanam = repository.getStoryById("story_ramayanam")!!
            val ep = ramayanam.chapters.first().episodes.first()
            val track = AudioPlaybackTrack(
                id = "story_test_listen",
                itemType = "story",
                titleTelugu = ep.titleTelugu,
                subtitleTelugu = ramayanam.titleTelugu,
                sentences = ep.paragraphsTelugu,
                imageRes = ramayanam.imageRes,
                storyId = ramayanam.id,
                episodeId = ep.id,
                language = AppLanguage.TELUGU
            )

            narration.playStory(track)
            val dur1x = narration.state.value.durationMs
            assertTrue("TTS narration must expose positive estimated durationMs", dur1x > 0L)

            narration.setPlaybackSpeed(1.5f)
            assertEquals(1.5f, narration.state.value.playbackSpeed, 0.01f)
            val dur15x = narration.state.value.durationMs
            assertTrue("Faster 1.5x speed should shorten estimated duration", dur15x < dur1x)

            narration.setPlaybackSpeed(0.75f)
            assertEquals(0.75f, narration.state.value.playbackSpeed, 0.01f)

            // Seek to middle of story via ms -> maps cleanly to a later sentence index
            narration.seekToPositionMs(narration.state.value.durationMs / 2L)
            val pausedIdx = narration.state.value.currentSentenceIndex
            assertTrue("Seeking to midpoint should advance sentence index", pausedIdx > 0)

            narration.pauseStory()
            assertEquals("Pause must preserve sentence index", pausedIdx, narration.state.value.currentSentenceIndex)
            assertTrue(narration.state.value.isPaused)

            val initialAutoNext = narration.state.value.autoNextEnabled
            narration.toggleAutoNext()
            assertEquals(!initialAutoNext, narration.state.value.autoNextEnabled)
        } finally {
            narration.dispose()
        }
    }

    // 32. VisualStoryEngine drives all 10 visual stories end-to-end with BGM/SFX toggles & mutual exclusion
    @Test
    fun `visual story engine validates all 10 visual stories scene navigation BGM SFX toggles and audio exclusivity`() {
        val controller = GlobalAudioController(context)
        try {
            val engine = controller.visualStoryEngine
            val allVisualStories = repository.animatedStories
            assertEquals("Expected all 10 visual stories", 10, allVisualStories.size)

            allVisualStories.forEach { st ->
                assertTrue("${st.id} must have >=4 complete scenes", st.scenes.size >= 4)
                assertTrue("${st.id} must have non-blank Telugu moral", st.moralTelugu.isNotBlank())
                assertTrue("${st.id} must have valid drawable imageRes", st.imageRes != 0)
                val bgmRes = SongLibrary.resolveBgmResForMood(st.moodType)
                val afd = context.resources.openRawResourceFd(bgmRes)
                assertTrue("BGM asset for mood ${st.moodType} must be non-empty", afd.length > 5_000L)
                afd.close()
            }

            // Play first visual story and verify scene navigation, replay, BGM/SFX toggles
            val firstStory = allVisualStories.first()
            engine.play(firstStory, startSceneIndex = 0)
            assertEquals(firstStory.id, engine.state.value.activeStory?.id)
            assertTrue(engine.state.value.isPlaying)
            assertEquals(0, engine.state.value.currentSceneIndex)

            engine.nextScene()
            assertEquals(1, engine.state.value.currentSceneIndex)
            engine.previousScene()
            assertEquals(0, engine.state.value.currentSceneIndex)

            engine.toggleBgm()
            assertFalse(engine.state.value.bgmEnabled)
            engine.toggleSfx()
            assertFalse(engine.state.value.sfxEnabled)
            engine.toggleFullScreen()
            assertTrue(engine.state.value.isFullScreen)

            engine.pause()
            assertFalse(engine.state.value.isPlaying)
            assertTrue(engine.state.value.isPaused)

            engine.replay()
            assertEquals(0, engine.state.value.currentSceneIndex)
            assertTrue(engine.state.value.isPlaying)

            // Switching to a Devotional Song must stop VisualStoryEngine cleanly
            controller.playSong(repository.songs.first(), repository.songs)
            assertFalse("VisualStoryEngine must stop when a Devotional Song starts", engine.state.value.isPlaying)
            assertFalse("Background music must stop when a Devotional Song starts", controller.soundEffects.isBgmPlaying)
        } finally {
            controller.release()
        }
    }

    // 33. FirebaseAIService rate limiting + Room AI chat history persistence (save, reload, clear)
    @Test
    fun `firebase ai service enforces rate limiting and Room persists and clears AI chat history`() = runBlocking {
        val aiService = FirebaseAIService(context, maxRequestsPerMinute = 3, minIntervalMs = 1_000L)
        assertTrue(aiService.isLiveAiEnabled)
        assertEquals("gemini-4-hydrogen", FirebaseAIService.MODEL_NAME)
        assertEquals("gemini-3.5-flash-lite", FirebaseAIService.FALLBACK_MODEL_NAME)

        // Rate limit checks
        assertEquals(null, aiService.checkRateLimit(nowMillis = 10_000L))
        assertNotNull("Rapid back-to-back call within cooldown must be rate-limited", aiService.checkRateLimit(nowMillis = 10_500L))
        assertEquals(null, aiService.checkRateLimit(nowMillis = 12_000L))
        assertEquals(null, aiService.checkRateLimit(nowMillis = 14_000L))
        assertNotNull("4th request inside 60s window must be rate-limited", aiService.checkRateLimit(nowMillis = 16_000L))

        // Room persistence for AI chat conversation history
        repository.saveAiChatMessage(
            AiChatMessageEntity(
                id = "u_1",
                isUser = true,
                text = "శ్రీరాముడి ధర్మం ఏమిటి?",
                languageCode = "te",
                timestampMillis = 1000L
            )
        )
        repository.saveAiChatMessage(
            AiChatMessageEntity(
                id = "a_1",
                isUser = false,
                text = "శ్రీరాముడు సత్యధర్మ పరిపాలకుడు.",
                languageCode = "te",
                timestampMillis = 2000L
            )
        )

        val restored = repository.getAiChatMessagesOnce()
        assertEquals(2, restored.size)
        assertEquals("u_1", restored[0].id)
        assertTrue(restored[0].isUser)
        assertEquals("శ్రీరాముడి ధర్మం ఏమిటి?", restored[0].text)
        assertEquals("a_1", restored[1].id)
        assertFalse(restored[1].isUser)
        assertEquals("శ్రీరాముడు సత్యధర్మ పరిపాలకుడు.", restored[1].text)

        repository.clearAiChatMessages()
        assertTrue(repository.getAiChatMessagesOnce().isEmpty())
    }

    // 34. Same-screen Devotional Tools & Devotional Guide catalogs completeness
    @Test
    fun `devotional tools and devotional guide catalogs are complete unique and have valid routes`() {
        val enStrings = LanguageService.stringsFor(AppLanguage.ENGLISH)
        val teStrings = LanguageService.stringsFor(AppLanguage.TELUGU)

        val enTools = DevotionalToolsCatalog.buildAllTools(enStrings, isTelugu = false)
        val teTools = DevotionalToolsCatalog.buildAllTools(teStrings, isTelugu = true)
        assertEquals("Expected all 15 devotional tools", 15, enTools.size)
        assertEquals(enTools.size, teTools.size)
        assertEquals(enTools.size, enTools.map { it.id }.toSet().size)
        assertEquals(enTools.size, enTools.map { it.testTag }.toSet().size)
        enTools.forEach { tool ->
            assertTrue(tool.title.isNotBlank())
            assertTrue(tool.subtitle.isNotBlank())
        }

        val guides = DevotionalGuideCatalog.allGuides
        assertEquals("Expected all 10 devotional guides", 10, guides.size)
        assertEquals(guides.size, guides.map { it.id }.toSet().size)
        guides.forEach { guide ->
            assertTrue("${guide.id} must have Telugu title", guide.titleTelugu.isNotBlank())
            assertTrue("${guide.id} must have Telugu description", guide.descriptionTelugu.isNotBlank())
            assertTrue("${guide.id} must have English title", guide.titleEnglish.isNotBlank())
            assertTrue("${guide.id} must have English description", guide.descriptionEnglish.isNotBlank())
        }
    }
}
