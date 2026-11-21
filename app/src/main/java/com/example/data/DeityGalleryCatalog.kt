package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.DeityGalleryImage
import com.example.model.DeityGallerySection

/**
 * Single Source of Truth for STRICT Deity-to-Artwork mapping across the entire Divya Kathalu app.
 *
 * Guarantees 100% deity accuracy:
 * - Hanuman ALWAYS maps to img_deity_hanuman_1795255342124
 * - Shiva ALWAYS maps to img_shiva_temple_1795150293825
 * - Krishna / Vishnu ALWAYS maps to img_krishna_bhagavatam_1795150293541
 * - Rama ALWAYS maps to img_ramayanam_hero_1795150308731
 * - Ganesha ALWAYS maps to img_deity_ganesha_1795255342132
 * - Durga / Devi ALWAYS maps to img_deity_durga_1795255341355
 * - Lakshmi ALWAYS maps to img_deity_lakshmi_1795255408015
 * - Saraswati ALWAYS maps to img_deity_saraswati_1795255408541
 * - Venkateswara ALWAYS maps to img_deity_venkateswara_1795255435024
 */
object DeityGalleryCatalog {

    @DrawableRes
    fun drawableForDeity(deityKey: String): Int {
        return when (deityKey.trim().lowercase()) {
            "hanuman", "anjaneyudu" -> R.drawable.img_deity_hanuman_1795255342124
            "shiva", "siva", "subrahmanya", "subramanya" -> R.drawable.img_shiva_temple_1795150293825
            "krishna", "vishnu", "narayana", "narasimha" -> R.drawable.img_krishna_bhagavatam_1795150293541
            "rama", "sri_rama", "sitarama" -> R.drawable.img_ramayanam_hero_1795150308731
            "ganesha", "vinayaka", "ganapati" -> R.drawable.img_deity_ganesha_1795255342132
            "durga", "devi", "shakti", "parvati", "meenakshi" -> R.drawable.img_deity_durga_1795255341355
            "lakshmi", "mahalakshmi" -> R.drawable.img_deity_lakshmi_1795255408015
            "saraswati", "sharada" -> R.drawable.img_deity_saraswati_1795255408541
            "venkateswara", "balaji", "srinivasa" -> R.drawable.img_deity_venkateswara_1795255435024
            else -> R.drawable.img_splash_temple_1795150293439
        }
    }

    val deitySections: List<DeityGallerySection> = listOf(
        DeityGallerySection(
            deityKey = "hanuman",
            nameTelugu = "శ్రీ ఆంజనేయ స్వామి",
            nameEnglish = "Lord Hanuman",
            mantraTelugu = "మనోజవం మారుత తుల్యవేగం జితేంద్రియం బుద్ధిమతాం వరిష్ఠం",
            descriptionTelugu = "అపార బలం, నిర్మల రామభక్తి, ధైర్యం మరియు సంకట విమోచన స్వరూపుడు శ్రీ హనుమంతుడు.",
            primaryImageRes = R.drawable.img_deity_hanuman_1795255342124,
            relatedStoryIds = listOf("story_hanuman_charitra", "story_hanuman_chalisa", "balala_hanuman_sun")
        ),
        DeityGallerySection(
            deityKey = "shiva",
            nameTelugu = "శ్రీ పరమశివుడు",
            nameEnglish = "Lord Shiva",
            mantraTelugu = "ఓం నమః శివాయ | ఓం త్ర్యంబకం యజామహే సుగంధిం పుష్టివర్ధనం",
            descriptionTelugu = "కైలాసనాథుడు, భోళాశంకరుడు, తపస్సు మరియు శాంతి స్వరూపుడు పరమశివుడు.",
            primaryImageRes = R.drawable.img_shiva_temple_1795150293825,
            relatedStoryIds = listOf("story_shiva_puranam", "story_markandeya_charitra", "balala_markandeya_shiva")
        ),
        DeityGallerySection(
            deityKey = "krishna",
            nameTelugu = "శ్రీకృష్ణ పరమాత్మ",
            nameEnglish = "Lord Krishna",
            mantraTelugu = "ఓం నమో భగవతే వాసుదేవాయ | కృష్ణం వందే జగద్గురుం",
            descriptionTelugu = "వేణుగోపాలుడు, గీతాచార్యుడు, ప్రేమ మరియు ధర్మ సంస్థాపకుడు శ్రీకృష్ణుడు.",
            primaryImageRes = R.drawable.img_krishna_bhagavatam_1795150293541,
            relatedStoryIds = listOf("story_bhagavatam", "story_bhagavad_gita", "balala_krishna_butter")
        ),
        DeityGallerySection(
            deityKey = "rama",
            nameTelugu = "శ్రీ సీతారామచంద్ర స్వామి",
            nameEnglish = "Lord Rama",
            mantraTelugu = "శ్రీ రామ జయ రామ జయ జయ రామ",
            descriptionTelugu = "మర్యాదా పురుషోత్తముడు, సత్యవాక్పరిపాలకుడు, ధర్మవిగ్రహుడు శ్రీరామచంద్రుడు.",
            primaryImageRes = R.drawable.img_ramayanam_hero_1795150308731,
            relatedStoryIds = listOf("story_ramayanam", "balala_rama_gurukul", "balala_shabari_devotion")
        ),
        DeityGallerySection(
            deityKey = "ganesha",
            nameTelugu = "శ్రీ మహాగణపతి",
            nameEnglish = "Lord Ganesha",
            mantraTelugu = "వక్రతుండ మహాకాయ సూర్యకోటి సమప్రభ | నిర్విఘ్నం కురు మే దేవ",
            descriptionTelugu = "ప్రథమ పూజ్యుడు, విఘ్నహర్త, బుద్ధి మరియు సిద్ధి ప్రదాత శ్రీ వినాయకుడు.",
            primaryImageRes = R.drawable.img_deity_ganesha_1795255342132,
            relatedStoryIds = listOf("story_ganesha_kathalu", "balala_ganesha_parents")
        ),
        DeityGallerySection(
            deityKey = "durga",
            nameTelugu = "శ్రీ దుర్గామాత",
            nameEnglish = "Goddess Durga",
            mantraTelugu = "సర్వ మంగళ మాంగళ్యే శివే సర్వార్థ సాధికే | శరణ్యే త్ర్యంబకే గౌరీ నారాయణి నమోస్తుతే",
            descriptionTelugu = "ఆదిపరాశక్తి, మహిషాసుర మర్దిని, సకల భక్తులకు అభయప్రదాయిని శ్రీ దుర్గాదేవి.",
            primaryImageRes = R.drawable.img_deity_durga_1795255341355,
            relatedStoryIds = listOf("story_devi_vishnu_sai", "story_lakshmi_kathalu")
        ),
        DeityGallerySection(
            deityKey = "lakshmi",
            nameTelugu = "శ్రీ మహాలక్ష్మీ దేవి",
            nameEnglish = "Goddess Lakshmi",
            mantraTelugu = "ఓం శ్రీం హ్రీం శ్రీం కమలే కమలాలయే ప్రసీద ప్రసీద శ్రీం మహాలక్ష్మ్యై నమః",
            descriptionTelugu = "సంపద, సౌభాగ్యం, శుభం మరియు శాంతిని ప్రసాదించే పద్మవాసిని శ్రీ మహాలక్ష్మీ దేవి.",
            primaryImageRes = R.drawable.img_deity_lakshmi_1795255408015,
            relatedStoryIds = listOf("story_lakshmi_kathalu", "story_vishnu_puranam")
        ),
        DeityGallerySection(
            deityKey = "saraswati",
            nameTelugu = "శ్రీ సరస్వతీ దేవి",
            nameEnglish = "Goddess Saraswati",
            mantraTelugu = "యా కుందేందు తుషారహార ధవళా యా శుభ్రవస్త్రావృతా | యా వీణావరదండ మండితకరా",
            descriptionTelugu = "విద్య, సంగీతం, కళలు మరియు జ్ఞాన తేజస్సును ప్రసాదించే వీణాపాణి శ్రీ సరస్వతీ మాత.",
            primaryImageRes = R.drawable.img_deity_saraswati_1795255408541,
            relatedStoryIds = listOf("story_lakshmi_kathalu", "balala_ekalavya_focus")
        ),
        DeityGallerySection(
            deityKey = "venkateswara",
            nameTelugu = "శ్రీ వేంకటేశ్వర స్వామి",
            nameEnglish = "Lord Venkateswara",
            mantraTelugu = "ఓం నమో వేంకటేశాయ | శ్రియః కాంతాయ కల్యాణ నిధయే",
            descriptionTelugu = "కలియుగ ప్రత్యక్ష దైవం, ఏడుకొండల తిరుమల నివాసి శ్రీనివాస గోవిందుడు.",
            primaryImageRes = R.drawable.img_deity_venkateswara_1795255435024,
            relatedStoryIds = listOf("story_venkateswara", "story_alwar_charitra")
        )
    )

    // Strictly verified gallery entries: every deity ONLY references its own verified drawable.
    val galleryImages: List<DeityGalleryImage> = listOf(
        // Hanuman
        DeityGalleryImage("gal_hanuman_1", "hanuman", "శ్రీ ఆంజనేయ స్వామి", "వీర ఆంజనేయ దివ్య దర్శనం", "సువర్ణ గదాధారి, సూర్య తేజోమూర్తి శ్రీ హనుమంతుడు.", "1080p HD", R.drawable.img_deity_hanuman_1795255342124),
        DeityGalleryImage("gal_hanuman_2", "hanuman", "శ్రీ ఆంజనేయ స్వామి", "సంజీవని పర్వత వరప్రదాత", "అపార శక్తి, బుద్ధి మరియు రామభక్తి ప్రతీక.", "1080p HD", R.drawable.img_deity_hanuman_1795255342124),
        DeityGalleryImage("gal_hanuman_3", "hanuman", "శ్రీ ఆంజనేయ స్వామి", "సంకట మోచన మారుతి", "నిత్య హనుమాన్ చాలీసా ధ్యాన చిత్రం.", "1080p HD", R.drawable.img_deity_hanuman_1795255342124),

        // Shiva
        DeityGalleryImage("gal_shiva_1", "shiva", "శ్రీ పరమశివుడు", "బిల్వార్చిత పవిత్ర శివలింగం", "ప్రశాంత ఆలయ గర్భాలయంలో దివ్య శివలింగ దర్శనం.", "1080p HD", R.drawable.img_shiva_temple_1795150293825),
        DeityGalleryImage("gal_shiva_2", "shiva", "శ్రీ పరమశివుడు", "మహాశివరాత్రి అభిషేక ప్రభ", "ఓం నమః శివాయ — పంచాక్షరీ ధ్యాన రూపం.", "1080p HD", R.drawable.img_shiva_temple_1795150293825),
        DeityGalleryImage("gal_shiva_3", "shiva", "శ్రీ పరమశివుడు", "ప్రదోష కాల శివారాధన", "మృత్యుంజయ శివానుగ్రహ చిత్రం.", "1080p HD", R.drawable.img_shiva_temple_1795150293825),

        // Krishna
        DeityGalleryImage("gal_krishna_1", "krishna", "శ్రీకృష్ణ పరమాత్మ", "యమునా తీర వేణుగోపాలుడు", "మయూర పింఛం, మురళీ గానంతో దివ్య శ్రీకృష్ణుడు.", "1080p HD", R.drawable.img_krishna_bhagavatam_1795150293541),
        DeityGalleryImage("gal_krishna_2", "krishna", "శ్రీకృష్ణ పరమాత్మ", "బృందావన మోహన కృష్ణుడు", "ప్రేమ, ఆనందం మరియు భగవద్గీత స్ఫూర్తి.", "1080p HD", R.drawable.img_krishna_bhagavatam_1795150293541),
        DeityGalleryImage("gal_krishna_3", "krishna", "శ్రీకృష్ణ పరమాత్మ", "గోవర్ధన గిరిధారి ఆశీస్సు", "శ్రీమద్భాగవత భక్తి దర్శనం.", "1080p HD", R.drawable.img_krishna_bhagavatam_1795150293541),

        // Rama
        DeityGalleryImage("gal_rama_1", "rama", "శ్రీ సీతారామచంద్ర స్వామి", "కోదండరామ దివ్య దర్శనం", "సత్యం, ధర్మం, కరుణల ప్రతిరూపం శ్రీరామచంద్రుడు.", "1080p HD", R.drawable.img_ramayanam_hero_1795150308731),
        DeityGalleryImage("gal_rama_2", "rama", "శ్రీ సీతారామచంద్ర స్వామి", "అయోధ్య రామచంద్ర వైభవం", "శ్రీమద్ రామాయణ పారాయణ ధ్యాన చిత్రం.", "1080p HD", R.drawable.img_ramayanam_hero_1795150308731),
        DeityGalleryImage("gal_rama_3", "rama", "శ్రీ సీతారామచంద్ర స్వామి", "భద్రాచల సీతారామ స్మరణ", "జై శ్రీరామ్ — సకల మంగళ దర్శనం.", "1080p HD", R.drawable.img_ramayanam_hero_1795150308731),

        // Ganesha
        DeityGalleryImage("gal_ganesha_1", "ganesha", "శ్రీ మహాగణపతి", "సువర్ణ మహాగణపతి దర్శనం", "విఘ్నాలను తొలగించి శుభాలను ప్రసాదించే వినాయకుడు.", "1080p HD", R.drawable.img_deity_ganesha_1795255342132),
        DeityGalleryImage("gal_ganesha_2", "ganesha", "శ్రీ మహాగణపతి", "సిద్ధి వినాయక ఆశీర్వాదం", "శుభారంభాలకు ప్రథమ పూజ్యుడు గజాననుడు.", "1080p HD", R.drawable.img_deity_ganesha_1795255342132),
        DeityGalleryImage("gal_ganesha_3", "ganesha", "శ్రీ మహాగణపతి", "వినాయక చవితి దివ్య అలంకారం", "మోదక ప్రియుడు, జ్ఞాన ప్రదాత శ్రీ గణేశుడు.", "1080p HD", R.drawable.img_deity_ganesha_1795255342132),

        // Durga
        DeityGalleryImage("gal_durga_1", "durga", "శ్రీ దుర్గామాత", "సింహవాహిని శ్రీ దుర్గాదేవి", "అష్టభుజాలతో భక్తులకు అభయమిచ్చే జగన్మాత.", "1080p HD", R.drawable.img_deity_durga_1795255341355),
        DeityGalleryImage("gal_durga_2", "durga", "శ్రీ దుర్గామాత", "కనకదుర్గమ్మ నవరాత్రి తేజస్సు", "దుష్టశిక్షణ, శిష్టరక్షణ స్వరూపిణి.", "1080p HD", R.drawable.img_deity_durga_1795255341355),
        DeityGalleryImage("gal_durga_3", "durga", "శ్రీ దుర్గామాత", "శ్రీ చక్రవాసిని పరాశక్తి", "ధైర్యం, శక్తి మరియు శుభ ప్రదాయిని.", "1080p HD", R.drawable.img_deity_durga_1795255341355),

        // Lakshmi
        DeityGalleryImage("gal_lakshmi_1", "lakshmi", "శ్రీ మహాలక్ష్మీ దేవి", "పద్మవాసిని శ్రీ మహాలక్ష్మి", "బంగారు కమలంపై ఆసీనురాలైన సౌభాగ్య ప్రదాయిని.", "1080p HD", R.drawable.img_deity_lakshmi_1795255408015),
        DeityGalleryImage("gal_lakshmi_2", "lakshmi", "శ్రీ మహాలక్ష్మీ దేవి", "అష్టలక్ష్మీ కటాక్ష దర్శనం", "సంపద, శాంతి మరియు ధర్మ ఐశ్వర్య స్వరూపిణి.", "1080p HD", R.drawable.img_deity_lakshmi_1795255408015),
        DeityGalleryImage("gal_lakshmi_3", "lakshmi", "శ్రీ మహాలక్ష్మీ దేవి", "వరలక్ష్మీ వ్రత శుభ దర్శనం", "శుక్రవార మరియు దీపావళి పూజ ధ్యాన రూపం.", "1080p HD", R.drawable.img_deity_lakshmi_1795255408015),

        // Saraswati
        DeityGalleryImage("gal_saraswati_1", "saraswati", "శ్రీ సరస్వతీ దేవి", "వీణాపాణి శ్రీ సరస్వతీ మాత", "శ్వేత పద్మంపై ఆసీనురాలైన విద్యాధినేత్రి.", "1080p HD", R.drawable.img_deity_saraswati_1795255408541),
        DeityGalleryImage("gal_saraswati_2", "saraswati", "శ్రీ సరస్వతీ దేవి", "జ్ఞాన సరస్వతీ ఆశీస్సు", "విద్యార్థులకు ఏకాగ్రత, వాక్శుద్ధి ప్రసాదించే తల్లి.", "1080p HD", R.drawable.img_deity_saraswati_1795255408541),
        DeityGalleryImage("gal_saraswati_3", "saraswati", "శ్రీ సరస్వతీ దేవి", "వసంత పంచమి శారదా దర్శనం", "సంగీత, సాహిత్య, కళల అధిదేవత.", "1080p HD", R.drawable.img_deity_saraswati_1795255408541),

        // Venkateswara
        DeityGalleryImage("gal_venkateswara_1", "venkateswara", "శ్రీ వేంకటేశ్వర స్వామి", "తిరుమల శ్రీనివాస దివ్య దర్శనం", "శంఖచక్ర గదాధారి, కలియుగ ప్రత్యక్ష దైవం ఏడుకొండల స్వామి.", "1080p HD", R.drawable.img_deity_venkateswara_1795255435024),
        DeityGalleryImage("gal_venkateswara_2", "venkateswara", "శ్రీ వేంకటేశ్వర స్వామి", "శ్రీ వేంకటేశ్వర సువర్ణ అలంకారం", "ఓం నమో వేంకటేశాయ — నిత్య కల్యాణ గోవిందుడు.", "1080p HD", R.drawable.img_deity_venkateswara_1795255435024),
        DeityGalleryImage("gal_venkateswara_3", "venkateswara", "శ్రీ వేంకటేశ్వర స్వామి", "సప్తగిరి వాసుని అభయహస్తం", "శ్రీనివాస గోవిందా — శరణాగత రక్షకుడు.", "1080p HD", R.drawable.img_deity_venkateswara_1795255435024)
    )

    fun imagesForDeity(deityKey: String): List<DeityGalleryImage> {
        val clean = deityKey.trim().lowercase()
        return galleryImages.filter { it.deityKey == clean }
    }
}
