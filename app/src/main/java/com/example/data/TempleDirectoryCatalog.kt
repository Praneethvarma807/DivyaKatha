package com.example.data

import com.example.R
import com.example.model.AppLanguage
import com.example.model.TempleArchitectureInfo
import com.example.model.TempleCategory
import com.example.model.TempleCollectionType
import com.example.model.TempleFestivalAndRituals
import com.example.model.TempleHistorySection
import com.example.model.TempleItem
import com.example.model.TempleRecord
import com.example.model.TempleReference
import com.example.model.TempleVisitorInfo

/**
 * Unified Pan-India Sacred Temples Directory (31 Verified Temples).
 * Combines all 29 verified TempleRecord entries across AP, Telangana, Tamil Nadu, Karnataka,
 * Kerala, Maharashtra, Uttar Pradesh, Gujarat, Rajasthan, and Uttarakhand, plus verified
 * Annavaram Satyanarayana Swamy and UNESCO-listed Ramappa Rudreswara Temple records.
 */
object TempleDirectoryCatalog {

    private val extraTeluguTemples: List<TempleRecord> = listOf(
        // 30. Annavaram Satyanarayana Swamy (Andhra Pradesh)
        TempleRecord(
            templeId = "annavaram_satyanarayana",
            name = "Sri Veera Venkata Satyanarayana Swamy Temple, Annavaram",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ వీరవెంకట సత్యనారాయణ స్వామి ఆలయం, అన్నవరం",
                AppLanguage.ENGLISH to "Sri Veera Venkata Satyanarayana Swamy Temple, Annavaram",
                AppLanguage.HINDI to "श्री सत्यनारायण स्वामी मंदिर, अन्नवरम"
            ),
            mainDeity = "Sri Veera Venkata Satyanarayana Swamy & Goddess Ananthalakshmi",
            mainDeityTelugu = "శ్రీ వీరవెంకట సత్యనారాయణ స్వామి & అనంతలక్ష్మీ దేవి",
            mainDeityKey = "venkateswara",
            otherDeities = listOf("Lord Shiva (Trimurti Yantra)", "Lord Brahma", "Goddess Vanadurga"),
            tradition = "Vaishnava / Trimurti Smartha Tradition",
            state = "Andhra Pradesh",
            district = "Kakinada",
            city = "Annavaram",
            country = "India",
            completeAddress = "Ratnagiri Hill, Annavaram, Kakinada District, Andhra Pradesh 533406, India",
            latitude = 17.2836,
            longitude = 82.4006,
            introduction = mapOf(
                AppLanguage.TELUGU to "పంపానది తీరాన రత్నగిరి కొండపై వెలసిన శ్రీ వీరవెంకట సత్యనారాయణ స్వామి ఆలయం ఆంధ్రప్రదేశ్‌లోని ప్రముఖ వ్రత క్షేత్రం.",
                AppLanguage.ENGLISH to "Perched on Ratnagiri Hill beside the Pampa River, Annavaram is one of Andhra Pradesh's foremost shrines for Sri Satyanarayana Swamy Vratham."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "The modern hilltop shrine was consecrated in 1891 CE under the patronage of Raja Inuganti Venkata Ramarayanim, following local discovery of the sacred shrine site on Ratnagiri.",
                originSummaryTelugu = "క్రీ.శ. 1891లో రాజా ఇనుగంటి వెంకట రామారాయణిం పోషణలో రత్నగిరి కొండపై ప్రస్తుత ఆలయం ప్రతిష్ఠించబడింది.",
                historicalEvidenceEnglish = "Temple records and Andhra Pradesh Endowments documentation confirm the 1891 CE consecration and subsequent expansion of the two-storey stone mandapam and Vratham halls.",
                historicalEvidenceTelugu = "ఆలయ రికార్డులు క్రీ.శ. 1891 ప్రతిష్ఠాపనను మరియు రెండు అంతస్తుల ప్రధాన ఆలయ నిర్మాణాన్ని ధృవీకరిస్తున్నాయి.",
                traditionalBeliefsEnglish = "The unique two-tier sanctum houses the Trimurti Yantra at the base representing Brahma, Shiva in the middle, and Lord Vishnu as Satyanarayana at the top.",
                traditionalBeliefsTelugu = "రెండు అంతస్తుల గర్భాలయంలో అడుగున బ్రహ్మ, మధ్యన శివుడు, పైన విష్ణువు (సత్యనారాయణ స్వామి) త్రిమూర్తి స్వరూపంగా కొలువై ఉన్నారని భక్తుల విశ్వాసం.",
                sthalaPuranamEnglish = "According to local Sthala Puranam, Ratnagiri hill performed penance to host Lord Vishnu, who manifested along with Ananthalakshmi and Shiva to bless devotees performing Satyanarayana Vratham.",
                sthalaPuranamTelugu = "రత్నగిరి పర్వత తపస్సుకు ప్రసన్నుడై స్వామి అనంతలక్ష్మీ సహితంగా ఇక్కడ వెలిశారని స్థలపురాణం.",
                documentedDynasties = listOf("Pithapuram & Gorsa Zamindari Patronage", "Andhra Pradesh Endowments"),
                historicalMilestones = listOf(
                    "1891 CE: Consecration of Sri Veera Venkata Satyanarayana Swamy on Ratnagiri Hill.",
                    "20th c. CE: Construction of dedicated Vratham Mandapams and stone chariot-style sanctum."
                ),
                culturalSignificanceEnglish = "Famous across Telugu households for mass Satyanarayana Vratham ceremonies and the aromatic wheat-jaggery (Godhuma Nooka) prasadam.",
                culturalSignificanceTelugu = "తెలుగు కుటుంబాలలో సత్యనారాయణ వ్రతం మరియు ప్రసిద్ధ గోధుమ నూక ప్రసాదానికి ప్రత్యేక కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Renowned pilgrimage center for newlyweds and families performing Sri Satyanarayana Swamy Vratham.",
                AppLanguage.TELUGU to "సత్యనారాయణ వ్రతం మరియు త్రిమూర్తి దర్శనానికి ప్రసిద్ధి చెందిన పవిత్ర క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chariot-shaped Two-Storey Dravidian Temple Architecture",
                gopuramDetails = "Ornate eastern Rajagopuram overlooking the Pampa River.",
                mandapams = "Spacious Vratham Mandapams, Kalyana Mandapam, and solar sundial courtyard.",
                garbhagriha = "Two-level sanctum symbolizing the Trimurti Yantra.",
                sculptures = "Four corner chariot wheels carved on the main sanctum plinth.",
                inscriptions = "Modern Telugu commemorative plaques of 19th–20th century endowments.",
                uniqueFeatures = "Stone sundial on the hilltop and two-tier Trimurti Yantra worship."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Vaishakha Kalyana Mahotsavam", "Karthika Pournami", "Kanuma Prabha", "Dhanurmasam"),
                brahmotsavamInfo = "Five-day annual Kalyanotsavam held in Vaishakha Masam.",
                dailyPujaOverview = "Suprabhatam, continuous Satyanarayana Vrathams throughout the day, and evening Seva.",
                aartiInfo = "Morning and evening Mangala Harati.",
                traditionalRituals = "Performing Satyanarayana Vratham on Ratnagiri and receiving wheat-jaggery prasadam.",
                festivalHistoryNote = "Karthika Masam draws large numbers of pilgrims for Vratham and lamp lighting."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning to evening; confirm timings on official AP Endowments portal.",
                darshanTimings = "Free Dharma Darshan, Seeghra Darshan, and scheduled Vratham batches.",
                sevaDetails = "Satyanarayana Swamy Vratham, Nitya Kalyanotsavam, and Ashtottara Archana.",
                ticketBookingInfo = "Book online via official AP Endowments portal (aptemples.ap.gov.in).",
                dressCode = "Traditional Indian attire recommended for Vratham.",
                contactInfo = "Verify helpline via annavaramdevasthanam.nic.in or aptemples.ap.gov.in.",
                officialWebsite = "https://www.annavaramdevasthanam.nic.in",
                bookingUrl = "https://www.aptemples.ap.gov.in",
                accessibilityInfo = "Ghat road buses and stone stairway available from Annavaram town.",
                nearbyFacilities = "Devasthanam choultries, Annadanam hall, Annavaram railway station (~3 km)."
            ),
            wikimediaCommonsCategory = "Annavaram Temple",
            wikipediaPageTitle = "Annavaram_Satyanarayana_Temple",
            references = listOf(
                TempleReference("Annavaram Devasthanam Portal", "AP Endowments", "https://www.annavaramdevasthanam.nic.in"),
                TempleReference("Annavaram", "Wikipedia", "https://en.wikipedia.org/wiki/Annavaram")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("simhachalam_narasimha", "draksharamam_bhimeswara", "tirumala_venkateswara"),
            relatedStoryIds = listOf("story_vishnu_puranam", "story_venkateswara"),
            relatedSongIds = listOf("song_annamayya_1", "song_venkateswara_govinda"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Pampa Reservoir", "Pithapuram Padagaya"),
            searchKeywords = listOf("annavaram", "satyanarayana", "ratnagiri", "kakinada", "అన్నవరం", "సత్యనారాయణ"),
            popularityRank = 9,
            isFeatured = true
        ),

        // 31. Ramappa (Kakatiya Rudreswara) Temple, Palampet (Telangana — UNESCO World Heritage)
        TempleRecord(
            templeId = "ramappa_rudreswara",
            name = "Kakatiya Rudreswara (Ramappa) Temple, Palampet",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ రుద్రేశ్వర (రామప్ప) ఆలయం, పాలంపేట (ములుగు)",
                AppLanguage.ENGLISH to "Kakatiya Rudreswara (Ramappa) Temple, Palampet",
                AppLanguage.HINDI to "काकतीय रुद्रेश्वर (रामप्पा) मंदिर, तेलंगाना"
            ),
            mainDeity = "Sri Ramalingeswara Swamy (Lord Shiva)",
            mainDeityTelugu = "శ్రీ రామలింగేశ్వర స్వామి (పరమశివుడు)",
            mainDeityKey = "shiva",
            otherDeities = listOf("Nandi Mandapam", "Kameshwaralayam", "Kateshwaralayam"),
            tradition = "Shaiva (Kakatiya Temple Heritage)",
            state = "Telangana",
            district = "Mulugu",
            city = "Palampet",
            country = "India",
            completeAddress = "Palampet Village, Venkatapur Mandal, Mulugu District, Telangana 506345, India",
            latitude = 18.2593,
            longitude = 79.9433,
            introduction = mapOf(
                AppLanguage.TELUGU to "కాకతీయ శిల్పకళా వైభవానికి ప్రతీక, యునెస్కో ప్రపంచ వారసత్వ సంపదగా గుర్తింపు పొందిన 1213వ సంవత్సరపు రామప్ప (రుద్రేశ్వర) ఆలయం.",
                AppLanguage.ENGLISH to "Built in 1213 CE under the Kakatiya dynasty and inscribed as a UNESCO World Heritage Site in 2021, Ramappa Temple is celebrated for its floating bricks, sandbox foundation, and exquisite black-basalt dancer brackets."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Constructed in 1213 CE by Recharla Rudra, a general of Kakatiya ruler Ganapati Deva, and famously named after its master sculptor Ramappa.",
                originSummaryTelugu = "క్రీ.శ. 1213లో కాకతీయ గణపతి దేవుని సేనాని రేచర్ల రుద్రుడు నిర్మించిన ఈ ఆలయం, దీనిని చెక్కిన మహాశిల్పి రామప్ప పేరుతో ప్రసిద్ధి చెందింది.",
                historicalEvidenceEnglish = "Dated 1213 CE Telugu-Sanskrit stone inscription at Palampet documents Recharla Rudra's construction. Inscribed by UNESCO in July 2021 for its sandbox earthquake-resistant foundation and lightweight porous floating bricks used in the Vimana tower.",
                historicalEvidenceTelugu = "పాలంపేటలోని 1213వ సంవత్సరపు శిలాశాసనం ఈ ఆలయ నిర్మాణాన్ని ధృవీకరిస్తోంది. నీటిపై తేలే ఇటుకలు, సాండ్-బాక్స్ పునాది ఇంజనీరింగ్ కారణంగా 2021లో యునెస్కో ప్రపంచ వారసత్వ గుర్తింపు లభించింది.",
                traditionalBeliefsEnglish = "Worshipped as Sri Ramalingeswara Swamy, the towering nine-foot Shivalinga in the sanctum remains an active Shaiva center, especially during Maha Shivaratri.",
                traditionalBeliefsTelugu = "గర్భాలయంలోని తొమ్మిది అడుగుల ఎత్తైన శ్రీ రామలింగేశ్వర స్వామిని భక్తులు మహా శివరాత్రి, కార్తీక మాసాలలో విశేషంగా పూజిస్తారు.",
                sthalaPuranamEnglish = "Local heritage honors sculptor Ramappa whose lifelike Madanika dance sculptures capture classical Perini and Nritta Ratnavali dance postures.",
                sthalaPuranamTelugu = "నృత్య రత్నావళి నాట్య భంగిమలను అద్భుతంగా మలిచిన శిల్పి రామప్ప కళానైపుణ్యానికి ఈ క్షేత్రం చిరస్మరణీయ నిదర్శనం.",
                documentedDynasties = listOf("Kakatiya Dynasty (Ganapati Deva & Recharla Rudra)"),
                historicalMilestones = listOf(
                    "1213 CE: Consecration of Rudreswara Temple by Recharla Rudra.",
                    "2021 CE: Inscribed as a UNESCO World Heritage Site."
                ),
                culturalSignificanceEnglish = "One of the rarest temples in India named after its sculptor rather than its patron king, representing the pinnacle of Kakatiya art.",
                culturalSignificanceTelugu = "నిర్మించిన రాజు పేరు కాకుండా చెక్కిన శిల్పి (రామప్ప) పేరుతో పిలువబడే భారతదేశంలోని అత్యంత అరుదైన దేవాలయం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Active ancient Shiva shrine and jewel of Telugu Kakatiya architectural heritage.",
                AppLanguage.TELUGU to "ప్రాచీన శివక్షేత్రం మరియు తెలుగు కాకతీయ శిల్పకళా గర్వకారణం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Kakatiya Star-Shaped Vesara / Dravidian Architecture",
                gopuramDetails = "Stepped pyramidal brick Vimana constructed with porous floating bricks.",
                mandapams = "Pillared Rangamandapam resting on a 6-foot-high star-shaped jagati platform.",
                garbhagriha = "Sanctum housing the monumental Ramalingeswara Shivalinga.",
                sculptures = "Twelve life-sized black dolerite Madanika (celestial dancer) bracket figures and musical pillars.",
                inscriptions = "1213 CE Kakatiya Telugu-Sanskrit foundation pillar inscription.",
                uniqueFeatures = "Earthquake-resistant sandbox foundation and lightweight porous bricks that float on water."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri Jatara", "Karthika Masam", "Kakatiya Heritage Festival"),
                brahmotsavamInfo = "Three-day Maha Shivaratri celebrations attract devotees across Telangana.",
                dailyPujaOverview = "Daily Abhishekam, Archana, and evening Deeparadhana.",
                aartiInfo = "Morning and evening Shiva Harati.",
                traditionalRituals = "Abhishekam and viewing the illuminated Nandi and Madanika brackets.",
                festivalHistoryNote = "Protected monument under the Archaeological Survey of India (ASI) with active daily worship."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Typically open 6:00 AM – 6:00 PM daily (ASI heritage timings apply).",
                darshanTimings = "Open free darshan and guided heritage walkthroughs.",
                sevaDetails = "Daily Abhishekam and Archana at the sanctum.",
                ticketBookingInfo = "Darshan is free; confirm ASI heritage rules on telanganatourism.gov.in.",
                dressCode = "Modest, comfortable attire recommended.",
                contactInfo = "Telangana Tourism / ASI Warangal circle.",
                officialWebsite = "https://whc.unesco.org/en/list/1570/",
                bookingUrl = "https://tourism.telangana.gov.in",
                accessibilityInfo = "Paved pathways around the temple complex; located ~70 km from Warangal.",
                nearbyFacilities = "Ramappa Lake, Haritha Hotel, parking, and tourist information center."
            ),
            wikimediaCommonsCategory = "Ramappa Temple",
            wikipediaPageTitle = "Ramappa_Temple",
            references = listOf(
                TempleReference("UNESCO World Heritage — Kakatiya Rudreshwara (Ramappa) Temple", "UNESCO", "https://whc.unesco.org/en/list/1570/"),
                TempleReference("Ramappa Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Ramappa_Temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("vemulawada_rajarajeswara", "bhadrachalam_sitaramachandra", "yadadri_lakshmi_narasimha"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_markandeya_charitra"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva"),
            nearbyDestinations = listOf("Ramappa Lake", "Thousand Pillar Temple Warangal", "Laknavaram Lake"),
            searchKeywords = listOf("ramappa", "rudreswara", "warangal", "mulugu", "kakatiya", "unesco", "రామప్ప", "రుద్రేశ్వర"),
            popularityRank = 10,
            isFeatured = true
        )
    )

    val allTempleRecords: List<TempleRecord> =
        TempleCatalogTeluguStates.temples +
            extraTeluguTemples +
            TempleCatalogSouthRest.temples +
            TempleCatalogWestAndNorth.temples

    // Legacy ID mapping so existing deep links / favorites remain 100% compatible
    private val legacyIdToCanonical: Map<String, String> = mapOf(
        "temple_tirumala" to "tirumala_venkateswara",
        "temple_srisailam" to "srisailam_mallikarjuna",
        "temple_simhachalam" to "simhachalam_narasimha",
        "temple_kanakadurga" to "vijayawada_kanaka_durga",
        "temple_bhadrachalam" to "bhadrachalam_sitaramachandra",
        "temple_yadadri" to "yadadri_lakshmi_narasimha",
        "temple_annavaram" to "annavaram_satyanarayana",
        "temple_srikalahasti" to "srikalahasti_temple"
    )

    fun resolveCanonicalId(id: String): String = legacyIdToCanonical[id] ?: id

    fun getRecordById(id: String): TempleRecord? {
        val canonical = resolveCanonicalId(id)
        return allTempleRecords.find { it.templeId == canonical }
    }

    private fun stateTeluguLabel(stateEnglish: String): String = when (stateEnglish) {
        "Andhra Pradesh" -> "ఆంధ్రప్రదేశ్"
        "Telangana" -> "తెలంగాణ"
        "Tamil Nadu" -> "తమిళనాడు"
        "Karnataka" -> "కర్ణాటక"
        "Kerala" -> "కేరళ"
        "Maharashtra" -> "మహారాష్ట్ర"
        "Uttar Pradesh" -> "ఉత్తర ప్రదేశ్"
        "Gujarat" -> "గుజరాత్"
        "Rajasthan" -> "రాజస్థాన్"
        "Uttarakhand" -> "ఉత్తరాఖండ్"
        else -> stateEnglish
    }

    private fun imageResForRecord(record: TempleRecord): Int {
        return when {
            record.templeId == "tirumala_venkateswara" || record.mainDeityKey == "venkateswara" ->
                R.drawable.img_deity_venkateswara_1795255435024
            record.mainDeityKey == "hanuman" ->
                R.drawable.img_deity_hanuman_1795255342124
            record.mainDeityKey == "ganesha" ->
                R.drawable.img_deity_ganesha_1795255342132
            record.mainDeityKey == "devi" || record.mainDeityKey == "durga" ->
                R.drawable.img_deity_durga_1795255341355
            record.mainDeityKey == "rama" ->
                R.drawable.img_ramayanam_hero_1795150308731
            record.mainDeityKey == "krishna" ->
                R.drawable.img_krishna_bhagavatam_1795150293541
            record.mainDeityKey == "shiva" ->
                R.drawable.img_shiva_temple_1795150293825
            record.mainDeityKey == "vishnu" ->
                R.drawable.img_splash_temple_1795150293439
            else -> R.drawable.img_splash_temple_1795150293439
        }
    }

    fun toTempleItem(record: TempleRecord): TempleItem {
        val nameTe = record.localizedNames[AppLanguage.TELUGU] ?: record.name
        val introTe = record.introduction[AppLanguage.TELUGU] ?: record.introduction[AppLanguage.ENGLISH].orEmpty()
        val histTe = buildString {
            if (introTe.isNotBlank()) append(introTe).append("\n\n")
            if (record.history.originSummaryTelugu.isNotBlank()) {
                append(record.history.originSummaryTelugu).append("\n\n")
            }
            if (record.history.sthalaPuranamTelugu.isNotBlank()) {
                append("స్థలపురాణం: ").append(record.history.sthalaPuranamTelugu)
            }
        }.trim()

        val sigTe = record.religiousSignificance[AppLanguage.TELUGU]
            ?: record.religiousSignificance[AppLanguage.ENGLISH].orEmpty()
        val archSummary = listOf(
            record.architecture.style,
            record.architecture.gopuramDetails,
            record.architecture.uniqueFeatures
        ).filter { it.isNotBlank() }.joinToString(" • ")

        val normalizedDeityKey = when {
            record.templeId == "tirumala_venkateswara" -> "venkateswara"
            record.mainDeityKey == "devi" -> "durga"
            else -> record.mainDeityKey
        }

        return TempleItem(
            id = record.templeId,
            nameTelugu = nameTe,
            deityTelugu = record.mainDeityTelugu.ifBlank { record.mainDeity },
            locationTelugu = "${record.city}, ${stateTeluguLabel(record.state)}",
            addressTelugu = record.completeAddress,
            historyTelugu = histTe,
            timingsReferenceTelugu = buildString {
                append(record.visitorInfo.openingClosingHours)
                if (record.visitorInfo.darshanTimings.isNotBlank()) {
                    append("\nదర్శన వివరాలు: ").append(record.visitorInfo.darshanTimings)
                }
            },
            majorFestivalsTelugu = record.festivalsAndRituals.annualFestivals,
            latitude = record.latitude,
            longitude = record.longitude,
            searchKeywords = (record.searchKeywords + listOf(
                record.name,
                record.city,
                record.state,
                stateTeluguLabel(record.state),
                record.mainDeity,
                record.mainDeityKey
            )).distinct(),
            imageRes = imageResForRecord(record),
            stateEnglish = record.state,
            deityKey = normalizedDeityKey,
            religiousSignificanceTelugu = sigTe,
            architectureSummaryTelugu = archSummary,
            sevaDetailsTelugu = record.visitorInfo.sevaDetails,
            officialWebsite = record.visitorInfo.officialWebsite.orEmpty(),
            isFamous = record.isFeatured || record.popularityRank <= 15,
            relatedStoryIds = record.relatedStoryIds,
            relatedSongIds = record.relatedSongIds
        )
    }

    val allTempleItems: List<TempleItem> = allTempleRecords
        .sortedBy { it.popularityRank }
        .map { toTempleItem(it) }
}
