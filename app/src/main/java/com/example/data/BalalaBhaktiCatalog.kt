package com.example.data

import com.example.R
import com.example.model.AppLanguage
import com.example.model.Story
import com.example.model.StoryChapter
import com.example.model.StoryEpisode

/**
 * Balala Bhakti — 12 Complete, Full-Length Children's Devotional Stories in Rich Telugu.
 * Every story contains a full beginning, middle, and ending (5+ paragraphs), clear introduction,
 * practical moral lesson for children, strictly matched deity artwork, and audio narration support.
 */
object BalalaBhaktiCatalog {

    private fun buildBalalaStory(
        id: String,
        deityKey: String,
        deityDisplayTelugu: String,
        titleTelugu: String,
        titleEnglish: String,
        subtitleTelugu: String,
        introTelugu: String,
        introEnglish: String,
        episodeTitleTelugu: String,
        episodeTitleEnglish: String,
        summaryTelugu: String,
        paragraphsTelugu: List<String>,
        paragraphsEnglish: List<String>,
        moralTelugu: String,
        moralEnglish: String,
        estimatedMinutes: Int,
        keywords: List<String>,
        relatedStoryIds: List<String>
    ): Story {
        val imageRes = DeityGalleryCatalog.drawableForDeity(deityKey)
        return Story(
            id = id,
            categoryId = "cat_balala_bhakti",
            titleTelugu = titleTelugu,
            subtitleTelugu = subtitleTelugu,
            introTelugu = introTelugu,
            searchKeywords = keywords + listOf("balala", "kids", "children", "బాలల", "పిల్లల"),
            imageRes = imageRes,
            isKidsFriendly = true,
            deityKey = deityKey,
            deityDisplayTelugu = deityDisplayTelugu,
            titleEnglish = titleEnglish,
            subtitleEnglish = subtitleTelugu,
            introEnglish = introEnglish,
            availableLanguages = listOf(AppLanguage.TELUGU, AppLanguage.ENGLISH),
            sourceReference = "బాలల భక్తి కథా సంకలనం (Divya Kathalu Children's Edition)",
            relatedStoryIds = relatedStoryIds,
            chapters = listOf(
                StoryChapter(
                    id = "${id}_ch1",
                    chapterNumber = 1,
                    titleTelugu = "సంపూర్ణ బాలల కథ",
                    subtitleTelugu = deityDisplayTelugu,
                    titleEnglish = titleEnglish,
                    episodes = listOf(
                        StoryEpisode(
                            id = "${id}_ep1",
                            episodeNumber = 1,
                            titleTelugu = episodeTitleTelugu,
                            titleEnglish = episodeTitleEnglish,
                            summaryTelugu = summaryTelugu,
                            summaryEnglish = introEnglish,
                            paragraphsTelugu = paragraphsTelugu,
                            paragraphsEnglish = paragraphsEnglish,
                            moralTelugu = moralTelugu,
                            moralEnglish = moralEnglish,
                            estimatedMinutes = estimatedMinutes
                        )
                    )
                )
            )
        )
    }

    val stories: List<Story> = listOf(
        // 1. Lord Krishna — Butter & Vishwaroopa in Mouth
        buildBalalaStory(
            id = "balala_krishna_butter",
            deityKey = "krishna",
            deityDisplayTelugu = "బాలకృష్ణుడు",
            titleTelugu = "బాలకృష్ణుని వెన్న దొంగతనం & నోటిలో విశ్వరూపం",
            titleEnglish = "Little Krishna, Sweet Butter & The Universe in His Mouth",
            subtitleTelugu = "ప్రేమ, ఆనందం & తల్లి యశోద వాత్సల్యం",
            introTelugu = "రేపల్లెలో బాలకృష్ణుడు తన మిత్రులతో కలిసి చేసే చిలిపి ఆటలు మరియు తల్లి యశోదకు తన చిన్ని నోటిలో సమస్త బ్రహ్మాండాన్ని చూపిన అద్భుత కథ.",
            introEnglish = "How playful little Krishna shared butter with his friends and showed Mother Yashoda the entire universe inside his tiny mouth.",
            episodeTitleTelugu = "మట్టి తిన్న కృష్ణయ్య — తల్లి యశోద ఆశ్చర్యం",
            episodeTitleEnglish = "Mother Yashoda Sees the Universe",
            summaryTelugu = "బాలకృష్ణుడు స్నేహితులతో వెన్న పంచుకున్న లీల మరియు యశోదమ్మకు విశ్వరూప దర్శనం కలిగిన సంపూర్ణ కథ.",
            paragraphsTelugu = listOf(
                "పూర్వం యమునా నదీ తీరాన ఉన్న సుందరమైన గోకులంలో నందుడు, యశోదమ్మల ముద్దుల కుమారుడైన బాలకృష్ణుడు పెరుగుతుండేవాడు. నల్లని మేఘం లాంటి ఛాయ, తలపై నెమలి పింఛం, చిరునవ్వుతో కృష్ణయ్య ఎక్కడికి వెళ్ళినా అక్కడ ఆనందం వెల్లివిరిసేది.",
                "కృష్ణయ్యకు వెన్న అంటే ఎంతో ఇష్టం. తాను ఒక్కడే తినకుండా తన మిత్రులైన సుదాముడు, మధుమంగళుడు మరియు చిన్ని కోతులకు కూడా ఎత్తైన ఉట్లపై ఉన్న కుండల నుండి వెన్న తీసి పంచిపెట్టేవాడు. గోపికలు సరదాగా యశోదమ్మకు ఫిర్యాదు చేసినా, కృష్ణయ్య అమాయకమైన చూపు చూసి వాళ్ళే నవ్వుకునేవారు.",
                "ఒకరోజు ఉదయం కృష్ణయ్య, బలరాముడు మరియు మిత్రులంతా పెరట్లో మట్టితో బొమ్మలు చేస్తూ ఆడుకుంటున్నారు. ఆటల మధ్యలో కృష్ణయ్య సరదాగా కాస్త మట్టిని నోట్లో వేసుకున్నాడని పిల్లలంతా పరిగెత్తుకుంటూ వెళ్ళి యశోదమ్మకు చెప్పారు.",
                "యశోదమ్మ ఆందోళనతో కృష్ణయ్య దగ్గరకు వచ్చి, 'కన్నా! మట్టి తిన్నావా? కడుపు నొప్పి వస్తుంది కదా, నిజం చెప్పు!' అని అడిగింది. అప్పుడు కృష్ణయ్య తన చిన్ని చేతులతో కళ్ళు నలుపుకుంటూ 'అమ్మా! నేను అసలు మట్టి తినలేదు. నమ్మకపోతే నా నోరు చూడు' అన్నాడు.",
                "యశోదమ్మ 'సరే నోరు తెరువు చూద్దాం' అనగానే కృష్ణయ్య 'ఆ...' అని తన చిన్ని నోరు తెరిచాడు. ఆ క్షణం యశోదమ్మ ఆశ్చర్యంతో స్తంభించిపోయింది! కృష్ణయ్య నోటిలో మట్టికి బదులు సూర్యుడు, చంద్రుడు, మెరిసే నక్షత్రాలు, మహా సముద్రాలు, పర్వతాలు, గోకులం — ఆఖరికి తన ఒడిలో కూర్చున్న కృష్ణయ్యతో సహా సమస్త విశ్వం కనిపించింది.",
                "ఆ దివ్య దృశ్యాన్ని చూసి యశోదమ్మ తన బిడ్డ సాక్షాత్తు శ్రీమహావిష్ణువు అని గ్రహించి నమస్కరించింది. వెంటనే కృష్ణయ్య తన మాయను ఉపసంహరించి చిరునవ్వుతో తల్లి మెడను చుట్టుకుని 'అమ్మా ఆకలేస్తోంది, వెన్న పెట్టు' అనగానే యశోదమ్మ ప్రేమతో తన ముద్దుల కన్నయ్యను హత్తుకుంది."
            ),
            paragraphsEnglish = listOf(
                "In joyful Gokula by the Yamuna River lived little Krishna, beloved son of Nanda and Yashoda, whose warm smile lit up every home.",
                "Krishna loved freshly churned butter—not only for himself, but to share generously with his friends and even playful monkeys.",
                "One morning while playing in the courtyard, his friends ran to Mother Yashoda saying little Krishna had eaten a pinch of clay.",
                "Worried for her child, Yashoda gently asked him to tell the truth and open his mouth so she could check.",
                "When little Krishna opened his mouth, Yashoda gasped in wonder—inside shone the sun, moon, stars, oceans, mountains, and the entire universe!",
                "Overwhelmed with awe and love, Yashoda embraced her divine child as Krishna playfully smiled and asked for sweet butter."
            ),
            moralTelugu = "మన వద్ద ఉన్న మంచి వస్తువులను స్నేహితులతో పంచుకోవడం, తల్లిదండ్రులను ప్రేమించడం మరియు ప్రతి ప్రాణిలో దైవాన్ని చూడటం గొప్ప గుణం.",
            moralEnglish = "Sharing joyfully with friends, loving our parents, and seeing the Divine in all creation brings true happiness.",
            estimatedMinutes = 5,
            keywords = listOf("krishna", "butter", "yashoda", "vishwaroopam", "కృష్ణ", "వెన్న", "యశోద"),
            relatedStoryIds = listOf("balala_krishna_kaliya", "story_bhagavatam", "story_krishna_leelalu")
        ),

        // 2. Lord Krishna — Kaliya Mardanam
        buildBalalaStory(
            id = "balala_krishna_kaliya",
            deityKey = "krishna",
            deityDisplayTelugu = "బాలకృష్ణుడు",
            titleTelugu = "బాలకృష్ణుని ధైర్యం — కాళీయ మర్దనం",
            titleEnglish = "Young Krishna's Courage — Subduing Kaliya",
            subtitleTelugu = "ప్రకృతి రక్షణ, ధైర్యం & క్షమాగుణం",
            introTelugu = "యమునా నదిని విషపూరితం చేసిన భయంకర కాళీయ సర్పాన్ని బాలకృష్ణుడు తన ధైర్యంతో అదుపు చేసి, ప్రకృతిని మరియు గోకుల వాసులను కాపాడిన కథ.",
            introEnglish = "How brave little Krishna purified the Yamuna River by subduing the proud serpent Kaliya and teaching him humility and kindness.",
            episodeTitleTelugu = "యమునా నది శుద్ధి & కాళీయుని పడగలపై నాట్యం",
            episodeTitleEnglish = "Dancing on Kaliya to Save the Yamuna",
            summaryTelugu = "విషపూరితమైన యమునా జలాలను శుభ్రపరిచి కాళీయునిలో అహంకారాన్ని తొలగించిన బాలకృష్ణుని సాహస గాథ.",
            paragraphsTelugu = listOf(
                "గోకులంలోని అందమైన యమునా నది ఒడ్డున ఒక లోతైన మడుగులో కాళీయుడు అనే అహంకారపూరితమైన మహాసర్పం నివసించేది. దాని విషం వల్ల ఆ ప్రాంతంలోని నీరంతా నల్లగా మారిపోయింది. ఆ నీరు తాగిన పక్షులు, ఆవులు అస్వస్థతకు గురయ్యేవి.",
                "ఒక వేసవి రోజున బాలకృష్ణుడు తన గోపబాలురతో కలిసి ఆవులను మేపుతూ యమునా తీరానికి వచ్చాడు. దాహంతో ఉన్న కొందరు పిల్లలు, లేగదూడలు తెలియక ఆ విషపు మడుగులోని నీరు తాగి స్పృహ తప్పి పడిపోయారు.",
                "తన మిత్రుల బాధను చూసిన బాలకృష్ణుడు తన అమృతమయమైన కరుణా దృష్టితో వారందరినీ తిరిగి ఆరోగ్యవంతులను చేశాడు. ఇకపై ఎవరికీ హాని జరగకూడదని నిర్ణయించుకుని, నది ఒడ్డునున్న పెద్ద కదంబ చెట్టుపైకి ఎక్కి ఏమాత్రం భయం లేకుండా మడుగులోకి దూకాడు.",
                "నీటిలో పెద్ద శబ్దం విని ఆగ్రహంతో బయటకు వచ్చిన కాళీయుడు తన వంద పడగలను విప్పి బాలకృష్ణుని చుట్టేశాడు. ఒడ్డునున్న యశోద, నందుడు, గోపాలకులు భయంతో కన్నీళ్ళు పెట్టుకున్నారు. కానీ కృష్ణయ్య చిరునవ్వుతో తన శరీరాన్ని భారీగా పెంచి కాళీయుని పట్టును విడిపించుకున్నాడు.",
                "వెంటనే బాలకృష్ణుడు వేగంగా ఎగిరి కాళీయుని పడగలపైకి ఎక్కి దివ్యమైన నాట్యం చేయడం మొదలుపెట్టాడు. కృష్ణుని పాదాల తాకిడికి కాళీయుని అహంకారం అంతా నశించిపోయింది. నాగపత్నులు భక్తితో కృష్ణుని ప్రార్థించి తమ భర్తను క్షమించమని వేడుకున్నారు.",
                "దయామయుడైన బాలకృష్ణుడు కాళీయుని క్షమించి, 'ఇకపై ఏ ప్రాణికీ హాని చేయకుండా సముద్రంలోని రమణక ద్వీపానికి వెళ్ళి శాంతిగా జీవించు' అని ఆదేశించాడు. కాళీయుడు కృష్ణునికి నమస్కరించి వెళ్ళిపోగానే యమునా నది మళ్ళీ స్వచ్ఛంగా, తియ్యగా ప్రవహించసాగింది."
            ),
            paragraphsEnglish = listOf(
                "In a deep pool of the Yamuna River lived Kaliya, a proud multi-headed serpent whose venom polluted the river water and harmed nearby trees and birds.",
                "One warm afternoon, Krishna's friends and calves accidentally drank from the poisoned water and fainted along the riverbank.",
                "With his loving glance, Krishna revived them immediately and decided to make the river safe for every creature. Climbing a tall Kadamba tree, he leaped bravely into the dark waters.",
                "Furious at the disturbance, Kaliya rose and coiled tightly around little Krishna while the villagers watched anxiously from the shore.",
                "Expanding himself effortlessly, Krishna freed himself and leaped gracefully onto Kaliya's hoods, dancing rhythmically until the serpent's pride completely vanished.",
                "When Kaliya and his family humbly apologized, merciful Krishna spared his life and sent him peacefully to the distant ocean, leaving the Yamuna sparkling clean once more."
            ),
            moralTelugu = "నదులను, ప్రకృతిని శుభ్రంగా కాపాడుకోవాలి; తప్పు తెలుసుకుని క్షమాపణ కోరిన వారిని దయతో క్షమించాలి.",
            moralEnglish = "Protect rivers and nature bravely, and show mercy when someone genuinely regrets their mistake.",
            estimatedMinutes = 5,
            keywords = listOf("kaliya", "krishna", "yamuna", "courage", "కాళీయ", "కృష్ణ"),
            relatedStoryIds = listOf("balala_krishna_butter", "story_bhagavatam", "story_krishna_leelalu")
        ),

        // 3. Lord Rama — Gurukul Discipline & Protection of Sage Vishwamitra's Yagna
        buildBalalaStory(
            id = "balala_rama_gurukul",
            deityKey = "rama",
            deityDisplayTelugu = "బాల శ్రీరాముడు",
            titleTelugu = "బాల శ్రీరాముని గురుభక్తి & విశ్వామిత్ర యాగ రక్షణ",
            titleEnglish = "Young Rama's Obedience & Guarding Sage Vishwamitra's Yagna",
            subtitleTelugu = "వినయం, క్రమశిక్షణ & ధర్మరక్షణ",
            introTelugu = "బాల్యం నుండే తల్లిదండ్రులకు, గురువులకు విధేయుడిగా ఉండి, చిన్న వయస్సులోనే విశ్వామిత్ర మహర్షి యాగాన్ని రక్షించిన బాల శ్రీరాముని ఆదర్శ కథ.",
            introEnglish = "How young Prince Rama practiced discipline and humility in the gurukul and fearlessly protected Sage Vishwamitra's sacred ritual.",
            episodeTitleTelugu = "గురువు మాటే వేదం — బాలరాముని సాహసం",
            episodeTitleEnglish = "Respecting Elders & Standing for Dharma",
            summaryTelugu = "వసిష్ఠుల వద్ద విద్యనభ్యసించి, విశ్వామిత్ర మహర్షి వెంట వెళ్ళి ధర్మాన్ని కాపాడిన బాల శ్రీరామలక్ష్మణుల పూర్తి కథ.",
            paragraphsTelugu = listOf(
                "అయోధ్య నగరంలో దశరథ మహారాజు కుమారులైన రామ, లక్ష్మణ, భరత, శత్రుఘ్నులు నలుగురూ ఎంతో అన్యోన్యంగా పెరిగారు. వారిలో పెద్దవాడైన శ్రీరాముడు ఎప్పుడూ సత్యమే మాట్లాడేవాడు, పెద్దలకు నమస్కరించకుండా రోజును ప్రారంభించేవాడు కాదు.",
                "వసిష్ఠ మహర్షి గురుకులంలో రాముడు రాజకుమారుడనే గర్వం లేకుండా అందరితో కలిసి విద్య, విలువిద్య, నీతిశాస్త్రాలు నేర్చుకున్నాడు. ఏ పనైనా శ్రద్ధగా, ఓర్పుతో పూర్తి చేయడం రాముని ప్రత్యేకత.",
                "ఒకరోజు బ్రహ్మర్షి విశ్వామిత్రుడు అయోధ్యకు వచ్చి, 'రాజా! అరణ్యంలో నేను చేసే పవిత్ర యాగాన్ని మారీచ, సుబాహు అనే రాక్షసులు అడ్డుకుంటున్నారు. ఆ యాగాన్ని కాపాడటానికి మీ కుమారుడైన రాముని నాతో పంపండి' అని అడిగారు.",
                "తన చిన్నారి కుమారుడిని అడవికి పంపడానికి దశరథుడు మొదట సంకోచించినా, గురువు వసిష్ఠుని మాట విని రాముని, లక్ష్మణుని ఆశీర్వదించి పంపాడు. రాముడు ఏమాత్రం భయపడకుండా వినయంగా గురువు వెంట నడిచాడు.",
                "దారిలో విశ్వామిత్ర మహర్షి రాముని వినయానికి మెచ్చి 'బల, అతిబల' అనే దివ్య విద్యలను ఉపదేశించాడు. వాటి ప్రభావంతో ఆకలి, దాహం, అలసట లేకుండా రామలక్ష్మణులు ఆరు రోజుల పాటు రాత్రింబవళ్ళు మేల్కొని యాగశాలను కాపలా కాశారు.",
                "ఆరవ రోజున యాగాన్ని చెడగొట్టడానికి వచ్చిన రాక్షసులను శ్రీరాముడు తన అస్త్రవిద్యతో ఓడించి, మహర్షి యాగాన్ని నిర్విఘ్నంగా పూర్తి చేయించాడు. తల్లిదండ్రుల గౌరవాన్ని నిలబెట్టిన బాల శ్రీరాముని ఋషులంతా ఆశీర్వదించారు."
            ),
            paragraphsEnglish = listOf(
                "In the kingdom of Ayodhya, Prince Rama grew up alongside Lakshmana, Bharata, and Shatrughna, beloved by everyone for his truthfulness and gentle manners.",
                "At Sage Vashishta's gurukul, Rama studied archery, scriptures, and ethics without any pride of royalty, always bowing respectfully to his teachers.",
                "One day, Sage Vishwamitra arrived asking King Dasharatha to send young Rama to guard a sacred forest ritual being disrupted by fierce demons.",
                "Honoring his father's promise and Sage Vashishta's counsel, Rama and Lakshmana walked calmly behind Vishwamitra into the deep forest.",
                "Pleased by Rama's humility, Sage Vishwamitra taught him special mantras that kept away hunger and fatigue. For six days and nights, the brothers stayed alert guarding the sanctuary.",
                "When the disruptive forces attacked, Rama calmly defended the ritual with skillful archery, earning the blessings of all the sages."
            ),
            moralTelugu = "తల్లిదండ్రుల మాటను గౌరవించడం, గురువుల వద్ద వినయంగా నేర్చుకోవడం మరియు మంచి పనులకు అండగా నిలబడటం మనల్ని ఉత్తములుగా తీర్చిదిద్దుతాయి.",
            moralEnglish = "Humility toward teachers, obedience to parents, and standing bravely for good make us truly noble.",
            estimatedMinutes = 5,
            keywords = listOf("rama", "gurukul", "vishwamitra", "discipline", "రాముడు", "గురుభక్తి"),
            relatedStoryIds = listOf("story_ramayanam", "balala_shabari_devotion", "balala_shravana_kumara")
        ),

        // 4. Lord Hanuman — Flying to the Sun & Learning Humility
        buildBalalaStory(
            id = "balala_hanuman_sun",
            deityKey = "hanuman",
            deityDisplayTelugu = "బాల హనుమంతుడు",
            titleTelugu = "బాల హనుమంతుడు — సూర్యబింబ పయనం & వినయ పాఠం",
            titleEnglish = "Little Hanuman's Flight to the Sun & Lesson of Humility",
            subtitleTelugu = "అమిత బలం, విద్య & వినయం",
            introTelugu = "ఉదయిస్తున్న సూర్యుడిని తియ్యని మామిడి పండు అనుకుని ఆకాశంలోకి ఎగిరిన బాల హనుమంతుడు, ఆపై సూర్యదేవుని వద్దే గొప్ప విద్యావంతునిగా ఎదిగిన పూర్తి కథ.",
            introEnglish = "The joyful story of baby Hanuman flying toward the rising sun thinking it was a fruit, receiving celestial blessings, and becoming Surya's humblest student.",
            episodeTitleTelugu = "సూర్యుడే గురువు — బాల మారుతి జ్ఞానయాత్ర",
            episodeTitleEnglish = "From Playful Flight to Brilliant Scholar",
            summaryTelugu = "బాల ఆంజనేయుని అద్భుత బాల్యం, దేవతల ఆశీస్సులు మరియు సూర్యభగవానుని వద్ద వినయంగా విద్య నేర్చుకున్న కథ.",
            paragraphsTelugu = listOf(
                "అంజనాద్రి పర్వతంపై అంజనాదేవి, కేసరి దంపతులకు వాయుదేవుని ఆశీస్సులతో తేజోవంతుడైన బాల మారుతి జన్మించాడు. పుట్టినప్పటి నుండే ఆ చిన్నారిలో అంతులేని ఉత్సాహం, అపారమైన బలం ఉండేది.",
                "ఒకరోజు ఉదయం తల్లి అంజనాదేవి అడవిలో పండ్లు తీసుకురావడానికి వెళ్ళింది. ఆకలితో ఉన్న బాల మారుతి తూర్పు ఆకాశంలో బంగారు రంగులో మెరుస్తున్న సూర్యుడిని చూసి, అది పెద్ద తియ్యని మామిడి పండు అనుకున్నాడు.",
                "వెంటనే చిన్నారి మారుతి గాలిలోకి ఎగిరి వేగంగా సూర్యుని వైపు ప్రయాణించాడు. ఆ అద్భుతాన్ని చూసిన వాయుదేవుడు తన కుమారునికి వేడి తగలకుండా చల్లని గాలిని వీచాడు. బ్రహ్మ, ఇంద్ర, సూర్య దేవతలంతా బాలుని నిర్మల హృదయానికి మెచ్చి అద్భుతమైన వరాలను, చిరంజీవిత్వాన్ని ప్రసాదించారు.",
                "కొన్నాళ్ళకు మునులు మారుతి శక్తి లోకకల్యాణానికి ఉపయోగపడాలని ఆశీర్వదించడంతో, హనుమంతుడు అత్యంత వినయశీలిగా మారాడు. గొప్ప జ్ఞానం సంపాదించాలనే కోరికతో స్వయంగా సూర్యభగవానుడినే తన గురువుగా ఎంచుకున్నాడు.",
                "'నాయనా! నా రథం ఒక్క క్షణం కూడా ఆగకుండా తిరుగుతూ ఉంటుంది, నీకు పాఠం ఎలా చెప్పను?' అని సూర్యుడు అడిగాడు. అప్పుడు హనుమంతుడు వినయంగా, 'గురుదేవా! మీరు ఆగనక్కర్లేదు, నేను మీ రథానికి ఎదురుగా వెనక్కి నడుస్తూ శ్రద్ధగా వింటాను' అని చెప్పాడు.",
                "ఆ అద్భుతమైన పట్టుదలతో, ఏకాగ్రతతో హనుమంతుడు సూర్యదేవుని వద్ద సకల వేదాలు, నవ వ్యాకరణాలు నేర్చుకుని 'బుద్ధిమతాం వరిష్ఠం' అని కీర్తి పొందాడు. బలం ఎంత ఉన్నా వినయం, చదువు ఉన్నప్పుడే మనిషి గొప్పవాడవుతాడని హనుమంతుడు నిరూపించాడు."
            ),
            paragraphsEnglish = listOf(
                "On Anjanadri hill, little Maruti was born to Anjana Devi and Kesari with the blessings of Vayu, the wind god, brimming with boundless energy.",
                "One bright morning, feeling hungry while his mother gathered fruits, baby Hanuman mistook the glowing golden sunrise for a sweet ripe mango.",
                "Leaping skyward at wind-speed, he astonished the heavens! Moved by his innocence, the celestials blessed him with strength, protection, and wisdom.",
                "Growing up humble and eager to learn, Hanuman chose Surya Bhagavan himself as his teacher to master all scriptures and grammar.",
                "When Surya explained his chariot never stops moving, Hanuman respectfully flew backward facing the chariot day after day without missing a single word.",
                "Through tireless focus and humility, Hanuman became the wisest scholar and most devoted servant of Lord Rama."
            ),
            moralTelugu = "ఎంత శక్తి ఉన్నా వినయం కలిగి ఉండాలి; పట్టుదలతో చదువుకుంటే ఎలాంటి కష్టమైన విద్యనైనా సాధించవచ్చు.",
            moralEnglish = "True strength shines brightest with humility, and sincere effort conquers any learning challenge.",
            estimatedMinutes = 5,
            keywords = listOf("hanuman", "sun", "surya", "balala", "హనుమాన్", "సూర్యుడు"),
            relatedStoryIds = listOf("story_hanuman_charitra", "story_hanuman_chalisa", "story_ramayanam")
        ),

        // 5. Lord Ganesha — Parents Are the Whole Universe
        buildBalalaStory(
            id = "balala_ganesha_parents",
            deityKey = "ganesha",
            deityDisplayTelugu = "బాల గణేశుడు",
            titleTelugu = "బాల గణేశుడు — తల్లిదండ్రులే సమస్త విశ్వం",
            titleEnglish = "Little Ganesha — Parents Are the Entire Universe",
            subtitleTelugu = "మాతాపితరుల గౌరవం & సమయస్ఫూర్తి",
            introTelugu = "జ్ఞాన ఫలం కోసం జరిగిన విశ్వప్రదక్షిణ పోటీలో బాల గణేశుడు తన వివేకంతో, తల్లిదండ్రుల పట్ల ఉన్న అపారమైన ప్రేమతో విజేతగా నిలిచిన హృద్యమైన కథ.",
            introEnglish = "How wise little Ganesha won the cosmic race by circumambulating Lord Shiva and Goddess Parvati, proving that parents are our entire world.",
            episodeTitleTelugu = "జ్ఞాన ఫలం — వినాయకుడి అద్భుత వివేకం",
            episodeTitleEnglish = "Ganesha's Wise Victory of Love",
            summaryTelugu = "తల్లిదండ్రులను మించిన దైవం లేదని ప్రపంచానికి చాటిచెప్పిన బాల గణపతి కథ.",
            paragraphsTelugu = listOf(
                "మంచుతో కప్పబడిన పవిత్ర కైలాస పర్వతంపై పరమశివుడు, పార్వతీదేవి తమ ఇద్దరు కుమారులైన గణేశుడు మరియు కుమారస్వామితో ఆనందంగా నివసించేవారు.",
                "ఒకరోజు నారద మహర్షి కైలాసానికి వచ్చి ఒక అరుదైన బంగారు 'జ్ఞాన ఫలం' తీసుకువచ్చారు. ఈ పండును ముక్కలు చేయకుండా ఒకరికి మాత్రమే ఇవ్వాలని చెప్పారు. అప్పుడు తల్లిదండ్రులు ఇద్దరు పిల్లలకు ఒక సరదా పోటీ పెట్టారు.",
                "'ఎవరైతే ముందుగా సకల భూమండలాన్ని మూడుసార్లు ప్రదక్షిణ చేసి తిరిగి వస్తారో వారికే ఈ జ్ఞాన ఫలం లభిస్తుంది' అని శివపార్వతులు ప్రకటించారు.",
                "వెంటనే వేగవంతుడైన కుమారస్వామి తన మయూర వాహనంపై ఎక్కి క్షణాల్లో ఆకాశంలోకి ఎగిరి ప్రపంచ యాత్రకు బయలుదేరాడు. తన చిన్న ఎలుక వాహనంపై ఉన్న గణేశుడు కాసేపు ప్రశాంతంగా ఆలోచించాడు.",
                "తనకు ఒక అద్భుతమైన ఆలోచన రాగానే గణేశుడు చిరునవ్వుతో లేచి, ఆసనంపై కూర్చున్న తల్లి పార్వతీదేవి, తండ్రి పరమశివునికి భక్తితో చేతులు జోడించి మూడుసార్లు ప్రదక్షిణ చేసి పాదాలకు నమస్కరించాడు.",
                "'అమ్మా, నాన్నా! నాకు మీరే సమస్త విశ్వం, సకల పుణ్యతీర్థాలు మీ పాదాల వద్దే ఉన్నాయి' అన్న గణేశుని హృదయపూర్వక మాటలకు శివపార్వతులు ఆనందంతో పొంగిపోయారు. వివేకానికి, మాతాపితరుల భక్తికి మెచ్చి ఆ జ్ఞాన ఫలాన్ని గణేశునికి ఇచ్చి, ప్రతి శుభకార్యంలో ప్రథమ పూజ్యుడిగా ఆశీర్వదించారు."
            ),
            paragraphsEnglish = listOf(
                "High on peaceful Mount Kailasa lived Lord Shiva and Goddess Parvati with their two beloved sons, Ganesha and Kartikeya.",
                "One day Sage Narada brought a rare divine Mango of Wisdom that could not be sliced and had to be gifted whole to one child.",
                "Shiva and Parvati announced a friendly contest: whoever circled the entire world three times first would receive the sacred fruit.",
                "Swift Kartikeya immediately soared across the skies on his peacock, while Ganesha paused calmly and thought deeply with a gentle smile.",
                "Folding his hands respectfully, Ganesha walked lovingly around his mother Parvati and father Shiva three times and bowed at their feet.",
                "'To me, Mother and Father, you are the entire universe,' Ganesha said softly. Delighted by his wisdom and devotion, they awarded him the fruit and blessed him as the first-worshipped deity."
            ),
            moralTelugu = "తల్లిదండ్రులను గౌరవించడమే అన్ని పుణ్యాలకన్నా గొప్పది; కంగారు పడకుండా ప్రశాంతంగా ఆలోచిస్తే ఏ సమస్యనైనా పరిష్కరించవచ్చు.",
            moralEnglish = "Honoring our parents is the highest virtue, and calm wisdom accomplishes what haste cannot.",
            estimatedMinutes = 5,
            keywords = listOf("ganesha", "vinayaka", "parents", "wisdom", "వినాయకుడు", "గణేశ"),
            relatedStoryIds = listOf("story_ganesha_kathalu", "balala_shravana_kumara", "story_shiva_puranam")
        ),

        // 6. Lord Shiva & Markandeya — Fearless Devotion
        buildBalalaStory(
            id = "balala_markandeya_shiva",
            deityKey = "shiva",
            deityDisplayTelugu = "శ్రీ పరమశివుడు & బాల మార్కండేయుడు",
            titleTelugu = "బాల మార్కండేయుడు — నిర్భయ శివభక్తి",
            titleEnglish = "Young Markandeya — Fearless Devotion to Lord Shiva",
            subtitleTelugu = "నిర్భయత్వం, ప్రార్థన & శివానుగ్రహం",
            introTelugu = "కేవలం పదహారేళ్ళ ఆయుష్షు మాత్రమే ఉన్న బాల మార్కండేయుడు భయపడకుండా పరమశివుని శరణు కోరి చిరంజీవిగా ఆశీర్వదించబడిన స్ఫూర్తిదాయక కథ.",
            introEnglish = "How brave sixteen-year-old Markandeya overcame fear through pure prayer to Lord Shiva and received the blessing of eternal youth.",
            episodeTitleTelugu = "ఓం నమః శివాయ — మృత్యుంజయ రక్షణ",
            episodeTitleEnglish = "Protected by Lord Shiva's Grace",
            summaryTelugu = "భయాన్ని వీడి నిశ్చల భక్తితో శివుని ప్రార్థించిన బాల మార్కండేయుని సంపూర్ణ కథ.",
            paragraphsTelugu = listOf(
                "మృకండ మహర్షి, మరుద్వతి దంపతులు ఎంతో సత్ప్రవర్తన గలవారు. వారికి సంతానం కోసం తపస్సు చేయగా పరమశివుడు ప్రత్యక్షమై, 'నూరేళ్ళు జీవించే సాధారణ కుమారుడు కావాలా, లేక పదహారేళ్ళే జీవించే అపార జ్ఞానవంతుడైన కుమారుడు కావాలా?' అని అడిగాడు.",
                "మహర్షి దంపతులు సద్గుణాలు, జ్ఞానం ఉన్న కుమారుడే కావాలని కోరుకున్నారు. అలా జన్మించిన తేజోవంతుడైన బాలుడే మార్కండేయుడు. చిన్ననాటి నుండే ఆయన వేదాలు, సత్ప్రవర్తన మరియు శివభక్తిని ఎంతో శ్రద్ధగా నేర్చుకున్నాడు.",
                "మార్కండేయునికి పదహారవ ఏట ఆఖరి రోజు సమీపిస్తుండగా తల్లిదండ్రులు కన్నీళ్ళతో బాధపడటం చూశాడు. కారణం తెలుసుకున్న ఆ బాలుడు ఏమాత్రం కంగారు పడకుండా 'అమ్మా, నాన్నా! మీరు బాధపడకండి. సకల లోకాలను కాపాడే పరమశివుడు మనకు అండగా ఉన్నాడు' అని ధైర్యం చెప్పాడు.",
                "ఆ రోజు ఉదయమే మార్కండేయుడు స్నానం చేసి, బిల్వదళాలతో, పూలతో శివాలయానికి వెళ్ళి మహామృత్యుంజయ మంత్రాన్ని భక్తితో జపిస్తూ ధ్యానంలో కూర్చున్నాడు.",
                "యమధర్మరాజు సమయం ఆసన్నమైందని రాగానే, మార్కండేయుడు భయపడకుండా శివలింగాన్ని ప్రేమతో ఆలింగనం చేసుకుని 'ఓం నమః శివాయ' అని ప్రార్థించాడు. ఆ క్షణమే ఆలయమంతా దివ్య కాంతితో నిండిపోయింది.",
                "సాక్షాత్తు పరమశివుడు లింగం నుండి ప్రత్యక్షమై తన భక్తునికి అభయమిచ్చాడు. మార్కండేయుని నిర్మల భక్తికి, ధైర్యానికి మెచ్చి 'నీవు ఎప్పటికీ పదహారేళ్ళ చిరంజీవిగా, గొప్ప ఋషిగా వర్ధిల్లుతావు' అని ఆశీర్వదించి తల్లిదండ్రుల వద్దకు ఆనందంగా పంపాడు."
            ),
            paragraphsEnglish = listOf(
                "Sage Mrikandu and his wife Marudvati prayed to Lord Shiva and chose to welcome a wise, kind-hearted son named Markandeya, even though his earthly life was foretold to be only sixteen years.",
                "Growing up bright and compassionate, Markandeya learned scriptures swiftly and filled his home with joy and gentle prayer.",
                "When his sixteenth year neared its final day and he noticed his parents weeping quietly, Markandeya comforted them calmly instead of giving in to fear.",
                "He walked to the peaceful Shiva temple, offered fresh bilva leaves and flowers, and chanted the Maha Mrityunjaya Mantra with complete faith.",
                "When the moment of trial arrived, young Markandeya embraced the sacred Shivalinga fearlessly, chanting 'Om Namah Shivaya' with total trust.",
                "Radiant with compassion, Lord Shiva appeared to protect his devotee and blessed Markandeya to remain eternally sixteen and a great sage."
            ),
            moralTelugu = "కష్ట సమయాలలో భయపడకుండా ధైర్యంతో, సదా దైవంపై విశ్వాసంతో ముందుకు సాగితే తప్పక శుభం జరుగుతుంది.",
            moralEnglish = "Courage and calm faith during difficult moments always bring inner strength and divine protection.",
            estimatedMinutes = 5,
            keywords = listOf("markandeya", "shiva", "mrityunjaya", "fearless", "మార్కండేయుడు", "శివ"),
            relatedStoryIds = listOf("story_markandeya_charitra", "story_shiva_puranam", "balala_prahlada_truth")
        ),

        // 7. Prahlada — Truth & Unwavering Devotion
        buildBalalaStory(
            id = "balala_prahlada_truth",
            deityKey = "vishnu",
            deityDisplayTelugu = "భక్త ప్రహ్లాదుడు & శ్రీ నరసింహ స్వామి",
            titleTelugu = "భక్త ప్రహ్లాదుడు — సత్యనిష్ఠ & దైవరక్షణ",
            titleEnglish = "Young Prahlada — Truthfulness & Divine Protection",
            subtitleTelugu = "సత్యం, అహింస & నిర్మల భక్తి",
            introTelugu = "ఎన్ని కష్టాలు ఎదురైనా సత్యాన్ని, దైవభక్తిని వీడని బాల ప్రహ్లాదుడిని శ్రీ లక్ష్మీ నరసింహ స్వామి స్తంభం నుండి ఆవిర్భవించి కాపాడిన గొప్ప కథ.",
            introEnglish = "The inspiring story of young Prince Prahlada who never abandoned truth or kindness, and how Lord Narasimha manifested to protect him.",
            episodeTitleTelugu = "ఇందుగలడు అందులేడని సందేహము వలదు",
            episodeTitleEnglish = "God Is Present Everywhere",
            summaryTelugu = "నిర్భయమైన విష్ణుభక్తితో ధర్మాన్ని నిలబెట్టిన బాల ప్రహ్లాదుని సంపూర్ణ కథ.",
            paragraphsTelugu = listOf(
                "పూర్వం హిరణ్యకశిపుడు అనే అహంకారపూరితమైన రాజు ఉండేవాడు. తన రాజ్యంలో ఎవరూ శ్రీమహావిష్ణువును పూజించకూడదని, తననే దేవునిగా కొలవాలని కఠినమైన ఆజ్ఞలు జారీ చేశాడు.",
                "కానీ ఆ రాజు కుమారుడైన చిన్నారి ప్రహ్లాదుడు ఎంతో శాంతస్వభావి, దయామయుడు. నారద మహర్షి ఆశీస్సులతో పుట్టినప్పటి నుండే ఆయన హృదయంలో 'ఓం నమో నారాయణాయ' అనే మంత్రం నిరంతరం ప్రతిధ్వనించేది.",
                "బడిలో తోటి పిల్లలందరికీ ప్రహ్లాదుడు కోపం వదిలి ప్రేమతో ఉండాలని, అన్ని ప్రాణులలో భగవంతుడు ఉన్నాడని నేర్పించేవాడు. ఇది తెలిసిన తండ్రి హిరణ్యకశిపుడు కోపంతో రగిలిపోయి ప్రహ్లాదుడిని తన దారికి తెచ్చుకోవడానికి ఎన్నో కఠిన పరీక్షలు పెట్టాడు.",
                "కొండపై నుండి తోయించినా, అగ్నిలో వేయించినా, మదించిన ఏనుగుల ముందుకు పంపినా ప్రహ్లాదుడు తండ్రిపై కోపం తెచ్చుకోలేదు. ప్రశాంతంగా శ్రీహరిని స్మరిస్తూనే ఉండగా, భగవంతుని కృప ప్రతి ఆపద నుండి ఆ బాలుడిని పూల పాన్పులా రక్షించింది.",
                "ఒకరోజు సాయంత్రం హిరణ్యకశిపుడు సభలో కోపంతో 'నీ హరి ఎక్కడ ఉన్నాడో చూపించు! ఈ స్తంభంలో ఉన్నాడా?' అని గర్జించాడు. అప్పుడు బాల ప్రహ్లాదుడు చిరునవ్వుతో, 'తండ్రీ! ఇందుగలడు అందులేడని సందేహము వలదు — ఎందెందు వెతికినా అందందే శ్రీహరి ఉన్నాడు, ఈ స్తంభంలోనూ ఉన్నాడు' అన్నాడు.",
                "ఆ రాజు తన గదతో స్తంభాన్ని కొట్టగానే, భక్తుని మాటను నిజం చేస్తూ శ్రీమహావిష్ణువు ఉగ్ర నరసింహ రూపంలో స్తంభం నుండి ఆవిర్భవించి రాక్షస అహంకారాన్ని అంతమొందించి, ప్రహ్లాదుని తలపై ప్రేమతో చేయి ఉంచి ఆశీర్వదించాడు."
            ),
            paragraphsEnglish = listOf(
                "Long ago ruled an arrogant king named Hiranyakashipu who forbade anyone in his kingdom from worshipping Lord Vishnu.",
                "Yet his young son Prahlada was gentle, truthful, and filled with pure devotion, softly chanting 'Om Namo Narayanaya' from childhood.",
                "At school, Prahlada taught his friends kindness, patience, and love for all beings. Angered by this, the king subjected young Prahlada to many harsh trials.",
                "Protected by unwavering faith and calm forgiveness, Prahlada emerged unharmed every single time without ever hating his father.",
                "One twilight evening, Hiranyakashipu struck a palace pillar asking whether Vishnu existed inside it. Prahlada replied calmly that God is present everywhere, even within that pillar.",
                "In that instant, Lord Vishnu manifested from the pillar as Sri Narasimha to uphold truth and gently blessed faithful little Prahlada."
            ),
            moralTelugu = "సత్యం మరియు మంచితనం వైపు నిలబడిన వారిని భగవంతుడు ఎప్పుడూ కాపాడుతాడు; ఎవరిపైనా ద్వేషం పెంచుకోకూడదు.",
            moralEnglish = "Standing firmly for truth and kindness without hatred always wins divine grace.",
            estimatedMinutes = 5,
            keywords = listOf("prahlada", "narasimha", "truth", "vishnu", "ప్రహ్లాదుడు", "నరసింహ"),
            relatedStoryIds = listOf("story_prahlada_charitra", "balala_dhruva_star", "story_bhagavatam")
        ),

        // 8. Dhruva — Determination & The Pole Star
        buildBalalaStory(
            id = "balala_dhruva_star",
            deityKey = "vishnu",
            deityDisplayTelugu = "బాల ధ్రువుడు & శ్రీమహావిష్ణువు",
            titleTelugu = "బాల ధ్రువుడు — దృఢ సంకల్పం & ధ్రువ నక్షత్రం",
            titleEnglish = "Little Dhruva — Steadfast Resolve & The Pole Star",
            subtitleTelugu = "పట్టుదల, ఏకాగ్రత & ఆత్మవిశ్వాసం",
            introTelugu = "కేవలం ఐదేళ్ళ వయస్సులోనే దృఢ సంకల్పంతో తపస్సు చేసి, ఆకాశంలో ఎప్పటికీ స్థిరంగా మెరిసే ధ్రువ నక్షత్ర స్థానాన్ని సాధించిన బాల ధ్రువుని అద్భుత గాథ.",
            introEnglish = "How five-year-old Prince Dhruva turned hurt feelings into focused determination and earned the eternal place of the Pole Star.",
            episodeTitleTelugu = "ఐదేళ్ళ బాలుని మహా సంకల్పం",
            episodeTitleEnglish = "A Five-Year-Old's Unshakeable Determination",
            summaryTelugu = "చిన్న వయస్సు అయినా గొప్ప లక్ష్యంతో, ఏకాగ్రతతో శ్రీమహావిష్ణువును దర్శించిన ధ్రువుని పూర్తి కథ.",
            paragraphsTelugu = listOf(
                "ఉత్తానపాద మహారాజుకు సునీతి, సురుచి అనే ఇద్దరు భార్యలు ఉండేవారు. సునీతి కుమారుడు ఐదేళ్ళ చిన్నారి ధ్రువుడు ఎంతో సున్నిత మనస్కుడు, వినయశీలి.",
                "ఒకరోజు తండ్రి సింహాసనంపై కూర్చుని ఉండగా, తండ్రి ఒడిలో కూర్చోవాలనే ముచ్చటతో ధ్రువుడు పరుగెత్తుకుంటూ వెళ్ళాడు. కానీ సవతి తల్లి సురుచి కఠినమైన మాటలతో 'రాజు ఒడిలో కూర్చునే అర్హత నీకు లేదు, కావాలంటే శ్రీమహావిష్ణువును తపస్సు చేసి కోరుకో' అని బాధపెట్టింది.",
                "కన్నీళ్ళతో తన తల్లి సునీతి వద్దకు వెళ్ళిన ధ్రువుడికి ఆమె ఎంతో ఓర్పుగా, 'నాయనా! ఎవరిపైనా కోపం పెట్టుకోకు. అన్నింటికన్నా గొప్ప ఆశ్రయం శ్రీమహావిష్ణువు ఒడే. భక్తితో ఆయన్నే ప్రార్థించు' అని మంచి మార్గం చూపించింది.",
                "తల్లి ఆశీర్వాదం తీసుకుని బాల ధ్రువుడు దృఢమైన సంకల్పంతో అరణ్యానికి బయలుదేరాడు. దారిలో నారద మహర్షి ఆ బాలుని పట్టుదలకు ఆశ్చర్యపోయి, 'ఓం నమో భగవతే వాసుదేవాయ' అనే ద్వాదశాక్షరీ మంత్రాన్ని ఉపదేశించి ధ్యాన విధానాన్ని నేర్పించారు.",
                "మధువనంలోని యమునా తీరంలో కూర్చుని బాల ధ్రువుడు ఎండ, వాన, చలిని లెక్కచేయకుండా సంపూర్ణ ఏకాగ్రతతో శ్రీహరిని ధ్యానించాడు. ఆ చిన్నారి నిష్కల్మష తపస్సుకు ముల్లోకాలూ పులకించిపోయాయి.",
                "స్వయంగా శ్రీమహావిష్ణువు గరుడ వాహనంపై ప్రత్యక్షమై తన పాంచజన్య శంఖాన్ని ధ్రువుని చెంపకు తాకించి అపార జ్ఞానాన్ని ప్రసాదించాడు. రాజుగా ధర్మపాలన చేసిన అనంతరం ఆకాశంలో సప్తర్షులందరూ ప్రదక్షిణ చేసే శాశ్వత 'ధ్రువ నక్షత్ర' స్థానాన్ని స్వామి అనుగ్రహించాడు."
            ),
            paragraphsEnglish = listOf(
                "Five-year-old Prince Dhruva was gentle and affectionate, deeply longing to sit peacefully in his father King Uttanapada's lap.",
                "When harsh words from his stepmother hurt his heart, telling him only Lord Vishnu could grant him a higher seat, little Dhruva ran weeping to his mother Suniti.",
                "Mother Suniti gently advised him never to harbor anger, and encouraged him to seek the highest shelter of Lord Vishnu with a pure heart.",
                "Resolute and brave, little Dhruva walked into the forest where Sage Narada guided him with the sacred mantra 'Om Namo Bhagavate Vasudevaya'.",
                "Sitting quietly by the Yamuna in Madhuvana, Dhruva meditated with complete focus until Lord Maha Vishnu himself appeared in golden splendor.",
                "Touched by the Lord's sacred conch, Dhruva gained boundless wisdom, later ruled justly, and was blessed with the eternal shining abode of the Pole Star."
            ),
            moralTelugu = "ఎవరైనా బాధపెట్టినా కోపం తెచ్చుకోకుండా మంచి లక్ష్యంపై ఏకాగ్రత పెడితే, చిన్న వయస్సులోనే గొప్ప విజయాలు సాధించవచ్చు.",
            moralEnglish = "Never let hurt turn into anger; channel determination into noble goals and focus.",
            estimatedMinutes = 5,
            keywords = listOf("dhruva", "pole star", "focus", "determination", "ధ్రువుడు", "నక్షత్రం"),
            relatedStoryIds = listOf("story_dhruva_charitra", "balala_prahlada_truth", "story_bhagavatam")
        ),

        // 9. Kuchela (Sudama) — True Friendship & A Handful of Poha
        buildBalalaStory(
            id = "balala_kuchela_friendship",
            deityKey = "krishna",
            deityDisplayTelugu = "శ్రీకృష్ణుడు & భక్త కుచేలుడు",
            titleTelugu = "భక్త కుచేలుడు — నిజమైన స్నేహం & గుప్పెడు అటుకులు",
            titleEnglish = "Kuchela (Sudama) — True Friendship & A Handful of Poha",
            subtitleTelugu = "నిస్వార్థ స్నేహం, వినయం & కరుణ",
            introTelugu = "ద్వారకాధీశుడైన శ్రీకృష్ణుడు తన బాల్యమిత్రుడైన పేద కుచేలుడిని ఆలింగనం చేసుకుని, ఆయన భక్తితో తెచ్చిన గుప్పెడు అటుకులను అమృతంలా స్వీకరించిన మధుర కథ.",
            introEnglish = "The heartwarming story of childhood friends Krishna and humble Kuchela, proving true friendship cares nothing for wealth or status.",
            episodeTitleTelugu = "బాల్యమిత్రుల సమాగమం — గుప్పెడు అటుకుల విలువ",
            episodeTitleEnglish = "A Royal Welcome for a Humble Friend",
            summaryTelugu = "పేదరికంలో ఉన్నా స్నేహాన్ని, ఆత్మాభిమానాన్ని నిలుపుకున్న కుచేలుడు మరియు శ్రీకృష్ణుని కరుణ కథ.",
            paragraphsTelugu = listOf(
                "సాందీపని మహర్షి గురుకులంలో శ్రీకృష్ణుడు, కుచేలుడు (సుదాముడు) అత్యంత ఆప్తమిత్రులుగా కలిసి చదువుకున్నారు. కాలక్రమేణా శ్రీకృష్ణుడు బంగారు ద్వారకా నగరానికి చక్రవర్తి అయ్యాడు. కుచేలుడు మాత్రం ఎంతో తృప్తితో, దైవభక్తితో సాదాసీదా జీవితాన్ని గడుపుతూ తీవ్ర పేదరికంలో ఉండేవాడు.",
                "పిల్లలు ఆకలితో బాధపడుతుండటం చూసిన కుచేలుని భార్య సుశీల, 'స్వామీ! మీ ప్రాణమిత్రుడు శ్రీకృష్ణుడు ద్వారకలో ఉన్నాడు కదా, ఒక్కసారి ఆయనను కలిసి రండి' అని కోరింది. స్నేహితుడిని ఏమీ అడగటానికి మనసు రాకపోయినా, కృష్ణయ్యను చూడాలనే ఆశతో కుచేలుడు ప్రయాణమయ్యాడు.",
                "మిత్రుని ఇంటికి వెళ్ళేటప్పుడు వట్టి చేతులతో వెళ్ళకూడదని, పక్కింటి వారి వద్ద అడిగి తెచ్చిన గుప్పెడు అటుకులను పాత గుడ్డలో మూటకట్టి తీసుకుని ఎంతో దూరం నడుచుకుంటూ ద్వారకకు చేరాడు.",
                "రాజభవనం ద్వారం వద్ద చిరిగిన బట్టలతో ఉన్న కుచేలుని పేరు వినగానే, శ్రీకృష్ణుడు సింహాసనం మీద నుండి చెప్పులు కూడా వేసుకోకుండా పరిగెత్తుకుంటూ వచ్చి తన మిత్రుని గాఢంగా ఆలింగనం చేసుకున్నాడు. స్వయంగా తన బంగారు పీఠంపై కూర్చోబెట్టి పాదాలు కడిగి అతిథి మర్యాదలు చేశాడు.",
                "గురుకులంలోని పాత జ్ఞాపకాలను తలచుకుని ఇద్దరూ ఎంతో ఆనందపడ్డారు. అప్పుడు కృష్ణుడు చిరునవ్వుతో, 'మిత్రమా! నా కోసం వదిన ఏమి పంపింది?' అని అడిగి, కుచేలుడు సిగ్గుతో దాచిన అటుకుల మూటను ప్రేమతో తీసుకున్నాడు.",
                "అందులో నుండి ఒక్క పిడికెడు అటుకులు ఎంతో రుచిగా ఆరగించగానే, కుచేలుడు నోరు తెరిచి ఏమీ అడగకపోయినా శ్రీకృష్ణుడు ఆయన కుటుంబానికి సకల ఐశ్వర్యాన్ని అనుగ్రహించాడు. ఇంటికి తిరిగి వెళ్ళిన కుచేలుడు తన గుడిసె స్థానంలో అందమైన గృహాన్ని చూసి కృష్ణుని స్నేహమాధుర్యానికి కన్నీళ్ళు పెట్టుకున్నాడు."
            ),
            paragraphsEnglish = listOf(
                "Krishna and Kuchela (Sudama) were inseparable classmates at Sage Sandipani's gurukul. Years later, Krishna ruled glorious Dwaraka while humble Kuchela lived in quiet poverty.",
                "Seeing their children hungry, Kuchela's wife gently urged him to visit his dear childhood friend Krishna. Though unwilling to ask for favors, Kuchela longed to see Krishna once more.",
                "Not wishing to arrive empty-handed, Kuchela tied a tiny bundle of flattened rice (poha) in a worn cloth and walked all the way to Dwaraka.",
                "The moment Krishna heard his friend's name, the King ran barefoot from his palace, warmly hugged Kuchela, seated him on the royal throne, and washed his dusty feet.",
                "Sharing fond school memories, Krishna spotted the shyly hidden cloth bundle and ate a handful of the simple poha with boundless joy.",
                "Without Kuchela ever asking for a single coin, Krishna quietly blessed his humble home with abundance, showing that pure friendship is priceless."
            ),
            moralTelugu = "నిజమైన స్నేహం ధనం, హోదా చూసి మారదు; ప్రేమతో ఇచ్చే చిన్న కానుకైనా భగవంతునికి ఎంతో విలువైనది.",
            moralEnglish = "True friendship never measures wealth or status, and a humble gift offered with love is priceless.",
            estimatedMinutes = 5,
            keywords = listOf("kuchela", "sudama", "friendship", "krishna", "కుచేలుడు", "స్నేహం"),
            relatedStoryIds = listOf("balala_krishna_butter", "story_bhagavatam", "story_krishna_leelalu")
        ),

        // 10. Shravana Kumara — Devotion to Parents
        buildBalalaStory(
            id = "balala_shravana_kumara",
            deityKey = "rama",
            deityDisplayTelugu = "శ్రవణ కుమారుడు (రామాయణ ఆదర్శ గాథ)",
            titleTelugu = "శ్రవణ కుమారుడు — మాతాపితరుల సేవకు ఆదర్శం",
            titleEnglish = "Shravana Kumara — Supreme Devotion to Parents",
            subtitleTelugu = "తల్లిదండ్రుల సేవ, కరుణ & త్యాగం",
            introTelugu = "కళ్ళు కనిపించని తన వృద్ధ తల్లిదండ్రులను కావడిలో మోసుకుంటూ తీర్థయాత్రలు చేయించిన శ్రవణ కుమారుని అమర సేవా గాథ.",
            introEnglish = "The moving story of young Shravana Kumara, who carried his aged blind parents on his shoulders to sacred pilgrimage sites with tireless love.",
            episodeTitleTelugu = "కావడిలో తల్లిదండ్రుల తీర్థయాత్ర",
            episodeTitleEnglish = "Carrying Parents with Unconditional Love",
            summaryTelugu = "మాతృదేవో భవ, పితృదేవో భవ అనే సూక్తికి సజీవ నిదర్శనమైన శ్రవణ కుమారుని పూర్తి కథ.",
            paragraphsTelugu = listOf(
                "పూర్వం అయోధ్య సమీపంలోని ఒక చిన్న ఆశ్రమంలో శ్రవణ కుమారుడు తన కళ్ళు కనిపించని వృద్ధ తల్లిదండ్రులతో నివసించేవాడు. ఆయనకు తల్లిదండ్రుల సేవ తప్ప మరొక లోకం ఉండేది కాదు.",
                "ప్రతిరోజూ తెల్లవారుజామునే లేచి తల్లిదండ్రులకు స్నానపానాదులు సమకూర్చి, పండ్లు, ఆహారం వండి ప్రేమతో తినిపించిన తర్వాతే శ్రవణ కుమారుడు భోజనం చేసేవాడు. వారి ముఖంలో చిరునవ్వు చూడటమే ఆయనకు పరమానందం.",
                "ఒకరోజు ఆయన తల్లిదండ్రులు 'నాయనా! మాకు వయసు పైబడింది, ఈ జన్మలో ఒక్కసారైనా కాశీ, అయోధ్య లాంటి పుణ్యక్షేత్రాలను దర్శించాలని కోరికగా ఉంది' అని చెప్పారు.",
                "శ్రవణ కుమారుడు ఒక్క క్షణం కూడా ఆలోచించకుండా, బలమైన వెదురు బద్దకు రెండు వైపులా రెండు మెత్తని బుట్టలను కట్టి ఒక కావడిని తయారు చేశాడు. ఒక బుట్టలో తల్లిని, మరొక బుట్టలో తండ్రిని జాగ్రత్తగా కూర్చోబెట్టి, ఆ కావడిని తన భుజాలపై మోసుకుంటూ కాలినడకన తీర్థయాత్రలకు బయలుదేరాడు.",
                "కొండలు, అడవులు, ఎండ, వానలను లెక్కచేయకుండా దారిలో ప్రతి క్షణం తల్లిదండ్రుల సౌకర్యాన్ని చూసుకుంటూ అనేక పుణ్యక్షేత్రాలను దర్శింపజేశాడు. ఆయన సేవాభావాన్ని చూసిన ప్రతి ఒక్కరూ 'తల్లిదండ్రుల సేవ అంటే ఇలా ఉండాలి' అని ప్రశంసించేవారు.",
                "ఆయన జీవితం 'మాతృదేవో భవ, పితృదేవో భవ' అనే భారతీయ సంస్కృతికి శాశ్వత ప్రతీకగా నిలిచిపోయింది. తల్లిదండ్రులను ఆదరించే పిల్లలకు ఎప్పటికీ కీర్తి, శుభం లభిస్తాయని శ్రవణ కుమారుని కథ ప్రతి తరానికీ స్ఫూర్తినిస్తుంది."
            ),
            paragraphsEnglish = listOf(
                "In a quiet forest cottage near Ayodhya lived Shravana Kumara, a gentle boy devoted wholly to caring for his elderly, visually impaired parents.",
                "Every single morning, he prepared warm water, cooked fresh meals, and tended to his parents' needs before even thinking of his own comfort.",
                "One day, his parents gently expressed a lifelong wish to visit sacred pilgrimage towns while they still could.",
                "Without hesitation, Shravana crafted a sturdy wooden carrying pole with two comfortable baskets. Seating his mother in one and father in the other, he lifted the balance onto his shoulders and set off on foot.",
                "Across sunny roads, hills, and forest paths, he rested whenever they were tired and brought them fresh spring water with boundless patience.",
                "To this day, Shravana Kumara is remembered across India as the shining ideal of filial love, gratitude, and selfless service."
            ),
            moralTelugu = "తల్లిదండ్రులను ప్రేమగా చూసుకోవడం, పెద్దల పట్ల సేవాభావం కలిగి ఉండటం ప్రతి బిడ్డ ప్రథమ కర్తవ్యం.",
            moralEnglish = "Caring for our parents and elders with patience and gratitude is the noblest duty.",
            estimatedMinutes = 5,
            keywords = listOf("shravana", "parents", "service", "ramayanam", "శ్రవణ", "తల్లిదండ్రులు"),
            relatedStoryIds = listOf("balala_ganesha_parents", "balala_rama_gurukul", "story_ramayanam")
        ),

        // 11. Bhakta Shabari — Pure Love & Patience
        buildBalalaStory(
            id = "balala_shabari_devotion",
            deityKey = "rama",
            deityDisplayTelugu = "శ్రీరాముడు & భక్త శబరి",
            titleTelugu = "భక్త శబరి — నిష్కల్మష ప్రేమ & సహనం",
            titleEnglish = "Devotee Shabari — Pure Love & Patient Faith",
            subtitleTelugu = "సహనం, నిర్మల హృదయం & సమత్వం",
            introTelugu = "తన గురువు మాతంగ మహర్షి మాటపై అచంచల విశ్వాసంతో ఏళ్ళ తరబడి ఎదురుచూసి, శ్రీరామునికి తియ్యని రేగుపండ్లను సమర్పించిన భక్త శబరి హృద్యమైన కథ.",
            introEnglish = "How humble Shabari waited patiently for years with unwavering faith and offered sweet wild berries to Lord Rama, winning his highest praise.",
            episodeTitleTelugu = "పంపా సరోవర తీరాన శ్రీరామ దర్శనం",
            episodeTitleEnglish = "Lord Rama Visits Shabari's Ashram",
            summaryTelugu = "గురువు మాటపై నమ్మకంతో ఎదురుచూసిన శబరి భక్తిని శ్రీరాముడు ఆనందంగా స్వీకరించిన సంపూర్ణ కథ.",
            paragraphsTelugu = listOf(
                "పంపా సరోవరం సమీపంలోని మాతంగ మహర్షి ఆశ్రమంలో శబరి అనే భక్తురాలు నివసించేది. ఆమెకు వేదశాస్త్రాలు రాకపోయినా, ఆమె హృదయం ఎంతో స్వచ్ఛమైనది మరియు కరుణతో నిండినది.",
                "మాతంగ మహర్షి స్వర్గానికి వెళ్ళే ముందు శబరితో, 'అమ్మా! ఒకరోజు సాక్షాత్తు శ్రీరామచంద్రుడు నీ ఆశ్రమానికి వస్తాడు. ఆయన దర్శనంతో నీ జీవితం ధన్యమవుతుంది' అని ఆశీర్వదించి వెళ్ళారు.",
                "గురువు మాటపై పూర్తి నమ్మకంతో శబరి ప్రతిరోజూ తెల్లవారుజామునే లేచి ఆశ్రమాన్ని, దారిని శుభ్రం చేసి, తాజా పూలు చల్లి 'ఈరోజు నా రామయ్య వస్తాడు' అని ఎదురుచూసేది. రామునికి పుల్లని పండ్లు పెట్టకూడదని ప్రతి రేగుపండును తాను కొద్దిగా రుచి చూసి, తియ్యగా ఉన్నవాటినే బుట్టలో దాచిపెట్టేది.",
                "ఎన్నో సంవత్సరాలు గడిచి శబరికి వృద్ధాప్యం వచ్చినా ఆమె నమ్మకం మాత్రం తగ్గలేదు. ఒక శుభదినం నాడు నిజంగానే శ్రీరాముడు, లక్ష్మణుడు శబరి ఆశ్రమానికి విచ్చేశారు.",
                "తన కళ్ళముందు నిలబడిన శ్రీరాముని చూసి శబరి ఆనందబాష్పాలతో పాదాలకు నమస్కరించింది. తన వద్ద ఉన్న తియ్యని రేగుపండ్లను ఎంతో భక్తితో అందించింది. లక్ష్మణుడు అవి ఎంగిలి పండ్లు కదా అని కాస్త సంకోచించినా, శ్రీరాముడు చిరునవ్వుతో ఆ పండ్లను ఎంతో ఇష్టంగా ఆరగించాడు.",
                "'లక్ష్మణా! ఇవి ఎంగిలి పండ్లు కావు, శబరి అపారమైన ప్రేమతో, భక్తితో నింపిన అమృత ఫలాలు. భగవంతునికి ఆడంబరం కాదు, నిర్మలమైన ప్రేమే కావాలి' అని శ్రీరాముడు చాటిచెప్పి శబరికి సద్గతిని ప్రసాదించాడు."
            ),
            paragraphsEnglish = listOf(
                "Near serene Pampa Lake lived humble Shabari, a devoted caretaker at Sage Matanga's hermitage whose heart overflowed with simple kindness.",
                "Before departing, Sage Matanga blessed her with a promise: 'Stay right here, Shabari. One day Lord Rama himself will walk to your doorstep.'",
                "Trusting her teacher completely, Shabari swept the forest path every single dawn, scattered fresh petals, and gathered sweet wild berries—tasting a tiny bite of each so only the sweetest ones would be saved for Rama.",
                "Years turned into decades until Shabari grew elderly, yet her hopeful smile never faded. At last, one radiant morning, Lord Rama and Lakshmana arrived at her cottage.",
                "Overjoyed with tears of gratitude, Shabari offered her basket of sweet berries. Though Lakshmana hesitated at the tasted fruit, Rama ate them with deep delight.",
                "'Lakshmana, no royal feast could ever taste sweeter than fruit offered with such pure love,' Rama declared, blessing Shabari for her patient devotion."
            ),
            moralTelugu = "సహనం, మంచి నమ్మకం మరియు నిష్కల్మషమైన ప్రేమతో చేసే చిన్న సేవైనా భగవంతునికి అత్యంత ప్రీతికరం.",
            moralEnglish = "Patience, faith, and sincere love make even the simplest offering truly sacred.",
            estimatedMinutes = 5,
            keywords = listOf("shabari", "rama", "berries", "patience", "శబరి", "రాముడు"),
            relatedStoryIds = listOf("balala_rama_gurukul", "story_ramayanam", "balala_kuchela_friendship")
        ),

        // 12. Arjuna & Ekalavya — Concentration & Self-Learning
        buildBalalaStory(
            id = "balala_ekalavya_focus",
            deityKey = "krishna",
            deityDisplayTelugu = "అర్జునుడు & ఏకలవ్యుడు (మహాభారత బాలల కథ)",
            titleTelugu = "అర్జునుని పక్షి కన్ను & ఏకలవ్యుని గురుభక్తి",
            titleEnglish = "Arjuna's Bird-Eye Focus & Ekalavya's Dedication",
            subtitleTelugu = "ఏకాగ్రత, సాధన & గురుభక్తి",
            introTelugu = "లక్ష్యంపై పూర్తి ఏకాగ్రత ఉంచిన అర్జునుడు మరియు నిరంతర స్వీయ సాధనతో గొప్ప విలుకాడిగా ఎదిగిన ఏకలవ్యుని స్ఫూర్తిదాయక విద్యార్థి కథ.",
            introEnglish = "Two timeless Mahabharata lessons for students: Arjuna's razor-sharp concentration during Drona's test and Ekalavya's inspiring dedication to practice.",
            episodeTitleTelugu = "విద్యార్థి విజయానికి రెండు రహస్యాలు — ఏకాగ్రత & సాధన",
            episodeTitleEnglish = "Focus and Daily Practice — Keys to Mastery",
            summaryTelugu = "ద్రోణాచార్యుల పరీక్షలో అర్జునుడు చూపిన ఏకాగ్రత మరియు ఏకలవ్యుని పట్టుదల నేర్పే విద్యాపాఠం.",
            paragraphsTelugu = listOf(
                "హస్తినాపురంలో ద్రోణాచార్యులు పాండవులకు, కౌరవులకు విలువిద్య నేర్పిస్తున్నారు. ఒకరోజు విద్యార్థుల ఏకాగ్రతను పరీక్షించడానికి ఆయన ఒక చెట్టు కొమ్మపై చెక్కతో చేసిన పక్షిని ఉంచి, దాని కంటిని మాత్రమే కొట్టాలని చెప్పారు.",
                "ముందుగా వచ్చిన యువరాజులను ద్రోణుడు 'మీకు ఏమేమి కనిపిస్తున్నాయి?' అని అడిగాడు. కొందరు 'గురువుగారు, చెట్టు, ఆకులు, ఆకాశం, పక్షి అన్నీ కనిపిస్తున్నాయి' అన్నారు. వారిని ద్రోణుడు పక్కకు పంపేశాడు.",
                "చివరికి అర్జునుడు విల్లు ఎక్కుపెట్టి నిలబడ్డాడు. 'అర్జునా! నీకు ఏం కనిపిస్తోంది?' అని అడగ్గా, అర్జునుడు ప్రశాంతంగా 'గురుదేవా! నాకు ఆ పక్షి కన్ను తప్ప మరేమీ కనిపించడం లేదు' అని చెప్పి సరిగ్గా లక్ష్యాన్ని ఛేదించాడు. ఏకాగ్రత ఉంటేనే విజయం సాధ్యమని ద్రోణుడు మెచ్చుకున్నాడు.",
                "అదే సమయంలో దూరపు అరణ్యంలో నివసించే ఏకలవ్యుడు అనే బాలునికి విలువిద్య నేర్చుకోవాలని ఎంతో కోరిక ఉండేది. గురుకులంలో చేరలేకపోయినా ఆయన నిరాశపడలేదు.",
                "అరణ్యంలోనే ద్రోణాచార్యుల మట్టి విగ్రహాన్ని భక్తితో తయారు చేసి, ఆ విగ్రహాన్నే తన గురువుగా భావించి ప్రతిరోజూ తెల్లవారుజాము నుండి సాయంత్రం వరకు అలుపెరగకుండా విలువిద్య సాధన చేశాడు.",
                "ఏకాగ్రత, నిరంతర సాధన మరియు గురుభక్తి వల్ల ఏకలవ్యుడు అత్యుత్తమ విలుకాడిగా పేరు తెచ్చుకున్నాడు. మనకు వనరులు తక్కువగా ఉన్నా, గట్టి పట్టుదల మరియు శ్రద్ధ ఉంటే ఏ విద్యనైనా నేర్చుకోవచ్చని ఈ రెండు కథలూ పిల్లలకు బోధిస్తాయి."
            ),
            paragraphsEnglish = listOf(
                "At Hastinapura, Guru Dronacharya tested his young students' focus by placing a wooden bird high on a tree branch and asking them to aim solely at its eye.",
                "One by one, the princes described seeing the tree, leaves, sky, and their friends—and Drona gently asked each of them to step aside.",
                "When Arjuna stepped forward and drew his bow, he replied calmly: 'Gurudev, I see nothing at all except the eye of the bird.' His arrow hit the exact center.",
                "Meanwhile, in a distant forest lived young Ekalavya, who dreamed of mastering archery even though he could not attend the royal school.",
                "Never giving up, Ekalavya respectfully sculpted a clay statue of Guru Drona and practiced archery every single day with remarkable discipline.",
                "Both Arjuna's focus and Ekalavya's tireless self-practice remind every student that concentration, respect for teachers, and daily effort unlock greatness."
            ),
            moralTelugu = "చదువులో గానీ, ఆటలలో గానీ ఏకాగ్రత మరియు ప్రతిరోజూ చేసే క్రమశిక్షణ గల సాధనే గొప్ప విజయాన్ని అందిస్తాయి.",
            moralEnglish = "Single-minded concentration and consistent daily practice lead to mastery in every field.",
            estimatedMinutes = 5,
            keywords = listOf("arjuna", "ekalavya", "focus", "mahabharatam", "అర్జునుడు", "ఏకలవ్యుడు", "ఏకాగ్రత"),
            relatedStoryIds = listOf("story_mahabharatam", "story_bhagavad_gita", "balala_dhruva_star")
        )
    )
}
