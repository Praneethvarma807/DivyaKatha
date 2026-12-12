package com.example.ui.screens

import android.content.SharedPreferences
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.courtyardStories
import com.example.model.Story

private val wine = Color(0xFF571D2B)
private val gold = Color(0xFFFFDC92)
private val tile = RoundedCornerShape(18.dp)

@Composable
internal fun CourtyardBar(page:Int, member:String, back:()->Unit, family:()->Unit, resize:()->Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal=6.dp, vertical=6.dp),
        verticalAlignment=Alignment.CenterVertically) {
        IconButton(onClick=back) { Icon(Icons.AutoMirrored.Filled.ArrowBack,"వెనక్కి") }
        Column(Modifier.weight(1f)) {
            Text(pages.getOrNull(page) ?: "భక్తి ఆవరణం",style=MaterialTheme.typography.titleLarge,
                fontWeight=FontWeight.Bold)
            if(page<0) Text(if(member=="నేను") "నా సాధన" else member,
                style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant,
                maxLines=1,overflow=TextOverflow.Ellipsis)
        }
        IconToggleButton(checked=largeControls.value,onCheckedChange={ resize() }) {
            Icon(Icons.Default.FormatSize,"పెద్ద అక్షరాలు")
        }
        if(page!=11) IconButton(onClick=family) {
            Icon(Icons.Default.People,"కుటుంబ సభ్యులు",tint=colors.primary)
        }
    }
    HorizontalDivider(color=colors.outlineVariant.copy(alpha=.6f))
}

@Composable
internal fun CourtyardMenu(prefs:SharedPreferences, open:(Int)->Unit, voice:()->Unit) {
    val colors = MaterialTheme.colorScheme
    val day = today()
    val done = (0..2).count { prefs.getBoolean("routine_${day}_$it",false) }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(wine)
        .clickable(role=Role.Button) { open(0) }) {
        Image(painterResource(R.drawable.img_auth_lotus_diya_1795263709239),null,
            Modifier.matchParentSize(),contentScale=ContentScale.Crop,alignment=Alignment.CenterEnd)
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(
            Color(0xFF39111D),Color(0xEC521728),Color(0x49331B15)))))
        Column(Modifier.fillMaxWidth(.76f).padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("నేటి సాధన",style=MaterialTheme.typography.headlineSmall,color=Color.White,fontWeight=FontWeight.Bold)
            Text(if(done==3) "ఈరోజు సాధన పూర్తయింది" else "మూడు సాధనల్లో $done పూర్తి",color=gold)
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                repeat(3) { index ->
                    Box(Modifier.weight(1f).height(5.dp).background(
                        if(index<done) gold else Color.White.copy(alpha=.28f),CircleShape))
                }
            }
            Text(if(done==0) "ప్రారంభించండి  ›" else if(done==3) "చూడండి  ›" else "కొనసాగించండి  ›",
                color=wine,style=MaterialTheme.typography.labelLarge,fontWeight=FontWeight.Bold,
                modifier=Modifier.background(gold,CircleShape).padding(horizontal=16.dp,vertical=10.dp))
        }
    }
    Surface(onClick=voice,shape=tile,color=colors.secondaryContainer,modifier=Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.Mic,null)
            Column(Modifier.weight(1f)) {
                Text("మాట్లాడండి",fontWeight=FontWeight.Bold)
                Text("“హనుమాన్ చాలీసా వినిపించు”",style=MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.GraphicEq,null)
        }
    }
    val icons = listOf(Icons.Default.WbSunny, Icons.Default.LocalFireDepartment, Icons.Default.RecordVoiceOver,
        Icons.Default.AutoStories, Icons.Default.SelfImprovement, Icons.Default.CalendarMonth, Icons.Default.Place,
        Icons.Default.AccountBalance, Icons.Default.AccountTree, Icons.Default.Movie, Icons.Default.PhotoLibrary, Icons.Default.People)
    val hints = listOf("", "దీపం, పూలు, గంట","విని పలకండి","${courtyardStories.size} తెలుగు కథలు",
        "21 లేదా 41 రోజులు","పూజా సామగ్రి","ఆలయాల దారి","ఆలయ లింకులు","బంధుత్వాలు",
        "శ్లోక వీడియోలు","వీడియో తయారీ","సభ్యుల ఎంపిక")
    val groups = listOf("పూజ & సాధన" to listOf(1,2,4,5), "కథలు & దర్శనం" to listOf(3,8,6,7),
        "వీడియోలు" to listOf(9,10))
    val single = LocalDensity.current.fontScale > 1.15f
    groups.forEachIndexed { group, (name, ids) ->
        val accent = listOf(Color(0xFFFFE4BC),Color(0xFFE2DAFF),Color(0xFFC6EDE3))[group]
        val ink = listOf(Color(0xFF843C0A),Color(0xFF4B347B),Color(0xFF135948))[group]
        Text(name,Modifier.padding(top=8.dp),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = when { single || maxWidth<310.dp -> 1; maxWidth>=680.dp -> 4; else -> 2 }
            Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                ids.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        row.forEach { id ->
                            Surface(onClick={open(id)},modifier=Modifier.weight(1f).fillMaxHeight(),
                                shape=tile,color=colors.surfaceVariant.copy(alpha=.38f),
                                border=BorderStroke(1.dp,colors.outlineVariant.copy(alpha=.55f))) {
                                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Icon(icons[id],null,Modifier.background(accent,CircleShape).padding(9.dp).size(22.dp),tint=ink)
                                    Text(pages[id],style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold,color=colors.onSurface)
                                    Text(hints[id],style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    Action("కుటుంబ సభ్యులు మార్చండి") { open(11) }
}

@Composable
internal fun StoryPanel(story:Story, read:()->Unit, listen:()->Unit) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember(story.id) { mutableStateOf(false) }
    OutlinedCard(shape=tile,modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Image(painterResource(story.imageRes),null,Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)),contentScale=ContentScale.Crop)
                Text(story.titleTelugu,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
            }
            Text(story.introTelugu,Modifier.clickable { expanded=!expanded },color=colors.onSurfaceVariant,
                maxLines=if(expanded) Int.MAX_VALUE else 2,overflow=TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Button(onClick=read,modifier=Modifier.weight(1f),contentPadding=PaddingValues(10.dp)) { Text("చదవండి") }
                FilledTonalButton(onClick=listen,modifier=Modifier.weight(1f),contentPadding=PaddingValues(10.dp)) { Text("వినండి") }
            }
        }
    }
}
