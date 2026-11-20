package com.example.service

import kotlinx.coroutines.delay

/**
 * Unified interface for the AI Bhakti Assistant (దివ్య భక్తి సహాయకుడు).
 * When Firebase AI Logic is enabled, a Firebase-backed implementation can replace
 * [SampleBhaktiAiRepository] without changing any UI or ViewModel code.
 */
interface BhaktiAiRepository {
    val isLiveAiEnabled: Boolean
    val statusNoticeTelugu: String
    suspend fun askQuestionTelugu(question: String): BhaktiAiResult
}

data class BhaktiAiResult(
    val answerTelugu: String,
    val isSampleResponse: Boolean
)

/**
 * Placeholder implementation used when Firebase setup is not active.
 * Returns clearly labeled sample Telugu devotional guidance without making external API calls.
 */
class SampleBhaktiAiRepository : BhaktiAiRepository {

    override val isLiveAiEnabled: Boolean = false

    override val statusNoticeTelugu: String =
        "గమనిక: ప్రత్యక్ష Gemini AI భక్తి సమాధానాల కోసం Firebase AI Logic అవసరం. ప్రస్తుతం నమూనా (Sample) భక్తి సమాధానాలు చూపబడుతున్నాయి."

    override suspend fun askQuestionTelugu(question: String): BhaktiAiResult {
        delay(550L)
        val q = question.lowercase()

        val body = when {
            q.contains("రామ") || q.contains("rama") || q.contains("శ్రీరాముడు") ->
                "శ్రీరాముడు విష్ణుమూర్తి యొక్క ఏడవ అవతారం, మర్యాదా పురుషోత్తముడు. అయోధ్య చక్రవర్తి దశరథుడు మరియు కౌసల్యలకు జన్మించిన శ్రీరాముడు పితృవాక్య పరిపాలన, సత్యనిష్ఠ, ఏకపత్నీవ్రతం మరియు ధర్మరక్షణకు ఆదర్శంగా నిలిచాడు. వాల్మీకి రామాయణం మానవ జీవితంలో ధర్మాన్ని ఎలా ఆచరించాలో బోధిస్తుంది."

            q.contains("హనుమ") || q.contains("hanuman") || q.contains("ఆంజనేయ") ->
                "శ్రీ ఆంజనేయ స్వామి వాయుదేవుని అంశతో అంజనాదేవి, కేసరిలకు జన్మించాడు. అపారమైన బలం, బుద్ధి, వినయం మరియు నిశ్చలమైన రామభక్తికి ప్రతీక. చిన్నతనంలో సూర్యుడిని పండు అనుకుని ఆకాశానికి ఎగిరిన బాలుడు, సీతమ్మ జాడ కోసం సముద్రాన్ని దాటి, లక్ష్మణుని ప్రాణరక్షణకై సంజీవని పర్వతాన్ని మోసుకొచ్చాడు."

            q.contains("భగవద్గీత") || q.contains("గీత") || q.contains("కృష్ణ") || q.contains("krishna") || q.contains("gita") ->
                "కురుక్షేత్ర యుద్ధభూమిలో విషాదంలో మునిగిన అర్జునునికి శ్రీకృష్ణ భగవానుడు బోధించిన దివ్య జ్ఞానమే భగవద్గీత. ఫలాపేక్ష లేకుండా నీ కర్తవ్యాన్ని నిర్వర్తించు (నిష్కామ కర్మయోగం), జ్ఞానయోగం మరియు అచంచలమైన భక్తియోగం ద్వారా ఆత్మశాంతిని పొందవచ్చని గీత మనకు మార్గనిర్దేశం చేస్తుంది."

            q.contains("శివ") || q.contains("shiva") || q.contains("మహాదేవ") ->
                "పరమశివుడు సృష్టి, స్థితి, లయకారకులలో లయకారుడు మరియు ఆదియోగి. కైలాస పర్వతంపై నివసించే భోళాశంకరుడు భక్తుల నిష్కల్మషమైన భక్తికి సులభంగా ప్రసన్నుడవుతాడు. క్షీరసాగర మథనంలో లోకకల్యాణం కోసం హాలాహలాన్ని కంఠంలో దాచుకుని నీలకంఠుడయ్యాడు. 'ఓం నమః శివాయ' పంచాక్షరీ మంత్రం మనసుకు శాంతిని ఇస్తుంది."

            q.contains("ధర్మ") || q.contains("dharma") ->
                "ధర్మం అంటే కేవలం మతపరమైన ఆచారం కాదు — 'ధారయతి ఇతి ధర్మః' అనగా సమాజాన్ని, సృష్టిని, మానవత్వాన్ని నిలబెట్టే సత్యం, అహింస, దయ, కర్తవ్యనిష్ఠ మరియు న్యాయమైన జీవన విధానమే ధర్మం. ప్రతి వ్యక్తి తన బాధ్యతను నిజాయితీగా నిర్వర్తించడమే నిజమైన ధర్మాచరణ."

            q.contains("వినాయక") || q.contains("గణేశ") || q.contains("ganesha") ->
                "శ్రీ మహాగణపతి విఘ్నహర్త మరియు బుద్ధి, సిద్ధి ప్రదాత. ఏ శుభకార్యం ప్రారంభించినా ముందుగా విఘ్నేశ్వరుని స్మరించడం తెలుగు సంప్రదాయం. తల్లిదండ్రులైన పార్వతీపరమేశ్వరులకు ప్రదక్షిణ చేసి, వారే తన సమస్త విశ్వమని చాటిచెప్పిన వినాయకుని కథ మనకు మాతాపితరుల గౌరవాన్ని బోధిస్తుంది."

            else ->
                "మీరు అడిగిన భక్తి ప్రశ్న చాలా ఉత్తమమైనది. సనాతన ధర్మంలో భక్తి, శ్రద్ధ, సత్యం మరియు పరోపకారం ముఖ్యమైన మార్గాలు. రామాయణం, భాగవతం, భగవద్గీత కథల ద్వారా మన నిత్య జీవితంలో శాంతిని, ధైర్యాన్ని పొందవచ్చు. మరిన్ని లోతైన, వ్యక్తిగత సమాధానాల కోసం Firebase AI Logic ను ప్రారంభించవచ్చు."
        }

        val labeled = "[నమూనా సమాధానం — Sample Response]\n\n$body\n\n— ప్రత్యక్ష AI సమాధానాల కోసం Firebase AI Logic అవసరం."
        return BhaktiAiResult(answerTelugu = labeled, isSampleResponse = true)
    }
}
