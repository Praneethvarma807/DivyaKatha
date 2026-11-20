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
 * Verified Western & Northern India Temple Catalog (10 temples):
 * Maharashtra (2), Uttar Pradesh (2), Gujarat (2), Rajasthan (2), Uttarakhand (2).
 */
object TempleCatalogWestAndNorth {

    val temples: List<TempleRecord> = listOf(
        // 20. Siddhivinayak Temple, Mumbai (Maharashtra)
        TempleRecord(
            templeId = "mumbai_siddhivinayak",
            name = "Shree Siddhivinayak Ganapati Temple, Mumbai",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ సిద్ధివినాయక గణపతి ఆలయం, ముంబై",
                AppLanguage.ENGLISH to "Shree Siddhivinayak Ganapati Temple, Mumbai",
                AppLanguage.HINDI to "श्री सिद्धिविनायक गणपति मंदिर, मुंबई",
                AppLanguage.TAMIL to "சித்திவிநாயகர் கோயில், மும்பை",
                AppLanguage.KANNADA to "ಶ್ರೀ ಸಿದ್ಧಿವಿನಾಯಕ ಗಣಪತಿ ದೇವಸ್ಥಾನ, ಮುಂಬೈ",
                AppLanguage.MALAYALAM to "സിദ്ധിവിനായക ക്ഷേത്രം, മുംബൈ"
            ),
            mainDeity = "Shree Siddhivinayak (Lord Ganesha)",
            mainDeityTelugu = "శ్రీ సిద్ధివినాయక స్వామి (గణేశుడు)",
            mainDeityKey = "ganesha",
            otherDeities = listOf("Riddhi", "Siddhi", "Hanuman"),
            tradition = "Ganapatya / Smarta Hindu Tradition",
            state = "Maharashtra",
            district = "Mumbai City",
            city = "Mumbai (Prabhadevi)",
            country = "India",
            completeAddress = "S.K. Bole Marg, Prabhadevi, Mumbai, Maharashtra 400028, India",
            latitude = 19.0169,
            longitude = 72.8304,
            introduction = mapOf(
                AppLanguage.TELUGU to "ముంబైలోని ప్రభాదేవి ప్రాంతంలో 1801లో నిర్మించబడిన శ్రీ సిద్ధివినాయక ఆలయం కుడివైపు తొండం కలిగిన గణపతికి ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Originally consecrated in 1801 CE in Prabhadevi, Mumbai, Shree Siddhivinayak is one of India's most revered Ganesha shrines, known for its rare right-curving trunk (Siddhi Vinayaka) idol."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Built on 19 November 1801 CE by contractor Laxman Vithu Patil with funding from Deubai Patil, and expanded into its modern six-story gold-domed structure in the 1990s.",
                originSummaryTelugu = "1801 నవంబర్ 19న దేవుబాయి పాటిల్ ఆర్థిక సహాయంతో లక్ష్మణ్ విఠు పాటిల్ నిర్మించగా, 1990లలో ప్రస్తుత ఆధునిక ఆలయంగా విస్తరించబడింది.",
                historicalEvidenceEnglish = "Official trust records confirm the original small brick shrine was built on 19 November 1801 CE by Laxman Vithu Patil, funded by philanthropist Deubai Patil. Administered since 1980 under the Shree Siddhivinayak Ganpati Temple Trust Act (Maharashtra Legislature), the present multi-story granite and gold-plated dome complex was completed in 1993–1994.",
                historicalEvidenceTelugu = "ట్రస్ట్ చారిత్రక రికార్డుల ప్రకారం 1801 నవంబర్ 19న ఈ ఆలయం నిర్మితమైంది. 1980లో మహారాష్ట్ర ప్రభుత్వ చట్టం ద్వారా ట్రస్ట్ ఏర్పడి, 1993–94లో ప్రస్తుత బంగారు గోపుర ఆలయాన్ని నిర్మించింది.",
                traditionalBeliefsEnglish = "Unlike most Ganesha icons whose trunks curve left, Siddhivinayak's trunk turns to the right—traditionally considered 'Navasacha Ganapati' (the Lord who fulfills heartfelt prayers).",
                traditionalBeliefsTelugu = "కుడివైపు తొండం ఉన్న సిద్ధివినాయకుడిని భక్తులు 'నవసాచా గణపతి' (కోర్కెలు తీర్చే గణపతి)గా పూజిస్తారు.",
                sthalaPuranamEnglish = "Traditional accounts record that Deubai Patil sponsored the shrine so childless women and devotees seeking blessings could find solace and fulfillment through Lord Ganesha.",
                sthalaPuranamTelugu = "సంతానం లేని తల్లులకు మరియు భక్తులందరికీ శుభం కలగాలనే సంకల్పంతో దేవుబాయి పాటిల్ ఈ ఆలయ నిర్మాణానికి సహకరించారని స్థానిక చరిత్ర చెబుతుంది.",
                documentedDynasties = listOf("Modern Maharashtra Public Trust (Statutory Act, 1980)"),
                historicalMilestones = listOf(
                    "19 Nov 1801 CE: Original temple consecrated by Laxman Vithu Patil & Deubai Patil.",
                    "1980 CE: Shree Siddhivinayak Ganpati Temple Trust statutory governance enacted.",
                    "1993–1994 CE: Inauguration of expanded six-story temple with gold-plated inner dome."
                ),
                culturalSignificanceEnglish = "A defining spiritual landmark of Mumbai visited by hundreds of thousands of devotees every Tuesday and during Ganesh Chaturthi.",
                culturalSignificanceTelugu = "ముంబై నగర ఆధ్యాత్మిక ప్రతీక; ప్రతి మంగళవారం మరియు వినాయక చవితికి లక్షలాది భక్తులు దర్శిస్తారు."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the foremost Ganesha shrines in India, especially sacred on Tuesdays (Angaraki Sankashti Chaturthi).",
                AppLanguage.TELUGU to "భారతదేశంలోని ప్రముఖ గణపతి క్షేత్రాలలో ఒకటి; మంగళవారాలు మరియు అంగారక సంకష్టహర చతుర్థి విశేషం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Modern Traditional Nagara-Inspired Temple Architecture",
                gopuramDetails = "Gold-plated Kalasha dome visible across Prabhadevi.",
                mandapams = "Spacious multi-level darshan galleries and wooden carved Ashtavinayaka doors.",
                garbhagriha = "Gold-plated wooden sanctum ceiling enshrining the black-stone four-armed Siddhivinayak idol with Riddhi and Siddhi.",
                sculptures = "Intricately carved wooden doors depicting the eight Ashtavinayaka forms of Maharashtra.",
                inscriptions = "Trust foundation plaques and Marathi devotional tablets.",
                uniqueFeatures = "Black monolithic idol (~2.5 ft tall) carved with a right-curving trunk and third eye on the forehead."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Ganesh Chaturthi (Maghi & Bhadrapada)", "Angaraki Sankashti Chaturthi", "Gudi Padwa", "Diwali"),
                brahmotsavamInfo = "Bhadrapada Ganesh Chaturthi and Maghi Ganesh Jayanti feature elaborate decoration and continuous chanting.",
                dailyPujaOverview = "Kakad Aarti, Shodashopachara Puja, Naivedya, and Shej Aarti.",
                aartiInfo = "Morning Kakad Aarti, Dhoop Aarti, and night Shej Aarti.",
                traditionalRituals = "Offering Modaks, Durva grass, and red hibiscus flowers; barefoot Tuesday morning walks.",
                festivalHistoryNote = "Tuesday pilgrimages and Angaraki Chaturthi draw immense crowds across Mumbai."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning through night (extended on Tuesdays); verify live timings on siddhivinayak.org.",
                darshanTimings = "Mukh Darshan (free) and Paid Quick Darshan / QR-pass slots.",
                sevaDetails = "Abhishek, Sahasravartan, and Puja bookings via official trust website.",
                ticketBookingInfo = "Official Trust portal (siddhivinayak.org).",
                dressCode = "Modest traditional or decent attire recommended.",
                contactInfo = "Verify helpline via siddhivinayak.org.",
                officialWebsite = "https://www.siddhivinayak.org",
                bookingUrl = "https://www.siddhivinayak.org",
                accessibilityInfo = "Dedicated queue and assistance for senior citizens and differently-abled visitors.",
                nearbyFacilities = "Dadar railway station (~1.5 km), Prabhadevi station, official Prasad counters."
            ),
            wikimediaCommonsCategory = "Siddhivinayak Temple, Mumbai",
            wikipediaPageTitle = "Siddhivinayak_Temple,_Mumbai",
            references = listOf(
                TempleReference("Shree Siddhivinayak Ganpati Temple Trust Official Site", "Temple Trust", "https://www.siddhivinayak.org"),
                TempleReference("Siddhivinayak Temple, Mumbai", "Wikipedia", "https://en.wikipedia.org/wiki/Siddhivinayak_Temple,_Mumbai")
            ),
            categories = listOf(TempleCategory.GANESHA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("shirdi_sai_baba", "somnath_jyotirlinga", "ujjain_mahakaleshwar"),
            relatedStoryIds = listOf("story_ganesha_kathalu"),
            relatedSongIds = listOf("song_bhajan_telugu"),
            relatedMantraIds = listOf("mantra_gayatri"),
            nearbyDestinations = listOf("Mahalaxmi Temple Mumbai", "Babulnath Temple"),
            searchKeywords = listOf("siddhivinayak", "ganesha", "ganapati", "mumbai", "prabhadevi", "సిద్ధివినాయక", "గణపతి"),
            popularityRank = 17,
            isFeatured = true
        ),

        // 21. Shirdi Sai Baba Samadhi Mandir (Maharashtra)
        TempleRecord(
            templeId = "shirdi_sai_baba",
            name = "Shri Saibaba Sansthan Temple (Samadhi Mandir), Shirdi",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ సాయిబాబా సమాధి మందిరం, షిర్డీ",
                AppLanguage.ENGLISH to "Shri Saibaba Sansthan Temple, Shirdi",
                AppLanguage.HINDI to "श्री साईंबाबा समाधि मंदिर, शिरडी",
                AppLanguage.TAMIL to "சீரடி சாய்பாபா கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಸಾಯಿಬಾಬಾ ಸಮಾಧಿ ಮಂದಿರ, ಶಿರಡಿ",
                AppLanguage.MALAYALAM to "ഷിർദ്ദി സായിബാബ ക്ഷേത്രം"
            ),
            mainDeity = "Shri Shirdi Sai Baba",
            mainDeityTelugu = "శ్రీ షిర్డీ సాయిబాబా",
            mainDeityKey = "sai",
            otherDeities = listOf("Dwarkamai", "Chavadi", "Gurusthan", "Khandoba Temple"),
            tradition = "Saintly Bhakti / Syncretic Spiritual Heritage ('Sabka Malik Ek')",
            state = "Maharashtra",
            district = "Ahilyanagar (Ahmednagar)",
            city = "Shirdi",
            country = "India",
            completeAddress = "Mauli Nagar, Shirdi, Maharashtra 423109, India",
            latitude = 19.7662,
            longitude = 74.4770,
            introduction = mapOf(
                AppLanguage.TELUGU to "మహారాష్ట్రలోని షిర్డీలో ఉన్న శ్రీ సాయిబాబా సమాధి మందిరం 'శ్రద్ధ మరియు సబూరీ' సందేశంతో ప్రపంచవ్యాప్తంగా కోట్లాది భక్తులను ఆకర్షిస్తుంది.",
                AppLanguage.ENGLISH to "Built over the sacred Samadhi of Saint Shirdi Sai Baba (d. 1918), the Shirdi Sansthan complex welcomes millions of pilgrims of all faiths drawn to Baba's message of Shraddha (faith) and Saburi (patience)."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Historically documented from Sai Baba's life in Shirdi (mid-19th century to 15 October 1918 CE); the stone Samadhi Mandir was built by Nagpur devotee Gopalrao Buty (Buty Wada) and dedicated in 1918.",
                originSummaryTelugu = "19వ శతాబ్దం మధ్య నుండి 1918 అక్టోబర్ 15 వరకు షిర్డీలో నివసించిన సాయిబాబా మహాసమాధిపై నాగ్‌పూర్ భక్తుడు గోపాల్‌రావ్ బూటీ నిర్మించిన భవనం సమాధి మందిరంగా మారింది.",
                historicalEvidenceEnglish = "Contemporary eyewitness records (including Hemadpant's 'Shri Sai Satcharitra' and colonial-era Shirdi trust records) document that Sai Baba attained Mahasamadhi on Vijayadashami, 15 October 1918 CE, and was interred in Buty Wada (originally planned as a Muralidhar shrine by Gopalrao Buty). The Shri Saibaba Sansthan Trust was formed in 1922; sculptor Balaji Vasant Talim's iconic Italian marble statue of Sai Baba was installed in October 1954.",
                historicalEvidenceTelugu = "1918 అక్టోబర్ 15 విజయదశమి నాడు బాబా మహాసమాధి చెందగా, బూటీ వాడాలో సమాధి నిర్మించారు. 1922లో శ్రీ సాయిబాబా సంస్థాన్ ట్రస్ట్ ఏర్పడింది. 1954లో శిల్పి బాలాజీ వసంత్ తాలిం చెక్కిన పాలరాతి విగ్రహాన్ని ప్రతిష్ఠించారు.",
                traditionalBeliefsEnglish = "Devotees revere Sai Baba as a Sadguru transcending caste and creed, practicing his twin ideals of Shraddha (steadfast faith) and Saburi (compassionate patience).",
                traditionalBeliefsTelugu = "సబ్కా మాలిక్ ఏక్ అనే తత్వంతో, శ్రద్ధ మరియు సబూరీ మార్గాన్ని బోధించిన సద్గురువుగా భక్తులు ఆరాధిస్తారు.",
                sthalaPuranamEnglish = "Devotional accounts in Shri Sai Satcharitra narrate Sai Baba's miracles of healing, lighting earthen lamps with water in Dwarkamai, and distributing sacred Udi (ash) from the perpetual Dhuni fire.",
                sthalaPuranamTelugu = "శ్రీ సాయి సచ్చరిత్ర ప్రకారం ద్వారకామాయిలో నీటితో దీపాలు వెలిగించడం, నిత్య ధుని నుండి విభూతి (ఊదీ) ప్రసాదించడం వంటి లీలలు ప్రసిద్ధి.",
                documentedDynasties = listOf("Shri Saibaba Sansthan Trust (Established 1922; Statutory Act 2004)"),
                historicalMilestones = listOf(
                    "c. 1858–1918 CE: Sai Baba resides in Shirdi (Dwarkamai, Chavadi, Lendi Baug).",
                    "15 Oct 1918 CE: Mahasamadhi on Vijayadashami; interred in Buty Wada.",
                    "1922 CE: Formation of Shri Saibaba Sansthan Trust.",
                    "7 Oct 1954 CE: Installation of the marble statue sculpted by B.V. Talim."
                ),
                culturalSignificanceEnglish = "One of India's largest humanitarian and pilgrimage institutions, operating free Prasadalaya dining halls and charitable hospitals.",
                culturalSignificanceTelugu = "విశాలమైన అన్నదాన ప్రసాదాలయం మరియు ఉచిత ఆసుపత్రులతో సేవా కార్యక్రమాలకు ఆదర్శం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Global pilgrimage center celebrating unity of faiths, Guru Bhakti, and selfless charity.",
                AppLanguage.TELUGU to "సర్వమత సమభావం, గురుభక్తి మరియు సేవాభావానికి ప్రతీక."
            ),
            architecture = TempleArchitectureInfo(
                style = "Traditional Stone & Marble Memorial Shrine Complex",
                gopuramDetails = "Gold-plated Kalasha spire above the Samadhi Mandir.",
                mandapams = "Spacious marble Samadhi Hall, adjacent Dwarkamai, Chavadi, Gurusthan, and Lendi Baug garden.",
                garbhagriha = "Italian marble Samadhi tomb and enthroned marble statue of Shri Sai Baba.",
                sculptures = "Expressive marble idol by Balaji Vasant Talim (1954) and silver throne.",
                inscriptions = "Marathi and English plaques preserving Sai Baba's Eleven Assurances.",
                uniqueFeatures = "Perpetual sacred fire (Dhuni) in Dwarkamai and solar-powered Prasadalaya."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Ram Navami", "Guru Purnima", "Vijayadashami (Punyatithi — 15 Oct)", "Thursdays Palkhi Procession"),
                brahmotsavamInfo = "Ram Navami, Guru Purnima, and Vijayadashami Punyatithi are the three major annual festivals.",
                dailyPujaOverview = "Four daily aartis: Kakad Aarti, Madhyan Aarti, Dhoop Aarti, and Shej Aarti.",
                aartiInfo = "Iconic four-time Marathi Aarti cycle attended by thousands daily.",
                traditionalRituals = "Thursday evening Palkhi procession to Chavadi and receiving sacred Udi.",
                festivalHistoryNote = "The three principal festivals began during Sai Baba's own lifetime in Shirdi."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily from pre-dawn Kakad Aarti through night Shej Aarti; confirm on sai.org.in.",
                darshanTimings = "Free Darshan and online-booked Paid Darshan / Aarti passes.",
                sevaDetails = "Aarti passes, Satyanarayana Puja, and Abhishek booked via official Sansthan portal.",
                ticketBookingInfo = "Book strictly via official portal (online.sai.org.in).",
                dressCode = "Modest respectful attire recommended.",
                contactInfo = "Verify helpline via sai.org.in.",
                officialWebsite = "https://sai.org.in",
                bookingUrl = "https://online.sai.org.in",
                accessibilityInfo = "Wheelchairs, lifts, and dedicated gates available for senior citizens and differently-abled devotees.",
                nearbyFacilities = "Sai Prasadalaya (huge dining hall), Bhakta Niwas complexes, Shirdi Airport (~14 km), Sainagar Shirdi railway station."
            ),
            wikimediaCommonsCategory = "Sai Baba Temple, Shirdi",
            wikipediaPageTitle = "Shirdi",
            references = listOf(
                TempleReference("Shri Saibaba Sansthan Trust, Shirdi Official Website", "SSST Shirdi", "https://sai.org.in"),
                TempleReference("Sai Baba of Shirdi", "Wikipedia", "https://en.wikipedia.org/wiki/Sai_Baba_of_Shirdi")
            ),
            categories = listOf(TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("mumbai_siddhivinayak", "ujjain_mahakaleshwar", "somnath_jyotirlinga"),
            relatedStoryIds = listOf("story_sai_baba_kathalu", "story_devi_vishnu_sai"),
            relatedSongIds = listOf("song_bhajan_telugu"),
            relatedMantraIds = listOf("mantra_rama"),
            nearbyDestinations = listOf("Shani Shingnapur", "Trimbakeshwar Jyotirlinga", "Ellora / Grishneshwar"),
            searchKeywords = listOf("shirdi", "sai baba", "samadhi mandir", "dwarkamai", "maharashtra", "షిర్డీ", "సాయిబాబా"),
            popularityRank = 13,
            isFeatured = true
        ),

        // 22. Kashi Vishwanath Temple, Varanasi (Uttar Pradesh — Jyotirlinga)
        TempleRecord(
            templeId = "varanasi_kashi_vishwanath",
            name = "Shri Kashi Vishwanath Temple, Varanasi",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ కాశీ విశ్వనాథ ఆలయం, వారణాసి",
                AppLanguage.ENGLISH to "Shri Kashi Vishwanath Temple, Varanasi",
                AppLanguage.HINDI to "श्री काशी विश्वनाथ ज्योतिर्लिंग मंदिर, वाराणसी",
                AppLanguage.TAMIL to "காசி விசுவநாதர் கோயில், வாரணாசி",
                AppLanguage.KANNADA to "ಶ್ರೀ ಕಾಶಿ ವಿಶ್ವನಾಥ ದೇವಸ್ಥಾನ, ವಾರಣಾಸಿ",
                AppLanguage.MALAYALAM to "കാശി വിശ്വനാഥ ക്ഷേത്രം, വാരണാസി"
            ),
            mainDeity = "Shri Kashi Vishwanath (Lord Shiva — Jyotirlinga)",
            mainDeityTelugu = "శ్రీ కాశీ విశ్వనాథ స్వామి (జ్యోతిర్లింగం)",
            mainDeityKey = "shiva",
            otherDeities = listOf("Goddess Annapurna (adjacent)", "Goddess Vishalakshi (Shakti Peetha nearby)", "Kalabhairava"),
            tradition = "Shaiva (Dwadasha Jyotirlinga)",
            state = "Uttar Pradesh",
            district = "Varanasi",
            city = "Varanasi (Kashi)",
            country = "India",
            completeAddress = "Lahori Tola, Vishwanath Gali, Varanasi, Uttar Pradesh 221001, India",
            latitude = 25.3109,
            longitude = 83.0107,
            introduction = mapOf(
                AppLanguage.TELUGU to "పవిత్ర గంగానది పశ్చిమ ఒడ్డున ఉన్న శ్రీ కాశీ విశ్వనాథ ఆలయం ద్వాదశ జ్యోతిర్లింగాలలో అత్యంత ప్రముఖమైనది మరియు మోక్షపురి కాశీకి ఆధ్యాత్మిక హృదయం.",
                AppLanguage.ENGLISH to "Standing near the western bank of the sacred Ganga in Varanasi, Shri Kashi Vishwanath is one of the twelve Jyotirlingas and one of the holiest pilgrimage destinations in Hinduism."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Varanasi's Vishwanath shrine is attested in ancient Puranic texts and historical accounts for millennia; after multiple historical destructions and rebuildings, the present temple was built in 1780 CE by Maharani Ahilyabai Holkar of Indore.",
                originSummaryTelugu = "వేలాది ఏళ్ళ చరిత్ర కలిగిన కాశీ విశ్వనాథ క్షేత్రంలో ప్రస్తుత ఆలయాన్ని 1780లో ఇండోర్ రాణి అహల్యాబాయి హోల్కర్ నిర్మించారు.",
                historicalEvidenceEnglish = "Historical records document repeated destructions and reconstructions of the Vishwanath temple across medieval centuries (including 1194 CE, 15th c., and 1669 CE under Aurangzeb). The present stone Nagara temple was commissioned in 1780 CE by Maratha queen Maharani Ahilyabai Holkar of Indore. In 1835–1839 CE, Maharaja Ranjit Singh of Punjab donated ~800–1,000 kg of gold to plate its spires. The Kashi Vishwanath Dham Corridor linking the temple directly to Lalita Ghat on the Ganga was inaugurated in December 2021.",
                historicalEvidenceTelugu = "మధ్యయుగాలలో అనేక దాడుల అనంతరం 1780లో మరాఠా రాణి అహల్యాబాయి హోల్కర్ ప్రస్తుత ఆలయాన్ని నిర్మించారు. 1835లో మహారాజా రంజిత్ సింగ్ బంగారు గోపురాలకు బంగారం సమర్పించారు. 2021లో కాశీ విశ్వనాథ ధామ్ కారిడార్ ప్రారంభమైంది.",
                traditionalBeliefsEnglish = "Revered as the eternal city of Shiva (Avimukta Kshetra) where darshan of Vishwanath and a dip in the Ganga confer spiritual liberation (Moksha).",
                traditionalBeliefsTelugu = "అవిముక్త క్షేత్రమైన కాశీలో విశ్వనాథ దర్శనం మరియు గంగాస్నానం మోక్షప్రదమని భక్తుల విశ్వాసం.",
                sthalaPuranamEnglish = "According to the Shiva Purana and Kashi Khanda (Skanda Purana), Lord Shiva manifested here as an infinite pillar of light (Jyotirlinga) piercing the cosmos to demonstrate the boundless nature of the Supreme Reality.",
                sthalaPuranamTelugu = "శివపురాణం మరియు కాశీఖండం ప్రకారం, పరమశివుడు ఇక్కడ అనంత జ్యోతిర్లింగంగా ఆవిర్భవించారు.",
                documentedDynasties = listOf("Gahadavalas (earlier shrines)", "Holkar Dynasty of Indore (Ahilyabai Holkar, 1780)", "Sikh Empire Gold Endowment (Maharaja Ranjit Singh, 1835)", "Kashi Vishwanath Temple Trust"),
                historicalMilestones = listOf(
                    "Ancient–Medieval Era: Repeatedly celebrated in Sanskrit texts; rebuilt after historic destructions.",
                    "1780 CE: Current temple structure built by Maharani Ahilyabai Holkar.",
                    "1835–1839 CE: Gold plating of spires funded by Maharaja Ranjit Singh.",
                    "Dec 2021 CE: Inauguration of the Kashi Vishwanath Dham Corridor connecting directly to the Ganga."
                ),
                culturalSignificanceEnglish = "Focal point of Indian philosophy, Sanskrit scholarship, classical music, and pan-Indian pilgrimage for millennia.",
                culturalSignificanceTelugu = "భారతీయ వేదాంతం, సంస్కృత విద్య మరియు ఆధ్యాత్మిక సంస్కృతికి వేలాది ఏళ్ళుగా కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the twelve Jyotirlingas and paired traditionally with Rameswaram in the pan-India pilgrimage.",
                AppLanguage.TELUGU to "ద్వాదశ జ్యోతిర్లింగాలలో అత్యంత ప్రముఖమైన మోక్ష క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "North Indian Nagara Temple Architecture (Holkar Period) & Modern Heritage Corridor",
                gopuramDetails = "Gold-plated spires (Shikharas) donated by Maharaja Ranjit Singh.",
                mandapams = "Expanded Kashi Vishwanath Dham courtyard, Yagyashala, museum, and riverfront corridor to Lalita Ghat.",
                garbhagriha = "Silver-lined sanctum enshrining the dark stone Vishwanath Jyotirlinga seated in a silver altar.",
                sculptures = "Carved sandstone pillars, statues of Ahilyabai Holkar and Adi Shankaracharya in the corridor.",
                inscriptions = "Historical trust records and commemorative plaques.",
                uniqueFeatures = "Direct sacred corridor linking the sanctum to the Ganga ghats."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri", "Shravan Month Mondays", "Dev Deepawali", "Rangbhari Ekadashi"),
                brahmotsavamInfo = "Maha Shivaratri and Shravan Mondays draw lakhs of Kanwariyas and pilgrims.",
                dailyPujaOverview = "Five iconic aartis: Mangala Aarti, Bhog Aarti, Saptarishi Aarti, Shringar Bhog Aarti, and Shayan Aarti.",
                aartiInfo = "Pre-dawn Mangala Aarti and evening Saptarishi Aarti (performed by seven priests in unison).",
                traditionalRituals = "Offering Ganga Jal and Bilva leaves to the Jyotirlinga; visiting Annapurna and Vishalakshi temples.",
                festivalHistoryNote = "Saptarishi Aarti follows centuries-old Vedic chanting traditions."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily from pre-dawn Mangala Aarti through night Shayan Aarti; confirm schedules on shrikashivishwanath.org.",
                darshanTimings = "General Darshan and online-booked Sugam Darshan / Aarti tickets.",
                sevaDetails = "Mangala Aarti, Saptarishi Aarti, and Rudrabhishekam via official trust website.",
                ticketBookingInfo = "Book strictly via official portal (shrikashivishwanath.org).",
                dressCode = "Modest traditional attire recommended; mandatory for certain Garbhagriha/Sparsha sevas.",
                contactInfo = "Verify helpline via shrikashivishwanath.org.",
                officialWebsite = "https://shrikashivishwanath.org",
                bookingUrl = "https://shrikashivishwanath.org",
                accessibilityInfo = "Escalators, wheelchairs, and battery carts available along Kashi Vishwanath Dham Corridor.",
                nearbyFacilities = "Free cloakrooms (phones/electronics restricted inside), Dashashwamedh & Lalita Ghats, Varanasi Junction (~4 km)."
            ),
            wikimediaCommonsCategory = "Kashi Vishwanath Temple",
            wikipediaPageTitle = "Kashi_Vishwanath_Temple",
            references = listOf(
                TempleReference("Shri Kashi Vishwanath Temple Trust Official Portal", "UP Government Trust", "https://shrikashivishwanath.org"),
                TempleReference("Kashi Vishwanath Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Kashi_Vishwanath_Temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.JYOTIRLINGA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.JYOTIRLINGAS_12, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("rameswaram_ramanathaswamy", "ujjain_mahakaleshwar", "ayodhya_ram_janmabhoomi"),
            relatedStoryIds = listOf("story_shiva_puranam"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva", "mantra_mrityunjaya"),
            nearbyDestinations = listOf("Dashashwamedh Ghat (Ganga Aarti)", "Annapurna Devi Temple", "Vishalakshi Shakti Peetha"),
            searchKeywords = listOf("kashi", "varanasi", "vishwanath", "banaras", "jyotirlinga", "కాశీ", "విశ్వనాథ"),
            popularityRank = 4,
            isFeatured = true
        ),

        // 23. Shri Ram Janmabhoomi Mandir, Ayodhya (Uttar Pradesh)
        TempleRecord(
            templeId = "ayodhya_ram_janmabhoomi",
            name = "Shri Ram Janmabhoomi Mandir, Ayodhya",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ రామ జన్మభూమి మందిరం, అయోధ్య",
                AppLanguage.ENGLISH to "Shri Ram Janmabhoomi Mandir, Ayodhya",
                AppLanguage.HINDI to "श्री राम जन्मभूमि मंदिर, अयोध्या",
                AppLanguage.TAMIL to "அயோத்தி ராமர் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ರಾಮ ಜನ್ಮಭೂಮಿ ಮಂದಿರ, ಅಯೋಧ್ಯೆ",
                AppLanguage.MALAYALAM to "അയോധ്യ രാമക്ഷേത്രം"
            ),
            mainDeity = "Shri Ram Lalla (Child Form of Lord Rama)",
            mainDeityTelugu = "శ్రీ బాల రాముడు (రామలల్లా)",
            mainDeityKey = "rama",
            otherDeities = listOf("Hanuman Garhi (nearby)", "Kanak Bhawan (nearby)", "Surya, Shiva, Devi, Ganesha perimeter shrines"),
            tradition = "Vaishnava / Ramanandi & Pan-Hindu Ramabhakti",
            state = "Uttar Pradesh",
            district = "Ayodhya",
            city = "Ayodhya",
            country = "India",
            completeAddress = "Ramkot, Ayodhya, Uttar Pradesh 224123, India",
            latitude = 26.7956,
            longitude = 82.1944,
            introduction = mapOf(
                AppLanguage.TELUGU to "సరయూ నది తీరాన ఉన్న అయోధ్యలో నగర శిల్ప శైలిలో నిర్మితమై 2024 జనవరి 22న ప్రాణప్రతిష్ఠ జరిగిన శ్రీ రామ జన్మభూమి మందిరం.",
                AppLanguage.ENGLISH to "Constructed in traditional Nagara sandstone architecture in Ayodhya along the Sarayu River, Shri Ram Janmabhoomi Mandir was consecrated on 22 January 2024 as the grand shrine of Shri Ram Lalla."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Ayodhya (Saketa) is an ancient city documented in archaeological, literary, and epic traditions; following the November 2019 Supreme Court of India verdict, the present Nagara temple was built by Shri Ram Janmabhoomi Teerth Kshetra Trust and consecrated on 22 January 2024.",
                originSummaryTelugu = "ప్రాచీన అయోధ్య (సాకేత) నగరంలో 2019 నవంబర్ సుప్రీంకోర్టు తీర్పు అనంతరం శ్రీ రామ జన్మభూమి తీర్థ క్షేత్ర ట్రస్ట్ నిర్మించిన ఈ భవ్య మందిరానికి 2024 జనవరి 22న ప్రాణప్రతిష్ఠ జరిగింది.",
                historicalEvidenceEnglish = "Following the unanimous Supreme Court of India judgment in November 2019, the Shri Ram Janmabhoomi Teerth Kshetra Trust was established in February 2020. Designed by chief architect Chandrakant Sompura in traditional Nagara style using pink Bansi Paharpur sandstone from Rajasthan and granite plinths without structural iron/steel, the Pran Pratishtha of the 51-inch Krishna Shila idol sculpted by Arun Yogiraj took place on 22 January 2024.",
                historicalEvidenceTelugu = "నవంబర్ 2019 సుప్రీంకోర్టు తీర్పు అనంతరం ఫిబ్రవరి 2020లో ట్రస్ట్ ఏర్పడింది. వాస్తుశిల్పి చంద్రకాంత్ సోంపురా రూపొందించిన నగర శైలి డిజైన్‌తో ఇనుము వాడకుండా రాజస్థాన్ పింక్ సాండ్‌స్టోన్‌తో నిర్మించారు. శిల్పి అరుణ్ యోగిరాజ్ చెక్కిన కృష్ణశిలా బాలరాముని విగ్రహానికి 22 జనవరి 2024న ప్రాణప్రతిష్ఠ జరిగింది.",
                traditionalBeliefsEnglish = "Revered by Hindus worldwide as the sacred birthplace of Maryada Purushottama Lord Rama and one of the seven Moksha-giving cities (Sapta Puri).",
                traditionalBeliefsTelugu = "మర్యాద పురుషోత్తముడైన శ్రీరాముని జన్మస్థలంగా మరియు సప్త మోక్షపురులలో ప్రథమమైనదిగా పూజింపబడుతుంది.",
                sthalaPuranamEnglish = "Celebrated in Valmiki's Ramayana and Tulsidas's Ramcharitmanas as the radiant capital of Kosala ruled by the Ikshvaku dynasty along the banks of the Sarayu River.",
                sthalaPuranamTelugu = "వాల్మీకి రామాయణం ప్రకారం ఇక్ష్వాకు వంశీయుల రాజధానిగా, సరయూ తీరంలో వెలసిన పవిత్ర అయోధ్య.",
                documentedDynasties = listOf("Ancient Kosala / Ikshvaku literary tradition", "Shri Ram Janmabhoomi Teerth Kshetra Trust (2020–present)"),
                historicalMilestones = listOf(
                    "Nov 2019 CE: Supreme Court of India judgment establishing the temple trust framework.",
                    "5 Aug 2020 CE: Bhoomi Pujan (foundation ceremony).",
                    "22 Jan 2024 CE: Pran Pratishtha consecration of Shri Ram Lalla."
                ),
                culturalSignificanceEnglish = "A major contemporary monument of traditional Indian Nagara temple engineering and stone carving.",
                culturalSignificanceTelugu = "ఆధునిక కాలంలో సంప్రదాయ భారతీయ నగర ఆలయ వాస్తు మరియు శిల్పకళకు మహా నిదర్శనం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Foremost among the Sapta Puris (seven sacred cities) and the spiritual center of Ramabhakti.",
                AppLanguage.TELUGU to "సప్త మోక్షపురులలో ప్రథమమైనది మరియు రామభక్తికి ప్రధాన కేంద్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Traditional North Indian Nagara Architecture",
                gopuramDetails = "Three-story pink sandstone temple with 161-foot main Shikhara and five mandapas.",
                mandapams = "Nritya, Rang, Sabha, Prarthana, and Kirtan Mandapas supported by 392 carved pillars.",
                garbhagriha = "Octagonal white Makrana marble sanctum enshrining the 51-inch black-granite (Krishna Shila) idol of 5-year-old Ram Lalla.",
                sculptures = "Intricately carved sandstone depictions of deities, Ramayana scenes, and decorative motifs across 392 pillars and 44 doors.",
                inscriptions = "Modern commemorative inscriptions and trust archives.",
                uniqueFeatures = "Constructed without structural steel/iron; engineered optical Surya Tilak mechanism illuminates the deity's forehead on Ram Navami."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Ram Navami (Surya Tilak)", "Deepotsav (Diwali)", "Vivah Panchami", "Sharad Purnima"),
                brahmotsavamInfo = "Ram Navami features the Surya Tilak alignment; Diwali Deepotsav illuminates Sarayu ghats with millions of lamps.",
                dailyPujaOverview = "Shringar Aarti, Bhog Aarti, and Shayan Aarti following Ramanandi/Vaishnava liturgy.",
                aartiInfo = "Free pre-booked passes available for Shringar, Bhog, and Shayan Aarti via official portal.",
                traditionalRituals = "Holy dip in the Sarayu River (Ram Ki Paidi) and visiting Hanuman Garhi before Ram Mandir.",
                festivalHistoryNote = "Ram Navami and Ayodhya Deepotsav draw millions of devotees annually."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily morning to night; confirm current darshan slots on srjbtkshetra.org.",
                darshanTimings = "Free general darshan; optional Sugam Darshan and Aarti passes booked free online.",
                sevaDetails = "Official Sugam Darshan and Aarti slots managed solely by the Trust (no fee for passes).",
                ticketBookingInfo = "Book strictly via official Trust portal (online.srjbtkshetra.org).",
                dressCode = "Modest respectful attire recommended.",
                contactInfo = "Verify helpline via srjbtkshetra.org.",
                officialWebsite = "https://srjbtkshetra.org",
                bookingUrl = "https://online.srjbtkshetra.org",
                accessibilityInfo = "Ramps, lifts, and free wheelchairs provided by the Trust for elderly and differently-abled pilgrims.",
                nearbyFacilities = "Free pilgrim locker facilities (phones prohibited inside), Ayodhya Dham Junction (~2 km), Maharishi Valmiki International Airport (~10 km)."
            ),
            wikimediaCommonsCategory = "Ram Mandir, Ayodhya",
            wikipediaPageTitle = "Ram_Mandir",
            references = listOf(
                TempleReference("Shri Ram Janmabhoomi Teerth Kshetra Official Portal", "Temple Trust", "https://srjbtkshetra.org"),
                TempleReference("Ram Mandir, Ayodhya", "Wikipedia", "https://en.wikipedia.org/wiki/Ram_Mandir")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("bhadrachalam_sitaramachandra", "varanasi_kashi_vishwanath", "badrinath_temple"),
            relatedStoryIds = listOf("story_ramayanam", "story_hanuman_charitra"),
            relatedSongIds = listOf("song_rama_bhajan", "song_tyagaraja_1"),
            relatedMantraIds = listOf("mantra_rama"),
            nearbyDestinations = listOf("Hanuman Garhi", "Kanak Bhawan", "Ram Ki Paidi (Sarayu Ghat)"),
            searchKeywords = listOf("ayodhya", "ram mandir", "ram lalla", "ram janmabhoomi", "అయోధ్య", "రామ మందిరం"),
            popularityRank = 3,
            isFeatured = true,
            isNewlyAdded = true
        ),

        // 24. Somnath Jyotirlinga (Gujarat)
        TempleRecord(
            templeId = "somnath_jyotirlinga",
            name = "Shree Somnath Jyotirlinga Temple, Prabhas Patan",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ సోమనాథ జ్యోతిర్లింగ ఆలయం, గుజరాత్",
                AppLanguage.ENGLISH to "Shree Somnath Jyotirlinga Temple, Prabhas Patan",
                AppLanguage.HINDI to "श्री सोमनाथ ज्योतिर्लिंग मंदिर, गुजरात",
                AppLanguage.TAMIL to "சோமநாதர் ஜோதிர்லிங்க கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಸೋಮನಾಥ ಜ್ಯೋತಿರ್ಲಿಂಗ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "സോമനാഥ ജ്യോതിർലിംഗ ക്ഷേത്രം"
            ),
            mainDeity = "Shree Somnath Mahadev (Lord Shiva — First Jyotirlinga)",
            mainDeityTelugu = "శ్రీ సోమనాథ స్వామి (ప్రథమ జ్యోతిర్లింగం)",
            mainDeityKey = "shiva",
            otherDeities = listOf("Parvati", "Ganesha", "Nandi", "Ahilyabai Holkar Old Somnath Shrine nearby"),
            tradition = "Shaiva (First of the 12 Jyotirlingas)",
            state = "Gujarat",
            district = "Gir Somnath",
            city = "Prabhas Patan (Veraval)",
            country = "India",
            completeAddress = "Somnath Mandir Road, Prabhas Patan, Veraval, Gujarat 362268, India",
            latitude = 20.8880,
            longitude = 70.4012,
            introduction = mapOf(
                AppLanguage.TELUGU to "అరేబియా సముద్ర తీరంలో ఉన్న గుజరాత్‌లోని శ్రీ సోమనాథ ఆలయం ద్వాదశ జ్యోతిర్లింగాలలో ప్రథమమైనదిగా కీర్తించబడింది.",
                AppLanguage.ENGLISH to "Rising majestically on the Arabian Sea coast at Prabhas Patan in Gujarat, Shree Somnath is revered as the first of the twelve Jyotirlingas and a timeless symbol of cultural resilience."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Archaeological excavations confirm successive historic temples on this coastal site from the early medieval period; rebuilt numerous times after raids, the present Chalukya (Maru-Gurjara) stone temple was consecrated in May 1951.",
                originSummaryTelugu = "పురావస్తు తవ్వకాల ప్రకారం శతాబ్దాలుగా అనేకసార్లు పునర్నిర్మించబడిన ఈ ఆలయం ప్రస్తుత రూపంలో 1951 మే నెలలో పునఃప్రతిష్ఠ చేయబడింది.",
                historicalEvidenceEnglish = "Historical chronicles and excavations document medieval Chaulukya (Solanki) reconstructions by Bhima I (11th c.) and Kumarapala (12th c.) following the 1026 CE raid of Mahmud of Ghazni, and subsequent rebuilds after later raids. In 1783 CE, Maharani Ahilyabai Holkar built a nearby shrine. After Indian independence, Sardar Vallabhbhai Patel championed reconstruction in traditional Maru-Gurjara (Chalukya) style; President Dr. Rajendra Prasad presided over the Pran Pratishtha on 11 May 1951.",
                historicalEvidenceTelugu = "మధ్యయుగాలలో అనేక దాడుల అనంతరం సోలంకి రాజులు మరియు 1783లో అహల్యాబాయి హోల్కర్ ఆలయాలను పునర్నిర్మించారు. స్వాతంత్ర్యానంతరం సర్దార్ వల్లభాయ్ పటేల్ సంకల్పంతో మారు-గుర్జర శైలిలో నిర్మించిన ప్రస్తుత ఆలయానికి 11 మే 1951న రాష్ట్రపతి డా. రాజేంద్ర ప్రసాద్ ప్రాణప్రతిష్ఠ చేశారు.",
                traditionalBeliefsEnglish = "Revered in the Dwadasha Jyotirlinga Stotram as 'Saurashtre Somanatham Cha'—the foremost Jyotirlinga.",
                traditionalBeliefsTelugu = "'సౌరాష్ట్రే సోమనాథం చ' అంటూ ద్వాదశ జ్యోతిర్లింగ స్తోత్రంలో ప్రథమంగా స్తుతించబడే క్షేత్రం.",
                sthalaPuranamEnglish = "According to the Shiva Purana, the Moon God (Soma/Chandra) performed intense penance to Shiva at Prabhas Tirtha to regain his waning lustre from Daksha's curse, giving the deity the name Somnath (Lord of Soma).",
                sthalaPuranamTelugu = "శివపురాణం ప్రకారం, దక్షుని శాపం నుండి విముక్తి కోసం చంద్రుడు (సోముడు) ఇక్కడ శివుని ఆరాధించి కాంతిని తిరిగి పొందాడు కనుక సోమనాథుడు అని పేరు వచ్చింది.",
                documentedDynasties = listOf("Maitrakas of Vallabhi", "Gurjara-Pratiharas", "Chaulukyas (Solankis — Bhima I, Kumarapala)", "Ahilyabai Holkar (Old Shrine, 1783)", "Shree Somnath Trust (1951 Reconstruction)"),
                historicalMilestones = listOf(
                    "1026 CE: Historic raid by Mahmud of Ghazni; rebuilt by Solanki rulers Bhima I and Kumarapala.",
                    "1783 CE: Old Somnath shrine built nearby by Maharani Ahilyabai Holkar.",
                    "11 May 1951 CE: Consecration of present Maru-Gurjara stone temple initiated by Sardar Patel."
                ),
                culturalSignificanceEnglish = "Icon of India's architectural continuity and the famous Baan Stambh pillar pointing uninterrupted across the ocean to the South Pole.",
                culturalSignificanceTelugu = "భారతీయ సాంస్కృతిక పునరుజ్జీవనానికి ప్రతీక; దక్షిణ ధ్రువం వరకు భూభాగం లేని బాణస్తంభం ఇక్కడి ప్రత్యేకత."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "First of the twelve Jyotirlingas situated at the Triveni Sangam of Hiran, Kapila, and Saraswati rivers.",
                AppLanguage.TELUGU to "ద్వాదశ జ్యోతిర్లింగాలలో ప్రథమ జ్యోతిర్లింగ క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chaulukya / Maru-Gurjara (Kailash Mahameru Prasad) Architecture",
                gopuramDetails = "155-foot sculpted Shikhara topped with a 10-ton Kalasha and 27-foot flagstaff.",
                mandapams = "Carved Sabhamandapa and Nrityamandapa overlooking the Arabian Sea.",
                garbhagriha = "Sanctum housing the sacred Somnath Jyotirlinga.",
                sculptures = "Richly carved beige sandstone walls depicting Shaiva iconography and celestial figures.",
                inscriptions = "Sanskrit inscription on the coastal Baan Stambh (Arrow Pillar).",
                uniqueFeatures = "Baan Stambh facing the Arabian Sea notes an uninterrupted sea line all the way to Antarctica."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Maha Shivaratri", "Shravan Month", "Kartik Purnima Fair", "Navaratri"),
                brahmotsavamInfo = "Kartik Purnima Fair and Maha Shivaratri feature nightly devotional lighting and cultural performances.",
                dailyPujaOverview = "Morning, midday, and evening Aartis alongside Rudrabhishekam and Dhwaja Puja.",
                aartiInfo = "Three daily aartis plus evening Sound & Light show narrating Somnath's history.",
                traditionalRituals = "Dhwaja Arohan (flag hoisting) and darshan at nearby Triveni Sangam.",
                festivalHistoryNote = "Kartik Purnima pilgrimage fair at Prabhas Patan is centuries old."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily morning through night; verify current timings on somnath.org.",
                darshanTimings = "Free darshan throughout temple hours.",
                sevaDetails = "Rudrabhishekam, Bilva Puja, and Dhwaja Puja via official Trust portal.",
                ticketBookingInfo = "Shree Somnath Trust official portal (somnath.org).",
                dressCode = "Modest respectful attire recommended.",
                contactInfo = "Verify helpline via somnath.org.",
                officialWebsite = "https://somnath.org",
                bookingUrl = "https://somnath.org",
                accessibilityInfo = "Wheelchairs, ramps, and golf-cart transport available for elderly visitors.",
                nearbyFacilities = "Trust guest houses, Veraval railway station (~7 km), Somnath railway station (~1 km)."
            ),
            wikimediaCommonsCategory = "Somnath Temple",
            wikipediaPageTitle = "Somnath_temple",
            references = listOf(
                TempleReference("Shree Somnath Trust Official Portal", "Shree Somnath Trust", "https://somnath.org"),
                TempleReference("Somnath Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Somnath_temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.JYOTIRLINGA, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.JYOTIRLINGAS_12, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("dwarka_dwarkadhish", "ujjain_mahakaleshwar", "varanasi_kashi_vishwanath"),
            relatedStoryIds = listOf("story_shiva_puranam"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva", "mantra_mrityunjaya"),
            nearbyDestinations = listOf("Bhalka Tirtha", "Triveni Sangam Prabhas Patan", "Gir National Park"),
            searchKeywords = listOf("somnath", "jyotirlinga", "gujarat", "prabhas patan", "సోమనాథ", "జ్యోతిర్లింగం"),
            popularityRank = 6,
            isFeatured = true
        ),

        // 25. Dwarkadhish Temple, Dwarka (Gujarat — Char Dham + Divya Desam)
        TempleRecord(
            templeId = "dwarka_dwarkadhish",
            name = "Shree Dwarkadhish Temple (Jagat Mandir), Dwarka",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ ద్వారకాధీశ ఆలయం (జగత్ మందిరం), ద్వారక",
                AppLanguage.ENGLISH to "Shree Dwarkadhish Temple (Jagat Mandir), Dwarka",
                AppLanguage.HINDI to "श्री द्वारकाधीश मंदिर, द्वारका",
                AppLanguage.TAMIL to "துவாரகாதீசர் கோயில், துவாரகை",
                AppLanguage.KANNADA to "ಶ್ರೀ ದ್ವಾರಕಾಧೀಶ ದೇವಸ್ಥಾನ, ದ್ವಾರಕಾ",
                AppLanguage.MALAYALAM to "ദ്വാരകാധീശ ക്ഷേത്രം, ദ്വാരക"
            ),
            mainDeity = "Shree Dwarkadhish (Lord Krishna)",
            mainDeityTelugu = "శ్రీ ద్వారకాధీశుడు (శ్రీకృష్ణుడు)",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Rukmini Devi (separate shrine)", "Devaki", "Balarama", "Pradyumna", "Trivikrama"),
            tradition = "Vaishnava (Char Dham + 108 Divya Desam + Pushtimarg)",
            state = "Gujarat",
            district = "Devbhumi Dwarka",
            city = "Dwarka",
            country = "India",
            completeAddress = "Dwarka, Devbhumi Dwarka District, Gujarat 361335, India",
            latitude = 22.2376,
            longitude = 68.9674,
            introduction = mapOf(
                AppLanguage.TELUGU to "గోమతీ నది మరియు అరేబియా సముద్ర సంగమ తీరాన ఉన్న ద్వారకాధీశ ఆలయం పశ్చిమ చార్ ధామ్, సప్త మోక్షపురి మరియు 108 దివ్య దేశాలలో ఒకటి.",
                AppLanguage.ENGLISH to "Rising five stories atop 72 carved limestone pillars at the confluence of the Gomti River and the Arabian Sea, Shree Dwarkadhish Temple is the western shrine of the pan-India Char Dham and one of the 108 Divya Desams."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Archaeological excavations by ASI & Deccan College confirmed multi-layered settlement at Dwarka; the standing limestone Chalukya-style Jagat Mandir dates largely to the 15th–16th centuries CE.",
                originSummaryTelugu = "పురావస్తు ఆధారాలతో కూడిన ప్రాచీన ద్వారకలో ప్రస్తుత ఐదు అంతస్తుల చాళుక్య శైలి జగత్ మందిరం ప్రధానంగా 15–16వ శతాబ్దాలలో నిర్మితమైంది.",
                historicalEvidenceEnglish = "Archaeological investigations (ASI / S.R. Rao) documented historic habitation layers and earlier temple foundations beneath modern Dwarka. The present towering five-storied limestone structure (Jagat Mandir) in Chaulukya style dates primarily to the 15th–16th centuries CE, with 18th–19th century additions and ASI conservation. Adi Shankaracharya established the western Sharada Peetha matha adjacent to the temple.",
                historicalEvidenceTelugu = "ప్రస్తుత 72 స్తంభాల ఐదు అంతస్తుల సున్నపురాయి ఆలయం 15–16వ శతాబ్దాల చాళుక్య శైలిలో నిర్మితమైంది. ఆది శంకరాచార్యులు స్థాపించిన పశ్చిమ శారదా పీఠం ఇక్కడే ఉంది.",
                traditionalBeliefsEnglish = "Revered as one of the four pan-India Char Dhams, one of the seven Sapta Puris, and a Divya Desam celebrated by the Tamil Alwars.",
                traditionalBeliefsTelugu = "చార్ ధామ్, సప్త మోక్షపురులు మరియు 108 దివ్య దేశాలలో ప్రముఖమైన శ్రీకృష్ణ క్షేత్రం.",
                sthalaPuranamEnglish = "According to the Mahabharata and Bhagavata Purana, Lord Krishna founded the coastal kingdom of Dwaravati; tradition attributes the original shrine on this spot to Krishna's great-grandson Vajranabha.",
                sthalaPuranamTelugu = "మహాభారతం మరియు భాగవతం ప్రకారం శ్రీకృష్ణుడు నిర్మించిన ద్వారకానగరంలో ఆయన మునిమనవడు వజ్రనాభుడు తొలి ఆలయాన్ని నిర్మించాడని స్థలపురాణం.",
                documentedDynasties = listOf("Chaulukya / Maru-Gurjara Tradition", "Waghela / Jadeja Regional Patrons", "ASI Protected Heritage & Devsthan Samiti"),
                historicalMilestones = listOf(
                    "8th–9th c. CE: Celebrated in Alwar Divya Prabandham; Sharada Peetha founded by Adi Shankaracharya.",
                    "15th–16th c. CE: Construction of current five-story limestone Jagat Mandir.",
                    "20th c. CE: Archaeological excavations by ASI and marine surveys off Dwarka coast."
                ),
                culturalSignificanceEnglish = "Iconic 52-yard multicolored Dhwaja (sacred flag) changed multiple times daily atop the 78-meter spire.",
                culturalSignificanceTelugu = "78 మీటర్ల శిఖరంపై రోజుకు ఐదుసార్లు మార్చే 52 గజాల ధ్వజపతాకం ఇక్కడి ప్రత్యేక ఆకర్షణ."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Western Char Dham, Sapta Puri, and 108 Divya Desam (Thiruvaragai) dedicated to Lord Krishna.",
                AppLanguage.TELUGU to "పశ్చిమ చార్ ధామ్, సప్తపురి మరియు దివ్య దేశం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Chaulukya / Maru-Gurjara Limestone Architecture",
                gopuramDetails = "78.3-meter sculpted Shikhara flying the famous 52-yard triangular Dhwaja.",
                mandapams = "Five-story Ladva Mandapa (Sabhamandapa) supported by 72 intricately carved stone pillars.",
                garbhagriha = "Sanctum enshrining four-armed black stone Shree Dwarkadhish (Trivikrama form).",
                sculptures = "Richly carved limestone friezes, Swarga Dwar (56 steps from Gomti River), and Moksha Dwar gateways.",
                inscriptions = "Historical Gujarati and Sanskrit donor inscriptions.",
                uniqueFeatures = "Two symbolic gates—Moksha Dwar (north entrance) and Swarga Dwar (south 56-step entrance facing Gomti Ghat)."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Sri Krishna Janmashtami", "Holi / Fuldol Utsav", "Annakut (Diwali)", "Sharad Purnima"),
                brahmotsavamInfo = "Janmashtami draws hundreds of thousands of devotees with midnight Krishna Janmotsav celebrations.",
                dailyPujaOverview = "Follows Pushtimarg-inspired darshan cycles: Mangala, Shringar, Rajbhog, Uthapan, Sandhya, and Shayan.",
                aartiInfo = "Multiple daily aartis corresponding to each Darshan Jhanki.",
                traditionalRituals = "Sponsoring and parading the sacred 52-yard Dhwaja flag before hoisting.",
                festivalHistoryNote = "Janmashtami and Dhwaja hoisting traditions span centuries."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning and evening in distinct Darshan slots (closed midday); confirm on dwarkadhish.org.",
                darshanTimings = "Scheduled Jhanki darshans from Mangala through Shayan.",
                sevaDetails = "Dhwaja Seva, Manorath, and Bhog bookings through temple administration.",
                ticketBookingInfo = "Official portal (dwarkadhish.org).",
                dressCode = "Modest traditional attire recommended.",
                contactInfo = "Verify helpline via dwarkadhish.org.",
                officialWebsite = "https://www.dwarkadhish.org",
                bookingUrl = "https://www.dwarkadhish.org",
                accessibilityInfo = "Moksha Dwar entrance has gentler access compared to 56-step Swarga Dwar; wheelchairs assisted.",
                nearbyFacilities = "Gomti Ghat, Sudama Setu pedestrian bridge, Dwarka railway station (~2 km), Bet Dwarka ferry nearby."
            ),
            wikimediaCommonsCategory = "Dwarkadhish Temple",
            wikipediaPageTitle = "Dwarkadhish_Temple",
            references = listOf(
                TempleReference("Shree Dwarkadhish Temple Official Portal", "Temple Trust / Gujarat Government", "https://www.dwarkadhish.org"),
                TempleReference("Dwarkadhish Temple", "ASI / Wikipedia", "https://en.wikipedia.org/wiki/Dwarkadhish_Temple")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.CHAR_DHAM, TempleCategory.DIVYA_DESAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.CHAR_DHAM, TempleCollectionType.DIVYA_DESAMS_108, TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("somnath_jyotirlinga", "badrinath_temple", "puri_jagannath"),
            relatedStoryIds = listOf("story_krishna_leelalu", "story_bhagavatam", "story_mahabharatam"),
            relatedSongIds = listOf("song_krishna_bhajan"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Nageshwar Jyotirlinga", "Bet Dwarka", "Rukmini Devi Temple"),
            searchKeywords = listOf("dwarka", "dwarkadhish", "krishna", "char dham", "divya desam", "ద్వారక"),
            popularityRank = 9,
            isFeatured = true
        ),

        // 26. Brahma Temple, Pushkar (Rajasthan)
        TempleRecord(
            templeId = "pushkar_brahma",
            name = "Jagatpita Brahma Mandir, Pushkar",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "జగత్పిత బ్రహ్మ ఆలయం, పుష్కర్",
                AppLanguage.ENGLISH to "Jagatpita Brahma Mandir, Pushkar",
                AppLanguage.HINDI to "जगतपिता ब्रह्मा मंदिर, पुष्कर",
                AppLanguage.TAMIL to "புஷ்கர் பிரம்மா கோயில்",
                AppLanguage.KANNADA to "ಜಗತ್ಪಿತ ಬ್ರಹ್ಮ ದೇವಸ್ಥಾನ, ಪುಷ್ಕರ್",
                AppLanguage.MALAYALAM to "പുഷ്കർ ബ്രഹ്മ ക്ഷേത്രം"
            ),
            mainDeity = "Lord Brahma (Chaturmukha) & Goddess Gayatri",
            mainDeityTelugu = "శ్రీ చతుర్ముఖ బ్రహ్మదేవుడు & గాయత్రీ మాత",
            mainDeityKey = "brahma",
            otherDeities = listOf("Goddess Gayatri", "Surya", "Indra", "Savitri (hilltop shrine nearby)"),
            tradition = "Vedic / Smarta Hindu Pilgrimage (Tirtha-Raj Pushkar)",
            state = "Rajasthan",
            district = "Ajmer",
            city = "Pushkar",
            country = "India",
            completeAddress = "Brahma Temple Road, Pushkar, Ajmer District, Rajasthan 305022, India",
            latitude = 26.4872,
            longitude = 74.5471,
            introduction = mapOf(
                AppLanguage.TELUGU to "రాజస్థాన్‌లోని పవిత్ర పుష్కర్ సరోవరం ఒడ్డున ఉన్న జగత్పిత బ్రహ్మ ఆలయం ప్రపంచంలోనే బ్రహ్మదేవునికి అంకితమైన అతి అరుదైన మరియు అత్యంత ప్రసిద్ధ ఆలయం.",
                AppLanguage.ENGLISH to "Situated near sacred Pushkar Lake in Rajasthan, Jagatpita Brahma Mandir is the most famous of the very few temples in the world dedicated primarily to Lord Brahma, the Creator."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Pushkar is praised as a premier Tirtha since epic times; the present marble-and-stone structure dates largely to the 14th century CE with major 19th-century restoration under Maharaja Jawat Raj of Ratlam.",
                originSummaryTelugu = "మహాభారత కాలం నుండి పవిత్ర తీర్థంగా ప్రసిద్ధి చెందిన పుష్కర్‌లో ప్రస్తుత ఆలయం 14వ శతాబ్దం నాటిది కాగా, 19వ శతాబ్దంలో రత్లాం మహారాజు పునరుద్ధరించారు.",
                historicalEvidenceEnglish = "Pushkar Tirtha is referenced in ancient inscriptions (including 2nd c. CE Nasik inscriptions of Ushavadata) and classical Sanskrit literature. While local tradition links an earlier shrine to Adi Shankaracharya's 8th-century renovation, historians date the standing stone-and-marble structure primarily to the 14th century CE, extensively repaired and embellished in 1809 CE by Gokul Parakh (minister of Scindia) and Maharaja Jawat Raj.",
                historicalEvidenceTelugu = "క్రీ.శ. 2వ శతాబ్దపు నాసిక్ శాసనంలో పుష్కర్ తీర్థ ప్రస్తావన ఉంది. ప్రస్తుత నిర్మాణం ప్రధానంగా 14వ శతాబ్దానికి చెందినది కాగా, 1809లో పునరుద్ధరణ జరిగింది.",
                traditionalBeliefsEnglish = "Revered as 'Tirtha-Raj' (King of Pilgrimage Sites) where bathing in Pushkar Lake during Kartik Purnima is considered deeply auspicious.",
                traditionalBeliefsTelugu = "'తీర్థరాజు'గా పిలువబడే పుష్కర్‌లో కార్తీక పౌర్ణమి నాడు సరోవర స్నానం పరమ పవిత్రంగా భావిస్తారు.",
                sthalaPuranamEnglish = "According to the Padma Purana, a lotus petal dropped from Lord Brahma's hand created Pushkar Lake; when Brahma performed a great yajna here with Goddess Gayatri, Goddess Savitri's curse limited Brahma's formal temple worship primarily to Pushkar.",
                sthalaPuranamTelugu = "పద్మపురాణం ప్రకారం బ్రహ్మదేవుని చేతి పద్మం పడిన చోట పుష్కర్ సరోవరం ఏర్పడింది; సావిత్రీ దేవి శాపం కారణంగా బ్రహ్మకు ప్రధాన ఆలయం ఇక్కడ మాత్రమే వెలిసిందని స్థలపురాణం.",
                documentedDynasties = listOf("Gurjara-Pratihara / Regional Rajput Patronage", "Scindia & Ratlam Restorations (19th c.)", "Rajasthan Devasthan Department"),
                historicalMilestones = listOf(
                    "2nd c. CE: Pushkar Tirtha mentioned in Ushavadata's Nasik cave inscription.",
                    "14th c. CE: Reconstruction of core marble-and-stone Brahma temple.",
                    "1809 CE: Major renovation funded by Gokul Parakh."
                ),
                culturalSignificanceEnglish = "Anchored beside the 52 bathing ghats of Pushkar Lake and the globally renowned annual Kartik Purnima Pushkar Fair.",
                culturalSignificanceTelugu = "పుష్కర్ సరోవరంలోని 52 ఘాట్లు మరియు కార్తీక పౌర్ణమి పుష్కర్ మేళాకు ఆధ్యాత్మిక కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the rarest major shrines dedicated to Lord Brahma and traditionally visited alongside Pushkar Lake's 52 ghats.",
                AppLanguage.TELUGU to "బ్రహ్మదేవునికి అంకితమైన అరుదైన మహా పుణ్యక్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "North Indian Marble & Stone Nagara Temple Architecture",
                gopuramDetails = "Distinctive red-painted Shikhara crowned with a Hamsa (swan—Brahma's mount) motif.",
                mandapams = "Marble-stepped entrance corridor embedded with silver coins donated by devotees, pillared Mandapa, and silver tortoise on the floor.",
                garbhagriha = "Sanctum housing the four-headed, four-armed seated marble image of Lord Brahma alongside Goddess Gayatri.",
                sculptures = "Hamsa (swan) motifs, marble Surya idol (uniquely wearing boots), and carved pillared pavilion.",
                inscriptions = "Commemorative silver donor plaques and Rajasthani records.",
                uniqueFeatures = "Rare Chaturmukha Brahma sanctum and distinctive crimson Shikhara."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Kartik Purnima Pushkar Mela", "Makar Sankranti", "Navaratri"),
                brahmotsavamInfo = "Kartik Purnima (October–November) brings massive pilgrimage baths at Pushkar Lake and devotional fairs.",
                dailyPujaOverview = "Morning Mangala Aarti, Sandhya Aarti, and Shayan Aarti conducted by Sanyasi priests.",
                aartiInfo = "Daily sunrise and sunset aartis with bells and Vedic hymns.",
                traditionalRituals = "Holy dip in Pushkar Lake ghats and darshan at Savitri Hill Temple.",
                festivalHistoryNote = "Kartik Purnima baths at Pushkar are documented across centuries of Indian travelogues."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open morning through night (seasonal winter/summer shift); confirm locally.",
                darshanTimings = "Free general darshan; photography inside sanctum prohibited.",
                sevaDetails = "Archana and lake-ghat rituals arranged locally.",
                ticketBookingInfo = "No entry ticket required.",
                dressCode = "Modest attire recommended.",
                contactInfo = "Verify details via Rajasthan Tourism / Ajmer district administration.",
                officialWebsite = "https://www.tourism.rajasthan.gov.in",
                bookingUrl = null,
                accessibilityInfo = "Marble entrance flight of steps; assistance available near entrance.",
                nearbyFacilities = "Pushkar Lake ghats (~200 m), Ajmer railway station (~15 km), Savitri Temple ropeway."
            ),
            wikimediaCommonsCategory = "Brahma Temple, Pushkar",
            wikipediaPageTitle = "Brahma_Temple,_Pushkar",
            references = listOf(
                TempleReference("Pushkar Brahma Temple — Rajasthan Tourism", "Government of Rajasthan", "https://www.tourism.rajasthan.gov.in"),
                TempleReference("Brahma Temple, Pushkar", "Wikipedia", "https://en.wikipedia.org/wiki/Brahma_Temple,_Pushkar")
            ),
            categories = listOf(TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("salasar_balaji", "dwarka_dwarkadhish", "ujjain_mahakaleshwar"),
            relatedStoryIds = listOf("story_vishnu_puranam"),
            relatedSongIds = listOf("song_suprabhatam"),
            relatedMantraIds = listOf("mantra_gayatri"),
            nearbyDestinations = listOf("Pushkar Lake", "Savitri Mata Temple", "Ajmer"),
            searchKeywords = listOf("pushkar", "brahma", "rajasthan", "ajmer", "పుష్కర్", "బ్రహ్మ"),
            popularityRank = 23
        ),

        // 27. Salasar Balaji Hanuman Temple (Rajasthan)
        TempleRecord(
            templeId = "salasar_balaji",
            name = "Salasar Balaji Hanuman Temple, Churu",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "సాలాసర్ బాలాజీ హనుమాన్ ఆలయం, రాజస్థాన్",
                AppLanguage.ENGLISH to "Salasar Balaji Hanuman Temple, Churu",
                AppLanguage.HINDI to "सालासर बालाजी हनुमान मंदिर, राजस्थान",
                AppLanguage.TAMIL to "சாலாசர் பாலாஜி அனுமன் கோயில்",
                AppLanguage.KANNADA to "ಸಾಲಾಸರ್ ಬಾಲಾಜಿ ಹನುಮಾನ್ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "സാലാസർ ബാലാജി ഹനുമാൻ ക്ഷേത്രം"
            ),
            mainDeity = "Shri Salasar Balaji (Lord Hanuman)",
            mainDeityTelugu = "శ్రీ సాలాసర్ బాలాజీ (హనుమాన్)",
            mainDeityKey = "hanuman",
            otherDeities = listOf("Lord Rama Darbar", "Mohandas Maharaj Dhuni"),
            tradition = "Ramanandi / Hanuman Bhakti Tradition",
            state = "Rajasthan",
            district = "Churu",
            city = "Salasar",
            country = "India",
            completeAddress = "Salasar, Sujangarh Tehsil, Churu District, Rajasthan 331506, India",
            latitude = 27.7239,
            longitude = 74.7236,
            introduction = mapOf(
                AppLanguage.TELUGU to "రాజస్థాన్‌లోని చూరు జిల్లాలో 1754లో స్థాపించబడిన సాలాసర్ బాలాజీ ఆలయం గడ్డం మరియు మీసాలతో దర్శనమిచ్చే అరుదైన హనుమాన్ విగ్రహానికి ప్రసిద్ధి.",
                AppLanguage.ENGLISH to "Established in 1754 CE in Churu district of Rajasthan, Salasar Balaji is one of India's most beloved Hanuman pilgrimage shrines, uniquely venerating a round-faced bearded and mustachioed icon of Lord Hanuman."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Founded in 1754 CE (Shravan Shukla Navami, Vikram Samvat 1811) by saint Mohandas Maharaj with patronage from the Thakur of Salasar.",
                originSummaryTelugu = "1754లో (విక్రమ సంవత్ 1811 శ్రావణ శుక్ల నవమి) భక్త మోహన్ దాస్ మహారాజ్ ఈ ఆలయాన్ని ప్రతిష్ఠించారు.",
                historicalEvidenceEnglish = "Local archival and trust chronicles document the temple's founding in 1754 CE by devotee Mohandas Maharaj (whose descendants serve as hereditary Pujaris) and the construction of the original shrine by artisans from Fatehpur with support from Salasar's local rulers. The marble complex and silver-embossed halls were expanded over the 20th–21st centuries.",
                historicalEvidenceTelugu = "ఆలయ రికార్డుల ప్రకారం 1754లో మోహన్ దాస్ మహారాజ్ విగ్రహ ప్రతిష్ఠ చేశారు; ఆయన వంశీయులే నేటికీ పూజారులుగా సేవలు అందిస్తున్నారు.",
                traditionalBeliefsEnglish = "Devotees tie sacred coconuts with red thread (Moli) to the temple's sacred trees as vows and seek courage, protection, and fulfillment of prayers from Salasar Balaji.",
                traditionalBeliefsTelugu = "భక్తులు మొక్కుబడిగా కొబ్బరికాయలను కట్టి, ధైర్యం మరియు శుభాల కోసం బాలాజీని ప్రార్థిస్తారు.",
                sthalaPuranamEnglish = "Devotional chronicles narrate that the sacred stone idol was unearthed by a farmer while plowing in Asota village on a Saturday in 1754 CE and revealed in a dream to Mohandas Maharaj to be consecrated in Salasar.",
                sthalaPuranamTelugu = "1754లో అసోటా గ్రామంలో రైతు నాగలికి దొరికిన హనుమాన్ విగ్రహాన్ని, స్వప్న ఆదేశం మేరకు మోహన్ దాస్ మహారాజ్ సాలాసర్‌లో ప్రతిష్ఠించారని చరిత్ర.",
                documentedDynasties = listOf("Regional Shekhawati / Bikaner Patronage", "Shri Hanuman Seva Samiti, Salasar"),
                historicalMilestones = listOf(
                    "1754 CE (VS 1811): Consecration of Salasar Balaji idol by Mohandas Maharaj.",
                    "1758 CE: Completion of early shrine structure by Fatehpur craftsmen.",
                    "Modern Era: White marble expansion and ornate silver-plated sanctum doors."
                ),
                culturalSignificanceEnglish = "A major center of Hanuman Chalisa and Sundarakanda devotion across Rajasthan, Haryana, Delhi, and northern India.",
                culturalSignificanceTelugu = "హనుమాన్ చాలీసా, సుందరకాండ పారాయణాలకు ఉత్తర భారతదేశంలో ప్రముఖ కేంద్రం."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of India's foremost Hanuman temples—uniquely featuring a bearded, mustachioed icon of Balaji.",
                AppLanguage.TELUGU to "గడ్డం మరియు మీసాలతో హనుమంతుడు దర్శనమిచ్చే అరుదైన ప్రముఖ ఆంజనేయ క్షేత్రం."
            ),
            architecture = TempleArchitectureInfo(
                style = "Rajasthani White Marble & Silver-Embossed Temple Architecture",
                gopuramDetails = "White marble Rajasthani domes and ornate entrance archway.",
                mandapams = "Marble courtyard, Sabhamandapa, and Mohandas Maharaj's perpetual Dhuni pavilion.",
                garbhagriha = "Silver-plated sanctum enshrining the vermilion-anointed (Sindoor) Salasar Balaji idol.",
                sculptures = "Intricate silver repoussé artwork depicting Ramayana scenes on doors and arches.",
                inscriptions = "Hindi and Rajasthani devotional tablets.",
                uniqueFeatures = "Perpetual sacred fire (Dhuni) lit by Mohandas Maharaj and the coconut-tying courtyard."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Chaitra Purnima (Hanuman Jayanti Fair)", "Ashwin Purnima Fair", "Bhadrapada Festival", "Tuesdays & Saturdays"),
                brahmotsavamInfo = "Grand pilgrimage fairs on Chaitra Purnima and Ashwin Purnima draw lakhs of barefoot devotees.",
                dailyPujaOverview = "Mangala Aarti, Bal Bhog, Raj Bhog, Sandhya Aarti, and Shayan Aarti.",
                aartiInfo = "Morning and evening devotional Aartis with continuous Hanuman Chalisa recitation.",
                traditionalRituals = "Offering Churma (sweetened wheat-jaggery prasad), Sawa Mani bhog, and tying vow coconuts.",
                festivalHistoryNote = "Chaitra and Ashwin Purnima fairs have continued for over two centuries."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open daily early morning to night; verify current timings on salasarbalaji.org.",
                darshanTimings = "General queue darshan throughout temple hours.",
                sevaDetails = "Sawa Mani prasad and Archana organized via temple trust/pujari counters.",
                ticketBookingInfo = "No entry fee; check salasarbalaji.org for updates.",
                dressCode = "Modest respectful attire recommended.",
                contactInfo = "Verify helpline via salasarbalaji.org.",
                officialWebsite = "https://www.salasarbalaji.org",
                bookingUrl = null,
                accessibilityInfo = "Marble ramps and wheelchair access available.",
                nearbyFacilities = "Over 100 Dharamshalas, Sujangarh railway station (~24 km), Sikar (~57 km)."
            ),
            wikimediaCommonsCategory = "Salasar Balaji",
            wikipediaPageTitle = "Salasar_Balaji",
            references = listOf(
                TempleReference("Shri Salasar Balaji Official Portal", "Shri Hanuman Seva Samiti", "https://www.salasarbalaji.org"),
                TempleReference("Salasar Balaji", "Wikipedia", "https://en.wikipedia.org/wiki/Salasar_Balaji")
            ),
            categories = listOf(TempleCategory.HANUMAN, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.HANUMAN_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("pushkar_brahma", "ayodhya_ram_janmabhoomi", "bhadrachalam_sitaramachandra"),
            relatedStoryIds = listOf("story_hanuman_charitra", "story_hanuman_chalisa", "story_ramayanam"),
            relatedSongIds = listOf("song_hanuman_stotra", "song_rama_bhajan"),
            relatedMantraIds = listOf("mantra_hanuman", "mantra_rama"),
            nearbyDestinations = listOf("Khatu Shyam Ji Temple", "Rani Sati Temple Jhunjhunu"),
            searchKeywords = listOf("salasar", "balaji", "hanuman", "rajasthan", "churu", "సాలాసర్", "హనుమాన్"),
            popularityRank = 16,
            isFeatured = true
        ),

        // 28. Badrinath Temple (Uttarakhand — Char Dham + Divya Desam)
        TempleRecord(
            templeId = "badrinath_temple",
            name = "Shri Badrinath Temple (Badrinarayan), Chamoli",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ బద్రీనాథ్ ఆలయం, ఉత్తరాఖండ్",
                AppLanguage.ENGLISH to "Shri Badrinath Temple, Uttarakhand",
                AppLanguage.HINDI to "श्री बद्रीनाथ मंदिर, उत्तराखंड",
                AppLanguage.TAMIL to "பத்ரிநாத் கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಬದರಿನಾಥ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "ബദരീനാഥ് ക്ഷേത്രം"
            ),
            mainDeity = "Shri Badrinarayan (Meditating Lord Vishnu)",
            mainDeityTelugu = "శ్రీ బదరీనారాయణ స్వామి (మహావిష్ణువు)",
            mainDeityKey = "vishnu",
            otherDeities = listOf("Nara-Narayana", "Kubera", "Uddhava", "Narada", "Garuda"),
            tradition = "Vaishnava (Pan-India Char Dham + Chota Char Dham + 108 Divya Desam)",
            state = "Uttarakhand",
            district = "Chamoli",
            city = "Badrinath",
            country = "India",
            completeAddress = "Badrinath, Chamoli District, Uttarakhand 246422, India",
            latitude = 30.7433,
            longitude = 79.4938,
            introduction = mapOf(
                AppLanguage.TELUGU to "హిమాలయాలలో అలకనంద నది ఒడ్డున 3,133 మీటర్ల ఎత్తులో ఉన్న బద్రీనాథ్ — చార్ ధామ్ మరియు 108 దివ్య దేశాలలో అత్యంత పవిత్ర విష్ణు క్షేత్రం.",
                AppLanguage.ENGLISH to "Perched at 3,133 meters beside the Alaknanda River between the Nar and Narayan mountain peaks, Shri Badrinath is the northern shrine of India's Char Dham and one of the 108 Divya Desams."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Revered in the Mahabharata and Puranas; Adi Shankaracharya (8th–9th c. CE) revived worship here and appointed Kerala Namboodiri priests (Rawals), while the present colorful facade was expanded by the Garhwal kings in the 17th century.",
                originSummaryTelugu = "మహాభారత, పురాణాలలో కీర్తించబడిన ఈ క్షేత్రాన్ని 8–9వ శతాబ్దంలో ఆది శంకరాచార్యులు పునరుద్ధరించగా, 17వ శతాబ్దంలో గఢ్వాల్ రాజులు ప్రస్తుత ఆలయాన్ని విస్తరించారు.",
                historicalEvidenceEnglish = "Traditional and historical accounts credit Adi Shankaracharya (c. 8th–9th c. CE) with recovering the black Shaligram stone idol of Badrinarayan from Narad Kund and establishing the unbroken tradition of Kerala Namboodiri head priests (Rawals). The temple was rebuilt after Himalayan avalanches and expanded by the Kings of Garhwal (17th c.) and later renovated after the 1803 Garhwal earthquake.",
                historicalEvidenceTelugu = "ఆది శంకరాచార్యులు నారద కుండం నుండి సాలగ్రామ బదరీనారాయణ విగ్రహాన్ని ప్రతిష్ఠించి, కేరళ నంబూదిరి రావల్ పూజా విధానాన్ని ప్రారంభించారు. 17వ శతాబ్దంలో గఢ్వాల్ రాజులు ప్రస్తుత ఆలయ రూపాన్ని నిర్మించారు.",
                traditionalBeliefsEnglish = "Open seasonally for ~6 months (late April/May to November) due to heavy Himalayan winter snow; during winter, ceremonial worship shifts to Narasimha Temple in Joshimath.",
                traditionalBeliefsTelugu = "హిమాలయ మంచు కారణంగా ఏప్రిల్/మే నుండి నవంబర్ వరకు ఆరు నెలలు మాత్రమే తెరిచి ఉంటుంది; శీతాకాలంలో జోషిమఠ్‌లో పూజలు జరుగుతాయి.",
                sthalaPuranamEnglish = "According to Bhagavata and Skanda Puranas, Lord Vishnu performed austerity here as Nara-Narayana, while Goddess Lakshmi sheltered him from harsh Himalayan weather in the form of a Badri (jujube/berry) tree.",
                sthalaPuranamTelugu = "మహావిష్ణువు ఇక్కడ నరనారాయణులుగా తపస్సు చేస్తుండగా, లక్ష్మీదేవి బదరీ వృక్ష రూపంలో ఆయనకు నీడనిచ్చిందని పురాణ గాథ.",
                documentedDynasties = listOf("Katyuri Dynasty", "Garhwal Kingdom", "Shri Badrinath-Kedarnath Temple Committee (BKTC)"),
                historicalMilestones = listOf(
                    "8th–9th c. CE: Revival by Adi Shankaracharya & sung by Alwars as Thiruvadariyachiramam.",
                    "17th c. CE: Expansion by Garhwal monarchs.",
                    "1803 CE: Rebuilt following the Garhwal earthquake."
                ),
                culturalSignificanceEnglish = "Symbolizes pan-Indian spiritual unity—a Himalayan shrine in Uttarakhand officiated for centuries by head priests (Rawals) from Kerala.",
                culturalSignificanceTelugu = "ఉత్తరాఖండ్ హిమాలయ ఆలయంలో కేరళ రావల్ పూజారులు నిత్యపూజలు చేయడం భారతదేశ ఆధ్యాత్మిక ఐక్యతకు అద్భుత ప్రతీక."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "Simultaneously part of the Pan-India Char Dham, Uttarakhand Chota Char Dham, and 108 Divya Desams.",
                AppLanguage.TELUGU to "అఖిల భారత చార్ ధామ్, చోటా చార్ ధామ్ మరియు 108 దివ్య దేశాలలో ఒకటి."
            ),
            architecture = TempleArchitectureInfo(
                style = "Himalayan Garhwal / Conical Facade Temple Architecture",
                gopuramDetails = "Vibrant polychrome arched Singhdwar facade crowned by a gilded cupola.",
                mandapams = "Darshan Mandapam and Sabha Mandapam leading into the sanctum.",
                garbhagriha = "Sanctum housing the ~1-meter black Shaligram seated idol of Badrinarayan in Padmasana meditation.",
                sculptures = "Painted wooden archway, stone figures of Kubera, Narada, and Garuda.",
                inscriptions = "Garhwal royal copper-plate grants and temple chronicles.",
                uniqueFeatures = "Natural geothermal hot spring Tapt Kund beside the Alaknanda River right below the temple steps."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Kapat Opening (Akshaya Tritiya / May)", "Mata Murti Ka Mela", "Badri-Kedar Festival", "Vijayadashami / Kapat Closing (Nov)"),
                brahmotsavamInfo = "Seasonal opening (April/May) and closing (November) ceremonies are grand Himalayan pilgrimage events.",
                dailyPujaOverview = "Maha Abhishek, Abhishek, Geeta Path, and evening Shayan Aarti (open ~6 months/year).",
                aartiInfo = "Morning Abhishek and evening Geet Govind & Shayan Aarti.",
                traditionalRituals = "Warm bath in natural geothermal Tapt Kund before entering the temple.",
                festivalHistoryNote = "Opening and closing dates are announced annually on Basant Panchami and Vijayadashami."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open seasonally ~May to November ONLY; closed in winter due to heavy snow. Mandatory Uttarakhand Char Dham registration required.",
                darshanTimings = "Morning and afternoon/evening darshan sessions during the open season.",
                sevaDetails = "Maha Abhishek, Ved Path, and Shayan Aarti booked via BKTC portal.",
                ticketBookingInfo = "Official Badrinath-Kedarnath Temple Committee (badrinath-kedarnath.gov.in).",
                dressCode = "Warm layered modest clothing essential due to high altitude (3,133 m).",
                contactInfo = "Verify helpline via badrinath-kedarnath.gov.in.",
                officialWebsite = "https://badrinath-kedarnath.gov.in",
                bookingUrl = "https://badrinath-kedarnath.gov.in",
                accessibilityInfo = "Motorable road reaches close to Badrinath town; steep stone steps approach Singhdwar.",
                nearbyFacilities = "Tapt Kund hot springs, Mana Village (3 km), Joshimath (~45 km)."
            ),
            wikimediaCommonsCategory = "Badrinath Temple",
            wikipediaPageTitle = "Badrinath_Temple",
            references = listOf(
                TempleReference("Shri Badrinath-Kedarnath Temple Committee", "Government of Uttarakhand", "https://badrinath-kedarnath.gov.in"),
                TempleReference("Badrinath Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Badrinath_Temple")
            ),
            categories = listOf(TempleCategory.VISHNU, TempleCategory.CHAR_DHAM, TempleCategory.DIVYA_DESAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.CHAR_DHAM, TempleCollectionType.DIVYA_DESAMS_108, TempleCollectionType.VISHNU_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("kedarnath_temple", "puri_jagannath", "dwarka_dwarkadhish"),
            relatedStoryIds = listOf("story_vishnu_puranam", "story_alwar_charitra"),
            relatedSongIds = listOf("song_suprabhatam", "song_annamayya_1"),
            relatedMantraIds = listOf("mantra_narayana"),
            nearbyDestinations = listOf("Tapt Kund", "Mana Village & Vyas Gufa", "Vasudhara Falls"),
            searchKeywords = listOf("badrinath", "badrinarayan", "char dham", "divya desam", "uttarakhand", "బద్రీనాథ్"),
            popularityRank = 5,
            isFeatured = true
        ),

        // 29. Kedarnath Temple (Uttarakhand — Jyotirlinga + Chota Char Dham)
        TempleRecord(
            templeId = "kedarnath_temple",
            name = "Shri Kedarnath Jyotirlinga Temple, Rudraprayag",
            localizedNames = mapOf(
                AppLanguage.TELUGU to "శ్రీ కేదార్నాథ్ జ్యోతిర్లింగ ఆలయం, ఉత్తరాఖండ్",
                AppLanguage.ENGLISH to "Shri Kedarnath Jyotirlinga Temple, Uttarakhand",
                AppLanguage.HINDI to "श्री केदारनाथ ज्योतिर्लिंग मंदिर, उत्तराखंड",
                AppLanguage.TAMIL to "கேதார்நாத் ஜோதிர்லிங்க கோயில்",
                AppLanguage.KANNADA to "ಶ್ರೀ ಕೇದಾರನಾಥ ಜ್ಯೋತಿರ್ಲಿಂಗ ದೇವಸ್ಥಾನ",
                AppLanguage.MALAYALAM to "കേദാർനാഥ് ജ്യോതിർലിംഗ ക്ഷേത്രം"
            ),
            mainDeity = "Shri Kedarnath (Lord Shiva — Jyotirlinga)",
            mainDeityTelugu = "శ్రీ కేదార్నాథ స్వామి (జ్యోతిర్లింగం)",
            mainDeityKey = "shiva",
            otherDeities = listOf("Pandava Statues", "Draupadi", "Parvati", "Adi Shankaracharya Samadhi behind temple"),
            tradition = "Shaiva (Dwadasha Jyotirlinga + Panch Kedar + Chota Char Dham)",
            state = "Uttarakhand",
            district = "Rudraprayag",
            city = "Kedarnath",
            country = "India",
            completeAddress = "Kedarnath, Rudraprayag District, Uttarakhand 246445, India",
            latitude = 30.7352,
            longitude = 79.0669,
            introduction = mapOf(
                AppLanguage.TELUGU to "హిమాలయాలలో మందాకిని నది సమీపంలో 3,583 మీటర్ల ఎత్తులో ఉన్న శ్రీ కేదార్నాథ్ — ద్వాదశ జ్యోతిర్లింగాలలో అత్యంత ఎత్తైన పుణ్యక్షేత్రం.",
                AppLanguage.ENGLISH to "Standing at 3,583 meters in the Garhwal Himalayas near the Mandakini River, Shri Kedarnath is the highest of the twelve Jyotirlingas and the chief shrine of the Panch Kedar."
            ),
            history = TempleHistorySection(
                originSummaryEnglish = "Celebrated in 7th–8th century Tevaram hymns and Puranic literature; the massive interlocked grey-stone Katyuri-style temple dates to the 8th–11th centuries CE and is traditionally associated with Adi Shankaracharya's revival.",
                originSummaryTelugu = "7–8వ శతాబ్దపు తేవారం గీతాలలో కీర్తించబడిన ఈ శిలాలయం కత్యూరి శైలిలో క్రీ.శ. 8–11వ శతాబ్దాల నాటిదిగా చరిత్రకారులు అంచనా వేస్తారు; ఆది శంకరాచార్యుల సమాధి ఇక్కడే ఉంది.",
                historicalEvidenceEnglish = "Architectural analysis dates the austere ashlar-stone temple—built from massive interlocking grey stone slabs without mortar on a 6-foot stone platform—to the Katyuri era (c. 8th–11th c. CE), with 11th–12th century inscriptions and restorations. Notably, the temple withstood the devastating June 2013 Uttarakhand flash floods, shielded by a massive boulder (now called Bhim Shila) that wedged behind the sanctum.",
                historicalEvidenceTelugu = "క్రీ.శ. 8–11వ శతాబ్దాల కత్యూరి శిల్పశైలిలో భారీ రాతి దిమ్మెలతో నిర్మించబడిన ఈ ఆలయం 2013 ఉత్తరాఖండ్ మహా వరదలను సైతం తట్టుకుని నిలిచింది (ఆలయం వెనుక ఆగిన భారీ బండరాయి 'భీమశిల'గా పిలువబడుతోంది).",
                traditionalBeliefsEnglish = "Revered as the highest Jyotirlinga, housing a unique conical/hump-shaped natural rock Lingam; open only ~6 months (April/May to Kartik/November) with winter worship at Omkareshwar Temple in Ukhimath.",
                traditionalBeliefsTelugu = "అత్యంత ఎత్తైన జ్యోతిర్లింగంగా, త్రికోణాకార శివలింగ రూపంలో కొలువై ఉంది; శీతాకాలంలో ఉఖీమఠ్‌లోని ఓంకారేశ్వర ఆలయంలో పూజలు జరుగుతాయి.",
                sthalaPuranamEnglish = "According to the Mahabharata and Panch Kedar tradition, the Pandavas sought Shiva's forgiveness here after the Kurukshetra war; Shiva took the form of a bull and dived into the earth, leaving his hump manifested at Kedarnath.",
                sthalaPuranamTelugu = "కురుక్షేత్ర యుద్ధానంతరం పాండవులు శివుని క్షమాపణ కోరుతూ రాగా, వృషభ రూపంలోని శివుని మూపురం ఇక్కడ శివలింగంగా వెలిసిందని పంచకేదార పురాణం.",
                documentedDynasties = listOf("Katyuri Dynasty", "Parmara / Garhwal Patronage", "Shri Badrinath-Kedarnath Temple Committee (BKTC)"),
                historicalMilestones = listOf(
                    "7th–8th c. CE: Referenced in Nayanmar Tevaram hymns as Thirukkedaram.",
                    "8th–11th c. CE: Stone temple built in Katyuri Nagara style; Adi Shankaracharya tradition.",
                    "June 2013 CE: Temple structure survives catastrophic flash floods; major valley redevelopment follows."
                ),
                culturalSignificanceEnglish = "A pinnacle of Himalayan sacred architecture and enduring symbol of faith amidst extreme alpine climate.",
                culturalSignificanceTelugu = "హిమాలయ ఆధ్యాత్మికత మరియు కఠిన ప్రకృతి మధ్య నిలిచిన అచంచల భక్తికి ప్రతీక."
            ),
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to "One of the twelve Jyotirlingas, chief of the Panch Kedar, and part of Uttarakhand's Chota Char Dham.",
                AppLanguage.TELUGU to "ద్వాదశ జ్యోతిర్లింగం, పంచకేదార ప్రధాన క్షేత్రం మరియు చోటా చార్ ధామ్."
            ),
            architecture = TempleArchitectureInfo(
                style = "Katyuri Himalayan Nagara Stone Architecture",
                gopuramDetails = "Stepped curvilinear stone Shikhara topped with a gilded spire against snow-clad Kedarnath Dome.",
                mandapams = "Pillared Garbha Griha entry hall with statues of the five Pandavas, Draupadi, Krishna, and Nandi.",
                garbhagriha = "Sanctum enshrining the unique conical natural rock Jyotirlinga.",
                sculptures = "Austere stone reliefs of Shaiva deities and Pandavas; rebuilt Adi Shankaracharya Samadhi monument behind the temple.",
                inscriptions = "Ancient Pali/Sanskrit inscriptions on the temple steps.",
                uniqueFeatures = "Built from massive interlocked grey granite slabs withstanding centuries of winter snowpack."
            ),
            festivalsAndRituals = TempleFestivalAndRituals(
                annualFestivals = listOf("Kapat Opening (Akshaya Tritiya / May)", "Shravan Month", "Annakoot (Bhathuj)", "Bhai Dooj Kapat Closing (Oct/Nov)"),
                brahmotsavamInfo = "Seasonal opening and Bhai Dooj closing processions carrying the Utsav Doli between Ukhimath and Kedarnath.",
                dailyPujaOverview = "Morning Maha Abhishek, Rudrabhishekam, and evening Shringar Darshan (open ~6 months/year).",
                aartiInfo = "Evening Aarti accompanied by mountain drums and Vedic chants.",
                traditionalRituals = "Applying ghee to the conical Jyotirlinga and offering prayers at Adi Shankaracharya Samadhi.",
                festivalHistoryNote = "Opening dates are formally announced on Maha Shivaratri at Ukhimath."
            ),
            visitorInfo = TempleVisitorInfo(
                openingClosingHours = "Open seasonally ~May to November ONLY; requires mandatory Uttarakhand Yatra registration.",
                darshanTimings = "General darshan and online-booked Puja slots during open months.",
                sevaDetails = "Rudrabhishekam and Shodashopachara Puja via BKTC portal.",
                ticketBookingInfo = "Official BKTC portal (badrinath-kedarnath.gov.in); helicopter tickets ONLY via official IRCTC Heliyatra.",
                dressCode = "Heavy winter/rain gear and trekking shoes strongly advised (altitude 3,583 m).",
                contactInfo = "Verify helpline via badrinath-kedarnath.gov.in.",
                officialWebsite = "https://badrinath-kedarnath.gov.in",
                bookingUrl = "https://badrinath-kedarnath.gov.in",
                accessibilityInfo = "Requires ~16 km mountain trek from Gaurikund (pony, palki, or authorized helicopter shuttle available).",
                nearbyFacilities = "GMVN camps/lodges, medical relief posts along trek, Gaurikund base camp."
            ),
            wikimediaCommonsCategory = "Kedarnath Temple",
            wikipediaPageTitle = "Kedarnath_Temple",
            references = listOf(
                TempleReference("Shri Badrinath-Kedarnath Temple Committee", "Government of Uttarakhand", "https://badrinath-kedarnath.gov.in"),
                TempleReference("Kedarnath Temple", "Wikipedia", "https://en.wikipedia.org/wiki/Kedarnath_Temple")
            ),
            categories = listOf(TempleCategory.SHIVA, TempleCategory.JYOTIRLINGA, TempleCategory.CHAR_DHAM, TempleCategory.PILGRIMAGE),
            collections = listOf(TempleCollectionType.JYOTIRLINGAS_12, TempleCollectionType.CHAR_DHAM, TempleCollectionType.SHIVA_TEMPLES, TempleCollectionType.ACROSS_INDIA),
            relatedTemples = listOf("badrinath_temple", "varanasi_kashi_vishwanath", "katra_vaishno_devi"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_mahabharatam"),
            relatedSongIds = listOf("song_shiva_stotra"),
            relatedMantraIds = listOf("mantra_shiva", "mantra_mrityunjaya"),
            nearbyDestinations = listOf("Adi Shankaracharya Samadhi", "Bhairavnath Temple", "Triyuginarayan Temple"),
            searchKeywords = listOf("kedarnath", "jyotirlinga", "char dham", "himalayas", "uttarakhand", "కేదార్నాథ్"),
            popularityRank = 6,
            isFeatured = true
        )
    )
}
