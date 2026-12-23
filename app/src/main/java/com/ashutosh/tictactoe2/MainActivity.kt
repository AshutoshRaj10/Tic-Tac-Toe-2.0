package com.ashutosh.tictactoe2

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ashutosh.tictactoe2.ui.theme.TicTacToe20Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds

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

// Chess.com-inspired dark palette + high-contrast X/O colors
private val SplashBaseColor = Color(0xFF0B1214) // Matches themes.xml windowBackground & BgGradient top
private val CardDark = Color(0xFF262421)
private val CardElevated = Color(0xFF3D3B37)
private val DialogSurface = Color(0xFF252320)
private val SecondaryButtonBg = Color(0xFF45423E)
private val GreenAccent = Color(0xFF3A7CA5)
private val XColor = Color(0xFF4FC3F7)
private val OColor = Color(0xFFFF8A65)
private val TutorialRed = Color(0xFFE53935)
// High-contrast variants when rendered on solid white badges/chips
private val XOnLightColor = Color(0xFF0277BD)
private val OOnLightColor = Color(0xFFD84315)
private val LowTimeBg = Color(0xFF8E2424)
private val LowTimeBorder = Color(0xFFFF8A80)
private val MutedText = Color(0xFFC2BFB9)
private val NeutralDrawColor = Color(0xFFB5B2AC)
private val BgGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0B1214), // Very dark slate-black top
        Color(0xFF132226), // Deep charcoal-teal upper mid
        Color(0xFF213A40), // Muted dark teal lower mid
        Color(0xFF2D4F56)  // Rich deep teal-blue bottom
    )
)
private val GlassColor = Color.White.copy(alpha = 0.07f)
private val GlassBorderColor = Color.White.copy(alpha = 0.16f)

private const val MAX_CONTENT_WIDTH_DP = 560
private const val LOW_TIME_THRESHOLD_SECONDS = 30

enum class AppScreen {
    SPLASH, HOME, TUTORIAL, NEW_GAME, GAME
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
            currentScreen == AppScreen.NEW_GAME ||
            currentScreen == AppScreen.GAME
    ) {
        when (currentScreen) {
            AppScreen.GAME -> showExitDialog = true
            AppScreen.NEW_GAME, AppScreen.TUTORIAL -> navigateTo(AppScreen.HOME)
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
                onMoveToLesson2 = { navigateTo(AppScreen.HOME) }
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

@Composable
private fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(min = 260.dp, max = 380.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DialogSurface)
                .border(0.5.dp, GlassBorderColor, RoundedCornerShape(20.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = MutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryButtonBg,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = dismissText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onConfirm,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = confirmText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Custom-drawn serrated X-circle logo and tire that cross-fade mid-spin.
 */
@Composable
fun LogoTireMark(
    size: Dp,
    rotationDegrees: Float,
    tireAlpha: Float,
    modifier: Modifier = Modifier
) {
    val logoAlpha = (1f - tireAlpha).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotationDegrees },
        contentAlignment = Alignment.Center
    ) {
        // 1. Serrated Circle + X Logo (cached path so rotation is 60/120fps smooth)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = logoAlpha }
                .drawWithCache {
                    val radius = this.size.minDimension / 2f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val teeth = 24
                    val outerPath = Path().apply {
                        for (i in 0 until teeth * 2) {
                            val angle = (i * PI / teeth).toFloat()
                            val r = if (i % 2 == 0) radius * 0.96f else radius * 0.87f
                            val x = center.x + r * cos(angle)
                            val y = center.y + r * sin(angle)
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    val xOff = radius * 0.34f
                    onDrawBehind {
                        drawPath(outerPath, color = Color.White, style = Stroke(width = radius * 0.065f))
                        drawCircle(
                            color = Color.White,
                            radius = radius * 0.74f,
                            center = center,
                            style = Stroke(width = radius * 0.11f)
                        )
                        drawLine(
                            color = XColor,
                            start = Offset(center.x - xOff, center.y - xOff),
                            end = Offset(center.x + xOff, center.y + xOff),
                            strokeWidth = radius * 0.17f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = XColor,
                            start = Offset(center.x + xOff, center.y - xOff),
                            end = Offset(center.x - xOff, center.y + xOff),
                            strokeWidth = radius * 0.17f,
                            cap = StrokeCap.Round
                        )
                    }
                }
        )

        // 2. Stylized Tire (cached so 720° spin is zero-allocation at 60/120fps)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = tireAlpha }
                .drawWithCache {
                    val radius = this.size.minDimension / 2f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)

                    val treads = List(12) { i ->
                        val angle = (i * 30f) * (PI / 180f).toFloat()
                        val startR = radius * 0.65f
                        val endR = radius * 0.92f
                        Offset(center.x + startR * cos(angle), center.y + startR * sin(angle)) to
                            Offset(center.x + endR * cos(angle + 0.15f), center.y + endR * sin(angle + 0.15f))
                    }

                    val holes = List(5) { i ->
                        val angle = (i * 72f - 90f) * (PI / 180f).toFloat()
                        Offset(
                            center.x + radius * 0.34f * cos(angle),
                            center.y + radius * 0.34f * sin(angle)
                        )
                    }

                    onDrawBehind {
                        drawCircle(color = Color(0xFF1F1F1F), radius = radius * 0.95f, center = center)
                        treads.forEach { (start, end) ->
                            drawLine(
                                color = Color(0xFF3A3A3A),
                                start = start,
                                end = end,
                                strokeWidth = radius * 0.08f,
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(color = Color(0xFFBDBDBD), radius = radius * 0.56f, center = center)
                        holes.forEach { holeCenter ->
                            drawCircle(color = Color(0xFF1C1C1C), radius = radius * 0.13f, center = holeCenter)
                        }
                        drawCircle(color = Color(0xFFE0E0E0), radius = radius * 0.13f, center = center)
                    }
                }
        )
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val tireRotation = remember { Animatable(0f) }
    val tireAlpha = remember { Animatable(0f) }
    val staticLogoAlpha = remember { Animatable(1f) }
    val gradientAlpha = remember { Animatable(0f) }
    val logoSize = remember { Animatable(192f) }
    val moveToTop = remember { Animatable(0f) }
    val homeUiAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            gradientAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
        }
        launch {
            tireRotation.animateTo(
                targetValue = 720f,
                animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing)
            )
        }
        tireAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
        staticLogoAlpha.snapTo(0f)
        delay(620.milliseconds)

        staticLogoAlpha.snapTo(1f)
        tireAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
        delay(80.milliseconds)

        launch {
            moveToTop.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoSize.animateTo(
                targetValue = 44f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        delay(180.milliseconds)
        homeUiAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
        delay(100.milliseconds)
        onFinished()
    }

    // Outer Box matches themes.xml #0B1214 so there is zero color flash on launch
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBaseColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = gradientAlpha.value }
                .background(BgGradient)
        )

        val currentSize = logoSize.value.dp
        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val startY = (maxHeight - currentSize) / 2f
        val endY = statusBarTop + 20.dp
        val currentY = startY + (endY - startY) * moveToTop.value

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = currentY)
                .size(currentSize),
            contentAlignment = Alignment.Center
        ) {
            LogoTireMark(
                size = currentSize,
                rotationDegrees = 0f,
                tireAlpha = 0f,
                modifier = Modifier.alpha(staticLogoAlpha.value)
            )
            LogoTireMark(
                size = currentSize,
                rotationDegrees = tireRotation.value,
                tireAlpha = 1f,
                modifier = Modifier.alpha(tireAlpha.value)
            )
        }

        // Reuses exact same layout as HomeScreen (no duplication)
        HomeContent(
            showHeaderLogo = false,
            interactive = false,
            onPassAndPlayClick = {},
            onTutorialClick = {},
            modifier = Modifier.graphicsLayer { alpha = homeUiAlpha.value }
        )
    }
}

@Composable
fun HomeScreen(
    onPassAndPlayClick: () -> Unit,
    onTutorialClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
    ) {
        HomeContent(
            showHeaderLogo = true,
            interactive = true,
            onPassAndPlayClick = onPassAndPlayClick,
            onTutorialClick = onTutorialClick
        )
    }
}

@Composable
private fun HomeContent(
    showHeaderLogo: Boolean,
    interactive: Boolean,
    onPassAndPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTutorialClick: () -> Unit = {}
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (interactive) Modifier.verticalScroll(scrollState) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Top Section: Logo + Title ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 20.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showHeaderLogo) {
                LogoTireMark(
                    size = 44.dp,
                    rotationDegrees = 0f,
                    tireAlpha = 0f
                )
            } else {
                Spacer(modifier = Modifier.size(44.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.app_title_caps),
                color = Color.White,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f, fill = true).heightIn(min = 24.dp))

        // --- Bottom Section: Frosted Glass Bar (Tutorial + Pass and Play) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp + navBarBottom)
                .background(GlassColor)
                .border(width = 0.5.dp, color = GlassBorderColor)
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 14.dp,
                    bottom = 14.dp + navBarBottom
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onTutorialClick,
                    enabled = interactive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        contentColor = Color.White,
                        disabledContainerColor = GreenAccent,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Tutorial",
                        color = Color.White,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onPassAndPlayClick,
                    enabled = interactive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        contentColor = Color.White,
                        disabledContainerColor = GreenAccent,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.pass_and_play),
                        color = Color.White,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private sealed interface TutorialTarget {
    data object FullBoard : TutorialTarget
    data class BigBoard(val index: Int) : TutorialTarget
    data class Cell(val bigIndex: Int, val smallIndex: Int) : TutorialTarget
}

private enum class TutorialAction {
    NEXT,
    LESSON_2
}

private data class TutorialStep(
    val target: TutorialTarget,
    val caption: String,
    val action: TutorialAction? = null,
    val secondaryTarget: TutorialTarget? = null
)

@Composable
fun TutorialGameScreen(
    onBackToHome: () -> Unit,
    onMoveToLesson2: () -> Unit
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var computerMovePlayed by rememberSaveable { mutableStateOf(false) }
    var showBox7AfterComputerMove by rememberSaveable { mutableStateOf(false) }
    var encodedMoves by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var userChosenSmall by rememberSaveable { mutableIntStateOf(-1) }
    val history = remember(encodedMoves) {
        GameEngine.replayHistory(Player.X, encodedMoves)
    }
    val gameState = history.last()

    LaunchedEffect(stepIndex) {
        if (stepIndex == 4) {
            computerMovePlayed = false
            showBox7AfterComputerMove = false
            delay(300.milliseconds)
            val currentHistory = GameEngine.replayHistory(Player.X, encodedMoves)
            if (currentHistory.size == 2) {
                val currentState = currentHistory.last()
                val computerMove = GameEngine.makeMove(currentState, 0, 7)
                check(computerMove != currentState) { "Tutorial computer move (0, 7) was not legal." }
                encodedMoves = encodedMoves + (0 * 9 + 7)
            } else {
                check(
                    currentHistory.size == 3 && currentHistory.last().lastMove == (0 to 7)
                ) { "Tutorial history is invalid at the computer move." }
            }
            computerMovePlayed = true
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
            "Send Opponent to Top-Left Big-Box.",
            secondaryTarget = TutorialTarget.BigBoard(8)
        )
        3 -> TutorialStep(TutorialTarget.BigBoard(0), "Computer must play here.", TutorialAction.NEXT)
        4 -> if (computerMovePlayed) {
            TutorialStep(
                TutorialTarget.Cell(0, 7),
                "Computer sent you to Bottom-Mid Big Box.",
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
            TutorialTarget.BigBoard(userChosenSmall.coerceIn(0, 8)),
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
        encodedMoves = encodedMoves + (bigIndex * 9 + smallIndex)
        if (stepIndex == 2) {
            stepIndex = 3
        } else {
            userChosenSmall = smallIndex
            stepIndex = 6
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
                            TutorialAction.NEXT -> stepIndex += 1
                            TutorialAction.LESSON_2 -> onMoveToLesson2()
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
            timeControlLabel = "Tutorial",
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
            canGoBack = false,
            canGoForward = false,
            canReopenResult = false,
            onNewClick = {},
            onBackClick = {},
            onForwardClick = {},
            interactive = false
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
                        .fillMaxHeight(),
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
private fun TutorialOverlay(
    target: TutorialTarget,
    secondaryTarget: TutorialTarget?,
    caption: String,
    action: TutorialAction?,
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
        val cardLeftPx = if (target == TutorialTarget.FullBoard) {
            (boardWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx)
        } else {
            (targetRect.right - cardWidthPx * 0.65f)
                .coerceIn(
                    marginPx,
                    (boardWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx)
                )
        }
        val cardTopPx = if (target == TutorialTarget.FullBoard) {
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
                    size = androidx.compose.ui.geometry.Size(it.width, it.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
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
                size = androidx.compose.ui.geometry.Size(targetRect.width, targetRect.height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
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

@Composable
fun NewGameScreen(
    selectedTimeControl: TimeControl,
    onTimeControlChange: (TimeControl) -> Unit,
    startingPlayer: Player,
    onStartingPlayerChange: (Player) -> Unit,
    playerXName: String,
    playerOName: String,
    onPlayerXNameChange: (String) -> Unit,
    onPlayerONameChange: (String) -> Unit,
    onSwapNames: () -> Unit,
    onBackClick: () -> Unit,
    onStartGameClick: () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(14.dp)
    val scrollState = rememberScrollState()
    val cdExpand = stringResource(R.string.cd_expand_time_controls)
    val cdCollapse = stringResource(R.string.cd_collapse_time_controls)
    val cdBack = stringResource(R.string.cd_back)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Header with Back Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    ThickBackArrow(contentDescription = cdBack)
                }
                Text(
                    text = stringResource(R.string.new_game),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 48.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Expandable Time Control Dropdown (Chess.com style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(cardShape)
                    .background(GlassColor)
                    .border(0.5.dp, GlassBorderColor, cardShape)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics {
                        stateDescription = if (expanded) cdCollapse else cdExpand
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTimeControl.category) {
                        "Blitz" -> BlitzIcon()
                        "Rapid" -> RapidIcon()
                        else -> Text(text = "∞", color = Color.White, fontSize = 18.sp)
                    }
                    Text(
                        text = selectedTimeControl.label,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "(${localizedCategoryLabel(selectedTimeControl.category)})",
                        color = MutedText,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (expanded) "▲" else "▼",
                    color = MutedText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(150)),
                exit = shrinkVertically(
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(120))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(cardShape)
                        .background(GlassColor)
                        .border(0.5.dp, GlassBorderColor, cardShape)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TimeCategoryRow(
                        title = stringResource(R.string.time_blitz),
                        icon = { BlitzIcon() },
                        options = listOf(TimeControl.BLITZ_5, TimeControl.BLITZ_5_5),
                        selected = selectedTimeControl,
                        onSelect = {
                            onTimeControlChange(it)
                            expanded = false
                        }
                    )
                    TimeCategoryRow(
                        title = stringResource(R.string.time_rapid),
                        icon = { RapidIcon() },
                        options = listOf(TimeControl.RAPID_10, TimeControl.RAPID_10_10),
                        selected = selectedTimeControl,
                        onSelect = {
                            onTimeControlChange(it)
                            expanded = false
                        }
                    )
                    TimeCategoryRow(
                        title = "∞ ${stringResource(R.string.time_casual)}",
                        options = listOf(TimeControl.NO_TIMER),
                        selected = selectedTimeControl,
                        onSelect = {
                            onTimeControlChange(it)
                            expanded = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Player Names Card (X and O with non-overlapping swap button)
            PlayerNamesCard(
                playerXName = playerXName,
                playerOName = playerOName,
                onPlayerXNameChange = onPlayerXNameChange,
                onPlayerONameChange = onPlayerONameChange,
                onSwapNames = onSwapNames
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Start With Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .clip(cardShape)
                    .background(GlassColor)
                    .border(0.5.dp, GlassBorderColor, cardShape)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.start_with),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerToggleChip(
                        symbol = "X",
                        selectedColor = XOnLightColor,
                        unselectedColor = XColor,
                        selected = startingPlayer == Player.X,
                        contentDescription = stringResource(R.string.cd_start_with_format, "X"),
                        onClick = { onStartingPlayerChange(Player.X) }
                    )
                    PlayerToggleChip(
                        symbol = "O",
                        selectedColor = OOnLightColor,
                        unselectedColor = OColor,
                        selected = startingPlayer == Player.O,
                        contentDescription = stringResource(R.string.cd_start_with_format, "O"),
                        onClick = { onStartingPlayerChange(Player.O) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onStartGameClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
            ) {
                Text(
                    text = stringResource(R.string.start_game),
                    color = Color.White,
                    fontSize = 19.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun localizedCategoryLabel(category: String): String {
    return when (category) {
        "Blitz" -> stringResource(R.string.time_blitz)
        "Rapid" -> stringResource(R.string.time_rapid)
        else -> stringResource(R.string.time_casual)
    }
}

@Composable
private fun PlayerToggleChip(
    symbol: String,
    selectedColor: Color,
    unselectedColor: Color,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .widthIn(min = 48.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color.White else GlassColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Color.White else GlassBorderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .semantics {
                this.role = Role.RadioButton
                this.selected = selected
                this.contentDescription = contentDescription
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (selected) selectedColor else unselectedColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun PlayerNamesCard(
    playerXName: String,
    playerOName: String,
    onPlayerXNameChange: (String) -> Unit,
    onPlayerONameChange: (String) -> Unit,
    onSwapNames: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val cardShape = RoundedCornerShape(14.dp)
    val defaultPlayer1 = stringResource(R.string.default_player_1)
    val defaultPlayer2 = stringResource(R.string.default_player_2)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val cdSwap = stringResource(R.string.cd_swap_names)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(GlassColor)
            .border(0.5.dp, GlassBorderColor, cardShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            PlayerNameRow(
                symbol = "X",
                symbolColor = XColor,
                name = playerXName,
                defaultName = defaultPlayer1,
                onNameChange = onPlayerXNameChange
            )
            HorizontalDivider(
                color = GlassBorderColor,
                thickness = 1.dp
            )
            PlayerNameRow(
                symbol = "O",
                symbolColor = OColor,
                name = playerOName,
                defaultName = defaultPlayer2,
                onNameChange = onPlayerONameChange
            )
        }

        // Dedicated non-overlapping swap button column (48dp touch target)
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = {
                    focusManager.clearFocus()
                    onSwapNames()
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.5.dp, GlassBorderColor, CircleShape)
                    .semantics { contentDescription = cdSwap }
            ) {
                Canvas(
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
                ) {
                    val w = size.width
                    val h = size.height
                    val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val color = Color.White.copy(alpha = 0.9f)

                    val pathUp = Path().apply {
                        moveTo(0f, h * 0.78f)
                        lineTo(w * 0.25f, h * 0.78f)
                        lineTo(w * 0.68f, h * 0.22f)
                        lineTo(w * 0.94f, h * 0.22f)
                    }
                    val pathDown = Path().apply {
                        moveTo(0f, h * 0.22f)
                        lineTo(w * 0.25f, h * 0.22f)
                        lineTo(w * 0.68f, h * 0.78f)
                        lineTo(w * 0.94f, h * 0.78f)
                    }
                    drawPath(pathUp, color = color, style = stroke)
                    drawPath(pathDown, color = color, style = stroke)

                    val arrowUp = Path().apply {
                        moveTo(w * 0.78f, h * 0.06f)
                        lineTo(w * 0.96f, h * 0.22f)
                        lineTo(w * 0.78f, h * 0.38f)
                    }
                    val arrowDown = Path().apply {
                        moveTo(w * 0.78f, h * 0.62f)
                        lineTo(w * 0.96f, h * 0.78f)
                        lineTo(w * 0.78f, h * 0.94f)
                    }
                    drawPath(arrowUp, color = color, style = stroke)
                    drawPath(arrowDown, color = color, style = stroke)
                }
            }
        }
    }
}

@Composable
private fun PlayerNameRow(
    symbol: String,
    symbolColor: Color,
    name: String,
    defaultName: String,
    onNameChange: (String) -> Unit
) {
    var hasFocus by remember { mutableStateOf(false) }
    val cdPlayerName = stringResource(R.string.cd_player_name_format, symbol)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = symbol,
            color = symbolColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )

        BasicTextField(
            value = name,
            onValueChange = { if (it.length <= 20) onNameChange(it) },
            singleLine = true,
            cursorBrush = SolidColor(symbolColor),
            textStyle = TextStyle(
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (name.isEmpty()) {
                        Text(
                            text = defaultName,
                            color = MutedText.copy(alpha = 0.6f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = cdPlayerName }
                .onFocusChanged { focusState ->
                    if (hasFocus && !focusState.isFocused && name.isBlank()) {
                        onNameChange(defaultName)
                    }
                    hasFocus = focusState.isFocused
                }
        )
    }
}

@Composable
fun TimeCategoryRow(
    title: String,
    options: List<TimeControl>,
    selected: TimeControl,
    onSelect: (TimeControl) -> Unit,
    icon: (@Composable () -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon?.invoke()
            Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val isSelected = option == selected
                val cdOption = stringResource(R.string.cd_time_option_format, option.label, title)
                Surface(
                    onClick = { onSelect(option) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .semantics {
                            this.role = Role.RadioButton
                            this.selected = isSelected
                            this.contentDescription = cdOption
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) GreenAccent else GlassColor,
                    border = if (isSelected) null else BorderStroke(0.5.dp, GlassBorderColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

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
fun GameOverDialog(
    title: String,
    titleColor: Color,
    playerXName: String,
    playerOName: String,
    xBoxes: Int,
    oBoxes: Int,
    onReplay: () -> Unit,
    onDismiss: () -> Unit
) {
    val cdClose = stringResource(R.string.cd_close_dialog)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2C2A27),
            border = BorderStroke(0.5.dp, GlassBorderColor),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(min = 260.dp, max = 380.dp)
                .fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(48.dp)
                        .semantics { contentDescription = cdClose }
                ) {
                    Text(
                        text = "✕",
                        color = MutedText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 36.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = titleColor,
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF21201D),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 18.dp)) {
                            ScoreDialogRow(
                                symbol = "X",
                                symbolColor = XColor,
                                playerName = playerXName,
                                score = xBoxes
                            )
                            HorizontalDivider(
                                color = Color(0xFF3A3834),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                            ScoreDialogRow(
                                symbol = "O",
                                symbolColor = OColor,
                                playerName = playerOName,
                                score = oBoxes
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = onReplay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                    ) {
                        Text(
                            text = stringResource(R.string.action_replay),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreDialogRow(
    symbol: String,
    symbolColor: Color,
    playerName: String,
    score: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = symbol,
                color = symbolColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = playerName,
                color = MutedText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = score.toString(),
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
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
private fun GameTopBar(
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
private fun GameActionBar(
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

@Composable
private fun ActionIcon(iconType: String) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = w * 0.16f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (iconType) {
            "back" -> {
                val path = Path().apply {
                    moveTo(w * 0.66f, h * 0.18f)
                    lineTo(w * 0.32f, h * 0.50f)
                    lineTo(w * 0.66f, h * 0.82f)
                }
                drawPath(path, color = Color.White, style = stroke)
            }
            "forward" -> {
                val path = Path().apply {
                    moveTo(w * 0.34f, h * 0.18f)
                    lineTo(w * 0.68f, h * 0.50f)
                    lineTo(w * 0.34f, h * 0.82f)
                }
                drawPath(path, color = Color.White, style = stroke)
            }
            else -> {
                drawArc(
                    color = Color.White,
                    startAngle = -55f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.68f),
                    style = stroke
                )
                val head = Path().apply {
                    moveTo(w * 0.64f, h * 0.08f)
                    lineTo(w * 0.82f, h * 0.24f)
                    lineTo(w * 0.60f, h * 0.32f)
                }
                drawPath(head, color = Color.White, style = stroke)
            }
        }
    }
}

@Composable
fun BottomActionButton(
    iconType: String,
    label: String,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dimWhenDisabled: Boolean = true
) {
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .alpha(if (enabled || !dimWhenDisabled) 1f else 0.35f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ActionIcon(iconType)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = MutedText,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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

@Composable
fun ThickBackArrow(
    modifier: Modifier = Modifier,
    color: Color = MutedText,
    size: Dp = 26.dp,
    contentDescription: String? = null
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(
            width = w * 0.16f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.20f, h * 0.50f),
            end = Offset(w * 0.86f, h * 0.50f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        val head = Path().apply {
            moveTo(w * 0.48f, h * 0.20f)
            lineTo(w * 0.18f, h * 0.50f)
            lineTo(w * 0.48f, h * 0.80f)
        }
        drawPath(head, color = color, style = stroke)
    }
}

@Composable
fun BlitzIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFF9C838),
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bolt = Path().apply {
            moveTo(w * 0.28f, h * 0.05f)
            lineTo(w * 0.72f, h * 0.05f)
            lineTo(w * 0.52f, h * 0.42f)
            lineTo(w * 0.80f, h * 0.42f)
            lineTo(w * 0.30f, h * 0.96f)
            lineTo(w * 0.42f, h * 0.55f)
            lineTo(w * 0.18f, h * 0.55f)
            close()
        }
        drawPath(bolt, color = color)
    }
}

@Composable
fun RapidIcon(
    modifier: Modifier = Modifier,
    color: Color = GreenAccent,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = w * 0.13f

        drawLine(
            color = color,
            start = Offset(w * 0.34f, h * 0.10f),
            end = Offset(w * 0.66f, h * 0.10f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.50f, h * 0.10f),
            end = Offset(w * 0.50f, h * 0.22f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = color,
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.58f),
            style = Stroke(width = strokeW)
        )
        val hand = Path().apply {
            moveTo(w * 0.50f, h * 0.36f)
            lineTo(w * 0.57f, h * 0.60f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.43f, h * 0.60f)
            close()
        }
        drawPath(hand, color = color)
    }
}
