package com.ashutosh.tictactoe2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.ashutosh.tictactoe2.ui.theme.TicTacToe20Theme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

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
    SPLASH, HOME, TUTORIAL, TUTORIAL_LESSON_2, NEW_GAME, GAME
}

@Composable
fun TicTacToe2Root() {
    var currentScreenName by rememberSaveable { mutableStateOf(AppScreen.SPLASH.name) }
    val currentScreen = remember(currentScreenName) {
        runCatching { AppScreen.valueOf(currentScreenName) }.getOrDefault(AppScreen.HOME)
    }
    fun navigateTo(screen: AppScreen) {
        currentScreenName = screen.name
    }

    var showExitDialog by rememberSaveable { mutableStateOf(false) }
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

    BackHandler(
        enabled = currentScreen == AppScreen.TUTORIAL ||
            currentScreen == AppScreen.TUTORIAL_LESSON_2 ||
            currentScreen == AppScreen.NEW_GAME ||
            currentScreen == AppScreen.GAME
    ) {
        when (currentScreen) {
            AppScreen.GAME -> showExitDialog = true
            AppScreen.NEW_GAME, AppScreen.TUTORIAL, AppScreen.TUTORIAL_LESSON_2 ->
                navigateTo(AppScreen.HOME)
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
                onTutorialClick = { navigateTo(AppScreen.TUTORIAL) }
            )

            AppScreen.TUTORIAL -> TutorialGameScreen(
                onBackToHome = { navigateTo(AppScreen.HOME) },
                onMoveToLesson2 = { navigateTo(AppScreen.TUTORIAL_LESSON_2) }
            )

            AppScreen.TUTORIAL_LESSON_2 -> TutorialLesson2Screen(
                onBackToHome = { navigateTo(AppScreen.HOME) },
                onMoveToLesson3 = { navigateTo(AppScreen.HOME) }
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
                    val temp = playerXName
                    playerXName = playerOName
                    playerOName = temp
                },
                onBackClick = { navigateTo(AppScreen.HOME) },
                onStartGameClick = {
                    if (playerXName.isBlank()) playerXName = defaultPlayer1
                    if (playerOName.isBlank()) playerOName = defaultPlayer2
                    navigateTo(AppScreen.GAME)
                }
            )

            AppScreen.GAME -> GameScreen(
                timeControl = selectedTimeControl,
                startingPlayer = startingPlayer,
                playerXName = playerXName.ifBlank { defaultPlayer1 },
                playerOName = playerOName.ifBlank { defaultPlayer2 },
                onExitToMenu = { showExitDialog = true }
            )
        }
    }
}
