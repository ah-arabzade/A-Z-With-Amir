package com.example.data.curriculum

import com.example.domain.AchievementDef
import com.example.domain.Exercise
import com.example.domain.ExerciseType
import com.example.domain.LessonSpec
import com.example.domain.MatchPair
import com.example.domain.SkillCategory
import com.example.domain.UnitData
import kotlin.random.Random

object CurriculumCatalog {

    val allUnits: List<UnitData> =
        curriculumUnits1To4 + curriculumUnits5To8 + curriculumUnits9To12

    val allLessons: List<LessonSpec> = allUnits.flatMap { it.lessons }

    private val lessonById: Map<String, LessonSpec> = allLessons.associateBy { it.id }

    private val unitById: Map<Int, UnitData> = allUnits.associateBy { it.id }

    fun getLesson(lessonId: String): LessonSpec? = lessonById[lessonId]

    fun getUnit(unitId: Int): UnitData? = unitById[unitId]

    fun getNextLesson(currentLessonId: String): LessonSpec? {
        val index = allLessons.indexOfFirst { it.id == currentLessonId }
        if (index < 0 || index >= allLessons.lastIndex) return null
        return allLessons[index + 1]
    }

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_step",
            titleFa = "اولین گام",
            descriptionFa = "اولین گام آموزشی خود را با موفقیت تمام کن.",
            targetValue = 1,
            category = "lessons",
            iconKey = "rocket",
        ),
        AchievementDef(
            id = "five_steps",
            titleFa = "شروعِ استوار",
            descriptionFa = "۵ گام از مسیر یادگیری را کامل کن.",
            targetValue = 5,
            category = "lessons",
            iconKey = "stairs",
        ),
        AchievementDef(
            id = "unit_one_done",
            titleFa = "فاتح گذرگاه الفبا",
            descriptionFa = "تمامی گام‌های فصل اول را به پایان برسان.",
            targetValue = 9,
            category = "unit1",
            iconKey = "school",
        ),
        AchievementDef(
            id = "twenty_steps",
            titleFa = "همراه پرتلاش",
            descriptionFa = "۲۰ گام آموزشی را در مسیر امیر تکمیل کن.",
            targetValue = 20,
            category = "lessons",
            iconKey = "explore",
        ),
        AchievementDef(
            id = "streak_three",
            titleFa = "ردّ سه‌روزه",
            descriptionFa = "۳ روز پیاپی تمرین روزانه‌ات را حفظ کن.",
            targetValue = 3,
            category = "streak",
            iconKey = "local_fire_department",
        ),
        AchievementDef(
            id = "streak_seven",
            titleFa = "هفتهٔ طلایی ذهن",
            descriptionFa = "۷ روز پیاپی همراه آقای جغد عینکی امیر بمان.",
            targetValue = 7,
            category = "streak",
            iconKey = "bolt",
        ),
        AchievementDef(
            id = "xp_200",
            titleFa = "گردآورندهٔ دانش",
            descriptionFa = "۲۰۰ نشان دانش در مسیر یادگیری کسب کن.",
            targetValue = 200,
            category = "xp",
            iconKey = "auto_awesome",
        ),
        AchievementDef(
            id = "xp_750",
            titleFa = "دانش‌پژوه درخشان",
            descriptionFa = "۷۵۰ نشان دانش به دست آور.",
            targetValue = 750,
            category = "xp",
            iconKey = "workspace_premium",
        ),
        AchievementDef(
            id = "perfect_step",
            titleFa = "دقت صددرصد",
            descriptionFa = "یک گام را بدون حتی یک اشتباه به پایان برسان.",
            targetValue = 1,
            category = "perfect",
            iconKey = "verified",
        ),
        AchievementDef(
            id = "three_perfect",
            titleFa = "تمرکز آرام",
            descriptionFa = "۳ گام را با دقت ۱۰۰٪ کامل کن.",
            targetValue = 3,
            category = "perfect",
            iconKey = "psychology",
        ),
        AchievementDef(
            id = "review_master",
            titleFa = "حافظهٔ هوشمند",
            descriptionFa = "۵ جلسهٔ مرور هوشمند را با موفقیت به پایان برسان.",
            targetValue = 5,
            category = "reviews",
            iconKey = "autorenew",
        ),
        AchievementDef(
            id = "speaker_brave",
            titleFa = "گویندهٔ شجاع",
            descriptionFa = "۵ بار تمرین تلفظ انگلیسی را انجام بده.",
            targetValue = 5,
            category = "pronunciation",
            iconKey = "record_voice_over",
        ),
    )

    fun buildLessonExercises(lesson: LessonSpec): List<Exercise> {
        val rng = Random(lesson.id.hashCode())
        val otherWords = allLessons
            .asSequence()
            .filter { it.id != lesson.id }
            .flatMap { it.words }
            .toList()

        val w0 = lesson.words[0]
        val w1 = lesson.words.getOrElse(1) { w0 }
        val w2 = lesson.words.getOrElse(2) { w0 }
        val w3 = lesson.words.getOrElse(3) { w1 }

        fun distractorsFa(correct: String, count: Int = 3): List<String> {
            val pool = (lesson.words.map { it.persian } + otherWords.map { it.persian })
                .distinct()
                .filter { it != correct }
                .shuffled(rng)
                .take(count)
            return (pool + correct).shuffled(rng)
        }

        fun distractorsEn(correct: String, count: Int = 3): List<String> {
            val pool = (lesson.words.map { it.english } + otherWords.map { it.english })
                .distinct()
                .filter { !it.equals(correct, ignoreCase = true) }
                .shuffled(rng)
                .take(count)
            return (pool + correct).shuffled(rng)
        }

        val sentenceTokens = lesson.sentenceOrderEn
            .split(" ")
            .filter { it.isNotBlank() }

        val exercises = mutableListOf<Exercise>()

        // 1. Vocabulary introduction
        exercises += Exercise(
            id = "${lesson.id}_ex1_vocab",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.VOCAB_INTRO,
            skill = SkillCategory.VOCAB,
            instructionFa = "واژهٔ تازه را ببین و تلفظش را بشنو",
            promptPrimary = w0.english,
            promptSecondary = w0.persian,
            phoneticFa = w0.phoneticFa,
            audioTextEn = w0.english,
            correctAnswer = w0.persian,
            explanationFa = "مثال: ${w0.exampleEn}\nترجمه: ${w0.exampleFa}",
        )

        // 2. English-to-Persian translation
        exercises += Exercise(
            id = "${lesson.id}_ex2_en2fa",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.EN_TO_FA,
            skill = SkillCategory.TRANSLATION,
            instructionFa = "معنی دقیق این کلمه یا عبارت چیست؟",
            promptPrimary = w1.english,
            phoneticFa = w1.phoneticFa,
            options = distractorsFa(w1.persian),
            correctAnswer = w1.persian,
            audioTextEn = w1.english,
            explanationFa = "«${w1.english}» یعنی «${w1.persian}».\nمثال: ${w1.exampleEn}",
        )

        // 3. Persian-to-English translation
        exercises += Exercise(
            id = "${lesson.id}_ex3_fa2en",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.FA_TO_EN,
            skill = SkillCategory.TRANSLATION,
            instructionFa = "معادل انگلیسی این عبارت را انتخاب کن",
            promptPrimary = w2.persian,
            options = distractorsEn(w2.english),
            correctAnswer = w2.english,
            audioTextEn = w2.english,
            explanationFa = "برای بیان «${w2.persian}» از «${w2.english}» (${w2.phoneticFa}) استفاده می‌کنیم.",
        )

        // 4. Listening comprehension
        exercises += Exercise(
            id = "${lesson.id}_ex4_listen",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.LISTENING,
            skill = SkillCategory.LISTENING,
            instructionFa = "به تلفظ انگلیسی گوش بده و گزینهٔ درست را انتخاب کن",
            promptPrimary = w3.english,
            promptSecondary = w3.exampleEn,
            phoneticFa = w3.phoneticFa,
            options = distractorsFa(w3.persian),
            correctAnswer = w3.persian,
            audioTextEn = w3.english,
            explanationFa = "عبارت پخش‌شده «${w3.english}» بود که معنی «${w3.persian}» دارد.",
        )

        // 5. Fill in the blank
        exercises += Exercise(
            id = "${lesson.id}_ex5_fill",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.FILL_BLANK,
            skill = SkillCategory.VOCAB,
            instructionFa = "جای خالی را با بهترین کلمه تکمیل کن",
            promptPrimary = lesson.fillBlankSentenceEn,
            promptSecondary = lesson.fillBlankHintFa,
            options = distractorsEn(lesson.fillBlankAnswerEn),
            correctAnswer = lesson.fillBlankAnswerEn,
            audioTextEn = lesson.fillBlankSentenceEn.replace("___", lesson.fillBlankAnswerEn),
            explanationFa = "جملهٔ کامل: ${lesson.fillBlankSentenceEn.replace("___", lesson.fillBlankAnswerEn)}",
        )

        // 6. Matching words & meanings
        exercises += Exercise(
            id = "${lesson.id}_ex6_match",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.MATCH_PAIRS,
            skill = SkillCategory.VOCAB,
            instructionFa = "هر واژهٔ انگلیسی را به معنی فارسی خودش وصل کن",
            promptPrimary = lesson.titleFa,
            matchPairs = lesson.words.take(4).mapIndexed { i, item ->
                MatchPair(id = "mp_$i", english = item.english, persian = item.persian)
            },
            correctAnswer = "ALL_MATCHED",
            explanationFa = "عالی! اتصال سریع کلمات به معنی، حافظهٔ بلندمدتت را تقویت می‌کند.",
        )

        // 7. Sentence ordering
        exercises += Exercise(
            id = "${lesson.id}_ex7_order",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.SENTENCE_ORDER,
            skill = SkillCategory.GRAMMAR,
            instructionFa = "کلمات را به ترتیب درست بچین تا جملهٔ انگلیسی ساخته شود",
            promptPrimary = lesson.sentenceOrderFa,
            wordBank = sentenceTokens.shuffled(rng),
            correctAnswer = sentenceTokens.joinToString(" "),
            audioTextEn = lesson.sentenceOrderEn,
            explanationFa = "ساختار صحیح جمله:\n${lesson.sentenceOrderEn}",
        )

        // 8. Pronunciation practice
        exercises += Exercise(
            id = "${lesson.id}_ex8_pron",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.PRONUNCIATION,
            skill = SkillCategory.SPEAKING,
            instructionFa = "این عبارت را با صدای واضح بخوان",
            promptPrimary = w0.exampleEn,
            promptSecondary = w0.exampleFa,
            phoneticFa = w0.phoneticFa,
            audioTextEn = w0.exampleEn,
            correctAnswer = w0.exampleEn,
            explanationFa = "آقای جغد عینکی امیر می‌گوید: روی ریتم و وضوح کلمات تمرکز کن، نه سرعت.",
        )

        // 9. Final mini-review
        exercises += Exercise(
            id = "${lesson.id}_ex9_review",
            lessonId = lesson.id,
            unitId = lesson.unitId,
            type = ExerciseType.MULTIPLE_CHOICE,
            skill = SkillCategory.TRANSLATION,
            instructionFa = "مرور سریع پایانی: کدام گزینه معنی درستی دارد؟",
            promptPrimary = w0.exampleEn,
            options = (listOf(w0.exampleFa) + lesson.words.drop(1).map { it.exampleFa }.distinct())
                .take(4)
                .let { list ->
                    if (list.size < 4) {
                        val extras = otherWords.map { it.exampleFa }.distinct()
                            .filter { it !in list }
                            .shuffled(rng)
                            .take(4 - list.size)
                        (list + extras).shuffled(rng)
                    } else {
                        list.shuffled(rng)
                    }
                },
            correctAnswer = w0.exampleFa,
            audioTextEn = w0.exampleEn,
            explanationFa = lesson.tipFa,
            isMiniReview = true,
        )

        return exercises
    }

    fun buildSmartReviewExercises(
        englishItems: List<Triple<String, String, String>>, // (exerciseId, english, persian)
    ): List<Exercise> {
        val allWords = allLessons.flatMap { it.words }
        return englishItems.take(6).mapIndexed { idx, (exId, en, fa) ->
            val distractors = allWords.map { it.persian }
                .distinct()
                .filter { it != fa }
                .shuffled()
                .take(3)
            val useReverse = idx % 2 == 1
            if (!useReverse) {
                Exercise(
                    id = exId,
                    lessonId = "smart_review",
                    unitId = 0,
                    type = ExerciseType.EN_TO_FA,
                    skill = SkillCategory.TRANSLATION,
                    instructionFa = "مرور هوشمند: معنی این عبارت را به یاد می‌آوری؟",
                    promptPrimary = en,
                    options = (distractors + fa).shuffled(),
                    correctAnswer = fa,
                    audioTextEn = en,
                    explanationFa = "«$en» یعنی «$fa». با تکرار هوشمند در حافظه‌ات ماندگار می‌شود.",
                    isMiniReview = true,
                )
            } else {
                val enDistractors = allWords.map { it.english }
                    .distinct()
                    .filter { !it.equals(en, ignoreCase = true) }
                    .shuffled()
                    .take(3)
                Exercise(
                    id = exId,
                    lessonId = "smart_review",
                    unitId = 0,
                    type = ExerciseType.FA_TO_EN,
                    skill = SkillCategory.TRANSLATION,
                    instructionFa = "مرور هوشمند: معادل انگلیسی را انتخاب کن",
                    promptPrimary = fa,
                    options = (enDistractors + en).shuffled(),
                    correctAnswer = en,
                    audioTextEn = en,
                    explanationFa = "معادل انگلیسی «$fa» برابر با «$en» است.",
                    isMiniReview = true,
                )
            }
        }
    }

    fun buildCategoryDrill(
        category: SkillCategory,
        maxUnitUnlocked: Int,
    ): List<Exercise> {
        val poolLessons = allLessons
            .filter { it.unitId <= maxUnitUnlocked.coerceAtLeast(1) }
            .ifEmpty { allLessons.take(3) }
            .shuffled()
            .take(5)
        val built = poolLessons.flatMap { buildLessonExercises(it) }
        val filtered = when (category) {
            SkillCategory.VOCAB -> built.filter {
                it.type == ExerciseType.MATCH_PAIRS || it.type == ExerciseType.FILL_BLANK || it.type == ExerciseType.EN_TO_FA
            }
            SkillCategory.LISTENING -> built.filter { it.type == ExerciseType.LISTENING }
            SkillCategory.SPEAKING -> built.filter { it.type == ExerciseType.PRONUNCIATION }
            SkillCategory.GRAMMAR -> built.filter { it.type == ExerciseType.SENTENCE_ORDER }
            SkillCategory.TRANSLATION -> built.filter {
                it.type == ExerciseType.FA_TO_EN || it.type == ExerciseType.EN_TO_FA
            }
        }
        return filtered.shuffled().take(5).ifEmpty { built.take(5) }
    }
}
