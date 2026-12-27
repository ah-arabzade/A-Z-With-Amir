package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

enum class MascotMood(@DrawableRes val drawableRes: Int, val labelFa: String) {
    WELCOME(R.drawable.img_mascot_welcome, "خوشامدگویی"),
    CELEBRATE(R.drawable.img_mascot_celebrate, "آفرین! عالی بود"),
    THINKING(R.drawable.img_mascot_thinking, "بیا با هم فکر کنیم"),
    ENCOURAGE_REVIEW(R.drawable.img_mascot_thinking, "زمان مرور هوشمند"),
    SURPRISED(R.drawable.img_mascot_surprised, "اوه! یک‌بار دیگر تلاش کن"),
}

enum class BottomTab(val route: String, val labelFa: String) {
    PATH("path", "مسیر من"),
    PRACTICE("practice", "تمرین"),
    ACHIEVEMENTS("achievements", "افتخارات"),
    PROGRESS("progress", "پیشرفت"),
    SETTINGS("settings", "تنظیمات"),
}

enum class SkillCategory(val id: String, val labelFa: String, val descriptionFa: String) {
    VOCAB("vocab", "واژگان و معنی", "یادگیری و تثبیت کلمات کاربردی"),
    TRANSLATION("translation", "ترجمه دوطرفه", "تبدیل روان فارسی و انگلیسی"),
    LISTENING("listening", "شنیداری", "شنیدن تلفظ و تشخیص عبارت"),
    SPEAKING("speaking", "تلفظ و گفتار", "تمرین تلفظ با آقای جغد عینکی امیر"),
    GRAMMAR("grammar", "جمله‌سازی", "چیدن کلمات و ساختار صحیح جمله"),
}

data class VocabItem(
    val english: String,
    val persian: String,
    val phoneticFa: String,
    val exampleEn: String,
    val exampleFa: String,
)

data class LessonSpec(
    val id: String,
    val unitId: Int,
    val orderInUnit: Int,
    val titleFa: String,
    val subtitleFa: String,
    val tipFa: String,
    val xpReward: Int = 25,
    val words: List<VocabItem>,
    val fillBlankSentenceEn: String,
    val fillBlankAnswerEn: String,
    val fillBlankHintFa: String,
    val sentenceOrderEn: String,
    val sentenceOrderFa: String,
)

data class UnitData(
    val id: Int,
    val titleFa: String,
    val englishSubtitle: String,
    val descriptionFa: String,
    val milestoneTitleFa: String,
    val lessons: List<LessonSpec>,
)

enum class ExerciseType {
    VOCAB_INTRO,
    FA_TO_EN,
    EN_TO_FA,
    MULTIPLE_CHOICE,
    FILL_BLANK,
    SENTENCE_ORDER,
    MATCH_PAIRS,
    LISTENING,
    PRONUNCIATION,
}

data class MatchPair(
    val id: String,
    val english: String,
    val persian: String,
)

data class Exercise(
    val id: String,
    val lessonId: String,
    val unitId: Int,
    val type: ExerciseType,
    val skill: SkillCategory,
    val instructionFa: String,
    val promptPrimary: String,
    val promptSecondary: String = "",
    val phoneticFa: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val wordBank: List<String> = emptyList(),
    val matchPairs: List<MatchPair> = emptyList(),
    val audioTextEn: String = "",
    val explanationFa: String = "",
    val isMiniReview: Boolean = false,
)

data class AchievementDef(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val targetValue: Int,
    val category: String,
    val iconKey: String,
)

data class LevelInfo(
    val level: Int,
    val titleFa: String,
    val currentLevelXp: Int,
    val nextLevelXp: Int,
    val progress: Float,
)

enum class LessonStatus {
    LOCKED,
    CURRENT,
    COMPLETED,
}

data class LessonNodeUi(
    val spec: LessonSpec,
    val status: LessonStatus,
    val bestAccuracy: Int,
    val attempts: Int,
)

data class SessionSummary(
    val sessionTitleFa: String,
    val earnedXp: Int,
    val accuracyPercent: Int,
    val correctCount: Int,
    val totalCount: Int,
    val newlyUnlockedLessonTitleFa: String?,
    val newlyUnlockedUnitTitleFa: String?,
    val newlyUnlockedAchievements: List<AchievementDef>,
    val isReviewMode: Boolean,
)
