package com.example.model

enum class TempleCategory(
    val id: String,
    val titleTelugu: String,
    val titleEnglish: String
) {
    SHIVA("shiva", "శివాలయాలు", "Shiva Temples"),
    VISHNU("vishnu", "విష్ణు ఆలయాలు", "Vishnu Temples"),
    DEVI("devi", "దేవీ ఆలయాలు", "Devi Temples"),
    HANUMAN("hanuman", "హనుమాన్ ఆలయాలు", "Hanuman Temples"),
    GANESHA("ganesha", "వినాయక ఆలయాలు", "Ganesha Temples"),
    SUBRAMANYA("subramanya", "సుబ్రహ్మణ్య ఆలయాలు", "Subramanya Temples"),
    NAVAGRAHA("navagraha", "నవగ్రహ ఆలయాలు", "Navagraha Temples"),
    JYOTIRLINGA("jyotirlinga", "జ్యోతిర్లింగాలు", "Jyotirlingas"),
    SHAKTI_PEETHA("shakti_peetha", "శక్తి పీఠాలు", "Shakti Peethas"),
    DIVYA_DESAM("divya_desam", "దివ్య దేశాలు", "Divya Desams"),
    CHAR_DHAM("char_dham", "చార్ ధామ్", "Char Dham"),
    PANCHARAMA("pancharama", "పంచారామ క్షేత్రాలు", "Pancharama Kshetras"),
    PILGRIMAGE("pilgrimage", "ప్రముఖ పుణ్యక్షేత్రాలు", "Pilgrimage Sites")
}

enum class TempleCollectionType(
    val id: String,
    val titleTelugu: String,
    val titleEnglish: String,
    val traditionalTotalNote: String,
    val sourceTraditionNote: String
) {
    JYOTIRLINGAS_12(
        id = "col_12_jyotirlingas",
        titleTelugu = "ద్వాదశ జ్యోతిర్లింగాలు (12)",
        titleEnglish = "12 Jyotirlingas",
        traditionalTotalNote = "Traditional canon: 12 shrines across India",
        sourceTraditionNote = "Based on the Dwadasha Jyotirlinga Stotram and Shiva Purana (Kotirudra Samhita). Regional traditions identify certain sites (such as Vaidyanatha and Nageshwar) at more than one location."
    ),
    SHAKTI_PEETHAS_18(
        id = "col_18_shakti_peethas",
        titleTelugu = "అష్టాదశ మహా శక్తి పీఠాలు (18)",
        titleEnglish = "18 Maha Shakti Peethas",
        traditionalTotalNote = "Ashtadasha canon: 18 Maha Peethas (51/52 in broader Tantric lists)",
        sourceTraditionNote = "Follows Adi Shankaracharya's Ashtadasha Maha Shakti Peetha Stotram. Broader Puranic and Tantric texts (such as Peethanirnaya Tantra) enumerate 51 or 52 Shakti Peethas across South Asia."
    ),
    DIVYA_DESAMS_108(
        id = "col_108_divya_desams",
        titleTelugu = "108 దివ్య దేశాలు",
        titleEnglish = "108 Divya Desams",
        traditionalTotalNote = "Traditional canon: 108 shrines (106 terrestrial, 2 celestial)",
        sourceTraditionNote = "Sacred Vaishnava shrines sung by the twelve Alwar poet-saints in the Nalayira Divya Prabandham (Tamil Vaishnava tradition)."
    ),
    CHAR_DHAM(
        id = "col_char_dham",
        titleTelugu = "చార్ ధామ్ క్షేత్రాలు",
        titleEnglish = "Char Dham",
        traditionalTotalNote = "Pan-India Char Dham (4) & Uttarakhand Chota Char Dham",
        sourceTraditionNote = "Primarily represents Adi Shankaracharya's Pan-India Char Dham (Badrinath, Dwarka, Puri, Rameswaram). The Himalayan Chota Char Dham circuit (Yamunotri, Gangotri, Kedarnath, Badrinath) is also noted where applicable."
    ),
    PANCHARAMA_KSHETRAS(
        id = "col_pancharama",
        titleTelugu = "పంచారామ క్షేత్రాలు (5)",
        titleEnglish = "Pancharama Kshetras",
        traditionalTotalNote = "Andhra Pradesh canon: 5 Shiva shrines",
        sourceTraditionNote = "Five ancient Shiva temples in Andhra Pradesh (Amararama, Draksharama, Somarama, Ksheerarama, Kumararama) associated with the Skanda Purana Tarakasura tradition."
    ),
    HANUMAN_TEMPLES(
        id = "col_hanuman",
        titleTelugu = "ప్రముఖ హనుమాన్ ఆలయాలు",
        titleEnglish = "Important Hanuman Temples",
        traditionalTotalNote = "Curated pan-India & regional shrines",
        sourceTraditionNote = "Major revered shrines dedicated to Lord Hanuman across India."
    ),
    SHIVA_TEMPLES(
        id = "col_shiva",
        titleTelugu = "ప్రముఖ శివాలయాలు",
        titleEnglish = "Important Shiva Temples",
        traditionalTotalNote = "Curated Shaiva heritage shrines",
        sourceTraditionNote = "Includes Jyotirlingas, Pancharama Kshetras, Pancha Bhoota Stalas, and UNESCO-listed Chola temples."
    ),
    VISHNU_TEMPLES(
        id = "col_vishnu",
        titleTelugu = "ప్రముఖ విష్ణు ఆలయాలు",
        titleEnglish = "Important Vishnu Temples",
        traditionalTotalNote = "Curated Vaishnava heritage shrines",
        sourceTraditionNote = "Includes Divya Desams, Swayambhu Kshetras, and major Narasimha, Rama, Krishna, and Venkateswara temples."
    ),
    DEVI_TEMPLES(
        id = "col_devi",
        titleTelugu = "ప్రముఖ దేవీ ఆలయాలు",
        titleEnglish = "Famous Devi Temples",
        traditionalTotalNote = "Curated Shakta heritage shrines",
        sourceTraditionNote = "Major shrines of Durga, Lakshmi, Meenakshi, Kali, Bhramaramba, and Vaishno Devi."
    ),
    AP_TELANGANA(
        id = "col_ap_ts",
        titleTelugu = "ఆంధ్రప్రదేశ్ & తెలంగాణ ఆలయాలు",
        titleEnglish = "Andhra Pradesh & Telangana",
        traditionalTotalNote = "Telugu states pilgrimage heritage",
        sourceTraditionNote = "Prominent shrines across Andhra Pradesh and Telangana with documented historical and devotional traditions."
    ),
    SOUTH_INDIA(
        id = "col_south_india",
        titleTelugu = "దక్షిణ భారత ప్రముఖ ఆలయాలు",
        titleEnglish = "Famous Temples of South India",
        traditionalTotalNote = "AP, Telangana, Tamil Nadu, Karnataka & Kerala",
        sourceTraditionNote = "Renowned Dravidian, Vesara, and Kerala architectural temples across South India."
    ),
    ACROSS_INDIA(
        id = "col_across_india",
        titleTelugu = "భారతదేశం & ప్రపంచ ప్రముఖ ఆలయాలు",
        titleEnglish = "Famous Temples Across India & Worldwide",
        traditionalTotalNote = "Curated pan-India & international directory",
        sourceTraditionNote = "A growing, accuracy-first directory spanning major Indian states and notable international Hindu temples."
    )
}

enum class TemplePhotoCategory(val labelEnglish: String, val labelTelugu: String) {
    EXTERIOR("Exterior", "ఆలయ బాహ్య దృశ్యం"),
    GOPURAM("Gopuram", "గోపురం"),
    MANDAPAM("Mandapam", "మండపం"),
    SCULPTURES("Sculptures", "శిల్పకళ"),
    SURROUNDINGS("Surroundings", "పరిసరాలు"),
    FESTIVAL("Festival", "ఉత్సవం"),
    HISTORICAL("Historical", "చారిత్రక చిత్రం")
}

data class TemplePhoto(
    val id: String,
    val thumbUrl: String,
    val fullUrl: String,
    val captionEnglish: String,
    val captionTelugu: String = "",
    val category: TemplePhotoCategory = TemplePhotoCategory.EXTERIOR,
    val sourceName: String,
    val sourceUrl: String,
    val creator: String,
    val license: String,
    val licenseUrl: String
)

/**
 * Strictly separates documented historical evidence, living religious traditions,
 * and Puranic legends (Sthala Puranam) so legends are never presented as verified historical fact.
 */
data class TempleHistorySection(
    val originSummaryEnglish: String,
    val originSummaryTelugu: String,
    val historicalEvidenceEnglish: String,
    val historicalEvidenceTelugu: String,
    val traditionalBeliefsEnglish: String,
    val traditionalBeliefsTelugu: String,
    val sthalaPuranamEnglish: String,
    val sthalaPuranamTelugu: String,
    val documentedDynasties: List<String>,
    val historicalMilestones: List<String>,
    val culturalSignificanceEnglish: String,
    val culturalSignificanceTelugu: String
)

data class TempleArchitectureInfo(
    val style: String,
    val gopuramDetails: String,
    val mandapams: String,
    val garbhagriha: String,
    val sculptures: String,
    val inscriptions: String,
    val uniqueFeatures: String
)

data class TempleFestivalAndRituals(
    val annualFestivals: List<String>,
    val brahmotsavamInfo: String,
    val dailyPujaOverview: String,
    val aartiInfo: String,
    val traditionalRituals: String,
    val festivalHistoryNote: String,
    val scheduleDisclaimer: String = "Exact puja timings and lunar festival dates vary annually. Please verify live schedules on the official temple website before planning your visit."
)

data class TempleVisitorInfo(
    val openingClosingHours: String,
    val darshanTimings: String,
    val sevaDetails: String,
    val ticketBookingInfo: String,
    val dressCode: String,
    val contactInfo: String,
    val officialWebsite: String?,
    val bookingUrl: String?,
    val accessibilityInfo: String,
    val nearbyFacilities: String,
    val verificationNote: String = "Timings, dress code, and online seva quotas are subject to change by temple administration. Confirm on the official website prior to travel."
)

data class TempleReference(
    val title: String,
    val publisher: String,
    val url: String
)

data class TempleRecord(
    val templeId: String,
    val name: String,
    val localizedNames: Map<AppLanguage, String>,
    val mainDeity: String,
    val mainDeityTelugu: String,
    val mainDeityKey: String,
    val otherDeities: List<String>,
    val tradition: String,
    val state: String,
    val district: String,
    val city: String,
    val country: String = "India",
    val completeAddress: String,
    val latitude: Double,
    val longitude: Double,
    val introduction: Map<AppLanguage, String>,
    val history: TempleHistorySection,
    val religiousSignificance: Map<AppLanguage, String>,
    val architecture: TempleArchitectureInfo,
    val festivalsAndRituals: TempleFestivalAndRituals,
    val visitorInfo: TempleVisitorInfo,
    val wikimediaCommonsCategory: String? = null,
    val wikipediaPageTitle: String? = null,
    val imageGallery: List<TemplePhoto> = emptyList(),
    val references: List<TempleReference>,
    val categories: List<TempleCategory>,
    val collections: List<TempleCollectionType>,
    val relatedTemples: List<String> = emptyList(),
    val relatedStoryIds: List<String> = emptyList(),
    val relatedSongIds: List<String> = emptyList(),
    val relatedMantraIds: List<String> = emptyList(),
    val nearbyDestinations: List<String> = emptyList(),
    val searchKeywords: List<String> = emptyList(),
    val popularityRank: Int = 50,
    val isFeatured: Boolean = false,
    val isNewlyAdded: Boolean = false,
    val lastVerifiedAt: String = "2026-11-20"
) {
    fun nameFor(language: AppLanguage): String =
        localizedNames[language]?.takeIf { it.isNotBlank() }
            ?: localizedNames[AppLanguage.TELUGU]?.takeIf { it.isNotBlank() }
            ?: name

    fun nameTelugu(): String = localizedNames[AppLanguage.TELUGU] ?: name

    fun locationShort(): String = listOf(city, state, if (country != "India") country else "")
        .filter { it.isNotBlank() }
        .joinToString(", ")

    fun hasDetailedTranslation(language: AppLanguage): Boolean =
        language == AppLanguage.TELUGU || language == AppLanguage.ENGLISH || introduction.containsKey(language)
}
