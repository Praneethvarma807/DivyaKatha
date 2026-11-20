package com.example.service

import com.example.model.TempleCategory
import com.example.model.TempleCollectionType
import com.example.model.TempleRecord
import java.util.Calendar
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class TempleSortOption(val labelEnglish: String, val labelTelugu: String) {
    POPULARITY("Popular", "ప్రసిద్ధమైనవి"),
    NAME_AZ("A–Z", "పేరు క్రమం"),
    NEARBY("Nearby", "సమీప ఆలయాలు"),
    NEWLY_ADDED("Newly Added", "కొత్తగా చేర్చినవి")
}

data class TempleFilterCriteria(
    val query: String = "",
    val state: String? = null,
    val country: String? = null,
    val deityKey: String? = null,
    val category: TempleCategory? = null,
    val collection: TempleCollectionType? = null,
    val festivalKeyword: String? = null,
    val onlyFavorites: Boolean = false,
    val sortOption: TempleSortOption = TempleSortOption.POPULARITY
)

/**
 * 6-Language Multilingual Temple Search, Filter, Distance, and Discovery Engine.
 * Supports Telugu, English, Hindi, Tamil, Kannada, Malayalam queries and cross-script transliterations.
 */
object TempleSearchEngine {

    private val templeAliasClusters: List<Set<String>> = listOf(
        setOf("tirupati", "tirumala", "balaji", "venkateswara", "venkateshwara", "srinivasa", "తిరుపతి", "తిరుమల", "వేంకటేశ్వర", "तिरुपति", "திருப்பதி", "ತಿರುಪತಿ", "തിരുപ്പതി"),
        setOf("jyotirlinga", "jyotirlingam", "dwadasha", "జ్యోతిర్లింగం", "జ్యోతిర్లింగాలు", "ज्योतिर्लिंग", "ஜோதிர்லிங்கம்", "ಜ್ಯೋತಿರ್ಲಿಂಗ", "ജ്യോതിർലിംഗം"),
        setOf("shakti", "shaktipeetha", "peetha", "devi", "durga", "kali", "meenakshi", "kanakadurga", "vaishno", "శక్తిపీఠం", "దేవి", "దుర్గ", "शक्तिपीठ", "देवी", "சக்தி பீடம்", "ಶಕ್ತಿ ಪೀಠ", "ശക്തിപീഠം"),
        setOf("shiva", "siva", "mahadev", "mallikarjuna", "vishwanath", "kashi", "somnath", "kedarnath", "mahakaleshwar", "rameswaram", "brihadeeswarar", "pashupatinath", "శివ", "శివుడు", "కాశీ", "శ్రీశైలం", "शिव", "काशी", "சிவன்", "ಶಿವ", "ശിവൻ"),
        setOf("vishnu", "narayana", "ranganatha", "srirangam", "padmanabha", "jagannath", "puri", "badrinath", "dwarka", "krishna", "guruvayur", "udupi", "narasimha", "yadadri", "simhachalam", "విష్ణు", "నారాయణ", "నరసింహ", "విష్ణువు", "विष्णु", "जगन्नाथ", "விஷ்ணு", "ವಿಷ್ಣು", "വിഷ്ണു"),
        setOf("rama", "ram", "ayodhya", "bhadrachalam", "sitarama", "రామ", "భద్రాచలం", "అయోధ్య", "राम", "अयोध्या", "ராமர்", "ರಾಮ", "രാമൻ"),
        setOf("hanuman", "anjaneya", "balaji", "salasar", "హనుమాన్", "ఆంజనేయ", "हनुमान", "ஹனுமான்", "ಹನುಮಾನ್", "ഹനുമാൻ"),
        setOf("ganesha", "ganesh", "vinayaka", "siddhivinayak", "వినాయక", "గణేశ", "गणेश", "सिद्धिविनायक", "விநாயகர்", "ಗಣೇಶ", "ഗണപതി"),
        setOf("subramanya", "subrahmanya", "murugan", "kartikeya", "batu caves", "సుబ్రహ్మణ్య", "మురుగన్", "सुब्रह्मण्य", "முருகன்", "ಸುಬ್ರಹ್ಮಣ್ಯ", "സുബ്രഹ്മണ്യൻ"),
        setOf("navagraha", "surya", "suryanar", "నవగ్రహ", "సూర్య", "नवग्रह", "நவக்கிரகம்", "ನವಗ್ರಹ", "നവഗ്രഹം"),
        setOf("pancharama", "amaravati", "draksharamam", "పంచారామ", "అమరావతి", "ద్రాక్షారామం"),
        setOf("chardham", "char dham", "చార్ ధామ్", "चार धाम", "சார் தாம்"),
        setOf("divyadesam", "divya desam", "దివ్యదేశం", "திவ்ய தேசம்")
    )

    fun expandTerms(rawQuery: String): Set<String> {
        val cleaned = rawQuery.trim().lowercase()
        if (cleaned.isEmpty()) return emptySet()
        val tokens = cleaned.split(Regex("[\\s,./-]+")).filter { it.isNotBlank() }
        val expanded = linkedSetOf(cleaned)
        expanded.addAll(tokens)
        for (cluster in templeAliasClusters) {
            if (tokens.any { t -> cluster.any { a -> a == t || (t.length >= 3 && a.startsWith(t)) } } ||
                cluster.any { it == cleaned }
            ) {
                expanded.addAll(cluster)
            }
        }
        return expanded
    }

    fun filterAndSort(
        allTemples: List<TempleRecord>,
        criteria: TempleFilterCriteria,
        favoriteIds: Set<String> = emptySet(),
        userLat: Double? = null,
        userLng: Double? = null
    ): List<TempleRecord> {
        val query = criteria.query.trim().lowercase()
        val expanded = expandTerms(query)

        val filtered = allTemples.filter { t ->
            val stateOk = criteria.state.isNullOrBlank() || t.state.equals(criteria.state, ignoreCase = true)
            val countryOk = criteria.country.isNullOrBlank() || t.country.equals(criteria.country, ignoreCase = true)
            val deityOk = criteria.deityKey.isNullOrBlank() || t.mainDeityKey.equals(criteria.deityKey, ignoreCase = true)
            val catOk = criteria.category == null || t.categories.contains(criteria.category)
            val colOk = criteria.collection == null || t.collections.contains(criteria.collection)
            val favOk = !criteria.onlyFavorites || favoriteIds.contains(t.templeId)
            val festOk = criteria.festivalKeyword.isNullOrBlank() ||
                t.festivalsAndRituals.annualFestivals.any { it.contains(criteria.festivalKeyword, ignoreCase = true) } ||
                t.festivalsAndRituals.brahmotsavamInfo.contains(criteria.festivalKeyword, ignoreCase = true)

            stateOk && countryOk && deityOk && catOk && colOk && favOk && festOk
        }

        val scored = if (query.isEmpty()) {
            filtered.map { it to 100 }
        } else {
            filtered.mapNotNull { t ->
                val score = scoreTemple(t, query, expanded)
                if (score > 0) t to score else null
            }
        }

        return when (criteria.sortOption) {
            TempleSortOption.POPULARITY -> {
                if (query.isNotEmpty()) {
                    scored.sortedWith(compareByDescending<Pair<TempleRecord, Int>> { it.second }.thenBy { it.first.popularityRank })
                        .map { it.first }
                } else {
                    scored.map { it.first }.sortedBy { it.popularityRank }
                }
            }
            TempleSortOption.NAME_AZ -> scored.map { it.first }.sortedBy { it.name.lowercase() }
            TempleSortOption.NEWLY_ADDED -> scored.map { it.first }.sortedWith(compareByDescending<TempleRecord> { it.isNewlyAdded }.thenBy { it.popularityRank })
            TempleSortOption.NEARBY -> {
                if (userLat != null && userLng != null) {
                    scored.map { it.first }.sortedBy { distanceKm(userLat, userLng, it.latitude, it.longitude) }
                } else {
                    scored.map { it.first }.sortedBy { it.popularityRank }
                }
            }
        }
    }

    private fun scoreTemple(t: TempleRecord, query: String, expanded: Set<String>): Int {
        var score = 0
        val names = (listOf(t.name) + t.localizedNames.values).map { it.lowercase() }
        val locationFields = listOf(t.city, t.district, t.state, t.country, t.completeAddress).map { it.lowercase() }
        val categoryFields = t.categories.flatMap { listOf(it.titleEnglish, it.titleTelugu, it.id) }.map { it.lowercase() }
        val collectionFields = t.collections.flatMap { listOf(it.titleEnglish, it.titleTelugu) }.map { it.lowercase() }
        val historyBlob = listOf(
            t.mainDeity,
            t.mainDeityTelugu,
            t.tradition,
            t.history.historicalEvidenceEnglish,
            t.history.documentedDynasties.joinToString(" "),
            t.architecture.style
        ).joinToString(" ").lowercase()
        val keywords = t.searchKeywords.map { it.lowercase() }

        if (names.any { it == query }) score += 200
        else if (names.any { it.contains(query) }) score += 140

        if (locationFields.any { it == query }) score += 150
        else if (locationFields.any { it.contains(query) }) score += 110

        if (categoryFields.any { it.contains(query) } || collectionFields.any { it.contains(query) }) score += 115
        if (keywords.any { it == query }) score += 130
        else if (keywords.any { it.contains(query) }) score += 90
        if (historyBlob.contains(query)) score += 70

        if (score == 0) {
            for (term in expanded) {
                if (term.length < 2) continue
                if (names.any { it.contains(term) }) score += 75
                if (locationFields.any { it.contains(term) }) score += 65
                if (categoryFields.any { it.contains(term) } || collectionFields.any { it.contains(term) }) score += 70
                if (keywords.any { it.contains(term) }) score += 60
                if (historyBlob.contains(term)) score += 35
                if (score >= 120) break
            }
        }
        return score
    }

    fun templeOfTheDay(allTemples: List<TempleRecord>): TempleRecord? {
        if (allTemples.isEmpty()) return null
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return allTemples[dayOfYear % allTemples.size]
    }

    fun nearbyTemples(
        target: TempleRecord,
        allTemples: List<TempleRecord>,
        limit: Int = 4
    ): List<Pair<TempleRecord, Double>> {
        return allTemples
            .filter { it.templeId != target.templeId }
            .map { other -> other to distanceKm(target.latitude, target.longitude, other.latitude, other.longitude) }
            .sortedBy { it.second }
            .take(limit)
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
