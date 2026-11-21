package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppRoute
import com.example.model.DeityGalleryImage
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal suspend fun saveDrawableToDeviceGallery(
    context: Context,
    drawableRes: Int,
    filePrefix: String
): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = BitmapFactory.decodeResource(context.resources, drawableRes)
            ?: error("చిత్రాన్ని లోడ్ చేయలేకపోయాము")
        val filename = "DivyaKathalu_${filePrefix}_${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DivyaKathalu")
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("గ్యాలరీలో సేవ్ చేయడం సాధ్యం కాలేదు")
        context.contentResolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } ?: error("ఫైల్ అవుట్‌పుట్ స్ట్రీమ్ తెరవలేకపోయాము")
        uri.toString()
    }
}

@Composable
fun DeityGalleryScreen(
    viewModel: DivyaKathaluViewModel,
    initialDeityKey: String? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val downloadedWallpapers by viewModel.downloadedWallpapers.collectAsStateWithLifecycle()

    val sections = viewModel.repository.deityGallerySections
    var selectedDeityKey by rememberSaveable {
        mutableStateOf(
            initialDeityKey?.takeIf { key -> sections.any { it.deityKey == key } }
                ?: sections.firstOrNull()?.deityKey
                ?: "hanuman"
        )
    }

    var previewStartIndex by remember { mutableStateOf<Int?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadStatusMessage by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (previewStartIndex != null) {
            previewStartIndex = null
        } else {
            onBack()
        }
    }

    val selectedSection = remember(selectedDeityKey, sections) {
        sections.find { it.deityKey == selectedDeityKey } ?: sections.first()
    }
    val deityImages = remember(selectedDeityKey) {
        viewModel.repository.getGalleryImagesForDeity(selectedDeityKey)
    }
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }
    val downloadedIds = remember(downloadedWallpapers) { downloadedWallpapers.map { it.wallpaperId }.toSet() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("deity_gallery_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DevotionalTopBar(
                titleTelugu = "దేవతా చిత్రమాలిక",
                subtitleTelugu = "${sections.size} దేవతల పవిత్ర HD చిత్రాలు",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Spacer(Modifier.height(4.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sections, key = { it.deityKey }) { section ->
                            FilterChip(
                                selected = selectedDeityKey == section.deityKey,
                                onClick = {
                                    selectedDeityKey = section.deityKey
                                    downloadStatusMessage = null
                                },
                                label = { Text(section.nameTelugu) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = BrightGold
                                ),
                                modifier = Modifier.testTag("deity_gallery_tab_${section.deityKey}")
                            )
                        }
                    }
                }

                item {
                    // Selected Deity Info Banner
                    TempleCard(
                        containerColor = TempleMaroonDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(selectedSection.primaryImageRes),
                                contentDescription = selectedSection.nameTelugu,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${selectedSection.nameTelugu} (${selectedSection.nameEnglish})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedSection.mantraTelugu,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SaffronGlow
                                )
                                Text(
                                    text = selectedSection.descriptionTelugu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftIvory.copy(alpha = 0.88f)
                                )
                            }
                        }

                        val firstStory = selectedSection.relatedStoryIds.firstOrNull()?.let {
                            viewModel.repository.getStoryById(it)
                        }
                        if (firstStory != null) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { viewModel.navigateTo(AppRoute.StoryDetail(firstStory.id)) },
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.AutoStories, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("${firstStory.titleTelugu} చదవండి", color = SoftIvory)
                            }
                        }
                    }
                }

                downloadStatusMessage?.let { msg ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaffronOrange.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SaffronOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepMaroon,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Responsive 2-column grid of strictly matched deity artwork
                val rows = deityImages.chunked(2)
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEachIndexed { colIdx, img ->
                            val absoluteIdx = rowIdx * 2 + colIdx
                            val isFav = "gallery_${img.id}" in favoriteIds
                            val isSaved = img.id in downloadedIds
                            DeityGalleryTile(
                                image = img,
                                isFavorite = isFav,
                                isDownloaded = isSaved,
                                onOpenPreview = { previewStartIndex = absoluteIdx },
                                onToggleFavorite = {
                                    viewModel.toggleFavorite(
                                        itemId = "gallery_${img.id}",
                                        itemType = "wallpaper",
                                        titleTelugu = img.titleTelugu,
                                        subtitleTelugu = img.deityNameTelugu
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Full-Screen Swipeable Preview Overlay
        previewStartIndex?.let { startIdx ->
            if (deityImages.isNotEmpty()) {
                val pagerState = rememberPagerState(
                    initialPage = startIdx.coerceIn(0, deityImages.lastIndex),
                    pageCount = { deityImages.size }
                )
                val currentImg = deityImages[pagerState.currentPage]
                val isFav = "gallery_${currentImg.id}" in favoriteIds
                val isSaved = currentImg.id in downloadedIds

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xF5140405))
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .testTag("deity_gallery_fullscreen_preview")
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val item = deityImages[page]
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 72.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(item.imageRes),
                                contentDescription = item.titleTelugu,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(22.dp))
                            )
                        }
                    }

                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = TempleMaroonDark.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "${currentImg.deityNameTelugu} • ${pagerState.currentPage + 1}/${deityImages.size} • ${currentImg.resolutionLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { previewStartIndex = null },
                            modifier = Modifier
                                .size(48.dp)
                                .background(TempleMaroonDark.copy(alpha = 0.8f), CircleShape)
                                .testTag("close_gallery_preview")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "మూసివేయి", tint = BrightGold)
                        }
                    }

                    // Bottom metadata + actions
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xEE180506))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = currentImg.titleTelugu,
                            style = MaterialTheme.typography.titleLarge,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentImg.captionTelugu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftIvory.copy(alpha = 0.9f)
                        )
                        downloadStatusMessage?.let { status ->
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelMedium,
                                color = SaffronGlow
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (!isDownloading) {
                                        isDownloading = true
                                        downloadStatusMessage = "గ్యాలరీలో సేవ్ అవుతోంది..."
                                        scope.launch {
                                            val result = saveDrawableToDeviceGallery(
                                                context = context,
                                                drawableRes = currentImg.imageRes,
                                                filePrefix = currentImg.deityKey
                                            )
                                            isDownloading = false
                                            result.onSuccess { uriStr ->
                                                viewModel.recordDownloadedWallpaper(
                                                    wallpaperId = currentImg.id,
                                                    titleTelugu = currentImg.titleTelugu,
                                                    deityKey = currentImg.deityKey,
                                                    imageRes = currentImg.imageRes,
                                                    savedUri = uriStr
                                                )
                                                downloadStatusMessage = "చిత్రం గ్యాలరీలో (Pictures/DivyaKathalu) సేవ్ అయింది!"
                                            }.onFailure { err ->
                                                downloadStatusMessage = err.message ?: "సేవ్ చేయడంలో లోపం జరిగింది"
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gallery_download_button")
                            ) {
                                if (isDownloading) {
                                    CircularProgressIndicator(
                                        color = TempleMaroonDark,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSaved) "మళ్ళీ డౌన్‌లోడ్" else "గ్యాలరీలో సేవ్")
                            }

                            IconButton(
                                onClick = {
                                    viewModel.toggleFavorite(
                                        itemId = "gallery_${currentImg.id}",
                                        itemType = "wallpaper",
                                        titleTelugu = currentImg.titleTelugu,
                                        subtitleTelugu = currentImg.deityNameTelugu
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.14f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "ఇష్టమైనది",
                                    tint = if (isFav) SaffronGlow else SoftIvory
                                )
                            }

                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${currentImg.titleTelugu} — ${currentImg.captionTelugu}\n(దివ్య కథలు దేవతా చిత్రమాలిక)"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(intent, "షేర్ చేయండి"))
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.14f), CircleShape)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "షేర్ చేయండి", tint = SoftIvory)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeityGalleryTile(
    image: DeityGalleryImage,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    onOpenPreview: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    TempleCard(
        onClick = onOpenPreview,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.testTag("deity_gallery_tile_${image.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f)
        ) {
            Image(
                painter = painterResource(image.imageRes),
                contentDescription = image.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TempleMaroonDark.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = if (isDownloaded) "ఆఫ్‌లైన్ ✓" else image.resolutionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "ఇష్టమైనది",
                        tint = if (isFavorite) SaffronGlow else SoftIvory
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = image.titleTelugu,
                    style = MaterialTheme.typography.titleSmall,
                    color = SoftIvory,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
