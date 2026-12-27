package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.EnglishTtsController
import com.example.data.local.AppDatabase
import com.example.data.local.LearningRepository
import com.example.domain.BottomTab
import com.example.ui.AppViewModel
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.HomePathScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MutedSlateBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NearBlack
import com.example.ui.theme.SoftBlue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = AppDatabase.getInstance(applicationContext)
        val repository = LearningRepository(database.learningDao())

        setContent {
            MyApplicationTheme {
                // Force full Persian RTL layout across the entire application
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val viewModel: AppViewModel = viewModel(
                        factory = AppViewModel.Factory(repository),
                    )
                    AmirAppRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AmirAppRoot(viewModel: AppViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ttsController = remember(context) { EnglishTtsController(context) }
    val ttsReady by ttsController.isReady.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(ttsController) {
        onDispose { ttsController.release() }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NearBlack),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = ElectricBlue)
        }
        return
    }

    // First-launch onboarding (shown only until completed or data reset)
    if (!uiState.profile.onboardingCompleted) {
        OnboardingScreen(
            onFinishOnboarding = { goal -> viewModel.completeOnboarding(goal) },
        )
        return
    }

    // Active full-screen Lesson Player
    val session = uiState.activeSession
    if (session != null) {
        LessonScreen(
            session = session,
            ttsReady = ttsReady,
            soundEnabled = uiState.profile.soundEnabled,
            hapticsEnabled = uiState.profile.hapticsEnabled,
            onSpeak = { text, slow ->
                ttsController.speak(text = text, slow = slow, enabled = uiState.profile.soundEnabled)
            },
            onRecordAnswer = { ex, ok, isPron ->
                viewModel.recordExerciseAnswer(ex, ok, isPron)
            },
            onAdvance = { viewModel.advanceExercise() },
            onExit = {
                ttsController.stop()
                viewModel.closeActiveSession()
            },
        )
        return
    }

    // Main 5-tab RTL Scaffold
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NearBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = NavyCard,
                    contentColor = CrispWhite,
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkNavy,
                contentColor = CrispWhite,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
            ) {
                BottomTab.entries.forEach { tab ->
                    val selected = uiState.selectedTab == tab
                    val icon = when (tab) {
                        BottomTab.PATH -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
                        BottomTab.PRACTICE -> if (selected) Icons.Rounded.Psychology else Icons.Outlined.Psychology
                        BottomTab.ACHIEVEMENTS -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                        BottomTab.PROGRESS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
                        BottomTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        modifier = Modifier.testTag("nav_${tab.route}"),
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.labelFa,
                            )
                        },
                        label = {
                            Text(
                                text = tab.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SoftBlue,
                            selectedTextColor = CrispWhite,
                            indicatorColor = NavyBlue,
                            unselectedIconColor = MutedSlateBlue,
                            unselectedTextColor = MutedSlateBlue,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (uiState.selectedTab) {
            BottomTab.PATH -> HomePathScreen(
                uiState = uiState,
                onNodeClick = viewModel::openLessonPreview,
                onDismissPreview = viewModel::dismissLessonPreview,
                onStartLesson = viewModel::startLesson,
                modifier = contentModifier,
            )

            BottomTab.PRACTICE -> PracticeScreen(
                uiState = uiState,
                onStartSmartReview = viewModel::startSmartReview,
                onStartCategoryDrill = viewModel::startCategoryDrill,
                modifier = contentModifier,
            )

            BottomTab.ACHIEVEMENTS -> AchievementsScreen(
                uiState = uiState,
                modifier = contentModifier,
            )

            BottomTab.PROGRESS -> ProgressScreen(
                uiState = uiState,
                modifier = contentModifier,
            )

            BottomTab.SETTINGS -> SettingsScreen(
                uiState = uiState,
                onUpdateDailyGoal = viewModel::updateDailyGoal,
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics,
                onResetAllProgress = viewModel::resetAllProgress,
                modifier = contentModifier,
            )
        }
    }
}
