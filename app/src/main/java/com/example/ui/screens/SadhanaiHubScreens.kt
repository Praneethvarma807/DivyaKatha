package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BhakthiSadhanaiCatalog
import com.example.data.SadhanaiActivityItem
import com.example.data.SadhanaiCategory
import com.example.data.SadhanaiPracticeType
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel
import kotlinx.coroutines.delay

/**
 * Dedicated Sadhanai — See All screen displaying ALL Sadhanai practices:
 * Japamala, Sacred Mantras, Daily Pooja, Bhakti Sevalu, Guided Meditation/Dhyana,
 * Daily Slokas/Stotras, Prayer Journal, Vratham Tracker, Panchangam, and Quizzes.
 */
@Composable
fun SadhanaiAllScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    val allActivities = remember(viewModel) { viewModel.allSadhanaiActivities }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SadhanaiCategory.ALL) }

    val filtered = remember(allActivities, selectedCategory, searchQuery) {
        BhakthiSadhanaiCatalog.filterSadhanaiActivities(allActivities, selectedCategory, searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("sadhanai_all_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = if (isTelugu) "సాధన — అన్నీ" else "Sadhanai — All Practices",
            subtitleTelugu = if (isTelugu) "${filtered.size} / ${allActivities.size} ఆధ్యాత్మిక సాధనలు"
            else "${filtered.size} of ${allActivities.size} spiritual practices",
            onBack = onBack
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(if (isTelugu) "జపమాల, మంత్రాలు, ధ్యానం, స్తోత్రాలు, పూజ వెతకండి..." else "Search japamala, mantras, meditation, pooja...")
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DeepMaroon) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("sadhanai_all_search")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(SadhanaiCategory.entries) { cat ->
                val count = if (cat == SadhanaiCategory.ALL) allActivities.size else allActivities.count { it.category == cat }
                val label = if (isTelugu) cat.labelTelugu else cat.labelEnglish
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text("$label ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    ),
                    modifier = Modifier.testTag("sadhanai_cat_${cat.key}")
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(44.dp))
                        Text(
                            text = if (isTelugu) "సాధన అంశాలు కనుగొనబడలేదు" else "No matching Sadhanai practices found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = { searchQuery = ""; selectedCategory = SadhanaiCategory.ALL }) {
                            Text(if (isTelugu) "అన్నీ చూపించు" else "Reset Filters")
                        }
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> GridCells.Fixed(4)
                    maxWidth >= 600.dp -> GridCells.Fixed(3)
                    else -> GridCells.Fixed(2)
                }
                LazyVerticalGrid(
                    columns = columns,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { activity ->
                        SadhanaiGridCard(
                            activity = activity,
                            isTelugu = isTelugu,
                            onClick = { viewModel.navigateTo(AppRoute.SadhanaiDetail(activity.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SadhanaiGridCard(
    activity: SadhanaiActivityItem,
    isTelugu: Boolean,
    onClick: () -> Unit
) {
    TempleCard(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sadhanai_item_${activity.id}")
    ) {
        Box {
            Image(
                painter = painterResource(activity.imageRes),
                contentDescription = activity.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TempleMaroonDark.copy(alpha = 0.86f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Text(
                    text = activity.durationLabelTelugu,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightGold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = if (isTelugu) activity.titleTelugu else activity.titleEnglish,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.subtitleTelugu,
                style = MaterialTheme.typography.labelSmall,
                color = SaffronOrange,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.descriptionTelugu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive Sadhanai Practice Detail & Execution Screen.
 * Supports live guided Meditation/Dhyana countdown timer, instant Mantra Chanting + counter + audio,
 * Sacred Stotra recitation, and direct launch into Japamala, Daily Pooja, Bhakti Sevalu, and Trackers.
 */
@Composable
fun SadhanaiDetailScreen(
    viewModel: DivyaKathaluViewModel,
    activityId: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    val activity = remember(activityId) { viewModel.getSadhanaiActivityById(activityId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("sadhanai_detail_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = activity?.let { if (isTelugu) it.titleTelugu else it.titleEnglish }
                ?: if (isTelugu) "సాధన వివరాలు" else "Sadhanai Practice",
            subtitleTelugu = activity?.durationLabelTelugu,
            onBack = onBack
        )

        if (activity == null) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                TempleCard {
                    Text(if (isTelugu) "ఈ సాధన అంశం కనుగొనబడలేదు." else "Sadhanai practice not found.")
                }
            }
            return
        }

        var selectedMinutes by remember(activity.id) { mutableIntStateOf(activity.defaultMinutes) }
        var remainingSeconds by remember(activity.id, selectedMinutes) { mutableIntStateOf(selectedMinutes * 60) }
        var isTimerRunning by remember(activity.id) { mutableStateOf(false) }
        var chantCount by remember(activity.id) { mutableIntStateOf(0) }

        LaunchedEffect(isTimerRunning, remainingSeconds) {
            if (isTimerRunning && remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds -= 1
            } else if (isTimerRunning && remainingSeconds == 0) {
                isTimerRunning = false
                viewModel.storyNarrationService.speakSingleMantra("ఓం శాంతిః శాంతిః శాంతిః")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, BrightGold.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.height(190.dp)) {
                    Image(
                        painter = painterResource(activity.imageRes),
                        contentDescription = activity.titleTelugu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, TempleMaroonDark.copy(alpha = 0.9f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isTelugu) activity.category.labelTelugu else activity.category.labelEnglish,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold
                        )
                        Text(
                            text = activity.titleTelugu,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SoftIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activity.subtitleTelugu,
                            style = MaterialTheme.typography.bodySmall,
                            color = BrightGold.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Interactive Guided Meditation Timer for Dhyana practices
            if (activity.practiceType == SadhanaiPracticeType.MEDITATION_TIMER) {
                val totalSecs = (selectedMinutes * 60).coerceAtLeast(1)
                val progress = 1f - (remainingSeconds.toFloat() / totalSecs.toFloat())
                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                val breathCue = when ((remainingSeconds % 10)) {
                    in 6..9 -> if (isTelugu) "నెమ్మదిగా శ్వాస తీసుకోండి (Inhale)" else "Breathe In Slowly"
                    in 4..5 -> if (isTelugu) "ప్రశాంతంగా ఆపండి (Hold)" else "Hold Gently"
                    else -> if (isTelugu) "ఓం స్మరిస్తూ శ్వాస విడవండి (Exhale)" else "Exhale with Om"
                }

                TempleCard(modifier = Modifier.fillMaxWidth().testTag("sadhanai_meditation_timer_card")) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 5, 10, 15).forEach { m ->
                                FilterChip(
                                    selected = selectedMinutes == m,
                                    onClick = {
                                        isTimerRunning = false
                                        selectedMinutes = m
                                        remainingSeconds = m * 60
                                    },
                                    label = { Text("${m}m") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepMaroon,
                                        selectedLabelColor = BrightGold
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = DeepMaroon,
                            border = BorderStroke(3.dp, BrightGold),
                            modifier = Modifier.size(136.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "%02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = if (isTimerRunning) breathCue else if (isTelugu) "ధ్యానం ప్రారంభించడానికి క్రింద నొక్కండి" else "Tap Start to begin guided Dhyana",
                            style = MaterialTheme.typography.titleSmall,
                            color = SaffronOrange,
                            textAlign = TextAlign.Center
                        )

                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            color = SaffronOrange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (!isTimerRunning && remainingSeconds == 0) {
                                        remainingSeconds = selectedMinutes * 60
                                    }
                                    isTimerRunning = !isTimerRunning
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                modifier = Modifier.testTag("meditation_start_pause_button")
                            ) {
                                Icon(if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (isTimerRunning) if (isTelugu) "నిలిపివేయి" else "Pause" else if (isTelugu) "ప్రారంభించు" else "Start")
                            }
                            OutlinedButton(
                                onClick = {
                                    isTimerRunning = false
                                    remainingSeconds = selectedMinutes * 60
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (isTelugu) "రీసెట్" else "Reset")
                            }
                        }
                    }
                }
            }

            // Interactive Mantra Counter & Chant Audio for Mantra/Stotra practices
            if (activity.chantOrSlokaLines.isNotEmpty()) {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTelugu) "మంత్రం / స్తోత్ర పఠనం" else "Sacred Chant / Stotram",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { viewModel.playSadhanaiChant(activity) },
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronOrange, contentColor = SoftIvory),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("sadhanai_play_audio_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isTelugu) "వినండి" else "Listen")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    activity.chantOrSlokaLines.forEach { line ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (activity.practiceType == SadhanaiPracticeType.MANTRA_CHANT) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isTelugu) "ప్రస్తుత జప సంఖ్య: $chantCount" else "Current Chant Count: $chantCount",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepMaroon,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = {
                                    chantCount += 1
                                    viewModel.storyNarrationService.speakSingleMantra(activity.chantOrSlokaLines.first())
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                modifier = Modifier.testTag("sadhanai_quick_chant_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (isTelugu) "జపించు (+1)" else "Chant (+1)")
                            }
                        }
                    }
                }
            }

            // Steps & Benefits
            TempleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isTelugu) "సాధన వివరాలు" else "Practice Overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepMaroon,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(activity.descriptionTelugu, style = MaterialTheme.typography.bodyMedium)

                if (activity.stepsTelugu.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (isTelugu) "ఆచరణ విధానం" else "How to Practice",
                        style = MaterialTheme.typography.titleSmall,
                        color = SaffronOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    activity.stepsTelugu.forEachIndexed { index, step ->
                        Text(
                            text = "${index + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }

                if (activity.benefitTelugu.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (isTelugu) "ఆధ్యాత్మిక ఫలితం" else "Spiritual Benefit",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(activity.benefitTelugu, style = MaterialTheme.typography.bodySmall)
                }
            }

            // Direct Launch into Dedicated Tool Screen (Japamala, Daily Pooja, Seva Detail, Journal, Vratham, etc.)
            activity.launchRoute?.let { route ->
                Button(
                    onClick = {
                        activity.mantraIndex?.let { idx -> viewModel.selectMantra(idx) }
                        viewModel.navigateTo(route)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sadhanai_launch_activity_button")
                ) {
                    Icon(Icons.Default.SelfImprovement, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isTelugu) "సాధన ప్రారంభించండి" else "Start Full Practice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
