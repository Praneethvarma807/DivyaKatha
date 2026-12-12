package com.example.ui.screens

import android.content.*
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.*
import android.widget.Toast
import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.*
import com.example.data.courtyardStories
import com.example.model.AppRoute
import com.example.viewmodel.DivyaKathaluViewModel
import java.util.*

val largeControls = mutableStateOf(false)
internal val pages = listOf("నేటి సాధన","నా మందిరం","శ్లోక సాధన","అమ్మమ్మ కథలు","దీక్ష","పండుగలు","యాత్ర","ప్రత్యక్ష దర్శనం","రాముడి కుటుంబం","భక్తి షార్ట్స్","స్టేటస్","కుటుంబం")

@Composable internal fun Action(label:String, click:()->Unit) {
    FilledTonalButton(onClick=click, shape=androidx.compose.foundation.shape.RoundedCornerShape(15.dp),
        modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text(label) }
}

@Composable internal fun Courtyard(vm:DivyaKathaluViewModel, uid:String, close:()->Unit) = key(uid) {
    val c = LocalContext.current
    val prefs = remember { c.getSharedPreferences("courtyard_$uid",0) }
    var member by remember { mutableStateOf(prefs.getString("active", "నేను")!!) }
    var page by rememberSaveable { mutableIntStateOf(-1) }
    var line by remember { mutableIntStateOf(-1) }
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember { mutableStateOf(false) }
    var serial by remember { mutableIntStateOf(0) }
    fun note(s:String) = Toast.makeText(c,s,Toast.LENGTH_SHORT).show()
    fun stop() { serial++; engine?.stop(); line = -1 }
    fun go(i:Int) { stop(); page=i }
    fun back() { if(page<0) close() else go(-1) }
    BackHandler { back() }
    DisposableEffect(c) {
        val t = TextToSpeech(c.applicationContext) { ready = it == TextToSpeech.SUCCESS }
        engine=t
        onDispose { t.stop(); t.shutdown() }
    }
    fun speak(rows:List<String>, granny:Boolean=false, offset:Int=0) {
        val t=engine ?: return
        if(!ready || t.setLanguage(Locale("te","IN"))<0) { note("ఫోన్‌లో తెలుగు వాయిస్ అందుబాటులో లేదు"); return }
        vm.globalAudioController.pauseAll()
        stop()
        val session=serial
        t.setSpeechRate(if(granny) 0.78f else 0.88f)
        t.setPitch(if(granny) 0.91f else 1f)
        val main=android.os.Handler(android.os.Looper.getMainLooper())
        t.setOnUtteranceProgressListener(object:UtteranceProgressListener(){
            override fun onStart(id:String) { main.post { if(session==serial) line=id.toInt()+offset } }
            override fun onDone(id:String) { main.post { if(session==serial && id.toInt()==rows.lastIndex) line=-1 } }
            override fun onError(id:String) { main.post { if(session==serial) { stop(); note("తెలుగు వాయిస్ పనిచేయలేదు") } } }
        })
        rows.forEachIndexed { i,s -> t.speak(s,TextToSpeech.QUEUE_ADD,null,i.toString()) }
    }
    fun song(id:String) {
        val track=vm.repository.songs.find { it.id==id } ?: return note("పాట అందుబాటులో లేదు")
        stop()
        vm.playDevotionalSong(track,listOf(track))
    }
    val voice=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val q=result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.lowercase() ?: return@rememberLauncherForActivityResult
        when {
            "హనుమ" in q || "చాలీస" in q || "hanuman" in q -> song("song_hanuman_chalisa_song")
            "సుప్ర" in q || "supra" in q -> song("song_suprabhatam")
            "ఆపు" in q || "stop" in q -> {stop();vm.globalAudioController.pauseAll()}
            "పూజ" in q || "మందిర" in q -> go(1)
            "కథ" in q -> go(3)
            "శ్లోక" in q -> go(2)
            "యాత్ర" in q -> go(6)
            "పంచాంగ" in q -> vm.navigateTo(AppRoute.Panchangam)
            else -> note("మళ్లీ చెప్పండి • $q")
        }
    }
    val menuScroll = rememberScrollState()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).statusBarsPadding()) {
        CourtyardBar(page, member, ::back, { go(11) }) {
            largeControls.value = !largeControls.value
            c.getSharedPreferences("display",0).edit().putBoolean("large",largeControls.value).apply()
        }
        if (line >= 0) TextButton(onClick=::stop, modifier=Modifier.align(Alignment.CenterHorizontally)) {
            Text("చదవడం ఆపు")
        }
        key(page,member) {
            val daily = remember { c.getSharedPreferences("member_${uid.length}_${uid}_$member",0) }
            val scroll = if (page < 0) menuScroll else rememberScrollState()
            Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(horizontal=16.dp)
                .padding(top=12.dp,bottom=96.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                when(page) {
                    -1 -> CourtyardMenu(daily, ::go) {
                            stop()
                            runCatching { voice.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                                .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"te-IN")
                                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)) }
                                .onFailure { note("వాయిస్ గుర్తింపు అందుబాటులో లేదు") }
                    }
                    0 -> {
                        val hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val now=if(hour<12) 0 else if(hour<17) 1 else 2
                        listOf("ఉదయం • సుప్రభాతం","మధ్యాహ్నం • శ్లోకం","సాయంత్రం • హారతి").forEachIndexed { i,title ->
                            Action((if(i==now) "ఇప్పుడు • " else "")+title) {
                                when(i){0->song("song_suprabhatam");1->speak(verses[0]);else->speak(listOf("జయ మంగళం నిత్య శుభ మంగళం","శ్రీరామచంద్రునికి జయ మంగళం","సీతా సమేతునికి శుభ మంగళం"))}
                            }
                            Tick(daily,"routine_${today()}_$i","పూర్తయింది")
                        }
                        Action("పాట ఆపు") { vm.globalAudioController.pauseAll() }
                    }
                    1 -> Shrine(daily)
                    2 -> {
                        var n by remember { mutableIntStateOf(0) }
                        listOf("గణపతి","హనుమాన్","సరస్వతి").forEachIndexed { i,title -> Action(title){stop(); n=i} }
                        Text(listOf("నా పనులలో ఆటంకాలు తొలగించు గణపతీ.","వేగం, వివేకం, ఇంద్రియ నిగ్రహం కలిగిన రామదూతకు నమస్కారం.","విద్య ప్రారంభిస్తున్నాను తల్లీ, నాకు సాఫల్యం కలిగించు.")[n])
                        Action("పూర్తి శ్లోకం వినండి"){speak(verses[n])}
                        Text("ఒక్కో పాదం నొక్కి విని పలకండి")
                        verses[n].forEachIndexed { i,s ->
                            Text(s,Modifier.fillMaxWidth().background(if(line==i) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                                .clickable { speak(listOf(s),offset=i) }.padding(14.dp))
                        }
                        Tick(daily,"verse_$n","నేర్చుకున్నాను")
                    }
                    3 -> {
                        var query by rememberSaveable { mutableStateOf("") }
                        OutlinedTextField(query, { query=it }, label={Text("కథ పేరు వెతకండి")},
                            singleLine=true, modifier=Modifier.fillMaxWidth())
                        val matches = courtyardStories.filter {
                            it.titleTelugu.contains(query.trim()) || it.titleEnglish.contains(query.trim(), true)
                        }
                        if (matches.isEmpty()) Text("కథ దొరకలేదు. మరో పేరు ప్రయత్నించండి.")
                        matches.forEach { story ->
                            val ep=story.chapters.first().episodes.first()
                            StoryPanel(story, read={ stop(); vm.navigateTo(AppRoute.StoryDetail(story.id)) }) {
                                speak(listOf("రా బంగారం, నీకో కథ చెబుతాను. "+story.titleTelugu)+ep.paragraphsTelugu+"మరి మనం నేర్చుకున్నది ఏంటో తెలుసా? "+ep.moralTelugu,true)
                            }
                        }
                    }
                    4 -> Vow(daily)
                    5 -> Festivals(daily)
                    6 -> Trip(vm.repository.temples)
                    7 -> {
                        Text("ఆలయ అధికారిక సైట్‌లో ప్రత్యక్ష ప్రసారం అందుబాటులో ఉన్న సమయంలో చూడండి.")
                        Action("షిర్డీ • సాయి దర్శనం"){ c.openPage("https://sai.org.in/") }
                        Action("ముంబై • సిద్ధివినాయక దర్శనం కోసం అధికారిక యాప్"){ c.openPage("https://www.siddhivinayak.org/siddhivinayak-app/") }
                    }
                    8 -> Relatives()
                    9,10 -> {
                        LaunchedEffect(Unit) { vm.globalAudioController.pauseAll() }
                        Clips(page==10)
                    }
                    11 -> {
                        var name by remember { mutableStateOf("") }
                        Text("ఈ ఖాతాలో ఈ ఫోన్‌కి మాత్రమే • మందిరం, దీక్ష, సాధన విడివిడిగా ఉంటాయి.")
                        fun select(s:String) {
                            val names=prefs.getStringSet("members",setOf("నేను"))!!.plus(s)
                            prefs.edit().putStringSet("members",names).putString("active",s).apply()
                            member=s
                            go(-1)
                        }
                        prefs.getStringSet("members",setOf("నేను"))!!.sorted().forEach { s -> Action(if(member==s) "✓ $s" else s){select(s)} }
                        OutlinedTextField(name,{name=it.take(28)},label={Text("పేరు")},singleLine=true)
                        Action("సభ్యుని చేర్చండి"){ if(name.isNotBlank()) select(name.trim()) }
                    }
                }
            }
        }
    }
}

internal fun Context.openPage(url:String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url))) }.onFailure { Toast.makeText(this,"లింక్ తెరవలేదు",Toast.LENGTH_SHORT).show() }
}
