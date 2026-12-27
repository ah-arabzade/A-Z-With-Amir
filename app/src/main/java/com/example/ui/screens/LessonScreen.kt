package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.Exercise
import com.example.domain.ExerciseType
import com.example.domain.MascotMood
import com.example.domain.PersianDigits
import com.example.domain.SessionSummary
import com.example.ui.ActiveSessionState
import com.example.ui.components.GlowProgressBar
import com.example.ui.components.LtrText
import com.example.ui.components.MascotImage
import com.example.ui.components.PrimaryNavyButton
import com.example.ui.theme.BrightBlue
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepBlack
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
import com.example.ui.theme.SuccessBlueBorder
import com.example.ui.theme.SuccessBlueSurface
import com.example.ui.theme.SuccessBlueText

@Composable
fun LessonScreen(
    session: ActiveSessionState,
    ttsReady: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onRecordAnswer: (exercise: Exercise, isCorrect: Boolean, isPronunciation: Boolean) -> Unit,
    onAdvance: () -> Unit,
    onExit: () -> Unit,
) {
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (session.summary != null) {
            onExit()
        } else {
            showExitConfirm = true
        }
    }

    val summary = session.summary
    if (summary != null) {
        SessionCelebrationScreen(
            summary = summary,
            onDone = onExit,
        )
        return
    }

    val exercise = session.exercises[session.currentIndex]
    val totalSteps = session.exercises.size
    val progress = (session.currentIndex.toFloat() / totalSteps.coerceAtLeast(1).toFloat())
    val haptics = LocalHapticFeedback.current

    // Local per-exercise UI states
    var selectedOption by remember(exercise.id) { mutableStateOf<String?>(null) }
    val selectedOrderTokens = remember(exercise.id) { mutableStateListOf<Int>() }
    var answered by remember(exercise.id) { mutableStateOf(false) }
    var isLastCorrect by remember(exercise.id) { mutableStateOf(false) }
    var pronunciationFailed by remember(exercise.id) { mutableStateOf(false) }
    var feedbackOverride by remember(exercise.id) { mutableStateOf<String?>(null) }

    fun submitResult(correct: Boolean, isPronunciation: Boolean = false, overrideMsg: String? = null) {
        if (answered) return
        answered = true
        isLastCorrect = correct
        feedbackOverride = overrideMsg
        if (isPronunciation && !correct) {
            pronunciationFailed = true
        }
        if (hapticsEnabled) {
            haptics.performHapticFeedback(
                if (correct) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
            )
        }
        onRecordAnswer(exercise, correct, isPronunciation)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkNavy, NearBlack, DeepBlack)))
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center),
        ) {
            // Top bar with Close & Lesson Progress
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = { showExitConfirm = true },
                    modifier = Modifier.testTag("close_lesson_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "بستن گام آموزشی",
                        tint = IceBlue,
                    )
                }

                GlowProgressBar(
                    progress = progress,
                    height = 10.dp,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = "${PersianDigits.format(session.currentIndex + 1)}/${PersianDigits.format(totalSteps)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SoftBlue,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }

            // Active Exercise Area
            AnimatedContent(
                targetState = exercise,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "exercise_transition",
            ) { currentEx ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (currentEx.isMiniReview) {
                        Surface(
                            color = NavyBlue,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SoftBlue.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "مرور هوشمند",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SoftBlue,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Text(
                        text = currentEx.instructionFa,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = CrispWhite,
                    )

                    when (currentEx.type) {
                        ExerciseType.VOCAB_INTRO -> {
                            VocabIntroExerciseView(
                                exercise = currentEx,
                                ttsReady = ttsReady,
                                soundEnabled = soundEnabled,
                                onSpeak = onSpeak,
                            )
                        }

                        ExerciseType.LISTENING -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = NavyCard,
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MascotImage(mood = MascotMood.THINKING, size = 76.dp)
                                    AudioPlaybackBar(
                                        audioText = currentEx.audioTextEn,
                                        ttsReady = ttsReady,
                                        soundEnabled = soundEnabled,
                                        onSpeak = onSpeak,
                                        prominent = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    if (!ttsReady || !soundEnabled) {
                                        Text(
                                            text = "راهنمای صوتی: ${currentEx.phoneticFa}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftBlue,
                                        )
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                currentEx.options.forEach { opt ->
                                    ChoiceOptionCard(
                                        text = opt,
                                        isEnglish = false,
                                        selected = selectedOption == opt,
                                        answered = answered,
                                        isCorrectOption = opt == currentEx.correctAnswer,
                                        onClick = { selectedOption = opt },
                                    )
                                }
                            }
                        }

                        ExerciseType.EN_TO_FA,
                        ExerciseType.MULTIPLE_CHOICE,
                        -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = NavyCard,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NavyBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    LtrText(
                                        text = currentEx.promptPrimary,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CrispWhite,
                                    )
                                    if (currentEx.phoneticFa.isNotBlank()) {
                                        Text(
                                            text = "/ ${currentEx.phoneticFa} /",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftBlue,
                                        )
                                    }
                                    if (currentEx.audioTextEn.isNotBlank()) {
                                        AudioPlaybackBar(
                                            audioText = currentEx.audioTextEn,
                                            ttsReady = ttsReady,
                                            soundEnabled = soundEnabled,
                                            onSpeak = onSpeak,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                currentEx.options.forEach { opt ->
                                    ChoiceOptionCard(
                                        text = opt,
                                        isEnglish = false,
                                        selected = selectedOption == opt,
                                        answered = answered,
                                        isCorrectOption = opt == currentEx.correctAnswer,
                                        onClick = { selectedOption = opt },
                                    )
                                }
                            }
                        }

                        ExerciseType.FA_TO_EN -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = NavyCard,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NavyBorder),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = currentEx.promptPrimary,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CrispWhite,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                currentEx.options.forEach { opt ->
                                    ChoiceOptionCard(
                                        text = opt,
                                        isEnglish = true,
                                        selected = selectedOption == opt,
                                        answered = answered,
                                        isCorrectOption = opt == currentEx.correctAnswer,
                                        onClick = { selectedOption = opt },
                                    )
                                }
                            }
                        }

                        ExerciseType.FILL_BLANK -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = NavyCard,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NavyBorder),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val displaySentence = if (selectedOption != null) {
                                        currentEx.promptPrimary.replace("___", selectedOption!!)
                                    } else {
                                        currentEx.promptPrimary
                                    }
                                    LtrText(
                                        text = displaySentence,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CrispWhite,
                                    )
                                    if (currentEx.promptSecondary.isNotBlank()) {
                                        Text(
                                            text = "راهنما: ${currentEx.promptSecondary}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftBlue,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                currentEx.options.forEach { opt ->
                                    ChoiceOptionCard(
                                        text = opt,
                                        isEnglish = true,
                                        selected = selectedOption == opt,
                                        answered = answered,
                                        isCorrectOption = opt == currentEx.correctAnswer,
                                        onClick = { selectedOption = opt },
                                    )
                                }
                            }
                        }

                        ExerciseType.MATCH_PAIRS -> {
                            MatchPairsExerciseView(
                                exercise = currentEx,
                                answered = answered,
                                onAllMatched = { submitResult(true) },
                            )
                        }

                        ExerciseType.SENTENCE_ORDER -> {
                            SentenceOrderExerciseView(
                                exercise = currentEx,
                                selectedTokens = selectedOrderTokens,
                                answered = answered,
                                onToggleToken = { idx ->
                                    if (idx in selectedOrderTokens) {
                                        selectedOrderTokens.remove(idx)
                                    } else {
                                        selectedOrderTokens.add(idx)
                                    }
                                },
                                onClearTokens = { selectedOrderTokens.clear() },
                            )
                        }

                        ExerciseType.PRONUNCIATION -> {
                            PronunciationExerciseView(
                                exercise = currentEx,
                                ttsReady = ttsReady,
                                soundEnabled = soundEnabled,
                                answered = answered,
                                pronunciationFailed = pronunciationFailed,
                                onSpeak = onSpeak,
                                onResult = { correct, _ ->
                                    submitResult(
                                        correct = correct,
                                        isPronunciation = true,
                                        overrideMsg = if (correct) {
                                            "آفرین! تلفظت عالی و روان بود."
                                        } else {
                                            "نگران نباش! آقای جغد عینکی امیر می‌گوید با یک بار تکرار بهتر می‌شوی."
                                        },
                                    )
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Bottom Action / Feedback Dock
            AnimatedVisibility(
                visible = answered,
                enter = slideInVertically { it } + fadeIn(),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (isLastCorrect) SuccessBlueSurface else GentleErrorSurface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isLastCorrect) SuccessBlueBorder else GentleErrorBorder,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isLastCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (isLastCorrect) SoftBlue else GentleErrorBorder,
                                modifier = Modifier.size(26.dp),
                            )
                            Text(
                                text = if (isLastCorrect) "آفرین! پاسخ کاملاً درست است" else "نزدیک بود! این نکته کمکت می‌کند",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isLastCorrect) SuccessBlueText else GentleErrorText,
                            )
                        }

                        Text(
                            text = feedbackOverride ?: exercise.explanationFa,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isLastCorrect) IceBlue else GentleErrorText.copy(alpha = 0.92f),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        PrimaryNavyButton(
                            text = if (session.currentIndex + 1 == totalSteps) "مشاهده نتیجه" else "گام بعدی",
                            onClick = onAdvance,
                            modifier = Modifier.testTag("lesson_continue_button"),
                        )
                    }
                }
            }

            if (!answered) {
                val canSubmit = when (exercise.type) {
                    ExerciseType.VOCAB_INTRO -> true
                    ExerciseType.SENTENCE_ORDER -> selectedOrderTokens.isNotEmpty()
                    ExerciseType.MATCH_PAIRS, ExerciseType.PRONUNCIATION -> false
                    else -> selectedOption != null
                }
                if (exercise.type != ExerciseType.MATCH_PAIRS && exercise.type != ExerciseType.PRONUNCIATION) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        PrimaryNavyButton(
                            text = if (exercise.type == ExerciseType.VOCAB_INTRO) "متوجه شدم، بعدی" else "بررسی پاسخ",
                            enabled = canSubmit,
                            onClick = {
                                when (exercise.type) {
                                    ExerciseType.VOCAB_INTRO -> submitResult(true)
                                    ExerciseType.SENTENCE_ORDER -> {
                                        val built = selectedOrderTokens.joinToString(" ") { exercise.wordBank[it] }
                                        val ok = built.equals(exercise.correctAnswer, ignoreCase = true)
                                        submitResult(ok)
                                    }
                                    else -> {
                                        val ok = selectedOption == exercise.correctAnswer
                                        submitResult(ok)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("lesson_check_button"),
                        )
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = DarkNavy,
            titleContentColor = CrispWhite,
            textContentColor = IceBlue,
            title = {
                Text(
                    text = "خروج از این گام؟",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = "اگر اکنون خارج شوی، پیشرفت همین جلسه ثبت نمی‌شود. آیا مطمئنی؟",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExit()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = GentleErrorBorder),
                ) {
                    Text("خروج")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = SoftBlue),
                ) {
                    Text("ادامهٔ یادگیری")
                }
            },
        )
    }
}

@Composable
private fun SessionCelebrationScreen(
    summary: SessionSummary,
    onDone: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkNavy, NearBlack, DeepBlack)))
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MascotImage(mood = MascotMood.CELEBRATE, size = 180.dp)

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (summary.isReviewMode) "مرور هوشمند تکمیل شد!" else "آفرین! یک گام دیگر به جلو",
                style = MaterialTheme.typography.headlineMedium,
                color = CrispWhite,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = summary.sessionTitleFa,
                style = MaterialTheme.typography.titleMedium,
                color = SoftBlue,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = NavyCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.7f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SoftBlue)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "+${PersianDigits.format(summary.earnedXp)}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                        )
                        Text(
                            text = "نشان دانش",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlateBlue,
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = NavyCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrightBlue)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${PersianDigits.format(summary.accuracyPercent)}٪",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                        )
                        Text(
                            text = "دقت پاسخ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlateBlue,
                        )
                    }
                }
            }

            if (summary.newlyUnlockedUnitTitleFa != null || summary.newlyUnlockedLessonTitleFa != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyBlue.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SoftBlue.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = SoftBlue)
                        Column {
                            Text(
                                text = if (summary.newlyUnlockedUnitTitleFa != null) {
                                    "فصل جدید باز شد!"
                                } else {
                                    "گام بعدی باز شد!"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                            Text(
                                text = summary.newlyUnlockedUnitTitleFa ?: summary.newlyUnlockedLessonTitleFa.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = IceBlue,
                            )
                        }
                    }
                }
            }

            summary.newlyUnlockedAchievements.forEach { ach ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NavyCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BrightBlue.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = BrightBlue)
                        Column {
                            Text(
                                text = "نشان افتخار جدید: ${ach.titleFa}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                            )
                            Text(
                                text = ach.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateBlue,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryNavyButton(
                text = "بازگشت به مسیر یادگیری",
                onClick = onDone,
                modifier = Modifier.testTag("celebration_done_button"),
            )
        }
    }
}
