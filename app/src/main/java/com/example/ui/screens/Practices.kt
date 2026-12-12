package com.example.ui.screens

import android.content.SharedPreferences
import android.location.Location
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.portraits
import com.example.service.DevotionalSoundEffects
import com.example.model.TempleItem
import java.util.Calendar
import kotlin.math.roundToInt

internal fun today(): Long {
    val now=System.currentTimeMillis()
    return (now+java.util.TimeZone.getDefault().getOffset(now))/86400000L
}

@Composable internal fun Tick(p:SharedPreferences, id:String, title:String) {
    var checked by remember(id){mutableStateOf(p.getBoolean(id,false))}
    Action((if(checked) "✓ " else "○ ")+title) {
        checked=!checked
        p.edit().putBoolean(id,checked).apply()
    }
}

@Composable internal fun Shrine(p:SharedPreferences) {
    val c=LocalContext.current
    val bell=remember { DevotionalSoundEffects(c) }
    DisposableEffect(bell) { onDispose { bell.release() } }
    var names by remember { mutableStateOf(p.getStringSet("shrine",setOf("గణపతి"))!!.toSet()) }
    var lit by remember { mutableStateOf(false) }
    var flowers by remember { mutableIntStateOf(0) }
    Row(Modifier.fillMaxWidth()) {
        portraits.filterKeys { it in names }.forEach { (_,res) ->
            Image(painterResource(res),null,Modifier.weight(1f).height(160.dp))
        }
    }
    Text((if(lit) "🪔  " else "")+"🌺".repeat(flowers),style=MaterialTheme.typography.headlineMedium)
    Action(if(lit) "దీపం ఆర్పండి" else "దీపం వెలిగించండి"){lit=!lit}
    Action("గంట మోగించండి"){bell.playTempleBell()}
    Action("పూలు సమర్పించండి"){flowers=flowers%8+1}
    Text("మందిరంలో దేవతలను ఎంచుకోండి")
    portraits.keys.forEach { name ->
        Action(if(name in names) "✓ $name" else name) {
            if(name !in names || names.size>1) {
                names=if(name in names) names-name else names+name
                p.edit().putStringSet("shrine",names).apply()
            }
        }
    }
}

@Composable internal fun Vow(p:SharedPreferences) {
    var length by remember { mutableIntStateOf(p.getInt("days",0)) }
    val now=today()
    if(length==0) {
        listOf(21,41).forEach { n -> Action("$n రోజుల దీక్ష మొదలు"){p.edit().putInt("days",n).putLong("start",now).remove("done").apply();length=n} }
        return
    }
    val n=(now-p.getLong("start",now)+1).toInt()
    var done by remember { mutableStateOf(p.getStringSet("done",emptySet())!!.toSet()) }
    Text("పూర్తైన రోజులు  ${done.size} / $length")
    LinearProgressIndicator(progress={done.size.toFloat()/length},modifier=Modifier.fillMaxWidth())
    if(n in 1..length) {
        Text("$n వ రోజు • ప్రార్థన, జపం, సేవ")
        Action(if("$n" in done) "✓ ఈరోజు పూర్తయింది • వెనక్కి తీసుకోండి" else "ఈరోజు పూర్తి చేశాను") {
            done=if("$n" in done) done-"$n" else done+"$n"
            p.edit().putStringSet("done",done).apply()
        }
    } else Text("దీక్ష కాలం ముగిసింది")
    var confirm by remember { mutableStateOf(false) }
    Action("దీక్షను ముగించండి"){confirm=true}
    if(confirm) AlertDialog(onDismissRequest={confirm=false},text={Text("ఈ దీక్ష ప్రగతిని తొలగించాలా?")},confirmButton={TextButton(onClick={p.edit().remove("days").remove("done").apply();length=0}){Text("అవును")}},dismissButton={TextButton(onClick={confirm=false}){Text("వద్దు")}})
}

@Composable internal fun Festivals(p:SharedPreferences) {
    listOf(
        listOf("ఉగాది","చైత్ర శుద్ధ పాడ్యమి తెలుగు నూతన సంవత్సర ఆరంభం. ఆరు రుచులు జీవితంలోని రకరకాల అనుభవాలను సూచిస్తాయి.","ఇంటిని అలంకరించి ప్రార్థించండి. పచ్చడి చేసి నివేదించి పంచాంగం వినండి.","వేపపువ్వు","బెల్లం","చింతపండు","మామిడి","మిరప","ఉప్పు"),
        listOf("వినాయక చవితి","భాద్రపద శుద్ధ చవితిన గణపతి ఆవిర్భావాన్ని స్మరిస్తారు.","మట్టి గణపతిని ప్రతిష్ఠించి పూలతో పూజించండి. కథ చదివి ఉండ్రాళ్లు నివేదించండి.","మట్టి వినాయకుడు","పూలు","గరిక","ఉండ్రాళ్లు"),
        listOf("శ్రీరామ నవమి","చైత్ర శుద్ధ నవమి శ్రీరాముడి జన్మదినం. తెలుగు ప్రాంతాల్లో సీతారామ కల్యాణం నిర్వహిస్తారు.","సీతారాముల చిత్రానికి పూలు సమర్పించి రామనామం జపించండి. పానకం పంచండి.","బెల్లం","మిరియాలు","పెసరపప్పు","పూలు")
    ).forEach { f ->
        var open by remember { mutableStateOf(false) }
        Action(f.first()){open=!open}
        if(open) {Text(f[1]);Text(f[2]); f.drop(3).forEach { Tick(p,"festival_${f[0]}_$it",it) }}
    }
}

@Composable internal fun Trip(temples:List<TempleItem>) {
    val c=LocalContext.current
    var q by remember { mutableStateOf("") }
    val places=remember(temples){temples.filter { it.latitude in 6.0..38.0 && it.longitude in 67.0..98.0 }}
    var target by remember { mutableStateOf<TempleItem?>(null) }
    OutlinedTextField(q,{q=it},label={Text("ఆలయం లేదా ఊరు")})
    places.filter { t -> (t.searchKeywords+listOf(t.nameTelugu,t.locationTelugu)).any { it.contains(q.trim(),true) } }.take(6).forEach { t ->
        Action(t.nameTelugu+" • "+t.locationTelugu){target=t}
    }
    target?.let { t ->
        Text(t.nameTelugu,style=MaterialTheme.typography.titleLarge)
        Text(t.timingsReferenceTelugu)
        Action("మ్యాప్‌లో దారి"){c.openPage("https://www.google.com/maps/dir/?api=1&destination=${t.latitude},${t.longitude}")}
        Text("సమీప ఆలయాలు • సరళరేఖ దూరం")
        places.filter { it.id!=t.id }.map { other ->
            val a=FloatArray(1)
            Location.distanceBetween(t.latitude,t.longitude,other.latitude,other.longitude,a)
            other to (a[0]/1000).roundToInt()
        }.sortedBy { it.second }.take(4).forEach { (other,km)-> Action("${other.nameTelugu} • $km కి.మీ."){target=other} }
    }
}

@Composable internal fun Relatives() {
    val family=mapOf("దశరథుడు" to listOf("కౌసల్య","కైకేయి","సుమిత్ర"),"కౌసల్య" to listOf("రాముడు"),"కైకేయి" to listOf("భరతుడు"),"సుమిత్ర" to listOf("లక్ష్మణుడు","శత్రుఘ్నుడు"),"రాముడు" to listOf("సీత"),"సీత" to listOf("లవుడు","కుశుడు"))
    var person by remember { mutableStateOf("దశరథుడు") }
    family.filterValues { person in it }.keys.forEach { parent ->
        Action("↑ "+when(parent){"దశరథుడు","రాముడు"->"భర్త";else->"తల్లి"}+" • $parent"){person=parent}
    }
    Text(person,style=MaterialTheme.typography.headlineMedium)
    family[person]?.let { kids ->
        Text(if(person=="దశరథుడు" || person=="రాముడు") "భార్య" else "సంతానం")
        kids.forEach { s->Action("↓ $s"){person=s} }
    }
    Action("మొదటికి"){person="దశరథుడు"}
}
