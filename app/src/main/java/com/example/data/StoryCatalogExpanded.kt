package com.example.data

import com.example.R
import com.example.model.AppLanguage
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.StoryChapter
import com.example.model.StoryEpisode

/**
 * Expanded traditional devotional story catalog preserving all existing stories while adding
 * dedicated categories & stories for Vishnu Puranam, Devi Mahatmyam, Lakshmi Kathalu,
 * Sai Baba Kathalu, Prahlada Charitra, Dhruva Charitra, Markandeya Charitra, Alwar Charitra,
 * Nayanmar Charitra, Navagraha Kathalu, Venkateswara Swamy Kathalu, and Subramanya Swamy Kathalu,
 * plus supplementary Ramayanam and Bhagavatam/Krishna episodes.
 */
object StoryCatalogExpanded {

    val expandedCategories: List<StoryCategory> = StoryCatalogBhagavatamAndClassics.categories + listOf(
        StoryCategory("cat_balala_bhakti", "బాలల భక్తి కథలు", "నీతి & భక్తి కథలు", listOf("balala", "kids", "children", "moral", "బాలల", "పిల్లల"), R.drawable.img_krishna_bhagavatam_1795150293541, "Balala Bhakti Stories", "krishna"),
        StoryCategory("cat_vishnu", "విష్ణు పురాణం", "దశావతార గాథలు", listOf("vishnu", "narayana", "dashavatara", "విష్ణు"), R.drawable.img_krishna_bhagavatam_1795150293541, "Vishnu Puranam", "vishnu"),
        StoryCategory("cat_devi", "దేవీ మహాత్మ్యం", "శక్తి & లక్ష్మీ కథలు", listOf("devi", "durga", "lakshmi", "mahatmyam", "దేవి", "లక్ష్మి"), R.drawable.img_deity_durga_1795255341355, "Devi Mahatmyam & Lakshmi", "durga"),
        StoryCategory("cat_saints", "భక్త & ఆళ్వార్ చరిత్రలు", "ప్రహ్లాద, ధ్రువ, మార్కండేయ", listOf("prahlada", "dhruva", "markandeya", "alwar", "nayanmar", "sai", "భక్త"), R.drawable.img_shiva_temple_1795150293825, "Devotees & Saints", "vishnu"),
        StoryCategory("cat_venkateswara", "శ్రీ వేంకటేశ్వర & సుబ్రహ్మణ్య", "తిరుమల & నవగ్రహ కథలు", listOf("venkateswara", "tirumala", "subramanya", "navagraha", "వేంకటేశ్వర", "నవగ్రహ"), R.drawable.img_deity_venkateswara_1795255435024, "Venkateswara, Subramanya & Navagraha", "venkateswara")
    )

    private fun singleStory(
        id: String,
        categoryId: String,
        deityKey: String,
        deityTelugu: String,
        titleTelugu: String,
        titleEnglish: String,
        subtitleTelugu: String,
        introTelugu: String,
        introEnglish: String,
        keywords: List<String>,
        imageRes: Int,
        relatedStoryIds: List<String>,
        sourceReference: String,
        isKidsFriendly: Boolean = false,
        episodes: List<StoryEpisode>
    ): Story {
        return Story(
            id = id,
            categoryId = categoryId,
            titleTelugu = titleTelugu,
            subtitleTelugu = subtitleTelugu,
            introTelugu = introTelugu,
            searchKeywords = keywords,
            imageRes = imageRes,
            isKidsFriendly = isKidsFriendly,
            deityKey = deityKey,
            deityDisplayTelugu = deityTelugu,
            titleEnglish = titleEnglish,
            subtitleEnglish = subtitleTelugu,
            introEnglish = introEnglish,
            availableLanguages = listOf(AppLanguage.TELUGU, AppLanguage.ENGLISH),
            sourceReference = sourceReference,
            relatedStoryIds = relatedStoryIds,
            chapters = listOf(
                StoryChapter(
                    id = "${id}_ch1",
                    chapterNumber = 1,
                    titleTelugu = titleTelugu,
                    subtitleTelugu = subtitleTelugu,
                    titleEnglish = titleEnglish,
                    episodes = episodes
                )
            )
        )
    }

    val additionalStories: List<Story> = listOf(
        singleStory(
            id = "story_vishnu_puranam",
            categoryId = "cat_vishnu",
            deityKey = "vishnu",
            deityTelugu = "శ్రీమహావిష్ణువు",
            titleTelugu = "శ్రీ విష్ణు పురాణం — దశావతార మహిమ",
            titleEnglish = "Vishnu Puranam — Sacred Dashavatara",
            subtitleTelugu = "మత్స్య, కూర్మ, వరాహ, వామన అవతార కథలు",
            introTelugu = "సృష్టి స్థితి కారకుడైన శ్రీమహావిష్ణువు ధర్మరక్షణ కోసం ధరించిన దివ్య అవతారాల సంప్రదాయ కథా సంకలనం.",
            introEnglish = "Traditional devotional retellings of Lord Maha Vishnu's sacred incarnations to uphold dharma across the ages.",
            keywords = listOf("vishnu", "vishnu puranam", "narayana", "matsya", "kurma", "vamana", "dashavatara", "విష్ణు", "నారాయణ", "दशावतार"),
            imageRes = R.drawable.img_krishna_bhagavatam_1795150293541,
            relatedStoryIds = listOf("story_bhagavatam", "story_prahlada_charitra", "story_venkateswara"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Vishnu Puranam)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "vishnu_ep1",
                    episodeNumber = 1,
                    titleTelugu = "మత్స్యావతారం — వేద రక్షణ గాథ",
                    titleEnglish = "Matsya Avataram — Saving the Sacred Vedas",
                    summaryTelugu = "ప్రళయ జలాల నుండి వేదాలను మరియు సత్యవ్రత మహారాజును రక్షించిన శ్రీ మత్స్యమూర్తి.",
                    summaryEnglish = "Lord Vishnu incarnates as the divine fish to protect King Satyavrata and preserve sacred wisdom during the great deluge.",
                    paragraphsTelugu = listOf(
                        "సత్యవ్రతుడు అనే ధర్మశీలుడైన రాజు నదిలో తర్పణం వదులుతుండగా, ఆయన చేతిలో ఒక చిన్న బంగారు చేప వచ్చింది. కరుణతో రాజు ఆ చేపను కమండలంలో ఉంచాడు.",
                        "క్షణాల్లో ఆ చేప పెరుగుతూ బావి, సరస్సు, సముద్రం అంతా వ్యాపించింది. అప్పుడు రాజు ఆ మత్స్యం సాక్షాత్తు శ్రీమహావిష్ణువు అని గ్రహించి నమస్కరించాడు.",
                        "ఏడు రోజుల్లో మహాప్రళయం వస్తుందని, ఒక దివ్య నౌకలో సప్తర్షులను, సకల బీజాలను భద్రపరచమని స్వామి ఆదేశించి, ప్రళయ జలాలలో నౌకను సురక్షితంగా కాపాడి వేదాలను పునరుద్ధరించాడు."
                    ),
                    paragraphsEnglish = listOf(
                        "While King Satyavrata offered sacred river water, a tiny golden fish swam into his palms seeking protection. Moved by compassion, he placed it in his water vessel.",
                        "Miraculously, the fish grew until no pot, pond, or river could hold it. Recognizing Lord Vishnu himself, the king bowed in reverence.",
                        "Lord Matsya foretold the great deluge, guided the ark carrying the seven sages and seeds of life across the storm, and restored the sacred Vedas for the new age."
                    ),
                    moralTelugu = "చిన్న ప్రాణిపై చూపిన కరుణ సైతం మహాపుణ్యాన్ని, దైవానుగ్రహాన్ని తెస్తుంది.",
                    moralEnglish = "Compassion shown even to the smallest creature invites divine grace.",
                    estimatedMinutes = 4
                ),
                StoryEpisode(
                    id = "vishnu_ep2",
                    episodeNumber = 2,
                    titleTelugu = "కూర్మావతారం — క్షీరసాగర మథనం",
                    titleEnglish = "Kurma Avataram — Churning of the Ocean",
                    summaryTelugu = "మందర పర్వతాన్ని తన వీపుపై మోసి దేవతలకు అమృతాన్ని అందించిన కూర్మమూర్తి.",
                    summaryEnglish = "Lord Vishnu assumes the form of the Cosmic Tortoise to support Mount Mandara during the churning of the Milky Ocean.",
                    paragraphsTelugu = listOf(
                        "అమృతం కోసం దేవతలు, రాక్షసులు మందర పర్వతాన్ని కవ్వంగా, వాసుకి సర్పాన్ని తాడుగా చేసి క్షీరసాగరాన్ని మథించడం ప్రారంభించారు.",
                        "ఆధారం లేక మందర పర్వతం సముద్రంలో మునిగిపోతుండగా, శ్రీమహావిష్ణువు విశాలమైన కూర్మ రూపం ధరించి తన కఠినమైన వీపుపై పర్వతాన్ని నిలబెట్టాడు.",
                        "ఆ మథనం నుండే కామధేనువు, కల్పవృక్షం, మహాలక్ష్మీ దేవి, ధన్వంతరి మరియు అమృత కలశం ఉద్భవించాయి."
                    ),
                    paragraphsEnglish = listOf(
                        "To obtain the nectar of immortality, the Devas and Asuras churned the Ocean of Milk using Mount Mandara as the churning rod and Vasuki as the rope.",
                        "When Mount Mandara began sinking into the ocean floor, Lord Vishnu appeared as a colossal Tortoise (Kurma) and steadied the mountain on his back.",
                        "From that churning emerged Mahalakshmi, Dhanvantari, divine treasures, and the sacred nectar."
                    ),
                    moralTelugu = "గొప్ప లక్ష్యాలను సాధించడానికి స్థిరమైన ఆధారం మరియు సహనం అత్యవసరం.",
                    moralEnglish = "Steadfastness and patience form the foundation of every noble endeavor.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_lakshmi_kathalu",
            categoryId = "cat_devi",
            deityKey = "lakshmi",
            deityTelugu = "శ్రీ మహాలక్ష్మీ దేవి",
            titleTelugu = "శ్రీ లక్ష్మీ కథలు & దేవీ మహాత్మ్యం",
            titleEnglish = "Sri Lakshmi Kathalu & Devi Mahatmyam",
            subtitleTelugu = "అష్టలక్ష్మీ కృప & జగన్మాత శక్తి గాథలు",
            introTelugu = "సంపద, శాంతి, సౌభాగ్య ప్రదాయిని అయిన శ్రీ మహాలక్ష్మీ దేవి ఆవిర్భావం మరియు శుభప్రదమైన ఆదిపరాశక్తి కథలు.",
            introEnglish = "Devotional stories celebrating Goddess Mahalakshmi's emergence from the Milky Ocean and the protective grace of the Divine Mother.",
            keywords = listOf("lakshmi", "laxmi", "mahalakshmi", "devi", "devi mahatmyam", "durga", "ashtalakshmi", "లక్ష్మి", "మహాలక్ష్మి", "దేవి", "लक्ष्मी", "லட்சுமி"),
            imageRes = R.drawable.img_deity_lakshmi_1795255408015,
            relatedStoryIds = listOf("story_devi_vishnu_sai", "story_venkateswara", "story_vishnu_puranam"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Devi & Lakshmi traditions)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "lakshmi_ep1",
                    episodeNumber = 1,
                    titleTelugu = "క్షీరసాగర మథనం — శ్రీ మహాలక్ష్మీ ఆవిర్భావం",
                    titleEnglish = "Emergence of Goddess Mahalakshmi",
                    summaryTelugu = "బంగారు కమలంపై ఆసీనురాలై అవతరించి శ్రీమహావిష్ణువును వరించిన శ్రీ మహాలక్ష్మీ దేవి.",
                    summaryEnglish = "Seated upon a radiant lotus, Goddess Mahalakshmi emerges from the Ocean of Milk and chooses Lord Vishnu.",
                    paragraphsTelugu = listOf(
                        "క్షీరసాగర మథనంలో లోకమంతా దివ్య కాంతితో నిండిపోగా, వికసించిన బంగారు పద్మంపై ఆసీనురాలై శ్రీ మహాలక్ష్మీ దేవి ఆవిర్భవించింది.",
                        "గజరాజులు బంగారు కలశాలతో అమ్మవారికి అభిషేకం చేయగా, సకల దేవతలు లక్ష్మీ స్తోత్రాలతో కీర్తించారు. అమ్మవారు శాంతస్వరూపుడు, సర్వగుణ సంపన్నుడు అయిన శ్రీమహావిష్ణువు మెడలో వైజయంతీ మాలను అలంకరించింది.",
                        "శుచి, సత్యం, ప్రేమ, కష్టపడే తత్వం మరియు దానగుణం ఉన్న ఇంట లక్ష్మీదేవి స్థిరంగా నివసిస్తుందని పురాణ సందేశం."
                    ),
                    paragraphsEnglish = listOf(
                        "During the churning of the Ocean of Milk, a dazzling golden radiance filled the sky as Goddess Mahalakshmi emerged seated on a blooming lotus.",
                        "Celestial elephants poured sacred waters in reverence, and Goddess Lakshmi placed the garland around Lord Maha Vishnu, embodiment of peace and righteousness.",
                        "Traditional teachings remind us that Mahalakshmi abides wherever cleanliness, truthfulness, harmony, and generosity prevail."
                    ),
                    moralTelugu = "శుభ్రత, సత్యం, కృతజ్ఞత మరియు శాంతి ఉన్న గృహంలోనే నిజమైన లక్ష్మీ కటాక్షం నిలుస్తుంది.",
                    moralEnglish = "True prosperity resides where purity, gratitude, and peaceful conduct live.",
                    estimatedMinutes = 4
                ),
                StoryEpisode(
                    id = "lakshmi_ep2",
                    episodeNumber = 2,
                    titleTelugu = "కనకధారా స్తోత్రం — ఆదిశంకరుల కరుణ",
                    titleEnglish = "Kanakadhara Stotram — Adi Shankara's Compassion",
                    summaryTelugu = "పేద ఇల్లాలి భక్తికి కరిగి బంగారు ఉసిరికాయల వర్షం కురిపించిన మహాలక్ష్మీ దేవి.",
                    summaryEnglish = "Moved by a poor household's selfless offering of a single gooseberry, Adi Shankara composes the Kanakadhara Stotram.",
                    paragraphsTelugu = listOf(
                        "బాల శంకరాచార్యులు భిక్షాటన చేస్తూ ఒక అత్యంత పేద బ్రాహ్మణ గృహానికి వెళ్ళారు. ఆ ఇంట ఉన్న ఇల్లాలు తన వద్ద ఉన్న ఒకే ఒక్క ఎండిన ఉసిరికాయను ఎంతో భక్తితో భిక్షగా సమర్పించింది.",
                        "ఆమె నిస్వార్థ త్యాగానికి కరిగిపోయిన బాల శంకరులు తక్షణమే కనకధారా స్తోత్రాన్ని ఆలపించి శ్రీ మహాలక్ష్మీ దేవిని ప్రార్థించారు.",
                        "ఆ ప్రార్థనకు ప్రసన్నురాలైన మహాలక్ష్మీ దేవి ఆ గృహంలో బంగారు ఉసిరికాయల వర్షం కురిపించి వారి దారిద్ర్యాన్ని తొలగించింది."
                    ),
                    paragraphsEnglish = listOf(
                        "As a young student seeking alms, Adi Shankara arrived at a humble home where a devout woman had only a single dried gooseberry, which she offered wholeheartedly.",
                        "Deeply moved by her selfless generosity, young Shankara sang the soul-stirring Kanakadhara Stotram praying to Goddess Mahalakshmi.",
                        "Pleased by such pure devotion and compassion, Goddess Lakshmi blessed the humble home with a shower of golden gooseberries."
                    ),
                    moralTelugu = "ఉన్నదానిలో నిస్వార్థంగా దానం చేసే హృదయానికి దైవం అపారమైన అనుగ్రహాన్ని ప్రసాదిస్తాడు.",
                    moralEnglish = "Even the smallest gift offered with a pure, selfless heart brings boundless grace.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_prahlada_charitra",
            categoryId = "cat_saints",
            deityKey = "vishnu",
            deityTelugu = "శ్రీ లక్ష్మీ నరసింహ స్వామి",
            titleTelugu = "భక్త ప్రహ్లాద చరిత్ర & నరసింహావతారం",
            titleEnglish = "Bhakta Prahlada Charitra & Narasimha Avataram",
            subtitleTelugu = "అచంచల నారాయణ భక్తి విజయ గాథ",
            introTelugu = "బాల ప్రహ్లాదుని నిర్భయమైన విష్ణుభక్తి మరియు భక్తుని రక్షించడానికి స్తంభం నుండి ఆవిర్భవించిన శ్రీ నరసింహస్వామి కథ.",
            introEnglish = "The timeless tale of young Prahlada's unwavering devotion and Lord Narasimha's miraculous protection.",
            keywords = listOf("prahlada", "narasimha", "hiranyakashipu", "bhakta", "vishnu", "ప్రహ్లాద", "నరసింహ", "प्रह्लाद"),
            imageRes = R.drawable.img_krishna_bhagavatam_1795150293541,
            relatedStoryIds = listOf("story_bhagavatam", "story_dhruva_charitra", "story_vishnu_puranam"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Bhagavatam Skandha 7)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "prahlada_ep1",
                    episodeNumber = 1,
                    titleTelugu = "నారద ఉపదేశం & బాల ప్రహ్లాదుని భక్తి",
                    titleEnglish = "Young Prahlada's Unshakeable Devotion",
                    summaryTelugu = "ఎన్ని పరీక్షలు ఎదురైనా 'ఓం నమో నారాయణాయ' నామాన్ని వీడని బాల ప్రహ్లాదుడు.",
                    summaryEnglish = "Even amid fierce tests by his father, young Prahlada stays calm and devoted to Lord Narayana.",
                    paragraphsTelugu = listOf(
                        "రాక్షస చక్రవర్తి హిరణ్యకశిపుని కుమారుడైన ప్రహ్లాదుడు చిన్ననాటి నుండే సదా 'ఓం నమో నారాయణాయ' అని జపిస్తూ తోటి పిల్లలకు సైతం నవవిధ భక్తిని బోధించేవాడు.",
                        "తండ్రి కోపించి ఏనుగుల చేత తొక్కించినా, అగ్నిలో వేసినా, విషం ఇచ్చినా శ్రీహరి స్మరణతో ప్రహ్లాదుడు క్షేమంగా బయటపడ్డాడు.",
                        "'భగవంతుడు ఎక్కడ ఉన్నాడు?' అని తండ్రి గర్జించగా 'ఇందుగలడు అందులేడని సందేహము వలదు, శ్రీహరి సర్వత్రా వ్యాపించి ఉన్నాడు' అని ప్రహ్లాదుడు ప్రశాంతంగా చెప్పాడు. అప్పుడే స్తంభం నుండి శ్రీ నరసింహమూర్తి ఆవిర్భవించి ధర్మాన్ని నిలబెట్టాడు."
                    ),
                    paragraphsEnglish = listOf(
                        "Born to the arrogant king Hiranyakashipu, little Prahlada remained immersed in chanting 'Om Namo Narayanaya' and taught his friends the nine forms of devotion.",
                        "Protected by divine grace, Prahlada emerged unharmed from every ordeal his father devised.",
                        "When asked whether Vishnu existed inside a palace pillar, Prahlada calmly replied that the Lord is everywhere — and Lord Narasimha manifested from the pillar to protect his devotee."
                    ),
                    moralTelugu = "నిర్మలమైన విశ్వాసం ముందు ఎలాంటి భయమూ నిలవదు.",
                    moralEnglish = "Fear cannot stand before pure, unwavering devotion.",
                    estimatedMinutes = 5
                )
            )
        ),
        singleStory(
            id = "story_dhruva_charitra",
            categoryId = "cat_saints",
            deityKey = "vishnu",
            deityTelugu = "శ్రీమహావిష్ణువు",
            titleTelugu = "భక్త ధ్రువ చరిత్ర",
            titleEnglish = "Bhakta Dhruva Charitra",
            subtitleTelugu = "ఐదేళ్ళ బాలుని దృఢ సంకల్ప తపస్సు",
            introTelugu = "చిన్న వయస్సులోనే అచంచలమైన తపస్సు చేసి ఆకాశంలో శాశ్వత ధ్రువ నక్షత్ర స్థానాన్ని పొందిన బాల ధ్రువుని స్ఫూర్తిదాయక గాథ.",
            introEnglish = "How five-year-old Prince Dhruva won Lord Vishnu's grace through steadfast devotion and attained the eternal Pole Star abode.",
            keywords = listOf("dhruva", "dhruva charitra", "pole star", "vishnu", "narada", "ధ్రువ", "ध्रुव"),
            imageRes = R.drawable.img_krishna_bhagavatam_1795150293541,
            relatedStoryIds = listOf("story_prahlada_charitra", "story_bhagavatam", "story_vishnu_puranam"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Bhagavatam Skandha 4)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "dhruva_ep1",
                    episodeNumber = 1,
                    titleTelugu = "ధ్రువుని తపస్సు & శాశ్వత ధ్రువపదం",
                    titleEnglish = "Dhruva's Penance & The Eternal Pole Star",
                    summaryTelugu = "నారదుని ద్వాదశాక్షరీ మంత్రంతో శ్రీహరిని దర్శించిన బాల ధ్రువుడు.",
                    summaryEnglish = "Guided by Sage Narada's sacred mantra, young Dhruva meditates with complete focus until Lord Vishnu appears.",
                    paragraphsTelugu = listOf(
                        "ఉత్తానపాద మహారాజు ఒడిలో కూర్చోవడానికి ఆశపడిన ఐదేళ్ళ ధ్రువుడిని సవతి తల్లి సురుచి అవమానించింది. బాధతో తల్లి సునీతి వద్దకు వెళ్ళగా ఆమె శ్రీమహావిష్ణువును ఆశ్రయించమని ఉపదేశించింది.",
                        "మధువనంలో నారద మహర్షి ధ్రువునికి 'ఓం నమో భగవతే వాసుదేవాయ' మంత్రాన్ని ఉపదేశించారు. ఏకాగ్రతతో తపస్సు చేసిన ధ్రువునికి శ్రీమహావిష్ణువు ప్రత్యక్షమయ్యాడు.",
                        "శ్రీహరి శంఖ స్పర్శతో జ్ఞానాన్ని పొందిన ధ్రువుడు భక్తితో స్తుతించగా, ఎప్పటికీ చెక్కుచెదరని ధ్రువ లోకాన్ని (ధ్రువ నక్షత్రం) స్వామి ప్రసాదించాడు."
                    ),
                    paragraphsEnglish = listOf(
                        "Hurt by harsh words at the palace, five-year-old Dhruva followed his mother Suniti's gentle advice to seek the highest shelter of Lord Vishnu.",
                        "Receiving the sacred mantra from Sage Narada in Madhuvana, Dhruva meditated with extraordinary discipline until Lord Vishnu appeared before him.",
                        "Blessed with wisdom and humility, Dhruva ruled righteously and attained the eternal, unmoving abode of the Pole Star."
                    ),
                    moralTelugu = "చిన్న వయస్సు అయినా దృఢ సంకల్పం మరియు ఏకాగ్రత ఉన్నత శిఖరాలకు చేరుస్తాయి.",
                    moralEnglish = "Determination and single-minded devotion triumph at any age.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_markandeya_charitra",
            categoryId = "cat_saints",
            deityKey = "shiva",
            deityTelugu = "శ్రీ పరమశివుడు (మృత్యుంజయుడు)",
            titleTelugu = "భక్త మార్కండేయ చరిత్ర",
            titleEnglish = "Bhakta Markandeya Charitra",
            subtitleTelugu = "మృత్యుంజయ శివభక్తి మహిమ",
            introTelugu = "పదహారేళ్ళ ఆయుష్షు మాత్రమే ఉన్న బాలుడు మార్కండేయుడు శివలింగాన్ని ఆలింగనం చేసుకుని చిరంజీవిగా మారిన పరమశివ అనుగ్రహ కథ.",
            introEnglish = "The renowned story of young Markandeya, whose deep devotion to Lord Shiva granted him eternal life.",
            keywords = listOf("markandeya", "shiva", "siva", "mrityunjaya", "kalantaka", "మార్కండేయ", "శివ", "मार्कण्डेय", "சிவன்"),
            imageRes = R.drawable.img_shiva_temple_1795150293825,
            relatedStoryIds = listOf("story_shiva_puranam", "story_nayanmar_charitra", "story_ganesha_subrahmanya"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Shiva & Markandeya traditions)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "markandeya_ep1",
                    episodeNumber = 1,
                    titleTelugu = "కాలసంహార మూర్తి — మార్కండేయుని రక్షణ",
                    titleEnglish = "Lord Shiva Protects Devotee Markandeya",
                    summaryTelugu = "మహామృత్యుంజయ భక్తితో మృత్యువును జయించి చిరంజీవి అయిన మార్కండేయ మహర్షి.",
                    summaryEnglish = "Embracing the Shivalinga in total surrender, sixteen-year-old Markandeya is blessed with immortality by Lord Shiva.",
                    paragraphsTelugu = listOf(
                        "మృకండ మహర్షి దంపతులు సంతానం కోసం తపస్సు చేయగా, పరమశివుడు పదహారేళ్ళు మాత్రమే జీవించే అపార జ్ఞానవంతుడైన కుమారుడిని ప్రసాదించాడు. ఆ బాలుడే మార్కండేయుడు.",
                        "పదహారవ ఏట చివరి రోజు రాగానే, మార్కండేయుడు భయపడకుండా ఆలయంలో శివలింగాన్ని గట్టిగా ఆలింగనం చేసుకుని 'ఓం నమః శివాయ' అని మహామృత్యుంజయ స్తుతి చేశాడు.",
                        "యమధర్మరాజు పాశం వేయబోగా సాక్షాత్తు పరమశివుడు లింగం నుండి ఉద్భవించి భక్తుని రక్షించి, మార్కండేయునికి శాశ్వత పదహారేళ్ళ చిరంజీవి వరాన్ని అనుగ్రహించాడు."
                    ),
                    paragraphsEnglish = listOf(
                        "Blessed with only sixteen years of earthly life, young Markandeya devoted every breath to worshipping Lord Shiva with pure love.",
                        "When his final hour arrived, instead of fearing, Markandeya embraced the sacred Shivalinga and chanted Lord Shiva's name with complete surrender.",
                        "Lord Shiva manifested from the Shivalinga as Kalantaka, shielded his devotee, and blessed Markandeya to remain eternally sixteen."
                    ),
                    moralTelugu = "సంపూర్ణ శరణాగతి ఉన్న భక్తునికి స్వయంగా పరమేశ్వరుడే రక్షకుడు.",
                    moralEnglish = "Complete surrender to the Divine conquers all fear.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_alwar_charitra",
            categoryId = "cat_saints",
            deityKey = "vishnu",
            deityTelugu = "శ్రీమన్నారాయణుడు & ఆళ్వారులు",
            titleTelugu = "ఆళ్వార్ చరిత్ర — ద్వాదశ వైష్ణవ భక్తులు",
            titleEnglish = "Alwar Charitra — Twelve Sacred Devotees",
            subtitleTelugu = "గోదాదేవి (ఆండాళ్) & నమ్మాళ్వార్ భక్తి గాథలు",
            introTelugu = "దక్షిణ భారతదేశంలో భక్తి ఉద్యమానికి ప్రాణం పోసిన పన్నెండు మంది ఆళ్వారులలో గోదాదేవి (తిరుప్పావై) మరియు నమ్మాళ్వార్ జీవిత కథలు.",
            introEnglish = "Inspiring stories of the Twelve Alwars including Andal (Goda Devi) and Nammalwar whose hymns illuminate Vaishnava devotion.",
            keywords = listOf("alwar", "andal", "goda devi", "tiruppavai", "nammalwar", "vishnu", "ఆళ్వార్", "గోదాదేవి", "తిరుప్పావై"),
            imageRes = R.drawable.img_splash_temple_1795150293439,
            relatedStoryIds = listOf("story_venkateswara", "story_bhagavatam", "story_vishnu_puranam"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling of South Indian Alwar heritage)",
            episodes = listOf(
                StoryEpisode(
                    id = "alwar_ep1",
                    episodeNumber = 1,
                    titleTelugu = "శ్రీ గోదాదేవి (ఆండాళ్) & తిరుప్పావై భక్తి",
                    titleEnglish = "Goda Devi (Andal) & Tiruppavai Devotion",
                    summaryTelugu = "తులసి వనంలో లభించిన గోదాదేవి శ్రీరంగనాథునిపై ముప్పై పాశురాలతో తిరుప్పావై రచించుట.",
                    summaryEnglish = "Raised by Vishnuchitta, young Andal composes the thirty Tiruppavai hymns expressing pure love for Lord Ranganatha.",
                    paragraphsTelugu = listOf(
                        "శ్రీవిల్లిపుత్తూరులో విష్ణుచిత్తుడు (పెరియాళ్వార్) తులసి తోటలో పూలు కోస్తుండగా దివ్య తేజస్సుతో కూడిన చిన్నారి లభించింది. ఆమెకే 'గోదాదేవి' అని పేరు పెట్టి అల్లారుముద్దుగా పెంచాడు.",
                        "తండ్రి స్వామికి కట్టిన పూలమాలను తాను ముందుగా ధరించి చూసుకుని ఆపై స్వామికి సమర్పించే గోదాదేవి నిష్కల్మష ప్రేమను శ్రీరంగనాథుడు ఆనందంగా స్వీకరించాడు.",
                        "ధనుర్మాసంలో ఆమె రచించిన 30 పాశురాల 'తిరుప్పావై' నేటికీ ప్రతి ఆలయంలో, ప్రతి ఇంటా మధురంగా గానం చేయబడుతోంది."
                    ),
                    paragraphsEnglish = listOf(
                        "In Srivilliputtur, the saint Vishnuchitta found baby Goda Devi in his sacred tulasi garden and raised her amid temple hymns and floral garlands.",
                        "In her innocent devotion, Andal wore the garland before offering it to the Lord, who lovingly accepted her pure-hearted offering.",
                        "Her thirty Tiruppavai verses composed during Margazhi remain cherished across South Indian temples and homes."
                    ),
                    moralTelugu = "ఆడంబరం కన్నా నిర్మలమైన ప్రేమతో సమర్పించే భక్తినే భగవంతుడు స్వీకరిస్తాడు.",
                    moralEnglish = "The Lord cherishes sincere, innocent love far above outward formality.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_nayanmar_charitra",
            categoryId = "cat_saints",
            deityKey = "shiva",
            deityTelugu = "శ్రీ పరమశివుడు & నాయనార్లు",
            titleTelugu = "నాయనార్ చరిత్ర — భక్త కన్నప్ప & శివభక్తులు",
            titleEnglish = "Nayanmar Charitra — Bhakta Kannappa & Shiva Saints",
            subtitleTelugu = "అరువది ముగ్గురు శివభక్తుల త్యాగ గాథలు",
            introTelugu = "శ్రీకాళహస్తిలో శివుని కోసం తన కళ్ళనే సమర్పించిన భక్త కన్నప్ప మరియు నాయనార్ శివభక్తుల అపార భక్తి కథలు.",
            introEnglish = "Stories of the 63 Nayanmar saints of Lord Shiva, highlighted by the selfless devotion of Bhakta Kannappa at Srikalahasti.",
            keywords = listOf("nayanmar", "kannappa", "srikalahasti", "shiva", "siva", "నాయనార్", "కన్నప్ప", "శివ", "சிவன்", "நாயன்மார்"),
            imageRes = R.drawable.img_shiva_temple_1795150293825,
            relatedStoryIds = listOf("story_shiva_puranam", "story_markandeya_charitra", "story_ganesha_subrahmanya"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling of Nayanmar & Srikalahasti tradition)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "nayanmar_ep1",
                    episodeNumber = 1,
                    titleTelugu = "భక్త కన్నప్ప — నిష్కల్మష శివభక్తి",
                    titleEnglish = "Bhakta Kannappa — Selfless Devotion to Lord Shiva",
                    summaryTelugu = "శ్రీకాళహస్తి వాయులింగానికి తన నేత్రాలనే అర్పించబోయిన తిన్నడు భక్త కన్నప్పగా కీర్తి పొందుట.",
                    summaryEnglish = "At Srikalahasti, the humble hunter Thinnadu offers his own eyes to stop bleeding from the Shivalinga, becoming Bhakta Kannappa.",
                    paragraphsTelugu = listOf(
                        "బోయవాడైన తిన్నడు అడవిలో వేటకు వెళ్ళినప్పుడు శ్రీకాళహస్తి కొండపై వాయులింగాన్ని దర్శించి అపారమైన ప్రేమతో ముగ్ధుడయ్యాడు. తనకు తెలిసిన రీతిలో స్వయంగా నోటితో నీరు తెచ్చి అభిషేకించి, ప్రేమతో ఆహారం నివేదించేవాడు.",
                        "ఒకరోజు తిన్నడి భక్తిని లోకానికి చాటడానికి పరమశివుడు తన లింగ నేత్రం నుండి రక్తం కారేలా పరీక్షించాడు. తల్లడిల్లిన తిన్నడు వెంటనే తన ఒక కంటిని తీసి లింగంపై అమర్చాడు.",
                        "రెండవ కంటి నుండి కూడా రక్తం రాగా, కాలి వేలితో గుర్తుపెట్టుకుని రెండవ కంటిని తీయబోయిన క్షణమే పరమశివుడు ప్రత్యక్షమై 'ఆగు కన్నప్పా!' అని ఆలింగనం చేసుకుని శాశ్వత మోక్షాన్ని ప్రసాదించాడు."
                    ),
                    paragraphsEnglish = listOf(
                        "Thinnadu, a simple forest hunter, felt instant overwhelming love upon seeing the Shivalinga at Srikalahasti and worshipped it in his own innocent way.",
                        "To reveal his unmatched devotion to the world, Lord Shiva caused tears of blood to flow from one eye of the Linga; without hesitation, Thinnadu offered his own eye to heal it.",
                        "When the second eye began to bleed and he prepared to offer his remaining eye, Lord Shiva appeared, held his hand, hailed him as Kannappa, and granted him eternal grace."
                    ),
                    moralTelugu = "వేద పాండిత్యం కన్నా నిస్వార్థమైన హృదయ భక్తే పరమేశ్వరునికి అత్యంత ప్రీతికరం.",
                    moralEnglish = "Selfless love from a pure heart surpasses all ritual perfection.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_venkateswara",
            categoryId = "cat_venkateswara",
            deityKey = "venkateswara",
            deityTelugu = "శ్రీ వేంకటేశ్వర స్వామి",
            titleTelugu = "శ్రీ వేంకటేశ్వర స్వామి కథలు — తిరుమల వైభవం",
            titleEnglish = "Sri Venkateswara Swamy Kathalu — Glory of Tirumala",
            subtitleTelugu = "శ్రీనివాస కల్యాణం & భక్త అన్నమయ్య గాథ",
            introTelugu = "కలియుగ ప్రత్యక్ష దైవమైన తిరుమల శ్రీ వేంకటేశ్వర స్వామి ఆవిర్భావం, పద్మావతీ శ్రీనివాస కల్యాణం మరియు భక్తుల అనుభవ కథలు.",
            introEnglish = "Traditional devotional stories of Lord Sri Venkateswara of Tirumala, Srinivasa Kalyanam, and the devotion of Annamacharya.",
            keywords = listOf("venkateswara", "balaji", "tirumala", "tirupati", "srinivasa", "padmavathi", "annamayya", "వేంకటేశ్వర", "తిరుమల", "శ్రీనివాస", "वेंकटेश्वर"),
            imageRes = R.drawable.img_deity_venkateswara_1795255435024,
            relatedStoryIds = listOf("story_lakshmi_kathalu", "story_vishnu_puranam", "story_alwar_charitra"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Venkatachala Mahatmyam)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "venk_ep1",
                    episodeNumber = 1,
                    titleTelugu = "శ్రీనివాస ఆవిర్భావం & పద్మావతీ కల్యాణం",
                    titleEnglish = "Sri Srinivasa & Padmavathi Kalyanam",
                    summaryTelugu = "తిరుమల శేషాచల కొండలపై వేంచేసిన శ్రీనివాసుడు ఆకాశరాజు కుమార్తె పద్మావతీ దేవిని పరిణయమాడుట.",
                    summaryEnglish = "Lord Srinivasa makes the sacred Seven Hills his abode and weds Goddess Padmavathi in a celestial celebration.",
                    paragraphsTelugu = listOf(
                        "భూలోక భక్తులను ఉద్ధరించడానికి శ్రీమహావిష్ణువు శేషాచల (తిరుమల) పర్వతంపై శ్రీనివాసునిగా వేంచేశాడు. వకుళాదేవి మాతృప్రేమతో స్వామిని సేవించింది.",
                        "నారాయణవనం రాజు ఆకాశరాజు కుమార్తె అయిన పద్మావతీ దేవిని వివాహమాడటానికి కుబేరుని వద్ద ఋణం తీసుకుని, సకల దేవతలు మరియు ఋషుల సమక్షంలో వైభవంగా శ్రీనివాస కల్యాణం జరిగింది.",
                        "కలియుగంలో ఏడుకొండల స్వామిని 'ఓం నమో వేంకటేశాయ' అని స్మరించిన ప్రతి భక్తునికి శాంతి, రక్షణ మరియు శుభాలు కలుగుతాయని భక్తుల ప్రగాఢ విశ్వాసం."
                    ),
                    paragraphsEnglish = listOf(
                        "To bless devotees in Kali Yuga, Lord Maha Vishnu descended to the sacred Seven Hills of Tirumala as Lord Srinivasa, lovingly cared for by Vakula Devi.",
                        "With celestial blessings, Lord Srinivasa wedded Princess Padmavathi of Narayanavanam in the grand Srinivasa Kalyanam.",
                        "To this day, millions chant 'Om Namo Venkatesaya' seeking peace, courage, and grace."
                    ),
                    moralTelugu = "కలియుగంలో శరణాగతి మరియు విశ్వాసంతో చేసిన ప్రార్థన సదా ఫలిస్తుంది.",
                    moralEnglish = "Sincere prayer and surrender always bring inner strength and peace.",
                    estimatedMinutes = 5
                )
            )
        ),
        singleStory(
            id = "story_subramanya_kathalu",
            categoryId = "cat_venkateswara",
            deityKey = "subrahmanya",
            deityTelugu = "శ్రీ సుబ్రహ్మణ్య స్వామి",
            titleTelugu = "శ్రీ సుబ్రహ్మణ్య స్వామి కథలు",
            titleEnglish = "Sri Subramanya Swamy Kathalu",
            subtitleTelugu = "షణ్ముఖ ఆవిర్భావం & ప్రణవ మంత్ర ఉపదేశం",
            introTelugu = "దేవసేనాపతి అయిన శ్రీ సుబ్రహ్మణ్య స్వామి (కుమారస్వామి) జ్ఞానోపదేశం, శూరపద్మ సంహారం మరియు శౌర్య గాథలు.",
            introEnglish = "Devotional tales of Lord Subramanya (Kartikeya/Murugan), commander of the celestials and embodiment of spiritual wisdom.",
            keywords = listOf("subramanya", "subrahmanya", "murugan", "kartikeya", "shanmukha", "skanda", "సుబ్రహ్మణ్య", "కుమారస్వామి", "முருகன்"),
            imageRes = R.drawable.img_shiva_temple_1795150293825,
            relatedStoryIds = listOf("story_ganesha_subrahmanya", "story_shiva_puranam", "story_markandeya_charitra"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Skanda Puranam)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "sub_ep1",
                    episodeNumber = 1,
                    titleTelugu = "స్వామినాథుడు — ప్రణవ మంత్ర రహస్యం",
                    titleEnglish = "Swaminatha — The Meaning of Pranava (Om)",
                    summaryTelugu = "తండ్రి పరమశివునికి సైతం ప్రణవ మంత్ర అర్థాన్ని వినయంగా వివరించిన జ్ఞానపండితుడు కుమారస్వామి.",
                    summaryEnglish = "Young Kartikeya humbly expounds the sacred meaning of 'Om' to Lord Shiva, earning the title Swaminatha.",
                    paragraphsTelugu = listOf(
                        "బాల కుమారస్వామి అపారమైన వేదజ్ఞానాన్ని లోకానికి చాటడానికి ఒకనాడు పరమశివుడు సరదాగా 'నాయనా, ప్రణవ మంత్రమైన ఓంకార అర్థం నీకు తెలుసా?' అని అడిగాడు.",
                        "కుమారస్వామి వినయంగా 'తండ్రీ, గురువు స్థానంలో కూర్చుంటేనే మంత్రోపదేశం చేయాలి' అని చెప్పగా, పరమశివుడు శిష్యునిలా కూర్చుని శ్రద్ధగా విన్నాడు.",
                        "బాల సుబ్రహ్మణ్యుడు ఓంకార తత్త్వాన్ని అద్భుతంగా వివరించగా, శివుడు ఆనందించి ఆయనకు 'స్వామినాథుడు' అనే దివ్య నామాన్ని ప్రసాదించాడు."
                    ),
                    paragraphsEnglish = listOf(
                        "To reveal young Kartikeya's profound wisdom to the world, Lord Shiva affectionately asked him the inner meaning of the sacred syllable Om.",
                        "Observing traditional reverence for spiritual teaching, Shiva sat attentively as a student while Kartikeya expounded the essence of Pranava.",
                        "Delighted, Lord Shiva blessed his son with the revered name Swaminatha — teacher even to the Supreme Lord."
                    ),
                    moralTelugu = "జ్ఞానాన్ని ఎవరి వద్ద నుండి అయినా వినయంతో స్వీకరించడం గొప్ప లక్షణం.",
                    moralEnglish = "True greatness lies in receiving wisdom with humility, regardless of age.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_navagraha_kathalu",
            categoryId = "cat_venkateswara",
            deityKey = "navagraha",
            deityTelugu = "శ్రీ నవగ్రహ దేవతలు",
            titleTelugu = "నవగ్రహ కథలు & ధర్మ సందేశం",
            titleEnglish = "Navagraha Kathalu — Stories of the Nine Celestial Guides",
            subtitleTelugu = "సూర్య, చంద్ర, గురు & శనీశ్వర ధర్మ గాథలు",
            introTelugu = "సూర్యుడు, చంద్రుడు, అంగారకుడు, బుధుడు, బృహస్పతి, శుక్రుడు, శని, రాహువు, కేతువు — నవగ్రహ దేవతల సంప్రదాయ పురాణ పరిచయం మరియు ధర్మపాఠాలు.",
            introEnglish = "Traditional Puranic narratives of Surya, Brihaspati, Shani and the Navagrahas highlighting justice, discipline, and righteousness.",
            keywords = listOf("navagraha", "surya", "shani", "guru", "brihaspati", "rahu", "ketu", "నవగ్రహ", "సూర్య", "శని", "नवग्रह"),
            imageRes = R.drawable.img_splash_temple_1795150293439,
            relatedStoryIds = listOf("story_shiva_puranam", "story_vishnu_puranam", "story_hanuman_charitra"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional retelling inspired by Puranic Navagraha lore)",
            episodes = listOf(
                StoryEpisode(
                    id = "nava_ep1",
                    episodeNumber = 1,
                    titleTelugu = "సూర్య భగవానుడు & శనీశ్వరుని ధర్మన్యాయం",
                    titleEnglish = "Surya Bhagavan & Shani Dev's Fair Justice",
                    summaryTelugu = "ప్రత్యక్ష దైవమైన సూర్యనారాయణుడు మరియు నిష్పక్షపాత కర్మఫల దాత అయిన శనిదేవుని గాథ.",
                    summaryEnglish = "Learn how Surya illuminates the world selflessly and how Shani Dev rewards honesty, patience, and disciplined effort.",
                    paragraphsTelugu = listOf(
                        "నవగ్రహాలకు అధిపతి అయిన సూర్య భగవానుడు ఏడు గుర్రాల రథంపై ప్రతిరోజూ సమయానికి ఉదయిస్తూ సమస్త ప్రాణులకు ఆరోగ్యం, కాంతి మరియు శక్తిని ప్రసాదిస్తాడు.",
                        "సూర్యపుత్రుడైన శనిదేవుడు పరమశివుని తపస్సు ద్వారా కర్మఫల ప్రదాతగా నియమితుడయ్యాడు. ఆయన ఎవరికీ పక్షపాతం చూపకుండా, సత్యం, క్రమశిక్షణ మరియు దీనుల పట్ల కరుణ ఉన్నవారిని ఉన్నత స్థితికి చేరుస్తాడు.",
                        "హనుమాన్ చాలీసా మరియు నవగ్రహ స్తోత్ర పఠనం, సత్కర్మల ఆచరణ మనిషికి మనోధైర్యాన్ని ఇస్తాయి."
                    ),
                    paragraphsEnglish = listOf(
                        "Lord Surya, leader of the Navagrahas, rises punctually each dawn in his seven-horse chariot, gifting light, vitality, and rhythm to all life.",
                        "His son Shani Dev, blessed by Lord Shiva as the impartial dispenser of karma, rewards honesty, humility, hard work, and compassion for those in need.",
                        "Remembering the Navagrahas inspires us to live with punctuality, truthfulness, and steady discipline."
                    ),
                    moralTelugu = "సమయపాలన, నిజాయితీ మరియు సత్కర్మలే అత్యుత్తమ గ్రహశాంతి.",
                    moralEnglish = "Discipline, honesty, and kind actions bring the highest harmony in life.",
                    estimatedMinutes = 4
                )
            )
        ),
        singleStory(
            id = "story_sai_baba_kathalu",
            categoryId = "cat_saints",
            deityKey = "sai",
            deityTelugu = "శ్రీ షిర్డీ సాయిబాబా",
            titleTelugu = "శ్రీ షిర్డీ సాయిబాబా లీలలు",
            titleEnglish = "Sri Shirdi Sai Baba Kathalu",
            subtitleTelugu = "శ్రద్ధా సబూరీ & సర్వమత సమభావన",
            introTelugu = "షిర్డీ ద్వారకామాయిలో సద్గురు సాయిబాబా చూపిన కరుణ, అన్నదాన మహిమ మరియు శ్రద్ధ-సబూరీ బోధనల సంకలనం.",
            introEnglish = "Warm devotional stories from Shirdi highlighting Sai Baba's teachings of Shraddha (faith), Saburi (patience), and compassion for all.",
            keywords = listOf("sai", "sai baba", "saibaba", "shirdi", "sainath", "shraddha", "saburi", "సాయి", "సాయిబాబా", "షిర్డీ", "साईं"),
            imageRes = R.drawable.img_splash_temple_1795150293439,
            relatedStoryIds = listOf("story_devi_vishnu_sai", "story_ramayanam", "story_hanuman_charitra"),
            sourceReference = "సంప్రదాయ భక్తి కథనం (Traditional devotional retelling of Shirdi Sai lore)",
            isKidsFriendly = true,
            episodes = listOf(
                StoryEpisode(
                    id = "sai_ep1",
                    episodeNumber = 1,
                    titleTelugu = "అన్నదాన మహిమ & అందరిలో దైవదర్శనం",
                    titleEnglish = "Compassion for Every Living Being",
                    summaryTelugu = "ఆకలితో ఉన్న ప్రతి ప్రాణికి అన్నం పెట్టడమే తనకు చేసే నిజమైన పూజ అని బోధించిన సాయిబాబా.",
                    summaryEnglish = "Sai Baba teaches that feeding the hungry and treating every creature with kindness is direct worship of the Divine.",
                    paragraphsTelugu = listOf(
                        "షిర్డీలో సాయిబాబా స్వయంగా పెద్ద పాత్రలో వంట చేసి పేదలకు, భక్తులకు, పశుపక్ష్యాదులకు సమంగా వడ్డించేవారు.",
                        "ఒక భక్తురాలు భక్తితో చేసిన భోజనాన్ని బాబాకు తెస్తుండగా మార్గమధ్యలో ఆకలితో ఉన్న ఒక కుక్కకు కొంత ఆహారం పెట్టింది. ద్వారకామాయికి వెళ్ళగానే బాబా 'తల్లీ, ఇప్పుడే నీవు ప్రేమతో పెట్టిన అన్నంతో నా కడుపు నిండింది' అని చిరునవ్వుతో చెప్పారు.",
                        "'సబ్ కా మాలిక్ ఏక్' — సమస్త ప్రాణులలో ఉన్న దైవాన్ని గుర్తించి సేవ చేయడమే నిజమైన భక్తి అని బాబా బోధించారు."
                    ),
                    paragraphsEnglish = listOf(
                        "In Shirdi, Sai Baba joyfully cooked meals in a large pot and shared food with pilgrims, the poor, and every creature that arrived at Dwarakamayi.",
                        "When a devotee shared a portion of her food with a hungry dog on the way to see Baba, he smiled upon her arrival and said her offering had already satisfied him.",
                        "Through simple acts of kindness, Baba taught that serving any living being with love is true worship."
                    ),
                    moralTelugu = "ఆకలితో ఉన్నవారికి సహాయం చేయడమే అత్యున్నత దైవారాధన.",
                    moralEnglish = "Serving those in need is the highest form of devotion.",
                    estimatedMinutes = 4
                )
            )
        )
    )

    val allStories: List<Story> = StoryCatalogBhagavatamAndClassics.allStories + additionalStories + BalalaBhaktiCatalog.stories + courtyardStories
}
