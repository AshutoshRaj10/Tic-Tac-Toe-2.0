package com.ashutosh.tictactoe2

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds

private const val LOW_TIME_THRESHOLD_SECONDS = 30

@Composable
fun WinningSlashOverlay(
    winningLine: List<Int>,
    winnerColor: Color,
    modifier: Modifier = Modifier,
    onAnimationFinished: () -> Unit = {}
) {
    val progress = remember(winningLine) { Animatable(0f) }

    LaunchedEffect(winningLine) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
        delay(220.milliseconds)
        onAnimationFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val cellW = size.width / 3f
        val cellH = size.height / 3f

        fun centerOf(index: Int): Offset {
            val row = index / 3
            val col = index % 3
            return Offset(
                x = col * cellW + cellW / 2f,
                y = row * cellH + cellH / 2f
            )
        }

        val start = centerOf(winningLine.first())
        val end = centerOf(winningLine.last())

        val dx = end.x - start.x
        val dy = end.y - start.y
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val ext = minOf(cellW, cellH) * 0.28f
        val extStart = Offset(start.x - (dx / len) * ext, start.y - (dy / len) * ext)
        val extEnd = Offset(end.x + (dx / len) * ext, end.y + (dy / len) * ext)

        val currentEnd = Offset(
            x = extStart.x + (extEnd.x - extStart.x) * progress.value,
            y = extStart.y + (extEnd.y - extStart.y) * progress.value
        )

        drawLine(
            color = winnerColor.copy(alpha = 0.35f),
            start = extStart,
            end = currentEnd,
            strokeWidth = 22.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = winnerColor,
            start = extStart,
            end = currentEnd,
            strokeWidth = 10.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun GameScreen(
    timeControl: TimeControl,
    startingPlayer: Player,
    playerXName: String,
    playerOName: String,
    onExitToMenu: () -> Unit
) {
    // Saveable compact move list so rotation / font-size changes preserve the full match & history
    var encodedMoves by rememberSaveable(startingPlayer, timeControl) {
        mutableStateOf(listOf<Int>())
    }
    val history = remember(startingPlayer, encodedMoves) {
        GameEngine.replayHistory(startingPlayer, encodedMoves)
    }
    var viewIndex by rememberSaveable(startingPlayer, timeControl) { mutableIntStateOf(0) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showWinDialog by rememberSaveable(startingPlayer, timeControl) { mutableStateOf(false) }
    var hasShownWinDialogOnce by rememberSaveable(startingPlayer, timeControl) { mutableStateOf(false) }

    val initialMs = timeControl.initialSeconds?.let { it * 1000L } ?: -1L
    var xRemainingMs by rememberSaveable(timeControl, startingPlayer) { mutableLongStateOf(initialMs) }
    var oRemainingMs by rememberSaveable(timeControl, startingPlayer) { mutableLongStateOf(initialMs) }
    var xTimeHistory by rememberSaveable(startingPlayer, timeControl) {
        mutableStateOf(listOf(initialMs))
    }
    var oTimeHistory by rememberSaveable(startingPlayer, timeControl) {
        mutableStateOf(listOf(initialMs))
    }
    var timeoutWinnerName by rememberSaveable(timeControl, startingPlayer) { mutableStateOf<String?>(null) }
    val timeoutWinner = remember(timeoutWinnerName) {
        timeoutWinnerName?.let { runCatching { Player.valueOf(it) }.getOrNull() }
    }

    val safeViewIndex = viewIndex.coerceIn(0, history.lastIndex)
    val latestState = history.last()
    val displayedState = history[safeViewIndex]
    val isLive = safeViewIndex == history.lastIndex
    val haptic = LocalHapticFeedback.current

    // Track app lifecycle so the game clock pauses when the app goes to background
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppResumed = true
                Lifecycle.Event.ON_PAUSE -> isAppResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Drift-free monotonic countdown timer paused in background
    LaunchedEffect(
        latestState.currentPlayer,
        latestState.gameResult,
        timeoutWinner,
        timeControl,
        isAppResumed
    ) {
        if (timeControl.initialSeconds == null) return@LaunchedEffect
        if (!isAppResumed) return@LaunchedEffect
        if (latestState.gameResult != GameResult.IN_PROGRESS || timeoutWinner != null) return@LaunchedEffect

        var lastTick = SystemClock.elapsedRealtime()
        while (true) {
            delay(200.milliseconds)
            val now = SystemClock.elapsedRealtime()
            val elapsed = (now - lastTick).coerceAtLeast(0L)
            lastTick = now

            if (latestState.currentPlayer == Player.X) {
                val next = (xRemainingMs - elapsed).coerceAtLeast(0L)
                xRemainingMs = next
                if (next <= 0L) {
                    timeoutWinnerName = Player.O.name
                    break
                }
            } else {
                val next = (oRemainingMs - elapsed).coerceAtLeast(0L)
                oRemainingMs = next
                if (next <= 0L) {
                    timeoutWinnerName = Player.X.name
                    break
                }
            }
        }
    }

    val effectiveResult = when (timeoutWinner) {
        Player.X -> GameResult.WON_X
        Player.O -> GameResult.WON_O
        null -> latestState.gameResult
    }

    val winningLine = remember(displayedState) {
        GameEngine.findWinningLine(displayedState.boards)
    }

    val winner: Player? = when (effectiveResult) {
        GameResult.WON_X -> Player.X
        GameResult.WON_O -> Player.O
        else -> null
    }

    // Automatically open result dialog on Draw, Timeout win, or Box-count win (when no winningLine slash plays)
    LaunchedEffect(effectiveResult, winningLine, isLive) {
        if (
            isLive &&
            effectiveResult != GameResult.IN_PROGRESS &&
            winningLine == null &&
            !hasShownWinDialogOnce
        ) {
            delay(600.milliseconds)
            showWinDialog = true
            hasShownWinDialogOnce = true
        }
    }

    fun resetGame() {
        encodedMoves = emptyList()
        viewIndex = 0
        xRemainingMs = initialMs
        oRemainingMs = initialMs
        xTimeHistory = listOf(initialMs)
        oTimeHistory = listOf(initialMs)
        timeoutWinnerName = null
        showWinDialog = false
        hasShownWinDialogOnce = false
    }

    fun onCellClick(bigIndex: Int, smallIndex: Int) {
        if (!isLive || timeoutWinner != null) return
        val updated = GameEngine.makeMove(latestState, bigIndex, smallIndex)
        if (updated != latestState) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            // Add increment only while the game is still in progress
            if (timeControl.incrementSeconds > 0 && updated.gameResult == GameResult.IN_PROGRESS) {
                val bonusMs = timeControl.incrementSeconds * 1000L
                if (latestState.currentPlayer == Player.X && xRemainingMs >= 0L) {
                    xRemainingMs += bonusMs
                } else if (latestState.currentPlayer == Player.O && oRemainingMs >= 0L) {
                    oRemainingMs += bonusMs
                }
            }
            val nextMoves = encodedMoves + (bigIndex * 9 + smallIndex)
            encodedMoves = nextMoves
            xTimeHistory = xTimeHistory + xRemainingMs
            oTimeHistory = oTimeHistory + oRemainingMs
            viewIndex = nextMoves.size

        }
    }

    val useSnapshot = effectiveResult != GameResult.IN_PROGRESS && !isLive
    val displayedXMs = if (useSnapshot) xTimeHistory.getOrElse(safeViewIndex) { xRemainingMs } else xRemainingMs
    val displayedOMs = if (useSnapshot) oTimeHistory.getOrElse(safeViewIndex) { oRemainingMs } else oRemainingMs

    val xSecondsProvider: () -> Int? = {
        if (displayedXMs < 0L) null else ((displayedXMs + 999L) / 1000L).toInt()
    }
    val oSecondsProvider: () -> Int? = {
        if (displayedOMs < 0L) null else ((displayedOMs + 999L) / 1000L).toInt()
    }

    val topBarContent: @Composable () -> Unit = {
        GameTopBar(
            isLive = isLive,
            timeControlLabel = timeControl.label,
            onExitToMenu = onExitToMenu
        )
    }

    val playerOBar: @Composable () -> Unit = {
        PlayerBar(
            label = playerOName,
            symbol = "O",
            score = displayedState.oScore,
            color = OColor,
            onLightColor = OOnLightColor,
            timeSecondsProvider = oSecondsProvider,
            isActive = effectiveResult == GameResult.IN_PROGRESS && latestState.currentPlayer == Player.O
        )
    }

    val playerXBar: @Composable () -> Unit = {
        PlayerBar(
            label = playerXName,
            symbol = "X",
            score = displayedState.xScore,
            color = XColor,
            onLightColor = XOnLightColor,
            timeSecondsProvider = xSecondsProvider,
            isActive = effectiveResult == GameResult.IN_PROGRESS && latestState.currentPlayer == Player.X
        )
    }

    val statusBanner: @Composable () -> Unit = {
        GameStatusLine(
            isLive = isLive,
            timeoutWinner = timeoutWinner,
            displayedState = displayedState,
            playerXName = playerXName,
            playerOName = playerOName
        )
    }

    val boardContent: @Composable (Modifier) -> Unit = { boardModifier ->
        BoxWithConstraints(
            modifier = boardModifier,
            contentAlignment = Alignment.Center
        ) {
            val boardSide = minOf(maxWidth, maxHeight)
            Box(
                modifier = Modifier
                    .size(boardSide)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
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
                                val smallBoard = displayedState.boards[bigIndex]
                                val isPlayable = isLive && timeoutWinner == null && displayedState.isBoardPlayable(bigIndex)

                                val contentAlpha by animateFloatAsState(
                                    targetValue = when {
                                        smallBoard.status == BoardStatus.DRAW -> 0.35f
                                        smallBoard.status.isFinished() -> 0.25f
                                        displayedState.isBoardPlayable(bigIndex) -> 1f
                                        else -> 0.32f
                                    },
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "boxAlpha"
                                )

                                val highlightLines = timeoutWinner == null &&
                                    displayedState.isBoardPlayable(bigIndex) &&
                                    safeViewIndex > 0

                                BigBox(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    bigIndex = bigIndex,
                                    smallBoard = smallBoard,
                                    isPlayable = isPlayable,
                                    highlightLines = highlightLines,
                                    contentAlpha = contentAlpha,
                                    lastMove = displayedState.lastMove,
                                    onCellClick = { smallIndex -> onCellClick(bigIndex, smallIndex) }
                                )
                            }
                        }
                    }
                }

                if (winningLine != null && winner != null) {
                    WinningSlashOverlay(
                        winningLine = winningLine,
                        winnerColor = if (winner == Player.X) XColor else OColor,
                        onAnimationFinished = {
                            if (!hasShownWinDialogOnce) {
                                showWinDialog = true
                                hasShownWinDialogOnce = true
                            }
                        }
                    )
                }
            }
        }
    }

    val bottomActionBar: @Composable () -> Unit = {
        GameActionBar(
            canGoBack = safeViewIndex > 0,
            canGoForward = safeViewIndex < history.lastIndex,
            canReopenResult = effectiveResult != GameResult.IN_PROGRESS && !showWinDialog,
            onNewClick = { showResetDialog = true },
            onBackClick = { viewIndex = (safeViewIndex - 1).coerceAtLeast(0) },
            onForwardClick = {
                if (safeViewIndex < history.lastIndex) {
                    viewIndex = (safeViewIndex + 1).coerceAtMost(history.lastIndex)
                } else if (effectiveResult != GameResult.IN_PROGRESS && !showWinDialog) {
                    showWinDialog = true
                }
            }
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
                    statusBanner()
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
                statusBanner()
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

    if (showResetDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.clear_board_title),
            message = stringResource(R.string.clear_board_message),
            confirmText = stringResource(R.string.action_yes),
            dismissText = stringResource(R.string.action_no),
            onDismiss = { showResetDialog = false },
            onConfirm = {
                showResetDialog = false
                resetGame()
            }
        )
    }

    if (showWinDialog && effectiveResult != GameResult.IN_PROGRESS) {
        val dialogTitle = when {
            timeoutWinner != null -> {
                val winName = if (timeoutWinner == Player.X) playerXName else playerOName
                stringResource(R.string.status_wins_on_time_title, winName)
            }
            effectiveResult == GameResult.WON_X -> stringResource(R.string.status_wins_format, playerXName)
            effectiveResult == GameResult.WON_O -> stringResource(R.string.status_wins_format, playerOName)
            else -> stringResource(R.string.status_draw)
        }
        val dialogColor = when (effectiveResult) {
            GameResult.WON_X -> XColor
            GameResult.WON_O -> OColor
            else -> Color.White
        }
        GameOverDialog(
            title = dialogTitle,
            titleColor = dialogColor,
            playerXName = playerXName,
            playerOName = playerOName,
            xBoxes = latestState.xScore,
            oBoxes = latestState.oScore,
            onReplay = {
                showWinDialog = false
                resetGame()
            },
            onDismiss = { showWinDialog = false }
        )
    }
}

@Composable
internal fun GameTopBar(
    isLive: Boolean,
    timeControlLabel: String,
    onExitToMenu: () -> Unit
) {
    val cdBack = stringResource(R.string.cd_back)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = onExitToMenu,
            modifier = Modifier.size(48.dp)
        ) {
            ThickBackArrow(contentDescription = cdBack)
        }
        Text(
            text = stringResource(R.string.app_name),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Text(
            text = if (!isLive) stringResource(R.string.status_review) else timeControlLabel,
            color = if (!isLive) Color(0xFFFFD54F) else MutedText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}

@Composable
private fun GameStatusLine(
    isLive: Boolean,
    timeoutWinner: Player?,
    displayedState: GameState,
    playerXName: String,
    playerOName: String
) {
    val displayedWinner = when {
        isLive && timeoutWinner != null -> timeoutWinner
        displayedState.gameResult == GameResult.WON_X -> Player.X
        displayedState.gameResult == GameResult.WON_O -> Player.O
        else -> null
    }
    val displayedIsDraw = displayedState.gameResult == GameResult.DRAW &&
        !(isLive && timeoutWinner != null)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center
    ) {
        when {
            timeoutWinner != null && isLive -> {
                val timeoutWinnerName = if (timeoutWinner == Player.X) playerXName else playerOName
                Text(
                    text = stringResource(R.string.status_wins_on_time_format, timeoutWinnerName),
                    color = if (timeoutWinner == Player.X) XColor else OColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            displayedWinner != null -> {
                val winName = if (displayedWinner == Player.X) playerXName else playerOName
                Text(
                    text = stringResource(R.string.status_wins_format, winName),
                    color = if (displayedWinner == Player.X) XColor else OColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            displayedIsDraw -> {
                Text(
                    text = stringResource(R.string.status_draw),
                    color = NeutralDrawColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
            else -> {
                val displayedPlayer = displayedState.currentPlayer
                val displayedIsFreeMove = displayedState.activeBigBoardIndex == null
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = displayedPlayer.name,
                        color = if (displayedPlayer == Player.X) XColor else OColor,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (displayedIsFreeMove) {
                        Text(
                            text = "  •  ",
                            color = NeutralDrawColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.status_free_move),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GameActionBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    canReopenResult: Boolean,
    onNewClick: () -> Unit,
    onBackClick: () -> Unit,
    onForwardClick: () -> Unit,
    interactive: Boolean = true
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (interactive) 1f else 0.35f)
            .clip(RoundedCornerShape(14.dp))
            .background(GlassColor)
            .border(0.5.dp, GlassBorderColor, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomActionButton(
            iconType = "new",
            label = stringResource(R.string.action_new),
            contentDescription = stringResource(R.string.cd_new_game),
            enabled = interactive,
            onClick = onNewClick,
            modifier = Modifier.weight(1f),
            dimWhenDisabled = interactive
        )
        BottomActionButton(
            iconType = if (isRtl) "forward" else "back",
            label = stringResource(R.string.action_back),
            contentDescription = stringResource(R.string.cd_previous_move),
            enabled = interactive && canGoBack,
            onClick = onBackClick,
            modifier = Modifier.weight(1f),
            dimWhenDisabled = interactive
        )
        BottomActionButton(
            iconType = if (isRtl) "back" else "forward",
            label = stringResource(R.string.action_forward),
            contentDescription = stringResource(
                if (canGoForward) R.string.cd_next_move else R.string.cd_show_result
            ),
            enabled = interactive && (canGoForward || canReopenResult),
            onClick = onForwardClick,
            modifier = Modifier.weight(1f),
            dimWhenDisabled = interactive
        )
    }
}

@Composable
fun PlayerBar(
    label: String,
    symbol: String,
    score: Int,
    color: Color,
    onLightColor: Color,
    timeSecondsProvider: () -> Int?,
    isActive: Boolean
) {
    val cdTurn = if (isActive) stringResource(R.string.cd_active_turn_format, label) else null
    val cardShape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(GlassColor)
            .border(0.5.dp, GlassBorderColor, cardShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {
                if (cdTurn != null) stateDescription = cdTurn
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isActive) Color.White else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (isActive) Color.White else Color(0xFF6A665F),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = symbol,
                    color = if (isActive) onLightColor else color,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.boxes_count_format, score),
                    color = MutedText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Only this small ClockDisplay recomposes when the displayed second changes
        ClockDisplay(
            playerLabel = label,
            timeSecondsProvider = timeSecondsProvider,
            isActive = isActive
        )
    }
}

@Composable
private fun ClockDisplay(
    playerLabel: String,
    timeSecondsProvider: () -> Int?,
    isActive: Boolean
) {
    val timeSeconds = timeSecondsProvider() ?: return
    val mins = timeSeconds / 60
    val secs = timeSeconds % 60
    val timeStr = String.format(Locale.US, "%d:%02d", mins, secs)
    val isLowTime = timeSeconds <= LOW_TIME_THRESHOLD_SECONDS
    val cdClock = stringResource(R.string.cd_player_clock_format, playerLabel, timeStr)

    val bgColor = when {
        isActive && isLowTime -> LowTimeBg
        isActive -> Color.White
        else -> CardDark
    }
    val borderColor = when {
        isLowTime -> LowTimeBorder
        isActive -> Color.White
        else -> CardElevated
    }
    val textColor = when {
        isActive && isLowTime -> Color.White
        isActive -> Color(0xFF1E1E1E)
        isLowTime -> LowTimeBorder
        else -> Color.LightGray
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(
                width = if (isLowTime || !isActive) 1.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = cdClock }
    ) {
        Text(
            text = timeStr,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * Vector X/O glyph drawn proportionally inside a cell or won board so it stays sharp
 * and never overflows at large accessibility font scales (150%–200%) or on small screens.
 */
@Composable
private fun BoardMark(
    player: Player,
    color: Color,
    strokeFraction: Float,
    paddingFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val side = minOf(size.width, size.height)
        val pad = side * paddingFraction
        val strokeW = (side * strokeFraction).coerceAtLeast(1.5.dp.toPx())
        val cx = size.width / 2f
        val cy = size.height / 2f
        val half = (side / 2f) - pad

        if (player == Player.X) {
            drawLine(
                color = color,
                start = Offset(cx - half, cy - half),
                end = Offset(cx + half, cy + half),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx + half, cy - half),
                end = Offset(cx - half, cy + half),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(
                color = color,
                radius = half.coerceAtLeast(1f),
                center = Offset(cx, cy),
                style = Stroke(width = strokeW)
            )
        }
    }
}

@Composable
fun BigBox(
    modifier: Modifier,
    bigIndex: Int,
    smallBoard: SmallBoard,
    isPlayable: Boolean,
    highlightLines: Boolean,
    contentAlpha: Float,
    lastMove: Pair<Int, Int>?,
    onCellClick: (Int) -> Unit,
    allowedCell: Pair<Int, Int>? = null
) {
    val boxShape = RoundedCornerShape(8.dp)
    val boxBgColor by animateColorAsState(
        targetValue = if (isPlayable) Color.White.copy(alpha = 0.10f) else GlassColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "boxBg"
    )
    val gridLineColor by animateColorAsState(
        targetValue = if (isPlayable || highlightLines) Color.White else Color.White.copy(alpha = 0.14f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "gridLineColor"
    )

    val cdBoardStatus = when (smallBoard.status) {
        BoardStatus.WON_X -> stringResource(R.string.cd_board_won_format, bigIndex + 1, "X")
        BoardStatus.WON_O -> stringResource(R.string.cd_board_won_format, bigIndex + 1, "O")
        BoardStatus.DRAW -> stringResource(R.string.cd_board_draw_format, bigIndex + 1)
        BoardStatus.IN_PROGRESS -> null
    }

    Box(
        modifier = modifier
            .clip(boxShape)
            .background(boxBgColor)
            .border(
                width = if (isPlayable) 1.dp else 0.5.dp,
                color = if (isPlayable) Color.White.copy(alpha = 0.35f) else GlassBorderColor,
                shape = boxShape
            )
            .then(
                if (cdBoardStatus != null) {
                    Modifier.semantics { contentDescription = cdBoardStatus }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Thin 3x3 grid lines
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = contentAlpha }
                .padding(4.dp)
        ) {
            val strokeW = 1.5.dp.toPx()
            val thirdW = size.width / 3f
            val thirdH = size.height / 3f

            drawLine(gridLineColor, Offset(thirdW, 0f), Offset(thirdW, size.height), strokeWidth = strokeW)
            drawLine(gridLineColor, Offset(thirdW * 2, 0f), Offset(thirdW * 2, size.height), strokeWidth = strokeW)
            drawLine(gridLineColor, Offset(0f, thirdH), Offset(size.width, thirdH), strokeWidth = strokeW)
            drawLine(gridLineColor, Offset(0f, thirdH * 2), Offset(size.width, thirdH * 2), strokeWidth = strokeW)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = contentAlpha }
                .padding(4.dp)
        ) {
            for (row in 0..2) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (col in 0..2) {
                        val smallIndex = row * 3 + col
                        val cellValue = smallBoard.cells[smallIndex]
                        val isLast = lastMove == (bigIndex to smallIndex)
                        val canTap = isPlayable && cellValue == null &&
                            (allowedCell == null || allowedCell == (bigIndex to smallIndex))
                        val cdCell = if (cellValue == null) {
                            stringResource(R.string.cd_cell_empty_format, bigIndex + 1, smallIndex + 1)
                        } else {
                            stringResource(R.string.cd_cell_taken_format, bigIndex + 1, smallIndex + 1, cellValue.name)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    color = if (isLast) Color(0xFFE6C85C).copy(alpha = 0.35f) else Color.Transparent
                                )
                                .then(
                                    if (canTap) {
                                        Modifier.clickable(role = Role.Button) { onCellClick(smallIndex) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .semantics {
                                    if (cdBoardStatus == null) {
                                        contentDescription = cdCell
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (cellValue != null) {
                                BoardMark(
                                    player = cellValue,
                                    color = if (cellValue == Player.X) XColor else OColor,
                                    strokeFraction = 0.14f,
                                    paddingFraction = 0.30f,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        if (smallBoard.status == BoardStatus.WON_X || smallBoard.status == BoardStatus.WON_O) {
            val winnerPlayer = if (smallBoard.status == BoardStatus.WON_X) Player.X else Player.O
            BoardMark(
                player = winnerPlayer,
                color = if (winnerPlayer == Player.X) XColor else OColor,
                strokeFraction = 0.12f,
                paddingFraction = 0.24f,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
