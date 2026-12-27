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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.AppUiState
import com.example.ui.components.LtrText
import com.example.ui.components.MascotImage
import com.example.ui.theme.BrightBlue
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GentleErrorBorder
import com.example.ui.theme.GentleErrorSurface
import com.example.ui.theme.GentleErrorText
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MutedSlateBlue
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NearBlack
import com.example.ui.theme.SoftBlue

@Composable
fun SettingsScreen(
    uiState: AppUiState,
    onUpdateDailyGoal: (Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onResetAllProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }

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
                    text = "تنظیمات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تنظیمات محلی روی دستگاه شما ذخیره می‌شوند.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlateBlue,
                )
            }

            // Brand / Mascot Card
            item {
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
                        MascotImage(mood = MascotMood.WELCOME, size = 68.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "آموزش زبان با امیر",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                            LtrText(
                                text = "A-Z with Amir · Professor Hoo",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftBlue,
                                textAlign = TextAlign.Start,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = BrightBlue,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "۱۰۰٪ آفلاین · بدون حساب کاربری",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceBlue.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }

            // Daily Goal Card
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = SoftBlue,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "هدف یادگیری روزانه",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf(5, 10, 15).forEach { minutes ->
                                val selected = uiState.profile.dailyGoalMinutes == minutes
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("settings_goal_$minutes")
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onUpdateDailyGoal(minutes) },
                                    color = if (selected) ElectricBlue else DarkNavy,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) SoftBlue else NavyBorder,
                                    ),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${PersianDigits.format(minutes)} دقیقه",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) CrispWhite else IceBlue,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Preferences Toggles
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                    ) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.VolumeUp,
                            title = "پخش صدای تلفظ (TTS)",
                            subtitle = "خواندن انگلیسی واژه‌ها و جمله‌ها با صوت دستگاه",
                            checked = uiState.profile.soundEnabled,
                            onCheckedChange = onToggleSound,
                            testTag = "switch_sound",
                        )
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Vibration,
                            title = "بازخورد لمسی (لرزش ملایم)",
                            subtitle = "لرزش ظریف هنگام پاسخ درست یا اشتباه",
                            checked = uiState.profile.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            testTag = "switch_haptics",
                        )
                    }
                }
            }

            // Info Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = SoftBlue,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "تمام داده‌های شما شامل گام‌های تکمیل‌شده، نشان دانش، ردّ یادگیری، افتخارات و صف مرور فقط روی همین گوشی ذخیره می‌شوند و هیچ اطلاعاتی به اینترنت ارسال نمی‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlateBlue,
                        )
                    }
                }
            }

            // Reset All Learning Progress
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_progress_button")
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showResetDialog = true },
                    color = GentleErrorSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GentleErrorBorder.copy(alpha = 0.75f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = "بازنشانی پیشرفت",
                            tint = GentleErrorBorder,
                            modifier = Modifier.size(24.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "بازنشانی کامل پیشرفت یادگیری",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GentleErrorText,
                            )
                            Text(
                                text = "پاک کردن تمام گام‌ها، افتخارات و بازگشت به صفحه خوشامدگویی",
                                style = MaterialTheme.typography.bodySmall,
                                color = GentleErrorText.copy(alpha = 0.75f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = DarkNavy,
            titleContentColor = CrispWhite,
            textContentColor = IceBlue,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = GentleErrorBorder,
                )
            },
            title = {
                Text(
                    text = "بازنشانی کامل پیشرفت یادگیری؟",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = "با تایید این گزینه، همهٔ گام‌های تکمیل‌شده، نشان دانش، ردّ یادگیری، نشان‌های افتخار، صف مرور و تنظیمات حذف می‌شوند و برنامه از ابتدا شروع می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetAllProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = GentleErrorBorder),
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text(
                        text = "بله، بازنشانی شود",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = SoftBlue),
                    modifier = Modifier.testTag("cancel_reset_button"),
                ) {
                    Text(
                        text = "انصراف",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NavyBlue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SoftBlue,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CrispWhite,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlateBlue,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = CrispWhite,
                checkedTrackColor = ElectricBlue,
                uncheckedThumbColor = MutedSlateBlue,
                uncheckedTrackColor = DarkNavy,
                uncheckedBorderColor = NavyBorder,
            ),
        )
    }
}
