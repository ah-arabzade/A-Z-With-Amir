package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val onboardingCompleted: Boolean = false,
    val dailyGoalMinutes: Int = 10,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStudyEpochDay: Long = -1L,
    val todayXp: Int = 0,
    val todayMinutes: Int = 0,
    val todayEpochDay: Long = -1L,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val currentUnitId: Int = 1,
    val currentLessonId: String = "u1_l1",
    val perfectLessonsCount: Int = 0,
    val reviewsCompletedCount: Int = 0,
    val pronunciationAttemptsCount: Int = 0,
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val unitId: Int,
    val completed: Boolean = false,
    val bestAccuracy: Int = 0,
    val attempts: Int = 0,
    val earnedXp: Int = 0,
    val completedAtMillis: Long = 0L,
)

@Entity(tableName = "review_items")
data class ReviewItemEntity(
    @PrimaryKey val exerciseId: String,
    val lessonId: String,
    val unitId: Int,
    val englishText: String,
    val persianText: String,
    val skillId: String,
    val wrongCount: Int = 1,
    val mastered: Boolean = false,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlocked: Boolean = false,
    val unlockedAtMillis: Long = 0L,
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val epochDay: Long,
    val xpEarned: Int = 0,
    val lessonsCompleted: Int = 0,
    val minutesStudied: Int = 0,
)

@Entity(tableName = "skill_stats")
data class SkillStatEntity(
    @PrimaryKey val skillId: String,
    val correctCount: Int = 0,
    val totalCount: Int = 0,
)
