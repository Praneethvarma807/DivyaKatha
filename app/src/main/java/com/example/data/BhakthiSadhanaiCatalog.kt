package com.example.data

import androidx.annotation.DrawableRes
import com.example.model.AppRoute

enum class BhakthiCategory(val key: String, val labelTelugu: String, val labelEnglish: String) {
    ALL("all", "అన్నీ", "All"),
    STORIES("stories", "భక్తి కథలు", "Sacred Stories"),
    BALALA_BHAKTI("balala", "బాలల భక్తి", "Kids Bhakti"),
    DRUSHYA_KATHALU("drushya", "దృశ్య కథలు", "Visual Stories"),
    BHAKTI_SEVALU("sevalu", "భక్తి సేవలు", "Bhakti Sevalu"),
    SONGS("songs", "భక్తి గీతాలు", "Devotional Songs"),
    TEMPLES("temples", "పుణ్యక్షేత్రాలు", "Sacred Temples"),
    FESTIVALS("festivals", "పండుగలు", "Festivals"),
    GALLERY("gallery", "దేవతా చిత్రాలు", "Deity Gallery"),
    WALLPAPERS("wallpapers", "HD వాల్‌పేపర్లు", "HD Wallpapers")
}

data class BhakthiHubItem(
    val id: String,
    val sourceId: String,
    val category: BhakthiCategory,
    val titleTelugu: String,
    val titleEnglish: String,
    val subtitleTelugu: String,
    val descriptionTelugu: String,
    val deityKey: String,
    @DrawableRes val imageRes: Int,
    val targetRoute: AppRoute,
    val badgeTelugu: String,
    val searchKeywords: List<String> = emptyList()
)

enum class SadhanaiCategory(val key: String, val labelTelugu: String, val labelEnglish: String) {
    ALL("all", "అన్నీ", "All"),
    JAPAM_MANTRAS("mantras", "జపం & మంత్రాలు", "Japa & Mantras"),
    POOJA_SEVALU("pooja", "నిత్య పూజ & సేవలు", "Pooja & Sevalu"),
    STOTRAS("stotras", "స్తోత్రాలు & శ్లోకాలు", "Stotras & Slokas"),
    DHYANA("dhyana", "ధ్యానం (Meditation)", "Meditation"),
    TRACKERS("trackers", "సాధన ట్రాకర్లు", "Sadhana Trackers")
}

enum class SadhanaiPracticeType {
    JAPAMALA,
    MANTRA_CHANT,
    DAILY_POOJA,
    BHAKTI_SEVA,
    MEDITATION_TIMER,
    STOTRA_RECITATION,
    PRAYER_JOURNAL,
    VRATHAM_TRACKER,
    PANCHANGAM,
    QUIZ
}

data class SadhanaiActivityItem(
    val id: String,
    val sourceId: String,
    val category: SadhanaiCategory,
    val practiceType: SadhanaiPracticeType,
    val titleTelugu: String,
    val titleEnglish: String,
    val subtitleTelugu: String,
    val descriptionTelugu: String,
    val durationLabelTelugu: String,
    val defaultMinutes: Int = 5,
    val chantOrSlokaLines: List<String> = emptyList(),
    val stepsTelugu: List<String> = emptyList(),
    val benefitTelugu: String = "",
    @DrawableRes val imageRes: Int,
    val launchRoute: AppRoute? = null,
    val mantraIndex: Int? = null,
    val searchKeywords: List<String> = emptyList()
)

/**
 * Unified, zero-truncation catalog builders for Bhakthi (See All) and Sadhanai (See All).
 * Every single real repository record is included with direct routing and interactive launch actions.
 */
object BhakthiSadhanaiCatalog {

    fun buildAllBhakthiItems(repository: DevotionalRepository): List<BhakthiHubItem> {
        val items = mutableListOf<BhakthiHubItem>()

        // 1. All Stories (Epics, Puranas, Charitras, and Balala Bhakti)
        repository.stories.forEach { story ->
            val isBalala = story.categoryId == "cat_balala_bhakti"
            val totalEps = story.chapters.sumOf { it.episodes.size }
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_story_${story.id}",
                    sourceId = story.id,
                    category = if (isBalala) BhakthiCategory.BALALA_BHAKTI else BhakthiCategory.STORIES,
                    titleTelugu = story.titleTelugu,
                    titleEnglish = story.titleEnglish.ifBlank { story.subtitleTelugu },
                    subtitleTelugu = story.subtitleTelugu,
                    descriptionTelugu = story.introTelugu,
                    deityKey = story.deityKey,
                    imageRes = story.imageRes,
                    targetRoute = AppRoute.StoryDetail(story.id),
                    badgeTelugu = if (isBalala) "బాలల భక్తి" else "$totalEps అధ్యాయాలు",
                    searchKeywords = story.searchKeywords + listOf(story.titleEnglish, story.deityDisplayTelugu)
                )
            )
        }

        // 2. All Drushya Kathalu (Visual Stories)
        repository.animatedStories.forEach { anim ->
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_drushya_${anim.id}",
                    sourceId = anim.id,
                    category = BhakthiCategory.DRUSHYA_KATHALU,
                    titleTelugu = anim.titleTelugu,
                    titleEnglish = "Visual Story • ${anim.scenes.size} Scenes",
                    subtitleTelugu = anim.categoryTelugu,
                    descriptionTelugu = anim.descriptionTelugu.ifBlank { anim.scenes.firstOrNull()?.narrationTelugu.orEmpty() },
                    deityKey = anim.deityKey,
                    imageRes = anim.imageRes,
                    targetRoute = AppRoute.AnimatedStories(anim.id),
                    badgeTelugu = "${anim.scenes.size} దృశ్యాలు",
                    searchKeywords = anim.searchKeywords + listOf(anim.deityDisplayTelugu, "drushya", "visual")
                )
            )
        }

        // 3. All Bhakthi Sevalu
        repository.bhaktiSevalu.forEach { seva ->
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_seva_${seva.id}",
                    sourceId = seva.id,
                    category = BhakthiCategory.BHAKTI_SEVALU,
                    titleTelugu = seva.titleTelugu,
                    titleEnglish = seva.titleEnglish,
                    subtitleTelugu = seva.categoryTelugu,
                    descriptionTelugu = seva.shortDescriptionTelugu,
                    deityKey = seva.deityKey,
                    imageRes = seva.imageRes,
                    targetRoute = AppRoute.BhaktiSevaDetail(seva.id),
                    badgeTelugu = seva.bestTimeTelugu.take(18),
                    searchKeywords = seva.searchKeywords + listOf(seva.titleEnglish, seva.deityDisplayTelugu)
                )
            )
        }

        // 4. All Devotional Songs
        repository.songs.forEach { song ->
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_song_${song.id}",
                    sourceId = song.id,
                    category = BhakthiCategory.SONGS,
                    titleTelugu = song.titleTelugu,
                    titleEnglish = song.titleEnglish.ifBlank { song.category.titleEnglish },
                    subtitleTelugu = song.artistOrComposerTelugu,
                    descriptionTelugu = song.meaningTelugu,
                    deityKey = song.deityKey,
                    imageRes = song.imageRes,
                    targetRoute = AppRoute.Songs,
                    badgeTelugu = song.durationLabel,
                    searchKeywords = song.searchKeywords + listOf(song.titleEnglish, song.category.titleEnglish, "song", "bhajan")
                )
            )
        }

        // 5. All Sacred Temples
        repository.temples.forEach { temple ->
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_temple_${temple.id}",
                    sourceId = temple.id,
                    category = BhakthiCategory.TEMPLES,
                    titleTelugu = temple.nameTelugu,
                    titleEnglish = temple.stateEnglish.ifBlank { temple.locationTelugu },
                    subtitleTelugu = temple.locationTelugu,
                    descriptionTelugu = temple.historyTelugu,
                    deityKey = temple.deityKey,
                    imageRes = temple.imageRes,
                    targetRoute = AppRoute.TempleDetail(temple.id),
                    badgeTelugu = temple.stateEnglish.ifBlank { "పుణ్యక్షేత్రం" },
                    searchKeywords = temple.searchKeywords + listOf(temple.stateEnglish, temple.deityTelugu, "temple")
                )
            )
        }

        // 6. All Festivals
        repository.festivals.forEach { fest ->
            val festImage = DeityGalleryCatalog.drawableForDeity(fest.deityKey.ifBlank { "venkateswara" })
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_festival_${fest.id}",
                    sourceId = fest.id,
                    category = BhakthiCategory.FESTIVALS,
                    titleTelugu = fest.nameTelugu,
                    titleEnglish = fest.dateLabelTelugu,
                    subtitleTelugu = "${fest.monthTagTelugu} • ${fest.dateLabelTelugu}",
                    descriptionTelugu = fest.significanceTelugu,
                    deityKey = fest.deityKey,
                    imageRes = festImage,
                    targetRoute = AppRoute.Panchangam,
                    badgeTelugu = fest.monthTagTelugu,
                    searchKeywords = fest.searchKeywords + listOf(fest.nameTelugu, "festival", "panduga")
                )
            )
        }

        // 7. All Deity Gallery Sections
        repository.deityGallerySections.forEach { section ->
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_gallery_${section.deityKey}",
                    sourceId = section.deityKey,
                    category = BhakthiCategory.GALLERY,
                    titleTelugu = "${section.nameTelugu} చిత్రమాలిక",
                    titleEnglish = "${section.nameEnglish} Gallery",
                    subtitleTelugu = section.mantraTelugu,
                    descriptionTelugu = section.descriptionTelugu,
                    deityKey = section.deityKey,
                    imageRes = section.primaryImageRes,
                    targetRoute = AppRoute.DeityGallery(section.deityKey),
                    badgeTelugu = "చిత్రమాలిక",
                    searchKeywords = listOf(section.nameTelugu, section.nameEnglish, section.deityKey, "gallery")
                )
            )
        }

        // 8. All HD Wallpapers
        repository.wallpapers.forEach { wp ->
            items.add(
                BhakthiHubItem(
                    id = "bhakthi_wallpaper_${wp.id}",
                    sourceId = wp.id,
                    category = BhakthiCategory.WALLPAPERS,
                    titleTelugu = wp.titleTelugu,
                    titleEnglish = wp.resolutionLabel,
                    subtitleTelugu = wp.categoryTelugu,
                    descriptionTelugu = wp.blessingQuoteTelugu,
                    deityKey = wp.deityKey,
                    imageRes = wp.imageRes,
                    targetRoute = AppRoute.Wallpapers,
                    badgeTelugu = wp.resolutionLabel,
                    searchKeywords = wp.searchKeywords + listOf(wp.categoryTelugu, "wallpaper", "hd")
                )
            )
        }

        return items
    }

    fun filterBhakthiItems(
        items: List<BhakthiHubItem>,
        category: BhakthiCategory,
        query: String
    ): List<BhakthiHubItem> {
        val q = query.trim().lowercase()
        return items.filter { item ->
            val catMatch = category == BhakthiCategory.ALL || item.category == category
            val queryMatch = q.isEmpty() ||
                item.titleTelugu.lowercase().contains(q) ||
                item.titleEnglish.lowercase().contains(q) ||
                item.subtitleTelugu.lowercase().contains(q) ||
                item.descriptionTelugu.lowercase().contains(q) ||
                item.deityKey.lowercase().contains(q) ||
                item.searchKeywords.any { it.lowercase().contains(q) }
            catMatch && queryMatch
        }
    }

    fun buildAllSadhanaiActivities(repository: DevotionalRepository): List<SadhanaiActivityItem> {
        val activities = mutableListOf<SadhanaiActivityItem>()

        // 1. Core Japamala 108-bead interactive practice
        activities.add(
            SadhanaiActivityItem(
                id = "sadhanai_japamala_108",
                sourceId = "japamala",
                category = SadhanaiCategory.JAPAM_MANTRAS,
                practiceType = SadhanaiPracticeType.JAPAMALA,
                titleTelugu = "108 పూసల మంత్ర జపమాల",
                titleEnglish = "108-Bead Mantra Japamala",
                subtitleTelugu = "నిత్య నామస్మరణ & జప సాధన",
                descriptionTelugu = "రుద్రాక్ష / తులసి 108 పూసల డిజిటల్ జపమాలతో మీ ఇష్టదైవ మంత్రాన్ని ఆడియో మరియు కంపనంతో జపించండి.",
                durationLabelTelugu = "108 పూసలు • నిత్యం",
                defaultMinutes = 10,
                stepsTelugu = listOf(
                    "ప్రశాంతమైన స్థలంలో తూర్పు లేదా ఉత్తర ముఖంగా కూర్చోండి.",
                    "మీ ఇష్టదైవ మంత్రాన్ని ఎంచుకుని 108 పూసల జపం ప్రారంభించండి.",
                    "ప్రతి పూసతో మనస్సులో దైవ రూపాన్ని స్మరించండి."
                ),
                benefitTelugu = "మనశ్శాంతి, ఏకాగ్రత మరియు ఆధ్యాత్మిక శక్తి పెరుగుతుంది.",
                imageRes = DeityGalleryCatalog.drawableForDeity("shiva"),
                launchRoute = AppRoute.Japamala,
                searchKeywords = listOf("japamala", "japa", "108", "beads", "mantra", "జపమాల")
            )
        )

        // 2. Interactive Daily Pooja
        activities.add(
            SadhanaiActivityItem(
                id = "sadhanai_daily_pooja",
                sourceId = "daily_pooja",
                category = SadhanaiCategory.POOJA_SEVALU,
                practiceType = SadhanaiPracticeType.DAILY_POOJA,
                titleTelugu = "నిత్య పూజ & హారతి సాధన",
                titleEnglish = "Interactive Daily Pooja & Aarti",
                subtitleTelugu = "ఉదయం & సాయంత్రం పూజా విధానం",
                descriptionTelugu = "దీపారాధన, పుష్పార్చన, శ్లోకాలు మరియు కర్పూర హారతితో మీ ఇష్టదైవానికి ప్రతిరోజూ నిత్య పూజ చేయండి.",
                durationLabelTelugu = "10-15 నిమిషాలు",
                defaultMinutes = 12,
                stepsTelugu = listOf(
                    "స్నానం చేసి శుచిగా పూజా మందిరంలో దీపం వెలిగించండి.",
                    "ఆచమనం మరియు సంకల్పంతో పూజ ప్రారంభించండి.",
                    "అష్టోత్తర నామాలతో పుష్పార్చన మరియు నైవేద్యం సమర్పించండి.",
                    "కర్పూర హారతి ఇచ్చి మంగళ శ్లోకం పఠించండి."
                ),
                benefitTelugu = "ఇంట శుభప్రదమైన ఆధ్యాత్మిక వాతావరణం నెలకొంటుంది.",
                imageRes = DeityGalleryCatalog.drawableForDeity("venkateswara"),
                launchRoute = AppRoute.DailyPooja,
                searchKeywords = listOf("pooja", "puja", "daily pooja", "aarti", "నిత్య పూజ", "హారతి")
            )
        )

        // 3. Guided Dhyana / Meditation Practices (Interactive Countdown Timer!)
        activities.addAll(
            listOf(
                SadhanaiActivityItem(
                    id = "sadhanai_dhyana_om",
                    sourceId = "dhyana_om",
                    category = SadhanaiCategory.DHYANA,
                    practiceType = SadhanaiPracticeType.MEDITATION_TIMER,
                    titleTelugu = "ఓం కార నాద ధ్యానం",
                    titleEnglish = "Om Resonance Meditation",
                    subtitleTelugu = "5 నిమిషాల ప్రశాంత ధ్యాన సాధన",
                    descriptionTelugu = "దీర్ఘ శ్వాసతో ఓం కార నాదాన్ని స్మరిస్తూ మనస్సును ప్రశాంతపరిచే ధ్యాన సాధన.",
                    durationLabelTelugu = "5 నిమిషాలు",
                    defaultMinutes = 5,
                    chantOrSlokaLines = listOf("ఓం...", "ఓం శాంతిః శాంతిః శాంతిః"),
                    stepsTelugu = listOf(
                        "వెన్నెముక నిటారుగా ఉంచి కళ్ళు మెల్లగా మూసుకోండి.",
                        "4 సెకన్లు నెమ్మదిగా శ్వాస తీసుకోండి.",
                        "6 సెకన్లు మెల్లగా శ్వాస విడుస్తూ మనస్సులో ‘ఓం’ స్మరించండి.",
                        "ఆలోచనలు వచ్చినప్పుడు వాటిని వదిలి తిరిగి శ్వాసపై దృష్టి పెట్టండి."
                    ),
                    benefitTelugu = "ఒత్తిడి తగ్గి, హృదయ ప్రశాంతత మరియు ఏకాగ్రత లభిస్తుంది.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("shiva"),
                    searchKeywords = listOf("dhyana", "meditation", "om", "calm", "ధ్యానం", "ఓం")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_dhyana_pranayama",
                    sourceId = "dhyana_pranayama",
                    category = SadhanaiCategory.DHYANA,
                    practiceType = SadhanaiPracticeType.MEDITATION_TIMER,
                    titleTelugu = "ప్రాణాయామ శాంతి సాధన",
                    titleEnglish = "Pranayama Breath Calm",
                    subtitleTelugu = "3 నిమిషాల శ్వాస నియంత్రణ",
                    descriptionTelugu = "ఉదయకాల ప్రాణశక్తిని పెంచే అనులోమ-విలోమ మరియు నెమ్మది శ్వాస సాధన.",
                    durationLabelTelugu = "3 నిమిషాలు",
                    defaultMinutes = 3,
                    chantOrSlokaLines = listOf("ఓం ప్రాణాయ స్వాహా | ఓం అపానాయ స్వాహా"),
                    stepsTelugu = listOf(
                        "సుఖాసనంలో లేదా కుర్చీలో సౌకర్యంగా కూర్చోండి.",
                        "ఎడమ నాసికతో నెమ్మదిగా శ్వాస తీసుకుని 2 సెకన్లు ఆపండి.",
                        "కుడి నాసికతో ప్రశాంతంగా శ్వాస విడవండి.",
                        "ఇలా 9 ఆవృత్తులు నిర్విరామంగా చేయండి."
                    ),
                    benefitTelugu = "ప్రాణశక్తి వృద్ధి చెంది రోజంతా ఉత్సాహం మరియు స్థిరత్వం కలుగుతాయి.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("krishna"),
                    searchKeywords = listOf("pranayama", "breathing", "meditation", "yoga", "ప్రాణాయామం", "ధ్యానం")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_dhyana_sandhya",
                    sourceId = "dhyana_sandhya",
                    category = SadhanaiCategory.DHYANA,
                    practiceType = SadhanaiPracticeType.MEDITATION_TIMER,
                    titleTelugu = "సంధ్యా భక్తి ధ్యానం",
                    titleEnglish = "Evening Bhakti Reflection",
                    subtitleTelugu = "10 నిమిషాల సాయంత్రం కృతజ్ఞతా ధ్యానం",
                    descriptionTelugu = "రోజు ముగింపులో భగవంతునికి కృతజ్ఞతలు అర్పిస్తూ హృదయ శాంతిని పొందే సంధ్యా ధ్యాన సాధన.",
                    durationLabelTelugu = "10 నిమిషాలు",
                    defaultMinutes = 10,
                    chantOrSlokaLines = listOf("సర్వే భవంతు సుఖినః | సర్వే సంతు నిరామయాః ||"),
                    stepsTelugu = listOf(
                        "సాయంత్రం దీపం వెలిగించి 10 నిమిషాలు మౌనంగా కూర్చోండి.",
                        "ఈ రోజు జరిగిన మంచి విషయాలకు భగవంతునికి కృతజ్ఞతలు చెప్పండి.",
                        "లోకమంతా క్షేమంగా ఉండాలని ప్రార్థిస్తూ ధ్యానం ముగించండి."
                    ),
                    benefitTelugu = "నిద్రకు ముందు మనస్సు తేలికపడి శాంతియుత విశ్రాంతి లభిస్తుంది.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("rama"),
                    searchKeywords = listOf("sandhya", "evening", "meditation", "gratitude", "సంధ్యా ధ్యానం")
                )
            )
        )

        // 4. All Sacred Mantras from Repository
        repository.mantras.forEachIndexed { idx, mantra ->
            val img = DeityGalleryCatalog.drawableForDeity(mantra.deityKey.ifBlank { "shiva" })
            activities.add(
                SadhanaiActivityItem(
                    id = "sadhanai_mantra_${mantra.id}",
                    sourceId = mantra.id,
                    category = SadhanaiCategory.JAPAM_MANTRAS,
                    practiceType = SadhanaiPracticeType.MANTRA_CHANT,
                    titleTelugu = mantra.nameTelugu,
                    titleEnglish = "Sacred Mantra • ${mantra.recommendedCount}x",
                    subtitleTelugu = mantra.deityTelugu,
                    descriptionTelugu = mantra.mantraTextTelugu,
                    durationLabelTelugu = "${mantra.recommendedCount} సార్లు",
                    defaultMinutes = 5,
                    chantOrSlokaLines = listOf(mantra.mantraTextTelugu),
                    stepsTelugu = listOf(
                        "మంత్రోచ్చారణ స్పష్టంగా మరియు భక్తితో చేయండి.",
                        "ఆడియో వింటూ ప్రతి ఉచ్చారణకు జపమాల పూసను లెక్కించండి."
                    ),
                    benefitTelugu = mantra.benefitTelugu,
                    imageRes = img,
                    launchRoute = AppRoute.Japamala,
                    mantraIndex = idx,
                    searchKeywords = mantra.searchKeywords + listOf(mantra.nameTelugu, mantra.deityTelugu, "mantra")
                )
            )
        }

        // 5. Daily Sacred Stotras & Slokas
        activities.addAll(
            listOf(
                SadhanaiActivityItem(
                    id = "sadhanai_stotra_hanuman_chalisa",
                    sourceId = "stotra_hanuman_chalisa",
                    category = SadhanaiCategory.STOTRAS,
                    practiceType = SadhanaiPracticeType.STOTRA_RECITATION,
                    titleTelugu = "శ్రీ హనుమాన్ చాలీసా పారాయణం",
                    titleEnglish = "Hanuman Chalisa Parayanam",
                    subtitleTelugu = "ధైర్యం, రక్షణ & సంకట నివారణ",
                    descriptionTelugu = "శ్రీ ఆంజనేయ స్వామి అనుగ్రహం కోసం ప్రతి మంగళ, శనివారాలు మరియు నిత్యం పఠించే పవిత్ర చాలీసా.",
                    durationLabelTelugu = "7 నిమిషాలు",
                    defaultMinutes = 7,
                    chantOrSlokaLines = listOf(
                        "శ్రీ గురు చరణ సరోజ రజ, నిజమను ముకురు సుధారి | బరనఉ రఘుబర బిమల జసు, జో దాయకు ఫల చారి ||",
                        "బుద్ధిహీన తను జానికె, సుమిరౌ పవనకుమార | బల బుద్ధి విద్యా దేహు మోహి, హరహు కలేశ వికార ||",
                        "జయ హనుమాన జ్ఞాన గుణ సాగర | జయ కపీస తిహు లోక ఉజాగర ||",
                        "రామ దూత అతులిత బల ధామా | అంజని పుత్ర పవనసుత నామా ||",
                        "మహావీర విక్రమ బజరంగీ | కుమతి నివార సుమతి కే సంగీ ||",
                        "సంకట తే హనుమాన ఛుడావై | మన క్రమ వచన ధ్యాన జో లావై ||"
                    ),
                    benefitTelugu = "భయ నివారణ, ఆత్మవిశ్వాసం మరియు కార్యసిద్ధి లభిస్తాయి.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("hanuman"),
                    searchKeywords = listOf("hanuman", "chalisa", "stotra", "sloka", "హనుమాన్ చాలీసా")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_stotra_shiva_panchakshara",
                    sourceId = "stotra_shiva_panchakshara",
                    category = SadhanaiCategory.STOTRAS,
                    practiceType = SadhanaiPracticeType.STOTRA_RECITATION,
                    titleTelugu = "శ్రీ శివ పంచాక్షర స్తోత్రం",
                    titleEnglish = "Shiva Panchakshara Stotram",
                    subtitleTelugu = "ఆది శంకరాచార్య విరచితం",
                    descriptionTelugu = "న-మ-శి-వా-య పంచాక్షరీ తత్త్వాన్ని కీర్తించే అత్యంత పవిత్ర శివ స్తోత్రం.",
                    durationLabelTelugu = "4 నిమిషాలు",
                    defaultMinutes = 4,
                    chantOrSlokaLines = listOf(
                        "నాగేంద్రహారాయ త్రిలోచనాయ భస్మాంగరాగాయ మహేశ్వరాయ | నిత్యాయ శుద్ధాయ దిగంబరాయ తస్మై న కారాయ నమః శివాయ ||",
                        "మందాకినీ సలిల చందన చర్చితాయ నందీశ్వర ప్రమథనాథ మహేశ్వరాయ | మందార పుష్ప బహుపుష్ప సుపూజితాయ తస్మై మ కారాయ నమః శివాయ ||",
                        "శివాయ గౌరీ వదనాబ్జ బృంద సూర్యాయ దక్షాధ్వర నాశకాయ | శ్రీనీలకంఠాయ వృషధ్వజాయ తస్మై శి కారాయ నమః శివాయ ||",
                        "వసిష్ఠ కుంభోద్భవ గౌతమార్య మునీంద్ర దేవార్చిత శేఖరాయ | చంద్రార్క వైశ్వానర లోచనాయ తస్మై వ కారాయ నమః శివాయ ||",
                        "యజ్ఞస్వరూపాయ జటాధరాయ పినాకహస్తాయ సనాతనాయ | దివ్యాయ దేవాయ దిగంబరాయ తస్మై య కారాయ నమః శివాయ ||"
                    ),
                    benefitTelugu = "శివానుగ్రహం, అంతరంగ శుద్ధి మరియు పాప విముక్తి కలుగుతాయి.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("shiva"),
                    searchKeywords = listOf("shiva", "panchakshara", "stotram", "శివ స్తోత్రం")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_stotra_aditya_hridayam",
                    sourceId = "stotra_aditya_hridayam",
                    category = SadhanaiCategory.STOTRAS,
                    practiceType = SadhanaiPracticeType.STOTRA_RECITATION,
                    titleTelugu = "ఆదిత్య హృదయం (సూర్య స్తుతి)",
                    titleEnglish = "Aditya Hridayam",
                    subtitleTelugu = "శ్రీరామునికి అగస్త్య మహర్షి ఉపదేశం",
                    descriptionTelugu = "ఆరోగ్యం, తేజస్సు మరియు విజయ ప్రాప్తి కోసం ఉదయకాలం సూర్యభగవానుని స్మరిస్తూ పఠించే దివ్య స్తోత్రం.",
                    durationLabelTelugu = "6 నిమిషాలు",
                    defaultMinutes = 6,
                    chantOrSlokaLines = listOf(
                        "తతో యుద్ధపరిశ్రాంతం సమరే చింతయా స్థితమ్ | రావణం చాగ్రతో దృష్ట్వా యుద్ధాయ సముపస్థితమ్ ||",
                        "ఆదిత్య హృదయం పుణ్యం సర్వశత్రు వినాశనమ్ | జయావహం జపేన్నిత్యం అక్షయ్యం పరమం శివమ్ ||",
                        "రశ్మిమంతం సముద్యంతం దేవాసుర నమస్కృతమ్ | పూజయస్వ వివస్వంతం భాస్కరం భువనేశ్వరమ్ ||",
                        "నమః పూర్వాయ గిరయే పశ్చిమాయాద్రయే నమః | జ్యోతిర్గణానాం పతయే దినాధిపతయే నమః ||"
                    ),
                    benefitTelugu = "ఆరోగ్యం, ధైర్యం, తేజస్సు మరియు సకల కార్యవిజయం సిద్ధిస్తాయి.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("rama"),
                    searchKeywords = listOf("aditya", "surya", "hridayam", "stotra", "ఆదిత్య హృదయం")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_stotra_suprabhatam",
                    sourceId = "stotra_venkateswara_suprabhatam",
                    category = SadhanaiCategory.STOTRAS,
                    practiceType = SadhanaiPracticeType.STOTRA_RECITATION,
                    titleTelugu = "శ్రీ వేంకటేశ్వర సుప్రభాతం",
                    titleEnglish = "Venkateswara Suprabhatam",
                    subtitleTelugu = "బ్రాహ్మీ ముహూర్త ప్రాతఃస్మరణ",
                    descriptionTelugu = "తిరుమల శ్రీనివాసుని ప్రాతఃకాలంలో మేల్కొలుపుతూ పఠించే మంగళప్రదమైన సుప్రభాత శ్లోకాలు.",
                    durationLabelTelugu = "5 నిమిషాలు",
                    defaultMinutes = 5,
                    chantOrSlokaLines = listOf(
                        "కౌసల్యా సుప్రజా రామ పూర్వా సంధ్యా ప్రవర్తతే | ఉత్తిష్ఠ నరశార్దూల కర్తవ్యం దైవమాహ్నికమ్ ||",
                        "ఉత్తిష్ఠోత్తిష్ఠ గోవింద ఉత్తిష్ఠ గరుడధ్వజ | ఉత్తిష్ఠ కమలాకాంత త్రైలోక్యం మంగళం కురు ||",
                        "మాతస్సమస్త జగతాం మధుకైటభారేః వక్షోవిహారిణి మనోహర దివ్యమూర్తే | శ్రీస్వామిని శ్రితజనప్రియ దానశీలే శ్రీవేంకటేశ దయితే తవ సుప్రభాతమ్ ||"
                    ),
                    benefitTelugu = "రోజును శుభారంభం చేసి ఐశ్వర్యం మరియు ప్రశాంతత ప్రసాదిస్తుంది.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("venkateswara"),
                    searchKeywords = listOf("venkateswara", "suprabhatam", "tirumala", "సుప్రభాతం")
                )
            )
        )

        // 6. All 12 Bhakti Sevalu as Sadhanai Ritual Practices
        repository.bhaktiSevalu.forEach { seva ->
            activities.add(
                SadhanaiActivityItem(
                    id = "sadhanai_seva_${seva.id}",
                    sourceId = seva.id,
                    category = SadhanaiCategory.POOJA_SEVALU,
                    practiceType = SadhanaiPracticeType.BHAKTI_SEVA,
                    titleTelugu = seva.titleTelugu,
                    titleEnglish = seva.titleEnglish,
                    subtitleTelugu = "${seva.categoryTelugu} • ${seva.bestTimeTelugu}",
                    descriptionTelugu = seva.shortDescriptionTelugu,
                    durationLabelTelugu = seva.bestTimeTelugu.take(20),
                    defaultMinutes = 10,
                    chantOrSlokaLines = seva.mantrasTelugu,
                    stepsTelugu = seva.stepsTelugu,
                    benefitTelugu = seva.completeExplanationTelugu,
                    imageRes = seva.imageRes,
                    launchRoute = AppRoute.BhaktiSevaDetail(seva.id),
                    searchKeywords = seva.searchKeywords + listOf(seva.titleEnglish, "seva", "pooja")
                )
            )
        }

        // 7. Sadhanai Trackers & Devotional Tools (Prayer Journal, Vratham Tracker, Panchangam, Quiz)
        activities.addAll(
            listOf(
                SadhanaiActivityItem(
                    id = "sadhanai_prayer_journal",
                    sourceId = "prayer_journal",
                    category = SadhanaiCategory.TRACKERS,
                    practiceType = SadhanaiPracticeType.PRAYER_JOURNAL,
                    titleTelugu = "ప్రార్థన డైరీ (Prayer Journal)",
                    titleEnglish = "Personal Prayer Journal",
                    subtitleTelugu = "మీ ప్రార్థనలు, సంకల్పాలు & కృతజ్ఞతలు",
                    descriptionTelugu = "ప్రతిరోజూ మీ భక్తి భావాలు, ప్రార్థనలు మరియు ఆధ్యాత్మిక అనుభవాలను సురక్షితంగా నమోదు చేసుకోండి.",
                    durationLabelTelugu = "నిత్య రచన",
                    defaultMinutes = 5,
                    benefitTelugu = "ఆధ్యాత్మిక క్రమశిక్షణ మరియు హృదయ స్పష్టత పెరుగుతాయి.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("saraswati"),
                    launchRoute = AppRoute.PrayerJournal,
                    searchKeywords = listOf("prayer", "journal", "diary", "ప్రార్థన డైరీ")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_vratham_tracker",
                    sourceId = "vratham_tracker",
                    category = SadhanaiCategory.TRACKERS,
                    practiceType = SadhanaiPracticeType.VRATHAM_TRACKER,
                    titleTelugu = "వ్రతాల ట్రాకర్ (Vratham Tracker)",
                    titleEnglish = "Vratham & Fasting Tracker",
                    subtitleTelugu = "ఏకాదశి, ప్రదోషం, శ్రావణ వ్రతాల నిర్వహణ",
                    descriptionTelugu = "మీ వ్రతాలు, ఉపవాస దినాలు, పూజా విధానాలు మరియు పూర్తయిన వ్రతాల సంఖ్యను ట్రాక్ చేయండి.",
                    durationLabelTelugu = "వార / మాస వ్రతాలు",
                    defaultMinutes = 5,
                    benefitTelugu = "వ్రత నియమాలను క్రమబద్ధంగా ఆచరించడానికి తోడ్పడుతుంది.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("lakshmi"),
                    launchRoute = AppRoute.VrathamTracker,
                    searchKeywords = listOf("vratham", "fasting", "ekadashi", "tracker", "వ్రతాల ట్రాకర్")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_panchangam",
                    sourceId = "panchangam",
                    category = SadhanaiCategory.TRACKERS,
                    practiceType = SadhanaiPracticeType.PANCHANGAM,
                    titleTelugu = "తెలుగు పంచాంగం & సంకల్పం",
                    titleEnglish = "Telugu Panchangam & Daily Sankalpam",
                    subtitleTelugu = "తిథి, నక్షత్రం, రాహుకాలం, శుభ ముహూర్తం",
                    descriptionTelugu = "నేటి తిథి, వారం, నక్షత్రం, యోగం, కరణం మరియు శుభ సమయాలను చూసి పూజా సంకల్పం చేసుకోండి.",
                    durationLabelTelugu = "ప్రతిరోజూ",
                    defaultMinutes = 2,
                    benefitTelugu = "శుభ ముహూర్తాలలో పూజలు మరియు శుభకార్యాలు ప్రారంభించవచ్చు.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("ganesha"),
                    launchRoute = AppRoute.Panchangam,
                    searchKeywords = listOf("panchangam", "tithi", "nakshatram", "calendar", "పంచాంగం")
                ),
                SadhanaiActivityItem(
                    id = "sadhanai_bhakti_quiz",
                    sourceId = "quizzes",
                    category = SadhanaiCategory.TRACKERS,
                    practiceType = SadhanaiPracticeType.QUIZ,
                    titleTelugu = "ఆధ్యాత్మిక జ్ఞాన క్విజ్",
                    titleEnglish = "Devotional Knowledge Quiz",
                    subtitleTelugu = "రామాయణం, భాగవతం & పురాణ పరీక్ష",
                    descriptionTelugu = "ఇతిహాసాలు మరియు భక్తి కథలపై ఆసక్తికరమైన ప్రశ్నలతో మీ ఆధ్యాత్మిక జ్ఞానాన్ని పెంచుకోండి.",
                    durationLabelTelugu = "5 నిమిషాలు",
                    defaultMinutes = 5,
                    benefitTelugu = "పురాణ జ్ఞానం మరియు స్మరణ శక్తి బలపడతాయి.",
                    imageRes = DeityGalleryCatalog.drawableForDeity("durga"),
                    launchRoute = AppRoute.Quizzes,
                    searchKeywords = listOf("quiz", "trivia", "knowledge", "క్విజ్")
                )
            )
        )

        return activities
    }

    fun filterSadhanaiActivities(
        activities: List<SadhanaiActivityItem>,
        category: SadhanaiCategory,
        query: String
    ): List<SadhanaiActivityItem> {
        val q = query.trim().lowercase()
        return activities.filter { item ->
            val catMatch = category == SadhanaiCategory.ALL || item.category == category
            val queryMatch = q.isEmpty() ||
                item.titleTelugu.lowercase().contains(q) ||
                item.titleEnglish.lowercase().contains(q) ||
                item.subtitleTelugu.lowercase().contains(q) ||
                item.descriptionTelugu.lowercase().contains(q) ||
                item.searchKeywords.any { it.lowercase().contains(q) }
            catMatch && queryMatch
        }
    }
}
