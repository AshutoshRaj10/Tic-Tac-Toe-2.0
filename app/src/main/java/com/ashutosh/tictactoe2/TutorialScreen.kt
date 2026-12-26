package com.ashutosh.tictactoe2

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

private sealed interface TutorialTarget {
    data object FullBoard : TutorialTarget
    data class BigBoard(val index: Int) : TutorialTarget
    data class Cell(val bigIndex: Int, val smallIndex: Int) : TutorialTarget
}

private enum class TutorialAction {
    NEXT,
    LESSON_2,
    LESSON_3,
    MAIN_MENU
}

private enum class TutorialCardPlacement {
    TARGET_ADJACENT,
    LESSON_2_BELOW_BOARD
}

internal data class TutorialProgressControls(
    val step: Int,
    val furthestStep: Int,
    val onStepChange: (Int) -> Unit,
    val onProgress: (Int) -> Unit,
    val onProgressReset: (Int) -> Unit,
    val onBack: () -> Unit,
    val onForward: () -> Unit,
    val onReset: () -> Unit
) {
    val canGoBack: Boolean get() = step > 0
    val canGoForward: Boolean get() = step < furthestStep
}

private data class TutorialStep(
    val target: TutorialTarget,
    val caption: String,
    val action: TutorialAction? = null,
    val secondaryTarget: TutorialTarget? = null
)

@Composable
internal fun TutorialLessonsScreen(
    onBackToHome: () -> Unit,
    onSelectLesson: (Int) -> Unit,
    isOnboardingSpotlight: Boolean = false
) {
    var lessonOneBounds by remember { mutableStateOf<Rect?>(null) }
    var topBarBounds by remember { mutableStateOf<Rect?>(null) }
    var scrimOrigin by remember { mutableStateOf(Offset.Zero) }
    val lessons = listOf(
        1 to "Basic Mechanics",
        2 to "Capture a Box",
        3 to "Win a game",
        4 to "Free Move"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val cardsHeight = maxOf(maxHeight * 0.6f, 74.dp * 4f + 12.dp * 3f)
            Column(
                modifier = Modifier
                    .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { topBarBounds = it.boundsInRoot() }
                ) {
                    GameTopBar(
                        isLive = true,
                        timeControlLabel = "Tutorial",
                        onExitToMenu = onBackToHome
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardsHeight),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        lessons.forEach { (lessonNumber, subtitle) ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassColor)
                                    .border(
                                        if (isOnboardingSpotlight && lessonNumber == 1) 1.5.dp else 1.dp,
                                        if (isOnboardingSpotlight && lessonNumber == 1) TutorialRed else GlassBorderColor,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .then(
                                        if (isOnboardingSpotlight && lessonNumber == 1) {
                                            Modifier.onGloballyPositioned {
                                                lessonOneBounds = it.boundsInRoot()
                                            }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Lesson $lessonNumber",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                    Text(
                                        text = subtitle,
                                        color = MutedText,
                                        fontSize = 16.sp
                                    )
                                }
                                Button(
                                    onClick = { onSelectLesson(lessonNumber) },
                                    enabled = !isOnboardingSpotlight || lessonNumber == 1,
                                    modifier = Modifier.heightIn(min = 50.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        "Start",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }

        if (isOnboardingSpotlight) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .onGloballyPositioned { scrimOrigin = it.boundsInRoot().topLeft }
            ) {
                drawRect(Color.Black.copy(alpha = 0.65f))
                val inset = 4.dp.toPx()
                fun clearTarget(target: Rect) {
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(
                            target.left - scrimOrigin.x - inset,
                            target.top - scrimOrigin.y - inset
                        ),
                        size = Size(target.width + inset * 2f, target.height + inset * 2f),
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        blendMode = BlendMode.Clear
                    )
                }
                lessonOneBounds?.let(::clearTarget)
                topBarBounds?.let { bounds ->
                    val backButtonSize = 48.dp.toPx()
                    clearTarget(
                        Rect(
                            left = bounds.left,
                            top = bounds.top + (bounds.height - backButtonSize) / 2f,
                            right = bounds.left + backButtonSize,
                            bottom = bounds.top + (bounds.height + backButtonSize) / 2f
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun TutorialGameScreen(
    onBackToHome: () -> Unit,
    onMoveToLesson2: () -> Unit,
    progress: TutorialProgressControls,
    initialLesson: Int = 1,
    resetKey: Int = 0
) {
    var computerMovePlayed by rememberSaveable(initialLesson, resetKey) { mutableStateOf(false) }
    var showBox7AfterComputerMove by rememberSaveable(initialLesson, resetKey) { mutableStateOf(false) }
    var encodedMoves by rememberSaveable(initialLesson, resetKey) { mutableStateOf(listOf<Int>()) }
    val stepIndex = progress.step
    val visibleMoveCount = when (stepIndex) {
        in 0..2 -> 0
        3 -> 1
        4, 5 -> 2
        else -> 3
    }
    val history = remember(encodedMoves, visibleMoveCount) {
        GameEngine.replayHistory(Player.X, encodedMoves.take(visibleMoveCount))
    }
    val gameState = history.last()

    LaunchedEffect(stepIndex) {
        if (stepIndex == 4) {
            computerMovePlayed = false
            showBox7AfterComputerMove = false
            delay(300.milliseconds)
            val currentHistory = GameEngine.replayHistory(Player.X, encodedMoves.take(2))
            if (currentHistory.size == 2) {
                val currentState = currentHistory.last()
                val computerMove = GameEngine.makeMove(currentState, 0, 7)
                check(computerMove != currentState) { "Tutorial computer move (0, 7) was not legal." }
                if (encodedMoves.size < 2) {
                    encodedMoves = encodedMoves + (0 * 9 + 7)
                }
            } else {
                check(
                    currentHistory.size == 3 && currentHistory.last().lastMove == (0 to 7)
                ) { "Tutorial history is invalid at the computer move." }
            }
            computerMovePlayed = true
            progress.onProgress(5)
            delay(650.milliseconds)
            showBox7AfterComputerMove = true
        } else {
            computerMovePlayed = false
            showBox7AfterComputerMove = false
        }
    }

    val tutorialStep = when (stepIndex) {
        0 -> TutorialStep(TutorialTarget.FullBoard, "3x3 Big box", TutorialAction.NEXT)
        1 -> TutorialStep(TutorialTarget.BigBoard(8), "3x3 Small Box", TutorialAction.NEXT)
        2 -> TutorialStep(
            TutorialTarget.Cell(8, 0),
            "Send Opponent to Top-Left Small-Box.",
            secondaryTarget = TutorialTarget.BigBoard(8)
        )
        3 -> TutorialStep(TutorialTarget.BigBoard(0), "Computer must play here.", TutorialAction.NEXT)
        4 -> if (computerMovePlayed) {
            TutorialStep(
                TutorialTarget.Cell(0, 7),
                "Computer sent you to Bottom-Mid Small Box.",
                secondaryTarget = if (showBox7AfterComputerMove) {
                    TutorialTarget.BigBoard(7)
                } else {
                    null
                },
                action = if (showBox7AfterComputerMove) TutorialAction.NEXT else null
            )
        } else {
            TutorialStep(TutorialTarget.BigBoard(0), "Computer must play here.")
        }
        5 -> TutorialStep(
            TutorialTarget.BigBoard(7),
            "Play anywhere in the box",
            secondaryTarget = TutorialTarget.Cell(0, 7)
        )
        else -> TutorialStep(
            TutorialTarget.BigBoard(encodedMoves.getOrNull(2)?.rem(9)?.coerceIn(0, 8) ?: 0),
            "Computer has to play here now.",
            TutorialAction.LESSON_2
        )
    }

    fun onCellClick(bigIndex: Int, smallIndex: Int) {
        val isExpectedMove = when (stepIndex) {
            2 -> bigIndex == 8 && smallIndex == 0
            5 -> bigIndex == 7
            else -> false
        }
        if (!isExpectedMove) return

        val updatedState = GameEngine.makeMove(gameState, bigIndex, smallIndex)
        if (updatedState == gameState) return

        val encodedMove = bigIndex * 9 + smallIndex
        val previousFutureMove = encodedMoves.getOrNull(visibleMoveCount)
        val branchedHistory = stepIndex == 5 && previousFutureMove != encodedMove
        encodedMoves = encodedMoves.take(visibleMoveCount) + encodedMove
        if (branchedHistory) {
            progress.onProgressReset(stepIndex + 1)
        }
        if (stepIndex == 2) {
            progress.onStepChange(3)
        } else {
            progress.onStepChange(6)
        }
    }

    val boardContent: @Composable (Modifier) -> Unit = { boardModifier ->
        BoxWithConstraints(
            modifier = boardModifier,
            contentAlignment = Alignment.Center
        ) {
            val boardSide = minOf(maxWidth, maxHeight)
            Box(
                modifier = Modifier.size(boardSide)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (bigRow in 0..2) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (bigCol in 0..2) {
                                    val bigIndex = bigRow * 3 + bigCol
                                    val canPlayHere =
                                        (stepIndex == 2 && bigIndex == 8) ||
                                            (stepIndex == 5 && bigIndex == 7)
                                    val isPlayable = canPlayHere &&
                                        gameState.isBoardPlayable(bigIndex)
                                    BigBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        bigIndex = bigIndex,
                                        smallBoard = gameState.boards[bigIndex],
                                        isPlayable = isPlayable,
                                        highlightLines = false,
                                        contentAlpha = 1f,
                                        lastMove = gameState.lastMove,
                                        onCellClick = { smallIndex ->
                                            onCellClick(bigIndex, smallIndex)
                                        },
                                        allowedCell = if (stepIndex == 2) 8 to 0 else null
                                    )
                                }
                            }
                        }
                    }
                }

                TutorialOverlay(
                    target = tutorialStep.target,
                    secondaryTarget = tutorialStep.secondaryTarget,
                    caption = tutorialStep.caption,
                    action = tutorialStep.action,
                    onAction = {
                        when (tutorialStep.action) {
                            TutorialAction.NEXT -> progress.onStepChange(stepIndex + 1)
                            TutorialAction.LESSON_2 -> onMoveToLesson2()
                            TutorialAction.LESSON_3 -> Unit
                            TutorialAction.MAIN_MENU -> onBackToHome()
                            null -> Unit
                        }
                    }
                )
            }
        }
    }

    val topBarContent: @Composable () -> Unit = {
        GameTopBar(
            isLive = true,
            timeControlLabel = "Lesson 1",
            onExitToMenu = onBackToHome
        )
    }
    val playerOBar: @Composable () -> Unit = {
        PlayerBar(
            label = "Computer",
            symbol = "O",
            score = gameState.oScore,
            color = OColor,
            onLightColor = OOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.O
        )
    }
    val playerXBar: @Composable () -> Unit = {
        PlayerBar(
            label = "You",
            symbol = "X",
            score = gameState.xScore,
            color = XColor,
            onLightColor = XOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.X
        )
    }
    val bottomActionBar: @Composable () -> Unit = {
        GameActionBar(
            canGoBack = progress.canGoBack,
            canGoForward = progress.canGoForward,
            canReopenResult = false,
            onNewClick = progress.onReset,
            onBackClick = progress.onBack,
            onForwardClick = progress.onForward
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeCompact = maxWidth > maxHeight * 1.1f
        if (isLandscapeCompact) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                boardContent(Modifier.weight(1f).fillMaxHeight())
                Column(
                    modifier = Modifier
                        .widthIn(min = 240.dp, max = 360.dp)
                        .weight(0.85f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    topBarContent()
                    playerOBar()
                    playerXBar()
                    bottomActionBar()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topBarContent()
                playerOBar()
                boardContent(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                playerXBar()
                bottomActionBar()
            }
        }
    }
}

@Composable
internal fun TutorialLesson2Screen(
    onBackToHome: () -> Unit,
    onMoveToLesson3: () -> Unit,
    progress: TutorialProgressControls,
    resetKey: Int = 0
) {
    var encodedMoves by rememberSaveable(resetKey) {
        mutableStateOf(listOf(8 * 9 + 0, 0 * 9 + 8, 8 * 9 + 3, 3 * 9 + 8))
    }
    val stepIndex = progress.step
    val visibleMoveCount = if (stepIndex == 0) 4 else 5
    val history = remember(encodedMoves, visibleMoveCount) {
        GameEngine.replayHistory(Player.X, encodedMoves.take(visibleMoveCount))
    }
    val gameState = history.last()

    val tutorialStep = when (stepIndex) {
        0 -> TutorialStep(TutorialTarget.Cell(8, 6), "Play here to capture")
        1 -> TutorialStep(TutorialTarget.BigBoard(8), "Good job!", TutorialAction.NEXT)
        else -> TutorialStep(TutorialTarget.BigBoard(8), "Good job!", TutorialAction.LESSON_3)
    }

    fun onTutorialCellClick(bigIndex: Int, smallIndex: Int) {
        if (stepIndex != 0 || bigIndex != 8 || smallIndex != 6) return

        if (encodedMoves.size == 4) {
            val updatedState = GameEngine.makeMove(gameState, bigIndex, smallIndex)
            if (updatedState == gameState) return
            encodedMoves = encodedMoves + (bigIndex * 9 + smallIndex)
        }
        progress.onStepChange(1)
    }

    val boardContent: @Composable (Modifier) -> Unit = { boardModifier ->
        BoxWithConstraints(
            modifier = boardModifier,
            contentAlignment = Alignment.TopCenter
        ) {
            val boardSide = minOf(maxWidth, maxHeight)
            Box(modifier = Modifier.size(boardSide)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (bigRow in 0..2) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (bigCol in 0..2) {
                                    val bigIndex = bigRow * 3 + bigCol
                                    val smallBoard = gameState.boards[bigIndex]
                                    val isPlayable = stepIndex == 0 &&
                                        bigIndex == 8 &&
                                        gameState.isBoardPlayable(bigIndex)
                                    val contentAlpha by animateFloatAsState(
                                        targetValue = when {
                                            smallBoard.status == BoardStatus.DRAW -> 0.35f
                                            smallBoard.status.isFinished() -> 0.25f
                                            gameState.isBoardPlayable(bigIndex) -> 1f
                                            else -> 0.32f
                                        },
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "boxAlpha"
                                    )
                                    BigBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        bigIndex = bigIndex,
                                        smallBoard = smallBoard,
                                        isPlayable = isPlayable,
                                        highlightLines = false,
                                        contentAlpha = contentAlpha,
                                        lastMove = gameState.lastMove,
                                        onCellClick = { smallIndex ->
                                            onTutorialCellClick(bigIndex, smallIndex)
                                        },
                                        allowedCell = if (stepIndex == 0) 8 to 6 else null
                                    )
                                }
                            }
                        }
                    }
                }

                TutorialOverlay(
                    target = tutorialStep.target,
                    secondaryTarget = tutorialStep.secondaryTarget,
                    caption = tutorialStep.caption,
                    action = tutorialStep.action,
                    cardPlacement = TutorialCardPlacement.LESSON_2_BELOW_BOARD,
                    onAction = {
                        when (tutorialStep.action) {
                            TutorialAction.NEXT -> progress.onStepChange(2)
                            TutorialAction.LESSON_3 -> onMoveToLesson3()
                            else -> Unit
                        }
                    }
                )
            }
        }
    }

    val topBarContent: @Composable () -> Unit = {
        GameTopBar(
            isLive = true,
            timeControlLabel = "Lesson 2",
            onExitToMenu = onBackToHome
        )
    }
    val playerOBar: @Composable () -> Unit = {
        PlayerBar(
            label = "Computer",
            symbol = "O",
            score = gameState.oScore,
            color = OColor,
            onLightColor = OOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.O
        )
    }
    val playerXBar: @Composable () -> Unit = {
        PlayerBar(
            label = "You",
            symbol = "X",
            score = gameState.xScore,
            color = XColor,
            onLightColor = XOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.X
        )
    }
    val bottomActionBar: @Composable () -> Unit = {
        GameActionBar(
            canGoBack = progress.canGoBack,
            canGoForward = progress.canGoForward,
            canReopenResult = false,
            onNewClick = progress.onReset,
            onBackClick = progress.onBack,
            onForwardClick = progress.onForward
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeCompact = maxWidth > maxHeight * 1.1f
        if (isLandscapeCompact) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                boardContent(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .zIndex(1f)
                )
                Column(
                    modifier = Modifier
                        .widthIn(min = 240.dp, max = 360.dp)
                        .weight(0.85f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    topBarContent()
                    playerOBar()
                    playerXBar()
                    bottomActionBar()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topBarContent()
                playerOBar()
                boardContent(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .zIndex(1f)
                )
                playerXBar()
                bottomActionBar()
            }
        }
    }
}

@Composable
internal fun TutorialLesson3Screen(
    onBackToHome: () -> Unit,
    onMoveToLesson4: () -> Unit,
    progress: TutorialProgressControls,
    resetKey: Int = 0
) {
    val stepIndex = progress.step
    val initialGameState = remember { lesson3InitialGameState() }
    val wonGameState = remember(initialGameState) {
        GameEngine.makeMove(initialGameState, 6, 0)
    }
    val gameState = if (stepIndex == 0) initialGameState else wonGameState
    var showWinDialog by rememberSaveable(resetKey) { mutableStateOf(false) }
    var hasShownWinDialogOnce by rememberSaveable(resetKey) { mutableStateOf(false) }

    LaunchedEffect(stepIndex) {
        if (stepIndex == 0) {
            showWinDialog = false
            hasShownWinDialogOnce = false
        }
    }

    val winningLine = remember(gameState.boards) {
        GameEngine.findWinningLine(gameState.boards)
    }

    fun onTutorialCellClick(bigIndex: Int, smallIndex: Int) {
        if (stepIndex != 0 || bigIndex != 6 || smallIndex != 0) return

        val updatedState = GameEngine.makeMove(gameState, bigIndex, smallIndex)
        check(updatedState.gameResult == GameResult.WON_X) {
            "Lesson 3 winning move (6, 0) did not produce an X win."
        }
        progress.onStepChange(1)
    }

    val boardContent: @Composable (Modifier) -> Unit = { boardModifier ->
        BoxWithConstraints(
            modifier = boardModifier,
            contentAlignment = Alignment.TopCenter
        ) {
            val boardSide = minOf(maxWidth, maxHeight)
            Box(modifier = Modifier.size(boardSide)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (bigRow in 0..2) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (bigCol in 0..2) {
                                    val bigIndex = bigRow * 3 + bigCol
                                    val smallBoard = gameState.boards[bigIndex]
                                    val isPlayable = stepIndex == 0 &&
                                        bigIndex == 6 &&
                                        gameState.isBoardPlayable(bigIndex)
                                    val contentAlpha by animateFloatAsState(
                                        targetValue = when {
                                            smallBoard.status == BoardStatus.DRAW -> 0.35f
                                            smallBoard.status.isFinished() -> 0.25f
                                            gameState.isBoardPlayable(bigIndex) -> 1f
                                            else -> 0.32f
                                        },
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "lesson3BoxAlpha"
                                    )
                                    BigBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        bigIndex = bigIndex,
                                        smallBoard = smallBoard,
                                        isPlayable = isPlayable,
                                        highlightLines = false,
                                        contentAlpha = contentAlpha,
                                        lastMove = gameState.lastMove,
                                        onCellClick = { smallIndex ->
                                            onTutorialCellClick(bigIndex, smallIndex)
                                        },
                                        allowedCell = if (stepIndex == 0) 6 to 0 else null
                                    )
                                }
                            }
                        }
                    }

                    if (stepIndex > 0 && winningLine != null) {
                        WinningSlashOverlay(
                            winningLine = winningLine,
                            winnerColor = XColor,
                            onAnimationFinished = {
                                if (!hasShownWinDialogOnce) {
                                    showWinDialog = true
                                    hasShownWinDialogOnce = true
                                }
                            }
                        )
                    }
                }

                if (stepIndex == 0) {
                    TutorialOverlay(
                        target = TutorialTarget.Cell(6, 0),
                        secondaryTarget = null,
                        caption = "Play here to win!",
                        action = null,
                        cardPlacement = TutorialCardPlacement.LESSON_2_BELOW_BOARD,
                        onAction = {}
                    )
                }
            }
        }
    }

    val topBarContent: @Composable () -> Unit = {
        GameTopBar(
            isLive = true,
            timeControlLabel = "Lesson 3",
            onExitToMenu = onBackToHome
        )
    }
    val playerOBar: @Composable () -> Unit = {
        PlayerBar(
            label = "Computer",
            symbol = "O",
            score = gameState.oScore,
            color = OColor,
            onLightColor = OOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.O
        )
    }
    val playerXBar: @Composable () -> Unit = {
        PlayerBar(
            label = "You",
            symbol = "X",
            score = gameState.xScore,
            color = XColor,
            onLightColor = XOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.X
        )
    }
    val bottomActionBar: @Composable () -> Unit = {
        GameActionBar(
            canGoBack = progress.canGoBack,
            canGoForward = progress.canGoForward,
            canReopenResult = false,
            onNewClick = progress.onReset,
            onBackClick = progress.onBack,
            onForwardClick = progress.onForward
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeCompact = maxWidth > maxHeight * 1.1f
        if (isLandscapeCompact) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                boardContent(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .zIndex(1f)
                )
                Column(
                    modifier = Modifier
                        .widthIn(min = 240.dp, max = 360.dp)
                        .weight(0.85f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    topBarContent()
                    playerOBar()
                    playerXBar()
                    bottomActionBar()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topBarContent()
                playerOBar()
                boardContent(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .zIndex(1f)
                )
                playerXBar()
                bottomActionBar()
            }
        }
    }

    if (showWinDialog && stepIndex > 0 && gameState.gameResult == GameResult.WON_X) {
        GameOverDialog(
            title = "You Won!",
            titleColor = XColor,
            playerXName = "You",
            playerOName = "Computer",
            xBoxes = gameState.xScore,
            oBoxes = gameState.oScore,
            onReplay = onMoveToLesson4,
            onDismiss = { showWinDialog = false },
            buttonText = "Move to Lesson 4"
        )
    }
}

private fun lesson3InitialGameState(): GameState {
    fun winningBoard(winner: Player): SmallBoard {
        val cells = MutableList<Player?>(9) { null }
        for (index in 0..2) cells[index] = winner
        return SmallBoard(
            cells = cells,
            status = if (winner == Player.X) BoardStatus.WON_X else BoardStatus.WON_O
        )
    }

    val boards = MutableList(9) { SmallBoard() }
    boards[0] = SmallBoard(
        cells = List(9) { index -> if (index == 7 || index == 8) Player.O else null }
    )
    boards[1] = winningBoard(Player.O)
    boards[2] = winningBoard(Player.O)
    boards[6] = SmallBoard(
        cells = List(9) { index -> if (index == 1 || index == 2) Player.X else null }
    )
    boards[7] = winningBoard(Player.X)
    boards[8] = winningBoard(Player.X)

    return GameState(
        boards = boards,
        currentPlayer = Player.X,
        activeBigBoardIndex = 6,
        lastMove = 6 to 2
    )
}

@Composable
internal fun TutorialLesson4Screen(
    onBackToHome: () -> Unit,
    onGoToMainMenu: () -> Unit,
    progress: TutorialProgressControls,
    resetKey: Int = 0
) {
    val stepIndex = progress.step
    val initialGameState = remember { lesson4InitialGameState() }
    val pausedCellState = remember(initialGameState) {
        val boards = initialGameState.boards.toMutableList()
        val box8 = boards[8]
        val updatedCells = box8.cells.toMutableList().apply { this[8] = Player.O }
        boards[8] = box8.copy(cells = updatedCells, status = BoardStatus.IN_PROGRESS)
        initialGameState.copy(
            boards = boards,
            currentPlayer = Player.X,
            activeBigBoardIndex = 8,
            lastMove = 8 to 8
        )
    }
    val afterComputerMoveState = remember(initialGameState) {
        GameEngine.makeMove(initialGameState, 8, 8)
    }
    var userMove by rememberSaveable(resetKey) { mutableStateOf<Int?>(null) }

    val gameState = when (stepIndex) {
        0 -> initialGameState
        1 -> pausedCellState
        2, 3, 4 -> afterComputerMoveState
        else -> {
            val encoded = userMove
            if (encoded != null) {
                GameEngine.makeMove(afterComputerMoveState, encoded / 9, encoded % 9)
            } else {
                afterComputerMoveState
            }
        }
    }

    fun onTutorialCellClick(bigIndex: Int, smallIndex: Int) {
        if (stepIndex != 4) return
        val updatedState = GameEngine.makeMove(afterComputerMoveState, bigIndex, smallIndex)
        if (updatedState == afterComputerMoveState) return

        val encoded = bigIndex * 9 + smallIndex
        if (userMove != encoded) {
            progress.onProgressReset(5)
        }
        userMove = encoded
        progress.onStepChange(5)
    }

    val boardContent: @Composable (Modifier) -> Unit = { boardModifier ->
        BoxWithConstraints(
            modifier = boardModifier,
            contentAlignment = Alignment.TopCenter
        ) {
            val boardSide = minOf(maxWidth, maxHeight)
            Box(modifier = Modifier.size(boardSide)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (bigRow in 0..2) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (bigCol in 0..2) {
                                    val bigIndex = bigRow * 3 + bigCol
                                    val smallBoard = gameState.boards[bigIndex]
                                    val isPlayable = stepIndex == 4 &&
                                            gameState.isBoardPlayable(bigIndex)
                                    val contentAlpha by animateFloatAsState(
                                        targetValue = when {
                                            stepIndex == 1 && bigIndex == 8 -> 1f
                                            smallBoard.status == BoardStatus.DRAW -> 0.35f
                                            smallBoard.status.isFinished() -> 0.25f
                                            gameState.isBoardPlayable(bigIndex) -> 1f
                                            else -> 0.32f
                                        },
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "lesson4BoxAlpha"
                                    )
                                    BigBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        bigIndex = bigIndex,
                                        smallBoard = smallBoard,
                                        isPlayable = isPlayable,
                                        highlightLines = false,
                                        contentAlpha = contentAlpha,
                                        lastMove = gameState.lastMove,
                                        onCellClick = { smallIndex ->
                                            onTutorialCellClick(bigIndex, smallIndex)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                when (stepIndex) {
                    0 -> TutorialOverlay(
                        target = TutorialTarget.BigBoard(8),
                        secondaryTarget = null,
                        caption = "Computer's move",
                        action = TutorialAction.NEXT,
                        cardPlacement = TutorialCardPlacement.LESSON_2_BELOW_BOARD,
                        onAction = { progress.onStepChange(1) }
                    )
                    1 -> TutorialOverlay(
                        target = TutorialTarget.Cell(8, 8),
                        secondaryTarget = null,
                        caption = "Computer captured and sent you to bottom right small box",
                        action = TutorialAction.NEXT,
                        cardPlacement = TutorialCardPlacement.LESSON_2_BELOW_BOARD,
                        onAction = { progress.onStepChange(2) }
                    )
                    2 -> TutorialOverlay(
                        target = TutorialTarget.BigBoard(8),
                        secondaryTarget = null,
                        caption = "It's already captured",
                        action = TutorialAction.NEXT,
                        cardPlacement = TutorialCardPlacement.LESSON_2_BELOW_BOARD,
                        onAction = { progress.onStepChange(3) }
                    )
                    4 -> TutorialOverlay(
                        target = TutorialTarget.FullBoard,
                        secondaryTarget = null,
                        caption = "You can play anywhere!",
                        action = null,
                        cardPlacement = TutorialCardPlacement.TARGET_ADJACENT,
                        onAction = {}
                    )
                    5 -> TutorialOverlay(
                        target = TutorialTarget.FullBoard,
                        secondaryTarget = null,
                        caption = "Tutorial complete!",
                        action = TutorialAction.MAIN_MENU,
                        cardPlacement = TutorialCardPlacement.TARGET_ADJACENT,
                        onAction = onGoToMainMenu
                    )
                }
            }
        }
    }

    val topBarContent: @Composable () -> Unit = {
        GameTopBar(
            isLive = true,
            timeControlLabel = "Lesson 4",
            onExitToMenu = onBackToHome
        )
    }
    val playerOBar: @Composable () -> Unit = {
        PlayerBar(
            label = "Computer",
            symbol = "O",
            score = gameState.oScore,
            color = OColor,
            onLightColor = OOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.O
        )
    }
    val freeMoveBanner: @Composable () -> Unit = {
        if (stepIndex in 3..4) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DialogSurface)
                    .border(2.dp, TutorialRed, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "X • Free move",
                    color = XColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
    val playerXBar: @Composable () -> Unit = {
        PlayerBar(
            label = "You",
            symbol = "X",
            score = gameState.xScore,
            color = XColor,
            onLightColor = XOnLightColor,
            timeSecondsProvider = { null },
            isActive = gameState.currentPlayer == Player.X
        )
    }
    val bottomActionBar: @Composable () -> Unit = {
        GameActionBar(
            canGoBack = progress.canGoBack,
            canGoForward = progress.canGoForward,
            canReopenResult = false,
            onNewClick = progress.onReset,
            onBackClick = progress.onBack,
            onForwardClick = progress.onForward
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(BgGradient)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscapeCompact = maxWidth > maxHeight * 1.1f
            if (isLandscapeCompact) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    boardContent(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .zIndex(1f)
                    )
                    Column(
                        modifier = Modifier
                            .widthIn(min = 240.dp, max = 360.dp)
                            .weight(0.85f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        topBarContent()
                        playerOBar()
                        freeMoveBanner()
                        playerXBar()
                        bottomActionBar()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    topBarContent()
                    playerOBar()
                    freeMoveBanner()
                    boardContent(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .zIndex(1f)
                    )
                    playerXBar()
                    bottomActionBar()
                }
            }
        }

        if (stepIndex == 3) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 140.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DialogSurface)
                            .border(2.dp, TutorialRed, RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "X • Free move",
                            color = XColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Column(
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DialogSurface)
                            .border(1.5.dp, TutorialRed, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "You can play anywhere!",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { progress.onStepChange(4) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                        ) {
                            Text("Next", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


private fun lesson4InitialGameState(): GameState {
    val boards = MutableList(9) { SmallBoard() }
    boards[0] = SmallBoard(cells = List(9) { if (it == 6) Player.O else null })
    boards[1] = SmallBoard(cells = List(9) { if (it == 6) Player.X else null })
    boards[2] = SmallBoard(
        cells = List(9) { if (it in 6..8) Player.X else null },
        status = BoardStatus.WON_X
    )
    boards[4] = SmallBoard(cells = List(9) { if (it == 6) Player.O else null })
    boards[5] = SmallBoard(cells = List(9) { if (it == 8) Player.X else null })
    boards[6] = SmallBoard(
        cells = List(9) {
            when (it) {
                0, 4, 8 -> Player.X
                1, 2 -> Player.O
                else -> null
            }
        },
        status = BoardStatus.WON_X
    )
    boards[7] = SmallBoard(cells = List(9) { if (it == 2) Player.O else null })
    boards[8] = SmallBoard(cells = List(9) { if (it == 2 || it == 5) Player.O else null })

    return GameState(
        boards = boards,
        currentPlayer = Player.O,
        activeBigBoardIndex = 8,
        lastMove = 5 to 8
    )
}

@Composable
private fun TutorialOverlay(
    target: TutorialTarget,
    secondaryTarget: TutorialTarget?,
    caption: String,
    action: TutorialAction?,
    cardPlacement: TutorialCardPlacement = TutorialCardPlacement.TARGET_ADJACENT,
    onAction: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val boardWidthPx = with(density) { maxWidth.toPx() }
        val boardHeightPx = with(density) { maxHeight.toPx() }
        val targetRect = tutorialTargetRect(
            target = target,
            width = boardWidthPx,
            height = boardHeightPx,
            density = density.density
        )
        val secondaryRect = secondaryTarget?.let {
            tutorialTargetRect(
                target = it,
                width = boardWidthPx,
                height = boardHeightPx,
                density = density.density
            )
        }
        var cardWidthPx by remember { mutableIntStateOf(0) }
        var cardHeightPx by remember { mutableIntStateOf(0) }
        val marginPx = with(density) { 10.dp.toPx() }
        val gapPx = with(density) { 18.dp.toPx() }
        val cardLeftPx = when (cardPlacement) {
            TutorialCardPlacement.LESSON_2_BELOW_BOARD ->
                (boardWidthPx - cardWidthPx - marginPx)
                    .coerceIn(marginPx, (boardWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx))
            TutorialCardPlacement.TARGET_ADJACENT -> if (target == TutorialTarget.FullBoard) {
                (boardWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx)
            } else {
                (targetRect.right - cardWidthPx * 0.65f)
                    .coerceIn(
                        marginPx,
                        (boardWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx)
                    )
            }
        }
        val cardTopPx = when (cardPlacement) {
            TutorialCardPlacement.LESSON_2_BELOW_BOARD ->
                boardHeightPx + with(density) { 16.dp.toPx() }
            TutorialCardPlacement.TARGET_ADJACENT -> if (target == TutorialTarget.FullBoard) {
                targetRect.bottom + with(density) { 16.dp.toPx() }
            } else {
                val below = targetRect.bottom + gapPx
                val chosen = if (below + cardHeightPx <= boardHeightPx - marginPx) {
                    below
                } else {
                    targetRect.top - cardHeightPx - gapPx
                }
                chosen.coerceIn(
                    marginPx,
                    (boardHeightPx - cardHeightPx - marginPx).coerceAtLeast(marginPx)
                )
            }
        }
        val cardX = cardLeftPx.roundToInt()
        val cardY = cardTopPx.roundToInt()
        var showHighlight by remember(target) { mutableStateOf(false) }
        LaunchedEffect(target) {
            showHighlight = true
        }
        var showSecondaryHighlight by remember(secondaryTarget) {
            mutableStateOf(false)
        }
        LaunchedEffect(secondaryTarget) {
            showSecondaryHighlight = secondaryTarget != null
        }
        val highlightAlpha by animateFloatAsState(
            targetValue = if (showHighlight) 1f else 0f,
            animationSpec = tween(durationMillis = 220),
            label = "tutorialHighlightAlpha"
        )
        val secondaryHighlightAlpha by animateFloatAsState(
            targetValue = if (showSecondaryHighlight) 1f else 0f,
            animationSpec = tween(durationMillis = 220),
            label = "tutorialSecondaryHighlightAlpha"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cardRect = Rect(
                left = cardX.toFloat(),
                top = cardY.toFloat(),
                right = cardX + cardWidthPx.toFloat(),
                bottom = cardY + cardHeightPx.toFloat()
            )
            val start = pointOnRect(cardRect, targetRect.center)
            val end = pointOnRect(targetRect, cardRect.center)
            val arrowPath = Path().apply {
                moveTo(start.x, start.y)
                val controlX = (start.x + end.x) / 2f
                cubicTo(controlX, start.y, controlX, end.y, end.x, end.y)
            }
            secondaryRect?.let {
                drawRoundRect(
                    color = TutorialRed.copy(alpha = 0.55f * secondaryHighlightAlpha),
                    topLeft = Offset(it.left, it.top),
                    size = Size(it.width, it.height),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
            drawPath(
                path = arrowPath,
                color = TutorialRed.copy(alpha = highlightAlpha),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))
                )
            )
            val arrowAngle = kotlin.math.atan2(end.y - start.y, end.x - start.x)
            val arrowHeadLength = 12.dp.toPx()
            val arrowHeadSpread = PI / 6f
            for (direction in listOf(-1f, 1f)) {
                val angle = arrowAngle + PI.toFloat() + direction * arrowHeadSpread.toFloat()
                drawLine(
                    color = TutorialRed.copy(alpha = highlightAlpha),
                    start = end,
                    end = Offset(
                        x = end.x + cos(angle) * arrowHeadLength,
                        y = end.y + sin(angle) * arrowHeadLength
                    ),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawRoundRect(
                color = TutorialRed.copy(alpha = highlightAlpha),
                topLeft = Offset(targetRect.left, targetRect.top),
                size = Size(targetRect.width, targetRect.height),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        val cardShape = RoundedCornerShape(14.dp)
        Column(
            modifier = Modifier
                .offset { IntOffset(cardX, cardY) }
                .widthIn(max = minOf(210.dp, (maxWidth - 16.dp).coerceAtLeast(1.dp)))
                .onSizeChanged {
                    cardWidthPx = it.width
                    cardHeightPx = it.height
                }
                .clip(cardShape)
                .background(DialogSurface)
                .border(1.dp, TutorialRed, cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = caption,
                color = Color.White,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Bold
            )
            when (action) {
                TutorialAction.NEXT -> Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                ) {
                    Text("Next", color = Color.White, fontWeight = FontWeight.Bold)
                }
                TutorialAction.LESSON_2 -> Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                ) {
                    Text(
                        "Move to Lesson 2",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                TutorialAction.LESSON_3 -> Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                ) {
                    Text(
                        "Move to Lesson 3",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                TutorialAction.MAIN_MENU -> Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                ) {
                    Text(
                        "Go Back to Main Menu",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                null -> Unit
            }
        }
    }
}

private fun tutorialTargetRect(
    target: TutorialTarget,
    width: Float,
    height: Float,
    density: Float
): Rect {
    if (target == TutorialTarget.FullBoard) {
        val inset = 2.dp.value * density
        return Rect(inset, inset, width - inset, height - inset)
    }

    val boardInset = 4.dp.value * density
    val boardGap = 4.dp.value * density
    val boardSide = minOf(width, height)
    val bigSide = (boardSide - 2f * boardInset - 2f * boardGap) / 3f
    val (bigIndex, smallIndex) = when (target) {
        is TutorialTarget.BigBoard -> target.index to null
        is TutorialTarget.Cell -> target.bigIndex to target.smallIndex
        TutorialTarget.FullBoard -> error("Full board target handled above.")
    }
    val bigLeft = boardInset + (bigIndex % 3) * (bigSide + boardGap)
    val bigTop = boardInset + (bigIndex / 3) * (bigSide + boardGap)
    if (smallIndex == null) {
        return Rect(bigLeft, bigTop, bigLeft + bigSide, bigTop + bigSide)
    }

    val cellInset = 4.dp.value * density
    val smallSide = (bigSide - 2f * cellInset) / 3f
    val cellLeft = bigLeft + cellInset + (smallIndex % 3) * smallSide
    val cellTop = bigTop + cellInset + (smallIndex / 3) * smallSide
    return Rect(cellLeft, cellTop, cellLeft + smallSide, cellTop + smallSide)
}

private fun pointOnRect(rect: Rect, toward: Offset): Offset {
    val center = rect.center
    val dx = toward.x - center.x
    val dy = toward.y - center.y
    if (dx == 0f && dy == 0f) return center
    val scaleX = if (dx == 0f) Float.POSITIVE_INFINITY else rect.width / 2f / kotlin.math.abs(dx)
    val scaleY = if (dy == 0f) Float.POSITIVE_INFINITY else rect.height / 2f / kotlin.math.abs(dy)
    val scale = minOf(scaleX, scaleY)
    return Offset(center.x + dx * scale, center.y + dy * scale)
}
