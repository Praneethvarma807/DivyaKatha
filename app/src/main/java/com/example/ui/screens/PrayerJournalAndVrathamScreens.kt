package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PrayerJournalEntryEntity
import com.example.data.local.VrathamRecordEntity
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val prayerMoodTags = listOf("భక్తి", "కృతజ్ఞత", "శాంతి", "సంకల్పం", "ప్రార్థన")

@Composable
fun PrayerJournalScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val entries by viewModel.prayerJournalEntries.collectAsStateWithLifecycle()
    val devotional = LocalDevotionalColors.current

    var searchQuery by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<PrayerJournalEntryEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<PrayerJournalEntryEntity?>(null) }

    val filteredEntries = remember(entries, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) {
            entries
        } else {
            entries.filter { e ->
                e.title.lowercase(Locale.ROOT).contains(q) ||
                    e.body.lowercase(Locale.ROOT).contains(q) ||
                    e.moodTag.lowercase(Locale.ROOT).contains(q)
            }
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_journal_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEntry = null
                    showEditorDialog = true
                },
                containerColor = DeepMaroon,
                contentColor = BrightGold,
                modifier = Modifier.testTag("prayer_journal_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "కొత్త ప్రార్థన నోట్")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            DevotionalTopBar(
                titleTelugu = "ప్రార్థన డైరీ",
                subtitleTelugu = "మీ భక్తి ఆలోచనలు, కృతజ్ఞతలు & సంకల్పాలు",
                onBack = onBack
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ప్రార్థన నోట్స్ వెతకండి...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "క్లియర్")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("prayer_journal_search_input")
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredEntries.isEmpty()) {
                    item {
                        TempleCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (entries.isEmpty()) "ఇంకా ప్రార్థన నోట్స్ లేవు" else "సరిపోయే నోట్స్ లభించలేదు",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "మీ దైనందిన ప్రార్థన, కృతజ్ఞత లేదా ఆధ్యాత్మిక అనుభవాన్ని నమోదు చేయడానికి '+' బటన్‌ను నొక్కండి.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        editingEntry = null
                                        showEditorDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("కొత్త నోట్ రాయండి")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredEntries, key = { it.id }) { entry ->
                        TempleCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = devotional.cardHighlight,
                                    border = BorderStroke(1.dp, devotional.goldBorder)
                                ) {
                                    Text(
                                        text = entry.moodTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TempleMaroonDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingEntry = entry
                                            showEditorDialog = true
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "సవరించు", tint = DeepMaroon)
                                    }
                                    IconButton(
                                        onClick = { entryToDelete = entry },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "తొలగించు", tint = SaffronOrange)
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (entry.body.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(entry.body, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = dateFormatter.format(Date(entry.updatedAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        PrayerJournalEditorDialog(
            initialEntry = editingEntry,
            onDismiss = { showEditorDialog = false },
            onSave = { title, body, mood ->
                viewModel.savePrayerJournalEntry(
                    id = editingEntry?.id ?: 0L,
                    title = title,
                    body = body,
                    moodTag = mood,
                    existingCreatedAt = editingEntry?.createdAt
                )
                showEditorDialog = false
            }
        )
    }

    entryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text("ప్రార్థన నోట్ తొలగించాలా?") },
            text = { Text("“${target.title}” నోట్ శాశ్వతంగా తొలగించబడుతుంది.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePrayerJournalEntry(target.id)
                        entryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("తొలగించు")
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text("రద్దు")
                }
            }
        )
    }
}

@Composable
private fun PrayerJournalEditorDialog(
    initialEntry: PrayerJournalEntryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember(initialEntry) { mutableStateOf(initialEntry?.title.orEmpty()) }
    var body by remember(initialEntry) { mutableStateOf(initialEntry?.body.orEmpty()) }
    var moodTag by remember(initialEntry) { mutableStateOf(initialEntry?.moodTag ?: prayerMoodTags.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialEntry == null) "కొత్త ప్రార్థన నోట్" else "ప్రార్థన నోట్ సవరించండి") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("శీర్షిక") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("ప్రార్థన / కృతజ్ఞత వివరాలు") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(prayerMoodTags) { tag ->
                        FilterChip(
                            selected = moodTag == tag,
                            onClick = { moodTag = tag },
                            label = { Text(tag) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = BrightGold
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, body, moodTag) },
                enabled = title.isNotBlank() || body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
            ) {
                Text("సేవ్ చేయి")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("రద్దు")
            }
        }
    )
}

private data class VrathamTemplate(
    val nameTelugu: String,
    val scheduleLabel: String,
    val pujaSteps: String
)

private val traditionalVrathamTemplates = listOf(
    VrathamTemplate(
        nameTelugu = "శ్రీ సత్యనారాయణ స్వామి వ్రతం",
        scheduleLabel = "ప్రతి పౌర్ణమి / శుభ దినం",
        pujaSteps = "1. ఆచమనం & గణపతి ప్రార్థన\n2. కలశ స్థాపన & అష్టోత్తర శతనామ పూజ\n3. సత్యనారాయణ వ్రత కథా శ్రవణం (5 అధ్యాయాలు)\n4. రవ్వ ప్రసాద నివేదన & మంగళ హారతి"
    ),
    VrathamTemplate(
        nameTelugu = "శ్రీ వరలక్ష్మీ వ్రతం",
        scheduleLabel = "శ్రావణ శుక్రవారం",
        pujaSteps = "1. పసుపు గణపతి పూజ & కలశ అలంకరణ\n2. తోర గ్రంథి పూజ & అష్టలక్ష్మీ స్తోత్ర పారాయణం\n3. నైవేద్య సమర్పణ & ముత్తైదువులకు వాయనం\n4. మంగళ హారతి"
    ),
    VrathamTemplate(
        nameTelugu = "ఏకాదశి ఉపవాస వ్రతం",
        scheduleLabel = "ప్రతి శుక్ల & కృష్ణ ఏకాదశి",
        pujaSteps = "1. ప్రాతఃకాల స్నానం & శ్రీమన్నారాయణ ధ్యానం\n2. విష్ణు సహస్రనామ పారాయణం\n3. తులసి పూజ & సాత్విక ఉపవాసం\n4. ద్వాదశి పారణ"
    ),
    VrathamTemplate(
        nameTelugu = "సంకష్టహర చతుర్థి వ్రతం",
        scheduleLabel = "ప్రతి కృష్ణ పక్ష చతుర్థి",
        pujaSteps = "1. శ్రీ మహాగణపతి ధ్యానం & సంకటనాశన గణేశ స్తోత్రం\n2. దూర్వాంకుర పూజ & ఉండ్రాళ్ళ నైవేద్యం\n3. చంద్రోదయ దర్శనం & హారతి"
    )
)

@Composable
fun VrathamTrackerScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val vrathams by viewModel.vrathams.collectAsStateWithLifecycle()
    val devotional = LocalDevotionalColors.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var vrathamToDelete by remember { mutableStateOf<VrathamRecordEntity?>(null) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("vratham_tracker_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = DeepMaroon,
                contentColor = BrightGold,
                modifier = Modifier.testTag("vratham_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "కొత్త వ్రతం చేర్చండి")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            DevotionalTopBar(
                titleTelugu = "వ్రతాల ట్రాకర్",
                subtitleTelugu = "వ్రత నియమాలు, పూజా విధానం & పూర్తి చరిత్ర",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick-add traditional Telugu Vratham templates
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ప్రముఖ తెలుగు వ్రతాలు (త్వరగా చేర్చండి)",
                            style = MaterialTheme.typography.titleSmall,
                            color = SaffronOrange
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(traditionalVrathamTemplates) { template ->
                                AssistChip(
                                    onClick = {
                                        viewModel.addOrUpdateVratham(
                                            VrathamRecordEntity(
                                                nameTelugu = template.nameTelugu,
                                                scheduleDateLabel = template.scheduleLabel,
                                                pujaStepsText = template.pujaSteps
                                            )
                                        )
                                    },
                                    label = { Text(template.nameTelugu, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                )
                            }
                        }
                    }
                }

                // Summary bar
                item {
                    val totalCompleted = vrathams.sumOf { it.completedCount }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = devotional.cardHighlight,
                        border = BorderStroke(1.dp, devotional.goldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.EventAvailable, contentDescription = null, tint = DeepMaroon)
                                Text("మొత్తం వ్రతాలు: ${vrathams.size}", style = MaterialTheme.typography.titleSmall, color = TempleMaroonDark)
                            }
                            Text("పూర్తి చేసిన సార్లు: $totalCompleted", style = MaterialTheme.typography.labelLarge, color = SaffronOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (vrathams.isEmpty()) {
                    item {
                        TempleCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("మీ వ్రతాల జాబితా ఖాళీగా ఉంది", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "పైనున్న ప్రముఖ వ్రతాలలో ఒకదాన్ని ఎంచుకోండి లేదా '+' నొక్కి మీ స్వంత వ్రతాన్ని జోడించండి.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(vrathams, key = { it.id }) { record ->
                        val isExpanded = expandedId == record.id
                        TempleCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(record.nameTelugu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(record.scheduleDateLabel, style = MaterialTheme.typography.labelMedium, color = SaffronOrange)
                                    if (record.completedCount > 0) {
                                        Text(
                                            text = "పూర్తి: ${record.completedCount} సార్లు" +
                                                if (record.lastCompletedDateKey.isNotBlank()) " • చివరిది: ${record.lastCompletedDateKey}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { vrathamToDelete = record },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "తొలగించు", tint = SaffronOrange)
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("రిమైండర్", style = MaterialTheme.typography.bodySmall)
                                Switch(
                                    checked = record.reminderEnabled,
                                    onCheckedChange = { viewModel.toggleVrathamReminder(record, it) }
                                )
                            }

                            if (record.pujaStepsText.isNotBlank()) {
                                TextButton(
                                    onClick = { expandedId = if (isExpanded) null else record.id },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(if (isExpanded) "పూజా విధానం దాచు" else "పూజా విధానం చూడండి")
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null
                                    )
                                }
                                if (isExpanded) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = record.pujaStepsText,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.markVrathamCompleted(record) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("పూర్తయింది (+1)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("") }
        var steps by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("కొత్త వ్రతం చేర్చండి") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("వ్రతం పేరు") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schedule,
                        onValueChange = { schedule = it },
                        label = { Text("తేదీ / తిథి / వారం") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = steps,
                        onValueChange = { steps = it },
                        label = { Text("పూజా విధానం / నియమాలు") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addOrUpdateVratham(
                            VrathamRecordEntity(
                                nameTelugu = name.trim(),
                                scheduleDateLabel = schedule.trim().ifEmpty { "అనుకూల శుభ దినం" },
                                pujaStepsText = steps.trim()
                            )
                        )
                        showCreateDialog = false
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("చేర్చు")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCreateDialog = false }) {
                    Text("రద్దు")
                }
            }
        )
    }

    vrathamToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { vrathamToDelete = null },
            title = { Text("వ్రతం తొలగించాలా?") },
            text = { Text("“${target.nameTelugu}” రికార్డ్ తొలగించబడుతుంది.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteVratham(target.id)
                        vrathamToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("తొలగించు")
                }
            },
            dismissButton = {
                TextButton(onClick = { vrathamToDelete = null }) {
                    Text("రద్దు")
                }
            }
        )
    }
}
