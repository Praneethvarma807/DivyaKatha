package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.service.LocalAppStrings
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.viewmodel.DivyaKathaluViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TempleDetailScreen(
    viewModel: DivyaKathaluViewModel,
    templeId: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val devotional = LocalDevotionalColors.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    val temple = remember(templeId) { viewModel.repository.getTempleById(templeId) }
    val record = remember(templeId) { viewModel.repository.getTempleRecordById(templeId) }

    if (temple == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("temple_detail_not_found")
        ) {
            DevotionalTopBar(
                titleTelugu = strings.templeExplorerLabel,
                subtitleTelugu = "",
                onBack = onBack
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = SaffronOrange,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "ఆలయ వివరాలు అందుబాటులో లేవు",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ఈ పుణ్యక్షేత్ర సమాచారం కనుగొనబడలేదు. దయచేసి ఆలయాల జాబితాకు తిరిగి వెళ్ళండి.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepMaroon,
                                contentColor = BrightGold
                            ),
                            modifier = Modifier.testTag("temple_detail_back_button")
                        ) {
                            Text(strings.backLabel)
                        }
                    }
                }
            }
        }
        return
    }

    val isFavorite = favorites.any { it.itemId == temple.id }

    val relatedStories = remember(temple.id) {
        val explicit = temple.relatedStoryIds.mapNotNull { viewModel.repository.getStoryById(it) }
        if (explicit.isNotEmpty()) {
            explicit.take(4)
        } else {
            val tokens = (temple.searchKeywords + temple.deityTelugu.split(" ", ",", "•"))
                .map { it.trim().lowercase() }
                .filter { it.length >= 3 }
            viewModel.repository.stories.filter { story ->
                val haystack = buildString {
                    append(story.titleTelugu.lowercase()).append(' ')
                    append(story.titleEnglish.lowercase()).append(' ')
                    append(story.deityKey.lowercase()).append(' ')
                    append(story.searchKeywords.joinToString(" ").lowercase())
                }
                tokens.any { token -> haystack.contains(token) }
            }.take(4)
        }
    }

    val relatedSongs = remember(temple.id) {
        val explicit = temple.relatedSongIds.mapNotNull { viewModel.repository.getSongById(it) }
        if (explicit.isNotEmpty()) {
            explicit.take(4)
        } else {
            viewModel.repository.songs.filter { song ->
                temple.deityKey.isNotBlank() && song.deityKey.equals(temple.deityKey, ignoreCase = true)
            }.take(4)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("temple_detail_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = temple.nameTelugu,
            subtitleTelugu = temple.locationTelugu,
            onBack = onBack,
            actions = {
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
                        .testTag("temple_detail_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) strings.removeFromFavoritesLabel else strings.addToFavoritesLabel,
                        tint = BrightGold
                    )
                }
                IconButton(
                    onClick = {
                        val shareText = buildString {
                            append(temple.nameTelugu).append("\n")
                            append("మూలవిరాట్: ").append(temple.deityTelugu).append("\n")
                            append("చిరునామా: ").append(temple.addressTelugu).append("\n\n")
                            append(temple.historyTelugu).append("\n\n")
                            append("దర్శన వేళలు: ").append(temple.timingsReferenceTelugu).append("\n")
                            append("— ${strings.appTitle}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, temple.nameTelugu)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, strings.shareLabel))
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("temple_detail_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = strings.shareLabel,
                        tint = BrightGold
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Image Banner with Temple Overlay
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(temple.imageRes),
                        contentDescription = temple.nameTelugu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DeepMaroon.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = temple.deityTelugu,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = temple.nameTelugu,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SoftIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = temple.locationTelugu,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftIvory.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Primary Actions Row: Listen History + Google Maps Directions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.playTempleHistoryAudio(temple)
                            viewModel.openFullScreenStoryPlayer(true)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepMaroon,
                            contentColor = BrightGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("temple_detail_listen_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("చరిత్ర వినండి", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            val uri = Uri.parse(
                                "geo:${temple.latitude},${temple.longitude}?q=${Uri.encode(temple.nameTelugu)}"
                            )
                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                            try {
                                context.startActivity(mapIntent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "మ్యాప్ యాప్ అందుబాటులో లేదు.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        border = BorderStroke(1.dp, DeepMaroon),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepMaroon),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("temple_detail_maps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("దిశలు (Maps)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Religious Significance Card
            if (temple.religiousSignificanceTelugu.isNotBlank()) {
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(20.dp))
                            Text(
                                text = "ఆధ్యాత్మిక ప్రాముఖ్యత",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = temple.religiousSignificanceTelugu,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // Temple History Card (separating Historical Evidence & Sthala Puranam when TempleRecord is present)
            item {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(20.dp))
                        Text(
                            text = "క్షేత్ర చరిత్ర & స్థల పురాణం",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (record != null) {
                        Text(
                            text = "చారిత్రక ఆధారాలు (Historical Evidence)",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = record.history.historicalEvidenceTelugu.ifBlank { record.history.historicalEvidenceEnglish },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "స్థల పురాణం & సంప్రదాయం (Sthala Puranam)",
                            style = MaterialTheme.typography.labelLarge,
                            color = SaffronOrange,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = record.history.sthalaPuranamTelugu.ifBlank { record.history.sthalaPuranamEnglish },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = temple.historyTelugu,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // Architecture & Unique Features Card
            if (record != null || temple.architectureSummaryTelugu.isNotBlank()) {
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Architecture, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(20.dp))
                            Text(
                                text = "శిల్పకళ & ఆలయ నిర్మాణం",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (record != null) {
                            Text("శైలి: ${record.architecture.style}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text("గోపురం: ${record.architecture.gopuramDetails}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("మండపాలు: ${record.architecture.mandapams}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("ప్రత్యేకతలు: ${record.architecture.uniqueFeatures}", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Text(temple.architectureSummaryTelugu, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Address & Darshan Timings Card
            item {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = SaffronOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "చిరునామా",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = temple.addressTelugu,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = SaffronOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "దర్శన వేళల సూచన",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = temple.timingsReferenceTelugu,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (temple.sevaDetailsTelugu.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "ప్రముఖ సేవలు",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = temple.sevaDetailsTelugu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val officialUrl = temple.officialWebsite.ifBlank { record?.visitorInfo?.officialWebsite.orEmpty() }
                    if (officialUrl.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(officialUrl)))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "వెబ్‌సైట్ తెరవలేకపోయాము.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            border = BorderStroke(1.dp, DeepMaroon),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("temple_official_website_button")
                        ) {
                            Icon(Icons.Default.Public, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("అధికారిక ఆలయ వెబ్‌సైట్", color = DeepMaroon)
                        }
                    }
                }
            }

            // Major Festivals Chips Card
            if (temple.majorFestivalsTelugu.isNotEmpty()) {
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Celebration,
                                contentDescription = null,
                                tint = SaffronOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "ప్రధాన ఉత్సవాలు",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            temple.majorFestivalsTelugu.forEach { festival ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = devotional.cardHighlight,
                                    border = BorderStroke(1.dp, devotional.goldBorder)
                                ) {
                                    Text(
                                        text = festival,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepMaroon,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Related Devotional Stories
            if (relatedStories.isNotEmpty()) {
                item {
                    Text(
                        text = strings.relatedStoriesLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(relatedStories, key = { "rel_story_${it.id}" }) { story ->
                    TempleCard(
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = SaffronOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = story.titleTelugu,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = story.subtitleTelugu,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Related Devotional Songs
            if (relatedSongs.isNotEmpty()) {
                item {
                    Text(
                        text = "సంబంధిత భక్తి గీతాలు",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(relatedSongs, key = { "rel_song_${it.id}" }) { song ->
                    TempleCard(
                        onClick = {
                            viewModel.playDevotionalSong(song)
                            viewModel.openFullScreenMusicPlayer(true)
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = DeepMaroon,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.titleTelugu,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = song.artistOrComposerTelugu,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
