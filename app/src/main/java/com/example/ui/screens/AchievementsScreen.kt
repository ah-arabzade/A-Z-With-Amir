package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.AchievementDef
import com.example.domain.MascotMood
import com.example.domain.PersianDigits
import com.example.ui.AppUiState
import com.example.ui.components.GlowProgressBar
import com.example.ui.components.MascotImage
import com.example.ui.theme.BrightBlue
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DimSlateBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MutedSlateBlue
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NearBlack
import com.example.ui.theme.SoftBlue

@Composable
fun AchievementsScreen(
    uiState: AppUiState,
    modifier: Modifier = Modifier,
) {
    val allDefs = CurriculumCatalog.achievements
    val unlockedCount = allDefs.count { uiState.unlockedAchievements[it.id]?.unlocked == true }
    val completedLessons = uiState.completedLessonsCount
    val unit1Done = uiState.lessonProgressMap.values.count { it.unitId == 1 && it.completed }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkNavy, NearBlack))),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "افتخارات من",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NavyCard,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            MascotImage(
                                mood = if (unlockedCount > 0) MascotMood.CELEBRATE else MascotMood.WELCOME,
                                size = 72.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${PersianDigits.format(unlockedCount)} از ${PersianDigits.format(allDefs.size)} نشان افتخار",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CrispWhite,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (unlockedCount == 0) {
                                        "با تکمیل اولین گام، اولین نشان افتخار خودت را روشن کن."
                                    } else {
                                        "مسیر یادگیری‌ات درخشان است؛ هر گام یک افتخار تازه می‌سازد."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateBlue,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                GlowProgressBar(
                                    progress = unlockedCount.toFloat() / allDefs.size.toFloat(),
                                    height = 8.dp,
                                )
                            }
                        }
                    }
                }
            }

            items(allDefs, key = { it.id }) { def ->
                val unlocked = uiState.unlockedAchievements[def.id]?.unlocked == true
                val currentVal = when (def.category) {
                    "lessons" -> completedLessons
                    "unit1" -> unit1Done
                    "streak" -> uiState.profile.longestStreak
                    "xp" -> uiState.profile.totalXp
                    "perfect" -> uiState.profile.perfectLessonsCount
                    "reviews" -> uiState.profile.reviewsCompletedCount
                    "pronunciation" -> uiState.profile.pronunciationAttemptsCount
                    else -> 0
                }.coerceAtMost(def.targetValue)

                AchievementBadgeCard(
                    def = def,
                    currentValue = currentVal,
                    unlocked = unlocked,
                )
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(
    def: AchievementDef,
    currentValue: Int,
    unlocked: Boolean,
) {
    val icon: ImageVector = when (def.iconKey) {
        "rocket" -> Icons.Rounded.RocketLaunch
        "stairs" -> Icons.Rounded.Stairs
        "school" -> Icons.Rounded.School
        "explore" -> Icons.Rounded.Explore
        "local_fire_department" -> Icons.Rounded.LocalFireDepartment
        "bolt" -> Icons.Rounded.Bolt
        "auto_awesome" -> Icons.Rounded.AutoAwesome
        "workspace_premium" -> Icons.Rounded.WorkspacePremium
        "verified" -> Icons.Rounded.Verified
        "psychology" -> Icons.Rounded.Psychology
        "autorenew" -> Icons.Rounded.Autorenew
        "record_voice_over" -> Icons.Rounded.RecordVoiceOver
        else -> Icons.Rounded.WorkspacePremium
    }
    val progress = (currentValue.toFloat() / def.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (unlocked) NavyBlue.copy(alpha = 0.78f) else NavySurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (unlocked) 1.5.dp else 1.dp,
            color = if (unlocked) SoftBlue.copy(alpha = 0.8f) else NavyBorder.copy(alpha = 0.65f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) {
                            Brush.linearGradient(listOf(ElectricBlue, BrightBlue))
                        } else {
                            Brush.linearGradient(listOf(NavyCard, DarkNavy))
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (unlocked) icon else Icons.Rounded.Lock,
                    contentDescription = def.titleFa,
                    tint = if (unlocked) CrispWhite else DimSlateBlue,
                    modifier = Modifier.size(28.dp),
                )
            }

            Text(
                text = def.titleFa,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (unlocked) CrispWhite else IceBlue.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )

            Text(
                text = def.descriptionFa,
                style = MaterialTheme.typography.bodySmall,
                color = if (unlocked) IceBlue.copy(alpha = 0.85f) else MutedSlateBlue,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
            )

            GlowProgressBar(
                progress = progress,
                height = 6.dp,
                trackColor = DarkNavy.copy(alpha = 0.8f),
            )

            Text(
                text = if (unlocked) {
                    "دریافت شده"
                } else {
                    "${PersianDigits.format(currentValue)} / ${PersianDigits.format(def.targetValue)}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (unlocked) SoftBlue else DimSlateBlue,
            )
        }
    }
}
