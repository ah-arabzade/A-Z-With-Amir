package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.PersianDigits
import com.example.domain.SkillCategory
import com.example.ui.AppUiState
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.BrightBlue
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MutedSlateBlue
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NearBlack
import com.example.ui.theme.SoftBlue

@Composable
fun ProgressScreen(
    uiState: AppUiState,
    modifier: Modifier = Modifier,
) {
    val levelInfo = PersianDigits.levelFromXp(uiState.profile.totalXp)
    val currentUnit = CurriculumCatalog.getUnit(uiState.unlockedMaxUnitId)
    val totalLessons = uiState.totalLessonsCount.coerceAtLeast(1)
    val completedLessons = uiState.completedLessonsCount
    val courseProgress = completedLessons.toFloat() / totalLessons.toFloat()

    val today = PersianDigits.currentEpochDay()
    val activityMap = uiState.recentActivity.associateBy { it.epochDay }
    val last7Days = (6L downTo 0L).map { offset ->
        val day = today - offset
        val xp = activityMap[day]?.xpEarned ?: 0
        Pair(PersianDigits.persianWeekdayLabel(day), xp)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkNavy, NearBlack))),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = "گزارش پیشرفت",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "نگاهی دقیق به مسیر رشد و مهارت‌های انگلیسی تو",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlateBlue,
                )
            }

            // Level & Total XP Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.2.dp, ElectricBlue.copy(alpha = 0.6f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "سطح ${PersianDigits.format(levelInfo.level)} · ${levelInfo.titleFa}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite,
                                )
                                Text(
                                    text = "مجموع نشان دانش: ${PersianDigits.format(uiState.profile.totalXp)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftBlue,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(NavyBlue, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "سطح کاربر",
                                    tint = SoftBlue,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        GlowProgressBar(progress = levelInfo.progress, height = 10.dp)

                        Text(
                            text = "${PersianDigits.format(levelInfo.currentLevelXp)} از ${PersianDigits.format(levelInfo.nextLevelXp)} نشان دانش تا سطح بعدی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateBlue,
                        )
                    }
                }
            }

            // 2x2 Summary KPI Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${PersianDigits.format(uiState.profile.currentStreak)} روز",
                            label = "ردّ یادگیری فعلی",
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            icon = Icons.Rounded.Timeline,
                            value = "${PersianDigits.format(uiState.profile.longestStreak)} روز",
                            label = "طولانی‌ترین ردّ",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            icon = Icons.Rounded.CheckCircle,
                            value = "${PersianDigits.format(completedLessons)}/${PersianDigits.format(totalLessons)}",
                            label = "گام‌های تکمیل‌شده",
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            icon = Icons.Rounded.School,
                            value = "فصل ${PersianDigits.format(uiState.unlockedMaxUnitId)}",
                            label = currentUnit?.titleFa ?: "فصل جاری",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Overall Course Progress
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "پیشرفت کل دوره",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                            Text(
                                text = "${PersianDigits.format((courseProgress * 100).toInt())}٪",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SoftBlue,
                            )
                        }
                        GlowProgressBar(progress = courseProgress, height = 10.dp)
                    }
                }
            }

            // 7-Day Activity Bar Chart (Custom Canvas)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "نشان دانش در ۷ روز اخیر",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                        )

                        val maxVal = (last7Days.maxOfOrNull { it.second } ?: 0).coerceAtLeast(30)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                        ) {
                            val barCount = last7Days.size
                            val slotWidth = size.width / barCount
                            val barWidth = (slotWidth * 0.44f).coerceAtMost(38f)
                            val maxBarHeight = size.height * 0.85f

                            // Base baseline
                            drawLine(
                                color = NavyBorder,
                                start = Offset(0f, maxBarHeight),
                                end = Offset(size.width, maxBarHeight),
                                strokeWidth = 2f,
                            )

                            last7Days.forEachIndexed { idx, (_, xp) ->
                                val cx = slotWidth * idx + slotWidth / 2f
                                val ratio = (xp.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                val barHeight = if (xp > 0) (ratio * (maxBarHeight - 10f)).coerceAtLeast(12f) else 6f
                                drawRoundRect(
                                    brush = if (xp > 0) {
                                        Brush.verticalGradient(listOf(SoftBlue, ElectricBlue))
                                    } else {
                                        Brush.verticalGradient(listOf(NavyBlue.copy(alpha = 0.55f), NavyBlue.copy(alpha = 0.35f)))
                                    },
                                    topLeft = Offset(cx - barWidth / 2f, maxBarHeight - barHeight),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(10f, 10f),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                        ) {
                            last7Days.forEach { (label, xp) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (xp > 0) CrispWhite else MutedSlateBlue,
                                    )
                                    Text(
                                        text = PersianDigits.format(xp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (xp > 0) SoftBlue else MutedSlateBlue.copy(alpha = 0.6f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Skill Mastery Bars
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "تسلط در مهارت‌ها",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                        )

                        SkillCategory.entries.forEach { category ->
                            val stat = uiState.skillStats[category.id]
                            val ratio = if (stat != null && stat.totalCount > 0) {
                                stat.correctCount.toFloat() / stat.totalCount.toFloat()
                            } else {
                                0f
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = category.labelFa,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IceBlue,
                                    )
                                    Text(
                                        text = if (stat != null && stat.totalCount > 0) {
                                            "${PersianDigits.format((ratio * 100).toInt())}٪ (${PersianDigits.format(stat.correctCount)}/${PersianDigits.format(stat.totalCount)})"
                                        } else {
                                            "هنوز تمرین نشده"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (stat != null && stat.totalCount > 0) SoftBlue else MutedSlateBlue,
                                    )
                                }
                                GlowProgressBar(progress = ratio, height = 7.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = NavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BrightBlue,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CrispWhite,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlateBlue,
                maxLines = 1,
                textAlign = TextAlign.Start,
            )
        }
    }
}
