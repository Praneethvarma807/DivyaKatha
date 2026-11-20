package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.BackHandler
import com.example.service.LocalAppStrings
import com.example.service.TeluguPanchangamEngine
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun PanchangamScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val devotional = LocalDevotionalColors.current
    val strings = LocalAppStrings.current
    val panchangam by viewModel.panchangam.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var expandedFestivalId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("panchangam_screen")
    ) {
        if (onBack != null) {
            DevotionalTopBar(
                titleTelugu = "${strings.panchangamLabel} & ${strings.festivalCalendarLabel}",
                subtitleTelugu = "తిథి • నక్షత్రం • యోగం • కరణం • రాహుకాలం",
                onBack = onBack
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column {
                    Text("తెలుగు పంచాంగం & పండుగలు", style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                    Text("తిథి • నక్షత్రం • యోగం • కరణం • రాహుకాలం", style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = DeepMaroon
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("దిన పంచాంగం") },
                modifier = Modifier.testTag("tab_daily_panchangam")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("తెలుగు పండుగలు (${viewModel.repository.festivals.size})") },
                modifier = Modifier.testTag("tab_festival_calendar")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 115.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // City Selector
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(18.dp))
                        Text("నగరం ఎంచుకోండి:", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TeluguPanchangamEngine.supportedCities, key = { it.id }) { city ->
                            FilterChip(
                                selected = city.id == selectedCity.id,
                                onClick = { viewModel.selectPanchangamCity(city) },
                                label = { Text(city.nameTelugu) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = BrightGold
                                )
                            )
                        }
                    }
                }

                // Date Navigation Hero Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DeepMaroon,
                        border = BorderStroke(1.5.dp, BrightGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { viewModel.shiftPanchangamDays(-1) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "మునుపటి రోజు", tint = BrightGold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text(panchangam.vaaramTelugu, style = MaterialTheme.typography.headlineSmall, color = BrightGold)
                                    Text(panchangam.englishDateFormatted, style = MaterialTheme.typography.labelMedium, color = SoftIvory)
                                    Text(panchangam.teluguDateFormatted, style = MaterialTheme.typography.bodySmall, color = SoftIvory.copy(alpha = 0.9f))
                                }
                                IconButton(
                                    onClick = { viewModel.shiftPanchangamDays(1) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "తదుపరి రోజు", tint = BrightGold)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ప్రాంతం: ${panchangam.city.nameTelugu}, ${panchangam.city.stateTelugu}", style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.8f))
                                TextButton(onClick = { viewModel.resetPanchangamToToday() }) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = BrightGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("ఈరోజు", color = BrightGold)
                                }
                            }
                        }
                    }
                }

                // Special Festival / Vratam Note if applicable
                panchangam.specialFestivalNote?.let { note ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = devotional.cardHighlight,
                            border = BorderStroke(1.dp, SaffronOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "విశేషం: $note",
                                style = MaterialTheme.typography.titleSmall,
                                color = TempleMaroonDark,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                // Sunrise & Sunset
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TempleCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.WbSunny, contentDescription = null, tint = SaffronOrange)
                                Column {
                                    Text("సూర్యోదయం", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(panchangam.sunriseTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        TempleCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.WbTwilight, contentDescription = null, tint = DeepMaroon)
                                Column {
                                    Text("సూర్యాస్తమయం", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(panchangam.sunsetTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 5 Limbs (Panchangam Core Details)
                item {
                    TempleCard {
                        Text("పంచాంగ వివరాలు", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(10.dp))
                        PanchangamRow("తెలుగు మాసం", panchangam.teluguMasam)
                        PanchangamRow("తిథి", panchangam.tithiTelugu)
                        PanchangamRow("నక్షత్రం", panchangam.nakshatramTelugu)
                        PanchangamRow("యోగం", panchangam.yogamTelugu)
                        PanchangamRow("కరణం", panchangam.karanamTelugu)
                    }
                }

                // Auspicious & Inauspicious Timings
                item {
                    TempleCard {
                        Text("శుభ & అశుభ కాలాలు", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(10.dp))
                        PanchangamRow("అభిజిత్ ముహూర్తం (శుభం)", panchangam.abhijitMuhurtam, highlightColor = Color(0xFF2E7D32))
                        PanchangamRow("రాహుకాలం", panchangam.rahukalam, highlightColor = Color(0xFFC62828))
                        PanchangamRow("యమగండం", panchangam.yamagandam, highlightColor = Color(0xFFD84315))
                        PanchangamRow("గుళిక కాలం", panchangam.gulikaKalam, highlightColor = SaffronOrange)
                    }
                }

                // Data Source & Timestamp Transparency Card
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Column {
                                Text("డేటా మూలం: ${panchangam.sourceAttribution}", style = MaterialTheme.typography.labelSmall)
                                Text("చివరి నవీకరణ: ${panchangam.lastUpdatedFormatted}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        } else {
            // Festival Calendar Tab
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 115.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.repository.festivals, key = { it.id }) { fest ->
                    val expanded = expandedFestivalId == fest.id
                    TempleCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { expandedFestivalId = if (expanded) null else fest.id }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = devotional.cardHighlight
                                ) {
                                    Text(
                                        text = fest.monthTagTelugu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TempleMaroonDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(fest.nameTelugu, style = MaterialTheme.typography.titleLarge)
                                Text(fest.dateLabelTelugu, style = MaterialTheme.typography.labelMedium, color = SaffronOrange)
                            }
                            Icon(
                                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "వివరాలు"
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(fest.significanceTelugu, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("పండుగ కథ:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(fest.storyTelugu, style = MaterialTheme.typography.bodyMedium)

                                Text("పూజా విధానం:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                fest.poojaInstructionsTelugu.forEachIndexed { idx, step ->
                                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                                }

                                Text("విశేష కీర్తనలు:", style = MaterialTheme.typography.titleSmall, color = SaffronOrange)
                                Text(fest.specialSongsTelugu.joinToString(" • "), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanchangamRow(
    label: String,
    value: String,
    highlightColor: Color? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = highlightColor ?: MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}
