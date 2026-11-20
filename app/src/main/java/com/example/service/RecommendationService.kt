package com.example.service

import com.example.model.DevotionalSong
import com.example.model.MantraItem
import com.example.model.SongCategory
import com.example.model.Story

data class StoryRecommendations(
    val relatedStories: List<Story>,
    val relatedSongs: List<DevotionalSong>,
    val relatedMantras: List<MantraItem>
)

/**
 * Metadata-driven Related Content Recommendation Engine.
 * Recommends genuinely related stories, songs, and mantras/slokas based on deity,
 * category relationships, and explicit relatedStoryIds — never random unrelated items.
 */
object RecommendationService {

    private val relatedDeityGroups: Map<String, Set<String>> = mapOf(
        "rama" to setOf("rama", "hanuman", "vishnu"),
        "hanuman" to setOf("hanuman", "rama"),
        "krishna" to setOf("krishna", "vishnu"),
        "vishnu" to setOf("vishnu", "krishna", "rama", "venkateswara", "narasimha"),
        "venkateswara" to setOf("venkateswara", "vishnu", "lakshmi"),
        "shiva" to setOf("shiva", "ganesha", "subrahmanya", "devi"),
        "ganesha" to setOf("ganesha", "shiva", "subrahmanya", "devi"),
        "subrahmanya" to setOf("subrahmanya", "shiva", "ganesha"),
        "devi" to setOf("devi", "lakshmi", "shiva"),
        "lakshmi" to setOf("lakshmi", "devi", "vishnu", "venkateswara"),
        "sai" to setOf("sai", "rama", "shiva"),
        "navagraha" to setOf("navagraha", "shiva", "vishnu")
    )

    fun inferDeityKey(story: Story): String {
        if (story.deityKey.isNotBlank()) return story.deityKey.lowercase()
        val combined = (listOf(story.id, story.categoryId, story.titleTelugu) + story.searchKeywords)
            .joinToString(" ")
            .lowercase()
        return when {
            combined.contains("hanuman") || combined.contains("chalisa") -> "hanuman"
            combined.contains("ramayanam") || combined.contains("rama") -> "rama"
            combined.contains("krishna") || combined.contains("gita") -> "krishna"
            combined.contains("bhagavatam") || combined.contains("vishnu") || combined.contains("prahlada") || combined.contains("dhruva") || combined.contains("alwar") -> "vishnu"
            combined.contains("venkateswara") -> "venkateswara"
            combined.contains("shiva") || combined.contains("siva") || combined.contains("markandeya") || combined.contains("nayanmar") -> "shiva"
            combined.contains("ganesha") || combined.contains("vinayaka") -> "ganesha"
            combined.contains("subramanya") || combined.contains("subrahmanya") -> "subrahmanya"
            combined.contains("lakshmi") -> "lakshmi"
            combined.contains("devi") || combined.contains("durga") -> "devi"
            combined.contains("sai") -> "sai"
            combined.contains("navagraha") -> "navagraha"
            combined.contains("mahabharatam") -> "krishna"
            else -> "vishnu"
        }
    }

    fun inferSongDeityKey(song: DevotionalSong): String {
        if (song.deityKey.isNotBlank()) return song.deityKey.lowercase()
        return when (song.category) {
            SongCategory.RAMA, SongCategory.TYAGARAJA -> "rama"
            SongCategory.KRISHNA -> "krishna"
            SongCategory.SHIVA -> "shiva"
            SongCategory.HANUMAN -> "hanuman"
            SongCategory.DEVI -> "devi"
            SongCategory.ANNAMAYYA, SongCategory.SUPRABHATAM -> "venkateswara"
            else -> {
                val kw = song.searchKeywords.joinToString(" ").lowercase()
                when {
                    kw.contains("shiva") || kw.contains("siva") -> "shiva"
                    kw.contains("rama") -> "rama"
                    kw.contains("hanuman") -> "hanuman"
                    kw.contains("krishna") -> "krishna"
                    kw.contains("lakshmi") || kw.contains("devi") -> "devi"
                    else -> "vishnu"
                }
            }
        }
    }

    fun inferMantraDeityKey(mantra: MantraItem): String {
        if (mantra.deityKey.isNotBlank()) return mantra.deityKey.lowercase()
        val combined = (listOf(mantra.id, mantra.nameTelugu, mantra.deityTelugu, mantra.mantraTextTelugu) + mantra.searchKeywords)
            .joinToString(" ")
            .lowercase()
        return when {
            combined.contains("shiva") || combined.contains("siva") || combined.contains("శివ") -> "shiva"
            combined.contains("hanuman") || combined.contains("హనుమ") -> "hanuman"
            combined.contains("rama") || combined.contains("రామ") -> "rama"
            combined.contains("krishna") || combined.contains("కృష్ణ") || combined.contains("వాసుదేవ") -> "krishna"
            combined.contains("ganesha") || combined.contains("గణ") -> "ganesha"
            combined.contains("devi") || combined.contains("లక్ష్మి") || combined.contains("దుర్గ") -> "devi"
            else -> "vishnu"
        }
    }

    fun recommendForStory(
        story: Story,
        allStories: List<Story>,
        allSongs: List<DevotionalSong>,
        allMantras: List<MantraItem>,
        maxStories: Int = 4,
        maxSongs: Int = 4,
        maxMantras: Int = 3
    ): StoryRecommendations {
        val primaryDeity = inferDeityKey(story)
        val relatedDeities = relatedDeityGroups[primaryDeity] ?: setOf(primaryDeity)

        val storiesRanked = allStories
            .filter { it.id != story.id }
            .mapNotNull { candidate ->
                val candDeity = inferDeityKey(candidate)
                val score = when {
                    story.relatedStoryIds.contains(candidate.id) -> 120
                    candDeity == primaryDeity -> 100
                    candidate.categoryId == story.categoryId -> 85
                    relatedDeities.contains(candDeity) -> 70
                    else -> 0
                }
                if (score > 0) candidate to score else null
            }
            .sortedByDescending { it.second }
            .take(maxStories)
            .map { it.first }

        val songsRanked = allSongs
            .mapNotNull { song ->
                val sDeity = inferSongDeityKey(song)
                val score = when {
                    sDeity == primaryDeity -> 100
                    relatedDeities.contains(sDeity) -> 70
                    else -> 0
                }
                if (score > 0) song to score else null
            }
            .sortedByDescending { it.second }
            .take(maxSongs)
            .map { it.first }

        val mantrasRanked = allMantras
            .mapNotNull { mantra ->
                val mDeity = inferMantraDeityKey(mantra)
                val score = when {
                    mDeity == primaryDeity -> 100
                    relatedDeities.contains(mDeity) -> 65
                    else -> 0
                }
                if (score > 0) mantra to score else null
            }
            .sortedByDescending { it.second }
            .take(maxMantras)
            .map { it.first }

        return StoryRecommendations(
            relatedStories = storiesRanked,
            relatedSongs = songsRanked,
            relatedMantras = mantrasRanked
        )
    }
}
