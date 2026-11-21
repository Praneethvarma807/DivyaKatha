package com.example.data

import com.example.model.BhaktiSevaItem

/**
 * Complete Bhakthi Sevalu (భక్తి సేవలు) Library — 12 Traditional Devotional Services & Worship Guides.
 * Every service includes complete Telugu explanation, required materials, step-by-step instructions,
 * sacred mantras, best time, strictly matched deity artwork, and related stories/songs.
 */
object BhaktiSevaluCatalog {

    val sevalu: List<BhaktiSevaItem> = listOf(
        // 1. Daily Morning & Evening Worship
        BhaktiSevaItem(
            id = "seva_nitya_pooja",
            titleTelugu = "నిత్య ఉదయ & సంధ్యా పూజా విధానం",
            titleEnglish = "Daily Morning & Evening Worship",
            categoryTelugu = "నిత్య పూజ",
            deityKey = "rama",
            deityDisplayTelugu = "ఇష్టదైవ ఆరాధన",
            shortDescriptionTelugu = "ప్రతిరోజూ ఇంట్లో ప్రశాంతంగా ఆచరించే సరళమైన ఉదయం, సాయంత్రం పూజా క్రమం.",
            completeExplanationTelugu = "నిత్య పూజ మనసును ప్రశాంతపరిచి, ఇంట్లో శుభతరంగాలను పెంపొందిస్తుంది. ఉదయం బ్రహ్మ ముహూర్తంలో లేదా స్నానానంతరం దీపం వెలిగించి, ఆచమనం చేసి, ఇష్టదైవానికి పుష్పాలు, ధూపం, నైవేద్యం, హారతి సమర్పించడం సనాతన గృహ సంప్రదాయం. సాయంత్రం సంధ్యా దీపం వెలిగించి నామస్మరణ చేయడం ద్వారా రోజంతా లభించిన అనుగ్రహానికి కృతజ్ఞత తెలియజేస్తాము.",
            requiredMaterialsTelugu = listOf(
                "ఇత్తడి లేదా మట్టి దీపం, నువ్వుల నూనె లేదా ఆవు నెయ్యి, పత్తి వత్తులు",
                "గంధం, పసుపు, కుంకుమ, అక్షతలు",
                "తాజా పుష్పాలు మరియు తులసి దళాలు",
                "పంచపాత్ర, ఉద్ధరిణి మరియు శుద్ధ జలం",
                "అగరుబత్తి, కర్పూరం, హారతి పళ్ళెం, ఘంట",
                "నైవేద్యానికి పండ్లు, పాలు లేదా బెల్లం"
            ),
            stepsTelugu = listOf(
                "స్నానం చేసి శుభ్రమైన వస్త్రాలు ధరించి పూజా మందిరాన్ని శుభ్రపరచండి.",
                "దీపానికి గంధం, కుంకుమ బొట్టు పెట్టి తూర్పు లేదా ఉత్తరం వైపు చూసేలా దీపం వెలిగించండి.",
                "పంచపాత్ర నుండి శుద్ధ జలం తీసుకుని 'ఓం కేశవాయ స్వాహా, ఓం నారాయణాయ స్వాహా, ఓం మాధవాయ స్వాహా' అని ఆచమనం చేయండి.",
                "ముందుగా వినాయకుడిని స్మరించి, సకుటుంబ ఆయురారోగ్య క్షేమార్థం సంకల్పం చెప్పుకోండి.",
                "ఇష్టదైవ చిత్రపటానికి లేదా విగ్రహానికి గంధం, కుంకుమ, పుష్పాలు సమర్పించి అష్టోత్తరం లేదా నామస్మరణ చేయండి.",
                "ధూపం చూపి, పండ్లు లేదా పాలు నైవేద్యంగా సమర్పించి, ఘంటానాదంతో కర్పూర మంగళ హారతి ఇచ్చి ఆత్మప్రదక్షిణ నమస్కారం చేయండి."
            ),
            mantrasTelugu = listOf(
                "శుక్లాంబరధరం విష్ణుం శశివర్ణం చతుర్భుజం | ప్రసన్నవదనం ధ్యాయేత్ సర్వ విఘ్నోపశాంతయే ||",
                "శుభం కరోతి కల్యాణం ఆరోగ్యం ధనసంపదః | శత్రుబుద్ధి వినాశాయ దీపజ్యోతిర్నమోస్తుతే ||",
                "కాయేన వాచా మనసేంద్రియైర్వా బుద్ధ్యాత్మనా వా ప్రకృతేః స్వభావాత్ | కరోమి యద్యత్ సకలం పరస్మై నారాయణాయేతి సమర్పయామి ||"
            ),
            bestTimeTelugu = "ఉదయం 5:30 – 8:30 & సాయంత్రం 6:00 – 7:30",
            imageRes = DeityGalleryCatalog.drawableForDeity("rama"),
            relatedStoryIds = listOf("story_ramayanam", "story_bhagavatam"),
            relatedSongIds = listOf("song_suprabhatam", "song_annamayya_1"),
            searchKeywords = listOf("nitya pooja", "daily worship", "morning", "evening", "నిత్య పూజ", "ఉదయం")
        ),

        // 2. Deepa Aradhana
        BhaktiSevaItem(
            id = "seva_deepa_aradhana",
            titleTelugu = "దీపారాధన & సంధ్యా దీప నియమాలు",
            titleEnglish = "Deepa Aradhana (Sacred Lamp Worship)",
            categoryTelugu = "దీపారాధన",
            deityKey = "lakshmi",
            deityDisplayTelugu = "శ్రీ మహాలక్ష్మీ & దీపజ్యోతి",
            shortDescriptionTelugu = "అజ్ఞాన అంధకారాన్ని తొలగించి జ్ఞాన, ఐశ్వర్య కాంతిని నింపే దీపారాధన విధానం.",
            completeExplanationTelugu = "దీపం సాక్షాత్తు పరబ్రహ్మ స్వరూపం. దీపంలోని ప్రమిద పృథ్వికి, నూనె భక్తికి, వత్తి మనస్సుకు, జ్యోతి జ్ఞానానికి ప్రతీక. ఇంటిలో ఉదయం, సాయంత్రం రెండు వత్తులను కలిపి ఒక వత్తిగా చేసి దీపం వెలిగించడం వల్ల ఇంట్లో సానుకూల శక్తి, ఆరోగ్యం, మహాలక్ష్మీ కటాక్షం లభిస్తాయని శాస్త్ర వచనం.",
            requiredMaterialsTelugu = listOf(
                "ఇత్తడి, వెండి లేదా మట్టి దీపపు కుందె మరియు కింద ఉంచడానికి చిన్న పళ్ళెం",
                "ఆవు నెయ్యి లేదా స్వచ్ఛమైన నువ్వుల నూనె",
                "రెండు పత్తి వత్తులు (కలిపి ఒకటిగా వేయాలి)",
                "పసుపు, కుంకుమ, అక్షతలు, ఒక పుష్పం"
            ),
            stepsTelugu = listOf(
                "దీపపు కుందెను శుభ్రంగా కడిగి, నేరుగా నేలపై కాకుండా చిన్న పళ్ళెం లేదా ఆకుపై ఉంచండి.",
                "కుందెకు మూడు వైపులా గంధం, కుంకుమ బొట్లు పెట్టండి.",
                "ముందుగా నూనె లేదా ఆవు నెయ్యి పోసి, ఆ తర్వాతే రెండు వత్తులను కలిపి అందులో వేయండి.",
                "అగ్గిపుల్లతో కాకుండా ఏకహారతి లేదా అగరుబత్తితో దీపాన్ని వెలిగించడం శ్రేష్ఠం.",
                "వెలిగించిన దీపానికి పుష్పం, అక్షతలు సమర్పించి 'దీపజ్యోతిః పరబ్రహ్మ' శ్లోకం పఠించి నమస్కరించండి."
            ),
            mantrasTelugu = listOf(
                "దీపజ్యోతిః పరబ్రహ్మ దీపజ్యోతిర్జనార్దనః | దీపో హరతు మే పాపం దీపజ్యోతిర్నమోస్తుతే ||",
                "భో దీప దేవీ రూపస్త్వం కర్మసాక్షీ హ్యవిఘ్నకృత్ | యావత్పూజాం కరిష్యామి తావత్త్వం సుస్థిరో భవ ||"
            ),
            bestTimeTelugu = "సూర్యోదయం & సూర్యాస్తమయ వేళలు",
            imageRes = DeityGalleryCatalog.drawableForDeity("lakshmi"),
            relatedStoryIds = listOf("story_lakshmi_kathalu", "story_venkateswara"),
            relatedSongIds = listOf("song_lakshmi_kanakadhara", "song_suprabhatam"),
            searchKeywords = listOf("deepa", "lamp", "deeparadhana", "దీపారాధన", "దీపం")
        ),

        // 3. Archana (Ashtottara & Pushparchana)
        BhaktiSevaItem(
            id = "seva_archana",
            titleTelugu = "అష్టోత్తర & కుంకుమార్చన విధానం",
            titleEnglish = "Archana & Kumkumarchana",
            categoryTelugu = "అర్చన",
            deityKey = "durga",
            deityDisplayTelugu = "శ్రీ దుర్గా & లలితా దేవి",
            shortDescriptionTelugu = "భగవంతుని 108 దివ్య నామాలను స్మరిస్తూ పుష్పాలు, తులసి లేదా కుంకుమతో చేసే అర్చన.",
            completeExplanationTelugu = "అర్చన అంటే భగవంతుని గుణగణాలను స్మరిస్తూ ఒక్కో నామానికి ఒక పుష్పం, అక్షత, బిల్వదళం, తులసి లేదా కుంకుమను భక్తితో సమర్పించడం. విష్ణువుకు తులసి, శివునికి బిల్వదళం, వినాయకునికి గరిక, అమ్మవారికి పసుపు-కుంకుమలతో అర్చన చేయడం విశేష ఫలాన్ని ఇస్తుంది.",
            requiredMaterialsTelugu = listOf(
                "స్వచ్ఛమైన కుంకుమ లేదా తాజా పుష్పాలు / తులసి / బిల్వదళాలు",
                "అష్టోత్తర శతనామావళి (108 నామాలు)",
                "చిన్న పళ్ళెం, నీరు, నైవేద్యం, హారతి"
            ),
            stepsTelugu = listOf(
                "దీపారాధన మరియు వినాయక ప్రార్థనతో అర్చన ప్రారంభించండి.",
                "ప్రతి నామం చివర 'నమః' చెబుతూ కుడిచేతి ఉంగరపు వేలు, బొటన వేలుతో పుష్పం లేదా కుంకుమను సమర్పించండి.",
                "నామాలను తొందరపడకుండా స్పష్టంగా, భావయుక్తంగా ఉచ్చరించండి.",
                "108 నామాలు పూర్తయ్యాక ధూపం, దీపం, నైవేద్యం మరియు మంగళ హారతి సమర్పించండి.",
                "కుంకుమార్చన చేసిన పవిత్ర కుంకుమను ప్రసాదంగా నుదుట ధరించండి."
            ),
            mantrasTelugu = listOf(
                "ఓం శ్రీ మాత్రే నమః | ఓం శ్రీ మహారాజ్ఞ్యై నమః | ఓం శ్రీమత్సింహాసనేశ్వర్యై నమః",
                "సర్వ మంగళ మాంగళ్యే శివే సర్వార్థ సాధికే | శరణ్యే త్ర్యంబకే గౌరీ నారాయణి నమోస్తుతే ||"
            ),
            bestTimeTelugu = "మంగళ, శుక్రవారాలు & నిత్య ఉదయకాలం",
            imageRes = DeityGalleryCatalog.drawableForDeity("durga"),
            relatedStoryIds = listOf("story_lakshmi_kathalu", "story_devi_vishnu_sai"),
            relatedSongIds = listOf("song_devi_stotra", "song_lakshmi_kanakadhara"),
            searchKeywords = listOf("archana", "kumkumarchana", "ashtottara", "అర్చన", "కుంకుమార్చన")
        ),

        // 4. Abhishekam (Shiva & Deity Sacred Bath)
        BhaktiSevaItem(
            id = "seva_abhishekam",
            titleTelugu = "శ్రీ శివ పంచామృత అభిషేకం",
            titleEnglish = "Sacred Abhishekam Procedure",
            categoryTelugu = "అభిషేకం",
            deityKey = "shiva",
            deityDisplayTelugu = "శ్రీ పరమశివుడు",
            shortDescriptionTelugu = "అభిషేక ప్రియుడైన పరమశివునికి శుద్ధ జలం మరియు పంచామృతాలతో చేసే పవిత్ర అభిషేకం.",
            completeExplanationTelugu = "'అభిషేక ప్రియః శివః' — పరమశివునికి నిత్యం శుద్ధ జలంతో లేదా సోమవారం, ప్రదోషం, మాస శివరాత్రి నాడు పాలు, పెరుగు, నెయ్యి, తేనె, పంచదార (పంచామృతాలు) మరియు విభూతితో అభిషేకం చేయడం వల్ల మనోశాంతి, ఆరోగ్యం, సంకట నివారణ కలుగుతాయి.",
            requiredMaterialsTelugu = listOf(
                "శివలింగం లేదా అభిషేక విగ్రహం, పెద్ద రాగి/ఇత్తడి పళ్ళెం",
                "శుద్ధ జలం, ఆవు పాలు, పెరుగు, నెయ్యి, తేనె, కొబ్బరి నీళ్ళు",
                "విభూతి, గంధం, బిల్వదళాలు, తెల్లని పుష్పాలు",
                "రుద్రం లేదా పంచాక్షరీ మంత్రం"
            ),
            stepsTelugu = listOf(
                "దీపం వెలిగించి, వినాయక స్మరణ చేసి శివలింగాన్ని శుభ్రమైన పళ్ళెంలో ఉంచండి.",
                "ముందుగా శుద్ధ జలంతో 'ఓం నమః శివాయ' జపిస్తూ స్నానం చేయించండి.",
                "వరుసగా పాలు, పెరుగు, నెయ్యి, తేనె, కొబ్బరి నీళ్ళతో అభిషేకించి, ప్రతి ద్రవ్యం తర్వాత శుద్ధ జలం పోయండి.",
                "శుభ్రమైన వస్త్రంతో శివలింగాన్ని తుడిచి విభూతి త్రిపుండ్రం, గంధం, కుంకుమ అలంకరించండి.",
                "మూడు ఆకులు ఉన్న తాజా బిల్వదళాన్ని 'ఏకబిల్వం శివార్పణం' అంటూ బోర్లించి సమర్పించి హారతి ఇవ్వండి."
            ),
            mantrasTelugu = listOf(
                "ఓం నమః శివాయ | ఓం త్ర్యంబకం యజామహే సుగంధిం పుష్టివర్ధనం ఉర్వారుకమివ బంధనాన్ మృత్యోర్ముక్షీయ మామృతాత్ ||",
                "త్రిదళం త్రిగుణాకారం త్రినేత్రం చ త్రియాయుధం | త్రిజన్మ పాప సంహారం ఏకబిల్వం శివార్పణం ||"
            ),
            bestTimeTelugu = "సోమవారం, ప్రదోష కాలం, కార్తీక మాసం & మహా శివరాత్రి",
            imageRes = DeityGalleryCatalog.drawableForDeity("shiva"),
            relatedStoryIds = listOf("story_shiva_puranam", "story_markandeya_charitra"),
            relatedSongIds = listOf("song_shiva_stotra"),
            searchKeywords = listOf("abhishekam", "rudrabhishekam", "shiva", "అభిషేకం", "శివ")
        ),

        // 5. Vratham Procedures
        BhaktiSevaItem(
            id = "seva_vratham",
            titleTelugu = "సత్యనారాయణ & వరలక్ష్మీ వ్రత నియమాలు",
            titleEnglish = "Vratham Procedures & Sacred Vows",
            categoryTelugu = "వ్రత విధానం",
            deityKey = "venkateswara",
            deityDisplayTelugu = "శ్రీ సత్యనారాయణ & వరలక్ష్మీ దేవి",
            shortDescriptionTelugu = "శుభకార్యాలు, పౌర్ణమి, ఏకాదశి మరియు శ్రావణ శుక్రవారాలలో ఆచరించే వ్రత విధానం.",
            completeExplanationTelugu = "వ్రతం అంటే దైవ స్మరణతో కూడిన క్రమశిక్షణ గల సంకల్పం. సత్యనారాయణ వ్రతం, వరలక్ష్మీ వ్రతం, ఏకాదశి వ్రతం, సంకటహర చతుర్థి వ్రతం మొదలైనవి కుటుంబంలో ఐకమత్యాన్ని, శాంతిని పెంచుతాయి. వ్రతంలో భాగంగా కథా శ్రవణం చేసి, బంధుమిత్రులకు ప్రసాదం పంచడం అత్యంత ప్రధానం.",
            requiredMaterialsTelugu = listOf(
                "కలశం (రాగి/వెండి చెంబు), కొబ్బరికాయ, మామిడి ఆకులు, కొత్త రవిక గుడ్డ",
                "పసుపు వినాయకుడు, పసుపు-కుంకుమ, అక్షతలు, తోరాలు",
                "పంచామృతాలు, పండ్లు, తాంబూలం, పూలమాలలు",
                "గోధుమ నూక సపాద భక్ష్యం (సత్యనారాయణ వ్రతానికి) లేదా క్షీరాన్నం"
            ),
            stepsTelugu = listOf(
                "ఇంటిని శుభ్రం చేసి, గుమ్మాలకు మామిడి తోరణాలు కట్టి, పూజ పీటపై బియ్యం పోసి కలశం స్థాపించండి.",
                "ముందుగా పసుపు గణపతి పూజ చేసి, ఆపై కలశ ఆరాధన మరియు ప్రధాన దేవతా ఆవాహన చేయండి.",
                "షోడశోపచార పూజ (ఆసనం, పాద్యం, అర్ఘ్యం, స్నానం, వస్త్రం, గంధం, పుష్పం, ధూపం, దీపం, నైవేద్యం) నిర్వహించండి.",
                "వ్రత కథను కుటుంబ సభ్యులందరూ శ్రద్ధగా చదివి లేదా విని, అక్షతలు శిరస్సుపై వేసుకోండి.",
                "మంగళ హారతి అనంతరం తోరం కట్టుకుని, ప్రసాదాన్ని అందరికీ పంచిపెట్టండి."
            ),
            mantrasTelugu = listOf(
                "ఓం నమో భగవతే వాసుదేవాయ | శ్రీ సత్యనారాయణ స్వామినే నమః",
                "లక్ష్మీం క్షీరసముద్ర రాజతనయాం శ్రీరంగ ధామేశ్వరీం | దాసీభూత సమస్త దేవ వనితాం లోకైక దీపాంకురామ్ ||"
            ),
            bestTimeTelugu = "పౌర్ణమి, ఏకాదశి, శ్రావణ శుక్రవారాలు & శుభ ముహూర్తాలు",
            imageRes = DeityGalleryCatalog.drawableForDeity("venkateswara"),
            relatedStoryIds = listOf("story_venkateswara", "story_lakshmi_kathalu"),
            relatedSongIds = listOf("song_annamayya_1", "song_lakshmi_kanakadhara"),
            searchKeywords = listOf("vratham", "satyanarayana", "varalakshmi", "ekadashi", "వ్రతం", "సత్యనారాయణ")
        ),

        // 6. Festival Worship Procedures
        BhaktiSevaItem(
            id = "seva_festival_worship",
            titleTelugu = "పండుగల ప్రత్యేక పూజా విధానం",
            titleEnglish = "Festival Worship Procedures",
            categoryTelugu = "పండుగ పూజ",
            deityKey = "ganesha",
            deityDisplayTelugu = "వినాయక చవితి, నవరాత్రి & ప్రధాన పండుగలు",
            shortDescriptionTelugu = "ఉగాది, శ్రీరామనవమి, వినాయక చవితి, దసరా, దీపావళి, శివరాత్రి పండుగల పూజా క్రమం.",
            completeExplanationTelugu = "భారతీయ పండుగలు ప్రకృతి మార్పులకు, ఆధ్యాత్మిక విలువలకు ప్రతీకలు. పండుగ రోజున అభ్యంగన స్నానం, మామిడి తోరణాలు, ముగ్గులు, ప్రత్యేక నైవేద్యాలు (ఉగాది పచ్చడి, పానకం-వడపప్పు, ఉండ్రాళ్ళు, పులిహోర, పరమాన్నం) సమర్పించి పెద్దల ఆశీర్వాదం పొందడం మన సనాతన సంప్రదాయం.",
            requiredMaterialsTelugu = listOf(
                "మామిడి తోరణాలు, బంతిపూలు, పసుపు-కుంకుమ, బియ్యప్పిండి ముగ్గు",
                "పండుగ సంబంధిత దేవతా ప్రతిమ (ఉదా: మట్టి వినాయకుడు) లేదా చిత్రపటం",
                "21 రకాల పత్రి (వినాయక చవితికి) లేదా ప్రత్యేక పుష్పమాలలు",
                "ఆయా పండుగ సంప్రదాయ నైవేద్యం, తాంబూలం, కొబ్బరికాయ"
            ),
            stepsTelugu = listOf(
                "సూర్యోదయానికి ముందే తలస్నానం చేసి, ఇంటి ముంగిట ముగ్గు వేసి గుమ్మాలకు మామిడి తోరణాలు కట్టండి.",
                "పూజా పీటను శుభ్రం చేసి, కొత్త వస్త్రం పరచి దేవతా మూర్తిని అలంకరించండి.",
                "గణపతి ప్రార్థనతో ప్రారంభించి, ఆ పండుగకు సంబంధించిన అష్టోత్తర పూజ మరియు కథా శ్రవణం చేయండి.",
                "సంప్రదాయ నైవేద్యాన్ని సమర్పించి, కుటుంబ సమేతంగా మంగళ హారతి పాడండి.",
                "పెద్దలకు నమస్కరించి ఆశీస్సులు పొంది, ఇరుగుపొరుగు వారికి ప్రసాదం పంచండి."
            ),
            mantrasTelugu = listOf(
                "వక్రతుండ మహాకాయ సూర్యకోటి సమప్రభ | నిర్విఘ్నం కురు మే దేవ సర్వకార్యేషు సర్వదా ||",
                "ఆపదామపహర్తారం దాతారం సర్వసంపదాం | లోకాభిరామం శ్రీరామం భూయో భూయో నమామ్యహం ||"
            ),
            bestTimeTelugu = "పండుగ తిథి & శుభ ముహూర్త సమయాలు",
            imageRes = DeityGalleryCatalog.drawableForDeity("ganesha"),
            relatedStoryIds = listOf("story_ganesha_kathalu", "story_ramayanam"),
            relatedSongIds = listOf("song_ganesha_vatapi", "song_rama_bhajan"),
            searchKeywords = listOf("festival", "ugadi", "vinayaka", "dasara", "deepavali", "పండుగ")
        ),

        // 7. Mantra Chanting & Japam
        BhaktiSevaItem(
            id = "seva_mantra_japam",
            titleTelugu = "మంత్ర జపం & జపమాల సాధన",
            titleEnglish = "Mantra Chanting & Japam Guide",
            categoryTelugu = "జప సాధన",
            deityKey = "hanuman",
            deityDisplayTelugu = "శ్రీ ఆంజనేయ & నామస్మరణ",
            shortDescriptionTelugu = "108 పూసల జపమాలతో ఏకాగ్రతగా మంత్ర జపం చేసే శాస్త్రీయ విధానం.",
            completeExplanationTelugu = "మంత్రం అంటే మనస్సును రక్షించేది ('మననాత్ త్రాయతే ఇతి మంత్రః'). రోజూ ఒకే సమయానికి, నిశ్శబ్దమైన ప్రదేశంలో కూర్చుని 108 సార్లు నామస్మరణ లేదా మంత్ర జపం చేయడం వల్ల ఒత్తిడి తగ్గి, ఏకాగ్రత, ధైర్యం మరియు ఆధ్యాత్మిక తేజస్సు పెరుగుతాయి.",
            requiredMaterialsTelugu = listOf(
                "దర్భ లేదా ఉన్ని ఆసనం (నేరుగా చల్లని నేలపై కూర్చోకూడదు)",
                "108 పూసల తులసి, రుద్రాక్ష లేదా స్పటిక జపమాల",
                "శాంతమైన వాతావరణం మరియు వెలిగించిన దీపం"
            ),
            stepsTelugu = listOf(
                "తూర్పు లేదా ఉత్తరం వైపు ముఖం చేసి వెన్నెముక నిటారుగా ఉంచి సుఖాసనంలో కూర్చోండి.",
                "మూడుసార్లు దీర్ఘంగా శ్వాస తీసుకుని మనసును ప్రశాంతపరచండి.",
                "జపమాలను కుడిచేతి మధ్య వేలుపై ఉంచి, బొటనవేలితో ఒక్కో పూసను జరుపుతూ జపించండి (చూపుడు వేలు తాకకూడదు).",
                "108వ పూస (మేరు పూస) వద్దకు వచ్చాక దానిని దాటకుండా మాలను వెనక్కి తిప్పి తదుపరి మాల ప్రారంభించండి.",
                "జపం పూర్తయ్యాక జపఫలాన్ని భగవంతునికి సమర్పించి, రెండు అరచేతులను కళ్ళపై ఉంచుకుని శాంతిగా కళ్ళు తెరవండి."
            ),
            mantrasTelugu = listOf(
                "శ్రీ రామ జయ రామ జయ జయ రామ",
                "ఓం హం హనుమతే రుద్రాత్మకాయ హుం ఫట్",
                "ఓం నమః శివాయ | ఓం నమో నారాయణాయ"
            ),
            bestTimeTelugu = "బ్రహ్మ ముహూర్తం (4:30 – 6:00) లేదా సంధ్యా సమయం",
            imageRes = DeityGalleryCatalog.drawableForDeity("hanuman"),
            relatedStoryIds = listOf("story_hanuman_chalisa", "story_hanuman_charitra"),
            relatedSongIds = listOf("song_hanuman_stotra", "song_instrumental_tanpura"),
            searchKeywords = listOf("mantra", "japam", "japamala", "meditation", "జపం", "మంత్రం")
        ),

        // 8. Stotram & Parayanam
        BhaktiSevaItem(
            id = "seva_stotram_parayanam",
            titleTelugu = "స్తోత్ర పారాయణం & విద్యా ప్రార్థన",
            titleEnglish = "Stotram & Daily Parayanam",
            categoryTelugu = "స్తోత్ర పారాయణం",
            deityKey = "saraswati",
            deityDisplayTelugu = "శ్రీ సరస్వతీ దేవి & వేద స్తోత్రాలు",
            shortDescriptionTelugu = "హనుమాన్ చాలీసా, విష్ణు సహస్రనామం, లలితా సహస్రనామం, ఆదిత్య హృదయం పఠన నియమాలు.",
            completeExplanationTelugu = "స్తోత్ర పారాయణం అంటే దేవతా గుణగణాలను స్తుతించే శ్లోకాలను స్పష్టమైన ఉచ్చారణతో, భక్తిభావంతో పఠించడం. విద్యార్థులు సరస్వతీ స్తోత్రం, ఉదయం ఆదిత్య హృదయం, మంగళ-శనివారాలలో హనుమాన్ చాలీసా, శుక్రవారం లలితా సహస్రనామం పఠించడం వల్ల వాక్శుద్ధి, జ్ఞాపకశక్తి మరియు మనోబలం కలుగుతాయి.",
            requiredMaterialsTelugu = listOf(
                "పారాయణ పుస్తకం లేదా దివ్య కథలు యాప్",
                "శుభ్రమైన ఆసనం మరియు వెలిగించిన దీపం",
                "చిన్న గిన్నెలో శుద్ధ జలం (పారాయణ అనంతరం తీర్థంగా)"
            ),
            stepsTelugu = listOf(
                "పారాయణం ప్రారంభించే ముందు గురువుకు, వినాయకునికి మరియు సరస్వతీ దేవికి నమస్కరించండి.",
                "ప్రతి పదాన్ని తొందరపడకుండా, అర్థాన్ని మనసులో భావిస్తూ స్పష్టంగా పఠించండి.",
                "పారాయణం మధ్యలో అనవసరమైన సంభాషణలు చేయకుండా ఏకాగ్రత నిలుపుకోండి.",
                "రోజూ కనీసం 10 నిమిషాలైనా నియమంగా పఠించే అలవాటు చేసుకోండి.",
                "ముగింపులో 'లోకాః సమస్తాః సుఖినో భవంతు' అని లోకశాంతిని ప్రార్థించండి."
            ),
            mantrasTelugu = listOf(
                "యా కుందేందు తుషారహార ధవళా యా శుభ్రవస్త్రావృతా | యా వీణావరదండ మండితకరా యా శ్వేతపద్మాసనా ||",
                "సరస్వతి నమస్తుభ్యం వరదే కామరూపిణి | విద్యారంభం కరిష్యామి సిద్ధిర్భవతు మే సదా ||"
            ),
            bestTimeTelugu = "ఉదయం చదువుకు ముందు & సాయంత్రం దీపారాధన తర్వాత",
            imageRes = DeityGalleryCatalog.drawableForDeity("saraswati"),
            relatedStoryIds = listOf("story_hanuman_chalisa", "balala_ekalavya_focus"),
            relatedSongIds = listOf("song_saraswati_vandana", "song_hanuman_stotra"),
            searchKeywords = listOf("stotram", "parayanam", "saraswati", "chalisa", "స్తోత్రం", "పారాయణం")
        ),

        // 9. Mangala Karpoora Aarti
        BhaktiSevaItem(
            id = "seva_aarti",
            titleTelugu = "మంగళ కర్పూర హారతి సేవ",
            titleEnglish = "Mangala Karpoora Aarti Service",
            categoryTelugu = "హారతి సేవ",
            deityKey = "krishna",
            deityDisplayTelugu = "శ్రీకృష్ణుడు & సమస్త దేవతలు",
            shortDescriptionTelugu = "పూజకు పరిపూర్ణతను చేకూర్చే కర్పూర హారతి విధానం మరియు ఆధ్యాత్మిక అర్థం.",
            completeExplanationTelugu = "కర్పూరం తనను తాను పూర్తిగా దహించుకుని సువాసనను, వెలుగును ఇస్తూ ఏ అవశేషమూ మిగల్చదు. అలాగే మనలోని అహంకారం పూర్తిగా కరిగిపోయి నిర్మలమైన భక్తి మాత్రమే మిగలాలనే తత్త్వాన్ని కర్పూర హారతి బోధిస్తుంది. హారతి సమయంలో ఘంటానాదం, మంగళ గీతాలు శుభప్రదం.",
            requiredMaterialsTelugu = listOf(
                "హారతి పళ్ళెం లేదా పంచహారతి పాత్ర",
                "స్వచ్ఛమైన పచ్చ కర్పూరం లేదా కర్పూర బిళ్ళలు",
                "పూజా ఘంట, పుష్పాలు మరియు ఉద్ధరిణి నీరు"
            ),
            stepsTelugu = listOf(
                "నైవేద్య సమర్పణ పూర్తయ్యాక హారతి పళ్ళెంలో కర్పూరం ఉంచి వెలిగించండి.",
                "ఎడమ చేతితో మధురంగా ఘంట మోగిస్తూ, కుడి చేతితో సవ్యదిశలో (Clockwise) పాదాల వద్ద 4 సార్లు, నాభి వద్ద 2 సార్లు, ముఖం వద్ద 1 సారి, సర్వాంగాలకు 3 సార్లు హారతి చూపండి.",
                "హారతి చూపేటప్పుడు భక్తితో మంగళ హారతి పాట లేదా మంత్రం పఠించండి.",
                "హారతి పళ్ళెం చుట్టూ ఉద్ధరిణితో నీరు తిప్పి, రెండు చేతులతో హారతి వేడిని కళ్ళకు అద్దుకోండి.",
                "కుటుంబ సభ్యులందరికీ హారతి ఇచ్చి మంత్రపుష్పం, తీర్థప్రసాదాలు స్వీకరించండి."
            ),
            mantrasTelugu = listOf(
                "సమ్రాజం చ విరాజం చ అభిశ్రీర్యా చ నో గృహే | లక్ష్మీ రాష్ట్రస్య యా ముఖే తయా మా సంసృజామసి ||",
                "కర్పూర నీరాజనం సమర్పయామి — మంగళ హారతి గైకొనుమా దేవా!"
            ),
            bestTimeTelugu = "ప్రతి పూజ ముగింపులో (ఉదయం & సాయంత్రం)",
            imageRes = DeityGalleryCatalog.drawableForDeity("krishna"),
            relatedStoryIds = listOf("story_bhagavatam", "story_krishna_leelalu"),
            relatedSongIds = listOf("song_krishna_bhajan", "song_sai_kakada_aarti"),
            searchKeywords = listOf("aarti", "harati", "karpoora", "హారతి", "మంగళ హారతి")
        ),

        // 10. Temple Worship Etiquette & Pradakshina
        BhaktiSevaItem(
            id = "seva_temple_etiquette",
            titleTelugu = "ఆలయ దర్శన & ప్రదక్షిణ నియమాలు",
            titleEnglish = "Temple Worship & Pradakshina Guide",
            categoryTelugu = "ఆలయ సేవ",
            deityKey = "venkateswara",
            deityDisplayTelugu = "పుణ్యక్షేత్ర దర్శన విధానం",
            shortDescriptionTelugu = "దేవాలయానికి వెళ్ళినప్పుడు పాటించవలసిన సంప్రదాయ పద్ధతులు, ధ్వజస్తంభ నమస్కారం మరియు ప్రదక్షిణ క్రమం.",
            completeExplanationTelugu = "దేవాలయం సజీవమైన ఆధ్యాత్మిక శక్తి కేంద్రం. ఆలయంలోకి ప్రవేశించినప్పటి నుండి గర్భాలయ దర్శనం, ప్రదక్షిణలు, కాసేపు ప్రాంగణంలో కూర్చోవడం వరకు ప్రతి అడుగూ శాస్త్రీయంగా మనసును ప్రశాంతపరిచేలా రూపొందించబడింది.",
            requiredMaterialsTelugu = listOf(
                "సాంప్రదాయ, హుందాగా ఉండే శుభ్రమైన వస్త్రాలు",
                "కొబ్బరికాయ, పండ్లు, పుష్పాలు (ఆలయ నియమాల ప్రకారం)"
            ),
            stepsTelugu = listOf(
                "ఆలయం వెలుపల పాదరక్షలు విడిచి, కాళ్ళు-చేతులు శుభ్రంగా కడుక్కుని, రాజగోపురానికి నమస్కరించి లోపలికి ప్రవేశించండి.",
                "ధ్వజస్తంభం వద్ద నమస్కరించి (శివాలయంలో నందికి, విష్ణ్వాలయంలో గరుత్మంతునికి) ఆపై లోపలికి వెళ్ళండి.",
                "గర్భాలయం ఎదుట హడావిడి పడకుండా, కళ్ళు తెరిచి స్వామివారిని పాదాల నుండి శిరస్సు వరకు ప్రశాంతంగా దర్శించండి.",
                "సవ్యదిశలో (కుడివైపుగా) నెమ్మదిగా నామస్మరణ చేస్తూ 3 లేదా 11 ప్రదక్షిణలు చేయండి (శివాలయంలో సోమసూత్రం దాటకుండా చండీ ప్రదక్షిణ చేయాలి).",
                "తీర్థం, శఠారి, ప్రసాదం భక్తితో స్వీకరించి, వెళ్ళే ముందు ఆలయ ప్రాంగణంలో రెండు నిమిషాలు ప్రశాంతంగా కూర్చుని ధ్యానించి బయలుదేరండి."
            ),
            mantrasTelugu = listOf(
                "యాని కాని చ పాపాని జన్మాంతర కృతాని చ | తాని తాని వినశ్యంతి ప్రదక్షిణ పదే పదే ||",
                "గోపుర దర్శనం పాప నాశనం — ఓం నమో వేంకటేశాయ!"
            ),
            bestTimeTelugu = "ఆలయ దర్శన వేళలు (ఉదయం & ప్రదోష/సాయంత్రం)",
            imageRes = DeityGalleryCatalog.drawableForDeity("venkateswara"),
            relatedStoryIds = listOf("story_venkateswara", "story_alwar_charitra"),
            relatedSongIds = listOf("song_annamayya_2", "song_suprabhatam"),
            searchKeywords = listOf("temple", "pradakshina", "darshan", "ఆలయం", "ప్రదక్షిణ", "దర్శనం")
        ),

        // 11. Tulasi Archana & Go Puja
        BhaktiSevaItem(
            id = "seva_tulasi_pooja",
            titleTelugu = "తులసి పూజ & గోపూజ సేవ",
            titleEnglish = "Tulasi Worship & Go Puja",
            categoryTelugu = "ప్రకృతి భక్తి సేవ",
            deityKey = "lakshmi",
            deityDisplayTelugu = "శ్రీ తులసి మాత & గోమాత",
            shortDescriptionTelugu = "ఇంటిలో ఆరోగ్యం, శుభం మరియు పర్యావరణ భక్తిని పెంచే తులసి కోట పూజ & గోసేవ.",
            completeExplanationTelugu = "తులసి మొక్క సాక్షాత్తు మహాలక్ష్మీ స్వరూపం. ఇంట్లో తులసి కోట ఉండటం వల్ల స్వచ్ఛమైన గాలి, ఆరోగ్యం మరియు సానుకూల శక్తి లభిస్తాయి. అలాగే సకల దేవతలు నివసించే గోమాతకు గ్రాసం (పచ్చగడ్డి, అరటిపండ్లు) సమర్పించడం అత్యంత పుణ్యప్రదమైన సేవ.",
            requiredMaterialsTelugu = listOf(
                "తులసి కోట, శుద్ధ జలం, పసుపు, కుంకుమ",
                "మట్టి ప్రమిద, నూనె/నెయ్యి, వత్తి, పుష్పాలు",
                "గోపూజకు పచ్చగడ్డి, నానబెట్టిన పెసలు లేదా అరటిపండ్లు"
            ),
            stepsTelugu = listOf(
                "ఉదయం స్నానానంతరం తులసి కోట చుట్టూ శుభ్రం చేసి చిన్న ముగ్గు వేయండి.",
                "తులసి మొక్కకు శుద్ధ జలం పోసి, కోటకు పసుపు-కుంకుమ అలంకరించండి.",
                "సాయంత్రం తులసి కోట వద్ద దీపం వెలిగించి, మూడు ప్రదక్షిణలు చేస్తూ 'యన్మూలే సర్వతీర్థాని' శ్లోకం పఠించండి.",
                "ద్వాదశి, ఆదివారం మరియు రాత్రి వేళల్లో తులసి ఆకులను కోయకూడదు.",
                "అవకాశం ఉన్నప్పుడు గోశాలలో గోమాతకు పసుపు-కుంకుమ బొట్టు పెట్టి భక్తితో గ్రాసం సమర్పించండి."
            ),
            mantrasTelugu = listOf(
                "యన్మూలే సర్వతీర్థాని యన్మధ్యే సర్వదేవతాః | యదగ్రే సర్వవేదాశ్చ తులసి త్వాం నమామ్యహం ||",
                "నమో దేవ్యై మహాదేవ్యై సురభ్యై చ నమో నమః | గవాం బీజస్వరూపాయై నమస్తే జగదంబికే ||"
            ),
            bestTimeTelugu = "ఉదయం స్నానానంతరం & సంధ్యా దీప వేళ",
            imageRes = DeityGalleryCatalog.drawableForDeity("lakshmi"),
            relatedStoryIds = listOf("story_lakshmi_kathalu", "story_alwar_charitra"),
            relatedSongIds = listOf("song_krishna_bhajan", "song_lakshmi_kanakadhara"),
            searchKeywords = listOf("tulasi", "tulsi", "gopuja", "cow", "తులసి", "గోపూజ")
        ),

        // 12. Sandhya Vandanam & Surya Namaskaram
        BhaktiSevaItem(
            id = "seva_sandhya_surya",
            titleTelugu = "సూర్య అర్ఘ్యం & గాయత్రీ ఉపాసన",
            titleEnglish = "Surya Arghyam & Gayatri Upasana",
            categoryTelugu = "సంధ్యా ఉపాసన",
            deityKey = "rama",
            deityDisplayTelugu = "శ్రీ సూర్యనారాయణుడు & గాయత్రీ మాత",
            shortDescriptionTelugu = "ఉదయం ప్రత్యక్ష దైవమైన సూర్యభగవానునికి జల అర్ఘ్యం మరియు గాయత్రీ మంత్ర ధ్యానం.",
            completeExplanationTelugu = "సూర్యుడు ప్రత్యక్ష దైవం. ఉదయం లేత సూర్యకిరణాలలో నిలబడి రాగి పాత్రతో శుద్ధ జలాన్ని సూర్యునికి అర్ఘ్యంగా సమర్పించి, గాయత్రీ మంత్రాన్ని జపించడం వల్ల ఆరోగ్యం, కంటి తేజస్సు, బుద్ధి వికాసం మరియు రోజంతా ఉత్సాహం లభిస్తాయి.",
            requiredMaterialsTelugu = listOf(
                "రాగి చెంబు (తామ్ర పాత్ర) మరియు శుద్ధ జలం",
                "కొద్దిగా కుంకుమ లేదా ఎర్రని పుష్పం (ఐచ్ఛికం)"
            ),
            stepsTelugu = listOf(
                "సూర్యోదయ సమయంలో తూర్పు వైపు నిలబడి రాగి పాత్రలో శుద్ధ జలం తీసుకోండి.",
                "రెండు చేతులతో పాత్రను ఎత్తి, పడుతున్న నీటి ధార గుండా లేత సూర్యకిరణాలను చూస్తూ మూడుసార్లు అర్ఘ్యం సమర్పించండి.",
                "నీరు నేరుగా పాదాలపై పడకుండా ఒక తులసి/పూల కుండీలో లేదా శుభ్రమైన పాత్రలో పడేలా చూడండి.",
                "సూర్య భగవానునికి నమస్కరించి కనీసం 11 లేదా 21 సార్లు గాయత్రీ మంత్రాన్ని ఏకాగ్రతతో జపించండి.",
                "శారీరక ఆరోగ్యం కోసం 3 నుండి 12 సూర్యనమస్కారాలు చేయడం మరింత శ్రేష్ఠం."
            ),
            mantrasTelugu = listOf(
                "ఓం భూర్భువస్సువః తత్సవితుర్వరేణ్యం భర్గో దేవస్య ధీమహి ధియో యో నః ప్రచోదయాత్ ||",
                "ఓం ఘృణిః సూర్య ఆదిత్యః | ఆదిత్యాయ చ సోమాయ మంగళాయ బుధాయ చ ||"
            ),
            bestTimeTelugu = "సూర్యోదయ సమయం (ఉదయం 6:00 – 7:30)",
            imageRes = DeityGalleryCatalog.drawableForDeity("rama"),
            relatedStoryIds = listOf("story_navagraha_kathalu", "story_ramayanam"),
            relatedSongIds = listOf("song_instrumental_tanpura", "song_suprabhatam"),
            searchKeywords = listOf("surya", "gayatri", "sandhya", "arghyam", "సూర్య", "గాయత్రీ", "సంధ్యా")
        )
    )

    fun getById(id: String): BhaktiSevaItem? = sevalu.find { it.id == id }
}
