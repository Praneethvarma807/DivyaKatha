package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppRoute
import com.example.service.AppStrings

data class DevotionalToolItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val route: AppRoute,
    val testTag: String
)

object DevotionalToolsCatalog {
    fun buildAllTools(strings: AppStrings, isTelugu: Boolean): List<DevotionalToolItem> = listOf(
        DevotionalToolItem(
            id = "tool_daily_pooja",
            title = strings.dailyPoojaLabel,
            subtitle = if (isTelugu) "నిత్య పూజ & హారతి" else "Daily Pooja & Aarti",
            icon = Icons.Default.LocalFireDepartment,
            accent = Color(0xFFD84315),
            route = AppRoute.DailyPooja,
            testTag = "quick_daily_pooja"
        ),
        DevotionalToolItem(
            id = "tool_japamala",
            title = strings.japamalaLabel,
            subtitle = if (isTelugu) "108 మంత్ర జపమాల" else "108 Mantra Counter",
            icon = Icons.Default.SelfImprovement,
            accent = Color(0xFFAD1457),
            route = AppRoute.Japamala,
            testTag = "quick_japamala"
        ),
        DevotionalToolItem(
            id = "tool_ai_assistant",
            title = strings.aiAssistantLabel,
            subtitle = if (isTelugu) "Firebase AI భక్తి గురు" else "Firebase AI Guide",
            icon = Icons.Default.AutoAwesome,
            accent = Color(0xFF4527A0),
            route = AppRoute.AiAssistant,
            testTag = "quick_ai_assistant"
        ),
        DevotionalToolItem(
            id = "tool_songs",
            title = strings.navSongs,
            subtitle = if (isTelugu) "18 భక్తి గీతాలు (MP3)" else "18 Devotional Songs",
            icon = Icons.Default.MusicNote,
            accent = Color(0xFFEF6C00),
            route = AppRoute.Songs,
            testTag = "quick_songs"
        ),
        DevotionalToolItem(
            id = "tool_visual_stories",
            title = strings.animatedStoriesLabel,
            subtitle = if (isTelugu) "10 దృశ్య కథలు" else "10 Visual Stories",
            icon = Icons.Default.Movie,
            accent = Color(0xFFC62828),
            route = AppRoute.DrushyaKathaluList,
            testTag = "quick_animated_stories"
        ),
        DevotionalToolItem(
            id = "tool_kids_mode",
            title = strings.kidsModeLabel,
            subtitle = if (isTelugu) "12 బాలల భక్తి కథలు" else "12 Kids Stories",
            icon = Icons.Default.ChildCare,
            accent = Color(0xFF00838F),
            route = AppRoute.KidsMode,
            testTag = "quick_kids_mode"
        ),
        DevotionalToolItem(
            id = "tool_bhakti_sevalu",
            title = if (isTelugu) "భక్తి సేవలు" else "Bhakti Sevalu",
            subtitle = if (isTelugu) "12 సేవా విధానాలు" else "12 Sacred Sevas",
            icon = Icons.Default.VolunteerActivism,
            accent = Color(0xFF6A1B9A),
            route = AppRoute.BhaktiSevaluList,
            testTag = "quick_bhakti_sevalu"
        ),
        DevotionalToolItem(
            id = "tool_panchangam",
            title = strings.panchangamLabel,
            subtitle = strings.festivalCalendarLabel,
            icon = Icons.Default.CalendarMonth,
            accent = Color(0xFF00695C),
            route = AppRoute.Panchangam,
            testTag = "quick_panchangam"
        ),
        DevotionalToolItem(
            id = "tool_temples",
            title = strings.templeExplorerLabel,
            subtitle = if (isTelugu) "31 పుణ్యక్షేత్రాలు" else "31 Sacred Temples",
            icon = Icons.Default.AccountBalance,
            accent = Color(0xFF283593),
            route = AppRoute.TempleExplorer,
            testTag = "quick_temples"
        ),
        DevotionalToolItem(
            id = "tool_deity_gallery",
            title = if (isTelugu) "దేవతా చిత్రాలు" else "Deity Gallery",
            subtitle = if (isTelugu) "9 దేవతల గ్యాలరీ" else "9 Sacred Deities",
            icon = Icons.Default.PhotoLibrary,
            accent = Color(0xFFB71C1C),
            route = AppRoute.DeityGallery(),
            testTag = "quick_deity_gallery"
        ),
        DevotionalToolItem(
            id = "tool_wallpapers",
            title = strings.wallpapersLabel,
            subtitle = if (isTelugu) "12 HD వాల్‌పేపర్లు" else "12 HD Wallpapers",
            icon = Icons.Default.Wallpaper,
            accent = Color(0xFF8E24AA),
            route = AppRoute.Wallpapers,
            testTag = "quick_wallpapers"
        ),
        DevotionalToolItem(
            id = "tool_vratham_tracker",
            title = if (isTelugu) "వ్రతాల ట్రాకర్" else "Vratham Tracker",
            subtitle = if (isTelugu) "వ్రతాలు & ఉపవాసాలు" else "Fasting & Vows",
            icon = Icons.Default.EventAvailable,
            accent = Color(0xFF00796B),
            route = AppRoute.VrathamTracker,
            testTag = "quick_vratham_tracker"
        ),
        DevotionalToolItem(
            id = "tool_prayer_journal",
            title = if (isTelugu) "ప్రార్థన డైరీ" else "Prayer Journal",
            subtitle = if (isTelugu) "వ్యక్తిగత ప్రార్థనలు" else "Daily Reflections",
            icon = Icons.Default.EditNote,
            accent = Color(0xFF5D4037),
            route = AppRoute.PrayerJournal,
            testTag = "quick_prayer_journal"
        ),
        DevotionalToolItem(
            id = "tool_quizzes",
            title = strings.quizzesLabel,
            subtitle = if (isTelugu) "భక్తి జ్ఞాన క్విజ్" else "Devotional Quiz",
            icon = Icons.Default.Quiz,
            accent = Color(0xFF2E7D32),
            route = AppRoute.Quizzes,
            testTag = "quick_quizzes"
        ),
        DevotionalToolItem(
            id = "tool_stories_library",
            title = strings.navStories,
            subtitle = if (isTelugu) "సంపూర్ణ పురాణ కథలు" else "Complete Sacred Epics",
            icon = Icons.Default.AutoStories,
            accent = Color(0xFF8D4E00),
            route = AppRoute.Stories(),
            testTag = "quick_stories_library"
        )
    )
}

/**
 * Devotional Tools section with same-screen "See All" / "Show Less" toggle.
 * Never navigates away to a separate page when expanding — reveals ALL devotional tools
 * in a clean responsive 2-column (or 3-column on tablets) grid right on the same HomeScreen.
 */
@Composable
fun DevotionalToolsSection(
    strings: AppStrings,
    isTelugu: Boolean,
    onToolClick: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTools = remember(strings, isTelugu) {
        DevotionalToolsCatalog.buildAllTools(strings, isTelugu)
    }
    var showAllExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            titleTelugu = if (isTelugu) "భక్తి సాధనాలు (${allTools.size})" else "Devotional Tools (${allTools.size})",
            actionLabelTelugu = when {
                showAllExpanded && isTelugu -> "తగ్గించు"
                showAllExpanded -> "Show Less"
                isTelugu -> "అన్నీ చూడండి"
                else -> "See All"
            },
            onActionClick = { showAllExpanded = !showAllExpanded },
            modifier = Modifier.testTag("devotional_tools_see_all_button")
        )

        AnimatedContent(targetState = showAllExpanded, label = "devotional_tools_expand") { expanded ->
            if (!expanded) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(allTools.take(6), key = { it.id }) { tool ->
                        DevotionalToolCard(
                            tool = tool,
                            onClick = { onToolClick(tool.route) },
                            modifier = Modifier.width(142.dp)
                        )
                    }
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("devotional_tools_expanded_grid")
                ) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    val rows = allTools.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { tool ->
                                    DevotionalToolCard(
                                        tool = tool,
                                        onClick = { onToolClick(tool.route) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DevotionalToolCard(
    tool: DevotionalToolItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TempleCard(
        modifier = modifier.testTag(tool.testTag),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = tool.accent.copy(alpha = 0.14f),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(tool.icon, contentDescription = tool.title, tint = tool.accent)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = tool.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = tool.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
