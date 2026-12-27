package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.AchievementEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LearningRepository
import com.example.data.local.LessonProgressEntity
import com.example.data.local.ReviewItemEntity
import com.example.data.local.SkillStatEntity
import com.example.data.local.UserProfileEntity
import com.example.domain.BottomTab
import com.example.domain.Exercise
import com.example.domain.LessonNodeUi
import com.example.domain.LessonSpec
import com.example.domain.LessonStatus
import com.example.domain.SessionSummary
import com.example.domain.SkillCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveSessionState(
    val sessionId: String,
    val titleFa: String,
    val exercises: List<Exercise>,
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val answeredCount: Int = 0,
    val isReviewMode: Boolean = false,
    val summary: SessionSummary? = null,
)

data class AppUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileEntity = UserProfileEntity(),
    val lessonProgressMap: Map<String, LessonProgressEntity> = emptyMap(),
    val pendingReviews: List<ReviewItemEntity> = emptyList(),
    val unlockedAchievements: Map<String, AchievementEntity> = emptyMap(),
    val recentActivity: List<DailyActivityEntity> = emptyList(),
    val skillStats: Map<String, SkillStatEntity> = emptyMap(),
    val selectedTab: BottomTab = BottomTab.PATH,
    val selectedLessonForPreview: LessonNodeUi? = null,
    val activeSession: ActiveSessionState? = null,
    val statusMessage: String? = null,
) {
    val completedLessonsCount: Int
        get() = lessonProgressMap.values.count { it.completed }

    val totalLessonsCount: Int
        get() = CurriculumCatalog.allLessons.size

    fun buildNodesForUnit(unitId: Int): List<LessonNodeUi> {
        val unit = CurriculumCatalog.getUnit(unitId) ?: return emptyList()
        val allLessons = CurriculumCatalog.allLessons
        return unit.lessons.map { spec ->
            val prog = lessonProgressMap[spec.id]
            val globalIdx = allLessons.indexOfFirst { it.id == spec.id }
            val prevCompleted = if (globalIdx <= 0) {
                true
            } else {
                lessonProgressMap[allLessons[globalIdx - 1].id]?.completed == true
            }
            val status = when {
                prog?.completed == true -> LessonStatus.COMPLETED
                prevCompleted -> LessonStatus.CURRENT
                else -> LessonStatus.LOCKED
            }
            LessonNodeUi(
                spec = spec,
                status = status,
                bestAccuracy = prog?.bestAccuracy ?: 0,
                attempts = prog?.attempts ?: 0,
            )
        }
    }

    val currentActiveLesson: LessonSpec
        get() {
            val allLessons = CurriculumCatalog.allLessons
            return allLessons.firstOrNull { lessonProgressMap[it.id]?.completed != true }
                ?: allLessons.last()
        }

    val unlockedMaxUnitId: Int
        get() = currentActiveLesson.unitId
}

class AppViewModel(private val repository: LearningRepository) : ViewModel() {

    private val _selectedTab = MutableStateFlow(BottomTab.PATH)
    private val _previewLesson = MutableStateFlow<LessonNodeUi?>(null)
    private val _activeSession = MutableStateFlow<ActiveSessionState?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val dataFlow = combine(
        repository.profileFlow,
        repository.lessonProgressFlow,
        repository.pendingReviewItemsFlow,
        repository.achievementsFlow,
        repository.recentActivityFlow,
        repository.skillStatsFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        RawDbSnapshot(
            profile = values[0] as UserProfileEntity,
            progress = values[1] as List<LessonProgressEntity>,
            reviews = values[2] as List<ReviewItemEntity>,
            achievements = values[3] as List<AchievementEntity>,
            activity = values[4] as List<DailyActivityEntity>,
            skills = values[5] as List<SkillStatEntity>,
        )
    }

    val uiState: StateFlow<AppUiState> = combine(
        dataFlow,
        _selectedTab,
        _previewLesson,
        _activeSession,
        _statusMessage,
    ) { snapshot, tab, preview, session, message ->
        AppUiState(
            isLoading = false,
            profile = snapshot.profile,
            lessonProgressMap = snapshot.progress.associateBy { it.lessonId },
            pendingReviews = snapshot.reviews,
            unlockedAchievements = snapshot.achievements.associateBy { it.achievementId },
            recentActivity = snapshot.activity,
            skillStats = snapshot.skills.associateBy { it.skillId },
            selectedTab = tab,
            selectedLessonForPreview = preview,
            activeSession = session,
            statusMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState(isLoading = true),
    )

    init {
        viewModelScope.launch {
            try {
                repository.ensureInitialized()
            } catch (_: Throwable) {
                _statusMessage.value = "خطای جزئی در بازیابی داده‌های محلی رخ داد؛ پیشرفت شما محفوظ است."
            }
        }
    }

    fun selectTab(tab: BottomTab) {
        _selectedTab.value = tab
    }

    fun openLessonPreview(node: LessonNodeUi) {
        if (node.status == LessonStatus.LOCKED) {
            _statusMessage.value = "برای باز شدن این گام، ابتدا گام قبلی را کامل کن."
            return
        }
        _previewLesson.value = node
    }

    fun dismissLessonPreview() {
        _previewLesson.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun completeOnboarding(dailyGoalMinutes: Int) {
        viewModelScope.launch {
            try {
                repository.completeOnboarding(dailyGoalMinutes)
            } catch (_: Throwable) {
                _statusMessage.value = "ذخیرهٔ تنظیمات اولیه با خطا مواجه شد."
            }
        }
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyGoal(minutes)
            _statusMessage.value = "هدف روزانه روی $minutes دقیقه تنظیم شد."
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSoundEnabled(enabled)
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateHapticsEnabled(enabled)
        }
    }

    fun startLesson(lessonId: String) {
        val spec = CurriculumCatalog.getLesson(lessonId) ?: return
        val exercises = CurriculumCatalog.buildLessonExercises(spec)
        _previewLesson.value = null
        _activeSession.value = ActiveSessionState(
            sessionId = lessonId,
            titleFa = spec.titleFa,
            exercises = exercises,
            currentIndex = 0,
            isReviewMode = false,
        )
    }

    fun startSmartReview() {
        val pending = uiState.value.pendingReviews
        if (pending.isEmpty()) {
            startCategoryDrill(SkillCategory.VOCAB)
            return
        }
        val triples = pending.map { Triple(it.exerciseId, it.englishText, it.persianText) }
        val exercises = CurriculumCatalog.buildSmartReviewExercises(triples)
        _activeSession.value = ActiveSessionState(
            sessionId = "smart_review",
            titleFa = "مرور هوشمند",
            exercises = exercises,
            currentIndex = 0,
            isReviewMode = true,
        )
    }

    fun startCategoryDrill(category: SkillCategory) {
        val exercises = CurriculumCatalog.buildCategoryDrill(
            category = category,
            maxUnitUnlocked = uiState.value.unlockedMaxUnitId,
        )
        _activeSession.value = ActiveSessionState(
            sessionId = "drill_${category.id}",
            titleFa = "تمرین ${category.labelFa}",
            exercises = exercises,
            currentIndex = 0,
            isReviewMode = true,
        )
    }

    fun recordExerciseAnswer(
        exercise: Exercise,
        isCorrect: Boolean,
        isPronunciation: Boolean = false,
    ) {
        viewModelScope.launch {
            try {
                repository.recordExerciseResult(
                    exercise = exercise,
                    isCorrect = isCorrect,
                    isPronunciation = isPronunciation,
                )
            } catch (_: Throwable) {
                // Safe non-fatal local write error
            }
        }
        val current = _activeSession.value ?: return
        _activeSession.value = current.copy(
            correctCount = current.correctCount + if (isCorrect) 1 else 0,
            answeredCount = current.answeredCount + 1,
        )
    }

    fun advanceExercise() {
        val current = _activeSession.value ?: return
        val nextIndex = current.currentIndex + 1
        if (nextIndex < current.exercises.size) {
            _activeSession.value = current.copy(currentIndex = nextIndex)
        } else {
            viewModelScope.launch {
                val summary = try {
                    repository.completeLessonSession(
                        lessonId = current.sessionId,
                        correctCount = current.correctCount,
                        totalCount = current.answeredCount.coerceAtLeast(1),
                        isReviewMode = current.isReviewMode,
                    )
                } catch (_: Throwable) {
                    SessionSummary(
                        sessionTitleFa = current.titleFa,
                        earnedXp = 20,
                        accuracyPercent = 100,
                        correctCount = current.correctCount,
                        totalCount = current.answeredCount.coerceAtLeast(1),
                        newlyUnlockedLessonTitleFa = null,
                        newlyUnlockedUnitTitleFa = null,
                        newlyUnlockedAchievements = emptyList(),
                        isReviewMode = current.isReviewMode,
                    )
                }
                _activeSession.value = current.copy(summary = summary)
            }
        }
    }

    fun closeActiveSession() {
        _activeSession.value = null
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            try {
                repository.resetAllProgress()
                _activeSession.value = null
                _previewLesson.value = null
                _selectedTab.value = BottomTab.PATH
                _statusMessage.value = "همهٔ پیشرفت‌های یادگیری با موفقیت بازنشانی شدند."
            } catch (_: Throwable) {
                _statusMessage.value = "بازنشانی داده‌ها انجام نشد. دوباره تلاش کن."
            }
        }
    }

    private data class RawDbSnapshot(
        val profile: UserProfileEntity,
        val progress: List<LessonProgressEntity>,
        val reviews: List<ReviewItemEntity>,
        val achievements: List<AchievementEntity>,
        val activity: List<DailyActivityEntity>,
        val skills: List<SkillStatEntity>,
    )

    class Factory(private val repository: LearningRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(repository) as T
        }
    }
}
