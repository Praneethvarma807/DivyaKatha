package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.LocalAppStrings
import com.example.ui.components.AnimatedDiyaFlame
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JapamalaScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val japaState by viewModel.japamalaState.collectAsStateWithLifecycle()
    val sessions by viewModel.mantraSessions.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    val mantras = viewModel.repository.mantras
    val activeMantra = mantras[japaState.selectedMantraIndex]
    val usingCustomMantra = japaState.useCustomMantra && settings.customMantraText.isNotBlank()
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCustomMantraDialog by remember { mutableStateOf(false) }
    var pulseTrigger by remember { mutableStateOf(false) }
    val beadScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 1.07f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f),
        finishedListener = { pulseTrigger = false },
        label = "bead_pulse"
    )

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()) }
    val currentMonthPrefix = remember(todayKey) { todayKey.take(7) }
    val persistedTodayBeads = remember(sessions, todayKey) {
        sessions.filter { it.dateKey == todayKey }.sumOf { it.beadCount }
    }
    val monthlyBeads = remember(sessions, currentMonthPrefix) {
        sessions.filter { it.dateKey.startsWith(currentMonthPrefix) }.sumOf { it.beadCount } + japaState.currentBeadCount
    }
    val monthlyMalas = remember(sessions, currentMonthPrefix) {
        sessions.filter { it.dateKey.startsWith(currentMonthPrefix) }.sumOf { it.completedMalas }
    }
    val displayedTodayBeads = (persistedTodayBeads + japaState.currentBeadCount).coerceAtLeast(japaState.totalBeadsToday)

    fun triggerHaptic(strong: Boolean) {
        if (!settings.vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(if (strong) 180L else 28L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (strong) 180L else 28L)
            }
        } catch (_: Exception) {
        }
    }

    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("japamala_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = strings.japamalaLabel,
            subtitleTelugu = "108 పూసల డిజిటల్ జప సాధన",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { viewModel.toggleJapamalaAudio() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        if (japaState.chantAudioEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "మంత్ర ధ్వని",
                        tint = BrightGold
                    )
                }
                IconButton(
                    onClick = { viewModel.updateSettings { it.copy(vibrationEnabled = !it.vibrationEnabled) } },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Vibration,
                        contentDescription = "వైబ్రేషన్",
                        tint = if (settings.vibrationEnabled) BrightGold else SoftIvory.copy(alpha = 0.4f)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mantra Selector + Custom Mantra option
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(mantras) { idx, mantra ->
                        FilterChip(
                            selected = !usingCustomMantra && idx == japaState.selectedMantraIndex,
                            onClick = { viewModel.selectMantra(idx) },
                            label = { Text(mantra.nameTelugu) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = BrightGold
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = usingCustomMantra,
                            onClick = {
                                if (settings.customMantraText.isBlank()) {
                                    showCustomMantraDialog = true
                                } else {
                                    viewModel.selectCustomMantraMode(true)
                                }
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("స్వీయ మంత్రం") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronOrange,
                                selectedLabelColor = SoftIvory
                            ),
                            modifier = Modifier.testTag("japamala_custom_mantra_chip")
                        )
                    }
                }
            }

            // Active Mantra Text Card
            item {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (usingCustomMantra) "మీ స్వీయ మంత్రం" else activeMantra.deityTelugu,
                            style = MaterialTheme.typography.labelMedium,
                            color = SaffronOrange
                        )
                        TextButton(onClick = { showCustomMantraDialog = true }) {
                            Text(if (settings.customMantraText.isBlank()) "స్వీయ మంత్రం చేర్చు" else "మార్చు")
                        }
                    }
                    Text(
                        text = if (usingCustomMantra) settings.customMantraText else activeMantra.mantraTextTelugu,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (usingCustomMantra) "మీరు ఎంచుకున్న వ్యక్తిగత భక్తి మంత్రం (లోకల్ డివైస్‌లో భద్రపరచబడింది)." else activeMantra.benefitTelugu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive 108-Bead Circular Rosary
            item {
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .scale(beadScale)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            pulseTrigger = true
                            val completed = viewModel.incrementJapamalaBead()
                            triggerHaptic(completed)
                        }
                        .testTag("japamala_tap_bead_area"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension * 0.43f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val displayBeads = 36
                        val activeDisplayIndex = ((japaState.currentBeadCount / 108f) * displayBeads).toInt()

                        for (i in 0 until displayBeads) {
                            val angle = (2.0 * PI * i / displayBeads) - (PI / 2.0)
                            val bx = center.x + (radius * cos(angle)).toFloat()
                            val by = center.y + (radius * sin(angle)).toFloat()
                            val isFilled = i < activeDisplayIndex
                            val isMeru = i == 0
                            val beadRadius = if (isMeru) 10.dp.toPx() else if (i == activeDisplayIndex) 8.dp.toPx() else 5.5.dp.toPx()
                            val color = when {
                                isMeru -> BrightGold
                                isFilled -> SaffronOrange
                                i == activeDisplayIndex -> DeepMaroon
                                else -> TempleGold.copy(alpha = 0.35f)
                            }
                            drawCircle(color = color, radius = beadRadius, center = Offset(bx, by))
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = DeepMaroon,
                        border = BorderStroke(2.dp, BrightGold),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(164.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${japaState.currentBeadCount}",
                                style = MaterialTheme.typography.displayLarge,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text("/ 108 పూసలు", style = MaterialTheme.typography.labelMedium, color = SoftIvory)
                            Spacer(Modifier.height(4.dp))
                            Text("జపించడానికి తాకండి", style = MaterialTheme.typography.labelSmall, color = BrightGold.copy(alpha = 0.9f))
                        }
                    }
                }
            }

            // Daily Goal Progress, Target Selector & Increment/Decrement/Confirmed Reset Actions
            item {
                val dailyProgress = (displayedTodayBeads.toFloat() / settings.dailyMantraGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                val goalOptions = listOf(108, 216, 324, 1008)
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("నేటి లక్ష్యం: $displayedTodayBeads / ${settings.dailyMantraGoal}", style = MaterialTheme.typography.titleSmall)
                        Text("పూర్తయిన మాలలు: ${japaState.completedMalasToday}", style = MaterialTheme.typography.labelMedium, color = SaffronOrange)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { dailyProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = SaffronOrange
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("రోజువారీ జప లక్ష్యం:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(goalOptions) { goal ->
                            FilterChip(
                                selected = settings.dailyMantraGoal == goal,
                                onClick = { viewModel.updateDailyMantraGoal(goal) },
                                label = { Text("$goal") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = BrightGold
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.decrementJapamalaBead() },
                            enabled = japaState.currentBeadCount > 0,
                            modifier = Modifier.testTag("japamala_decrement_button")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "-1", modifier = Modifier.size(18.dp))
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("japamala_reset_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("రీసెట్")
                        }
                        Button(
                            onClick = {
                                pulseTrigger = true
                                val completed = viewModel.incrementJapamalaBead()
                                triggerHaptic(completed)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("japamala_count_button")
                        ) {
                            Text("+1 జపం")
                        }
                    }
                }
            }

            // Daily & Monthly Chanting Statistics
            item {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Text("రోజువారీ & నెలవారీ జప గణాంకాలు", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ఈ రోజు పూసలు", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$displayedTodayBeads", style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ఈ నెల పూసలు", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$monthlyBeads", style = MaterialTheme.typography.titleLarge, color = SaffronOrange, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("నెలవారీ మాలలు", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$monthlyMalas", style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Chanting History
            if (sessions.isNotEmpty()) {
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Text("జప చరిత్ర", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        sessions.take(6).forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${s.mantraNameTelugu} (${s.dateKey})", style = MaterialTheme.typography.bodySmall)
                                Text("${s.beadCount} పూసలు", style = MaterialTheme.typography.labelMedium, color = SaffronOrange)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("జపమాల రీసెట్ చేయాలా?") },
            text = { Text("ప్రస్తుత ${japaState.currentBeadCount} పూసల జపం చరిత్రలో సేవ్ చేయబడి, కౌంటర్ 0 కు రీసెట్ అవుతుంది.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.savePartialMantraSessionAndReset()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("సేవ్ & రీసెట్")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("రద్దు") }
            }
        )
    }

    if (showCustomMantraDialog) {
        var customDraft by remember(settings.customMantraText) { mutableStateOf(settings.customMantraText) }
        AlertDialog(
            onDismissRequest = { showCustomMantraDialog = false },
            title = { Text("మీ స్వీయ మంత్రం") },
            text = {
                OutlinedTextField(
                    value = customDraft,
                    onValueChange = { customDraft = it },
                    label = { Text("మంత్రం నమోదు చేయండి") },
                    placeholder = { Text("ఉదా: ఓం శ్రీ సాయి రామ్") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateCustomMantra(customDraft)
                        showCustomMantraDialog = false
                    },
                    enabled = customDraft.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("సేవ్ చేయి")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomMantraDialog = false }) { Text("రద్దు") }
            }
        )
    }
}

@Composable
fun DailyPoojaScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val deities = viewModel.repository.poojaDeities
    var selectedDeityIdx by remember { mutableIntStateOf(0) }
    var selectedTimeTab by remember { mutableIntStateOf(0) } // 0 = Morning, 1 = Evening, 2 = Aarti & Slokas
    val completedSteps = remember { mutableStateListOf<String>() }
    var isAartiLit by remember { mutableStateOf(true) }

    val activeDeity = deities[selectedDeityIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("daily_pooja_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "నిత్య పూజ & హారతి",
            subtitleTelugu = "సంపూర్ణ తెలుగు పూజా విధానం",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(deities) { idx, deity ->
                FilterChip(
                    selected = idx == selectedDeityIdx,
                    onClick = { selectedDeityIdx = idx },
                    label = { Text(deity.nameTelugu) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    )
                )
            }
        }

        TabRow(selectedTabIndex = selectedTimeTab, contentColor = DeepMaroon) {
            Tab(selected = selectedTimeTab == 0, onClick = { selectedTimeTab = 0 }, text = { Text("ఉదయ పూజ") })
            Tab(selected = selectedTimeTab == 1, onClick = { selectedTimeTab = 1 }, text = { Text("సాయంత్ర పూజ") })
            Tab(selected = selectedTimeTab == 2, onClick = { selectedTimeTab = 2 }, text = { Text("హారతి & శ్లోకాలు") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Deity Header Card
            item {
                TempleCard(contentPadding = PaddingValues(0.dp)) {
                    Image(
                        painter = painterResource(activeDeity.imageRes),
                        contentDescription = activeDeity.nameTelugu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    )
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(activeDeity.nameTelugu, style = MaterialTheme.typography.headlineSmall)
                        Text(activeDeity.mantraTelugu, style = MaterialTheme.typography.bodyMedium, color = SaffronOrange)
                        Button(
                            onClick = { viewModel.ttsEngine.speakSingleMantra(activeDeity.mantraTelugu) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("మంత్రం వినండి")
                        }
                    }
                }
            }

            if (selectedTimeTab == 0 || selectedTimeTab == 1) {
                val steps = if (selectedTimeTab == 0) activeDeity.morningSteps else activeDeity.eveningSteps
                items(steps, key = { "${activeDeity.id}_${selectedTimeTab}_${it.stepNumber}" }) { step ->
                    val stepKey = "${activeDeity.id}_${selectedTimeTab}_${step.stepNumber}"
                    val done = completedSteps.contains(stepKey)
                    TempleCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (done) completedSteps.remove(stepKey) else completedSteps.add(stepKey)
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) Color(0xFF2E7D32) else SaffronOrange
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("మెట్టు ${step.stepNumber}: ${step.titleTelugu}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { viewModel.ttsEngine.speakSingleMantra("${step.titleTelugu}. ${step.slokaTelugu}") },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "శ్లోకం వినండి", tint = DeepMaroon)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(step.slokaTelugu, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(step.instructionTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                // Virtual Aarti Thali & Daily Slokas
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("మంగళ కర్పూర హారతి", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            if (isAartiLit) {
                                AnimatedDiyaFlame(modifier = Modifier.size(110.dp))
                            } else {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(64.dp), tint = SaffronOrange)
                            }
                            activeDeity.aartiTelugu.forEach { line ->
                                Text(line, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { isAartiLit = !isAartiLit }) {
                                    Text(if (isAartiLit) "దీపం శాంతింపజేయి" else "దీపం వెలిగించు")
                                }
                                Button(
                                    onClick = {
                                        viewModel.ttsEngine.speakSingleMantra(activeDeity.aartiTelugu.joinToString(" "))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("హారతి పాడండి")
                                }
                            }
                        }
                    }
                }
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Text("నిత్య పఠనీయ శ్లోకాలు", style = MaterialTheme.typography.titleMedium, color = SaffronOrange)
                        Spacer(Modifier.height(8.dp))
                        activeDeity.dailySlokas.forEach { sloka ->
                            Text(sloka, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}
