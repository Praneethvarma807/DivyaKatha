package com.example.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppRoute
import com.example.model.WallpaperItem
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.DivineParticlesOverlay
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.KidsLotusPink
import com.example.ui.theme.KidsMarigold
import com.example.ui.theme.KidsPeacockTeal
import com.example.ui.theme.KidsSkyBlue
import com.example.ui.theme.KidsWarmBg
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel
import kotlin.math.roundToInt

@Composable
fun TempleExplorerScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var userLocation by remember { mutableStateOf<Location?>(null) }
    var locationNotice by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("అన్నీ") }
    val templeFilters = remember {
        listOf("అన్నీ", "ఆంధ్రప్రదేశ్", "తెలంగాణ", "శివాలయాలు", "వైష్ణవ ఆలయాలు", "శక్తి పీఠాలు")
    }

    fun fetchLastKnownLocation() {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            val best = providers.mapNotNull { p ->
                try { lm.getLastKnownLocation(p) } catch (_: SecurityException) { null }
            }.firstOrNull()
            if (best != null) {
                userLocation = best
                locationNotice = "మీ సమీప దూరం ఆధారంగా ఆలయాలు అమర్చబడ్డాయి."
            } else {
                locationNotice = "ప్రస్తుత లొకేషన్ అందుబాటులో లేదు. అన్ని ప్రముఖ పుణ్యక్షేత్రాలు క్రింద ఉన్నాయి."
            }
        } catch (_: Exception) {
            locationNotice = "లొకేషన్ సేవ అందుబాటులో లేదు."
        }
    }

    val locPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fetchLastKnownLocation()
        else locationNotice = "సమీప ఆలయాల దూరం లెక్కించడానికి లొకేషన్ అనుమతి అవసరం."
    }

    val temples = remember(userLocation, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        val base = viewModel.repository.temples.filter { t ->
            val combined = "${t.nameTelugu} ${t.deityTelugu} ${t.locationTelugu} ${t.addressTelugu} ${t.historyTelugu}".lowercase()
            val matchesQuery = q.isEmpty() || combined.contains(q)
            val matchesFilter = when (selectedFilter) {
                "ఆంధ్రప్రదేశ్" -> t.addressTelugu.contains("ఆంధ్రప్రదేశ్") || t.locationTelugu.contains("తిరుమల") || t.locationTelugu.contains("విజయవాడ") || t.locationTelugu.contains("శ్రీశైలం") || t.locationTelugu.contains("సింహాచలం") || t.locationTelugu.contains("అన్నవరం") || t.locationTelugu.contains("శ్రీకాళహస్తి")
                "తెలంగాణ" -> t.addressTelugu.contains("తెలంగాణ") || t.locationTelugu.contains("భద్రాచలం") || t.locationTelugu.contains("యాదాద్రి") || t.locationTelugu.contains("వేములవాడ") || t.locationTelugu.contains("బాసర") || t.locationTelugu.contains("కొండగట్టు")
                "శివాలయాలు" -> t.deityTelugu.contains("శివ") || t.deityTelugu.contains("మల్లికార్జున") || t.deityTelugu.contains("రాజరాజేశ్వర") || t.deityTelugu.contains("కాళహస్తీశ్వర")
                "వైష్ణవ ఆలయాలు" -> t.deityTelugu.contains("వేంకటేశ్వర") || t.deityTelugu.contains("రామ") || t.deityTelugu.contains("నరసింహ") || t.deityTelugu.contains("సత్యనారాయణ") || t.deityTelugu.contains("విష్ణు")
                "శక్తి పీఠాలు" -> t.deityTelugu.contains("దుర్గ") || t.deityTelugu.contains("సరస్వతి") || t.deityTelugu.contains("భ్రమరాంబ") || t.deityTelugu.contains("అమ్మవారు")
                else -> true
            }
            matchesQuery && matchesFilter
        }
        val loc = userLocation
        if (loc == null) base else base.sortedBy { t ->
            val results = FloatArray(1)
            Location.distanceBetween(loc.latitude, loc.longitude, t.latitude, t.longitude, results)
            results[0]
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("temple_explorer_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "పుణ్యక్షేత్ర దర్శిని",
            subtitleTelugu = "ఆంధ్రప్రదేశ్ & తెలంగాణ ప్రముఖ ఆలయాలు",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (granted) fetchLastKnownLocation()
                        else locPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "సమీప ఆలయాలు", tint = BrightGold)
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ఆలయం, దేవుడు లేదా ప్రాంతం వెతకండి...") },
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
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("temple_search_input")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(templeFilters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            locationNotice?.let { notice ->
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(notice, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            if (temples.isEmpty()) {
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Text("మీ శోధనకు సరిపోయే ఆలయాలు లభించలేదు.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            items(temples, key = { it.id }) { temple ->
                val distanceKm = userLocation?.let { loc ->
                    val res = FloatArray(1)
                    Location.distanceBetween(loc.latitude, loc.longitude, temple.latitude, temple.longitude, res)
                    (res[0] / 1000f).roundToInt()
                }
                TempleCard(
                    onClick = { viewModel.navigateTo(AppRoute.TempleDetail(temple.id)) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.testTag("temple_card_${temple.id}")
                ) {
                    Image(
                        painter = painterResource(temple.imageRes),
                        contentDescription = temple.nameTelugu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    )
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(temple.nameTelugu, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            if (distanceKm != null) {
                                Surface(shape = RoundedCornerShape(8.dp), color = DeepMaroon) {
                                    Text("$distanceKm కి.మీ", style = MaterialTheme.typography.labelSmall, color = BrightGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                        Text("మూలవిరాట్: ${temple.deityTelugu}", style = MaterialTheme.typography.labelLarge, color = SaffronOrange)
                        Text("చిరునామా: ${temple.addressTelugu}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(temple.historyTelugu, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text("ప్రధాన ఉత్సవాలు: ${temple.majorFestivalsTelugu.joinToString(" • ")}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("దర్శన వేళల సూచన: ${temple.timingsReferenceTelugu}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.navigateTo(AppRoute.TempleDetail(temple.id)) },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("వివరాలు చూడండి", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    val uri = Uri.parse("geo:${temple.latitude},${temple.longitude}?q=${Uri.encode(temple.nameTelugu)}")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                    try {
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "మ్యాప్ యాప్ అందుబాటులో లేదు.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("దిశలు", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KidsBhaktiModeScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    var showParentExitDialog by remember { mutableStateOf(false) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    // Parent-controlled back lock inside Kids Mode
    BackHandler { showParentExitDialog = true }

    val kidsStories = viewModel.repository.kidsStories

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KidsWarmBg)
            .testTag("kids_bhakti_mode_screen")
    ) {
        Surface(
            color = KidsPeacockTeal,
            contentColor = SoftIvory,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("బాలల భక్తి లోకం", style = MaterialTheme.typography.headlineMedium, color = SoftIvory, fontWeight = FontWeight.Bold)
                    Text("చిన్నారుల కోసం సరళమైన తెలుగు కథలు & ఆడియో", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFF59D))
                }
                OutlinedButton(
                    onClick = { showParentExitDialog = true },
                    border = BorderStroke(1.dp, SoftIvory),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory),
                    modifier = Modifier.testTag("kids_exit_button")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("బయటకు")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = KidsMarigold.copy(alpha = 0.2f),
                    border = BorderStroke(2.dp, KidsMarigold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("నమస్కారం చిన్నారులూ!", style = MaterialTheme.typography.titleLarge, color = TempleMaroonDark)
                        Text(
                            text = "బాలకృష్ణుడు, బాల హనుమంతుడు, వినాయకుడు మరియు శ్రీరాముని ఆనందకరమైన నీతి కథలను చదవండి, వినండి!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TempleMaroonDark
                        )
                    }
                }
            }

            itemsIndexed(kidsStories, key = { _, s -> s.id }) { idx, story ->
                val accent = listOf(KidsSkyBlue, KidsLotusPink, KidsPeacockTeal, KidsMarigold)[idx % 4]
                val firstEp = story.chapters.first().episodes.first()
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, accent.copy(alpha = 0.6f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = painterResource(story.imageRes),
                            contentDescription = story.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(135.dp)
                        )
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(story.titleTelugu, style = MaterialTheme.typography.titleLarge, color = accent)
                            Text(firstEp.titleTelugu, style = MaterialTheme.typography.titleSmall, color = TempleMaroonDark)
                            Text(firstEp.moralTelugu, style = MaterialTheme.typography.bodySmall, color = Color(0xFF4E342E))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.playStoryEpisode(story, firstEp) },
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("కథ వినండి")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) },
                                    border = BorderStroke(1.5.dp, accent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("చదవండి", color = accent)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { viewModel.navigateTo(AppRoute.Quizzes) },
                    colors = ButtonDefaults.buttonColors(containerColor = KidsLotusPink, contentColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("చిన్నారుల భక్తి క్విజ్ ఆడండి!")
                }
            }
        }
    }

    if (showParentExitDialog) {
        AlertDialog(
            onDismissRequest = { showParentExitDialog = false; pinError = false; enteredPin = "" },
            title = { Text("తల్లిదండ్రుల అనుమతి (Parent Gate)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("బాలల భక్తి మోడ్ నుండి బయటకు రావడానికి 4 అంకెల పిన్ నమోదు చేయండి. (డిఫాల్ట్ పిన్: ${settings.kidsParentPin})")
                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = { enteredPin = it.take(4); pinError = false },
                        label = { Text("పిన్ నమోదు చేయండి") },
                        singleLine = true,
                        isError = pinError
                    )
                    if (pinError) {
                        Text("తప్పు పిన్. దయచేసి ${settings.kidsParentPin} నమోదు చేయండి.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (enteredPin == settings.kidsParentPin) {
                            showParentExitDialog = false
                            onBack()
                        } else {
                            pinError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("నిర్ధారించు")
                }
            },
            dismissButton = {
                TextButton(onClick = { showParentExitDialog = false }) { Text("రద్దు") }
            }
        )
    }
}

@Composable
fun AnimatedStoryModeScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    var isFullScreen by remember { mutableStateOf(false) }
    BackHandler {
        if (isFullScreen) isFullScreen = false else onBack()
    }

    val stories = viewModel.repository.animatedStories
    var selectedStoryIdx by remember { mutableIntStateOf(0) }
    var currentSceneIdx by remember(selectedStoryIdx) { mutableIntStateOf(0) }

    val story = stories[selectedStoryIdx]
    val scene = story.scenes[currentSceneIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("animated_story_screen")
    ) {
        if (!isFullScreen) {
            DevotionalTopBar(
                titleTelugu = "దృశ్య కథా లోకం",
                subtitleTelugu = "యానిమేటెడ్ తెలుగు భక్తి కథలు",
                onBack = onBack
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(stories) { idx, st ->
                    FilterChip(
                        selected = idx == selectedStoryIdx,
                        onClick = { selectedStoryIdx = idx },
                        label = { Text(st.categoryTelugu) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = BrightGold
                        )
                    )
                }
            }
        }

        // Animated Stage Canvas & Scene
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(if (isFullScreen) 0.dp else 16.dp)
                .clip(RoundedCornerShape(if (isFullScreen) 0.dp else 26.dp))
        ) {
            Image(
                painter = painterResource(story.imageRes),
                contentDescription = story.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val tintBrush = when (scene.moodType) {
                "twilight" -> Brush.verticalGradient(listOf(Color(0x881A237E), Color(0xDD1A0D0B)))
                "sunrise" -> Brush.verticalGradient(listOf(Color(0x55E65100), Color(0xDD2C1208)))
                else -> Brush.verticalGradient(listOf(Color(0x66460D13), Color(0xE81C0808)))
            }
            Box(modifier = Modifier.fillMaxSize().background(tintBrush))
            DivineParticlesOverlay(modifier = Modifier.fillMaxSize())

            // Fullscreen button
            IconButton(
                onClick = { isFullScreen = !isFullScreen },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(10.dp)
                    .size(48.dp)
            ) {
                Icon(
                    if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = "పూర్తి స్క్రీన్",
                    tint = BrightGold
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = BrightGold.copy(alpha = 0.25f)) {
                    Text(
                        text = scene.accentSubtitleTelugu,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                AnimatedContent(targetState = scene, label = "scene_transition") { activeScene ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(activeScene.titleTelugu, style = MaterialTheme.typography.headlineSmall, color = SoftIvory)
                        Text(activeScene.narrationTelugu, style = MaterialTheme.typography.bodyLarge, color = SoftIvory.copy(alpha = 0.94f))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentSceneIdx > 0) currentSceneIdx-- },
                        enabled = currentSceneIdx > 0,
                        border = BorderStroke(1.dp, BrightGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "మునుపటి దృశ్యం")
                    }
                    Button(
                        onClick = { viewModel.ttsEngine.speakSingleMantra("${scene.titleTelugu}. ${scene.narrationTelugu}") },
                        colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("వినండి")
                    }
                    OutlinedButton(
                        onClick = { viewModel.ttsEngine.speakSingleMantra(scene.narrationTelugu) },
                        border = BorderStroke(1.dp, SoftIvory.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory)
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = "మళ్ళీ ప్లే చేయి")
                    }
                    OutlinedButton(
                        onClick = { if (currentSceneIdx < story.scenes.lastIndex) currentSceneIdx++ },
                        enabled = currentSceneIdx < story.scenes.lastIndex,
                        border = BorderStroke(1.dp, BrightGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "తదుపరి దృశ్యం")
                    }
                }
            }
        }
    }
}

@Composable
fun WallpapersScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    var previewWallpaper by remember { mutableStateOf<WallpaperItem?>(null) }
    BackHandler {
        if (previewWallpaper != null) previewWallpaper = null else onBack()
    }

    val context = LocalContext.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val categories = remember { listOf("అన్నీ", "శ్రీరాముడు", "శ్రీకృష్ణుడు", "హనుమాన్", "పరమశివుడు", "వినాయకుడు", "దుర్గామాత", "వేంకటేశ్వర") }
    var selectedCat by remember { mutableStateOf("అన్నీ") }

    val list = remember(selectedCat) {
        if (selectedCat == "అన్నీ") viewModel.repository.wallpapers
        else viewModel.repository.wallpapers.filter { it.categoryTelugu == selectedCat }
    }

    fun saveWallpaperToGallery(item: WallpaperItem) {
        try {
            val bitmap = BitmapFactory.decodeResource(context.resources, item.imageRes)
            val filename = "DivyaKathalu_${item.id}_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DivyaKathalu")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                Toast.makeText(context, "వాల్‌పేపర్ గ్యాలరీలో సేవ్ చేయబడింది!", Toast.LENGTH_SHORT).show()
            }
        } catch (_: Exception) {
            Toast.makeText(context, "సేవ్ చేయడంలో లోపం జరిగింది.", Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize().testTag("wallpapers_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            DevotionalTopBar(
                titleTelugu = "భక్తి వాల్‌పేపర్లు",
                subtitleTelugu = "దివ్య ఆధ్యాత్మిక చిత్రాలు",
                onBack = onBack
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = BrightGold)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 105.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(list, key = { it.id }) { wp ->
                    val isFav = favorites.any { it.itemId == wp.id }
                    TempleCard(
                        onClick = { previewWallpaper = wp },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box {
                            Image(
                                painter = painterResource(wp.imageRes),
                                contentDescription = wp.titleTelugu,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )
                            if (wp.isDailyFeatured) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DeepMaroon,
                                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                ) {
                                    Text("నేటి విశేష వాల్‌పేపర్", style = MaterialTheme.typography.labelSmall, color = BrightGold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(wp.titleTelugu, style = MaterialTheme.typography.titleMedium)
                                Text(wp.blessingQuoteTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(
                                onClick = { viewModel.toggleFavorite(wp.id, "wallpaper", wp.titleTelugu, wp.categoryTelugu) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "ఇష్టమైనది", tint = SaffronOrange)
                            }
                            IconButton(
                                onClick = { saveWallpaperToGallery(wp) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "సేవ్ చేయి", tint = DeepMaroon)
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Preview Overlay
        previewWallpaper?.let { wp ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Image(
                    painter = painterResource(wp.imageRes),
                    contentDescription = wp.titleTelugu,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent, Color.Black.copy(alpha = 0.85f))))
                )
                IconButton(
                    onClick = { previewWallpaper = null },
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp).size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "మూసివేయి", tint = Color.White)
                }
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(wp.titleTelugu, style = MaterialTheme.typography.headlineSmall, color = BrightGold)
                    Text(wp.blessingQuoteTelugu, style = MaterialTheme.typography.bodyMedium, color = SoftIvory)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { saveWallpaperToGallery(wp) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("గ్యాలరీలో సేవ్")
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "దివ్య కథలు వాల్‌పేపర్ — ${wp.titleTelugu}\n${wp.blessingQuoteTelugu}")
                                }
                                context.startActivity(Intent.createChooser(intent, "పంచండి"))
                            },
                            border = BorderStroke(1.dp, SoftIvory),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("పంచండి")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizzesScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val quizzes = viewModel.repository.quizzes
    val attempts by viewModel.quizAttempts.collectAsStateWithLifecycle()

    var selectedQuizIdx by remember { mutableIntStateOf(0) }
    var currentQIdx by remember(selectedQuizIdx) { mutableIntStateOf(0) }
    var selectedAnswerIdx by remember(selectedQuizIdx, currentQIdx) { mutableStateOf<Int?>(null) }
    var score by remember(selectedQuizIdx) { mutableIntStateOf(0) }
    var finished by remember(selectedQuizIdx) { mutableStateOf(false) }

    val quiz = quizzes[selectedQuizIdx]
    val question = quiz.questions[currentQIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quizzes_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "భక్తి క్విజ్ & జ్ఞాన సాధన",
            subtitleTelugu = "రామాయణం • భాగవతం • పురాణ ప్రశ్నలు",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(quizzes) { idx, q ->
                FilterChip(
                    selected = idx == selectedQuizIdx,
                    onClick = { selectedQuizIdx = idx },
                    label = { Text(q.titleTelugu) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = BrightGold)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!finished) {
                item {
                    TempleCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ప్రశ్న ${currentQIdx + 1} / ${quiz.questions.size}", style = MaterialTheme.typography.labelLarge, color = SaffronOrange)
                            Text("స్కోరు: $score", style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(question.questionTelugu, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(14.dp))

                        question.optionsTelugu.forEachIndexed { idx, opt ->
                            val isSelected = selectedAnswerIdx == idx
                            val isCorrect = idx == question.correctIndex
                            val bgColor = when {
                                selectedAnswerIdx == null -> MaterialTheme.colorScheme.surfaceVariant
                                isCorrect -> Color(0xFFE8F5E9)
                                isSelected && !isCorrect -> Color(0xFFFFEBEE)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val borderColor = when {
                                selectedAnswerIdx == null -> LocalDevotionalColors.current.goldBorder
                                isCorrect -> Color(0xFF2E7D32)
                                isSelected && !isCorrect -> Color(0xFFC62828)
                                else -> LocalDevotionalColors.current.goldBorder
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(1.2.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clickable(enabled = selectedAnswerIdx == null) {
                                        selectedAnswerIdx = idx
                                        if (idx == question.correctIndex) score++
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), color = TempleMaroonDark)
                                    if (selectedAnswerIdx != null && isCorrect) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "సరైనది", tint = Color(0xFF2E7D32))
                                    }
                                }
                            }
                        }

                        if (selectedAnswerIdx != null) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = LocalDevotionalColors.current.cardHighlight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "వివరణ: ${question.explanationTelugu}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TempleMaroonDark,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    if (currentQIdx < quiz.questions.lastIndex) {
                                        currentQIdx++
                                    } else {
                                        finished = true
                                        viewModel.recordQuizResult(quiz.id, quiz.titleTelugu, score, quiz.questions.size)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (currentQIdx < quiz.questions.lastIndex) "తదుపరి ప్రశ్న" else "ఫలితం చూడండి")
                            }
                        }
                    }
                }
            } else {
                item {
                    TempleCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SaffronGlow, modifier = Modifier.size(56.dp))
                            Text("అభినందనలు!", style = MaterialTheme.typography.headlineSmall, color = DeepMaroon)
                            Text(
                                text = "మీ స్కోరు: $score / ${quiz.questions.size}",
                                style = MaterialTheme.typography.titleLarge,
                                color = SaffronOrange
                            )
                            val badge = when {
                                score == quiz.questions.size -> "పురాణ పండిత పురస్కారం"
                                score >= quiz.questions.size / 2 -> "భక్తి జిజ్ఞాసు పురస్కారం"
                                else -> "భక్తి అన్వేషక పురస్కారం"
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = LocalDevotionalColors.current.cardHighlight) {
                                Text(badge, style = MaterialTheme.typography.labelLarge, color = TempleMaroonDark, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                            }
                            Button(
                                onClick = {
                                    currentQIdx = 0
                                    score = 0
                                    selectedAnswerIdx = null
                                    finished = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                            ) {
                                Text("మళ్ళీ ఆడండి")
                            }
                        }
                    }
                }
            }

            if (attempts.isNotEmpty()) {
                item {
                    TempleCard {
                        Text("మీ క్విజ్ చరిత్ర & పురోగతి", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        attempts.take(6).forEach { a ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(a.quizTitleTelugu, style = MaterialTheme.typography.bodySmall)
                                Text("${a.score}/${a.totalQuestions}", style = MaterialTheme.typography.labelMedium, color = SaffronOrange)
                            }
                        }
                    }
                }
            }
        }
    }
}
