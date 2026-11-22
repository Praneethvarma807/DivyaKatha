package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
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
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun TempleExplorerScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }

    var userLocation by remember { mutableStateOf<Location?>(null) }
    var locationNotice by remember { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("అన్నీ") }
    val templeFilters = remember {
        listOf(
            "అన్నీ",
            "ప్రసిద్ధమైనవి",
            "ఇష్టమైనవి",
            "ఆంధ్రప్రదేశ్",
            "తెలంగాణ",
            "తమిళనాడు",
            "కర్ణాటక",
            "కేరళ",
            "మహారాష్ట్ర",
            "ఉత్తర ప్రదేశ్",
            "ఉత్తరాఖండ్",
            "గుజరాత్",
            "రాజస్థాన్",
            "శివాలయాలు",
            "వైష్ణవ ఆలయాలు",
            "శక్తి పీఠాలు"
        )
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
                locationNotice = "ప్రస్తుత లొకేషన్ అందుబాటులో లేదు. భారతదేశంలోని ప్రముఖ పుణ్యక్షేత్రాలు క్రింద ఉన్నాయి."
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

    val temples = remember(userLocation, searchQuery, selectedFilter, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        val base = viewModel.repository.temples.filter { t ->
            val combined = buildString {
                append(t.nameTelugu).append(' ')
                append(t.deityTelugu).append(' ')
                append(t.locationTelugu).append(' ')
                append(t.addressTelugu).append(' ')
                append(t.stateEnglish).append(' ')
                append(t.searchKeywords.joinToString(" "))
            }.lowercase()
            val matchesQuery = q.isEmpty() || combined.contains(q)
            val matchesFilter = when (selectedFilter) {
                "ప్రసిద్ధమైనవి" -> t.isFamous
                "ఇష్టమైనవి" -> t.id in favoriteIds
                "ఆంధ్రప్రదేశ్" -> t.stateEnglish.equals("Andhra Pradesh", ignoreCase = true)
                "తెలంగాణ" -> t.stateEnglish.equals("Telangana", ignoreCase = true)
                "తమిళనాడు" -> t.stateEnglish.equals("Tamil Nadu", ignoreCase = true)
                "కర్ణాటక" -> t.stateEnglish.equals("Karnataka", ignoreCase = true)
                "కేరళ" -> t.stateEnglish.equals("Kerala", ignoreCase = true)
                "మహారాష్ట్ర" -> t.stateEnglish.equals("Maharashtra", ignoreCase = true)
                "ఉత్తర ప్రదేశ్" -> t.stateEnglish.equals("Uttar Pradesh", ignoreCase = true)
                "ఉత్తరాఖండ్" -> t.stateEnglish.equals("Uttarakhand", ignoreCase = true)
                "గుజరాత్" -> t.stateEnglish.equals("Gujarat", ignoreCase = true)
                "రాజస్థాన్" -> t.stateEnglish.equals("Rajasthan", ignoreCase = true)
                "శివాలయాలు" -> t.deityKey.equals("shiva", ignoreCase = true)
                "వైష్ణవ ఆలయాలు" -> t.deityKey.lowercase() in setOf("venkateswara", "krishna", "rama", "vishnu")
                "శక్తి పీఠాలు" -> t.deityKey.lowercase() in setOf("durga", "lakshmi", "saraswati", "devi")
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
            subtitleTelugu = "భారతదేశ ప్రముఖ ${viewModel.repository.temples.size} పుణ్యక్షేత్రాలు",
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
            placeholder = { Text("ఆలయం, దేవుడు లేదా రాష్ట్రం వెతకండి...") },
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
                    ),
                    modifier = Modifier.testTag("temple_filter_$filter")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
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
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("మీ శోధనకు సరిపోయే ఆలయాలు లభించలేదు.", style = MaterialTheme.typography.bodyMedium)
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedFilter = "అన్నీ"
                                }
                            ) {
                                Text("అన్ని ఆలయాలు చూపించు")
                            }
                        }
                    }
                }
            }

            items(temples, key = { it.id }) { temple ->
                val isFav = temple.id in favoriteIds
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
                    Box {
                        Image(
                            painter = painterResource(temple.imageRes),
                            contentDescription = temple.nameTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TempleMaroonDark.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = temple.locationTelugu,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.toggleFavorite(
                                        itemId = temple.id,
                                        itemType = "temple",
                                        titleTelugu = temple.nameTelugu,
                                        subtitleTelugu = "${temple.deityTelugu} • ${temple.locationTelugu}"
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                                    .testTag("temple_fav_${temple.id}")
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "ఇష్టమైన ఆలయం",
                                    tint = if (isFav) SaffronGlow else SoftIvory
                                )
                            }
                        }
                    }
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
    val context = LocalContext.current
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }

    var showParentExitDialog by remember { mutableStateOf(false) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var selectedDeityFilter by rememberSaveable { mutableStateOf("అన్నీ") }

    // Parent-controlled back lock inside Kids Mode
    BackHandler { showParentExitDialog = true }

    val deityFilters = remember {
        listOf("అన్నీ", "శ్రీకృష్ణుడు", "శ్రీరాముడు", "హనుమాన్", "వినాయకుడు", "పరమశివుడు", "భక్తులు")
    }

    val allBalala = viewModel.repository.balalaBhaktiStories
    val displayedStories = remember(allBalala, selectedDeityFilter) {
        when (selectedDeityFilter) {
            "శ్రీకృష్ణుడు" -> allBalala.filter { it.deityKey == "krishna" }
            "శ్రీరాముడు" -> allBalala.filter { it.deityKey == "rama" }
            "హనుమాన్" -> allBalala.filter { it.deityKey == "hanuman" }
            "వినాయకుడు" -> allBalala.filter { it.deityKey == "ganesha" }
            "పరమశివుడు" -> allBalala.filter { it.deityKey == "shiva" }
            "భక్తులు" -> allBalala.filter { it.deityKey in setOf("vishnu", "shiva", "rama", "krishna") && it.id in setOf("story_balala_prahlada_truth", "story_balala_dhruva_star", "story_balala_kuchela_friendship", "story_balala_shravana_kumara", "story_balala_shabari_devotion", "story_balala_ekalavya_guru") }
            else -> allBalala
        }
    }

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
                    Text("బాలల భక్తి కథలు (${allBalala.size})", style = MaterialTheme.typography.headlineMedium, color = SoftIvory, fontWeight = FontWeight.Bold)
                    Text("చిన్నారుల కోసం 12 పూర్తి తెలుగు & ఆంగ్ల నీతి కథలు", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFF59D))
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

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(deityFilters) { filter ->
                FilterChip(
                    selected = selectedDeityFilter == filter,
                    onClick = { selectedDeityFilter = filter },
                    label = { Text(filter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KidsPeacockTeal,
                        selectedLabelColor = SoftIvory
                    ),
                    modifier = Modifier.testTag("balala_filter_$filter")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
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
                        Text("నమస్కారం చిన్నారులూ!", style = MaterialTheme.typography.titleLarge, color = TempleMaroonDark, fontWeight = FontWeight.Bold)
                        Text(
                            text = "బాలకృష్ణుడు, శ్రీరాముడు, హనుమంతుడు, వినాయకుడు, ప్రహ్లాదుడు, ధ్రువుడు, శబరి మరియు శ్రవణకుమారుని సంపూర్ణ నీతి కథలను చదవండి, ఆడియోలో వినండి!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TempleMaroonDark
                        )
                    }
                }
            }

            itemsIndexed(displayedStories, key = { _, s -> s.id }) { idx, story ->
                val accent = listOf(KidsSkyBlue, KidsLotusPink, KidsPeacockTeal, KidsMarigold)[idx % 4]
                val firstEp = story.chapters.first().episodes.first()
                val isFav = story.id in favoriteIds
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, accent.copy(alpha = 0.6f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("balala_story_card_${story.id}")
                ) {
                    Column {
                        Box {
                            Image(
                                painter = painterResource(story.imageRes),
                                contentDescription = story.titleTelugu,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = TempleMaroonDark.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = "${story.deityDisplayTelugu.ifBlank { story.subtitleTelugu }} • ${firstEp.estimatedMinutes} ని.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleFavorite(
                                                itemId = story.id,
                                                itemType = "story",
                                                titleTelugu = story.titleTelugu,
                                                subtitleTelugu = story.subtitleTelugu
                                            )
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "ఇష్టమైన కథ",
                                            tint = if (isFav) KidsLotusPink else SoftIvory
                                        )
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick = {
                                            val shareText = "${story.titleTelugu}\n${firstEp.summaryTelugu}\n\nనీతి: ${firstEp.moralTelugu}\n— దివ్య కథలు బాలల భక్తి"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "కథ షేర్ చేయండి"))
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "షేర్ చేయండి", tint = SoftIvory)
                                    }
                                }
                            }
                        }
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(story.titleTelugu, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
                            Text(firstEp.summaryTelugu, style = MaterialTheme.typography.bodyMedium, color = TempleMaroonDark, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = firstEp.moralTelugu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TempleMaroonDark,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.playStoryEpisode(story, firstEp)
                                        viewModel.openFullScreenStoryPlayer(true)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("balala_play_${story.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("కథ వినండి")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) },
                                    border = BorderStroke(1.5.dp, accent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("balala_read_${story.id}")
                                ) {
                                    Text("పూర్తి కథ", color = accent)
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
    initialStoryId: String? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val visualState by viewModel.visualStoryState.collectAsStateWithLifecycle()
    val stories = viewModel.repository.animatedStories

    val startIdx = remember(initialStoryId, stories) {
        if (initialStoryId.isNullOrBlank()) 0
        else stories.indexOfFirst { it.id == initialStoryId }.takeIf { it >= 0 } ?: 0
    }
    var selectedStoryIdx by remember(initialStoryId) { mutableIntStateOf(startIdx) }
    val story = stories[selectedStoryIdx.coerceIn(0, stories.lastIndex)]

    LaunchedEffect(story.id) {
        viewModel.visualStoryEngine.selectStory(story, autoPlay = false)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.visualStoryEngine.stop()
        }
    }

    val isFullScreen = visualState.isFullScreen
    BackHandler {
        if (isFullScreen) {
            viewModel.visualStoryEngine.setFullScreen(false)
        } else {
            viewModel.visualStoryEngine.stop()
            onBack()
        }
    }

    val currentSceneIdx = if (visualState.activeStory?.id == story.id) {
        visualState.currentSceneIndex.coerceIn(0, story.scenes.lastIndex)
    } else 0
    val scene = story.scenes[currentSceneIdx]
    val isPlayingThisStory = visualState.activeStory?.id == story.id && visualState.isPlaying
    val isCompletedThisStory = visualState.activeStory?.id == story.id && visualState.isCompleted
    val favKey = "drushya_${story.id}"
    val isFav = favorites.any { it.itemId == favKey }

    // Smooth subtle Ken Burns slow zoom animation during active playback
    val kenBurnsTransition = rememberInfiniteTransition(label = "visual_story_ken_burns")
    val animatedScale by kenBurnsTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_scale"
    )
    val activeScale = if (isPlayingThisStory) animatedScale else 1.0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("animated_story_screen")
    ) {
        if (!isFullScreen) {
            DevotionalTopBar(
                titleTelugu = story.titleTelugu,
                subtitleTelugu = "${story.categoryTelugu} • దృశ్యం ${currentSceneIdx + 1}/${story.scenes.size}",
                onBack = {
                    viewModel.visualStoryEngine.stop()
                    onBack()
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.toggleFavorite(
                                itemId = favKey,
                                itemType = "drushya_katha",
                                titleTelugu = story.titleTelugu,
                                subtitleTelugu = "${story.categoryTelugu} • ${story.scenes.size} దృశ్యాలు"
                            )
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "ఇష్టమైన దృశ్య కథ",
                            tint = if (isFav) SaffronGlow else BrightGold
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "దృశ్య కథ: ${story.titleTelugu}\n${scene.titleTelugu}: ${scene.narrationTelugu}\nనీతి: ${story.moralTelugu}\n— దివ్య కథలు యాప్"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "షేర్ చేయండి"))
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "షేర్ చేయండి", tint = BrightGold)
                    }
                }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(stories) { idx, st ->
                    FilterChip(
                        selected = idx == selectedStoryIdx,
                        onClick = {
                            selectedStoryIdx = idx
                            viewModel.visualStoryEngine.selectStory(st, autoPlay = false)
                        },
                        label = { Text(st.titleTelugu, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = activeScale
                        scaleY = activeScale
                    }
            )
            val tintBrush = when (scene.moodType) {
                "twilight" -> Brush.verticalGradient(listOf(Color(0x881A237E), Color(0xDD1A0D0B)))
                "sunrise" -> Brush.verticalGradient(listOf(Color(0x55E65100), Color(0xDD2C1208)))
                else -> Brush.verticalGradient(listOf(Color(0x66460D13), Color(0xE81C0808)))
            }
            Box(modifier = Modifier.fillMaxSize().background(tintBrush))
            DivineParticlesOverlay(modifier = Modifier.fillMaxSize())

            // Top Story Progress Bars + BGM / SFX / Fullscreen Controls
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    story.scenes.forEachIndexed { idx, _ ->
                        val segFill = when {
                            idx < currentSceneIdx || isCompletedThisStory -> 1f
                            idx == currentSceneIdx -> if (isPlayingThisStory) visualState.sceneProgressFraction.coerceIn(0.08f, 1f) else 0.35f
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(SoftIvory.copy(alpha = 0.25f))
                                .clickable { viewModel.visualStoryEngine.selectScene(idx) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(segFill)
                                    .height(4.dp)
                                    .background(BrightGold)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.visualStoryEngine.toggleBgm() },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("visual_story_bgm_toggle")
                    ) {
                        Icon(
                            imageVector = if (visualState.bgmEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = "నేపథ్య సంగీతం",
                            tint = if (visualState.bgmEnabled) BrightGold else SoftIvory.copy(alpha = 0.55f)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.visualStoryEngine.toggleSfx() },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("visual_story_sfx_toggle")
                    ) {
                        Icon(
                            imageVector = if (visualState.sfxEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                            contentDescription = "ఆలయ గంట శబ్దాలు",
                            tint = if (visualState.sfxEnabled) BrightGold else SoftIvory.copy(alpha = 0.55f)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.visualStoryEngine.toggleFullScreen() },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("visual_story_fullscreen_toggle")
                    ) {
                        Icon(
                            if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "పూర్తి స్క్రీన్",
                            tint = BrightGold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = BrightGold.copy(alpha = 0.25f)) {
                        Text(
                            text = scene.accentSubtitleTelugu,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.35f)) {
                        Text(
                            text = "${currentSceneIdx + 1} / ${story.scenes.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftIvory,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = scene,
                    transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(250)) },
                    label = "scene_transition"
                ) { activeScene ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(activeScene.titleTelugu, style = MaterialTheme.typography.headlineSmall, color = SoftIvory)
                        Text(activeScene.narrationTelugu, style = MaterialTheme.typography.bodyLarge, color = SoftIvory.copy(alpha = 0.94f))
                    }
                }

                // Moral Finale Banner on the final scene or completion
                if (currentSceneIdx == story.scenes.lastIndex || isCompletedThisStory) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrightGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("visual_story_moral_banner")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isCompletedThisStory) "కథ పూర్తయింది • ముఖ్య నీతి" else "ముఖ్య నీతి",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = story.moralTelugu,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftIvory
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.visualStoryEngine.previousScene() },
                        enabled = currentSceneIdx > 0,
                        border = BorderStroke(1.dp, BrightGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "మునుపటి దృశ్యం")
                    }
                    Button(
                        onClick = {
                            if (visualState.activeStory?.id == story.id) {
                                viewModel.visualStoryEngine.togglePlayPause()
                            } else {
                                viewModel.playDrushyaKatha(story, currentSceneIdx)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("drushya_viewer_play_button")
                    ) {
                        Icon(if (isPlayingThisStory) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            when {
                                isPlayingThisStory -> "నిలుపు"
                                isCompletedThisStory -> "మళ్ళీ చూడు"
                                visualState.isPaused -> "కొనసాగించు"
                                else -> "వినండి"
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.playDrushyaKatha(story, 0) },
                        border = BorderStroke(1.dp, SoftIvory.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory),
                        modifier = Modifier.testTag("visual_story_replay_button")
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = "మొదటి నుండి వినండి")
                    }
                    OutlinedButton(
                        onClick = { viewModel.visualStoryEngine.nextScene() },
                        enabled = currentSceneIdx < story.scenes.lastIndex,
                        border = BorderStroke(1.dp, BrightGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "తదుపరి దృశ్యం")
                    }
                }

                // Next / Previous Story & Full Story Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (selectedStoryIdx > 0) {
                                selectedStoryIdx--
                                viewModel.visualStoryEngine.selectStory(stories[selectedStoryIdx], autoPlay = false)
                            }
                        },
                        enabled = selectedStoryIdx > 0,
                        border = BorderStroke(1.dp, SoftIvory.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("మునుపటి కథ", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    story.relatedStoryId?.let { relId ->
                        OutlinedButton(
                            onClick = {
                                viewModel.visualStoryEngine.stop()
                                viewModel.navigateTo(AppRoute.StoryDetail(relId))
                            },
                            border = BorderStroke(1.dp, BrightGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                        ) {
                            Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("పూర్తి కథ", maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (selectedStoryIdx < stories.lastIndex) {
                                selectedStoryIdx++
                                viewModel.visualStoryEngine.selectStory(stories[selectedStoryIdx], autoPlay = false)
                            }
                        },
                        enabled = selectedStoryIdx < stories.lastIndex,
                        border = BorderStroke(1.dp, SoftIvory.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("తదుపరి కథ", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val downloadedWallpapers by viewModel.downloadedWallpapers.collectAsStateWithLifecycle()

    val downloadedIds = remember(downloadedWallpapers) { downloadedWallpapers.map { it.wallpaperId }.toSet() }
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }

    var previewStartIdx by remember { mutableStateOf<Int?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showOfflineOnly by rememberSaveable { mutableStateOf(false) }
    var selectedCat by rememberSaveable { mutableStateOf("అన్నీ") }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadFeedback by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (previewStartIdx != null) previewStartIdx = null else onBack()
    }

    val categories = remember {
        listOf(
            "అన్నీ",
            "హనుమాన్",
            "పరమశివుడు",
            "శ్రీకృష్ణుడు",
            "శ్రీరాముడు",
            "వినాయకుడు",
            "దుర్గామాత",
            "లక్ష్మీదేవి",
            "సరస్వతీదేవి",
            "వేంకటేశ్వర",
            "పుణ్యక్షేత్రాలు"
        )
    }

    val list = remember(selectedCat, searchQuery, showOfflineOnly, downloadedIds) {
        val q = searchQuery.trim().lowercase()
        viewModel.repository.wallpapers.filter { wp ->
            val catOk = selectedCat == "అన్నీ" || wp.categoryTelugu == selectedCat
            val offlineOk = !showOfflineOnly || wp.id in downloadedIds
            val queryOk = q.isEmpty() ||
                wp.titleTelugu.lowercase().contains(q) ||
                wp.categoryTelugu.lowercase().contains(q) ||
                wp.blessingQuoteTelugu.lowercase().contains(q) ||
                wp.searchKeywords.any { it.lowercase().contains(q) }
            catOk && offlineOk && queryOk
        }
    }

    fun triggerDownload(item: WallpaperItem) {
        if (isDownloading) return
        isDownloading = true
        downloadFeedback = "HD వాల్‌పేపర్ గ్యాలరీలో సేవ్ అవుతోంది..."
        scope.launch {
            val result = saveDrawableToDeviceGallery(
                context = context,
                drawableRes = item.imageRes,
                filePrefix = item.deityKey.ifBlank { item.id }
            )
            isDownloading = false
            result.onSuccess { uriStr ->
                viewModel.recordDownloadedWallpaper(
                    wallpaperId = item.id,
                    titleTelugu = item.titleTelugu,
                    deityKey = item.deityKey,
                    imageRes = item.imageRes,
                    savedUri = uriStr
                )
                downloadFeedback = "వాల్‌పేపర్ గ్యాలరీలో సేవ్ అయింది! (Pictures/DivyaKathalu)"
                Toast.makeText(context, "వాల్‌పేపర్ గ్యాలరీలో సేవ్ చేయబడింది!", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                downloadFeedback = err.message ?: "సేవ్ చేయడంలో లోపం జరిగింది."
                Toast.makeText(context, "సేవ్ చేయడంలో లోపం జరిగింది.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().testTag("wallpapers_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            DevotionalTopBar(
                titleTelugu = "HD భక్తి వాల్‌పేపర్లు",
                subtitleTelugu = "${viewModel.repository.wallpapers.size} దివ్య HD చిత్రాలు • ఆఫ్‌లైన్ సేవ్",
                onBack = onBack
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("దేవత లేదా వాల్‌పేపర్ వెతకండి...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "తొలగించు")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("wallpapers_search_input")
            )

            // All / Downloaded Offline toggle row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showOfflineOnly,
                    onClick = { showOfflineOnly = false },
                    label = { Text("అన్నీ (${viewModel.repository.wallpapers.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = BrightGold),
                    modifier = Modifier.testTag("wallpapers_tab_all")
                )
                FilterChip(
                    selected = showOfflineOnly,
                    onClick = { showOfflineOnly = true },
                    label = { Text("డౌన్‌లోడ్ చేసినవి (${downloadedIds.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = BrightGold),
                    modifier = Modifier.testTag("wallpapers_tab_offline")
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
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

            downloadFeedback?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SaffronOrange.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SaffronOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = DeepMaroon, modifier = Modifier.padding(10.dp))
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (list.isEmpty()) {
                    item {
                        TempleCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (showOfflineOnly) "ఇంకా ఏ వాల్‌పేపర్ డౌన్‌లోడ్ చేయలేదు." else "ఈ విభాగంలో వాల్‌పేపర్లు లేవు.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedButton(
                                    onClick = {
                                        showOfflineOnly = false
                                        selectedCat = "అన్నీ"
                                        searchQuery = ""
                                    }
                                ) {
                                    Text("అన్ని వాల్‌పేపర్లు చూపించు")
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(list, key = { _, wp -> wp.id }) { idx, wp ->
                        val isFav = wp.id in favoriteIds
                        val isSaved = wp.id in downloadedIds
                        TempleCard(
                            onClick = { previewStartIdx = idx },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.testTag("wallpaper_card_${wp.id}")
                        ) {
                            Box {
                                Image(
                                    painter = painterResource(wp.imageRes),
                                    contentDescription = wp.titleTelugu,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(196.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (wp.isDailyFeatured) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = DeepMaroon) {
                                            Text("నేటి విశేష వాల్‌పేపర్", style = MaterialTheme.typography.labelSmall, color = BrightGold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                        }
                                    } else {
                                        Spacer(Modifier.width(1.dp))
                                    }
                                    Surface(shape = RoundedCornerShape(10.dp), color = TempleMaroonDark.copy(alpha = 0.85f)) {
                                        Text(
                                            text = if (isSaved) "ఆఫ్‌లైన్ ✓" else wp.resolutionLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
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
                                    Text(wp.titleTelugu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(wp.blessingQuoteTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(wp.id, "wallpaper", wp.titleTelugu, wp.categoryTelugu) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "ఇష్టమైనది", tint = SaffronOrange)
                                }
                                IconButton(
                                    onClick = { triggerDownload(wp) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = "సేవ్ చేయి",
                                        tint = DeepMaroon
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Swipeable Preview Overlay
        previewStartIdx?.let { start ->
            if (list.isNotEmpty()) {
                val pagerState = rememberPagerState(
                    initialPage = start.coerceIn(0, list.lastIndex),
                    pageCount = { list.size }
                )
                val wp = list[pagerState.currentPage]
                val isFav = wp.id in favoriteIds
                val isSaved = wp.id in downloadedIds

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .testTag("wallpaper_fullscreen_preview")
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val item = list[page]
                        Image(
                            painter = painterResource(item.imageRes),
                            contentDescription = item.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent, Color.Black.copy(alpha = 0.88f))))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = TempleMaroonDark.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "${wp.categoryTelugu} • ${pagerState.currentPage + 1}/${list.size} • ${wp.resolutionLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { previewStartIdx = null },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "మూసివేయి", tint = Color.White)
                        }
                    }
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(wp.titleTelugu, style = MaterialTheme.typography.headlineSmall, color = BrightGold, fontWeight = FontWeight.Bold)
                        Text(wp.blessingQuoteTelugu, style = MaterialTheme.typography.bodyMedium, color = SoftIvory)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { triggerDownload(wp) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isDownloading) {
                                    CircularProgressIndicator(color = TempleMaroonDark, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(if (isSaved) Icons.Default.CheckCircle else Icons.Default.Download, contentDescription = null)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSaved) "మళ్ళీ సేవ్" else "గ్యాలరీలో సేవ్")
                            }
                            IconButton(
                                onClick = { viewModel.toggleFavorite(wp.id, "wallpaper", wp.titleTelugu, wp.categoryTelugu) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.16f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "ఇష్టమైనది",
                                    tint = if (isFav) SaffronGlow else SoftIvory
                                )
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
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("పంచండి")
                            }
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
