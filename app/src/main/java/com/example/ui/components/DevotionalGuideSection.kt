package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.ui.theme.SaffronOrange

data class DevotionalGuideItem(
    val id: String,
    val titleTelugu: String,
    val titleEnglish: String,
    val descriptionTelugu: String,
    val descriptionEnglish: String,
    val badgeTelugu: String,
    val badgeEnglish: String,
    val icon: ImageVector,
    val accent: Color,
    val route: AppRoute
)

object DevotionalGuideCatalog {
    val allGuides: List<DevotionalGuideItem> = listOf(
        DevotionalGuideItem(
            id = "guide_nitya_pooja",
            titleTelugu = "నిత్య పూజా విధానం",
            titleEnglish = "Daily Nitya Pooja Guide",
            descriptionTelugu = "ఉదయం దీపారాధన, గణపతి ప్రార్థన, నైవేద్యం మరియు హారతి క్రమబద్ధ విధానం.",
            descriptionEnglish = "Step-by-step morning lamp lighting, Sankalpam, offerings, and Mangala Aarti.",
            badgeTelugu = "పూజా క్రమం",
            badgeEnglish = "Pooja Guide",
            icon = Icons.Default.LocalFireDepartment,
            accent = Color(0xFFD84315),
            route = AppRoute.DailyPooja
        ),
        DevotionalGuideItem(
            id = "guide_bhakti_sevalu",
            titleTelugu = "భక్తి సేవలు & ఆరాధన",
            titleEnglish = "Bhakti Sevalu & Archana Guide",
            descriptionTelugu = "సుప్రభాతం, అభిషేకం, అర్చన, సహస్రనామ పారాయణం మరియు 12 భక్తి సేవల వివరములు.",
            descriptionEnglish = "Complete guide to 12 traditional temple & home sevas with mantras and audio.",
            badgeTelugu = "12 సేవలు",
            badgeEnglish = "12 Sevas",
            icon = Icons.Default.VolunteerActivism,
            accent = Color(0xFF6A1B9A),
            route = AppRoute.BhaktiSevaluList
        ),
        DevotionalGuideItem(
            id = "guide_sadhanai",
            titleTelugu = "ఆధ్యాత్మిక సాధన మార్గం",
            titleEnglish = "Daily Sadhanai Practices",
            descriptionTelugu = "ధ్యానం, ప్రాణాయామం, మంత్ర స్మరణ మరియు భగవన్నామ సంకీర్తన దైనందిన సాధనలు.",
            descriptionEnglish = "Structured meditation, pranayama, nama smarana, and daily devotional routines.",
            badgeTelugu = "సాధన",
            badgeEnglish = "Sadhanai",
            icon = Icons.Default.SelfImprovement,
            accent = Color(0xFFAD1457),
            route = AppRoute.SadhanaiAll
        ),
        DevotionalGuideItem(
            id = "guide_japamala",
            titleTelugu = "మంత్ర జపమాల విధానం (108)",
            titleEnglish = "108 Mantra Japamala Guide",
            descriptionTelugu = "గాయత్రీ, పంచాక్షరి, అష్టాక్షరి, రామనామ జపం 108 పూసలతో ఏకాగ్రతతో చేసే విధానం.",
            descriptionEnglish = "How to chant Gayatri, Panchakshari, and Rama Nama using the 108-bead Japamala.",
            badgeTelugu = "108 మాల",
            badgeEnglish = "108 Mala",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF8E24AA),
            route = AppRoute.Japamala
        ),
        DevotionalGuideItem(
            id = "guide_panchangam",
            titleTelugu = "తెలుగు పంచాంగం & ముహూర్తాలు",
            titleEnglish = "Telugu Panchangam & Muhurtham",
            descriptionTelugu = "తిథి, నక్షత్రం, రాహుకాలం, యమగండం, అభిజిత్ ముహూర్తం మరియు పండుగల విశిష్టత.",
            descriptionEnglish = "Understand daily Tithi, Nakshatram, Rahukalam, auspicious timings, and festivals.",
            badgeTelugu = "పంచాంగం",
            badgeEnglish = "Panchangam",
            icon = Icons.Default.CalendarMonth,
            accent = Color(0xFF00695C),
            route = AppRoute.Panchangam
        ),
        DevotionalGuideItem(
            id = "guide_vratham",
            titleTelugu = "వ్రతాలు & ఏకాదశి నియమాలు",
            titleEnglish = "Vratham & Ekadasi Fasting Guide",
            descriptionTelugu = "ఏకాదశి, ప్రదోషం, శ్రావణ శుక్రవారం, సత్యనారాయణ వ్రత నియమాలు మరియు సంకల్పం.",
            descriptionEnglish = "Track Ekadasi, Pradosham, and traditional vrathams with observance guidelines.",
            badgeTelugu = "వ్రత నియమం",
            badgeEnglish = "Vratham",
            icon = Icons.Default.EventAvailable,
            accent = Color(0xFF00796B),
            route = AppRoute.VrathamTracker
        ),
        DevotionalGuideItem(
            id = "guide_temples",
            titleTelugu = "పుణ్యక్షేత్ర దర్శన మార్గదర్శి",
            titleEnglish = "Sacred Temple Darshan Guide",
            descriptionTelugu = "తిరుమల, శ్రీశైలం, భద్రాచలం, కాశీ సహా 31 పుణ్యక్షేత్రాల స్థలపురాణం మరియు దర్శన వేళలు.",
            descriptionEnglish = "History, significance, timings, and travel directions for 31 sacred temples.",
            badgeTelugu = "31 ఆలయాలు",
            badgeEnglish = "31 Temples",
            icon = Icons.Default.AccountBalance,
            accent = Color(0xFF283593),
            route = AppRoute.TempleExplorer
        ),
        DevotionalGuideItem(
            id = "guide_balala_bhakti",
            titleTelugu = "బాలల భక్తి & సంస్కార కథలు",
            titleEnglish = "Kids Devotional Learning Guide",
            descriptionTelugu = "పిల్లలకు రామాయణం, బాలకృష్ణ లీలలు, భక్త ప్రహ్లాదుడు మరియు నీతి కథల బోధన.",
            descriptionEnglish = "Introduce children to timeless values through 12 illustrated Telugu stories.",
            badgeTelugu = "బాలల భక్తి",
            badgeEnglish = "Kids Guide",
            icon = Icons.Default.ChildCare,
            accent = Color(0xFF00838F),
            route = AppRoute.KidsMode
        ),
        DevotionalGuideItem(
            id = "guide_epics",
            titleTelugu = "పురాణ & ఇతిహాస పారాయణ క్రమం",
            titleEnglish = "Ramayanam & Epics Study Guide",
            descriptionTelugu = "రామాయణం, భాగవతం, భగవద్గీత మరియు హనుమాన్ చరిత్ర అధ్యాయాల వారీగా చదివే క్రమం.",
            descriptionEnglish = "Read and listen chapter-by-chapter across Ramayanam, Bhagavatam, and Gita.",
            badgeTelugu = "పారాయణం",
            badgeEnglish = "Epics Guide",
            icon = Icons.Default.AutoStories,
            accent = Color(0xFF8D4E00),
            route = AppRoute.Stories()
        ),
        DevotionalGuideItem(
            id = "guide_ai_guru",
            titleTelugu = "AI ఆధ్యాత్మిక సందేహ నివృత్తి",
            titleEnglish = "Firebase AI Spiritual Guide",
            descriptionTelugu = "శ్లోకాల అర్థాలు, ధర్మ సందేహాలు, పురాణ కథల వివరణ కోసం ప్రత్యక్ష Firebase AI సహాయం.",
            descriptionEnglish = "Ask live spiritual, scripture, mantra, and dharma questions via Firebase AI.",
            badgeTelugu = "Firebase AI",
            badgeEnglish = "Live AI",
            icon = Icons.Default.AutoAwesome,
            accent = Color(0xFF4527A0),
            route = AppRoute.AiAssistant
        )
    )
}

/**
 * Devotional Guide section with same-screen "See All" / "Show Less" toggle.
 * Expands all 10 devotional guides right on the same HomeScreen with Telugu descriptions
 * and direct navigation to every guide.
 */
@Composable
fun DevotionalGuideSection(
    isTelugu: Boolean,
    onGuideClick: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val allGuides = DevotionalGuideCatalog.allGuides
    var showAllExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            titleTelugu = if (isTelugu) "భక్తి మార్గదర్శి (${allGuides.size})" else "Devotional Guide (${allGuides.size})",
            actionLabelTelugu = when {
                showAllExpanded && isTelugu -> "తగ్గించు"
                showAllExpanded -> "Show Less"
                isTelugu -> "అన్నీ చూడండి"
                else -> "See All"
            },
            onActionClick = { showAllExpanded = !showAllExpanded },
            modifier = Modifier.testTag("devotional_guide_see_all_button")
        )

        AnimatedContent(targetState = showAllExpanded, label = "devotional_guide_expand") { expanded ->
            val visibleGuides = if (expanded) allGuides else allGuides.take(3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag(if (expanded) "devotional_guide_expanded_list" else "devotional_guide_preview_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                visibleGuides.forEach { guide ->
                    TempleCard(
                        onClick = { onGuideClick(guide.route) },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("devotional_guide_card_${guide.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = guide.accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(guide.icon, contentDescription = guide.titleTelugu, tint = guide.accent)
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isTelugu) guide.titleTelugu else guide.titleEnglish,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = guide.accent.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (isTelugu) guide.badgeTelugu else guide.badgeEnglish,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = guide.accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isTelugu) guide.descriptionTelugu else "${guide.descriptionEnglish} (${guide.titleTelugu})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = SaffronOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
