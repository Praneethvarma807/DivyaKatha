package com.example.data

import com.example.model.AppLanguage
import com.example.model.TempleArchitectureInfo
import com.example.model.TempleCategory
import com.example.model.TempleCollectionType
import com.example.model.TempleFestivalAndRituals
import com.example.model.TempleHistorySection
import com.example.model.TempleRecord
import com.example.model.TempleReference
import com.example.model.TempleVisitorInfo

/**
 * Verified Tamil Nadu, Karnataka, and Kerala Temple Catalog (9 temples).
 */
object TempleCatalogSouthRest {

    val temples: List<TempleRecord> = listOf(
        // 11. Meenakshi Amman Temple, Madurai (Tamil Nadu)
        TempleRecord(
            templeId = "madurai_meenakshi",
            name = "Arulmigu Meenakshi Sundareswarar Temple, Madurai",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "మీనాక్షి సుందరేశ్వర స్వామి ఆలయం, మదురై",
                AppLanguage.ENGLISH to "Arulmigu Meenakshi Sundareswarar Temple, Madurai",
                AppLanguage.HINDI to "मीनाक्षी सुंदरेश्वर मंदिर, मदुरै",
                AppLanguage.TAMIL to "மதுரை மீனாட்சி சுந்தரேசுவரர் கோயில்",
                AppLanguage.KANNADA to "ಮೀನಾಕ್ಷಿ ಸುಂದರೇಶ್ವರ ದೇವಸ್ಥಾನ, ಮಧುರೈ",
                AppLanguage.MALAYALAM to "മധുര മീനാക്ഷി സുന്ദരേശ്വര ക്ഷേത്രം"
            ),
            mainDeity = "Goddess Meenakshi (Parvati) & Lord Sundareswarar (Shiva)",
            mainDeityTelugu = "శ్రీ మీనాక్షి అమ్మవారు & సుందరేశ్వర స్వామి",
            mainDeityKey = "devi",
            otherDeities = listOf("Lord Sundareswarar", "Mukkuruni Vinayagar", "Nataraja (Velli Ambalam)"),
            tradition = "Shakta & Shaiva (Tamil Sangam & Nayanmar Heritage)",
            state = "Tamil Nadu",
            district = "Madurai",
            city = "Madurai",
            country = "India",
            completeAddress = "Madurai Main, Madurai, Tamil Nadu 625001, India",
            latitude = 9.9195,
            longitude = 78.1193,
            introduction = mapOf(
                AppLanguage.TELUGU to "వైగై నది ఒడ్డున ఉన్న మదురై మీనాక్షి ఆలయం 14 అద్భుతమైన రంగురంగుల గోపురాలు, వెయ్యి స్తంభాల మండపంతో ద్రావిడ శిల్పకళకు మకుటాయమానంగా నిలుస్తుంది.",
                AppLanguage.ENGLISH to "Located on the southern bank of the Vaigai River, the Meenakshi Sundareswarar Temple in Madurai is an icon of Dravidian temple architecture with 14 towering sculpted gopurams."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Referenced in early Tamil Sangam literature and 7th-century Tevaram hymns; most of the present monumental complex was rebuilt in the 16th–17th centuries CE under the Madurai Nayak dynasty.",
                originSummaryTelugu = "తమిళ సంఘ సాహిత్యం మరియు 7వ శతాబ్దపు తేవారం గీతాలలో ప్రస్తావించబడిన ఈ ఆలయాన్ని 16–17వ శతాబ్దాలలో మదురై నాయక రాజులు ప్రస్తుత వైభవంతో పునర్నిర్మించారు.",
                historicalEvidenceEnglish = "Early references appear in Sangam poetry and 7th-century Nayanmar hymns. After destruction during the 1310–1311 CE raid of Malik Kafur, restoration occurred under the Vijayanagara Empire, followed by monumental 16th–17th century expansion by Madurai Nayak rulers Vishwanatha Nayak and Thirumalai Nayak.",
                historicalEvidenceTelugu = "1310లో మాలిక్ కాఫర్ దాడి తర్వాత విజయనగర రాజులు మరియు 16–17వ శతాబ్దాల మదురై నాయక రాజులు (విశ్వనాథ నాయకుడు, తిరుమలై నాయకుడు) ఈ 14 గోపురాల ఆలయాన్ని నిర్మించారు.",
                traditionalBeliefsEnglish = "Devotees traditionally pay homage first to Goddess Meenakshi before visiting Lord Sundareswarar, honoring the union of Shakti and Shiva.",
                traditionalBeliefsTelugu = "ఇక్కడ భక్తులు ముందుగా మీనాక్షి అమ్మవారిని దర్శించుకుని, ఆపై సుందరేశ్వర స్వామిని దర్శిస్తారు.",
                sthalaPuranamEnglish = "According to the Thiruvilaiyadal Puranam, Goddess Parvati incarnated as Pandyan princess Meenakshi and wedded Lord Shiva (Sundareswarar) in Madurai.",
                sthalaPuranamTelugu = "తిరువిళైయాడల్ పురాణం ప్రకారం, పార్వతీ దేవి పాండ్య రాజు కుమార్తె మీనాక్షిగా అవతరించి సుందరేశ్వరుని వివాహమాడింది.",
                documentedDynasties = listOf("Pandyas", "Vijayanagara Empire", "Madurai Nayak Dynasty"),
                historicalMilestones = listOf(
                    "7th c. CE: Celebrated in Shaiva Nayanmar Tevaram hymns.",
                    "1310–1311 CE: Damaged during Delhi Sultanate raid; restored under Vijayanagara.",
                    "1559–1659 CE: Major gopurams, Thousand Pillar Hall, and concentric Madurai urban layout built by Madurai Nayaks."
                ),
                culturalSignificanceEnglish = "A defining masterpiece of Dravidian urban temple architecture covering ~14 acres in central Madurai.",
                culturalSignificanceTelugu = "మదురై నగర హృదయంలో 14 ఎకరాల విస్తీర్ణంలో విస్తరించిన ద్రావిడ శిల్పకళా అద్భుతం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Revered as a Paadal Petra Stalam and the Velli Ambalam (Silver Hall) of Lord Nataraja.",
                AppLanguage.TELUGU to "పాడల్ పెట్ర స్థలాలలో ఒకటి మరియు నటరాజు యొక్క వెళ్ళి అంబలం (రజత సభ) క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Nayak & Pandya Dravidian Architecture",
                gopuramDetails = "14 vibrantly painted stucco gopurams; Southern Gopuram rises over 50 meters.",
                mandapams = "Aayiram Kaal Mandapam (Thousand Pillar Hall with 985 carved pillars) and musical granite pillars.",
                garbhagriha = "Twin golden-vimana sanctums for Meenakshi and Sundareswarar.",
                sculptures = "Monolithic granite carvings, Yalis, celestial wedding reliefs, and Temple Art Museum.",
                inscriptions = "Pandya, Vijayanagara, and Nayak Tamil inscriptions.",
                uniqueFeatures = "Potramarai Kulam (Golden Lotus Tank) and musical stone pillars."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Chithirai Thiruvizha (Meenakshi Thirukalyanam)", "Avani Moolam", "Navaratri", "Theppotsavam"),
                brahmotsavamInfo = "12-day Chithirai Festival (April–May) reenacts Meenakshi's coronation, celestial wedding, and chariot procession.",
                dailyPujaOverview = "Six daily Kalam worship cycles from Thiruvanandal through Palliarai.",
                aartiInfo = "Nightly Palliarai procession carrying Sundareswarar's image to Meenakshi's shrine.",
                traditionalRituals = "Agamic Shaiva worship accompanied by Nadaswaram.",
                festivalHistoryNote = "Chithirai Thiruvizha was unified with Alagar's Vaigai procession under Thirumalai Nayak."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and late afternoon through night; midday break applies (verify on maduraimeenakshi.hrce.tn.gov.in).",
                darshanTimings = "Free darshan and Special Entry queues; non-Hindus may view outer halls and museum.",
                sevaDetails = "Archana, Abhishekam, and Palliarai Seva.",
                ticketBookingInfo = "Tamil Nadu HR&CE portal (maduraimeenakshi.hrce.tn.gov.in).",
                dressCode = "Modest attire covering shoulders and knees strictly enforced.",
                contactInfo = "Verify helpline via Tamil Nadu HR&CE website.",
                officialWebsite = "https://maduraimeenakshi.hrce.tn.gov.in",
                bookingUrl = "https://maduraimeenakshi.hrce.tn.gov.in",
                accessibilityInfo = "Wheelchairs and battery vehicles available around outer corridors.",
                nearbyFacilities = "Cloakrooms for mobile phones (restricted inside), Madurai Junction (~1.5 km)."
            ),
            wikimediaCommonsCategory = "Meenakshi Temple, Madurai",
            wikipediaPageTitle = "Meenakshi_Temple",
            references = listOf(
                TempleReference("Arulmigu Meenakshi Sundareswarar Temple", "Tamil Nadu HR&CE Department", "https://maduraimeenakshi.hrce.tn.gov.in"),
                TempleReference("Meenakshi Temple, Madurai", "Wikipedia", "https://en.wikipedia.org/wiki/Meenakshi_Temple")
            ),
            categories = listOf(TempleCategory.DEVI, TempleCategory.SHIVA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.DEVI_TEMPLES, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("rameswaram_ramanathaswamy", "srirangam_ranganathaswamy", "thanjavur_brihadeeswarar"),
            relatedStoryIds = listOf("story_devi_vishnu_sai", "story_shiva_puranam", "story_nayanmar_charitra"),
            relatedSongIds = listOf("song_devi_stotra", "song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_gayatri", "mantra_shiva"),
            nearbyDestinations = listOf("Thirumalai Nayakkar Mahal", "Alagar Kovil", "Thiruparankundram"),
            searchKeywords = listOf("madurai", "meenakshi", "sundareswarar", "tamil nadu", "మదురై", "మీనాక్షి"),
            popularityRank = 4,
            isFeatured = true
        ),

        // 12. Srirangam Ranganathaswamy (Tamil Nadu — Divya Desam #1)
        TempleRecord(
            templeId = "srirangam_ranganathaswamy",
            name = "Sri Ranganathaswamy Temple, Srirangam",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ రంగనాథ స్వామి ఆలయం, శ్రీరంగం",
                AppLanguage.ENGLISH to "Sri Ranganathaswamy Temple, Srirangam",
                AppLanguage.HINDI to "श्री रंगनाथस्वामी मंदिर, श्रीरंगम",
                AppLanguage.TAMIL to "திருவரங்கம் அரங்கநாதசுவாமி கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ರಂಗನಾಥಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ಶ್ರೀರಂಗಂ",
                AppLanguage.MALAYALAM to "ശ്രീരംഗം രംഗനാഥസ്വാമി ക്ഷേത്രം"
            ),
            mainDeity = "Sri Ranganatha Swamy (Reclining Lord Vishnu)",
            mainDeityTelugu = "శ్రీ రంగనాథ స్వామి & రంగనాయకి తాయార్",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Goddess Ranganayaki Thayar", "Sri Ramanujacharya", "Garuda", "Chakrathalwar"),
            tradition = "Sri Vaishnava / Pancharatra Agama (First Divya Desam)",
            state = "Tamil Nadu",
            district = "Tiruchirappalli",
            city = "Srirangam (Tiruchirappalli)",
            country = "India",
            completeAddress = "Srirangam, Tiruchirappalli, Tamil Nadu 620006, India",
            latitude = 10.8625,
            longitude = 78.6897,
            introduction = mapOf(
                AppLanguage.TELUGU to "కావేరి మరియు కొల్లిడం నదుల మధ్య ద్వీపంలో 155 ఎకరాలలో విస్తరించిన శ్రీరంగం — 108 దివ్య దేశాలలో ప్రథమమైనది మరియు భారతదేశంలోని అతిపెద్ద క్రియాశీల హిందూ ఆలయ సముదాయం.",
                AppLanguage.ENGLISH to "Spanning 155 acres with 7 concentric enclosures and 21 gopurams between the Kaveri and Kollidam rivers, Srirangam is the largest functioning Hindu temple complex in India and the foremost of the 108 Divya Desams."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Celebrated in Sangam literature and Alwar hymns (6th–9th c. CE), with extensive stone expansions by Cholas, Pandyas, Hoysalas, Vijayanagara kings, and Madurai Nayaks.",
                originSummaryTelugu = "తమిళ సంఘ సాహిత్యం మరియు ఆళ్వార్ల పాశురాలలో కీర్తించబడిన ఈ ఆలయాన్ని చోళులు, పాండ్యులు, హొయసలులు, విజయనగర మరియు నాయక రాజులు విస్తరించారు.",
                historicalEvidenceEnglish = "Over 640 inscriptions from the 10th century CE onward record endowments by Cholas, Pandyas (including Jatavarman Sundara Pandyan I who gilded the Vimana), Hoysalas, Vijayanagara Empire, and Madurai Nayaks. Houses the shrine of philosopher Sri Ramanujacharya (1017–1137 CE); its 73-meter Rajagopuram was completed in 1987.",
                historicalEvidenceTelugu = "10వ శతాబ్దం నుండి ఉన్న 640కు పైగా శాసనాలు చోళ, పాండ్య, హొయసల, విజయనగర మరియు నాయక రాజుల నిర్మాణాలను ధృవీకరిస్తున్నాయి. శ్రీ రామానుజాచార్యుల సన్నిధి ఇక్కడే ఉంది.",
                traditionalBeliefsEnglish = "Revered as Bhooloka Vaikuntham and 'Koil' (the foremost temple) in Sri Vaishnavism.",
                traditionalBeliefsTelugu = "శ్రీవైష్ణవ సంప్రదాయంలో 'కోయిల్'గా, భూలోక వైకుంఠంగా పూజించబడుతుంది.",
                sthalaPuranamEnglish = "According to Sriranga Mahatmyam, Lord Rama gifted the Ranga Vimana to Vibhishana; when rested on the Kaveri banks, the Lord remained here facing south toward Lanka.",
                sthalaPuranamTelugu = "శ్రీరంగ మహాత్మ్యం ప్రకారం, శ్రీరాముడు విభీషణునికి బహూకరించిన రంగవిమానం కావేరీ తీరంలో స్థిరపడింది.",
                documentedDynasties = listOf("Cholas", "Pandyas", "Hoysalas", "Vijayanagara Empire", "Madurai Nayaks"),
                historicalMilestones = listOf(
                    "6th–9th c. CE: Celebrated in 247 pasurams of Nalayira Divya Prabandham.",
                    "11th–12th c. CE: Sri Ramanujacharya leads Srirangam's Vaishnava administration.",
                    "1987 CE: Completion of 13-tiered 73-meter southern Rajagopuram.",
                    "2017 CE: UNESCO Asia-Pacific Award of Merit for Cultural Heritage Conservation."
                ),
                culturalSignificanceEnglish = "Recipient of the 2017 UNESCO Asia-Pacific Heritage Conservation Award for traditional restoration.",
                culturalSignificanceTelugu = "2017లో యునెస్కో ఆసియా-పసిఫిక్ హెరిటేజ్ అవార్డు పొందింది."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "First and foremost of the 108 Divya Desams (Koil) in Sri Vaishnava tradition.",
                AppLanguage.TELUGU to "108 దివ్య దేశాలలో ప్రథమ క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chola, Pandya, Hoysala, Vijayanagara & Nayak Dravidian Architecture",
                gopuramDetails = "21 gopurams crowned by the 73-meter 13-tiered southern Rajagopuram.",
                mandapams = "Shesharayar Mandapam (leaping horse pillars), Thousand Pillar Hall, and Garuda Mandapam.",
                garbhagriha = "Gold-plated Pranavakara (Om-shaped) Ranga Vimana enshrining reclining Lord Ranganatha.",
                sculptures = "Vijayanagara equine pillar sculptures and Hoysala Venugopala shrine carvings.",
                inscriptions = "Over 640 inscriptions in Tamil, Sanskrit, Telugu, and Kannada.",
                uniqueFeatures = "Seven concentric walled prakarams forming an entire living temple town."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Vaikuntha Ekadasi (21-day Adhyayana Utsavam)", "Panguni Uthiram", "Chithirai Ther", "Brahmotsavam"),
                brahmotsavamInfo = "21-day Vaikuntha Ekadasi festival featuring opening of Paramapada Vasal.",
                dailyPujaOverview = "Pancharatra Agama worship with Viswaroopa Seva and Divya Prabandham recitation.",
                aartiInfo = "Multiple daily Deeparadhana and Naivedyam offerings.",
                traditionalRituals = "Passing through Paramapada Vasal on Vaikuntha Ekadasi.",
                festivalHistoryNote = "Chola and Pandya inscriptions record festival endowments over a millennium ago."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning through night with brief midday worship closure; verify on srirangamranganathar.hrce.tn.gov.in.",
                darshanTimings = "Free darshan, Vishwaroopam, and Quick Darshan queues.",
                sevaDetails = "Archana, Sahasranamam, and seasonal festival sevas.",
                ticketBookingInfo = "Tamil Nadu HR&CE portal (srirangamranganathar.hrce.tn.gov.in).",
                dressCode = "Modest traditional attire strongly recommended.",
                contactInfo = "Verify helpline via Tamil Nadu HR&CE portal.",
                officialWebsite = "https://srirangamranganathar.hrce.tn.gov.in",
                bookingUrl = "https://srirangamranganathar.hrce.tn.gov.in",
                accessibilityInfo = "Battery carts operate across outer prakarams; wheelchair access up to inner halls.",
                nearbyFacilities = "Srirangam railway station (~1 km), Tiruchirappalli airport (~15 km), temple museum."
            ),
            wikimediaCommonsCategory = "Sri Ranganathaswamy Temple, Srirangam",
            wikipediaPageTitle = "Ranganathaswamy_Temple,_Srirangam",
            references = listOf(
                TempleReference("Sri Ranganathaswamy Temple Official Portal", "Tamil Nadu HR&CE Department", "https://srirangamranganathar.hrce.tn.gov.in"),
                TempleReference("Ranganathaswamy Temple, Srirangam", "Wikipedia", "https://en.wikipedia.org/wiki/Ranganathaswamy_Temple,_Srirangam")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.DIVYA_DESAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.DIVYA_DESAMS_108, TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("tirumala_venkateswara", "thanjavur_brihadeeswarar", "thiruvananthapuram_padmanabhaswamy"),
            relatedStoryIds = listOf("story_alwar_charitra", "story_vishnu_puranam"),
            relatedSongIds = listOf("song_annamayya_1", "song_suprabhatam"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Jambukeswarar Temple", "Rockfort Ucchi Pillayar"),
            searchKeywords = listOf("srirangam", "ranganathaswamy", "trichy", "divya desam", "శ్రీరంగం"),
            popularityRank = 7,
            isFeatured = true
        ),

        // 13. Rameswaram Ramanathaswamy (Tamil Nadu — Jyotirlinga + Char Dham)
        TempleRecord(
            templeId = "rameswaram_ramanathaswamy",
            name = "Arulmigu Ramanathaswamy Temple, Rameswaram",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ రామనాథ స్వామి ఆలయం, రామేశ్వరం",
                AppLanguage.ENGLISH to "Arulmigu Ramanathaswamy Temple, Rameswaram",
                AppLanguage.HINDI to "श्री रामनाथस्वामी ज्योतिर्लिंग मंदिर, रामेश्वरम",
                AppLanguage.TAMIL to "இராமேசுவரம் இராமநாதசுவாமி கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ರಾಮನಾಥಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ರಾಮೇಶ್ವರಂ",
                AppLanguage.MALAYALAM to "രാമേശ്വരം രാമനാഥസ്വാമി ക്ഷേത്രം"
            ),
            mainDeity = "Sri Ramanathaswamy (Lord Shiva — Jyotirlinga)",
            mainDeityTelugu = "శ్రీ రామనాథ స్వామి & పర్వతవర్ధిని అమ్మవారు",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Parvathavardhini", "Vishwanathar", "Visalakshi", "Sethumadhava"),
            tradition = "Shaiva (Jyotirlinga + Pan-India Char Dham)",
            state = "Tamil Nadu",
            district = "Ramanathapuram",
            city = "Rameswaram",
            country = "India",
            completeAddress = "Rameswaram Island, Ramanathapuram District, Tamil Nadu 623526, India",
            latitude = 9.2881,
            longitude = 79.3174,
            introduction = mapOf(
                AppLanguage.TELUGU to "పాంబన్ ద్వీపంలోని రామేశ్వరం — ద్వాదశ జ్యోతిర్లింగాలలో ఒకటి మరియు ఆది శంకరాచార్యుల చార్ ధామ్ క్షేత్రాలలో దక్షిణ ధామంగా ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Situated on Pamban Island, Ramanathaswamy Temple is both one of the twelve Jyotirlingas and the southern shrine of the pan-India Char Dham, celebrated for the longest pillared temple corridor in the world."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Sung by 7th-century CE Nayanmar saints; expanded from the 12th century CE by the Pandyas, Jaffna patrons, and Sethupathi rulers of Ramanathapuram.",
                originSummaryTelugu = "7వ శతాబ్దపు నాయన్మార్లు కీర్తించిన ఈ ఆలయాన్ని 12వ శతాబ్దం నుండి పాండ్యులు మరియు రామనాథపురం సేతుపతి రాజులు విస్తరించారు.",
                historicalEvidenceEnglish = "Major stone construction dates to the 12th century CE under the Pandya dynasty and Sri Lankan patronage (Parakramabahu I), while the iconic 1,212-pillared third corridor was commissioned in the 17th–18th centuries CE by Muthuramalinga Sethupathi.",
                historicalEvidenceTelugu = "12వ శతాబ్దంలో పాండ్యులు నిర్మించిన ప్రధాన ఆలయానికి, 17–18వ శతాబ్దాలలో సేతుపతి రాజులు ప్రపంచ ప్రసిద్ధమైన 1,212 స్తంభాల పొడవైన ప్రాకారాన్ని నిర్మించారు.",
                traditionalBeliefsEnglish = "Houses two revered Lingams: Ramalingam (traditionally shaped from sand by Sita) and Vishwalingam (brought by Hanuman from Kailasa); devotees worship Vishwalingam first.",
                traditionalBeliefsTelugu = "ఇక్కడ సీతమ్మ ఇసుకతో చేసిన రామలింగం మరియు హనుమంతుడు తెచ్చిన విశ్వలింగం — రెండు లింగాలు పూజింపబడతాయి.",
                sthalaPuranamEnglish = "According to Ramayana and Skanda Purana traditions, Lord Rama worshipped Shiva here after returning from Lanka to absolve Brahmahatya sin.",
                sthalaPuranamTelugu = "రావణ సంహారం తర్వాత బ్రహ్మహత్యా పాతక నివారణ కోసం శ్రీరాముడు ఇక్కడ శివలింగాన్ని ప్రతిష్ఠించి పూజించాడని పురాణ గాథ.",
                documentedDynasties = listOf("Pandyas", "Polonnaruwa / Jaffna Patrons", "Vijayanagara Empire", "Sethupathi Rulers of Ramanathapuram"),
                historicalMilestones = listOf(
                    "7th c. CE: Praised by saints Appar and Sambandar in Tevaram.",
                    "12th c. CE: Major granite sanctum built under Pandya patronage.",
                    "17th–18th c. CE: Monumental 1,212-pillared third prakaram corridor built by Sethupathi rulers."
                ),
                culturalSignificanceEnglish = "Unites North and South Indian pilgrimage traditions via the historic Kashi–Rameswaram Yatra.",
                culturalSignificanceTelugu = "కాశీ–రామేశ్వరం యాత్ర ద్వారా ఉత్తర–దక్షిణ భారత ఆధ్యాత్మిక ఐక్యతకు ప్రతీక."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Simultaneously a Dwadasha Jyotirlinga, a pan-India Char Dham, and a Paadal Petra Stalam.",
                AppLanguage.TELUGU to "ద్వాదశ జ్యోతిర్లింగం మరియు చార్ ధామ్ క్షేత్రాలలో ఒకటి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Pandya & Sethupathi Dravidian Architecture",
                gopuramDetails = "Nine-tiered 38-meter Eastern Rajagopuram and ornate Western Gopuram.",
                mandapams = "World-famous third Prakaram corridor (~1,220 m perimeter) with 1,212 carved painted pillars.",
                garbhagriha = "Dual sanctums for Ramalingam and Vishwalingam.",
                sculptures = "Massive monolithic Nandi (~4 m tall) and Sethupathi portrait sculptures.",
                inscriptions = "Pandya and Sethupathi inscriptions.",
                uniqueFeatures = "22 sacred Theertham wells inside the temple complex."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri", "Aadi Thirukalyanam", "Masi Shivaratri", "Thai Amavasai"),
                brahmotsavamInfo = "Aadi Thirukalyanam (July–August) and Maha Shivaratri feature grand chariot processions.",
                dailyPujaOverview = "Six daily worship cycles starting with early morning Sphatika Linga Darshan.",
                aartiInfo = "Sphatika Linga Deeparadhana and Sayarakshai / Arthajama aartis.",
                traditionalRituals = "Agni Theertham sea dip followed by sacred sprinkling from the 22 temple wells.",
                festivalHistoryNote = "Pilgrimage to Rameswaram has been documented across India for over a millennium."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open early morning through night with a midday break; verify on rameswaramramanathar.hrce.tn.gov.in.",
                darshanTimings = "Early morning Sphatika Linga Darshan, Free Darshan, and Special Entry queues.",
                sevaDetails = "22 Theertham bath ticket, Sphatika Linga Darshan, and Rudrabhishekam.",
                ticketBookingInfo = "Tamil Nadu HR&CE portal (rameswaramramanathar.hrce.tn.gov.in).",
                dressCode = "Modest traditional attire; dry clothes required after the 22 Theertham bath.",
                contactInfo = "Verify helpline via Tamil Nadu HR&CE portal.",
                officialWebsite = "https://rameswaramramanathar.hrce.tn.gov.in",
                bookingUrl = "https://rameswaramramanathar.hrce.tn.gov.in",
                accessibilityInfo = "Wheelchairs available; note wet stone floors near the 22 wells.",
                nearbyFacilities = "Agni Theertham beach (100 m), Rameswaram railway station (~1.5 km), Pamban Bridge."
            ),
            wikimediaCommonsCategory = "Ramanathaswamy Temple",
            wikipediaPageTitle = "Ramanathaswamy_Temple",
            references = listOf(
                TempleReference("Arulmigu Ramanathaswamy Temple", "Tamil Nadu HR&CE Department", "https://rameswaramramanathar.hrce.tn.gov.in"),
                TempleReference("Ramanathaswamy Temple, Rameswaram", "Wikipedia", "https://en.wikipedia.org/wiki/Ramanathaswamy_Temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.JYOTIRLINGA, TempleCategory.CHAR_DHAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.JYOTIRLINGAS_12, TempleCollectionType.CHAR_DHAM, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("madurai_meenakshi", "varanasi_kashi_vishwanath", "badrinath_temple"),
            relatedStoryIds = listOf("story_ramayanam", "story_shiva_puranam"),
            relatedSongIds = listOf("song_shiva_stotra", "song_rama_bhajan"),
            relatedMantraIds = listOf("mantra_shiva", "mantra_rama"),
            nearbyDestinations = listOf("Dhanushkodi", "Pamban Bridge", "Panchamukhi Hanuman"),
            searchKeywords = listOf("rameswaram", "ramanathaswamy", "jyotirlinga", "char dham", "రామేశ్వరం"),
            popularityRank = 3,
            isFeatured = true
        ),

        // 14. Brihadeeswarar Temple, Thanjavur (Tamil Nadu — UNESCO)
        TempleRecord(
            templeId = "thanjavur_brihadeeswarar",
            name = "Brihadeeswarar Temple (Peruvudaiyar Kovil), Thanjavur",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "బృహదీశ్వర ఆలయం, తంజావూరు",
                AppLanguage.ENGLISH to "Brihadeeswarar Temple, Thanjavur",
                AppLanguage.HINDI to "बृहदीश्वर मंदिर, तंजावुर",
                AppLanguage.TAMIL to "தஞ்சைப் பெருவுடையார் கோயில்",
                AppLanguage.KANNADA to "ಬೃಹದೀಶ್ವರ ದೇವಸ್ಥಾನ, ತಂಜಾವೂರು",
                AppLanguage.MALAYALAM to "തഞ്ചാവൂർ ബൃഹദീശ്വര ക്ഷേത്രം"
            ),
            mainDeity = "Sri Brihadeeswarar / Peruvudaiyar (Lord Shiva)",
            mainDeityTelugu = "శ్రీ బృహదీశ్వర స్వామి (పెరువుడైయార్)",
            mainDeityKey = "shiva",
            otherDeities = listOf("Periyanayaki Amman", "Subramanya", "Chandikeswarar", "Dakshinamurthy"),
            tradition = "Shaiva (Imperial Chola Heritage — UNESCO World Heritage Site)",
            state = "Tamil Nadu",
            district = "Thanjavur",
            city = "Thanjavur",
            country = "India",
            completeAddress = "Membalam Road, Balaganapathy Nagar, Thanjavur, Tamil Nadu 613007, India",
            latitude = 10.7828,
            longitude = 79.1318,
            introduction = mapOf(
                AppLanguage.TELUGU to "రాజరాజ చోళుడు క్రీ.శ. 1010లో నిర్మించిన తంజావూరు బృహదీశ్వర ఆలయం యునెస్కో ప్రపంచ వారసత్వ సంపదగా గుర్తించబడిన గ్రానైట్ అద్భుతం.",
                AppLanguage.ENGLISH to "Commissioned by Emperor Rajaraja Chola I and consecrated in 1010 CE, Thanjavur's Brihadeeswarar Temple is a UNESCO World Heritage Site and one of history's greatest granite temples."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Precisely dated by Rajaraja Chola I's Tamil inscriptions: begun c. 1003 CE and consecrated in 1010 CE.",
                originSummaryTelugu = "మొదటి రాజరాజ చోళుని శాసనాల ప్రకారం క్రీ.శ. 1003లో ప్రారంభమై 1010లో ప్రతిష్ఠింపబడింది.",
                historicalEvidenceEnglish = "Designed by architect Kunjara Mallan Rajaraja Perunthachan under Rajaraja Chola I (985–1014 CE) entirely in interlocking granite. Extensive Tamil inscriptions record royal donations, temple musicians, dancers, and administration. Later additions include the Nayak-era Nandi pavilion and Subramanya shrine.",
                historicalEvidenceTelugu = "రాజరాజ చోళుని శాసనాలు ఆలయ నిర్మాణం, బంగారు దానాలు, నర్తకులు, సంగీత విద్వాంసుల వివరాలను ఖచ్చితంగా నమోదు చేశాయి.",
                traditionalBeliefsEnglish = "Worshipped as Peruvudaiyar (Great Lord) in a towering 3.7-meter monolithic Lingam with continuous worship for over 1,015 years.",
                traditionalBeliefsTelugu = "12 అడుగులకు పైగా ఎత్తైన మహా శివలింగ రూపంలో వెయ్యేళ్ళుగా నిత్యపూజలు అందుకుంటున్నారు.",
                sthalaPuranamEnglish = "Honored in Shaiva tradition as Dakshina Meru (cosmic mountain of the south).",
                sthalaPuranamTelugu = "దక్షిణ మేరువుగా ఈ ఆలయ విమానం వర్ణించబడింది.",
                documentedDynasties = listOf("Imperial Cholas (Rajaraja I)", "Pandyas", "Vijayanagara Empire", "Thanjavur Nayaks", "Thanjavur Marathas"),
                historicalMilestones = listOf(
                    "1003–1010 CE: Built and consecrated by Emperor Rajaraja Chola I.",
                    "16th–17th c. CE: Nayak rulers add monolithic Nandi pavilion and Subramanya shrine.",
                    "1987 CE: Inscribed as a UNESCO World Heritage Site (Great Living Chola Temples)."
                ),
                culturalSignificanceEnglish = "Preserves rare 11th-century Chola frescoes and 81 carved Bharatanatyam Karana dance sculptures.",
                culturalSignificanceTelugu = "11వ శతాబ్దపు చోళ కుడ్యచిత్రాలు మరియు 81 భరతనాట్య కరణ శిల్పాలకు నిలయం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Flagship of the 'Great Living Chola Temples'—active Shaiva worship for over a millennium.",
                AppLanguage.TELUGU to "వెయ్యేళ్ళుగా నిత్యపూజలు జరిగే సజీవ చోళ మహా శివాలయం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Imperial Chola Dravidian Granite Architecture",
                gopuramDetails = "Keralantakan Tiruvasal and Rajarajan Tiruvasal twin gateway towers.",
                mandapams = "Pillared Maha Mandapam, Mukha Mandapam, and Nayak-period Nandi Mandapam.",
                garbhagriha = "66-meter hollow-core granite Sri Vimana crowned by an ~80-ton monolithic capstone.",
                sculptures = "Colossal monolithic Nandi (~20 tons) and 81 Bharatanatyam karana reliefs.",
                inscriptions = "Detailed 11th-century Tamil inscriptions on Chola governance and temple patronage.",
                uniqueFeatures = "Constructed entirely of interlocking granite without mortar."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri", "Chithirai Brahmotsavam", "Aippasi Annabhishekam", "Sathaya Vizha"),
                brahmotsavamInfo = "Chithirai festival features a grand wooden temple chariot procession.",
                dailyPujaOverview = "Four to six daily Agamic worship cycles.",
                aartiInfo = "Morning and evening Deeparadhana.",
                traditionalRituals = "Pradosha Abhishekam to the colossal Nandi and annual Annabhishekam.",
                festivalHistoryNote = "Festival endowments are engraved directly on the 1010 CE granite plinth."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and late afternoon through night; verify hours via ASI / TN HR&CE.",
                darshanTimings = "Free entry and darshan; ASI monument guidelines apply.",
                sevaDetails = "Archana and Pradosham worship via temple office.",
                ticketBookingInfo = "No entry fee; check TN HR&CE for special sevas.",
                dressCode = "Modest attire recommended.",
                contactInfo = "Maintained jointly by ASI and Thanjavur Palace Devasthanam.",
                officialWebsite = "https://whc.unesco.org/en/list/250/",
                bookingUrl = null,
                accessibilityInfo = "Expansive level stone courtyard suitable for wheelchairs; steps at inner sanctum.",
                nearbyFacilities = "ASI interpretation museum, Thanjavur Royal Palace (~1.5 km), railway station (~2 km)."
            ),
            wikimediaCommonsCategory = "Brihadisvara Temple, Thanjavur",
            wikipediaPageTitle = "Brihadisvara_Temple",
            references = listOf(
                TempleReference("Great Living Chola Temples — UNESCO", "UNESCO", "https://whc.unesco.org/en/list/250/"),
                TempleReference("Brihadisvara Temple, Thanjavur", "ASI / Wikipedia", "https://en.wikipedia.org/wiki/Brihadisvara_Temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("suryanar_kovil", "srirangam_ranganathaswamy", "madurai_meenakshi"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_nayanmar_charitra"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva"),
            nearbyDestinations = listOf("Saraswathi Mahal Library", "Gangaikonda Cholapuram", "Airavatesvara Temple"),
            searchKeywords = listOf("thanjavur", "brihadeeswarar", "chola", "unesco", "తంజావూరు", "బృహదీశ్వర"),
            popularityRank = 8,
            isFeatured = true
        ),

        // 15. Suryanar Kovil (Tamil Nadu — Navagraha)
        TempleRecord(
            templeId = "suryanar_kovil",
            name = "Arulmigu Suryanar Kovil (Navagraha Sthalam), Thanjavur",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "సూర్యనార్ కోవిల్ (నవగ్రహ ఆలయం), తంజావూరు",
                AppLanguage.ENGLISH to "Arulmigu Suryanar Kovil (Navagraha Temple), Thanjavur",
                AppLanguage.HINDI to "सूर्यनार कोविल (नवग्रह मंदिर), तंजावुर",
                AppLanguage.TAMIL to "சூரியனார் கோயில்",
                AppLanguage.KANNADA to "ಸೂರ್ಯನಾರ್ ಕೋವಿಲ್ (ನವಗ್ರಹ ದೇವಸ್ಥಾನ)",
                AppLanguage.MALAYALAM to "സൂര്യനാർ കോവിൽ"
            ),
            mainDeity = "Sri Suryanar (Sun God) & Navagrahas",
            mainDeityTelugu = "శ్రీ సూర్యనారాయణ స్వామి & నవగ్రహాలు",
            mainDeityKey = "navagraha",
            otherDeities = listOf("Ushadevi", "Pratyusha Devi", "All Nine Navagrahas", "Kasi Viswanathar"),
            tradition = "Saura / Shaiva (Navagraha Pilgrimage Circuit)",
            state = "Tamil Nadu",
            district = "Thanjavur",
            city = "Suryanar Kovil (Aduthurai)",
            country = "India",
            completeAddress = "Suryanar Kovil, Thiruvidaimarudur Taluk, Thanjavur District, Tamil Nadu 612102, India",
            latitude = 11.0289,
            longitude = 79.4793,
            introduction = mapOf(
                AppLanguage.TELUGU to "కుంభకోణం సమీపంలోని సూర్యనార్ కోవిల్ దక్షిణ భారతదేశంలో సూర్యభగవానునికి మరియు నవగ్రహాలకు ప్రత్యేకంగా అంకితమైన అరుదైన చోళ కాలపు ఆలయం.",
                AppLanguage.ENGLISH to "Near Kumbakonam, Suryanar Kovil is the primary shrine of Tamil Nadu's nine-temple Navagraha circuit and uniquely houses separate shrines for all nine planetary deities."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Built around 1100 CE under Chola Emperor Kulottunga Chola I and originally inscribed as 'Kulottunga Chola Marttandalayam'.",
                originSummaryTelugu = "క్రీ.శ. 1100 ప్రాంతంలో మొదటి కులోత్తుంగ చోళుని పాలనలో నిర్మించబడింది.",
                historicalEvidenceEnglish = "Temple inscriptions confirm construction under Kulottunga Chola I (1070–1120 CE), with subsequent Vijayanagara endowments. It is the only Navagraha temple in Tamil Nadu where Surya is the presiding central deity.",
                historicalEvidenceTelugu = "ఆలయ శిలాశాసనాలు మొదటి కులోత్తుంగ చోళుని (1070–1120) నిర్మాణాన్ని మరియు విజయనగర దానాలను ధృవీకరిస్తున్నాయి.",
                traditionalBeliefsEnglish = "Devotees begin the Kumbakonam Navagraha pilgrimage here seeking health, clarity, and planetary harmony.",
                traditionalBeliefsTelugu = "కుంభకోణం నవగ్రహ యాత్రలో మొదటి క్షేత్రంగా, ఆరోగ్యం మరియు గ్రహ దోష నివారణ కోసం భక్తులు ఇక్కడ పూజిస్తారు.",
                sthalaPuranamEnglish = "According to Sthala Puranam, Sage Kalava worshipped the nine planetary deities here for relief from illness, and they were blessed to grant grace at this shrine.",
                sthalaPuranamTelugu = "కాలవ మహర్షి తపస్సు ఫలితంగా నవగ్రహాలు ఇక్కడ స్థిరపడి భక్తులను అనుగ్రహిస్తున్నాయని స్థలపురాణం.",
                documentedDynasties = listOf("Later Cholas (Kulottunga Chola I)", "Vijayanagara Empire", "Thiruvavaduthurai Adheenam"),
                historicalMilestones = listOf(
                    "c. 1100 CE: Constructed under Kulottunga Chola I as Kulottunga Chola Marttandalayam.",
                    "16th c. CE: Vijayanagara endowments.",
                    "Modern Era: Administered by Thiruvavaduthurai Adheenam."
                ),
                culturalSignificanceEnglish = "A rare surviving South Indian Sun Temple within the Chola Dravidian tradition.",
                culturalSignificanceTelugu = "దక్షిణ భారతదేశంలో చోళుల కాలపు అరుదైన సూర్యాలయం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Chief shrine among Tamil Nadu's 9 Navagraha Sthalams.",
                AppLanguage.TELUGU to "తమిళనాడు నవగ్రహ క్షేత్రాలలో ప్రధానమైన సూర్య క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chola Dravidian Temple Architecture",
                gopuramDetails = "Five-tiered Rajagopuram opening to a walled courtyard.",
                mandapams = "Pillared Mandapa with Guru Bhagavan directly facing Surya.",
                garbhagriha = "West-facing sanctum enshrining Surya flanked by Ushadevi and Pratyusha Devi.",
                sculptures = "Dedicated shrines and granite icons of all nine planetary deities.",
                inscriptions = "Chola and Vijayanagara Tamil inscriptions.",
                uniqueFeatures = "Uniquely houses Surya as main deity with individual shrines for every Navagraha."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Ratha Saptami", "Thai Pongal (Makara Sankranti)", "Chithirai Festival", "Sundays of Karthigai"),
                brahmotsavamInfo = "Ten-day Ratha Saptami festival celebrated with special solar processions.",
                dailyPujaOverview = "Four daily Agamic sessions with special Navagraha Archana on Sundays.",
                aartiInfo = "Morning and evening Deeparadhana.",
                traditionalRituals = "Offering red lotuses and wheat dishes to Surya on Sundays.",
                festivalHistoryNote = "Chola inscriptions attest to solar festival observances since the 12th century."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and late afternoon through evening; confirm timings locally.",
                darshanTimings = "General darshan and Archana daily; Sundays are busiest.",
                sevaDetails = "Navagraha Archana and Homam at temple office.",
                ticketBookingInfo = "Temple office / TN HR&CE guidelines.",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify via Tamil Nadu Tourism / HR&CE.",
                officialWebsite = "https://www.tamilnadutourism.tn.gov.in",
                bookingUrl = null,
                accessibilityInfo = "Single-level courtyard suitable for elderly visitors.",
                nearbyFacilities = "Kumbakonam (~15 km) and Aduthurai railway station (~3 km)."
            ),
            wikimediaCommonsCategory = "Suryanar Koil",
            wikipediaPageTitle = "Suryanar_Koil",
            references = listOf(
                TempleReference("Suryanar Koil — Tamil Nadu Tourism", "Government of Tamil Nadu", "https://www.tamilnadutourism.tn.gov.in"),
                TempleReference("Suryanar Koil", "Wikipedia", "https://en.wikipedia.org/wiki/Suryanar_Koil")
            ),
            categories = listOf(TempleCategory.NAVAGRAHA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("thanjavur_brihadeeswarar", "srirangam_ranganathaswamy", "srikalahasti_temple"),
            relatedStoryIds = listOf("story_navagraha_kathalu"),
            relatedSongIds = listOf("song_suprabhatam"),
            relatedMantraIds = listOf("mantra_gayatri"),
            nearbyDestinations = listOf("Kumbakonam Temples", "Thingalur Chandran", "Vaitheeswaran Koil"),
            searchKeywords = listOf("suryanar", "navagraha", "surya", "sun temple", "సూర్యనార్", "నవగ్రహ"),
            popularityRank = 24,
            isNewlyAdded = true
        ),

        // 16. Udupi Sri Krishna Matha (Karnataka)
        TempleRecord(
            templeId = "udupi_sri_krishna",
            name = "Sri Krishna Matha, Udupi",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ కృష్ణ మఠం, ఉడిపి",
                AppLanguage.ENGLISH to "Sri Krishna Matha, Udupi",
                AppLanguage.HINDI to "श्री कृष्ण मठ, उडुपी",
                AppLanguage.TAMIL to "உடுப்பி ஸ்ரீ கிருஷ்ணர் மடம்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಕೃಷ್ಣ ಮಠ, ಉಡುಪಿ",
                AppLanguage.MALAYALAM to "ഉഡുപ്പി ശ്രീകൃഷ്ണ മഠം"
            ),
            mainDeity = "Lord Bala Krishna",
            mainDeityTelugu = "శ్రీ బాలకృష్ణ స్వామి",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Anantheshwara (adjacent)", "Chandramouleeshwara", "Mukhyaprana (Hanuman)"),
            tradition = "Dvaita Vedanta (Madhva Sampradaya — Ashta Mathas)",
            state = "Karnataka",
            district = "Udupi",
            city = "Udupi",
            country = "India",
            completeAddress = "Car Street, Thenkpete, Maruthi Veethika, Udupi, Karnataka 576101, India",
            latitude = 13.3409,
            longitude = 74.7518,
            introduction = mapOf(
                AppLanguage.TELUGU to "13వ శతాబ్దంలో మధ్వాచార్యులు స్థాపించిన ఉడిపి శ్రీకృష్ణ మఠం ద్వైత వేదాంత సంప్రదాయానికి, కనకన కిండి దర్శనానికి మరియు నిత్య అన్నదానానికి ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Founded in the 13th century CE by Sri Madhvacharya, Udupi Sri Krishna Matha is the center of Dvaita Vedanta, renowned for viewing Bala Krishna through the ornate Kanakana Kindi window."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Established in the 13th century CE by Sri Madhvacharya (1238–1317 CE), who created the Ashta Matha (eight monasteries) stewardship system.",
                originSummaryTelugu = "13వ శతాబ్దంలో శ్రీ మధ్వాచార్యులు (1238–1317) ఈ ఆలయాన్ని స్థాపించి, అష్ట మఠాల పూజా విధానాన్ని ప్రవేశపెట్టారు.",
                historicalEvidenceEnglish = "Chronicles of the eight Udupi Mathas document Sri Madhvacharya's 13th-century consecration of Bala Krishna. In the 16th century CE, Saint Vadiraja Tirtha institutionalized the biennial 'Paryaya' rotation of administration among the Ashta Mathas, which continues unbroken.",
                historicalEvidenceTelugu = "13వ శతాబ్దంలో మధ్వాచార్యులు విగ్రహ ప్రతిష్ఠ చేయగా, 16వ శతాబ్దంలో శ్రీ వాదిరాజ తీర్థులు రెండేళ్లకోసారి మారే 'పర్యాయ' పద్ధతిని స్థాపించారు.",
                traditionalBeliefsEnglish = "Bala Krishna holding a churning rod and rope is viewed exclusively through the silver-plated Navagraha Kindi and Kanakana Kindi windows.",
                traditionalBeliefsTelugu = "బాలకృష్ణుని దర్శనం నవగ్రహ కిండి మరియు కనకన కిండి ద్వారా మాత్రమే లభిస్తుంది.",
                sthalaPuranamEnglish = "Biographical traditions recount Madhvacharya obtaining the Dwarka Bala Krishna idol from gopichandana clay off Malpe coast, and the deity turning westward to bless saint-poet Kanakadasa through Kanakana Kindi.",
                sthalaPuranamTelugu = "మాల్పె తీరంలో లభించిన బాలకృష్ణ విగ్రహాన్ని మధ్వాచార్యులు ప్రతిష్ఠించారని, భక్త కనకదాసు కోసం స్వామి పడమర వైపు తిరిగి 'కనకన కిండి' ద్వారా దర్శనమిచ్చాడని ప్రసిద్ధ గాథ.",
                documentedDynasties = listOf("Alupa Dynasty Era", "Vijayanagara Patronage", "Ashta Mathas of Udupi"),
                historicalMilestones = listOf(
                    "13th c. CE: Sri Madhvacharya establishes Sri Krishna Matha and Ashta Mathas.",
                    "16th c. CE: Sri Vadiraja Tirtha introduces the biennial Paryaya rotation.",
                    "16th c. CE: Haridasa saints Kanakadasa and Purandaradasa compose devotional songs here."
                ),
                culturalSignificanceEnglish = "Cradle of Haridasa music, Dvaita Vedanta, and Udupi community Annadana.",
                culturalSignificanceTelugu = "హరిదాస సంగీతం, ద్వైత వేదాంతం మరియు ఉడిపి అన్నదాన సంప్రదాయానికి కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Global headquarters of Dvaita Vaishnavism and one of Karnataka's holiest Krishna shrines.",
                AppLanguage.TELUGU to "ద్వైత వైష్ణవ సంప్రదాయానికి ప్రధాన కేంద్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Coastal Karnataka / Tulu Nadu Sloping-Roof & Dravidian Architecture",
                gopuramDetails = "Traditional tiled timber-and-stone exterior bordering Car Street.",
                mandapams = "Chandra Shala, Bhojana Shala dining hall, and Madhva Sarovara tank.",
                garbhagriha = "West-facing sanctum viewed through the silver-plated Navagraha Kindi.",
                sculptures = "Carved wooden chariots and Kanakana Kindi tower.",
                inscriptions = "Historical records preserved across the Ashta Mathas.",
                uniqueFeatures = "Unbroken 2-year Paryaya stewardship and daily free Annaprasadam meals."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Paryaya Festival (biennial, January)", "Sri Krishna Janmashtami (Vittal Pindi)", "Makara Sankranti Saptotsava", "Laksha Deepotsava"),
                brahmotsavamInfo = "Biennial Paryaya Mahotsava celebrates the ceremonial handover between the eight Mathas.",
                dailyPujaOverview = "Fourteen daily pujas conducted exclusively by the reigning Paryaya Swamiji.",
                aartiInfo = "Mahapuja and evening chariot procession around Car Street.",
                traditionalRituals = "Darshan through Kanakana Kindi and banana-leaf Annaprasadam.",
                festivalHistoryNote = "The biennial Paryaya cycle has operated continuously for over 500 years."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning to night; verify puja schedules on srikrishnamatha.org.",
                darshanTimings = "Continuous darshan through Navagraha Kindi.",
                sevaDetails = "Annadana Seva, Golden Chariot Seva, and Archana.",
                ticketBookingInfo = "No entry fee; seva bookings via official Matha office/portal.",
                dressCode = "Modest traditional attire; men traditionally remove upper garments in certain inner halls.",
                contactInfo = "Verify details via srikrishnamatha.org.",
                officialWebsite = "https://www.srikrishnamatha.org",
                bookingUrl = null,
                accessibilityInfo = "Flat Car Street access; staff assist elderly pilgrims.",
                nearbyFacilities = "Free daily Annaprasadam hall, Udupi railway station (~4 km)."
            ),
            wikimediaCommonsCategory = "Udupi Sri Krishna Matha",
            wikipediaPageTitle = "Udupi_Sri_Krishna_Matha",
            references = listOf(
                TempleReference("Udupi Sri Krishna Matha", "Ashta Mathas Official Portal", "https://www.srikrishnamatha.org"),
                TempleReference("Udupi Sri Krishna Matha", "Wikipedia", "https://en.wikipedia.org/wiki/Udupi_Sri_Krishna_Matha")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("guruvayur_sri_krishna", "hampi_virupaksha", "dwarka_dwarkadhish"),
            relatedStoryIds = listOf("story_krishna_leelalu", "story_bhagavatam"),
            relatedSongIds = listOf("song_krishna_bhajan"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Anantheshwara Temple", "Malpe Beach", "Kollur Mookambika"),
            searchKeywords = listOf("udupi", "krishna", "madhvacharya", "karnataka", "ఉడిపి"),
            popularityRank = 14
        ),

        // 17. Virupaksha Temple, Hampi (Karnataka — UNESCO)
        TempleRecord(
            templeId = "hampi_virupaksha",
            name = "Sri Virupaksha Temple, Hampi",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ విరూపాక్ష స్వామి ఆలయం, హంపి",
                AppLanguage.ENGLISH to "Sri Virupaksha Temple, Hampi",
                AppLanguage.HINDI to "श्री विरूपाक्ष मंदिर, हम्पी",
                AppLanguage.TAMIL to "ஹம்பி விருபாக்ஷர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ವಿರೂಪಾಕ್ಷ ದೇವಸ್ಥಾನ, ಹಂಪಿ",
                AppLanguage.MALAYALAM to "ഹമ്പി വിരൂപാക്ഷ ക്ഷേത്രം"
            ),
            mainDeity = "Sri Virupaksha (Lord Shiva)",
            mainDeityTelugu = "శ్రీ విరూపాక్ష స్వామి & పంపాదేవి",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Pampadevi", "Goddess Bhuvaneshwari", "Vidyaranya"),
            tradition = "Shaiva (Vijayanagara Heritage — UNESCO World Heritage Site)",
            state = "Karnataka",
            district = "Vijayanagara",
            city = "Hampi",
            country = "India",
            completeAddress = "Hampi Bazaar, Hampi, Vijayanagara District, Karnataka 583239, India",
            latitude = 15.3350,
            longitude = 76.4590,
            introduction = mapOf(
                AppLanguage.TELUGU to "తుంగభద్ర నది ఒడ్డున ఉన్న హంపి విరూపాక్ష ఆలయం 7వ శతాబ్దం నుండి నిరంతర పూజలు అందుకుంటున్న యునెస్కో ప్రపంచ వారసత్వ క్షేత్రం.",
                AppLanguage.ENGLISH to "Set beside the Tungabhadra River within UNESCO-listed Hampi, the Virupaksha Temple has been in uninterrupted worship since at least the 7th century CE and was the royal shrine of the Vijayanagara Empire."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Inscriptions document worship from the 7th–9th centuries CE; expanded into a grand imperial complex by the Vijayanagara emperors (14th–16th centuries CE).",
                originSummaryTelugu = "7–9వ శతాబ్దాల నుండే పూజలు కొనసాగుతున్న ఈ ఆలయాన్ని 14–16వ శతాబ్దాలలో విజయనగర చక్రవర్తులు విస్తరించారు.",
                historicalEvidenceEnglish = "Epigraphic inscriptions attest to an active shrine from the 7th–9th centuries CE. Following the 1336 CE founding of Vijayanagara, Virupaksha became the empire's tutelary deity. In 1510 CE, Emperor Sri Krishnadevaraya built the pillared Ranga Mandapa and renovated the nine-tiered Eastern Gopuram for his coronation.",
                historicalEvidenceTelugu = "1336లో విజయనగర స్థాపన తర్వాత విరూపాక్షుడు రాజ్య కులదైవంగా పూజింపబడ్డారు. 1510లో శ్రీకృష్ణదేవరాయలు రంగమండపం మరియు తూర్పు గోపురాన్ని నిర్మించారు.",
                traditionalBeliefsEnglish = "Continuously active Shiva temple despite the 1565 CE fall of Vijayanagara.",
                traditionalBeliefsTelugu = "1565లో విజయనగర పతనం తర్వాత కూడా నిత్యపూజలు ఆగకుండా కొనసాగుతున్న సజీవ శివక్షేత్రం.",
                sthalaPuranamEnglish = "According to Pampa Mahatmyam, Goddess Pampa performed penance by the Tungabhadra to wed Lord Shiva; surrounding hills are also linked to Kishkindha of the Ramayana.",
                sthalaPuranamTelugu = "పంపా మహాత్మ్యం ప్రకారం పంపాదేవి తపస్సు చేసి విరూపాక్షుని వివాహమాడింది; సమీప కొండలు కిష్కింధ ప్రాంతంగా ప్రసిద్ధి.",
                documentedDynasties = listOf("Chalukyas", "Hoysalas", "Vijayanagara Empire (Sangama, Saluva, Tuluva)"),
                historicalMilestones = listOf(
                    "7th–9th c. CE: Earliest inscriptions referencing Virupaksha-Pampa worship.",
                    "1336 CE: Adopted as tutelary deity of the Vijayanagara Empire.",
                    "1510 CE: Ranga Mandapa and Gopuram built by Emperor Sri Krishnadevaraya.",
                    "1986 CE: Hampi inscribed as a UNESCO World Heritage Site."
                ),
                culturalSignificanceEnglish = "A defining monument of Vijayanagara architecture and shared Telugu-Kannada heritage.",
                culturalSignificanceTelugu = "విజయనగర శిల్పకళ మరియు తెలుగు-కన్నడ చారిత్రక వైభవానికి సజీవ సాక్ష్యం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of India's oldest continuously functioning temples.",
                AppLanguage.TELUGU to "భారతదేశంలో అత్యంత ప్రాచీన సజీవ శివాలయాలలో ఒకటి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Vijayanagara & Chalukyan Dravidian Architecture",
                gopuramDetails = "Nine-tiered 50-meter Eastern Gopuram overlooking Hampi Bazaar.",
                mandapams = "Krishnadevaraya's Ranga Mandapa (1510 CE) with painted ceiling murals.",
                garbhagriha = "East-facing Virupaksha Lingam sanctum flanked by Pampadevi and Bhuvaneshwari shrines.",
                sculptures = "Yali pillars, Chalukyan lathe-turned pillars, and Vijayanagara ceiling murals.",
                inscriptions = "Kannada and Telugu Vijayanagara inscriptions, including Krishnadevaraya's 1510 CE coronation inscription.",
                uniqueFeatures = "Natural pinhole-camera projection of the Eastern Gopuram on the inner wall."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Virupaksha Car Festival (Phalguna)", "Pampa-Virupaksha Marriage Festival", "Maha Shivaratri"),
                brahmotsavamInfo = "Annual Chariot Festival (March–April) along historic Hampi Bazaar.",
                dailyPujaOverview = "Morning Abhishekam, Archana, and evening Deeparadhana.",
                aartiInfo = "Morning and evening Harati.",
                traditionalRituals = "Tungabhadra river rituals and Shaiva worship.",
                festivalHistoryNote = "Portuguese traveler Domingo Paes (1520 CE) documented Hampi's grand festivals."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning to evening daily; verify current timings locally.",
                darshanTimings = "General darshan open throughout temple hours.",
                sevaDetails = "Archana and Abhishekam at temple counter.",
                ticketBookingInfo = "Minimal heritage/camera fee may apply per state/ASI guidelines.",
                dressCode = "Modest attire recommended.",
                contactInfo = "Managed under Karnataka Muzrai Department & ASI.",
                officialWebsite = "https://whc.unesco.org/en/list/241/",
                bookingUrl = null,
                accessibilityInfo = "Outer courtyard accessible; stone steps lead into inner mandapas.",
                nearbyFacilities = "Hampi Bazaar, Hospet railway station (~13 km), ASI Museum."
            ),
            wikimediaCommonsCategory = "Virupaksha Temple, Hampi",
            wikipediaPageTitle = "Virupaksha_Temple,_Hampi",
            references = listOf(
                TempleReference("Group of Monuments at Hampi — UNESCO", "UNESCO", "https://whc.unesco.org/en/list/241/"),
                TempleReference("Virupaksha Temple, Hampi", "ASI / Wikipedia", "https://en.wikipedia.org/wiki/Virupaksha_Temple,_Hampi")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("udupi_sri_krishna", "srisailam_mallikarjuna", "tirumala_venkateswara"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_ramayanam"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva"),
            nearbyDestinations = listOf("Vittala Temple", "Anjanadri Hill", "Hemakuta Hill"),
            searchKeywords = listOf("hampi", "virupaksha", "vijayanagara", "unesco", "హంపి", "విరూపాక్ష"),
            popularityRank = 16
        ),

        // 18. Sree Padmanabhaswamy Temple, Thiruvananthapuram (Kerala — Divya Desam)
        TempleRecord(
            templeId = "thiruvananthapuram_padmanabhaswamy",
            name = "Sree Padmanabhaswamy Temple, Thiruvananthapuram",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ పద్మనాభ స్వామి ఆలయం, తిరువనంతపురం",
                AppLanguage.ENGLISH to "Sree Padmanabhaswamy Temple, Thiruvananthapuram",
                AppLanguage.HINDI to "श्री पद्मनाभस्वामी मंदिर, तिरुवनंतपुरम",
                AppLanguage.TAMIL to "திருவனந்தபுரம் பத்மநாபசுவாமி கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಪದ್ಮನಾಭಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ತಿರುವನಂತಪುರಂ",
                AppLanguage.MALAYALAM to "ശ്രീ പത്മനാഭസ്വാമി ക്ഷേത്രം, തിരുവനന്തപുരം"
            ),
            mainDeity = "Sree Padmanabhaswamy (Ananthasayanam Lord Vishnu)",
            mainDeityTelugu = "శ్రీ అనంత పద్మనాభ స్వామి",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Narasimha Swamy", "Krishna Swamy", "Ayyappa", "Garuda"),
            tradition = "Vaishnava (108 Divya Desam — Kerala & Dravidian Tradition)",
            state = "Kerala",
            district = "Thiruvananthapuram",
            city = "Thiruvananthapuram",
            country = "India",
            completeAddress = "West Nada, Fort, East Fort, Pazhavangadi, Thiruvananthapuram, Kerala 695023, India",
            latitude = 8.4828,
            longitude = 76.9436,
            introduction = mapOf(
                AppLanguage.TELUGU to "కేరళ రాజధాని తిరువనంతపురంలో ఉన్న శ్రీ పద్మనాభ స్వామి ఆలయం 108 దివ్య దేశాలలో ఒకటి; 18 అడుగుల అనంతశయన మహావిష్ణువును మూడు ద్వారాల ద్వారా దర్శిస్తారు.",
                AppLanguage.ENGLISH to "In the heart of Thiruvananthapuram, Sree Padmanabhaswamy Temple is a revered Divya Desam famed for its 18-foot reclining Vishnu idol viewed through three sanctum doors."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Referenced in 9th-century CE Alwar hymns (Nammalwar); rebuilt in its present stone grandeur in the 18th century CE by Travancore Maharaja Marthanda Varma.",
                originSummaryTelugu = "9వ శతాబ్దపు ఆళ్వార్ల పాశురాలలో కీర్తించబడిన ఈ ఆలయాన్ని 18వ శతాబ్దంలో ట్రావెన్‌కోర్ మహారాజా మార్తాండ వర్మ పునర్నిర్మించారు.",
                historicalEvidenceEnglish = "Early references appear in Sangam works and Nammalwar's 9th-century Tiruvaymoli. Reconstruction began in 1731 CE under Maharaja Marthanda Varma, who consecrated the 18-foot idol made of 12,008 Saligramas, built the monolithic Ottakkal Mandapam, and dedicated Travancore to the Lord in the 1750 CE Trippadidanam.",
                historicalEvidenceTelugu = "1731లో మహారాజా మార్తాండ వర్మ 12,008 సాలగ్రామాలతో 18 అడుగుల విగ్రహాన్ని ప్రతిష్ఠించి, 1750లో 'త్రిప్పాదిదానం' ద్వారా రాజ్యాన్ని స్వామికి అంకితం చేశారు.",
                traditionalBeliefsEnglish = "Presiding deity reclines in Ananthasayanam on Adisesha and is viewed sequentially through three sanctum doors.",
                traditionalBeliefsTelugu = "ఆదిశేషునిపై శయనించిన స్వామిని మూడు ద్వారాల గుండా దర్శిస్తారు.",
                sthalaPuranamEnglish = "Tradition links the shrine to sage Vilwamangalam Swamiyar, to whom Lord Vishnu manifested in Ananthasayanam form.",
                sthalaPuranamTelugu = "విల్వమంగళం స్వామియార్ భక్తికి మెచ్చి మహావిష్ణువు అనంతశయన రూపంలో ప్రత్యక్షమయ్యారని స్థలపురాణం.",
                documentedDynasties = listOf("Ay Dynasty", "Venad / Travancore Royal Family (Marthanda Varma)"),
                historicalMilestones = listOf(
                    "9th c. CE: Celebrated by Saint Nammalwar as Thiruvananthapuram Divya Desam.",
                    "1731–1750 CE: Stone reconstruction, 12,008-Saligrama idol, and Trippadidanam by Marthanda Varma.",
                    "2011 CE: Court-supervised inventory of historic temple vaults (Kallaras)."
                ),
                culturalSignificanceEnglish = "Architectural bridge between Kerala timber-gabled temple art and Dravidian granite corridors.",
                culturalSignificanceTelugu = "కేరళ మరియు ద్రావిడ ఆలయ నిర్మాణ శైలుల అపురూప సంగమం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the 108 Divya Desams (Malai Nadu) and a towering spiritual landmark of Kerala.",
                AppLanguage.TELUGU to "108 దివ్య దేశాలలో ప్రముఖ మలైనాడు క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Fusion of Kerala & Dravidian Architecture",
                gopuramDetails = "Seven-tiered 30-meter Eastern Gopuram reflected in Padmatheertham tank.",
                mandapams = "Sheevelippura corridor (365+ sculpted pillars), Kulasekhara Mandapam, and monolithic Ottakkal Mandapam.",
                garbhagriha = "Sanctum housing the 18-foot Ananthasayanam idol crafted from 12,008 Gandaki Saligramas.",
                sculptures = "Stone Deepalakshmis, wood carvings, and Kerala murals.",
                inscriptions = "Historical Malayalam/Tamil inscriptions and Mathilakam palm-leaf archives.",
                uniqueFeatures = "Three-door sequential darshan and single-slab Ottakkal Mandapam."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Alpassi Utsavam (Oct–Nov)", "Painkuni Utsavam (Mar–Apr)", "Lakshadeepam (every 6 years)", "Navaratri"),
                brahmotsavamInfo = "Biannual 10-day Alpassi and Painkuni festivals culminate in the Arattu procession to Shangumugham Beach.",
                dailyPujaOverview = "Traditional Kerala Tantric worship sessions.",
                aartiInfo = "Deeparadhana and Seeveli processions.",
                traditionalRituals = "Strict Kerala temple etiquette and oil-lamp-lit sanctum darshan.",
                festivalHistoryNote = "The biannual Arattu procession uniquely crosses Thiruvananthapuram airport runway by longstanding civic custom."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Opens in distinct morning and evening darshan windows; verify daily slots on spst.in.",
                darshanTimings = "Timed darshan windows; closed midday and between puja sessions.",
                sevaDetails = "Archana, Neyvilakku, and Special Darshan via spst.in.",
                ticketBookingInfo = "Official Sree Padmanabhaswamy Temple portal (spst.in).",
                dressCode = "Strict: Men must wear Mundu/Dhoti (bare-chested); Women must wear Saree or Mundum Neriyathum (dhoti over churidar permitted).",
                contactInfo = "Verify helpline via spst.in.",
                officialWebsite = "https://spst.in",
                bookingUrl = "https://spst.in",
                accessibilityInfo = "Strict security; mobile phones and electronics are prohibited inside.",
                nearbyFacilities = "Cloakrooms at Nada entrances, Thiruvananthapuram Central station (~1 km)."
            ),
            wikimediaCommonsCategory = "Padmanabhaswamy Temple",
            wikipediaPageTitle = "Padmanabhaswamy_Temple",
            references = listOf(
                TempleReference("Sree Padmanabhaswamy Temple Official Portal", "Temple Administrative Committee", "https://spst.in"),
                TempleReference("Padmanabhaswamy Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Padmanabhaswamy_Temple")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.DIVYA_DESAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.DIVYA_DESAMS_108, TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("guruvayur_sri_krishna", "srirangam_ranganathaswamy", "madurai_meenakshi"),
            relatedStoryIds = listOf("story_vishnu_puranam", "story_alwar_charitra"),
            relatedSongIds = listOf("song_suprabhatam", "song_annamayya_1"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Kuthira Malika", "Attukal Bhagavathy Temple", "Kovalam"),
            searchKeywords = listOf("padmanabhaswamy", "trivandrum", "thiruvananthapuram", "kerala", "పద్మనాభస్వామి"),
            popularityRank = 10,
            isFeatured = true
        ),

        // 19. Guruvayur Sri Krishna Temple (Kerala)
        TempleRecord(
            templeId = "guruvayur_sri_krishna",
            name = "Guruvayur Sri Krishna Temple",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "గురువాయూర్ శ్రీ కృష్ణ ఆలయం",
                AppLanguage.ENGLISH to "Guruvayur Sri Krishna Temple",
                AppLanguage.HINDI to "गुरुवायुर श्री कृष्ण मंदिर",
                AppLanguage.TAMIL to "குருவாயூர் ஸ்ரீ கிருஷ்ணன் கோயில்",
                AppLanguage.KANNADA to "ಗುರುವಾಯೂರು ಶ್ರೀ ಕೃಷ್ಣ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "ഗുരുവായൂർ ശ്രീകൃഷ്ണ ക്ഷേത്രം"
            ),
            mainDeity = "Sri Guruvayurappan (Lord Krishna / Four-Armed Mahavishnu)",
            mainDeityTelugu = "శ్రీ గురువాయూరప్పన్ (బాలకృష్ణుడు)",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Ganapathi", "Sastha (Ayyappa)", "Edatharikathu Bhagavathy"),
            tradition = "Vaishnava (Kerala Tantric Tradition — 'Bhooloka Vaikuntham')",
            state = "Kerala",
            district = "Thrissur",
            city = "Guruvayur",
            country = "India",
            completeAddress = "East Nada, Guruvayur, Thrissur District, Kerala 680101, India",
            latitude = 10.5945,
            longitude = 76.0389,
            introduction = mapOf(
                AppLanguage.TELUGU to "కేరళలోని త్రిశ్శూర్ జిల్లాలో ఉన్న గురువాయూర్ ఆలయం 'దక్షిణ ద్వారక'గా ప్రసిద్ధి. మేల్పత్తూర్ నారాయణ భట్టతిరి రచించిన 'నారాయణీయం' ఈ ఆలయంలోనే ఉద్భవించింది.",
                AppLanguage.ENGLISH to "Celebrated as 'Dakshina Dwarka', Guruvayur Temple in Thrissur district is one of Kerala's most beloved Krishna shrines, deeply linked to the 16th-century Sanskrit masterpiece Narayaneeyam."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Referenced in 14th-century literature (Kokasandesam) and documented extensively from the 16th–17th centuries CE through Melpathur Narayana Bhattathiri, Poonthanam, and Zamorin patronage.",
                originSummaryTelugu = "14వ శతాబ్దపు సాహిత్యంలో ప్రస్తావించబడిన ఈ ఆలయం 16–17వ శతాబ్దాలలో మేల్పత్తూర్ నారాయణ భట్టతిరి మరియు జామోరిన్ రాజుల పోషణతో ప్రసిద్ధి పొందింది.",
                historicalEvidenceEnglish = "Earliest literary mention appears in the 14th-century 'Kokasandesam'. In 1586 CE, Melpathur Narayana Bhattathiri composed the 1,036-verse 'Narayaneeyam' here. Restorations occurred in 1638 CE under the Zamorin of Kozhikode; the historic 1931–1932 Guruvayur Satyagraha advanced temple-entry reform.",
                historicalEvidenceTelugu = "1586లో మేల్పత్తూర్ నారాయణ భట్టతిరి ఇక్కడే 'నారాయణీయం' రచించారు. 1638లో జామోరిన్ రాజులు పునరుద్ధరించారు.",
                traditionalBeliefsEnglish = "The four-armed Patalanjana stone Vishnu idol is lovingly worshipped as Bala Krishna (Unnikrishnan).",
                traditionalBeliefsTelugu = "పాతాళాంజన శిలా విగ్రహాన్ని భక్తులు బాలకృష్ణునిగా (ఉన్నికృష్ణన్) పూజిస్తారు.",
                sthalaPuranamEnglish = "According to Guruvayur Mahatmyam, Guru (Brihaspati) and Vayu (Wind God) rescued Lord Krishna's idol from submerging Dwarka and installed it at Rudratheertham—giving the name 'Guru-Vayu-Oor'.",
                sthalaPuranamTelugu = "ద్వారక మునిగిపోతున్న సమయంలో బృహస్పతి (గురువు) మరియు వాయుదేవుడు ఈ విగ్రహాన్ని ప్రతిష్ఠించారు కనుక గురువాయూర్ అని పేరు వచ్చిందని స్థలపురాణం.",
                documentedDynasties = listOf("Zamorins of Kozhikode", "Guruvayur Devaswom Statutory Board"),
                historicalMilestones = listOf(
                    "14th c. CE: Referenced in Kokasandesam.",
                    "1586 CE: Completion of Narayaneeyam by Melpathur Bhattathiri.",
                    "1638 CE: Reconstruction of Nalambalam and Vilakkumatam.",
                    "1971 CE: Establishment of Guruvayur Devaswom statutory trust."
                ),
                culturalSignificanceEnglish = "Center of Krishnattam dance-drama and the Chembai Sangeetholsavam Carnatic music festival.",
                culturalSignificanceTelugu = "కృష్ణాట్టం నృత్యనాటకం మరియు చెంబై సంగీతోత్సవం వంటి కళలకు నిలయం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Revered as Dakshina Dwarka; famed for Annaprashanam (Choroonu) and Tulabharam offerings.",
                AppLanguage.TELUGU to "దక్షిణ ద్వారకగా ప్రసిద్ధి; తులాభారం మరియు అన్నప్రాశన (చోరూణు) వేడుకలకు ప్రముఖ క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Traditional Kerala Nalambalam Architecture",
                gopuramDetails = "East and West Nada entrances with a gilded 33.5-meter Dhwajasthambham.",
                mandapams = "Copper-roofed Nalambalam, Vilakkumatam lamp gallery, and Koothambalam.",
                garbhagriha = "Square two-tiered Sreekovil adorned with Kerala mural paintings.",
                sculptures = "Traditional Kerala murals depicting Krishna Leela and intricate wood carvings.",
                inscriptions = "Historical Vatteluttu and Malayalam records.",
                uniqueFeatures = "Golden Dhwajasthambham, Rudratheertham tank, and brass Deepasthambham."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Guruvayur Ekadasi", "10-day Annual Utsavam (Kumbham)", "Ashtami Rohini (Janmashtami)", "Vishu"),
                brahmotsavamInfo = "Ten-day Utsavam begins with Aanayottam and concludes with Arattu.",
                dailyPujaOverview = "Pre-dawn Nirmalyam Darshan through Usha, Pantheeradi, Ucha, and Athazha Pujas.",
                aartiInfo = "Evening Deeparadhana illuminating thousands of brass lamps.",
                traditionalRituals = "Tulabharam, Choroonu, and Narayaneeyam recitation.",
                festivalHistoryNote = "Guruvayur Ekadasi commemorates the completion day of Melpathur's Narayaneeyam."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Opens early morning and evening with midday closure; verify live schedule on guruvayurdevaswom.in.",
                darshanTimings = "General Queue and Virtual Queue / Special Darshan slots.",
                sevaDetails = "Tulabharam, Choroonu, Neyvilakku, and Udayasthamana Puja.",
                ticketBookingInfo = "Official Guruvayur Devaswom portal (guruvayurdevaswom.in).",
                dressCode = "Strict: Men wear Mundu/Dhoti (bare-chested); Women wear Saree/Set Mundu/Salwar Kameez. Entry restricted to Hindus per custom.",
                contactInfo = "Verify helpline via guruvayurdevaswom.in.",
                officialWebsite = "https://guruvayurdevaswom.in",
                bookingUrl = "https://guruvayurdevaswom.in",
                accessibilityInfo = "Separate queues for elderly and differently-abled devotees; wheelchairs available.",
                nearbyFacilities = "Devaswom Annadanam, Guruvayur railway station (~500 m)."
            ),
            wikimediaCommonsCategory = "Guruvayur Temple",
            wikipediaPageTitle = "Guruvayur_Temple",
            references = listOf(
                TempleReference("Guruvayur Devaswom Official Website", "Guruvayur Devaswom Board", "https://guruvayurdevaswom.in"),
                TempleReference("Guruvayur Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Guruvayur_Temple")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("thiruvananthapuram_padmanabhaswamy", "udupi_sri_krishna", "dwarka_dwarkadhish"),
            relatedStoryIds = listOf("story_krishna_leelalu", "story_bhagavatam"),
            relatedSongIds = listOf("song_krishna_bhajan"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Mammiyoor Shiva Temple", "Punnathur Kotta"),
            searchKeywords = listOf("guruvayur", "guruvayurappan", "krishna", "kerala", "గురువాయూర్"),
            popularityRank = 13
        )
    )
}
