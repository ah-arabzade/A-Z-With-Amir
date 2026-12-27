package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.LessonNodeUi
import com.example.domain.LessonStatus
import com.example.domain.MascotMood
import com.example.domain.PersianDigits
import com.example.domain.UnitData
import com.example.ui.AppUiState
import com.example.ui.components.GlowProgressBar
import com.example.ui.components.LtrText
import com.example.ui.components.MascotImage
import com.example.ui.components.PrimaryNavyButton
import com.example.ui.components.StatBadgePill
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePathScreen(
    uiState: AppUiState,
    onNodeClick: (LessonNodeUi) -> Unit,
    onDismissPreview: () -> Unit,
    onStartLesson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val currentLesson = uiState.currentActiveLesson
    val goalMinutes = uiState.profile.dailyGoalMinutes.coerceAtLeast(1)
    val todayMinutes = uiState.profile.todayMinutes
    val dailyGoalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val levelInfo = PersianDigits.levelFromXp(uiState.profile.totalXp)

    val allUnits = CurriculumCatalog.allUnits

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkNavy, NearBlack))),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Compact Top Stats Bar
            item(key = "top_stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MascotImage(
                            mood = if (todayMinutes >= goalMinutes) MascotMood.CELEBRATE else MascotMood.WELCOME,
                            size = 48.dp,
                        )
                        Column {
                            Text(
                                text = "آموزش زبان با امیر",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                            Text(
                                text = "سطح ${PersianDigits.format(levelInfo.level)} · ${levelInfo.titleFa}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftBlue,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBadgePill(
                            icon = Icons.Rounded.LocalFireDepartment,
                            valueText = PersianDigits.format(uiState.profile.currentStreak),
                            labelText = "ردّ یادگیری",
                            accent = BrightBlue,
                        )
                        StatBadgePill(
                            icon = Icons.Rounded.AutoAwesome,
                            valueText = PersianDigits.format(uiState.profile.totalXp),
                            labelText = "نشان دانش",
                            accent = SoftBlue,
                        )
                    }
                }
            }

            // Daily Goal + Continue Current Lesson Card
            item(key = "daily_goal_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (todayMinutes >= goalMinutes) {
                                        "هدف روزانه کامل شد!"
                                    } else {
                                        "هدف امروز: ${PersianDigits.format(goalMinutes)} دقیقه"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CrispWhite,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${PersianDigits.format(todayMinutes)} دقیقه تمرین شده · ${PersianDigits.format(uiState.profile.todayXp)} نشان دانش امروز",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateBlue,
                                )
                            }
                            Surface(
                                color = NavyBlue,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "${PersianDigits.format((dailyGoalProgress * 100).toInt())}٪",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SoftBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        GlowProgressBar(progress = dailyGoalProgress, height = 9.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PrimaryNavyButton(
                                text = "ادامه گام: ${currentLesson.titleFa}",
                                onClick = { onStartLesson(currentLesson.id) },
                                icon = Icons.Rounded.PlayArrow,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("continue_current_lesson_button"),
                            )
                        }
                    }
                }
            }

            // Course overview strip
            item(key = "course_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "مسیر ۱۲ فصل یادگیری",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CrispWhite,
                    )
                    Text(
                        text = "${PersianDigits.format(uiState.completedLessonsCount)} از ${PersianDigits.format(uiState.totalLessonsCount)} گام",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftBlue,
                    )
                }
            }

            // Unit Milestones & Winding Connected Learning Path
            items(allUnits, key = { "unit_${it.id}" }) { unit ->
                val nodes = uiState.buildNodesForUnit(unit.id)
                val completedInUnit = nodes.count { it.status == LessonStatus.COMPLETED }
                val isUnitUnlocked = nodes.any { it.status != LessonStatus.LOCKED }

                UnitSectionBlock(
                    unit = unit,
                    nodes = nodes,
                    completedCount = completedInUnit,
                    isUnlocked = isUnitUnlocked,
                    onNodeClick = onNodeClick,
                )
            }

            item(key = "scroll_top_footer") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            scope.launch { listState.animateScrollToItem(0) }
                        },
                    color = NavySurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = SoftBlue,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "بازگشت به ابتدای مسیر",
                            style = MaterialTheme.typography.titleSmall,
                            color = IceBlue,
                        )
                    }
                }
            }
        }

        // Modal Bottom Sheet for Lesson Preview
        val preview = uiState.selectedLessonForPreview
        if (preview != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissPreview,
                sheetState = sheetState,
                containerColor = DarkNavy,
                contentColor = CrispWhite,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(NavyBorder),
                    )
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .padding(bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MascotImage(
                        mood = if (preview.status == LessonStatus.COMPLETED) MascotMood.CELEBRATE else MascotMood.THINKING,
                        size = 86.dp,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "فصل ${PersianDigits.format(preview.spec.unitId)} · گام ${PersianDigits.format(preview.spec.orderInUnit)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftBlue,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preview.spec.titleFa,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CrispWhite,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = preview.spec.subtitleFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlateBlue,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "+${PersianDigits.format(preview.spec.xpReward)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SoftBlue,
                                )
                                Text(
                                    text = "نشان دانش",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateBlue,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${PersianDigits.format(9)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CrispWhite,
                                )
                                Text(
                                    text = "تمرین تعاملی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateBlue,
                                )
                            }
                            if (preview.bestAccuracy > 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${PersianDigits.format(preview.bestAccuracy)}٪",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrightBlue,
                                    )
                                    Text(
                                        text = "بهترین دقت",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlateBlue,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    PrimaryNavyButton(
                        text = if (preview.status == LessonStatus.COMPLETED) "مرور دوبارهٔ این گام" else "شروع گام",
                        onClick = { onStartLesson(preview.spec.id) },
                        icon = Icons.Rounded.PlayArrow,
                        modifier = Modifier.testTag("start_selected_lesson_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitSectionBlock(
    unit: UnitData,
    nodes: List<LessonNodeUi>,
    completedCount: Int,
    isUnlocked: Boolean,
    onNodeClick: (LessonNodeUi) -> Unit,
) {
    val unitProgress = if (nodes.isNotEmpty()) completedCount.toFloat() / nodes.size.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Unit Milestone Header Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (isUnlocked) NavyBlue.copy(alpha = 0.72f) else NavySurface.copy(alpha = 0.78f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(
                width = 1.2.dp,
                color = if (isUnlocked) ElectricBlue.copy(alpha = 0.7f) else NavyBorder.copy(alpha = 0.6f),
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isUnlocked) ElectricBlue else NavyCard),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = PersianDigits.format(unit.id),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isUnlocked) CrispWhite else DimSlateBlue,
                            )
                        }
                        Column {
                            Text(
                                text = unit.titleFa,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isUnlocked) CrispWhite else IceBlue.copy(alpha = 0.6f),
                            )
                            LtrText(
                                text = unit.englishSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlocked) SoftBlue else DimSlateBlue,
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                    Surface(
                        color = DarkNavy.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "${PersianDigits.format(completedCount)}/${PersianDigits.format(nodes.size)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (completedCount == nodes.size) SoftBlue else MutedSlateBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = unit.descriptionFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUnlocked) IceBlue.copy(alpha = 0.85f) else DimSlateBlue,
                )
                GlowProgressBar(
                    progress = unitProgress,
                    height = 6.dp,
                    trackColor = DarkNavy.copy(alpha = 0.7f),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Winding Connected Nodes
        val offsets = listOf(0.0f, 0.24f, 0.36f, 0.22f, 0.0f, -0.22f, -0.36f, -0.22f, 0.0f)
        nodes.forEachIndexed { idx, node ->
            val currentBias = offsets[idx % offsets.size]
            val nextBias = if (idx < nodes.lastIndex) offsets[(idx + 1) % offsets.size] else 0f

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
            ) {
                // Connecting path curve
                if (idx < nodes.lastIndex) {
                    val isLineActive = node.status == LessonStatus.COMPLETED
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val startX = size.width * (0.5f + currentBias * 0.6f)
                        val startY = size.height * 0.48f
                        val endX = size.width * (0.5f + nextBias * 0.6f)
                        val endY = size.height * 1.15f
                        drawLine(
                            color = if (isLineActive) ElectricBlue else NavyBorder.copy(alpha = 0.55f),
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = if (isLineActive) 7f else 5f,
                            cap = StrokeCap.Round,
                            pathEffect = if (isLineActive) null else PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f),
                        )
                    }
                }

                // Node positioned along the sine-like curve
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val startWeight = (0.5f + currentBias * 0.6f).coerceIn(0.18f, 0.82f)
                    if (startWeight > 0.22f) {
                        Spacer(modifier = Modifier.weight(startWeight - 0.14f))
                    }
                    LessonPathNodeItem(
                        node = node,
                        onClick = { onNodeClick(node) },
                    )
                    if (1f - startWeight > 0.22f) {
                        Spacer(modifier = Modifier.weight((1f - startWeight) - 0.14f))
                    }
                }
            }
        }

        // Unit milestone badge footer
        Surface(
            color = if (completedCount == nodes.size) NavyBlue else DarkNavy,
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                1.dp,
                if (completedCount == nodes.size) SoftBlue else NavyBorder.copy(alpha = 0.6f),
            ),
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = if (completedCount == nodes.size) SoftBlue else DimSlateBlue,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = unit.milestoneTitleFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completedCount == nodes.size) CrispWhite else MutedSlateBlue,
                )
            }
        }
    }
}

@Composable
private fun LessonPathNodeItem(
    node: LessonNodeUi,
    onClick: () -> Unit,
) {
    val pulseTransition = rememberInfiniteTransition(label = "node_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    val bgColor = when (node.status) {
        LessonStatus.COMPLETED -> NavyBlue
        LessonStatus.CURRENT -> ElectricBlue
        LessonStatus.LOCKED -> NavySurface
    }
    val borderColor = when (node.status) {
        LessonStatus.COMPLETED -> SoftBlue
        LessonStatus.CURRENT -> CrispWhite
        LessonStatus.LOCKED -> NavyBorder.copy(alpha = 0.65f)
    }
    val icon = when (node.status) {
        LessonStatus.COMPLETED -> Icons.Rounded.Check
        LessonStatus.CURRENT -> Icons.Rounded.PlayArrow
        LessonStatus.LOCKED -> Icons.Rounded.Lock
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag("lesson_node_${node.spec.id}")
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (node.status == LessonStatus.CURRENT) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .border(2.dp, SoftBlue.copy(alpha = 0.5f), CircleShape)
                        .background(ElectricBlue.copy(alpha = 0.16f)),
                )
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(2.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = when (node.status) {
                        LessonStatus.COMPLETED -> "گام تکمیل شده"
                        LessonStatus.CURRENT -> "گام فعلی"
                        LessonStatus.LOCKED -> "گام قفل شده"
                    },
                    tint = if (node.status == LessonStatus.LOCKED) DimSlateBlue else CrispWhite,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            color = NearBlack.copy(alpha = 0.85f),
            shape = RoundedCornerShape(8.dp),
        ) {
            Text(
                text = "گام ${PersianDigits.format(node.spec.orderInUnit)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (node.status == LessonStatus.CURRENT) FontWeight.Bold else FontWeight.Medium,
                ),
                color = when (node.status) {
                    LessonStatus.CURRENT -> SoftBlue
                    LessonStatus.COMPLETED -> IceBlue
                    LessonStatus.LOCKED -> DimSlateBlue
                },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}
