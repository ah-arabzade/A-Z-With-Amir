package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.MascotMood
import com.example.domain.PersianDigits
import com.example.ui.components.LtrText
import com.example.ui.components.MascotImage
import com.example.ui.components.PrimaryNavyButton
import com.example.ui.theme.BrightBlue
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MutedSlateBlue
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NearBlack
import com.example.ui.theme.SoftBlue
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinishOnboarding: (dailyGoalMinutes: Int) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var selectedGoal by rememberSaveable { mutableIntStateOf(10) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkNavy, NearBlack, DeepBlack),
                ),
            )
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with skip button on pages 0..1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = SoftBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "آموزش زبان با امیر",
                        style = MaterialTheme.typography.titleSmall,
                        color = IceBlue,
                    )
                }

                if (pagerState.currentPage < 2) {
                    TextButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(2) }
                        },
                        modifier = Modifier.testTag("onboarding_skip_button"),
                    ) {
                        Text(
                            text = "رد شدن",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedSlateBlue,
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { page ->
                when (page) {
                    0 -> OnboardingWelcomePage()
                    1 -> OnboardingMethodPage()
                    else -> OnboardingGoalPage(
                        selectedGoal = selectedGoal,
                        onSelectGoal = { selectedGoal = it },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Page indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(3) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 8.dp,
                        animationSpec = spring(),
                        label = "dot_width",
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) ElectricBlue else NavyBorder,
                        label = "dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (pagerState.currentPage < 2) {
                PrimaryNavyButton(
                    text = "ادامه",
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.testTag("onboarding_next_button"),
                )
            } else {
                PrimaryNavyButton(
                    text = "شروع یادگیری",
                    onClick = { onFinishOnboarding(selectedGoal) },
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.testTag("onboarding_start_button"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun OnboardingWelcomePage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(216.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(ElectricBlue.copy(alpha = 0.25f), DarkNavy.copy(alpha = 0f)),
                        ),
                    ),
            )
            MascotImage(
                mood = MascotMood.WELCOME,
                size = 188.dp,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Surface(
            color = NavyBlue.copy(alpha = 0.65f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, SoftBlue.copy(alpha = 0.3f)),
        ) {
            LtrText(
                text = "A-Z with Amir",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = SoftBlue,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "به آموزش زبان با امیر خوش آمدی",
            style = MaterialTheme.typography.displaySmall,
            color = CrispWhite,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "من آقای جغد عینکی امیر هستم؛ همراه آرام و دقیق تو در مسیر یادگیری انگلیسی از الفبا تا مکالمهٔ روزمره، کاملاً آفلاین و بدون نیاز به ثبت‌نام.",
            style = MaterialTheme.typography.bodyLarge,
            color = IceBlue.copy(alpha = 0.88f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun OnboardingMethodPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MascotImage(
            mood = MascotMood.THINKING,
            size = 164.dp,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "گام‌های کوتاه، پیشرفت ماندگار",
            style = MaterialTheme.typography.headlineMedium,
            color = CrispWhite,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "تنها چند دقیقه در روز کافی است تا با تمرین‌های متنوع و مرور هوشمند، انگلیسی را طبیعی و بدون استرس یاد بگیری.",
            style = MaterialTheme.typography.bodyLarge,
            color = IceBlue.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureRowCard(
                icon = Icons.Rounded.TrendingUp,
                title = "۱۲ فصل و ۱۰۴ گام ساختاریافته",
                subtitle = "از حروف صدادار تا مکالمات واقعی سفر و کار",
            )
            FeatureRowCard(
                icon = Icons.Rounded.Schedule,
                title = "مرور هوشمند اشتباه‌ها",
                subtitle = "واژه‌های چالش‌برانگیز خودکار به صف مرور برمی‌گردند",
            )
            FeatureRowCard(
                icon = Icons.Rounded.School,
                title = "کاملاً آفلاین و روی دستگاه شما",
                subtitle = "تمام پیشرفت، نشان دانش و افتخارات محلی ذخیره می‌شود",
            )
        }
    }
}

@Composable
private fun FeatureRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = NavyCard.copy(alpha = 0.85f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.8f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyBlue),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SoftBlue,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CrispWhite,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlateBlue,
                )
            }
        }
    }
}

@Composable
private fun OnboardingGoalPage(
    selectedGoal: Int,
    onSelectGoal: (Int) -> Unit,
) {
    val goals = listOf(
        Triple(5, "شروع آرام", "مناسب روزهای شلوغ و ساخت عادت"),
        Triple(10, "ریتم متعادل", "پیشنهاد آقای جغد عینکی امیر"),
        Triple(15, "پیشرفت سریع", "مناسب تمرکز عمیق و یادگیری پیوسته"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MascotImage(
            mood = MascotMood.CELEBRATE,
            size = 152.dp,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "هدف روزانه‌ات را انتخاب کن",
            style = MaterialTheme.typography.headlineMedium,
            color = CrispWhite,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "هر زمان که بخواهی می‌توانی از بخش تنظیمات این زمان را تغییر دهی.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlateBlue,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            goals.forEach { (minutes, label, hint) ->
                val isSelected = selectedGoal == minutes
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_option_$minutes")
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectGoal(minutes) },
                    color = if (isSelected) NavyBlue else NavyCard.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) BrightBlue else NavyBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispWhite,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) SoftBlue else MutedSlateBlue,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "${PersianDigits.format(minutes)} دقیقه",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) CrispWhite else IceBlue,
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "انتخاب شده",
                                    tint = SoftBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
