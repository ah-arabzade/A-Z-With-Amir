package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.MascotMood
import com.example.domain.PersianDigits
import com.example.domain.SkillCategory
import com.example.ui.AppUiState
import com.example.ui.components.LtrText
import com.example.ui.components.MascotImage
import com.example.ui.components.PrimaryNavyButton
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
fun PracticeScreen(
    uiState: AppUiState,
    onStartSmartReview: () -> Unit,
    onStartCategoryDrill: (SkillCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pending = uiState.pendingReviews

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
                    text = "تمرین و مرور هوشمند",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "کلماتی را که نیاز به تمرین بیشتر دارند اینجا تثبیت کن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlateBlue,
                )
            }

            // Hero Smart Review Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.2.dp, ElectricBlue.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            MascotImage(
                                mood = MascotMood.ENCOURAGE_REVIEW,
                                size = 76.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "مرور هوشمند",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (pending.isEmpty()) {
                                        "الان هیچ خطایی در صف مرور نداری! می‌توانی یک تمرین سریع واژگان شروع کنی."
                                    } else {
                                        "${PersianDigits.format(pending.size)} عبارت آمادهٔ مرور دوباره هستند تا کاملاً در ذهنت تثبیت شوند."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceBlue.copy(alpha = 0.9f),
                                )
                            }
                        }

                        PrimaryNavyButton(
                            text = if (pending.isEmpty()) "شروع مرور سریع واژگان" else "شروع جلسهٔ مرور هوشمند",
                            onClick = onStartSmartReview,
                            icon = if (pending.isEmpty()) Icons.Rounded.PlayArrow else Icons.Rounded.Autorenew,
                            modifier = Modifier.testTag("start_smart_review_button"),
                        )
                    }
                }
            }

            // Skill Drills Header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تمرین مهارتی هدفمند",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CrispWhite,
                )
            }

            items(SkillCategory.entries, key = { it.id }) { category ->
                val stat = uiState.skillStats[category.id]
                val accuracy = if (stat != null && stat.totalCount > 0) {
                    (stat.correctCount * 100) / stat.totalCount
                } else {
                    0
                }
                val icon: ImageVector = when (category) {
                    SkillCategory.VOCAB -> Icons.Rounded.MenuBook
                    SkillCategory.TRANSLATION -> Icons.Rounded.Translate
                    SkillCategory.LISTENING -> Icons.Rounded.Headphones
                    SkillCategory.SPEAKING -> Icons.Rounded.Mic
                    SkillCategory.GRAMMAR -> Icons.Rounded.TextFields
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drill_card_${category.id}")
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onStartCategoryDrill(category) },
                    color = NavyCard.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(NavyBlue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = category.labelFa,
                                tint = SoftBlue,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.labelFa,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                            Text(
                                text = category.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateBlue,
                            )
                        }
                        Surface(
                            color = DarkNavy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.7f)),
                        ) {
                            Text(
                                text = if (stat != null && stat.totalCount > 0) {
                                    "${PersianDigits.format(accuracy)}٪"
                                } else {
                                    "شروع"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrightBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Pending Review Queue preview items
            if (pending.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "عبارات داخل صف مرور (${PersianDigits.format(pending.size)})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CrispWhite,
                    )
                }

                items(pending.take(10), key = { it.exerciseId }) { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NavyCard.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.8f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                LtrText(
                                    text = item.englishText,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SoftBlue,
                                    textAlign = TextAlign.Start,
                                )
                                Text(
                                    text = item.persianText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceBlue,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MutedSlateBlue,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${PersianDigits.format(item.wrongCount)} بار",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlateBlue,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
