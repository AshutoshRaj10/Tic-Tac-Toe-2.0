package com.aajmove.tictactoe2

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.edit
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aajmove.tictactoe2.ui.theme.TicTacToe20Theme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        setContent {
            TicTacToe20Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SplashBaseColor
                ) {
                    TicTacToe2Root()
                }
            }
        }
    }
}

enum class AppScreen {
    SPLASH, HOME, TUTORIAL_LESSONS, TUTORIAL, TUTORIAL_LESSON_2, TUTORIAL_LESSON_3,
    TUTORIAL_LESSON_4, NEW_GAME, GAME
}

@Composable
fun TicTacToe2Root() {
    val context = LocalContext.current
    val onboardingPreferences = remember(context) {
        context.getSharedPreferences("tutorial_onboarding", Context.MODE_PRIVATE)
    }
    var hasSeenTutorialOnboarding by rememberSaveable {
        mutableStateOf(onboardingPreferences.getBoolean("has_seen_tutorial_onboarding", false))
    }
    var isTutorialOnboardingFlow by rememberSaveable { mutableStateOf(false) }
    var currentScreenName by rememberSaveable { mutableStateOf(AppScreen.SPLASH.name) }
    val currentScreen = remember(currentScreenName) {
        runCatching { AppScreen.valueOf(currentScreenName) }.getOrDefault(AppScreen.HOME)
    }
    fun navigateTo(screen: AppScreen) {
        currentScreenName = screen.name
    }

    fun completeTutorialOnboarding() {
        onboardingPreferences.edit {
            putBoolean("has_seen_tutorial_onboarding", true)
        }
        hasSeenTutorialOnboarding = true
        isTutorialOnboardingFlow = false
    }

    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    var gameSessionId by rememberSaveable { mutableIntStateOf(0) }
    var selectedTimeControlName by rememberSaveable { mutableStateOf(TimeControl.RAPID_10.name) }
    val selectedTimeControl = remember(selectedTimeControlName) {
        runCatching { TimeControl.valueOf(selectedTimeControlName) }.getOrDefault(TimeControl.RAPID_10)
    }
    var startingPlayerName by rememberSaveable { mutableStateOf(Player.X.name) }
    val startingPlayer = remember(startingPlayerName) {
        runCatching { Player.valueOf(startingPlayerName) }.getOrDefault(Player.X)
    }
    val defaultPlayer1 = stringResource(R.string.default_player_1)
    val defaultPlayer2 = stringResource(R.string.default_player_2)
    var playerXName by rememberSaveable { mutableStateOf(defaultPlayer1) }
    var playerOName by rememberSaveable { mutableStateOf(defaultPlayer2) }
    var currentTutorialStep by rememberSaveable { mutableIntStateOf(0) }
    var furthestUnlockedStep by rememberSaveable { mutableIntStateOf(0) }
    var tutorialResetKey1 by rememberSaveable { mutableIntStateOf(0) }
    var tutorialResetKey2 by rememberSaveable { mutableIntStateOf(0) }
    var tutorialResetKey3 by rememberSaveable { mutableIntStateOf(0) }
    var tutorialResetKey4 by rememberSaveable { mutableIntStateOf(0) }

    fun startTutorialLessons() {
        isTutorialOnboardingFlow = !hasSeenTutorialOnboarding
        navigateTo(AppScreen.TUTORIAL_LESSONS)
    }

    fun exitTutorialLessons() {
        if (isTutorialOnboardingFlow) completeTutorialOnboarding()
        navigateTo(AppScreen.HOME)
    }

    fun resetTutorialLesson(lesson: Int) {
        currentTutorialStep = 0
        furthestUnlockedStep = 0
        when (lesson) {
            1 -> tutorialResetKey1 += 1
            2 -> tutorialResetKey2 += 1
            3 -> tutorialResetKey3 += 1
            4 -> tutorialResetKey4 += 1
        }
    }

    fun recordTutorialProgress(step: Int) {
        furthestUnlockedStep = maxOf(furthestUnlockedStep, step)
    }

    fun resetTutorialProgress(step: Int) {
        furthestUnlockedStep = step
    }

    fun changeTutorialStep(step: Int) {
        currentTutorialStep = step
        recordTutorialProgress(step)
    }

    fun handleTutorialBack() {
        if (currentTutorialStep > 0) {
            changeTutorialStep(currentTutorialStep - 1)
        }
    }

    fun handleTutorialForward() {
        if (currentTutorialStep < furthestUnlockedStep) {
            changeTutorialStep(currentTutorialStep + 1)
        }
    }

    fun enterTutorialLesson(screen: AppScreen) {
        currentTutorialStep = 0
        furthestUnlockedStep = 0
        when (screen) {
            AppScreen.TUTORIAL -> tutorialResetKey1 += 1
            AppScreen.TUTORIAL_LESSON_2 -> tutorialResetKey2 += 1
            AppScreen.TUTORIAL_LESSON_3 -> tutorialResetKey3 += 1
            AppScreen.TUTORIAL_LESSON_4 -> tutorialResetKey4 += 1
            else -> Unit
        }
        navigateTo(screen)
    }

    fun selectTutorialLesson(lesson: Int) {
        val screen = when (lesson) {
            1 -> AppScreen.TUTORIAL
            2 -> AppScreen.TUTORIAL_LESSON_2
            3 -> AppScreen.TUTORIAL_LESSON_3
            4 -> AppScreen.TUTORIAL_LESSON_4
            else -> error("Unknown tutorial lesson: $lesson")
        }
        enterTutorialLesson(screen)
    }

    BackHandler(
        enabled = currentScreen == AppScreen.TUTORIAL_LESSONS ||
            currentScreen == AppScreen.TUTORIAL ||
            currentScreen == AppScreen.TUTORIAL_LESSON_2 ||
            currentScreen == AppScreen.TUTORIAL_LESSON_3 ||
            currentScreen == AppScreen.TUTORIAL_LESSON_4 ||
            currentScreen == AppScreen.NEW_GAME ||
            currentScreen == AppScreen.GAME
    ) {
        when (currentScreen) {
            AppScreen.GAME -> showExitDialog = true
            AppScreen.TUTORIAL, AppScreen.TUTORIAL_LESSON_2,
            AppScreen.TUTORIAL_LESSON_3, AppScreen.TUTORIAL_LESSON_4 ->
                navigateTo(AppScreen.TUTORIAL_LESSONS)
            AppScreen.NEW_GAME -> navigateTo(AppScreen.HOME)
            AppScreen.TUTORIAL_LESSONS -> exitTutorialLessons()
            else -> Unit
        }
    }

    if (showExitDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.leave_game_title),
            message = stringResource(R.string.leave_game_message),
            confirmText = stringResource(R.string.action_yes),
            dismissText = stringResource(R.string.action_no),
            onDismiss = { showExitDialog = false },
            onConfirm = {
                showExitDialog = false
                navigateTo(AppScreen.NEW_GAME)
            }
        )
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            if (initialState == AppScreen.SPLASH && targetState == AppScreen.HOME) {
                EnterTransition.None togetherWith ExitTransition.None
            } else if (targetState.ordinal > initialState.ordinal) {
                (slideInHorizontally(tween(320)) { width -> width } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(320)) { width -> -width / 3 } + fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(320)) { width -> -width / 3 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(320)) { width -> width } + fadeOut(tween(180)))
            }
        },
        label = "screenTransition"
    ) { screen ->
        when (screen) {
            AppScreen.SPLASH -> SplashScreen(
                onFinished = { navigateTo(AppScreen.HOME) }
            )

            AppScreen.HOME -> HomeScreen(
                onPassAndPlayClick = { navigateTo(AppScreen.NEW_GAME) },
                onTutorialClick = { startTutorialLessons() },
                showTutorialSpotlight = !hasSeenTutorialOnboarding,
                onSkipTutorialOnboarding = { completeTutorialOnboarding() }
            )

            AppScreen.TUTORIAL_LESSONS -> TutorialLessonsScreen(
                onBackToHome = { exitTutorialLessons() },
                isOnboardingSpotlight = isTutorialOnboardingFlow && !hasSeenTutorialOnboarding,
                onSelectLesson = {
                    if (it == 1 && isTutorialOnboardingFlow) completeTutorialOnboarding()
                    selectTutorialLesson(it)
                }
            )

            AppScreen.TUTORIAL -> TutorialGameScreen(
                onBackToHome = { navigateTo(AppScreen.TUTORIAL_LESSONS) },
                onMoveToLesson2 = { enterTutorialLesson(AppScreen.TUTORIAL_LESSON_2) },
                progress = TutorialProgressControls(
                    step = currentTutorialStep,
                    furthestStep = furthestUnlockedStep,
                    onStepChange = { changeTutorialStep(it) },
                    onProgress = { recordTutorialProgress(it) },
                    onProgressReset = { resetTutorialProgress(it) },
                    onBack = { handleTutorialBack() },
                    onForward = { handleTutorialForward() },
                    onReset = { resetTutorialLesson(1) }
                ),
                resetKey = tutorialResetKey1
            )

            AppScreen.TUTORIAL_LESSON_2 -> TutorialLesson2Screen(
                onBackToHome = { navigateTo(AppScreen.TUTORIAL_LESSONS) },
                onMoveToLesson3 = { enterTutorialLesson(AppScreen.TUTORIAL_LESSON_3) },
                progress = TutorialProgressControls(
                    step = currentTutorialStep,
                    furthestStep = furthestUnlockedStep,
                    onStepChange = { changeTutorialStep(it) },
                    onProgress = { recordTutorialProgress(it) },
                    onProgressReset = { resetTutorialProgress(it) },
                    onBack = { handleTutorialBack() },
                    onForward = { handleTutorialForward() },
                    onReset = { resetTutorialLesson(2) }
                ),
                resetKey = tutorialResetKey2
            )

            AppScreen.TUTORIAL_LESSON_3 -> TutorialLesson3Screen(
                onBackToHome = { navigateTo(AppScreen.TUTORIAL_LESSONS) },
                onMoveToLesson4 = { enterTutorialLesson(AppScreen.TUTORIAL_LESSON_4) },
                progress = TutorialProgressControls(
                    step = currentTutorialStep,
                    furthestStep = furthestUnlockedStep,
                    onStepChange = { changeTutorialStep(it) },
                    onProgress = { recordTutorialProgress(it) },
                    onProgressReset = { resetTutorialProgress(it) },
                    onBack = { handleTutorialBack() },
                    onForward = { handleTutorialForward() },
                    onReset = { resetTutorialLesson(3) }
                ),
                resetKey = tutorialResetKey3
            )

            AppScreen.TUTORIAL_LESSON_4 -> TutorialLesson4Screen(
                onBackToHome = { navigateTo(AppScreen.TUTORIAL_LESSONS) },
                onGoToMainMenu = { navigateTo(AppScreen.HOME) },
                progress = TutorialProgressControls(
                    step = currentTutorialStep,
                    furthestStep = furthestUnlockedStep,
                    onStepChange = { changeTutorialStep(it) },
                    onProgress = { recordTutorialProgress(it) },
                    onProgressReset = { resetTutorialProgress(it) },
                    onBack = { handleTutorialBack() },
                    onForward = { handleTutorialForward() },
                    onReset = { resetTutorialLesson(4) }
                ),
                resetKey = tutorialResetKey4
            )

            AppScreen.NEW_GAME -> NewGameScreen(
                selectedTimeControl = selectedTimeControl,
                onTimeControlChange = { selectedTimeControlName = it.name },
                startingPlayer = startingPlayer,
                onStartingPlayerChange = { startingPlayerName = it.name },
                playerXName = playerXName,
                playerOName = playerOName,
                onPlayerXNameChange = { playerXName = it.take(20) },
                onPlayerONameChange = { playerOName = it.take(20) },
                onSwapNames = {
                    val normalizedX = playerXName.ifBlank { defaultPlayer1 }
                    val normalizedO = playerOName.ifBlank { defaultPlayer2 }
                    playerXName = normalizedO
                    playerOName = normalizedX
                },
                onBackClick = { navigateTo(AppScreen.HOME) },
                onStartGameClick = {
                    if (playerXName.isBlank()) playerXName = defaultPlayer1
                    if (playerOName.isBlank()) playerOName = defaultPlayer2
                    gameSessionId += 1
                    navigateTo(AppScreen.GAME)
                }
            )

            AppScreen.GAME -> key(gameSessionId) {
                GameScreen(
                    timeControl = selectedTimeControl,
                    startingPlayer = startingPlayer,
                    playerXName = playerXName.ifBlank { defaultPlayer1 },
                    playerOName = playerOName.ifBlank { defaultPlayer2 },
                    onExitToMenu = { showExitDialog = true }
                )
            }
        }
    }
}

