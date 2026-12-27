package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllLessonProgressOnce(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgressOnce(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM review_items WHERE mastered = 0 ORDER BY wrongCount DESC, lastUpdatedMillis DESC")
    fun observePendingReviewItems(): Flow<List<ReviewItemEntity>>

    @Query("SELECT * FROM review_items ORDER BY lastUpdatedMillis DESC")
    suspend fun getAllReviewItemsOnce(): List<ReviewItemEntity>

    @Query("SELECT * FROM review_items WHERE exerciseId = :exerciseId")
    suspend fun getReviewItemOnce(exerciseId: String): ReviewItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewItem(item: ReviewItemEntity)

    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("SELECT * FROM daily_activity ORDER BY epochDay DESC LIMIT 14")
    fun observeRecentActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :epochDay")
    suspend fun getActivityForDay(epochDay: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("SELECT * FROM skill_stats")
    fun observeSkillStats(): Flow<List<SkillStatEntity>>

    @Query("SELECT * FROM skill_stats WHERE skillId = :skillId")
    suspend fun getSkillStatOnce(skillId: String): SkillStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillStat(stat: SkillStatEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM review_items")
    suspend fun clearReviewItems()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivity()

    @Query("DELETE FROM skill_stats")
    suspend fun clearSkillStats()

    @Transaction
    suspend fun resetAllData() {
        clearLessonProgress()
        clearReviewItems()
        clearAchievements()
        clearDailyActivity()
        clearSkillStats()
        clearProfile()
        upsertProfile(UserProfileEntity())
    }
}
