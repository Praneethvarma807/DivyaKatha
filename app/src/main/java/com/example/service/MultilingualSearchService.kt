package com.example.service

import com.example.model.DevotionalSong
import com.example.model.FestivalItem
import com.example.model.MantraItem
import com.example.model.Story
import com.example.model.StoryEpisode
import com.example.model.TempleItem

data class EpisodeSearchHit(
    val story: Story,
    val chapterId: String,
    val chapterTitle: String,
    val episode: StoryEpisode,
    val score: Int
)

data class QuoteSearchHit(
    val id: String,
    val quoteTelugu: String,
    val sourceTelugu: String,
    val storyId: String,
    val episodeId: String,
    val score: Int
)

data class MultilingualSearchResults(
    val stories: List<Story> = emptyList(),
    val episodes: List<EpisodeSearchHit> = emptyList(),
    val songs: List<DevotionalSong> = emptyList(),
    val mantras: List<MantraItem> = emptyList(),
    val temples: List<TempleItem> = emptyList(),
    val festivals: List<FestivalItem> = emptyList(),
    val quotes: List<QuoteSearchHit> = emptyList()
) {
    val isEmpty: Boolean
        get() = stories.isEmpty() && episodes.isEmpty() && songs.isEmpty() &&
            mantras.isEmpty() && temples.isEmpty() && festivals.isEmpty() && quotes.isEmpty()
}

/**
 * Advanced Multilingual & Transliteration Search Engine across Telugu, English, Hindi,
 * Tamil, Kannada, and Malayalam with spelling variation expansion, exact-match prioritization,
 * weighted ranking, and duplicate elimination.
 */
object MultilingualSearchService {

    /**
     * Cross-script devotional alias clusters. Typing ANY term (or prefix) in a cluster
     * automatically expands matches across all Telugu, English, Hindi, Tamil, Kannada,
     * and Malayalam equivalents.
     */
    private val aliasClusters: List<Set<String>> = listOf(
        setOf(
            "siva", "shiva", "shiv", "shivaa", "sivudu", "shankar", "shankara", "mahadeva", "mahadev",
            "rudra", "neelakanta", "lingashtakam", "bilvashtakam", "srisailam", "shivaratri", "nayanmar",
            "markandeya", "శివ", "శివుడు", "మహాదేవ", "శంకర", "శివ పురాణం", "శివ తాండవం",
            "शिव", "शंकर", "महादेव", "சிவன்", "ಶಿವ", "ശിവൻ"
        ),
        setOf(
            "rama", "ram", "sriram", "sri ram", "srirama", "ramudu", "ramachandra", "ramayanam", "ramayana",
            "sita", "seetha", "seeta", "ayodhya", "bhadrachalam", "ramadasu", "sundara kanda", "bala kanda",
            "రామ", "శ్రీరామ", "శ్రీరాముడు", "రామాయణం", "రామ కథలు", "సీత", "అయోధ్య",
            "राम", "श्रीराम", "रामायण", "ராமர்", "ராமாயணம்", "ರಾಮ", "രാമൻ"
        ),
        setOf(
            "hanuman", "hanuma", "hanumantha", "anjaneya", "anjaneyudu", "maruti", "bajrang", "bajrangbali",
            "chalisa", "hanuman chalisa", "pavanaputra", "sanjeevani", "lanka", "sundara",
            "హనుమాన్", "హనుమంతుడు", "ఆంజనేయుడు", "మారుతి", "హనుమాన్ చాలీసా", "హనుమాన్ చరిత్ర",
            "हनुमान", "आंजनेय", "ஹனுமான்", "ಹನುಮಾನ್", "ഹനുമാൻ"
        ),
        setOf(
            "krishna", "krsna", "krisna", "kannayya", "gopala", "gopal", "govinda", "madhava", "vasudeva",
            "bhagavatam", "bhagavatham", "gita", "bhagavad gita", "geetha", "radha", "rukmini", "kuchela",
            "govardhana", "kaliya", "janmashtami", "కృష్ణ", "శ్రీకృష్ణ", "శ్రీకృష్ణుడు", "కృష్ణ లీలలు",
            "భాగవతం", "భగవద్గీత", "గోవింద", "कृष्ण", "भगवद्गीता", "भागवत",
            "கிருஷ்ணர்", "பகவத் கீதை", "ಕೃಷ್ಣ", "കൃഷ്ണൻ"
        ),
        setOf(
            "lakshmi", "laxmi", "mahalakshmi", "sri lakshmi", "devi", "durga", "parvati", "lalita",
            "saraswati", "amman", "ammavaru", "kanakadurga", "mahatmyam", "dasara", "deepavali",
            "లక్ష్మి", "లక్ష్మీ", "మహాలక్ష్మి", "దేవి", "దేవీ", "దుర్గ", "పార్వతి", "సరస్వతి",
            "लक्ष्मी", "देवी", "दुर्गा", "லட்சுமி", "தேவி", "ಲಕ್ಷ್ಮಿ", "ലക്ഷ്മി"
        ),
        setOf(
            "ganesha", "ganesh", "ganapathi", "ganapati", "vinayaka", "vinayak", "vigneshwara", "vighneswara",
            "gajanana", "lambodara", "chavithi", "వినాయక", "వినాయకుడు", "గణేశ", "గణపతి", "విఘ్నేశ్వర",
            "गणेश", "विनायक", "गणपति", "விநாயகர்", "ಗಣೇಶ", "ഗണപതി"
        ),
        setOf(
            "vishnu", "narayana", "hari", "venkateswara", "venkateshwara", "balaji", "tirumala", "tirupati",
            "annamayya", "suprabhatam", "narasimha", "prahlada", "dhruva", "gajendra", "alwar", "vaikunta",
            "విష్ణు", "మహావిష్ణువు", "నారాయణ", "వేంకటేశ్వర", "తిరుమల", "అన్నమయ్య", "ప్రహ్లాద", "ధ్రువ", "నరసింహ",
            "विष्णु", "नारायण", "वेंकटेश्वर", "விஷ்ணு", "நாராயணன்", "ವಿಷ್ಣು", "വിഷ്ണു"
        ),
        setOf(
            "subrahmanya", "subramanya", "murugan", "kartikeya", "shanmukha", "kumara", "skanda",
            "సుబ్రహ్మణ్య", "కుమారస్వామి", "షణ్ముఖ", "सुब्रह्मण्य", "முருகன்", "ಸುಬ್ರಹ್ಮಣ್ಯ", "സുബ്രഹ്മണ്യൻ"
        ),
        setOf(
            "sai", "saibaba", "sai baba", "shirdi", "sainath", "dwarakamayi",
            "సాయి", "సాయిబాబా", "షిర్డీ", "साईं", "சாய்பாபா", "ಸಾಯಿಬಾಬಾ", "സായിബാബ"
        ),
        setOf(
            "mahabharatam", "mahabharata", "mahabharat", "pandavas", "arjuna", "bheema", "draupadi", "vyasa",
            "మహాభారతం", "పాండవులు", "అర్జునుడు", "महाभारत", "மகாபாரதம்", "ಮಹಾಭಾರತ", "മഹാഭാരതം"
        ),
        setOf(
            "navagraha", "graha", "surya", "shani", "guru", "rahu", "ketu",
            "నవగ్రహ", "నవగ్రహాలు", "సూర్య", "శని", "नवग्रह", "நவக்கிரகம்", "ನವಗ್ರಹ", "നവഗ്രഹം"
        ),
        setOf(
            "ugadi", "festival", "panduga", "navami", "ekadasi", "karthika", "diwali", "deepavali",
            "ఉగాది", "పండుగ", "నవమి", "ఏకాదశి", "కార్తీక", "దీపావళి", "దసరా",
            "उगादि", "दीपावली", "दशहरा", "தீபாவளி", "ಯುಗಾದಿ", "ദീപാവലി"
        )
    )

    val liveSuggestions: List<String> = listOf(
        "Siva", "Rama", "Hanuman", "Krishna", "Lakshmi", "Ganesha",
        "శివ", "శ్రీరాముడు", "హనుమాన్", "కృష్ణ", "లక్ష్మి", "వినాయకుడు",
        "అన్నమయ్య", "భాగవతం", "భగవద్గీత", "సాయిబాబా", "తిరుమల", "నవగ్రహ"
    )

    fun suggestionsFor(query: String): List<String> {
        val q = normalize(query)
        if (q.isEmpty()) return liveSuggestions.take(10)
        val expanded = expandTokens(q)
        return liveSuggestions.filter { suggestion ->
            val norm = normalize(suggestion)
            norm.contains(q) || expanded.any { norm.contains(it) }
        }.distinct().take(8)
    }

    fun search(
        rawQuery: String,
        stories: List<Story>,
        songs: List<DevotionalSong>,
        mantras: List<MantraItem>,
        temples: List<TempleItem>,
        festivals: List<FestivalItem>,
        quotes: List<QuoteSearchHit> = emptyList()
    ): MultilingualSearchResults {
        val normalizedQuery = normalize(rawQuery)
        if (normalizedQuery.isEmpty()) return MultilingualSearchResults()

        val queryTokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
        val expandedTerms = expandTokens(normalizedQuery)

        // 1. Stories (deduplicated by id, ranked by relevance)
        val scoredStories = stories.mapNotNull { story ->
            val score = scoreFields(
                rawQuery = normalizedQuery,
                queryTokens = queryTokens,
                expandedTerms = expandedTerms,
                primaryTitles = listOf(story.titleTelugu, story.titleEnglish, story.deityDisplayTelugu),
                aliases = story.searchKeywords + listOf(story.deityKey, story.categoryId),
                descriptions = listOf(
                    story.subtitleTelugu,
                    story.subtitleEnglish,
                    story.introTelugu,
                    story.introEnglish,
                    story.chapters.joinToString(" ") { it.titleTelugu + " " + it.titleEnglish }
                )
            )
            if (score > 0) story to score else null
        }.sortedByDescending { it.second }.distinctBy { it.first.id }.map { it.first }

        // 2. Episodes (direct episode matches across all stories)
        val scoredEpisodes = stories.flatMap { story ->
            story.chapters.flatMap { chapter ->
                chapter.episodes.mapNotNull { ep ->
                    val score = scoreFields(
                        rawQuery = normalizedQuery,
                        queryTokens = queryTokens,
                        expandedTerms = expandedTerms,
                        primaryTitles = listOf(ep.titleTelugu, ep.titleEnglish),
                        aliases = story.searchKeywords + listOf(story.deityKey, chapter.titleTelugu),
                        descriptions = listOf(ep.summaryTelugu, ep.summaryEnglish, ep.moralTelugu)
                    )
                    if (score >= 45) {
                        EpisodeSearchHit(
                            story = story,
                            chapterId = chapter.id,
                            chapterTitle = chapter.titleTelugu,
                            episode = ep,
                            score = score
                        )
                    } else null
                }
            }
        }.sortedByDescending { it.score }.distinctBy { it.episode.id }.take(20)

        // 3. Songs
        val scoredSongs = songs.mapNotNull { song ->
            val score = scoreFields(
                rawQuery = normalizedQuery,
                queryTokens = queryTokens,
                expandedTerms = expandedTerms,
                primaryTitles = listOf(song.titleTelugu, song.titleEnglish),
                aliases = song.searchKeywords + listOf(song.deityKey, song.category.titleTelugu, song.category.titleEnglish),
                descriptions = listOf(song.artistOrComposerTelugu, song.meaningTelugu)
            )
            if (score > 0) song to score else null
        }.sortedByDescending { it.second }.distinctBy { it.first.id }.map { it.first }

        // 4. Mantras & Slokas
        val scoredMantras = mantras.mapNotNull { mantra ->
            val score = scoreFields(
                rawQuery = normalizedQuery,
                queryTokens = queryTokens,
                expandedTerms = expandedTerms,
                primaryTitles = listOf(mantra.nameTelugu, mantra.deityTelugu),
                aliases = mantra.searchKeywords + listOf(mantra.deityKey),
                descriptions = listOf(mantra.mantraTextTelugu, mantra.benefitTelugu)
            )
            if (score > 0) mantra to score else null
        }.sortedByDescending { it.second }.distinctBy { it.first.id }.map { it.first }

        // 5. Temples
        val scoredTemples = temples.mapNotNull { temple ->
            val score = scoreFields(
                rawQuery = normalizedQuery,
                queryTokens = queryTokens,
                expandedTerms = expandedTerms,
                primaryTitles = listOf(temple.nameTelugu, temple.deityTelugu),
                aliases = temple.searchKeywords,
                descriptions = listOf(temple.locationTelugu, temple.historyTelugu)
            )
            if (score > 0) temple to score else null
        }.sortedByDescending { it.second }.distinctBy { it.first.id }.map { it.first }

        // 6. Festivals
        val scoredFestivals = festivals.mapNotNull { fest ->
            val score = scoreFields(
                rawQuery = normalizedQuery,
                queryTokens = queryTokens,
                expandedTerms = expandedTerms,
                primaryTitles = listOf(fest.nameTelugu),
                aliases = fest.searchKeywords + listOf(fest.deityKey),
                descriptions = listOf(fest.significanceTelugu, fest.storyTelugu, fest.dateLabelTelugu)
            )
            if (score > 0) fest to score else null
        }.sortedByDescending { it.second }.distinctBy { it.first.id }.map { it.first }

        // 7. Quotes
        val scoredQuotes = quotes.mapNotNull { quote ->
            val score = scoreFields(
                rawQuery = normalizedQuery,
                queryTokens = queryTokens,
                expandedTerms = expandedTerms,
                primaryTitles = listOf(quote.sourceTelugu),
                aliases = emptyList(),
                descriptions = listOf(quote.quoteTelugu)
            )
            if (score > 0) quote.copy(score = score) else null
        }.sortedByDescending { it.score }.distinctBy { it.id }

        return MultilingualSearchResults(
            stories = scoredStories,
            episodes = scoredEpisodes,
            songs = scoredSongs,
            mantras = scoredMantras,
            temples = scoredTemples,
            festivals = scoredFestivals,
            quotes = scoredQuotes
        )
    }

    internal fun expandTokens(normalizedQuery: String): Set<String> {
        val result = linkedSetOf(normalizedQuery)
        val tokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
        result.addAll(tokens)

        for (cluster in aliasClusters) {
            val matchedCluster = cluster.any { alias ->
                alias == normalizedQuery ||
                    (normalizedQuery.length >= 3 && (alias.startsWith(normalizedQuery) || normalizedQuery.startsWith(alias))) ||
                    tokens.any { t ->
                        t == alias || (t.length >= 3 && (alias.startsWith(t) || t.startsWith(alias)))
                    }
            }
            if (matchedCluster) {
                result.addAll(cluster)
            }
        }
        return result
    }

    private fun scoreFields(
        rawQuery: String,
        queryTokens: List<String>,
        expandedTerms: Set<String>,
        primaryTitles: List<String>,
        aliases: List<String>,
        descriptions: List<String>
    ): Int {
        var score = 0
        val normTitles = primaryTitles.map { normalize(it) }.filter { it.isNotEmpty() }
        val normAliases = aliases.map { normalize(it) }.filter { it.isNotEmpty() }
        val normDescriptions = descriptions.map { normalize(it) }.filter { it.isNotEmpty() }

        // Exact & prefix matches on raw query get highest priority
        for (title in normTitles) {
            when {
                title == rawQuery -> score += 200
                title.startsWith(rawQuery) -> score += 140
                title.contains(rawQuery) -> score += 100
            }
        }
        for (alias in normAliases) {
            when {
                alias == rawQuery -> score += 150
                alias.startsWith(rawQuery) -> score += 110
                alias.contains(rawQuery) -> score += 80
            }
        }
        for (desc in normDescriptions) {
            if (desc.contains(rawQuery)) score += 45
        }

        // Cross-script / transliteration alias expansion
        for (term in expandedTerms) {
            if (term == rawQuery || term.length < 2) continue
            if (normTitles.any { it.contains(term) }) {
                score += 75
            } else if (normAliases.any { it == term || it.contains(term) }) {
                score += 65
            } else if (normDescriptions.any { it.contains(term) }) {
                score += 25
            }
        }

        // Partial multi-word token bonus
        if (queryTokens.size > 1) {
            val combined = (normTitles + normAliases + normDescriptions).joinToString(" ")
            val matchedTokens = queryTokens.count { combined.contains(it) }
            if (matchedTokens == queryTokens.size) {
                score += 40
            }
        }

        return score
    }

    private fun normalize(input: String): String {
        return input.trim()
            .lowercase()
            .replace(Regex("[\\p{Punct}—–•]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
