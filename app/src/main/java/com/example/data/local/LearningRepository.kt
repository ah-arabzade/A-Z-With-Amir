package com.example.data.local

import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.AchievementDef
import com.example.domain.Exercise
import com.example.domain.PersianDigits
import com.example.domain.SessionSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningRepository(private val dao: LearningDao) {

    val profileFlow: Flow<UserProfileEntity> = dao.observeProfile().map { raw ->
        raw ?: UserProfileEntity()
    }

    val lessonProgressFlow: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()

    val pendingReviewItemsFlow: Flow<List<ReviewItemEntity>> = dao.observePendingReviewItems()

    val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()

    val recentActivityFlow: Flow<List<DailyActivityEntity>> = dao.observeRecentActivity()

    val skillStatsFlow: Flow<List<SkillStatEntity>> = dao.observeSkillStats()

    suspend fun ensureInitialized() {
        val current = dao.getProfileOnce()
        if (current == null) {
            dao.upsertProfile(
                UserProfileEntity(
                    todayEpochDay = PersianDigits.currentEpochDay(),
                ),
            )
        } else {
            val today = PersianDigits.currentEpochDay()
            if (current.todayEpochDay != today) {
                val streakBroken = current.lastStudyEpochDay != -1L &&
                    (today - current.lastStudyEpochDay) > 1L
                dao.upsertProfile(
                    current.copy(
                        todayEpochDay = today,
                        todayXp = 0,
                        todayMinutes = 0,
                        currentStreak = if (streakBroken) 0 else current.currentStreak,
                    ),
                )
            }
        }
    }

    suspend fun completeOnboarding(dailyGoalMinutes: Int) {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            profile.copy(
                onboardingCompleted = true,
                dailyGoalMinutes = dailyGoalMinutes,
                todayEpochDay = PersianDigits.currentEpochDay(),
            ),
        )
    }

    suspend fun updateDailyGoal(minutes: Int) {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(dailyGoalMinutes = minutes))
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(soundEnabled = enabled))
    }

    suspend fun updateHapticsEnabled(enabled: Boolean) {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(hapticsEnabled = enabled))
    }

    suspend fun recordExerciseResult(
        exercise: Exercise,
        isCorrect: Boolean,
        isPronunciation: Boolean = false,
    ) {
        // Skill stat update
        val stat = dao.getSkillStatOnce(exercise.skill.id) ?: SkillStatEntity(exercise.skill.id)
        dao.upsertSkillStat(
            stat.copy(
                correctCount = stat.correctCount + if (isCorrect) 1 else 0,
                totalCount = stat.totalCount + 1,
            ),
        )

        if (isPronunciation) {
            val profile = dao.getProfileOnce() ?: UserProfileEntity()
            dao.upsertProfile(
                profile.copy(pronunciationAttemptsCount = profile.pronunciationAttemptsCount + 1),
            )
        }

        // Smart review queue handling
        if (!isCorrect && exercise.audioTextEn.isNotBlank() && exercise.correctAnswer.isNotBlank()) {
            val existing = dao.getReviewItemOnce(exercise.id)
            val englishText = exercise.audioTextEn
            val persianText = if (exercise.promptSecondary.isNotBlank() &&
                exercise.promptPrimary.equals(englishText, ignoreCase = true)
            ) {
                exercise.promptSecondary
            } else if (exercise.correctAnswer.any { it in '\u0600'..'\u06FF' }) {
                exercise.correctAnswer
            } else {
                exercise.promptPrimary
            }
            dao.upsertReviewItem(
                ReviewItemEntity(
                    exerciseId = exercise.id,
                    lessonId = exercise.lessonId,
                    unitId = exercise.unitId,
                    englishText = englishText,
                    persianText = persianText,
                    skillId = exercise.skill.id,
                    wrongCount = (existing?.wrongCount ?: 0) + 1,
                    mastered = false,
                    lastUpdatedMillis = System.currentTimeMillis(),
                ),
            )
        } else if (isCorrect && exercise.lessonId == "smart_review") {
            val existing = dao.getReviewItemOnce(exercise.id)
            if (existing != null) {
                dao.upsertReviewItem(
                    existing.copy(
                        mastered = true,
                        lastUpdatedMillis = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    suspend fun completeLessonSession(
        lessonId: String,
        correctCount: Int,
        totalCount: Int,
        isReviewMode: Boolean,
    ): SessionSummary {
        val today = PersianDigits.currentEpochDay()
        val now = System.currentTimeMillis()
        val safeTotal = totalCount.coerceAtLeast(1)
        val accuracy = ((correctCount.toFloat() / safeTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)
        val isPerfect = correctCount == safeTotal && safeTotal > 0

        val profile = dao.getProfileOnce() ?: UserProfileEntity(todayEpochDay = today)
        val lessonSpec = CurriculumCatalog.getLesson(lessonId)
        val baseXp = if (isReviewMode) 15 else (lessonSpec?.xpReward ?: 25)
        val bonusXp = if (isPerfect) 10 else if (accuracy >= 80) 5 else 0
        val earnedXp = baseXp + bonusXp
        val estimatedMinutes = if (isReviewMode) 2 else 3

        val newStreak = when {
            profile.lastStudyEpochDay == today -> profile.currentStreak.coerceAtLeast(1)
            profile.lastStudyEpochDay == today - 1L -> profile.currentStreak + 1
            else -> 1
        }
        val newLongest = maxOf(profile.longestStreak, newStreak)

        val todayXp = if (profile.todayEpochDay == today) profile.todayXp + earnedXp else earnedXp
        val todayMinutes = if (profile.todayEpochDay == today) profile.todayMinutes + estimatedMinutes else estimatedMinutes

        var newlyUnlockedLessonTitle: String? = null
        var newlyUnlockedUnitTitle: String? = null
        var nextUnitId = profile.currentUnitId
        var nextLessonId = profile.currentLessonId

        if (!isReviewMode && lessonSpec != null) {
            val prev = dao.getLessonProgressOnce(lessonId)
            val wasCompleted = prev?.completed == true
            dao.upsertLessonProgress(
                LessonProgressEntity(
                    lessonId = lessonId,
                    unitId = lessonSpec.unitId,
                    completed = true,
                    bestAccuracy = maxOf(prev?.bestAccuracy ?: 0, accuracy),
                    attempts = (prev?.attempts ?: 0) + 1,
                    earnedXp = maxOf(prev?.earnedXp ?: 0, earnedXp),
                    completedAtMillis = now,
                ),
            )
            if (!wasCompleted) {
                val nextLesson = CurriculumCatalog.getNextLesson(lessonId)
                if (nextLesson != null) {
                    newlyUnlockedLessonTitle = nextLesson.titleFa
                    if (nextLesson.unitId > lessonSpec.unitId) {
                        newlyUnlockedUnitTitle = CurriculumCatalog.getUnit(nextLesson.unitId)?.titleFa
                    }
                    // Advance current pointer if needed
                    val curIdx = CurriculumCatalog.allLessons.indexOfFirst { it.id == profile.currentLessonId }
                    val nextIdx = CurriculumCatalog.allLessons.indexOfFirst { it.id == nextLesson.id }
                    if (nextIdx > curIdx) {
                        nextUnitId = nextLesson.unitId
                        nextLessonId = nextLesson.id
                    }
                }
            }
        }

        val updatedProfile = profile.copy(
            totalXp = profile.totalXp + earnedXp,
            currentStreak = newStreak,
            longestStreak = newLongest,
            lastStudyEpochDay = today,
            todayEpochDay = today,
            todayXp = todayXp,
            todayMinutes = todayMinutes,
            currentUnitId = nextUnitId,
            currentLessonId = nextLessonId,
            perfectLessonsCount = profile.perfectLessonsCount + if (isPerfect && !isReviewMode) 1 else 0,
            reviewsCompletedCount = profile.reviewsCompletedCount + if (isReviewMode) 1 else 0,
        )
        dao.upsertProfile(updatedProfile)

        val dayActivity = dao.getActivityForDay(today) ?: DailyActivityEntity(epochDay = today)
        dao.upsertDailyActivity(
            dayActivity.copy(
                xpEarned = dayActivity.xpEarned + earnedXp,
                lessonsCompleted = dayActivity.lessonsCompleted + 1,
                minutesStudied = dayActivity.minutesStudied + estimatedMinutes,
            ),
        )

        val newlyUnlockedAchievements = evaluateAndUnlockAchievements(updatedProfile)

        val sessionTitle = when {
            isReviewMode -> "مرور هوشمند"
            lessonSpec != null -> lessonSpec.titleFa
            else -> "تمرین"
        }

        return SessionSummary(
            sessionTitleFa = sessionTitle,
            earnedXp = earnedXp,
            accuracyPercent = accuracy,
            correctCount = correctCount,
            totalCount = safeTotal,
            newlyUnlockedLessonTitleFa = newlyUnlockedLessonTitle,
            newlyUnlockedUnitTitleFa = newlyUnlockedUnitTitle,
            newlyUnlockedAchievements = newlyUnlockedAchievements,
            isReviewMode = isReviewMode,
        )
    }

    private suspend fun evaluateAndUnlockAchievements(profile: UserProfileEntity): List<AchievementDef> {
        val progressList = dao.getAllLessonProgressOnce()
        val completedLessons = progressList.count { it.completed }
        val unit1Done = progressList.count { it.unitId == 1 && it.completed }
        val existingMap = dao.getAchievementsOnce().associateBy { it.achievementId }

        val unlockedNow = mutableListOf<AchievementDef>()
        val now = System.currentTimeMillis()

        for (def in CurriculumCatalog.achievements) {
            if (existingMap[def.id]?.unlocked == true) continue
            val currentVal = when (def.category) {
                "lessons" -> completedLessons
                "unit1" -> unit1Done
                "streak" -> profile.longestStreak
                "xp" -> profile.totalXp
                "perfect" -> profile.perfectLessonsCount
                "reviews" -> profile.reviewsCompletedCount
                "pronunciation" -> profile.pronunciationAttemptsCount
                else -> 0
            }
            if (currentVal >= def.targetValue) {
                dao.upsertAchievement(
                    AchievementEntity(
                        achievementId = def.id,
                        unlocked = true,
                        unlockedAtMillis = now,
                    ),
                )
                unlockedNow += def
            }
        }
        return unlockedNow
    }

    suspend fun resetAllProgress() {
        dao.resetAllData()
    }
}
