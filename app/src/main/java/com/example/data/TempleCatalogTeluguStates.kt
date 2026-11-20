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
 * Verified Andhra Pradesh & Telangana Temple Catalog (10 temples).
 * Strictly separates documented epigraphic/historical evidence from living religious beliefs
 * and Sthala Puranam traditions.
 */
object TempleCatalogTeluguStates {

    val temples: List<TempleRecord> = listOf(
        // 1. Tirumala Venkateswara (Andhra Pradesh)
        TempleRecord(
            templeId = "tirumala_venkateswara",
            name = "Sri Venkateswara Swamy Temple, Tirumala",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ వేంకటేశ్వర స్వామి ఆలయం, తిరుమల",
                AppLanguage.ENGLISH to "Sri Venkateswara Swamy Temple, Tirumala",
                AppLanguage.HINDI to "श्री वेंकटेश्वर स्वामी मंदिर, तिरुमला",
                AppLanguage.TAMIL to "திருமலை வெங்கடேசுவரர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ವೆಂಕಟೇಶ್ವರ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ತಿರುಮಲ",
                AppLanguage.MALAYALAM to "തിരുമല വെങ്കിടേശ്വര ക്ഷേത്രം"
            ),
            mainDeity = "Sri Venkateswara (Lord Vishnu)",
            mainDeityTelugu = "శ్రీ వేంకటేశ్వర స్వామి (మహావిష్ణువు)",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Sri Varaha Swamy", "Sri Yoga Narasimha", "Sri Ramanujacharya", "Garuda"),
            tradition = "Sri Vaishnava / Vaikhanasa Agama",
            state = "Andhra Pradesh",
            district = "Tirupati",
            city = "Tirumala",
            country = "India",
            completeAddress = "S Mada Street, Tirumala, Tirupati, Andhra Pradesh 517504, India",
            latitude = 13.6833,
            longitude = 79.3472,
            introduction = mapOf(
                AppLanguage.TELUGU to "శేషాచలం ఏడుకొండలపై వెలసిన శ్రీ వేంకటేశ్వర స్వామి ఆలయం దక్షిణ భారతదేశంలోని అత్యంత ప్రసిద్ధ వైష్ణవ పుణ్యక్షేత్రాలలో ఒకటి.",
                AppLanguage.ENGLISH to "Situated atop the Seshachalam hills (Saptagiri) in Tirupati district, the Sri Venkateswara Swamy Temple is one of the most visited Vaishnava pilgrimage centers in the world."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Epigraphic inscriptions at Tirumala and Tiruchanur document continuous patronage from at least the 9th–10th century CE, with major architectural expansions under the Cholas, Pandyas, and Vijayanagara emperors.",
                originSummaryTelugu = "తిరుమల మరియు తిరుచానూరులోని శిలాశాసనాలు క్రీ.శ. 9–10వ శతాబ్దాల నుండే నిరంతర రాజాదరణను ధృవీకరిస్తున్నాయి. చోళ, పాండ్య, విజయనగర రాజులు ఈ ఆలయాన్ని విస్తరించారు.",
                historicalEvidenceEnglish = "Over 1,100 stone inscriptions in Tamil, Telugu, and Kannada (published in the TTD Epigraphical Series) record endowments by Pallava, Chola, Pandya, Yadavaraya, and Vijayanagara rulers. Emperor Sri Krishnadevaraya visited seven times between 1513 and 1521 CE and commissioned donor statues of himself and his queens.",
                historicalEvidenceTelugu = "ఆలయ గోడలపై ఉన్న 1,100కు పైగా తమిళ, తెలుగు, కన్నడ శిలాశాసనాలు పల్లవ, చోళ, పాండ్య, విజయనగర రాజుల దానాలను నమోదు చేశాయి. శ్రీకృష్ణదేవరాయలు 1513–1521 మధ్య ఏడుసార్లు దర్శించారు.",
                traditionalBeliefsEnglish = "Devotees revere Sri Venkateswara as Kaliyuga Pratyaksha Daivam—the living manifestation of Lord Vishnu who sustains humanity during the Kali Yuga. Daily worship strictly follows the Vaikhanasa Agama.",
                traditionalBeliefsTelugu = "భక్తులు శ్రీ వేంకటేశ్వరుని కలియుగ ప్రత్యక్ష దైవంగా పూజిస్తారు. నిత్యారాధన వైఖానస ఆగమ సంప్రదాయం ప్రకారం జరుగుతుంది.",
                sthalaPuranamEnglish = "According to the Venkatachala Mahatmyam (drawing from Varaha and Bhavishyottara Puranas), Lord Vishnu descended to Venkatadri in search of Goddess Lakshmi and married Goddess Padmavati, promising to reside on the Seven Hills to bless devotees.",
                sthalaPuranamTelugu = "వేంకటాచల మహాత్మ్యం ప్రకారం, శ్రీ మహావిష్ణువు వేంకటాద్రిపై అవతరించి పద్మావతీ దేవిని వివాహమాడి భక్తులను అనుగ్రహించేందుకు ఏడుకొండలపై స్థిరపడ్డారు.",
                documentedDynasties = listOf("Pallavas", "Cholas", "Pandyas", "Yadavarayas", "Vijayanagara Empire (Sangama, Saluva, Tuluva)"),
                historicalMilestones = listOf(
                    "9th–10th c. CE: Earliest extant inscriptions (including Pallava queen Samavai's endowments).",
                    "12th c. CE: Sri Ramanujacharya organized temple rituals and Vaishnava administration.",
                    "15th c. CE: Tallapaka Annamacharya composed thousands of Telugu Sankirtanas dedicated to Venkateswara.",
                    "1513–1521 CE: Gold plating and endowments by Vijayanagara Emperor Sri Krishnadevaraya.",
                    "1933 CE: Establishment of Tirumala Tirupati Devasthanams (TTD) statutory trust."
                ),
                culturalSignificanceEnglish = "A cornerstone of Telugu and Carnatic devotional literature through Tallapaka Annamacharya's sankirtanas and Alwar Divya Prabandham hymns.",
                culturalSignificanceTelugu = "తాళ్ళపాక అన్నమాచార్యుల సంకీర్తనలు మరియు ఆళ్వార్ల దివ్య ప్రబంధాల ద్వారా తెలుగు, దక్షిణ భారత భక్తి సంస్కృతికి మూలస్తంభం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Revered as one of the 108 Divya Desams (Thiruvengadam) praised by the Alwars and celebrated as Bhooloka Vaikuntham.",
                AppLanguage.TELUGU to "108 దివ్య దేశాలలో ఒకటిగా ఆళ్వార్లు కీర్తించిన భూలోక వైకుంఠంగా ప్రసిద్ధి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Dravidian / Vijayanagara Temple Architecture",
                gopuramDetails = "Five-tiered Mahadwaram (Padikavali Gopuram) leading into three concentric prakarams.",
                mandapams = "Pratima Mandapam (Krishnadevaraya bronzes), Ranganayakula Mandapam, and Tirumalaraya Mandapam.",
                garbhagriha = "Ananda Nilayam sanctum topped by a three-tiered gold-gilded Vimana.",
                sculptures = "Bronze donor statues, Vijayanagara granite pillars, and Vaishnava relief panels.",
                inscriptions = "Over 1,100 historical inscriptions in Telugu, Tamil, and Kannada.",
                uniqueFeatures = "Golden Dhwajasthambham, Swami Pushkarini tank, and Seshachalam forest hill setting."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Srivari Salakatla Brahmotsavam", "Vaikuntha Ekadasi", "Rathasapthami", "Teppotsavam", "Pavitrotsavam"),
                brahmotsavamInfo = "Nine-day annual Brahmotsavam in Ashwayuja (Sep–Oct), featuring Garuda Seva and golden chariot processions.",
                dailyPujaOverview = "Vaikhanasa Agama worship beginning with Suprabhatam, Thomala Seva, Archana, and concluding with Ekanta Seva.",
                aartiInfo = "Morning, midday, and night Harati and Naivedyam offerings.",
                traditionalRituals = "Hair tonsuring (Mundan) at Kalyanakatta and holy dip in Swami Pushkarini.",
                festivalHistoryNote = "Inscriptions from the 10th century onward document royal sponsorship of Brahmotsavam."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily from early morning Suprabhatam through late night Ekanta Seva; exact hours vary on festival days.",
                darshanTimings = "Sarva Darshan (free), Slotted Sarva Darshan (SSD), and Special Entry Darshan operate in scheduled slots.",
                sevaDetails = "Arjita Sevas allotted via TTD's official online quota / lucky-dip portal.",
                ticketBookingInfo = "Book strictly through official TTD portal (ttdevasthanams.ap.gov.in). Avoid unofficial intermediaries.",
                dressCode = "Traditional Indian attire mandatory for Special Entry Darshan and Arjita Sevas.",
                contactInfo = "TTD 24x7 Call Centre: 155257 (India) — verify current numbers on tirumala.org.",
                officialWebsite = "https://www.tirumala.org",
                bookingUrl = "https://ttdevasthanams.ap.gov.in",
                accessibilityInfo = "Battery carts, wheelchairs, and dedicated queues for senior citizens and differently-abled devotees.",
                nearbyFacilities = "TTD free Annaprasadam complex, Pilgrim Amenities Complexes (PACs), RTC buses from Tirupati."
            ),
            wikimediaCommonsCategory = "Venkateswara Temple, Tirumala",
            wikipediaPageTitle = "Venkateswara_Temple,_Tirumala",
            references = listOf(
                TempleReference("Tirumala Tirupati Devasthanams Official Portal", "TTD Government Trust", "https://www.tirumala.org"),
                TempleReference("TTD Epigraphical Series", "Tirumala Tirupati Devasthanams", "https://ebooks.tirumala.org"),
                TempleReference("Venkateswara Temple, Tirumala", "Wikipedia", "https://en.wikipedia.org/wiki/Venkateswara_Temple,_Tirumala")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.DIVYA_DESAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.DIVYA_DESAMS_108, TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("srikalahasti_temple", "simhachalam_narasimha", "srirangam_ranganathaswamy"),
            relatedStoryIds = listOf("story_venkateswara", "story_vishnu_puranam", "story_alwar_charitra"),
            relatedSongIds = listOf("song_annamayya_1", "song_annamayya_2", "song_suprabhatam"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Padmavathi Ammavari Temple, Tiruchanur", "Kapila Theertham", "Srivari Mettu"),
            searchKeywords = listOf("tirupati", "tirumala", "balaji", "venkateswara", "srinivasa", "ttd", "తిరుపతి", "తిరుమల"),
            popularityRank = 1,
            isFeatured = true
        ),

        // 2. Srisailam Mallikarjuna & Bhramaramba (Andhra Pradesh)
        TempleRecord(
            templeId = "srisailam_mallikarjuna",
            name = "Sri Bhramaramba Mallikarjuna Swamy Temple, Srisailam",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ భ్రమరాంబ మల్లికార్జున స్వామి ఆలయం, శ్రీశైలం",
                AppLanguage.ENGLISH to "Sri Bhramaramba Mallikarjuna Swamy Temple, Srisailam",
                AppLanguage.HINDI to "श्री मल्लिकार्जुन ज्योतिर्लिंग मंदिर, श्रीशैलम",
                AppLanguage.TAMIL to "ஸ்ரீசைலம் மல்லிகார்ஜுனர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಮಲ್ಲಿಕಾರ್ಜುನ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ಶ್ರೀಶೈಲಂ",
                AppLanguage.MALAYALAM to "ശ്രീശൈലം മല്ലികാർജുന ക്ഷേത്രം"
            ),
            mainDeity = "Sri Mallikarjuna Swamy (Lord Shiva) & Goddess Bhramaramba Devi",
            mainDeityTelugu = "శ్రీ మల్లికార్జున స్వామి & భ్రమరాంబికా దేవి",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Bhramaramba Devi", "Sakshi Ganapathi", "Veerabhadra"),
            tradition = "Shaiva & Shakta (Jyotirlinga + Maha Shakti Peetha)",
            state = "Andhra Pradesh",
            district = "Nandyal",
            city = "Srisailam",
            country = "India",
            completeAddress = "Srisailam, Nandyal District, Andhra Pradesh 518101, India",
            latitude = 16.0744,
            longitude = 78.8685,
            introduction = mapOf(
                AppLanguage.TELUGU to "నల్లమల అడవుల్లో కృష్ణానది ఒడ్డున ఉన్న శ్రీశైలం — ద్వాదశ జ్యోతిర్లింగాలలో ఒకటి మరియు అష్టాదశ మహా శక్తి పీఠాలలో ఒకటిగా ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Nestled in the Nallamala hills along the Krishna River, Srisailam is uniquely revered as both one of the twelve Jyotirlingas and one of the eighteen Maha Shakti Peethas."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Inscriptions from the Satavahana, Kakatiya, Reddy, and Vijayanagara eras confirm Srisailam's prominence as a sacred hill shrine for nearly two millennia.",
                originSummaryTelugu = "శాతవాహన, కాకతీయ, రెడ్డి మరియు విజయనగర శాసనాలు దాదాపు రెండు వేల సంవత్సరాలుగా శ్రీశైలం ప్రాముఖ్యతను ధృవీకరిస్తున్నాయి.",
                historicalEvidenceEnglish = "Satavahana king Vasishthiputra Pulamavi's Nasik inscription (2nd c. CE) references 'Siritana' (Sriparvata). Major structural expansions include Prolaya Vema Reddy's Patala Ganga steps (14th c.), Harihara II's Mukhamandapa (1405 CE), Vijayanagara carved Prakara walls, and Chhatrapati Shivaji Maharaj's 1677 CE northern gopuram.",
                historicalEvidenceTelugu = "క్రీ.శ. 2వ శతాబ్దపు శాతవాహన శాసనంలో శ్రీపర్వతం ప్రస్తావన ఉంది. రెడ్డి రాజులు పాతాళగంగ మెట్లు, హరిహర రాయలు (1405) ముఖమండపం, ఛత్రపతి శివాజీ (1677) ఉత్తర గోపురాన్ని నిర్మించారు.",
                traditionalBeliefsEnglish = "Revered simultaneously as the second Jyotirlinga (Mallikarjuna) and a Maha Shakti Peetha (Bhramaramba Devi).",
                traditionalBeliefsTelugu = "మల్లికార్జునుడు జ్యోతిర్లింగం, భ్రమరాంబ అమ్మవారు అష్టాదశ మహా శక్తి పీఠం కావడం శ్రీశైలం విశిష్టత.",
                sthalaPuranamEnglish = "According to the Shiva Purana, Lord Shiva and Parvati manifested as Mallikarjuna on Krauncha Mountain to console Kartikeya; Shakta tradition narrates Goddess Bhramaramba's manifestation as a celestial bee to slay Arunasura.",
                sthalaPuranamTelugu = "శివపురాణం ప్రకారం, కుమారస్వామిని ఓదార్చేందుకు శివపార్వతులు క్రౌంచ పర్వతంపై మల్లికార్జునునిగా వెలిశారు; అరుణాసురుని సంహారానికి అమ్మవారు భ్రమరాంబగా అవతరించారు.",
                documentedDynasties = listOf("Satavahanas", "Kakatiyas", "Reddy Kingdom", "Vijayanagara Empire", "Maratha Patronage (Chhatrapati Shivaji)"),
                historicalMilestones = listOf(
                    "2nd c. CE: Mention of Sriparvata in Satavahana Nasik inscription.",
                    "14th c. CE: Prolaya Vema Reddy constructs Patala Ganga stone stairways.",
                    "1405 CE: Vijayanagara Emperor Harihara II constructs the Mukhamandapa.",
                    "1677 CE: Visit and northern gopuram built by Chhatrapati Shivaji."
                ),
                culturalSignificanceEnglish = "Celebrated in Adi Shankaracharya's Sivananda Lahari, Palkuriki Somanatha's Telugu Shaiva literature, and Akkamahadevi's Kannada Vachanas.",
                culturalSignificanceTelugu = "ఆది శంకరాచార్యుల శివానంద లహరి, పాల్కురికి సోమనాథుని కావ్యాలు మరియు అక్కమహాదేవి వచనాలలో కీర్తించబడింది."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the only shrines in India recognized simultaneously as a Jyotirlinga and an Ashtadasha Maha Shakti Peetha.",
                AppLanguage.TELUGU to "జ్యోతిర్లింగం మరియు మహా శక్తి పీఠం రెండూ ఒకే క్షేత్రంలో వెలసిన అరుదైన పుణ్యక్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Dravidian & Vijayanagara Fortified Temple Architecture",
                gopuramDetails = "Four gateway gopurams, including the northern Shivaji Gopuram.",
                mandapams = "Mukhamandapa (1405 CE), Veera Shiromandapam, and Nandi Mandapam.",
                garbhagriha = "Swayambhu Mallikarjuna Lingam sanctum and separate elevated Bhramaramba shrine.",
                sculptures = "Iconic carved outer Prakara wall with 3,000+ narrative stone reliefs of epics and Shaiva themes.",
                inscriptions = "Telugu, Sanskrit, and Kannada inscriptions of Kakatiya, Reddy, and Vijayanagara rulers.",
                uniqueFeatures = "Fort-like narrative stone enclosure wall and sacred Patala Ganga gorge."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri Brahmotsavam", "Ugadi Mahotsavam", "Dasara Navaratri", "Karthika Masam"),
                brahmotsavamInfo = "11-day Maha Shivaratri Brahmotsavam featuring Lingodbhava Kala Rudrabhishekam and Pagalankarana.",
                dailyPujaOverview = "Suprabhatam, Abhishekam, Archana, Kumkumarchana, and evening Alankarana.",
                aartiInfo = "Daily Pradosha Kala and Ekanta Seva aartis.",
                traditionalRituals = "Scheduled Sparsha Darshan, Rudrabhishekam, and Kumkumarchana.",
                festivalHistoryNote = "Historical inscriptions attest to Maha Shivaratri fairs for centuries."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Opens early morning and closes after Ekanta Seva; check official portal for daily slot schedules.",
                darshanTimings = "Dharma Darshan, Seeghra Darshan, and online-booked Sparsha Darshan slots.",
                sevaDetails = "Rudrabhishekam, Kalyanotsavam, and Kumkumarchana via Srisailam Devasthanam.",
                ticketBookingInfo = "Book online via srisailadevasthanam.org or official AP Endowments portal.",
                dressCode = "Traditional attire required for Sparsha Darshan and Arjita Sevas.",
                contactInfo = "Verify toll-free helpline on srisailadevasthanam.org.",
                officialWebsite = "https://www.srisailadevasthanam.org",
                bookingUrl = "https://www.srisailadevasthanam.org",
                accessibilityInfo = "Battery vehicles and ramps near main queues; forest ghat road has night traffic hours.",
                nearbyFacilities = "Devasthanam cottages, Annadanam hall, Patala Ganga ropeway, Srisailam Dam."
            ),
            wikimediaCommonsCategory = "Mallikarjuna Temple, Srisailam",
            wikipediaPageTitle = "Mallikarjuna_Temple,_Srisailam",
            references = listOf(
                TempleReference("Srisailam Devasthanam Official Website", "AP Endowments Department", "https://www.srisailadevasthanam.org"),
                TempleReference("Mallikarjuna Temple, Srisailam", "Wikipedia", "https://en.wikipedia.org/wiki/Mallikarjuna_Temple,_Srisailam")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.DEVI, TempleCategory.JYOTIRLINGA, TempleCategory.SHAKTI_PEETHA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.JYOTIRLINGAS_12, TempleCollectionType.SHAKTI_PEETHAS_18, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.DEVI_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("amaravati_amaralingeswara", "srikalahasti_temple", "vemulawada_rajarajeswara"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_devi_vishnu_sai"),
            relatedSongIds = listOf("song_shiva_stotra", "song_devi_stotra"),
            relatedMantraIds = listOf("mantra_shiva", "mantra_mrityunjaya"),
            nearbyDestinations = listOf("Sakshi Ganapathi Temple", "Patala Ganga", "Akkamahadevi Caves"),
            searchKeywords = listOf("srisailam", "mallikarjuna", "bhramaramba", "jyotirlinga", "shakti peetha", "శ్రీశైలం"),
            popularityRank = 2,
            isFeatured = true
        ),

        // 3. Kanaka Durga Temple, Vijayawada (Andhra Pradesh)
        TempleRecord(
            templeId = "vijayawada_kanaka_durga",
            name = "Sri Kanaka Durga Temple, Indrakeeladri",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ కనకదుర్గమ్మ ఆలయం, ఇంద్రకీలాద్రి (విజయవాడ)",
                AppLanguage.ENGLISH to "Sri Kanaka Durga Temple, Indrakeeladri (Vijayawada)",
                AppLanguage.HINDI to "श्री कनक दुर्गा मंदिर, विजयवाड़ा",
                AppLanguage.TAMIL to "கனக துர்கா கோயில், விஜயவாடா",
                AppLanguage.KANNADA to "ಶ್ರೀ ಕನಕ ದುರ್ಗಾ ದೇವಸ್ಥಾನ, ವಿಜಯವಾಡ",
                AppLanguage.MALAYALAM to "കനകദുർഗ്ഗ ക്ഷേത്രം, വിജയവാഡ"
            ),
            mainDeity = "Goddess Kanaka Durga (Mahishasuramardini)",
            mainDeityTelugu = "శ్రీ కనకదుర్గమ్మ (మహిషాసురమర్దిని)",
            mainDeityKey = "devi",
            otherDeities = listOf("Sri Malleswara Swamy", "Sri Subramanya Swamy", "Sri Nataraja"),
            tradition = "Shakta & Shaiva",
            state = "Andhra Pradesh",
            district = "NTR District",
            city = "Vijayawada",
            country = "India",
            completeAddress = "Indrakeeladri Hill, Arjun Street, Mallikarjunapeta, Vijayawada, Andhra Pradesh 520001, India",
            latitude = 16.5156,
            longitude = 80.6061,
            introduction = mapOf(
                AppLanguage.TELUGU to "విజయవాడలోని కృష్ణానది ఒడ్డున ఇంద్రకీలాద్రి పర్వతంపై వెలసిన స్వయంభువు శ్రీ కనకదుర్గమ్మ ఆలయం ఆంధ్రప్రదేశ్‌లో ప్రముఖ శక్తి క్షేత్రం.",
                AppLanguage.ENGLISH to "Perched atop Indrakeeladri hill overlooking the Krishna River in Vijayawada, the Kanaka Durga Temple is one of Andhra Pradesh's most revered Shakti shrines."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Inscriptions from the Eastern Chalukya, Kakatiya, and Vijayanagara eras document continuous worship of Goddess Durga and Malleswara Swamy on Indrakeeladri hill.",
                originSummaryTelugu = "తూర్పు చాళుక్య, కాకతీయ మరియు విజయనగర శాసనాలు ఇంద్రకీలాద్రిపై కనకదుర్గమ్మ మరియు మల్లేశ్వర స్వామి ఆరాధనను ధృవీకరిస్తున్నాయి.",
                historicalEvidenceEnglish = "Inscriptions from the 9th–10th centuries CE (including Eastern Chalukya ruler Yudhamalla's pillar inscription in Vijayawada) attest to the antiquity of the Indrakeeladri shrines. Modern queue complexes and the gold-plated Vimana were developed under the Andhra Pradesh Endowments Department.",
                historicalEvidenceTelugu = "క్రీ.శ. 9–10వ శతాబ్దాల తూర్పు చాళుక్యుల శాసనాలు ఇంద్రకీలాద్రి క్షేత్ర ప్రాచీనతను తెలుపుతున్నాయి.",
                traditionalBeliefsEnglish = "Devotees revere Goddess Kanaka Durga as a Swayambhu icon of Mahishasuramardini radiating golden effulgence.",
                traditionalBeliefsTelugu = "కనకదుర్గమ్మ స్వయంభువుగా మహిషాసురమర్దిని రూపంలో వెలసి భక్తులను రక్షిస్తుందని విశ్వాసం.",
                sthalaPuranamEnglish = "Regional Puranic tradition states that devotee Keela became Indrakeeladri hill so Goddess Durga could reside upon him after slaying Mahishasura; the hill is also associated with Arjuna's penance for the Pashupatastra.",
                sthalaPuranamTelugu = "కీలుడు అనే భక్తుని తపస్సుకు మెచ్చి అమ్మవారు ఇంద్రకీలాద్రిపై వెలిశారని, అర్జునుడు ఇక్కడే పాశుపతాస్త్రం పొందాడని స్థలపురాణం.",
                documentedDynasties = listOf("Eastern Chalukyas", "Kakatiyas", "Vijayanagara Empire"),
                historicalMilestones = listOf(
                    "9th–10th c. CE: Eastern Chalukya inscriptions document Vijayawada's hill shrines.",
                    "16th c. CE: Vijayanagara patronage and endowments.",
                    "Modern Era: Gold-plated Vimana and ghat road infrastructure."
                ),
                culturalSignificanceEnglish = "Centerpiece of Andhra Pradesh's Dasara Sharan Navaratri celebrations and the Krishna River Teppotsavam.",
                culturalSignificanceTelugu = "ఆంధ్రప్రదేశ్ శరన్నవరాత్రి ఉత్సవాలు మరియు కృష్ణానది తెప్పోత్సవాలకు ప్రధాన కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Major Shakti center where Adi Shankaracharya is traditionally believed to have installed the Sri Chakra.",
                AppLanguage.TELUGU to "ఆది శంకరాచార్యులు శ్రీచక్రాన్ని ప్రతిష్ఠించిన పవిత్ర శక్తి క్షేత్రంగా ప్రసిద్ధి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Dravidian Hill Temple Architecture",
                gopuramDetails = "Multi-tiered Rajagopuram welcoming pilgrims from the ghat road and stairway.",
                mandapams = "Maha Mandapam, Mukha Mandapam, and Malleswara Swamy shrine enclosure.",
                garbhagriha = "Gold-plated Vimana above the Swayambhu eight-armed Mahishasuramardini sanctum.",
                sculptures = "Traditional Devi iconography, dwarapalakas, and Adi Shankaracharya shrine.",
                inscriptions = "Historical Telugu and Sanskrit inscriptions preserved in the Vijayawada region.",
                uniqueFeatures = "Panoramic hilltop view overlooking Prakasam Barrage and the Krishna River."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Dasara Sharan Navaratri", "Teppotsavam", "Bhavani Deeksha", "Shakambari Utsavam"),
                brahmotsavamInfo = "During the 10-day Dasara Navaratri, the Goddess is adorned in a distinct Alankaram each day.",
                dailyPujaOverview = "Suprabhatam, Khadgamala Archana, Chandi Homam, Kumkumarchana, and Panchaharati.",
                aartiInfo = "Morning and evening Panchaharati and Pallaki Seva.",
                traditionalRituals = "Bhavani Deeksha (41-day red-robe vow) concluding with Irumudi offering.",
                festivalHistoryNote = "Dasara and Bhavani Deeksha draw hundreds of thousands of pilgrims annually."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning to night; extended hours during Dasara Navaratri.",
                darshanTimings = "Free darshan and paid Seeghra/Antaralaya queues.",
                sevaDetails = "Kumkumarchana, Chandi Homam, and Sri Chakra Navavarana Archana.",
                ticketBookingInfo = "Official Kanaka Durga Devasthanam portal (kanakadurgamma.org).",
                dressCode = "Modest traditional Indian attire recommended; mandatory for Arjita Sevas.",
                contactInfo = "Verify helpline on kanakadurgamma.org.",
                officialWebsite = "https://kanakadurgamma.org",
                bookingUrl = "https://kanakadurgamma.org",
                accessibilityInfo = "Ghat road shuttle buses and lift access available from Indrakeeladri foothills.",
                nearbyFacilities = "Free Annadanam, Krishna River ghats, Vijayawada Junction railway station (~2 km)."
            ),
            wikimediaCommonsCategory = "Kanaka Durga Temple",
            wikipediaPageTitle = "Kanaka_Durga_Temple",
            references = listOf(
                TempleReference("Sri Durga Malleswara Swamy Varla Devasthanam", "AP Endowments Department", "https://kanakadurgamma.org"),
                TempleReference("Kanaka Durga Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Kanaka_Durga_Temple")
            ),
            categories = listOf(TempleCategory.DEVI, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.DEVI_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("amaravati_amaralingeswara", "srisailam_mallikarjuna", "draksharamam_bhimeswara"),
            relatedStoryIds = listOf("story_devi_vishnu_sai", "story_lakshmi_kathalu"),
            relatedSongIds = listOf("song_devi_stotra"),
            relatedMantraIds = listOf("mantra_gayatri"),
            nearbyDestinations = listOf("Prakasam Barrage", "Undavalli Caves", "Mangalagiri Panakala Narasimha"),
            searchKeywords = listOf("vijayawada", "kanaka durga", "durgamma", "indrakeeladri", "విజయవాడ", "కనకదుర్గ"),
            popularityRank = 5,
            isFeatured = true
        ),

        // 4. Simhachalam Narasimha (Andhra Pradesh)
        TempleRecord(
            templeId = "simhachalam_narasimha",
            name = "Sri Varaha Lakshmi Narasimha Swamy Temple, Simhachalam",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ వరాహ లక్ష్మీ నరసింహ స్వామి ఆలయం, సింహాచలం",
                AppLanguage.ENGLISH to "Sri Varaha Lakshmi Narasimha Swamy Temple, Simhachalam",
                AppLanguage.HINDI to "श्री वराह लक्ष्मी नरसिंह मंदिर, सिंहाचलम",
                AppLanguage.TAMIL to "சிம்மாசலம் நரசிம்மர் கோயில்",
                AppLanguage.KANNADA to "ಸಿಂಹಾಚಲಂ ನರಸಿಂಹ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "സിംഹാചലം നരസിംഹ ക്ഷേത്രം"
            ),
            mainDeity = "Sri Varaha Lakshmi Narasimha Swamy",
            mainDeityTelugu = "శ్రీ వరాహ లక్ష్మీ నరసింహ స్వామి",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Goddess Lakshmi", "Andal", "Alwars"),
            tradition = "Sri Vaishnava",
            state = "Andhra Pradesh",
            district = "Visakhapatnam",
            city = "Simhachalam (Visakhapatnam)",
            country = "India",
            completeAddress = "Simhachalam Hill, Visakhapatnam, Andhra Pradesh 530028, India",
            latitude = 17.7664,
            longitude = 83.2505,
            introduction = mapOf(
                AppLanguage.TELUGU to "విశాఖపట్నం సమీపంలోని సింహాద్రి కొండపై వెలసిన ఈ ఆలయం వరాహ మరియు నరసింహ అవతారాల సంగమ రూపంతో పాటు కళింగ-చాళుక్య శిల్పకళకు ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Situated on Simhadri Hill near Visakhapatnam, Simhachalam is renowned for its combined Varaha-Narasimha deity covered in sandalwood paste year-round except on Akshaya Tritiya."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Over 500 inscriptions beginning in the late 11th century CE document patronage by the Cholas, Eastern Gangas of Kalinga, and Vijayanagara kings.",
                originSummaryTelugu = "11వ శతాబ్దం చివరి నుండి ఉన్న 500కు పైగా శాసనాలు చోళులు, కళింగ తూర్పు గంగులు మరియు విజయనగర రాజుల పోషణను తెలియజేస్తున్నాయి.",
                historicalEvidenceEnglish = "Earliest dated inscription is from 1087–1098 CE under Kulottunga Chola I. The richly sculpted black-stone Natya Mandapa and chariot-style shrine were rebuilt in the 13th century CE by Eastern Ganga king Narasimhadeva I. Emperor Sri Krishnadevaraya visited in 1516 CE and erected a victory pillar.",
                historicalEvidenceTelugu = "తొలి శాసనం క్రీ.శ. 1087–1098 నాటి కులోత్తుంగ చోళుని కాలానిది. 13వ శతాబ్దంలో కళింగ రాజు మొదటి నరసింహదేవుడు ప్రస్తుత ఆలయాన్ని పునర్నిర్మించాడు. 1516లో శ్రీకృష్ణదేవరాయలు దర్శించారు.",
                traditionalBeliefsEnglish = "The deity remains covered in sandalwood paste (Chandanam) all year, revealing its true form (Nijaroopa Darshan) only on Akshaya Tritiya (Chandanotsavam).",
                traditionalBeliefsTelugu = "స్వామివారు ఏడాది పొడవునా చందనంతో కప్పబడి ఉండి, అక్షయ తృతీయ (చందనోత్సవం) రోజు మాత్రమే నిజరూప దర్శనం ఇస్తారు.",
                sthalaPuranamEnglish = "According to Sthala Puranam, Prahlada consecrated the shrine after Lord Vishnu rescued him from Hiranyakashipu and manifested in the combined Varaha-Narasimha form.",
                sthalaPuranamTelugu = "భక్త ప్రహ్లాదుని రక్షించిన పిదప, ఆయన కోరిక మేరకు స్వామి వరాహ-నరసింహ రూపంలో సింహాద్రిపై వెలిశారని స్థలపురాణం.",
                documentedDynasties = listOf("Cholas", "Eastern Gangas (Kalinga)", "Reddy Kings", "Vijayanagara Empire", "Pusapati Gajapatis"),
                historicalMilestones = listOf(
                    "1087–1098 CE: Earliest known inscription of Kulottunga Chola I.",
                    "13th c. CE: Eastern Ganga king Narasimhadeva I builds the black-granite Kalyana Mandapa.",
                    "1516 CE: Visit and royal endowments by Sri Krishnadevaraya."
                ),
                culturalSignificanceEnglish = "Rare synthesis of Kalinga (Odisha) Nagara tower design with South Indian Dravidian and Chalukyan stone carvings.",
                culturalSignificanceTelugu = "కళింగ నాగర మరియు దక్షిణ భారత ద్రావిడ శిల్ప శైలుల అరుదైన సమ్మేళనం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the foremost Narasimha Kshetras in India, deeply connected to the devotion of Prahlada.",
                AppLanguage.TELUGU to "భారతదేశంలోని ప్రముఖ నరసింహ క్షేత్రాలలో ఒకటి, ప్రహ్లాద భక్తికి ప్రతీక."
            ),
            architecture = TempleArchitectureInfo(
                style = "Fusion of Kalinga (Odisha) and Chola-Chalukya Dravidian styles",
                gopuramDetails = "Five-tiered west-facing Rajagopuram.",
                mandapams = "16-pillared Natya Mandapa and 96-pillared Kalyana Mandapa carved in dark stone.",
                garbhagriha = "Sanctum shaped like a stone chariot topped by a Kalinga Rekha-deul tower.",
                sculptures = "Intricate carvings of Narasimha, Prahlada, floral motifs, and stone chariot wheels.",
                inscriptions = "Over 500 Telugu, Sanskrit, and Odia inscriptions.",
                uniqueFeatures = "Kappasthambham (sacred pillar) and west-facing sanctum."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Chandanotsavam (Akshaya Tritiya)", "Kalyanotsavam", "Narasimha Jayanti", "Giri Pradakshina"),
                brahmotsavamInfo = "Chandanotsavam on Akshaya Tritiya offers the once-yearly Nijaroopa Darshan.",
                dailyPujaOverview = "Suprabhatam, Nitya Kalyanotsavam, Archana, and evening Seva.",
                aartiInfo = "Morning and evening Mangala Harati.",
                traditionalRituals = "Embracing Kappasthambham and the 32-km Ashadha Pournami Giri Pradakshina.",
                festivalHistoryNote = "Chandanotsavam and Giri Pradakshina are longstanding coastal Andhra traditions."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily morning to evening; confirm special hours on Chandanotsavam.",
                darshanTimings = "Free darshan and Special Entry queues managed by Simhachalam Devasthanam.",
                sevaDetails = "Nitya Kalyanotsavam, Ashtottara Archana, and Chandanotsavam slots.",
                ticketBookingInfo = "Book online via official AP Endowments portal (aptemples.ap.gov.in).",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify helpline via official portal.",
                officialWebsite = "https://www.aptemples.ap.gov.in",
                bookingUrl = "https://www.aptemples.ap.gov.in",
                accessibilityInfo = "Ghat road buses from foothills; stone stairway also available.",
                nearbyFacilities = "Devasthanam guest rooms, Annadanam, Visakhapatnam (~16 km)."
            ),
            wikimediaCommonsCategory = "Simhachalam Temple",
            wikipediaPageTitle = "Simhachalam_Temple",
            references = listOf(
                TempleReference("AP Endowments — Simhachalam", "Government of Andhra Pradesh", "https://www.aptemples.ap.gov.in"),
                TempleReference("Simhachalam Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Simhachalam_Temple")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("draksharamam_bhimeswara", "yadadri_lakshmi_narasimha", "puri_jagannath"),
            relatedStoryIds = listOf("story_prahlada_charitra", "story_vishnu_puranam"),
            relatedSongIds = listOf("song_annamayya_1", "song_bhajan_telugu"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Kailasagiri Visakhapatnam", "Annavaram Satyanarayana Swamy"),
            searchKeywords = listOf("simhachalam", "narasimha", "visakhapatnam", "chandanotsavam", "సింహాచలం"),
            popularityRank = 11
        ),

        // 5. Amaravati Amaralingeswara (Andhra Pradesh — Pancharama)
        TempleRecord(
            templeId = "amaravati_amaralingeswara",
            name = "Sri Amaralingeswara Swamy Temple, Amaravati",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ అమరలింగేశ్వర స్వామి ఆలయం, అమరావతి",
                AppLanguage.ENGLISH to "Sri Amaralingeswara Swamy Temple, Amaravati",
                AppLanguage.HINDI to "श्री अमरलिंगेश्वर स्वामी मंदिर, अमरावती",
                AppLanguage.TAMIL to "அமராவதி அமரலிங்கேஸ்வரர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಅಮರಲಿಂಗೇಶ್ವರ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ಅಮರಾವತಿ",
                AppLanguage.MALAYALAM to "അമരാവതി അമരലിംഗേശ്വര ക്ഷേത്രം"
            ),
            mainDeity = "Sri Amaralingeswara Swamy (Lord Shiva)",
            mainDeityTelugu = "శ్రీ అమరలింగేశ్వర స్వామి & బాల చాముండికా దేవి",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Bala Chamundika", "Sri Pranaveswara", "Sri Kashi Vishweswara"),
            tradition = "Shaiva (Pancharama Kshetra)",
            state = "Andhra Pradesh",
            district = "Palnadu",
            city = "Amaravati",
            country = "India",
            completeAddress = "Amaravati, Palnadu District, Andhra Pradesh 522020, India",
            latitude = 16.5745,
            longitude = 80.3586,
            introduction = mapOf(
                AppLanguage.TELUGU to "కృష్ణానది ఒడ్డున ఉన్న అమరావతిలోని అమరలింగేశ్వర ఆలయం ఆంధ్రప్రదేశ్‌లోని ఐదు పంచారామ క్షేత్రాలలో ప్రథమమైనది.",
                AppLanguage.ENGLISH to "Standing on the southern bank of the Krishna River, Amaravati's Amaralingeswara Temple is the first of the five sacred Pancharama Kshetras of Andhra Pradesh."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Inscriptions from the Eastern Chalukyas, Kota chiefs of Dharanikota, Kakatiyas, and Vasireddy Venkatadri Nayudu document the temple's layered history from the early medieval era onward.",
                originSummaryTelugu = "తూర్పు చాళుక్యులు, ధరణికోట కోట రాజులు, కాకతీయులు మరియు వాసిరెడ్డి వెంకటాద్రి నాయుడు కాలానికి చెందిన శాసనాలు ఈ ఆలయ చరిత్రను తెలియజేస్తున్నాయి.",
                historicalEvidenceEnglish = "Epigraphical records document patronage by Eastern Chalukya rulers (9th–11th c. CE), Kota chiefs (12th–13th c. CE), and Kakatiya monarchs. In the late 18th century CE, Raja Vasireddy Venkatadri Nayudu moved his capital to Amaravati and extensively renovated the temple complex.",
                historicalEvidenceTelugu = "క్రీ.శ. 9–11వ శతాబ్దాల తూర్పు చాళుక్యులు, 12–13వ శతాబ్దాల కోట రాజులు, కాకతీయుల శాసనాలు ఇక్కడ ఉన్నాయి. 18వ శతాబ్దం చివరలో రాజా వాసిరెడ్డి వెంకటాద్రి నాయుడు ఆలయాన్ని పునరుద్ధరించారు.",
                traditionalBeliefsEnglish = "Revered as Amararama, the foremost of the five Pancharama Kshetras, featuring a tall white limestone Shiva Lingam rising through two stories.",
                traditionalBeliefsTelugu = "పంచారామ క్షేత్రాలలో మొదటిదైన అమరారామంలో దాదాపు 15 అడుగుల ఎత్తైన శ్వేత శివలింగం రెండు అంతస్తుల వరకు విస్తరించి ఉంటుంది.",
                sthalaPuranamEnglish = "According to the Skanda Purana tradition of the Pancharamas, when Lord Kartikeya shattered the Atma Lingam worn by Tarakasura, five fragments fell across Andhra Pradesh; the piece consecrated by Indra at Amaravati became Amaralingeswara.",
                sthalaPuranamTelugu = "స్కంద పురాణం ప్రకారం, తారకాసురుని ఆత్మలింగం ఐదు ముక్కలుగా పడిన ప్రదేశాలే పంచారామాలు. అమరావతిలో ఇంద్రుడు ప్రతిష్ఠించిన లింగమే అమరలింగేశ్వరుడు.",
                documentedDynasties = listOf("Eastern Chalukyas", "Kota Kings of Dharanikota", "Kakatiyas", "Vijayanagara Empire", "Vasireddy Zamindars"),
                historicalMilestones = listOf(
                    "9th–11th c. CE: Eastern Chalukya temple development alongside ancient Dharanikota.",
                    "12th–13th c. CE: Extensive inscriptions of Kota rulers and Kakatiya patrons.",
                    "Late 18th c. CE: Restoration by Raja Vasireddy Venkatadri Nayudu."
                ),
                culturalSignificanceEnglish = "Adjacent to the historic Buddhist Maha Stupa of Amaravati, reflecting over 2,000 years of Andhra heritage.",
                culturalSignificanceTelugu = "ప్రాచీన ధరణికోట మహాస్తూపం సమీపంలో ఉండటం వల్ల 2,000 ఏళ్ళ ఆంధ్ర వారసత్వానికి నిదర్శనం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "First of the five Pancharama Kshetras (Amararama), visited traditionally during Karthika Masam.",
                AppLanguage.TELUGU to "పంచారామ క్షేత్రాలలో ప్రథమ క్షేత్రం (అమరారామం)."
            ),
            architecture = TempleArchitectureInfo(
                style = "Dravidian & Regional Andhra Temple Architecture",
                gopuramDetails = "Tall entrance gopurams enclosing three concentric prakarams.",
                mandapams = "Pillared outer corridors and upper-floor gallery for Abhishekam to the tall Lingam.",
                garbhagriha = "Two-storied sanctum housing an ~15-foot white stone Lingam.",
                sculptures = "Traditional Shaiva reliefs, Nandi pavilions, and Bala Chamundika shrine.",
                inscriptions = "Telugu and Sanskrit inscriptions of Kota, Kakatiya, and Vijayanagara donors.",
                uniqueFeatures = "Priests climb to an elevated platform to perform Abhishekam at the top of the tall Lingam."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri", "Karthika Masam Mondays", "Navaratri", "Kalyana Mahotsavam"),
                brahmotsavamInfo = "Grand Maha Shivaratri celebrations and holy dips in the Krishna River.",
                dailyPujaOverview = "Morning Abhishekam, Archana, and evening Pradosha worship.",
                aartiInfo = "Daily Harati to Amaralingeswara and Bala Chamundika Devi.",
                traditionalRituals = "Pancharama Kshetra pilgrimage circuit during Karthika Masam.",
                festivalHistoryNote = "Long-standing Telugu Shaiva pilgrimage tradition."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and evening daily; verify seasonal hours via AP Endowments portal.",
                darshanTimings = "General darshan and Abhishekam slots available locally.",
                sevaDetails = "Rudrabhishekam, Bilvarchana, and Kumkumarchana.",
                ticketBookingInfo = "AP Endowments portal (aptemples.ap.gov.in).",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify details via AP Endowments Department.",
                officialWebsite = "https://www.aptemples.ap.gov.in",
                bookingUrl = "https://www.aptemples.ap.gov.in",
                accessibilityInfo = "Ground-level access to main hall; stairs lead to upper Abhishekam gallery.",
                nearbyFacilities = "Krishna River ghat, Amaravati Archaeological Museum nearby, connectivity from Guntur & Vijayawada."
            ),
            wikimediaCommonsCategory = "Amareswara Temple, Amaravati",
            wikipediaPageTitle = "Amareswara_Temple",
            references = listOf(
                TempleReference("AP Endowments — Amaralingeswara Temple", "Government of Andhra Pradesh", "https://www.aptemples.ap.gov.in"),
                TempleReference("Amareswara Temple, Amaravati", "Wikipedia", "https://en.wikipedia.org/wiki/Amareswara_Temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.PANCHARAMA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.PANCHARAMA_KSHETRAS, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("draksharamam_bhimeswara", "vijayawada_kanaka_durga", "srisailam_mallikarjuna"),
            relatedStoryIds = listOf("story_shiva_puranam"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva"),
            nearbyDestinations = listOf("Amaravati Archaeological Museum", "Undavalli Caves"),
            searchKeywords = listOf("amaravati", "amaralingeswara", "pancharama", "shiva", "అమరావతి", "పంచారామం"),
            popularityRank = 18,
            isNewlyAdded = true
        ),

        // 6. Draksharamam Bhimeswara (Andhra Pradesh — Pancharama + Shakti Peetha)
        TempleRecord(
            templeId = "draksharamam_bhimeswara",
            name = "Sri Bhimeswara Swamy Temple, Draksharamam",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ భీమేశ్వర స్వామి ఆలయం, ద్రాక్షారామం",
                AppLanguage.ENGLISH to "Sri Bhimeswara Swamy Temple, Draksharamam",
                AppLanguage.HINDI to "श्री भीमेश्वर स्वामी मंदिर, द्राक्षारामम",
                AppLanguage.TAMIL to "திராக்ஷாராமம் பீமேஸ்வரர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಭೀಮೇಶ್ವರ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ದ್ರಾಕ್ಷಾರಾಮಂ",
                AppLanguage.MALAYALAM to "ദ്രാക്ഷാരാമം ഭീമേശ്വര ക്ഷേത്രം"
            ),
            mainDeity = "Sri Bhimeswara Swamy (Lord Shiva) & Goddess Manikyamba Devi",
            mainDeityTelugu = "శ్రీ భీమేశ్వర స్వామి & మాణిక్యాంబ దేవి",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Manikyamba Devi (Shakti Peetha)", "Sri Lakshmi Narayana", "Surya"),
            tradition = "Shaiva & Shakta (Pancharama + Ashtadasha Maha Shakti Peetha)",
            state = "Andhra Pradesh",
            district = "Konaseema",
            city = "Draksharamam",
            country = "India",
            completeAddress = "Draksharamam, Dr. B.R. Ambedkar Konaseema District, Andhra Pradesh 533262, India",
            latitude = 16.7929,
            longitude = 82.0627,
            introduction = mapOf(
                AppLanguage.TELUGU to "దక్షిణ కాశీగా పేరుగాంచిన ద్రాక్షారామం — పంచారామ క్షేత్రాలలో ఒకటి మరియు మాణిక్యాంబ దేవి అష్టాదశ మహా శక్తి పీఠాలలో ఒకటిగా ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Celebrated as 'Dakshina Kashi', Draksharamam's Eastern Chalukya temple is both one of the five Pancharama Kshetras and home to the Manikyamba Ashtadasha Maha Shakti Peetha."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Built in the late 9th to early 10th century CE by Eastern Chalukya king Chalukya Bhima I, preserving over 380 stone inscriptions.",
                originSummaryTelugu = "క్రీ.శ. 9–10వ శతాబ్దాలలో తూర్పు చాళుక్య రాజు మొదటి చాళుక్య భీముడు నిర్మించిన ఈ ఆలయం 380కు పైగా శిలాశాసనాలకు నిలయం.",
                historicalEvidenceEnglish = "Archaeological Survey of India (ASI) records and over 380 inscriptions attribute construction to Eastern Chalukya monarch Chalukya Bhima I (892–921 CE), with grants by Chola, Velanati Choda, Kakatiya, Eastern Ganga, and Reddy kings.",
                historicalEvidenceTelugu = "భారత పురావస్తు శాఖ (ASI) మరియు 380కు పైగా శాసనాలు మొదటి చాళుక్య భీముని (892–921) నిర్మాణాన్ని ధృవీకరిస్తున్నాయి.",
                traditionalBeliefsEnglish = "Revered as Dakshina Kashi, housing both a tall Pancharama Lingam and the Manikyamba Maha Shakti Peetha.",
                traditionalBeliefsTelugu = "దక్షిణ కాశీగా పూజించబడే ఇక్కడ భీమేశ్వర లింగంతో పాటు మాణిక్యాంబ అమ్మవారు కొలువై ఉన్నారు.",
                sthalaPuranamEnglish = "Tradition links Draksharamam to Daksha's yajna and the Skanda Purana Pancharama account, where Surya consecrated the Lingam.",
                sthalaPuranamTelugu = "దక్షయజ్ఞం జరిగిన ప్రదేశం కనుక ద్రాక్షారామం అని, సూర్యభగవానుడు ఇక్కడ భీమేశ్వర లింగాన్ని ప్రతిష్ఠించారని స్థలపురాణం.",
                documentedDynasties = listOf("Eastern Chalukyas (Chalukya Bhima I)", "Cholas", "Kakatiyas", "Eastern Gangas", "Reddy Kingdom"),
                historicalMilestones = listOf(
                    "892–921 CE: Construction under Eastern Chalukya king Chalukya Bhima I.",
                    "11th–14th c. CE: Over 380 inscriptions recording medieval Andhra history.",
                    "Protected Monument: Monument of National Importance under ASI."
                ),
                culturalSignificanceEnglish = "Vital epigraphical archive for early Telugu language history; celebrated in poet Srinatha's 'Bhimeswara Puranam'.",
                culturalSignificanceTelugu = "మహాకవి శ్రీనాథుని 'భీమేశ్వర పురాణం'లో కీర్తించబడిన ఆలయం; తెలుగు భాషా చరిత్రకు కీలక శాసన నిధి."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Combines Pancharama Kshetra (Draksharama) and Ashtadasha Maha Shakti Peetha (Manikyamba Devi).",
                AppLanguage.TELUGU to "పంచారామ క్షేత్రం మరియు అష్టాదశ శక్తి పీఠం (మాణిక్యాంబ) సంగమ స్థలం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Eastern Chalukyan Two-Storied Dravidian Architecture",
                gopuramDetails = "Two fortified high stone enclosure walls with four gateway gopurams.",
                mandapams = "Two-storied pillared mandapa gallery encircling the tall sanctum.",
                garbhagriha = "Approximately 14-foot tall Lingam viewable from both ground and upper sanctum tiers.",
                sculptures = "Eastern Chalukya dvarapalakas, Sapta Matrikas, Surya, and ornate lintels.",
                inscriptions = "380+ inscriptions in Telugu, Sanskrit, Tamil, and Odia.",
                uniqueFeatures = "Double-storied inner sanctum and ASI-protected stone courtyard with Sapta Godavari tank."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri", "Bhishma Ekadasi Kalyanam", "Karthika Masam", "Dasara Navaratri"),
                brahmotsavamInfo = "Annual Bhimeswara Kalyanam and Maha Shivaratri attract pilgrims across coastal Andhra.",
                dailyPujaOverview = "Morning Rudrabhishekam at the upper tier and Kumkumarchana for Manikyamba Devi.",
                aartiInfo = "Morning and evening Harati.",
                traditionalRituals = "Holy dip in Sapta Godavari Pushkarini and Pancharama pilgrimage.",
                festivalHistoryNote = "Celebrated in 15th-century Telugu classic Bhimeswara Puranam."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and evening daily; verify current hours via AP Endowments portal.",
                darshanTimings = "General darshan on lower and upper sanctum levels.",
                sevaDetails = "Abhishekam and Kumkumarchana tickets available locally and online.",
                ticketBookingInfo = "AP Endowments portal (aptemples.ap.gov.in).",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify contact via AP Endowments Department.",
                officialWebsite = "https://www.aptemples.ap.gov.in",
                bookingUrl = "https://www.aptemples.ap.gov.in",
                accessibilityInfo = "Ground floor is accessible; upper sanctum requires climbing stone steps.",
                nearbyFacilities = "Accessible from Kakinada (~28 km) and Rajamahendravaram (~50 km)."
            ),
            wikimediaCommonsCategory = "Bhimeswara Temple, Draksharama",
            wikipediaPageTitle = "Bhimeswara_Temple,_Draksharama",
            references = listOf(
                TempleReference("ASI Monuments of National Importance — Andhra Pradesh", "Archaeological Survey of India", "https://asi.nic.in"),
                TempleReference("Bhimeswara Temple, Draksharama", "Wikipedia", "https://en.wikipedia.org/wiki/Bhimeswara_Temple,_Draksharama")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.DEVI, TempleCategory.PANCHARAMA, TempleCategory.SHAKTI_PEETHA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.PANCHARAMA_KSHETRAS, TempleCollectionType.SHAKTI_PEETHAS_18, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.DEVI_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("amaravati_amaralingeswara", "simhachalam_narasimha", "srisailam_mallikarjuna"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_devi_vishnu_sai"),
            relatedSongIds = listOf("song_shiva_stotra", "song_devi_stotra"),
            relatedMantraIds = listOf("mantra_shiva", "mantra_mrityunjaya"),
            nearbyDestinations = listOf("Kakinada", "Pithapuram Kukkuteswara", "Annavaram"),
            searchKeywords = listOf("draksharamam", "draksharama", "bhimeswara", "manikyamba", "pancharama", "ద్రాక్షారామం"),
            popularityRank = 19,
            isNewlyAdded = true
        ),

        // 7. Srikalahasti Temple (Andhra Pradesh)
        TempleRecord(
            templeId = "srikalahasti_temple",
            name = "Sri Kalahasteeswara Swamy Temple, Srikalahasti",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ కాళహస్తీశ్వర స్వామి ఆలయం, శ్రీకాళహస్తి",
                AppLanguage.ENGLISH to "Sri Kalahasteeswara Swamy Temple, Srikalahasti",
                AppLanguage.HINDI to "श्री कालहस्तीश्वर मंदिर, श्रीकालहस्ती",
                AppLanguage.TAMIL to "காளகஸ்தி காளத்தீசுவரர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಕಾಳಹಸ್ತೀಶ್ವರ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "ശ്രീകാളഹസ്തി ക്ഷേത്രം"
            ),
            mainDeity = "Sri Kalahasteeswara (Vayu Linga — Lord Shiva) & Goddess Gnana Prasunambika",
            mainDeityTelugu = "శ్రీ కాళహస్తీశ్వర స్వామి (వాయులింగం) & జ్ఞాన ప్రసూనాంబికా దేవి",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Gnana Prasunambika", "Pathala Vinayaka", "Bhakta Kannappa"),
            tradition = "Shaiva (Pancha Bhoota Stalam — Vayu / Air Element)",
            state = "Andhra Pradesh",
            district = "Tirupati",
            city = "Srikalahasti",
            country = "India",
            completeAddress = "Srikalahasti, Tirupati District, Andhra Pradesh 517644, India",
            latitude = 13.7498,
            longitude = 79.6984,
            introduction = mapOf(
                AppLanguage.TELUGU to "స్వర్ణముఖీ నది ఒడ్డున ఉన్న శ్రీకాళహస్తి పంచభూత లింగాలలో వాయులింగ క్షేత్రంగా మరియు రాహు-కేతు పూజలకు ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Located on the banks of the Swarnamukhi River near Tirupati, Srikalahasti is revered as the Vayu (Air) Linga among the Pancha Bhoota Stalas of Lord Shiva."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Celebrated in 7th–8th century CE Tamil Tevaram hymns and expanded architecturally by the Pallavas, Cholas, and Vijayanagara Emperor Sri Krishnadevaraya.",
                originSummaryTelugu = "7–8వ శతాబ్దపు తేవారం గీతాలలో కీర్తించబడిన ఈ ఆలయాన్ని పల్లవులు, చోళులు మరియు శ్రీకృష్ణదేవరాయలు విస్తరించారు.",
                historicalEvidenceEnglish = "Earliest stone layers date to Pallava and Chola rule (inscriptions of Rajaraja I, Rajendra I, and Kulottunga I). In 1516 CE, Sri Krishnadevaraya built the 100-pillared mandapa and towering southern Rajagopuram (collapsed in 2010 and reconstructed/consecrated in 2017).",
                historicalEvidenceTelugu = "రాజరాజ చోళుడు, రాజేంద్ర చోళుని శాసనాలు ఆలయ ప్రాచీనతను తెలుపుతున్నాయి. 1516లో శ్రీకృష్ణదేవరాయలు వంద స్తంభాల మండపం మరియు గాలిగోపురాన్ని నిర్మించారు.",
                traditionalBeliefsEnglish = "Revered as Dakshina Kailasam and the Vayu Linga, where a sanctum lamp flame flickers continuously without visible wind; famous as a Rahu-Ketu Kshetra.",
                traditionalBeliefsTelugu = "దక్షిణ కైలాసంగా, వాయులింగంగా మరియు రాహు-కేతు దోష నివారణ క్షేత్రంగా ప్రసిద్ధి.",
                sthalaPuranamEnglish = "Named after Sri (spider), Kala (serpent), and Hasti (elephant), who attained liberation worshipping Shiva here; also the sacred hill of Bhakta Kannappa's devotion.",
                sthalaPuranamTelugu = "సాలెపురుగు (శ్రీ), పాము (కాళ), ఏనుగు (హస్తి) శివుని పూజించి ముక్తి పొందాయి కనుక శ్రీకాళహస్తి అని పేరు వచ్చింది.",
                documentedDynasties = listOf("Pallavas", "Cholas", "Vijayanagara Empire (Sri Krishnadevaraya)"),
                historicalMilestones = listOf(
                    "7th–8th c. CE: Sung by Nayanmar saints Sambandar, Appar, and Sundarar.",
                    "10th–11th c. CE: Chola stone temple reconstruction and inscriptions.",
                    "1516 CE: 100-pillared mandapa commissioned by Sri Krishnadevaraya.",
                    "2017 CE: Consecration of reconstructed Rajagopuram."
                ),
                culturalSignificanceEnglish = "Celebrated in Telugu classic 'Sri Kalahasteeswara Satakam' by Dhurjati and Nayanmar Bhakti poetry.",
                culturalSignificanceTelugu = "కవి ధూర్జటి రచించిన 'శ్రీ కాళహస్తీశ్వర శతకం' మరియు నాయన్మార్ భక్తి సాహిత్యంలో ప్రముఖ స్థానం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the five Pancha Bhoota Stalas (Air element) and renowned for Rahu-Ketu Sarpa Dosha Puja.",
                AppLanguage.TELUGU to "పంచభూత క్షేత్రాలలో వాయుతత్వ క్షేత్రం; రాహు-కేతు పూజలకు దేశవ్యాప్తంగా ప్రసిద్ధి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chola & Vijayanagara Dravidian Architecture",
                gopuramDetails = "Bikshala Gopuram and reconstructed Krishnadevaraya Rajagopuram.",
                mandapams = "100-pillared Vijayanagara Mandapam and Jalakoti Mandapam.",
                garbhagriha = "Swayambhu white Vayu Lingam untouched directly by human hands.",
                sculptures = "Carved pillars depicting Kannappa Nayanar and Shaiva narratives.",
                inscriptions = "Chola and Vijayanagara inscriptions in Tamil and Telugu.",
                uniqueFeatures = "Uniquely remains open during solar and lunar eclipses."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri Brahmotsavam", "Karthika Masam", "Arudra Darshan", "Navaratri"),
                brahmotsavamInfo = "13-day Maha Shivaratri Brahmotsavam with celestial wedding and chariot processions.",
                dailyPujaOverview = "Abhishekam, continuous Rahu-Ketu Puja batches, and evening Pradosha worship.",
                aartiInfo = "Morning and evening Deeparadhana.",
                traditionalRituals = "Rahu-Ketu Sarpa Dosha Puja performed inside temple mandapas.",
                festivalHistoryNote = "Chola inscriptions record lamp and festival endowments over a millennium ago."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning to night; remains open during eclipses.",
                darshanTimings = "General darshan and scheduled Rahu-Ketu Puja batches daily.",
                sevaDetails = "Rahu-Ketu Puja, Rudrabhishekam, and Kumkumarchana.",
                ticketBookingInfo = "Official Srikalahasti Devasthanam / AP Endowments portal.",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify helpline via srikalahastitemple.com / aptemples.ap.gov.in.",
                officialWebsite = "https://www.srikalahastitemple.com",
                bookingUrl = "https://www.aptemples.ap.gov.in",
                accessibilityInfo = "Wheelchair assistance at main entrance; Pathala Vinayaka shrine is underground via steps.",
                nearbyFacilities = "36 km from Tirupati; railway station and frequent RTC buses."
            ),
            wikimediaCommonsCategory = "Srikalahasti Temple",
            wikipediaPageTitle = "Srikalahasteeswara_temple",
            references = listOf(
                TempleReference("Srikalahasteeswara Swamy Vari Devasthanam", "AP Endowments Department", "https://www.srikalahastitemple.com"),
                TempleReference("Srikalahasteeswara Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Srikalahasteeswara_temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.NAVAGRAHA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("tirumala_venkateswara", "srisailam_mallikarjuna", "suryanar_kovil"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_nayanmar_charitra", "story_navagraha_kathalu"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva"),
            nearbyDestinations = listOf("Tirumala", "Tiruchanur", "Bharadwaja Theertham"),
            searchKeywords = listOf("srikalahasti", "kalahasti", "vayu linga", "rahu ketu", "శ్రీకాళహస్తి"),
            popularityRank = 12
        ),

        // 8. Bhadrachalam Sitaramachandra (Telangana)
        TempleRecord(
            templeId = "bhadrachalam_sitaramachandra",
            name = "Sri Sitaramachandra Swamy Temple, Bhadrachalam",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ సీతారామచంద్ర స్వామి ఆలయం, భద్రాచలం",
                AppLanguage.ENGLISH to "Sri Sitaramachandra Swamy Temple, Bhadrachalam",
                AppLanguage.HINDI to "श्री सीतारामचंद्र स्वामी मंदिर, भद्राचलम",
                AppLanguage.TAMIL to "பத்ராச்சலம் சீதாராமச்சந்திர சுவாமி கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಸೀತಾರಾಮಚಂದ್ರ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ಭದ್ರಾಚಲಂ",
                AppLanguage.MALAYALAM to "ഭദ്രാചലം സീതാരാമചന്ദ്ര ക്ഷേത്രം"
            ),
            mainDeity = "Sri Sitaramachandra Swamy (Lord Rama with Sita & Lakshmana)",
            mainDeityTelugu = "శ్రీ సీతారామచంద్ర స్వామి (వైకుంఠ రాముడు)",
            mainDeityKey = "rama",
            otherDeities = listOf("Goddess Sita", "Lakshmana", "Bhakta Ramadasu", "Hanuman"),
            tradition = "Sri Vaishnava / Pancharatra Agama",
            state = "Telangana",
            district = "Bhadradri Kothagudem",
            city = "Bhadrachalam",
            country = "India",
            completeAddress = "Temple Street, Bhadrachalam, Bhadradri Kothagudem District, Telangana 507111, India",
            latitude = 17.6688,
            longitude = 80.8936,
            introduction = mapOf(
                AppLanguage.TELUGU to "గోదావరి నది ఒడ్డున భక్త రామదాసు నిర్మించిన భద్రాచలం ఆలయం 'దక్షిణ అయోధ్య'గా విఖ్యాతి గాంచింది.",
                AppLanguage.ENGLISH to "Overlooking the Godavari River in Telangana, Bhadrachalam is celebrated as 'Dakshina Ayodhya' and is closely linked to 17th-century saint-composer Kancharla Gopanna (Bhakta Ramadasu)."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Constructed in the 17th century CE by Kancharla Gopanna (Bhakta Ramadasu), tahsildar under Qutb Shahi ruler Abul Hasan Tana Shah.",
                originSummaryTelugu = "17వ శతాబ్దంలో గోల్కొండ నవాబు తానీషా కాలంలో తహసీల్దారుగా పనిచేసిన కంచర్ల గోపన్న (భక్త రామదాసు) ఈ ఆలయాన్ని నిర్మించారు.",
                historicalEvidenceEnglish = "Historical records confirm that Kancharla Gopanna (c. 1620–1680 CE) built the stone temple complex and crafted sacred ornaments for the deities while serving under Golconda Sultan Abul Hasan Tana Shah. Official state offerings of pearls (Talambralu) for Sri Rama Navami continue since that era.",
                historicalEvidenceTelugu = "17వ శతాబ్దంలో భక్త రామదాసు ఆలయ నిర్మాణం మరియు ఆభరణాల తయారీ చేపట్టారు. అప్పటి నుండి ప్రభుత్వం తరఫున శ్రీరామనవమి కళ్యాణానికి ముత్యాల తలంబ్రాలు సమర్పించే సంప్రదాయం కొనసాగుతోంది.",
                traditionalBeliefsEnglish = "Uniquely, Lord Rama is worshipped as four-armed Vaikuntha Rama holding Shankha, Chakra, bow, and arrow, with Goddess Sita seated on his lap.",
                traditionalBeliefsTelugu = "ఇక్కడ శ్రీరాముడు శంఖు, చక్ర, ధనుర్బాణాలతో చతుర్భుజ వైకుంఠ రాముడిగా దర్శనమిస్తారు.",
                sthalaPuranamEnglish = "Tradition holds that sage Bhadra performed penance on this hill to host Lord Rama, and Pokala Dammakka discovered the icons before Ramadasu built the temple.",
                sthalaPuranamTelugu = "భద్రుని తపస్సుకు మెచ్చి రాముడు ఇక్కడ వెలిశాడని, పోకల దమ్మక్క కలలో కనిపించిన విగ్రహాలకు రామదాసు ఆలయం నిర్మించారని స్థలపురాణం.",
                documentedDynasties = listOf("Qutb Shahi Era Patronage (Tana Shah)", "Asaf Jahi Grants", "Telangana Endowments Department"),
                historicalMilestones = listOf(
                    "17th c. CE: Construction of temple and composition of Dasarathi Satakam & Keertanas by Bhakta Ramadasu.",
                    "17th c. CE: Official state offering of silk robes and pearl Talambralu initiated for Sri Rama Navami."
                ),
                culturalSignificanceEnglish = "Birthplace of Bhakta Ramadasu's immortal Telugu Keertanas that inspired Saint Tyagaraja and Carnatic devotional music.",
                culturalSignificanceTelugu = "భక్త రామదాసు కీర్తనలు మరియు దాశరథి శతకం ద్వారా తెలుగు భక్తి సంగీతానికి ప్రాణం పోసిన క్షేత్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Revered as Dakshina Ayodhya and focal point of Telugu Sri Rama Navami celebrations.",
                AppLanguage.TELUGU to "దక్షిణ అయోధ్యగా ప్రసిద్ధి; తెలుగు రాష్ట్రాల్లో శ్రీరామనవమి ఉత్సవాలకు ప్రధాన వేదిక."
            ),
            architecture = TempleArchitectureInfo(
                style = "South Indian Dravidian Temple Architecture",
                gopuramDetails = "Stepped hilltop entrance leading to an ornate Rajagopuram and Sudarshana Chakra atop the Vimana.",
                mandapams = "Kalyana Mandapam, Chitrakuta Mandapam, and Mithila Stadium nearby.",
                garbhagriha = "Sanctum housing Chaturbhuja Vaikuntha Rama with Sita on his left lap and Lakshmana.",
                sculptures = "Ramayana carvings and golden-plated Sudarshana Chakra spire.",
                inscriptions = "Historical records preserving Ramadasu's contributions and Golconda firmans.",
                uniqueFeatures = "Historic ornaments (Chintaku Patakam, Pachala Patakam) crafted by Bhakta Ramadasu."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Sri Rama Navami (Sitarama Kalyanam)", "Vaikuntha Ekadasi (Mukkot Utsavam)", "Godavari Teppotsavam", "Vijaya Dashami"),
                brahmotsavamInfo = "Sri Rama Navami Brahmotsavam culminates in the grand Sitarama Kalyanam at Mithila Stadium.",
                dailyPujaOverview = "Suprabhatam, Abhishekam, Nitya Kalyanam, and evening Darbar Seva.",
                aartiInfo = "Morning and evening Harati and Pavalimpu Seva.",
                traditionalRituals = "Nitya Kalyanam (daily celestial wedding) and Godavari river holy dip.",
                festivalHistoryNote = "State offering of pearl Talambralu dates back to the 17th-century Golconda period."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and evening daily; verify schedules on bhadradritemple.telangana.gov.in.",
                darshanTimings = "Free darshan and Special Darshan lines.",
                sevaDetails = "Nitya Kalyanam, Abhishekam, and Sri Rama Navami Kalyanam tickets.",
                ticketBookingInfo = "Official Telangana government portal (bhadradritemple.telangana.gov.in).",
                dressCode = "Traditional Indian attire required for Nitya Kalyanam and Arjita Sevas.",
                contactInfo = "Verify helpline via bhadradritemple.telangana.gov.in.",
                officialWebsite = "https://bhadradritemple.telangana.gov.in",
                bookingUrl = "https://bhadradritemple.telangana.gov.in",
                accessibilityInfo = "Vehicle ramp/lift options near hill entrance; wheelchairs available.",
                nearbyFacilities = "Godavari bathing ghats, Devasthanam cottages, Annadanam, Parnasala (~32 km)."
            ),
            wikimediaCommonsCategory = "Bhadrachalam Temple",
            wikipediaPageTitle = "Bhadrachalam_Temple",
            references = listOf(
                TempleReference("Sri Sitaramachandra Swamy Devasthanam, Bhadrachalam", "Government of Telangana", "https://bhadradritemple.telangana.gov.in"),
                TempleReference("Bhadrachalam Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Bhadrachalam_Temple")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("yadadri_lakshmi_narasimha", "ayodhya_ram_janmabhoomi", "vijayawada_kanaka_durga"),
            relatedStoryIds = listOf("story_ramayanam", "story_hanuman_charitra"),
            relatedSongIds = listOf("song_rama_bhajan", "song_tyagaraja_1"),
            relatedMantraIds = listOf("mantra_rama"),
            nearbyDestinations = listOf("Parnasala", "Papikondalu", "Godavari River Ghats"),
            searchKeywords = listOf("bhadrachalam", "bhadradri", "rama", "sitarama", "ramadasu", "భద్రాచలం"),
            popularityRank = 6,
            isFeatured = true
        ),

        // 9. Yadadri Lakshmi Narasimha (Telangana)
        TempleRecord(
            templeId = "yadadri_lakshmi_narasimha",
            name = "Sri Lakshmi Narasimha Swamy Temple, Yadadri",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ లక్ష్మీ నరసింహ స్వామి ఆలయం, యాదాద్రి (యాదగిరిగుట్ట)",
                AppLanguage.ENGLISH to "Sri Lakshmi Narasimha Swamy Temple, Yadadri (Yadagirigutta)",
                AppLanguage.HINDI to "श्री लक्ष्मी नरसिंह स्वामी मंदिर, यदाद्री",
                AppLanguage.TAMIL to "யாதாத்ரி லட்சுமி நரசிம்மர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಲಕ್ಷ್ಮೀ ನರಸಿಂಹ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ಯಾದಾದ್ರಿ",
                AppLanguage.MALAYALAM to "യാദാദ്രി ലക്ഷ്മി നരസിംഹ ക്ഷേത്രം"
            ),
            mainDeity = "Sri Lakshmi Narasimha Swamy (Pancha Narasimha)",
            mainDeityTelugu = "శ్రీ లక్ష్మీ నరసింహ స్వామి (పంచ నరసింహ క్షేత్రం)",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Goddess Andal", "Sri Anjaneya Swamy", "Alwars"),
            tradition = "Sri Vaishnava / Pancharatra Agama",
            state = "Telangana",
            district = "Yadadri Bhuvanagiri",
            city = "Yadagirigutta",
            country = "India",
            completeAddress = "Yadagirigutta, Yadadri Bhuvanagiri District, Telangana 508115, India",
            latitude = 17.5887,
            longitude = 78.9438,
            introduction = mapOf(
                AppLanguage.TELUGU to "హైదరాబాద్ సమీపంలోని యాదగిరిగుట్ట గుహాలయంలో వెలసిన శ్రీ లక్ష్మీ నరసింహ స్వామి ఆలయం కృష్ణశిలా శిల్పకళతో పునర్నిర్మించబడిన ప్రముఖ తెలంగాణ పుణ్యక్షేత్రం.",
                AppLanguage.ENGLISH to "Built around a sacred hill cave shrine near Hyderabad, Yadadri (Yadagirigutta) is Telangana's premier Vaishnava pilgrimage complex, renowned for its monumental all-stone Krishnashila reconstruction."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "An ancient hill cave shrine revered for centuries, dramatically expanded between 2016 and 2022 using traditional black granite (Krishnashila) masonry.",
                originSummaryTelugu = "శతాబ్దాలుగా పూజలందుకుంటున్న ప్రాచీన గుహాలయాన్ని 2016–2022 మధ్య సంప్రదాయ కృష్ణశిలతో మహా పునర్నిర్మాణం చేశారు.",
                historicalEvidenceEnglish = "Medieval regional Telugu records attest to cave-temple worship on Yadagiri hill. Between 2016 and 2022, the Government of Telangana redeveloped the entire hilltop shrine using interlocked Krishnashila (black granite) blocks inspired by Kakatiya, Chola, and Dravidian architecture, consecrated in March 2022.",
                historicalEvidenceTelugu = "మధ్యయుగ తెలుగు చారిత్రక ఆధారాలు యాదగిరి గుహాలయ ఆరాధనను నమోదు చేశాయి. 2016–2022 మధ్య కాకతీయ, ద్రావిడ శైలులతో పూర్తిగా కృష్ణశిలతో పునర్నిర్మించి మార్చి 2022లో సంప్రోక్షణ నిర్వహించారు.",
                traditionalBeliefsEnglish = "Worshipped as a Pancha Narasimha Kshetra representing five forms—Jwala, Yogananda, Gandabherunda, Ugra, and Lakshminarasimha—inside the natural cave sanctum.",
                traditionalBeliefsTelugu = "జ్వాల, యోగానంద, గండభేరుండ, ఉగ్ర మరియు లక్ష్మీనరసింహ అనే ఐదు రూపాలుగా స్వామి గుహాలయంలో కొలువై ఉన్నారని విశ్వాసం.",
                sthalaPuranamEnglish = "According to the Skanda Purana regional tradition, Sage Yadarishi performed penance in this cave, whereupon Lord Narasimha manifested in five forms and blessed the hill with his name.",
                sthalaPuranamTelugu = "యాదర్షి ఈ కొండ గుహలో తపస్సు చేయగా నరసింహ స్వామి ఐదు రూపాల్లో ప్రత్యక్షమై యాదగిరిపై స్థిరపడ్డారని స్థలపురాణం.",
                documentedDynasties = listOf("Regional Medieval Patrons", "Telangana State Heritage Reconstruction (2016–2022)"),
                historicalMilestones = listOf(
                    "Medieval Era: Cave shrine veneration documented in Telugu devotional traditions.",
                    "2016–2022 CE: Complete Krishnashila (black granite) stone architectural redevelopment.",
                    "March 2022 CE: Maha Kumbha Samprokshana consecration."
                ),
                culturalSignificanceEnglish = "A modern showcase of traditional South Indian Sthapati stone craftsmanship combining Kakatiya and Dravidian motifs.",
                culturalSignificanceTelugu = "ఆధునిక కాలంలో సంప్రదాయ స్థపతి శిల్పకళకు అద్భుత ప్రతీక."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of Telangana's most visited Vaishnava shrines, revered for protection and healing.",
                AppLanguage.TELUGU to "తెలంగాణలో అత్యధిక భక్తులు దర్శించే పంచ నరసింహ క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Kakatiya & Dravidian Krishnashila (Black Granite) Architecture",
                gopuramDetails = "Seven sculpted stone gopurams, including a seven-tiered Mahagopuram.",
                mandapams = "Carved black-granite Mukha Mandapam, Alwar pillars, and outer Prakaram corridors.",
                garbhagriha = "Natural rock cave sanctum housing Swayambhu Pancha Narasimha reliefs, topped by a gold-plated Vimana.",
                sculptures = "Yali pillars, Alwar statues, Dashavatara friezes, and Kakatiya floral medallions.",
                inscriptions = "Commemorative inscriptions alongside traditional temple chronicles.",
                uniqueFeatures = "Constructed with lime mortar and interlocked Krishnashila granite blocks."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Annual Brahmotsavam (Phalguna)", "Narasimha Jayanti", "Vaikuntha Ekadasi", "Adhyayanotsavam"),
                brahmotsavamInfo = "11-day annual Brahmotsavam (Feb–Mar) featuring Tirukalyana Mahotsavam and Rathotsavam.",
                dailyPujaOverview = "Suprabhatam, Nizam Abhishekam, Archana, and Sudarshana Narasimha Homam.",
                aartiInfo = "Morning and evening Mangala Harati.",
                traditionalRituals = "Nitya Kalyanotsavam, Satyanarayana Vratam, and Sudarshana Homam.",
                festivalHistoryNote = "Attracts millions of devotees from Telangana and neighboring states."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily morning to night; verify break timings on yadadritemple.telangana.gov.in.",
                darshanTimings = "Sarva Darshan and Special Entry Darshan available daily.",
                sevaDetails = "Nitya Kalyanam, Abhishekam, and Satyanarayana Vratam.",
                ticketBookingInfo = "Official Telangana temple portal (yadadritemple.telangana.gov.in).",
                dressCode = "Traditional Indian attire required for Arjita Sevas.",
                contactInfo = "Verify helpline via yadadritemple.telangana.gov.in.",
                officialWebsite = "https://yadadritemple.telangana.gov.in",
                bookingUrl = "https://yadadritemple.telangana.gov.in",
                accessibilityInfo = "Free hilltop shuttle buses, ramps, and wheelchair assistance provided.",
                nearbyFacilities = "Temple city cottages, Pushkarini tank, ~60 km from Hyderabad."
            ),
            wikimediaCommonsCategory = "Yadagirigutta Temple",
            wikipediaPageTitle = "Lakshmi_Narasimha_Temple,_Yadadri",
            references = listOf(
                TempleReference("Sri Lakshmi Narasimha Swamy Devasthanam, Yadadri", "Government of Telangana", "https://yadadritemple.telangana.gov.in"),
                TempleReference("Lakshmi Narasimha Temple, Yadadri", "Wikipedia", "https://en.wikipedia.org/wiki/Lakshmi_Narasimha_Temple,_Yadadri")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("bhadrachalam_sitaramachandra", "vemulawada_rajarajeswara", "simhachalam_narasimha"),
            relatedStoryIds = listOf("story_prahlada_charitra", "story_vishnu_puranam"),
            relatedSongIds = listOf("song_annamayya_2", "song_bhajan_telugu"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Surendrapuri", "Bhongir Fort", "Kolanupaka"),
            searchKeywords = listOf("yadadri", "yadagirigutta", "narasimha", "telangana", "యాదాద్రి", "యాదగిరిగుట్ట"),
            popularityRank = 9,
            isFeatured = true
        ),

        // 10. Vemulawada Rajarajeswara (Telangana)
        TempleRecord(
            templeId = "vemulawada_rajarajeswara",
            name = "Sri Rajarajeswara Swamy Temple, Vemulawada",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ రాజరాజేశ్వర స్వామి ఆలయం, వేములవాడ",
                AppLanguage.ENGLISH to "Sri Rajarajeswara Swamy Temple, Vemulawada",
                AppLanguage.HINDI to "श्री राजराजेश्वर स्वामी मंदिर, वेमुलवाड़ा",
                AppLanguage.TAMIL to "வேமுலவாடா ராஜராஜேஸ்வரர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ರಾಜರಾಜೇಶ್ವರ ಸ್ವಾಮಿ ದೇವಸ್ಥಾನ, ವೇಮುಲವಾಡ",
                AppLanguage.MALAYALAM to "വേമുലവാഡ രാജരാജേശ്വര ക്ഷേത്രം"
            ),
            mainDeity = "Sri Rajarajeswara Swamy (Lord Shiva)",
            mainDeityTelugu = "శ్రీ రాజరాజేశ్వర స్వామి & రాజరాజేశ్వరి దేవి",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Rajarajeswari Devi", "Sri Siddhi Vinayaka", "Anantha Padmanabha"),
            tradition = "Shaiva (Vemulawada Chalukya Heritage)",
            state = "Telangana",
            district = "Rajanna Sircilla",
            city = "Vemulawada",
            country = "India",
            completeAddress = "Vemulawada, Rajanna Sircilla District, Telangana 505302, India",
            latitude = 18.4648,
            longitude = 78.8673,
            introduction = mapOf(
                AppLanguage.TELUGU to "తెలంగాణలో 'దక్షిణ కాశీ'గా పిలువబడే వేములవాడ రాజరాజేశ్వర స్వామి ఆలయం చాళుక్యుల కాలపు చారిత్రక శివక్షేత్రం.",
                AppLanguage.ENGLISH to "Widely revered as the 'Dakshina Kashi' of Telangana, Vemulawada's Rajarajeswara Swamy Temple dates back to the Vemulawada Chalukya dynasty (8th–10th century CE)."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Built under the Vemulawada Chalukyas (feudatories of the Rashtrakutas) between the 8th and 10th centuries CE, later patronized by the Western Chalukyas and Kakatiyas.",
                originSummaryTelugu = "క్రీ.శ. 8–10వ శతాబ్దాల మధ్య వేములవాడ చాళుక్యుల పాలనలో నిర్మించబడి, పశ్చిమ చాళుక్యులు మరియు కాకతీయుల ఆదరణ పొందింది.",
                historicalEvidenceEnglish = "Stone inscriptions in Telugu, Kannada, and Sanskrit—including records of Vemulawada Chalukya ruler Arikesari II (patron of Kannada poet Pampa) and later Western Chalukya/Kakatiya kings—document ancient Lembulavataka (Vemulawada) as a thriving cultural capital.",
                historicalEvidenceTelugu = "వేములవాడ చాళుక్య రాజు రెండవ అరికేసరి మరియు పశ్చిమ చాళుక్య, కాకతీయ శాసనాలు ప్రాచీన లెంబులవాటక (వేములవాడ) ఆలయ వైభవాన్ని తెలియజేస్తున్నాయి.",
                traditionalBeliefsEnglish = "Worshipped as Neelalohita Shiva Lingam flanked by Rajarajeswari Devi and Siddhi Vinayaka; renowned for the traditional 'Kode Mokku' (sacred bull vow).",
                traditionalBeliefsTelugu = "రాజన్నగా భక్తులు ఆరాధించే ఈ ఆలయంలో 'కోడె మొక్కు' సమర్పించడం అత్యంత ప్రసిద్ధ సంప్రదాయం.",
                sthalaPuranamEnglish = "Regional Puranic tradition associates Vemulawada with Sun God Surya regaining his radiance here and King Narendra being healed after bathing in the Dharma Gundum tank.",
                sthalaPuranamTelugu = "సూర్యభగవానుడు ఇక్కడ పూజించి తేజస్సు పొందాడని, ధర్మగుండంలో స్నానం చేసి నరేంద్ర రాజు శాపవిముక్తుడయ్యాడని స్థలపురాణం.",
                documentedDynasties = listOf("Vemulawada Chalukyas (Rashtrakuta feudatories)", "Western Chalukyas", "Kakatiyas"),
                historicalMilestones = listOf(
                    "8th–10th c. CE: Vemulawada serves as capital of Vemulawada Chalukyas.",
                    "10th c. CE: Court of Arikesari II flourishes as a literary center (poet Pampa).",
                    "12th–13th c. CE: Kakatiya endowments."
                ),
                culturalSignificanceEnglish = "A major Shaiva pilgrimage hub of northern Telangana noted for its inclusive heritage and Dharma Gundum tank.",
                culturalSignificanceTelugu = "ఉత్తర తెలంగాణ భక్తి సంస్కృతికి, శైవ సాంప్రదాయానికి ప్రధాన కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Revered as Dakshina Kashi of Telangana and famed for Kode Mokku devotion.",
                AppLanguage.TELUGU to "తెలంగాణలో దక్షిణ కాశీగా, రాజన్న ఆలయంగా ప్రసిద్ధి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chalukyan & Kakatiya Temple Architecture",
                gopuramDetails = "Traditional southern gopuram entrance facing Dharma Gundum tank.",
                mandapams = "Carved stone pillared halls housing subsidiary shrines including Bheemeshwara.",
                garbhagriha = "Sanctum housing Neelalohita Shiva Lingam with Rajarajeswari Devi and Siddhi Vinayaka.",
                sculptures = "Chalukyan-era stone carvings, Nandi figures, and Shaiva iconography.",
                inscriptions = "Early medieval Telugu, Kannada, and Sanskrit inscriptions.",
                uniqueFeatures = "Sacred Dharma Gundum tank inside the complex and Kode Mokku courtyard."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri Jatara", "Sri Rama Navami", "Karthika Masam"),
                brahmotsavamInfo = "Three-day Maha Shivaratri Jatara draws hundreds of thousands of devotees.",
                dailyPujaOverview = "Suprabhatam, Abhishekam, Kode Mokku, and evening Pradosha Puja.",
                aartiInfo = "Morning and evening Mangala Harati.",
                traditionalRituals = "Kode Mokku (circumambulating with a sacred bull) and Dharma Gundum dip.",
                festivalHistoryNote = "Maha Shivaratri at Vemulawada is among Telangana's largest annual religious gatherings."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning to night; verify schedules on official portal.",
                darshanTimings = "Dharma Darshan and Special Darshan queues.",
                sevaDetails = "Kode Mokku, Rudrabhishekam, and Kalyanam tickets.",
                ticketBookingInfo = "Official portal (vemulawadatemple.telangana.gov.in).",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify helpline via vemulawadatemple.telangana.gov.in.",
                officialWebsite = "https://vemulawadatemple.telangana.gov.in",
                bookingUrl = "https://vemulawadatemple.telangana.gov.in",
                accessibilityInfo = "Ground-level access and assistance for elderly pilgrims.",
                nearbyFacilities = "Devasthanam guest houses, Annadanam, ~35 km from Karimnagar."
            ),
            wikimediaCommonsCategory = "Vemulawada Temple",
            wikipediaPageTitle = "Raja_Rajeswara_Temple,_Vemulawada",
            references = listOf(
                TempleReference("Sri Rajarajeswara Swamy Devasthanam, Vemulawada", "Government of Telangana", "https://vemulawadatemple.telangana.gov.in"),
                TempleReference("Raja Rajeswara Temple, Vemulawada", "Wikipedia", "https://en.wikipedia.org/wiki/Raja_Rajeswara_Temple,_Vemulawada")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.AP_TELANGANA, TempleCollectionType.SOUTH_INDIA, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("yadadri_lakshmi_narasimha", "srisailam_mallikarjuna", "bhadrachalam_sitaramachandra"),
            relatedStoryIds = listOf("story_shiva_puranam"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva"),
            nearbyDestinations = listOf("Bheemeshwara Swamy Temple", "Karimnagar", "Kondagattu Anjaneya Swamy"),
            searchKeywords = listOf("vemulawada", "rajanna", "rajarajeswara", "telangana", "వేములవాడ", "రాజన్న"),
            popularityRank = 15
        )
    )
}
