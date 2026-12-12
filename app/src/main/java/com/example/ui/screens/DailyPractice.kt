package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.courtyardStories

@Composable
internal fun DailyPractice(uid: String, mantra: String, te: Boolean, date: Int, read: (String) -> Unit) {
    val context = LocalContext.current
    val member = context.getSharedPreferences("courtyard_$uid", 0).getString("active", "నేను")!!
    val prefs = remember(uid, member) {
        context.getSharedPreferences("member_${uid.length}_${uid}_$member", 0)
    }
    key(prefs, date) {
        val weeks = remember { courtyardStories.chunked(7) }
        var week by remember { mutableIntStateOf(prefs.getInt("storyWeek", 0).coerceIn(weeks.indices)) }
        val plan = weeks[week]
        var completed by remember { mutableStateOf(prefs.getStringSet("week", emptySet())!!.toSet()) }
        val finished = plan.count { it.id in completed }
        var expanded by rememberSaveable { mutableIntStateOf(0) }
        var goal by remember { mutableIntStateOf(prefs.getInt("target", 11)) }
        var count by remember {
            mutableIntStateOf(if (prefs.getInt("chantDate", 0) == date) prefs.getInt("chantCount", 0) else 0)
        }
        fun saveCount(value: Int) {
            count = value
            prefs.edit().putInt("chantDate", date).putInt("chantCount", value).apply()
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = expanded == 1, onClick = { expanded = if (expanded == 1) 0 else 1 },
                    modifier = Modifier.weight(1f),
                    label = { Text(if (te) "నేటి జపం  $count/$goal" else "Chant  $count/$goal") })
                FilterChip(selected = expanded == 2, onClick = { expanded = if (expanded == 2) 0 else 2 },
                    modifier = Modifier.weight(1f),
                    label = { Text(if (te) "కథలు  $finished/${plan.size}" else "Story week  $finished/${plan.size}") })
            }
            if (expanded == 1) {
                Text(mantra, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(11, 21, 108).forEach { n ->
                        FilterChip(selected = goal == n, enabled = n >= count, onClick = {
                            goal = n
                            prefs.edit().putInt("target", n).apply()
                        }, label = { Text("$n") })
                    }
                }
                LinearProgressIndicator(progress = { count.toFloat() / goal }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { saveCount(count + 1) }, enabled = count < goal) {
                        Text(if (count >= goal) { if (te) "లక్ష్యం పూర్తయింది" else "Goal reached" }
                            else if (te) "జపం +1" else "Chant +1")
                    }
                    TextButton(onClick = { saveCount(count - 1) }, enabled = count > 0) {
                        Text(if (te) "వెనక్కి" else "Undo")
                    }
                }
            }
            if (expanded == 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    weeks.indices.forEach { index ->
                        FilterChip(selected = week == index, onClick = {
                            week = index
                            prefs.edit().putInt("storyWeek", index).apply()
                        }, label = { Text(if (te) "వారం ${index + 1}" else "Week ${index + 1}") })
                    }
                }
                Text(if (te) "రోజుకో కథ • చదివాక గుర్తు పెట్టండి" else "One Telugu story a day • Mark each after reading")
                plan.forEachIndexed { index, story ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        TextButton(modifier = Modifier.weight(1f), onClick = { read(story.id) }) {
                            Text("${index+1}. ${story.titleTelugu}", modifier = Modifier.fillMaxWidth())
                        }
                        Checkbox(checked = story.id in completed, onCheckedChange = {
                            completed = if (it) completed + story.id else completed - story.id
                            prefs.edit().putStringSet("week", completed).apply()
                        })
                    }
                }
                if (finished == plan.size) Text(if (te) "ఏడు కథలూ పూర్తయ్యాయి!" else "All seven stories complete!")
            }
        }
    }
}
