package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.PronunciationEvaluator
import com.example.domain.Exercise
import com.example.domain.MascotMood
import com.example.ui.components.LtrText
import com.example.ui.components.MascotImage
import com.example.ui.theme.BrightBlue
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DimSlateBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GentleErrorBorder
import com.example.ui.theme.GentleErrorSurface
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MutedSlateBlue
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.SuccessBlueBorder
import com.example.ui.theme.SuccessBlueSurface

@Composable
fun AudioPlaybackBar(
    audioText: String,
    ttsReady: Boolean,
    soundEnabled: Boolean,
    onSpeak: (text: String, slow: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    prominent: Boolean = false,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .height(if (prominent) 62.dp else 48.dp)
                .weight(1f)
                .testTag("audio_play_normal")
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSpeak(audioText, false) },
            color = if (prominent) ElectricBlue else NavyBlue,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (prominent) SoftBlue else NavyBorder),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = "پخش تلفظ انگلیسی",
                    tint = CrispWhite,
                    modifier = Modifier.size(if (prominent) 28.dp else 22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (!soundEnabled) "صدا خاموش است" else if (ttsReady) "پخش تلفظ" else "شبیه‌ساز تلفظ",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = CrispWhite,
                )
            }
        }

        Surface(
            modifier = Modifier
                .height(if (prominent) 62.dp else 48.dp)
                .testTag("audio_play_slow")
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSpeak(audioText, true) },
            color = NavyCard,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, NavyBorder),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SlowMotionVideo,
                    contentDescription = "پخش آهسته",
                    tint = SoftBlue,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "آهسته",
                    style = MaterialTheme.typography.labelMedium,
                    color = IceBlue,
                )
            }
        }
    }
}

@Composable
fun VocabIntroExerciseView(
    exercise: Exercise,
    ttsReady: Boolean,
    soundEnabled: Boolean,
    onSpeak: (String, Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NavyCard,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.2.dp, ElectricBlue.copy(alpha = 0.55f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = NavyBlue,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "واژهٔ جدید",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftBlue,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LtrText(
                    text = exercise.promptPrimary,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = CrispWhite,
                )
                if (exercise.phoneticFa.isNotBlank()) {
                    Text(
                        text = "تلفظ: / ${exercise.phoneticFa} /",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftBlue,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(1.dp)
                        .background(NavyBorder),
                )
                Text(
                    text = exercise.promptSecondary,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = IceBlue,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                AudioPlaybackBar(
                    audioText = exercise.audioTextEn,
                    ttsReady = ttsReady,
                    soundEnabled = soundEnabled,
                    onSpeak = onSpeak,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (exercise.explanationFa.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DarkNavy,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NavyBorder),
            ) {
                Text(
                    text = exercise.explanationFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IceBlue.copy(alpha = 0.9f),
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
fun ChoiceOptionCard(
    text: String,
    isEnglish: Boolean,
    selected: Boolean,
    answered: Boolean,
    isCorrectOption: Boolean,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            answered && isCorrectOption -> SuccessBlueSurface
            answered && selected && !isCorrectOption -> GentleErrorSurface
            selected -> NavyBlue
            else -> NavyCard
        },
        label = "opt_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            answered && isCorrectOption -> SuccessBlueBorder
            answered && selected && !isCorrectOption -> GentleErrorBorder
            selected -> BrightBlue
            else -> NavyBorder
        },
        label = "opt_border",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !answered, onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (selected || (answered && isCorrectOption)) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (isEnglish) {
                LtrText(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CrispWhite,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = CrispWhite,
                    modifier = Modifier.weight(1f),
                )
            }
            if (answered && isCorrectOption) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "گزینه صحیح",
                    tint = SoftBlue,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun MatchPairsExerciseView(
    exercise: Exercise,
    answered: Boolean,
    onAllMatched: () -> Unit,
) {
    val pairs = exercise.matchPairs
    val shuffledPersian = remember(exercise.id) { pairs.map { it.persian to it.id }.shuffled() }
    var selectedEnId by remember(exercise.id) { mutableStateOf<String?>(null) }
    var selectedFaId by remember(exercise.id) { mutableStateOf<String?>(null) }
    val matchedIds = remember(exercise.id) { mutableStateListOf<String>() }
    var mismatchFlash by remember(exercise.id) { mutableStateOf(false) }

    fun evaluateMatch(enId: String?, faId: String?) {
        if (enId != null && faId != null) {
            if (enId == faId) {
                if (enId !in matchedIds) matchedIds.add(enId)
                selectedEnId = null
                selectedFaId = null
                mismatchFlash = false
                if (matchedIds.size == pairs.size && !answered) {
                    onAllMatched()
                }
            } else {
                mismatchFlash = true
                selectedEnId = null
                selectedFaId = null
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (mismatchFlash) {
            Text(
                text = "این دو هم‌معنی نبودند؛ دوباره امتحان کن!",
                style = MaterialTheme.typography.bodySmall,
                color = GentleErrorBorder,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Persian meanings column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                shuffledPersian.forEach { (faText, id) ->
                    val isMatched = id in matchedIds
                    val isSel = selectedFaId == id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isMatched) {
                                mismatchFlash = false
                                selectedFaId = id
                                evaluateMatch(selectedEnId, id)
                            },
                        color = when {
                            isMatched -> SuccessBlueSurface.copy(alpha = 0.65f)
                            isSel -> NavyBlue
                            else -> NavyCard
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (isSel || isMatched) 1.8.dp else 1.dp,
                            when {
                                isMatched -> SuccessBlueBorder.copy(alpha = 0.55f)
                                isSel -> BrightBlue
                                else -> NavyBorder
                            },
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = faText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isMatched) SoftBlue else CrispWhite,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // English words column (LTR text)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pairs.forEach { pair ->
                    val isMatched = pair.id in matchedIds
                    val isSel = selectedEnId == pair.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isMatched) {
                                mismatchFlash = false
                                selectedEnId = pair.id
                                evaluateMatch(pair.id, selectedFaId)
                            },
                        color = when {
                            isMatched -> SuccessBlueSurface.copy(alpha = 0.65f)
                            isSel -> NavyBlue
                            else -> NavyCard
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (isSel || isMatched) 1.8.dp else 1.dp,
                            when {
                                isMatched -> SuccessBlueBorder.copy(alpha = 0.55f)
                                isSel -> BrightBlue
                                else -> NavyBorder
                            },
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            LtrText(
                                text = pair.english,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isMatched) SoftBlue else CrispWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceOrderExerciseView(
    exercise: Exercise,
    selectedTokens: List<Int>,
    answered: Boolean,
    onToggleToken: (Int) -> Unit,
    onClearTokens: () -> Unit,
) {
    val bank = exercise.wordBank

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Persian prompt
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NavyCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, NavyBorder),
        ) {
            Text(
                text = exercise.promptPrimary,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CrispWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(18.dp),
            )
        }

        // Answer Tray (LTR so English reads left-to-right!)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp),
                color = DarkNavy,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, if (selectedTokens.isNotEmpty()) ElectricBlue else NavyBorder),
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    if (selectedTokens.isEmpty()) {
                        Text(
                            text = "Tap words below to build the sentence...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DimSlateBlue,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            selectedTokens.forEach { idx ->
                                Surface(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !answered) { onToggleToken(idx) },
                                    color = NavyBlue,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SoftBlue.copy(alpha = 0.7f)),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        LtrText(
                                            text = bank[idx],
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrispWhite,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTokens.isNotEmpty() && !answered) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onClearTokens),
                    color = NavyCard,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "پاک کردن چینش",
                            tint = SoftBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "پاک کردن",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftBlue,
                        )
                    }
                }
            }
        }

        // Word Bank (LTR)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                bank.forEachIndexed { idx, token ->
                    val isUsed = idx in selectedTokens
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !answered && !isUsed) { onToggleToken(idx) },
                        color = if (isUsed) DarkNavy.copy(alpha = 0.45f) else NavyCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isUsed) NavyBorder.copy(alpha = 0.35f) else NavyBorder),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            LtrText(
                                text = token,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                color = if (isUsed) DimSlateBlue else CrispWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PronunciationExerciseView(
    exercise: Exercise,
    ttsReady: Boolean,
    soundEnabled: Boolean,
    answered: Boolean,
    pronunciationFailed: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onResult: (isCorrect: Boolean, spokenHint: String) -> Unit,
) {
    val context = LocalContext.current
    var isListening by remember(exercise.id) { mutableStateOf(false) }
    var recognizer by remember(exercise.id) { mutableStateOf<SpeechRecognizer?>(null) }
    var infoMessage by remember(exercise.id) { mutableStateOf<String?>(null) }
    var lastHeard by remember(exercise.id) { mutableStateOf<String?>(null) }

    DisposableEffect(exercise.id) {
        onDispose {
            try {
                recognizer?.destroy()
            } catch (_: Throwable) {
            }
        }
    }

    fun startSpeechCapture() {
        isListening = true
        infoMessage = "در حال شنیدن... عبارت انگلیسی را بلند بخوان."
        recognizer = PronunciationEvaluator.startListening(
            context = context,
            onPartial = { partial -> lastHeard = partial },
            onResult = { spoken ->
                isListening = false
                lastHeard = spoken
                val score = PronunciationEvaluator.similarityScore(exercise.audioTextEn, spoken)
                if (score >= 0.5f) {
                    infoMessage = "آفرین! تلفظت بسیار واضح بود."
                    onResult(true, spoken)
                } else {
                    infoMessage = "شنیدم: «$spoken» — یک بار دیگر آرام امتحان کن!"
                    onResult(false, spoken)
                }
            },
            onError = { err ->
                isListening = false
                infoMessage = err
            },
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            infoMessage = "دسترسی میکروفون داده نشد؛ می‌توانی از گزینهٔ تمرین تلفظ هدایت‌شده استفاده کنی."
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Mascot reacts with SURPRISED on wrong pronunciation!
        MascotImage(
            mood = when {
                pronunciationFailed -> MascotMood.SURPRISED
                answered -> MascotMood.CELEBRATE
                isListening -> MascotMood.THINKING
                else -> MascotMood.WELCOME
            },
            size = 112.dp,
        )

        if (pronunciationFailed) {
            Text(
                text = "اوه! آقای جغد عینکی امیر تعجب کرد — دوباره آرام تلفظ کن!",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = GentleErrorBorder,
                textAlign = TextAlign.Center,
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NavyCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.2.dp, if (pronunciationFailed) GentleErrorBorder else NavyBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LtrText(
                    text = exercise.promptPrimary,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = CrispWhite,
                )
                if (exercise.phoneticFa.isNotBlank()) {
                    Text(
                        text = "راهنمای تلفظ: / ${exercise.phoneticFa} /",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftBlue,
                    )
                }
                Text(
                    text = exercise.promptSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlateBlue,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                AudioPlaybackBar(
                    audioText = exercise.audioTextEn,
                    ttsReady = ttsReady,
                    soundEnabled = soundEnabled,
                    onSpeak = onSpeak,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Big Microphone Tap Target
        Surface(
            modifier = Modifier
                .size(84.dp)
                .testTag("pronunciation_mic_button")
                .clip(CircleShape)
                .clickable(enabled = !answered && !isListening) {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        startSpeechCapture()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
            color = if (isListening) BrightBlue else ElectricBlue,
            shape = CircleShape,
            border = BorderStroke(3.dp, SoftBlue.copy(alpha = 0.7f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                    contentDescription = "ضبط صدا برای تمرین تلفظ",
                    tint = CrispWhite,
                    modifier = Modifier.size(38.dp),
                )
            }
        }

        Text(
            text = infoMessage ?: if (PronunciationEvaluator.isSpeechRecognitionAvailable(context)) {
                "دکمهٔ میکروفون را بزن و جمله را بخوان"
            } else {
                "میکروفون آفلاین در این دستگاه فعال نیست؛ می‌توانی با گوش دادن و خودارزیابی ادامه دهی."
            },
            style = MaterialTheme.typography.bodySmall,
            color = IceBlue.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
        )

        if (!lastHeard.isNullOrBlank()) {
            LtrText(
                text = "Heard: \"$lastHeard\"",
                style = MaterialTheme.typography.labelMedium,
                color = SoftBlue,
            )
        }

        // Graceful fallback buttons when offline or user wants to retry/self-check
        if (!answered) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pronunciation_self_pass")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onResult(true, exercise.audioTextEn) },
                    color = NavyBlue,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftBlue.copy(alpha = 0.5f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "بلند تمرین کردم",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pronunciation_try_mistake")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onResult(false, "...") },
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "نیاز به تمرین بیشتر",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlateBlue,
                        )
                    }
                }
            }
        }
    }
}
