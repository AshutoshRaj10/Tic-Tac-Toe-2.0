package com.ashutosh.tictactoe2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.window.Dialog
import com.ashutosh.tictactoe2.ui.theme.TicTacToe20Theme
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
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
                    color = BgDark
                ) {
                    TicTacToe2Root()
                }
            }
        }
    }
}

// Chess.com-inspired dark palette + your X/O colors
private val BgDark = Color(0xFF302E2B)
private val CardDark = Color(0xFF262421)
private val CardElevated = Color(0xFF3D3B37)
private val GreenAccent = Color(0xFF3A7CA5)
private val XColor = Color(0xFF4FC3F7)
private val OColor = Color(0xFFFF8A65)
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


enum class AppScreen {
    SPLASH, HOME, NEW_GAME, GAME
}

@Composable
fun TicTacToe2Root() {
    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedTimeControl by remember { mutableStateOf(TimeControl.RAPID_10) }
    var startingPlayer by remember { mutableStateOf(Player.X) }
    var playerXName by remember { mutableStateOf("Player 1") }
    var playerOName by remember { mutableStateOf("Player 2") }

    BackHandler(enabled = currentScreen == AppScreen.NEW_GAME || currentScreen == AppScreen.GAME) {
        when (currentScreen) {
            AppScreen.GAME -> showExitDialog = true
            AppScreen.NEW_GAME -> currentScreen = AppScreen.HOME
            else -> Unit
        }
    }

    if (showExitDialog) {
        Dialog(onDismissRequest = { showExitDialog = false }) {
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF252320))
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "Leave Game?",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF43403B))
                            .clickable { showExitDialog = false }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3E84AD))
                            .clickable {
                                showExitDialog = false
                                currentScreen = AppScreen.NEW_GAME
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Yes",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            if (initialState == AppScreen.SPLASH && targetState == AppScreen.HOME) {
                EnterTransition.None togetherWith ExitTransition.None
            } else if (targetState.ordinal > initialState.ordinal) {
                // Forward navigation (e.g., Home -> Pass and Play): slide right-to-left
                (slideInHorizontally(tween(320)) { width -> width } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(320)) { width -> -width / 3 } + fadeOut(tween(180)))
            } else {
                // Back navigation (e.g., New Game -> Home): slide left-to-right
                (slideInHorizontally(tween(320)) { width -> -width / 3 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(320)) { width -> width } + fadeOut(tween(180)))
            }
        },
        label = "screenTransition"
    ) { screen ->
        when (screen) {
            AppScreen.SPLASH -> SplashScreen(
                onFinished = { currentScreen = AppScreen.HOME }
            )

            AppScreen.HOME -> HomeScreen(
                onPassAndPlayClick = { currentScreen = AppScreen.NEW_GAME }
            )

            AppScreen.NEW_GAME -> NewGameScreen(
                selectedTimeControl = selectedTimeControl,
                onTimeControlChange = { selectedTimeControl = it },
                startingPlayer = startingPlayer,
                onStartingPlayerChange = { startingPlayer = it },
                playerXName = playerXName,
                playerOName = playerOName,
                onPlayerXNameChange = { playerXName = it.take(20) },
                onPlayerONameChange = { playerOName = it.take(20) },
                onSwapNames = {
                    val temp = playerXName
                    playerXName = playerOName
                    playerOName = temp
                },
                onBackClick = { currentScreen = AppScreen.HOME },
                onStartGameClick = {
                    if (playerXName.isBlank()) playerXName = "Player 1"
                    if (playerOName.isBlank()) playerOName = "Player 2"
                    currentScreen = AppScreen.GAME
                }
            )

            AppScreen.GAME -> GameScreen(
                timeControl = selectedTimeControl,
                startingPlayer = startingPlayer,
                playerXName = playerXName.ifBlank { "Player 1" },
                playerOName = playerOName.ifBlank { "Player 2" },
                onExitToMenu = { showExitDialog = true }
            )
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
    val staticLogoAlpha = remember { Animatable(1f) }  // Cleanly hides static logo while tire spins
    val gradientAlpha = remember { Animatable(0f) }    // 0f = solid #21201D, 1f = full BgGradient
    val logoSize = remember { Animatable(192f) }       // Locked at system splash icon size during spin
    val moveToTop = remember { Animatable(0f) }        // 0f = true screen center, 1f = top of HomeScreen
    val homeUiAlpha = remember { Animatable(0f) }      // Fades in "Pass and Play" at the end

    LaunchedEffect(Unit) {
        // 1. Fade solid #21201D -> BgGradient while spinning & cross-fading Logo -> Tire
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
        // Hide the static logo underneath once the tire is fully visible (no white teeth peeking!)
        staticLogoAlpha.snapTo(0f)
        delay(620.milliseconds)

        // 2. Bring static logo back underneath, then cross-fade Tire out cleanly
        staticLogoAlpha.snapTo(1f)
        tireAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
        delay(80.milliseconds)

        // 3. Glide logo up to HomeScreen's top-middle spot & shrink to 44.dp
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

    // Outer Box ignores system bars so the starting center matches Android's system splash pixel-for-pixel
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF21201D))
    ) {
        // Smoothly fades BgGradient in over #21201D
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = gradientAlpha.value }
                .background(BgGradient)
        )

        val currentSize = logoSize.value.dp
        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val startY = (maxHeight - currentSize) / 2f          // Exact center of full screen
        val endY = statusBarTop + 20.dp                      // Exact top position on HomeScreen
        val currentY = startY + (endY - startY) * moveToTop.value

        // Animated Logo -> Clean Spinning Tire -> Logo -> Top-Center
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

        // Exact match to HomeScreen Title + 3 Full-Width Frosted Glass Bars
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = homeUiAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 20.dp + 44.dp + 14.dp), // Clears the gliding 44.dp logo
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TIC-TAC-TOE 2.0",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val bandHeight = 88.dp

            // Bar 1: Play Online (Coming Soon)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .background(GlassColor)
                    .border(width = 0.5.dp, color = GlassBorderColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        disabledContainerColor = GreenAccent,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)) { append("Play Online ") }
                            withStyle(SpanStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)) { append("(Coming Soon)") }
                        },
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bar 2: Room Code (Coming Soon)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .background(GlassColor)
                    .border(width = 0.5.dp, color = GlassBorderColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        disabledContainerColor = GreenAccent,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)) { append("Room Code ") }
                            withStyle(SpanStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)) { append("(Coming Soon)") }
                        },
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bar 3: Pass and Play
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight + navBarBottom)
                    .background(GlassColor)
                    .border(width = 0.5.dp, color = GlassBorderColor)
                    .padding(bottom = navBarBottom)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                ) {
                    Text(
                        text = "Pass and Play",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}


@Composable
fun HomeScreen(
    onPassAndPlayClick: () -> Unit
) {
    // True frosted-glass effect over the dark BgGradient (no black box look)
    val glassColor = Color.White.copy(alpha = 0.07f)
    val glassBorderColor = Color.White.copy(alpha = 0.16f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Top Section: Logo + Title ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LogoTireMark(
                    size = 44.dp,
                    rotationDegrees = 0f,
                    tireAlpha = 0f
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "TIC-TAC-TOE 2.0",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
            }

            // Pushes the 3 equal full-width glass bars down to the bottom
            Spacer(modifier = Modifier.weight(1f))

            // --- Bottom Section: 3 Full-Width Frosted Glass Bars ---
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val bandHeight = 88.dp

            // Bar 1: Play Online (Coming Soon) — Full width edge-to-edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .background(glassColor)
                    .border(
                        width = 0.5.dp,
                        color = glassBorderColor
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        disabledContainerColor = GreenAccent, // Exact same blue as Pass and Play
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)) {
                                append("Play Online ")
                            }
                            withStyle(SpanStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)) {
                                append("(Coming Soon)")
                            }
                        },
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bar 2: Room Code (Coming Soon) — Full width edge-to-edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .background(glassColor)
                    .border(
                        width = 0.5.dp,
                        color = glassBorderColor
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        disabledContainerColor = GreenAccent, // Exact same blue as Pass and Play
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)) {
                                append("Room Code ")
                            }
                            withStyle(SpanStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)) {
                                append("(Coming Soon)")
                            }
                        },
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bar 3: Pass and Play — Full width, extends all the way to the very bottom edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bandHeight + navBarBottom)
                    .background(glassColor)
                    .border(
                        width = 0.5.dp,
                        color = glassBorderColor
                    )
                    .padding(bottom = navBarBottom)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onPassAndPlayClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                ) {
                    Text(
                        text = "Pass and Play",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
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
    var expanded by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        // Header with Back Arrow
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClick) {
                ThickBackArrow()
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "New Game",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1.4f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Expandable Time Control Dropdown (Chess.com style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(GlassColor)
                .border(0.5.dp, GlassBorderColor, cardShape)
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                when (selectedTimeControl.category) {
                    "Blitz" -> BlitzIcon()
                    "Rapid" -> RapidIcon()
                    else -> Text(text = "∞", fontSize = 18.sp)
                }
                Text(
                    text = selectedTimeControl.label,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "(${selectedTimeControl.category})",
                    color = Color(0xFFB5B2AC),
                    fontSize = 13.sp
                )
            }
            Text(
                text = if (expanded) "▲" else "▼",
                color = Color(0xFFB5B2AC),
                fontSize = 14.sp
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
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassColor)
                    .border(0.5.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeCategoryRow(
                    title = "Blitz",
                    icon = { BlitzIcon() },
                    options = listOf(TimeControl.BLITZ_5, TimeControl.BLITZ_5_5),
                    selected = selectedTimeControl,
                    onSelect = {
                        onTimeControlChange(it)
                        expanded = false
                    }
                )
                TimeCategoryRow(
                    title = "Rapid",
                    icon = { RapidIcon() },
                    options = listOf(TimeControl.RAPID_10, TimeControl.RAPID_10_10),
                    selected = selectedTimeControl,
                    onSelect = {
                        onTimeControlChange(it)
                        expanded = false
                    }
                )
                TimeCategoryRow(
                    title = "∞ Casual",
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

        // Player Names Card (X and O with center swap button)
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
                .clip(cardShape)
                .background(GlassColor)
                .border(0.5.dp, GlassBorderColor, cardShape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Start With",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerToggleChip(
                    symbol = "X",
                    textColor = XColor,
                    selected = startingPlayer == Player.X,
                    onClick = { onStartingPlayerChange(Player.X) }
                )
                PlayerToggleChip(
                    symbol = "O",
                    textColor = OColor,
                    selected = startingPlayer == Player.O,
                    onClick = { onStartingPlayerChange(Player.O) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onStartGameClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
        ) {
            Text(
                text = "Start Game",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlayerToggleChip(
    symbol: String,
    textColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color.White else GlassColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Color.White else GlassBorderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = textColor,
            fontSize = 16.sp,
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(GlassColor)
            .border(0.5.dp, GlassBorderColor, cardShape),
        contentAlignment = Alignment.Center
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PlayerNameRow(
                symbol = "X",
                symbolColor = XColor,
                name = playerXName,
                defaultName = "Player 1",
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
                defaultName = "Player 2",
                onNameChange = onPlayerONameChange
            )
        }

        // Centered Chess.com-style crossing swap arrows
        IconButton(
            onClick = {
                focusManager.clearFocus()
                onSwapNames()
            },
            modifier = Modifier.size(40.dp)
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val color = Color.White.copy(alpha = 0.85f)

                // Bottom-left to top-right crossing path
                val pathUp = Path().apply {
                    moveTo(0f, h * 0.78f)
                    lineTo(w * 0.25f, h * 0.78f)
                    lineTo(w * 0.68f, h * 0.22f)
                    lineTo(w * 0.94f, h * 0.22f)
                }
                // Top-left to bottom-right crossing path
                val pathDown = Path().apply {
                    moveTo(0f, h * 0.22f)
                    lineTo(w * 0.25f, h * 0.22f)
                    lineTo(w * 0.68f, h * 0.78f)
                    lineTo(w * 0.94f, h * 0.78f)
                }
                drawPath(pathUp, color = color, style = stroke)
                drawPath(pathDown, color = color, style = stroke)

                // Arrowhead top-right
                val arrowUp = Path().apply {
                    moveTo(w * 0.78f, h * 0.06f)
                    lineTo(w * 0.96f, h * 0.22f)
                    lineTo(w * 0.78f, h * 0.38f)
                }
                // Arrowhead bottom-right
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

@Composable
private fun PlayerNameRow(
    symbol: String,
    symbolColor: Color,
    name: String,
    defaultName: String,
    onNameChange: (String) -> Unit
) {
    var hasFocus by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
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
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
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
                Surface(
                    onClick = { onSelect(option) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) GreenAccent else GlassColor,
                    border = if (isSelected) null else BorderStroke(0.5.dp, GlassBorderColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

fun getWinningLine(bigBoard: List<Player?>): List<Int>? {
    val patterns = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Columns
        listOf(0, 4, 8), listOf(2, 4, 6)                   // Diagonals
    )
    for (pattern in patterns) {
        val (a, b, c) = pattern
        if (bigBoard[a] != null && bigBoard[a] == bigBoard[b] && bigBoard[a] == bigBoard[c]) {
            return pattern
        }
    }
    return null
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
        delay(220.milliseconds) // Brief pause so the user admires the slash before popup appears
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

        // Slightly extend past the center of the first/last X or O for a cleaner slash
        val dx = end.x - start.x
        val dy = end.y - start.y
        val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val ext = minOf(cellW, cellH) * 0.28f
        val extStart = Offset(start.x - (dx / len) * ext, start.y - (dy / len) * ext)
        val extEnd = Offset(end.x + (dx / len) * ext, end.y + (dy / len) * ext)

        val currentEnd = Offset(
            x = extStart.x + (extEnd.x - extStart.x) * progress.value,
            y = extStart.y + (extEnd.y - extStart.y) * progress.value
        )

        // Subtle outer glow
        drawLine(
            color = winnerColor.copy(alpha = 0.35f),
            start = extStart,
            end = currentEnd,
            strokeWidth = 22.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Crisp main slash line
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
    winnerName: String,
    winnerColor: Color,
    xBoxes: Int,
    oBoxes: Int,
    onReplay: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2C2A27),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Top-right close (X) button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(36.dp)
                ) {
                    Text(
                        text = "✕",
                        color = Color(0xFF9E9B95),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$winnerName Wins!",
                        color = winnerColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Score Card: X / O on LHS, Captured Boxes on RHS
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF21201D),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "X",
                                    color = Color(0xFF4FC3F7),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = xBoxes.toString(),
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(
                                color = Color(0xFF3A3834),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "O",
                                    color = Color(0xFFFF8A65),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = oBoxes.toString(),
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Replay button at the bottom
                    Button(
                        onClick = onReplay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                    ) {
                        Text(
                            text = "Replay",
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
fun GameScreen(
    timeControl: TimeControl,
    startingPlayer: Player,
    playerXName: String,
    playerOName: String,
    onExitToMenu: () -> Unit
) {
    var history by remember(startingPlayer, timeControl) {
        mutableStateOf(listOf(GameEngine.newGame(startingPlayer)))
    }
    var viewIndex by remember(startingPlayer, timeControl) { mutableIntStateOf(0) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showWinDialog by remember { mutableStateOf(false) }
    var hasShownWinDialogOnce by remember { mutableStateOf(false) }
    var xTimeSec by remember(timeControl, startingPlayer) { mutableStateOf(timeControl.initialSeconds) }
    var oTimeSec by remember(timeControl, startingPlayer) { mutableStateOf(timeControl.initialSeconds) }
    var timeoutWinner by remember(timeControl, startingPlayer) { mutableStateOf<Player?>(null) }

    val latestState = history.last()
    val displayedState = history[viewIndex]
    val isLive = viewIndex == history.lastIndex
    val haptic = LocalHapticFeedback.current
    val cellInteractionSource = remember { MutableInteractionSource() }

    // Countdown timer for active player
    LaunchedEffect(latestState.currentPlayer, latestState.gameResult, timeoutWinner, timeControl) {
        if (timeControl.initialSeconds == null) return@LaunchedEffect
        if (latestState.gameResult != GameResult.IN_PROGRESS || timeoutWinner != null) return@LaunchedEffect
        while (true) {
            delay(1000.milliseconds)
            if (latestState.currentPlayer == Player.X) {
                val next = (xTimeSec ?: 0) - 1
                if (next <= 0) {
                    xTimeSec = 0
                    timeoutWinner = Player.O
                    break
                } else {
                    xTimeSec = next
                }
            } else {
                val next = (oTimeSec ?: 0) - 1
                if (next <= 0) {
                    oTimeSec = 0
                    timeoutWinner = Player.X
                    break
                } else {
                    oTimeSec = next
                }
            }
        }
    }

    val effectiveResult = when (timeoutWinner) {
        Player.X -> GameResult.WON_X
        Player.O -> GameResult.WON_O
        null -> latestState.gameResult
    }

    val bigBoard: List<Player?> = remember(displayedState) {
        displayedState.boards.map {
            when (it.status) {
                BoardStatus.WON_X -> Player.X
                BoardStatus.WON_O -> Player.O
                else -> null
            }
        }
    }
    val winningLine = remember(bigBoard) {
        getWinningLine(bigBoard)
    }

    val winner: Player? = when (effectiveResult) {
        GameResult.WON_X -> Player.X
        GameResult.WON_O -> Player.O
        else -> null
    }

    fun resetGame() {
        history = listOf(GameEngine.newGame(startingPlayer))
        viewIndex = 0
        xTimeSec = timeControl.initialSeconds
        oTimeSec = timeControl.initialSeconds
        timeoutWinner = null
        showWinDialog = false
        hasShownWinDialogOnce = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onExitToMenu) {
                ThickBackArrow()
            }
            Text(
                text = "Tic-Tac-Toe 2.0",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (!isLive) "Review" else timeControl.label,
                color = if (!isLive) Color(0xFFFFD54F) else Color(0xFFB5B2AC),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(end = 12.dp)
            )
        }

        // Top Player Bar (O)
        PlayerBar(
            label = playerOName,
            symbol = "O",
            score = displayedState.oScore,
            color = OColor,
            timeSecondsProvider = { oTimeSec },
            isActive = effectiveResult == GameResult.IN_PROGRESS && latestState.currentPlayer == Player.O
        )

        // Status Line
        val timeoutWinnerName = if (timeoutWinner == Player.X) playerXName else playerOName
        val displayedWinner = when {
            isLive && timeoutWinner != null -> timeoutWinner
            displayedState.gameResult == GameResult.WON_X -> Player.X
            displayedState.gameResult == GameResult.WON_O -> Player.O
            else -> null
        }
        val displayedIsDraw = (isLive && timeoutWinner == null && displayedState.gameResult == GameResult.DRAW) ||
                (!isLive && displayedState.gameResult == GameResult.DRAW)

        if (timeoutWinner != null && isLive) {
            Text(
                text = "$timeoutWinnerName wins on time!",
                color = if (timeoutWinner == Player.X) Color(0xFF4FC3F7) else Color(0xFFFF8A65),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        } else if (displayedWinner != null) {
            Text(
                text = "${if (displayedWinner == Player.X) playerXName else playerOName} Wins!",
                color = if (displayedWinner == Player.X) Color(0xFF4FC3F7) else Color(0xFFFF8A65),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        } else if (displayedIsDraw) {
            Text(
                text = "It's a Draw!",
                color = Color(0xFF9E9B95),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            val displayedPlayer = displayedState.currentPlayer
            val displayedIsFreeMove = displayedState.activeBigBoardIndex == null
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (displayedPlayer == Player.X) "X" else "O",
                    color = if (displayedPlayer == Player.X) Color(0xFF4FC3F7) else Color(0xFFFF8A65),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                if (displayedIsFreeMove) {
                    Text(
                        text = "  •  ",
                        color = Color(0xFF9E9B95),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Free move",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Main 9x9 Nested Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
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
                                    viewIndex > 0

                            BigBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                bigIndex = bigIndex,
                                smallBoard = smallBoard,
                                isPlayable = isPlayable,
                                highlightLines = highlightLines,
                                contentAlpha = contentAlpha,
                                interactionSource = cellInteractionSource,
                                lastMove = displayedState.lastMove,
                                onCellClick = { smallIndex ->
                                    val updated = GameEngine.makeMove(latestState, bigIndex, smallIndex)
                                    if (updated != latestState) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        // Add increment bonus to the player who just moved
                                        if (timeControl.incrementSeconds > 0) {
                                            if (latestState.currentPlayer == Player.X) {
                                                xTimeSec = (xTimeSec ?: 0) + timeControl.incrementSeconds
                                            } else {
                                                oTimeSec = (oTimeSec ?: 0) + timeControl.incrementSeconds
                                            }
                                        }
                                        history = history + updated
                                        viewIndex = history.lastIndex
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (winningLine != null && winner != null) {
                WinningSlashOverlay(
                    winningLine = winningLine,
                    winnerColor = if (winner == Player.X) Color(0xFF4FC3F7) else Color(0xFFFF8A65),
                    onAnimationFinished = {
                        if (!hasShownWinDialogOnce) {
                            showWinDialog = true
                            hasShownWinDialogOnce = true
                        }
                    }
                )
            }
        }

        // Bottom Player Bar (X)
        PlayerBar(
            label = playerXName,
            symbol = "X",
            score = displayedState.xScore,
            color = XColor,
            timeSecondsProvider = { xTimeSec },
            isActive = effectiveResult == GameResult.IN_PROGRESS && latestState.currentPlayer == Player.X
        )

        // Bottom Action Bar (Chess.com style: New, Back <, Forward >)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassColor)
                .border(0.5.dp, GlassBorderColor, RoundedCornerShape(14.dp))
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomActionButton(
                icon = "↻",
                label = "New",
                enabled = true,
                onClick = { showResetDialog = true }
            )
            BottomActionButton(
                icon = "<",
                label = "Back",
                enabled = viewIndex > 0,
                onClick = { viewIndex = (viewIndex - 1).coerceAtLeast(0) }
            )
            val canStepForward = viewIndex < history.lastIndex
            BottomActionButton(
                icon = ">",
                label = "Forward",
                enabled = canStepForward || (winner != null && !showWinDialog),
                onClick = {
                    if (canStepForward) {
                        viewIndex = (viewIndex + 1).coerceAtMost(history.lastIndex)
                    } else if (winner != null && !showWinDialog) {
                        showWinDialog = true
                    }
                }
            )

            if (showResetDialog) {
                AlertDialog(
                    onDismissRequest = { showResetDialog = false },
                    containerColor = Color(0xFF262421),
                    title = {
                        Text(
                            text = "Clear Board?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    dismissButton = {
                        Button(
                            onClick = { showResetDialog = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF45423E),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("No", fontWeight = FontWeight.SemiBold)
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showResetDialog = false
                                resetGame()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GreenAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Yes", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }

        if (showWinDialog && winner != null) {
            GameOverDialog(
                winnerName = if (winner == Player.X) playerXName else playerOName,
                winnerColor = if (winner == Player.X) Color(0xFF4FC3F7) else Color(0xFFFF8A65),
                xBoxes = bigBoard.count { it == Player.X },
                oBoxes = bigBoard.count { it == Player.O },
                onReplay = {
                    showWinDialog = false
                    resetGame()
                },
                onDismiss = { showWinDialog = false }
            )
        }
    }
}

@Composable
fun PlayerBar(
    label: String,
    symbol: String,
    score: Int,
    color: Color,
    timeSecondsProvider: () -> Int?, // <-- Lambda instead of raw Int?
    isActive: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isActive) Color.White else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (isActive) Color.White else Color(0xFF55524D),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = symbol,
                    color = color,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column {
                Text(text = label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "Boxes: $score", color = Color(0xFFB5B2AC), fontSize = 12.sp)
            }
        }

        // Only this small ClockDisplay recomposes every second!
        ClockDisplay(
            timeSecondsProvider = timeSecondsProvider,
            isActive = isActive
        )
    }
}

@Composable
private fun ClockDisplay(
    timeSecondsProvider: () -> Int?,
    isActive: Boolean
) {
    val timeSeconds = timeSecondsProvider() ?: return
    val mins = timeSeconds / 60
    val secs = timeSeconds % 60
    val timeStr = String.format(Locale.US, "%d:%02d", mins, secs)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isActive) Color.White else CardDark)
            .border(
                width = if (isActive) 0.dp else 1.dp,
                color = CardElevated,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = timeStr,
            color = if (isActive) Color(0xFF1E1E1E) else Color.LightGray,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
fun BottomActionButton(
    icon: String,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 4.dp)
            .alpha(if (enabled) 1f else 0.35f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = icon, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color(0xFFB5B2AC), fontSize = 11.sp)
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
    interactionSource: MutableInteractionSource,
    lastMove: Pair<Int, Int>?,
    onCellClick: (Int) -> Unit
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

    Box(
        modifier = modifier
            .clip(boxShape)
            .background(boxBgColor)
            .border(
                width = if (isPlayable) 1.dp else 0.5.dp,
                color = if (isPlayable) Color.White.copy(alpha = 0.35f) else GlassBorderColor,
                shape = boxShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Draw only the thin 3x3 grid lines (keeps the glass completely see-through!)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = contentAlpha }
                .padding(4.dp)
        ) {
            val strokeW = 1.5.dp.toPx()
            val thirdW = size.width / 3f
            val thirdH = size.height / 3f

            // Vertical lines
            drawLine(gridLineColor, Offset(thirdW, 0f), Offset(thirdW, size.height), strokeWidth = strokeW)
            drawLine(gridLineColor, Offset(thirdW * 2, 0f), Offset(thirdW * 2, size.height), strokeWidth = strokeW)
            // Horizontal lines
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

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (isLast) Color(0xFF424D3A).copy(alpha = 0.65f) else Color.Transparent)
                                .clickable(
                                    enabled = isPlayable && cellValue == null,
                                    interactionSource = interactionSource,
                                    indication = null
                                ) { onCellClick(smallIndex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (cellValue != null) {
                                Text(
                                    text = cellValue.name,
                                    color = if (cellValue == Player.X) XColor else OColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = smallBoard.status == BoardStatus.WON_X || smallBoard.status == BoardStatus.WON_O,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.7f, animationSpec = tween(220))
        ) {
            val isX = smallBoard.status == BoardStatus.WON_X
            Text(
                text = if (isX) "X" else "O",
                color = if (isX) XColor else OColor,
                fontSize = 68.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}


@Composable
fun ThickBackArrow(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFB5B2AC),
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(
            width = w * 0.16f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        // Horizontal shaft
        drawLine(
            color = color,
            start = Offset(w * 0.20f, h * 0.50f),
            end = Offset(w * 0.86f, h * 0.50f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        // Arrowhead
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

        // Top crown bar
        drawLine(
            color = color,
            start = Offset(w * 0.34f, h * 0.10f),
            end = Offset(w * 0.66f, h * 0.10f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        // Small stem connecting crown to ring
        drawLine(
            color = color,
            start = Offset(w * 0.50f, h * 0.10f),
            end = Offset(w * 0.50f, h * 0.22f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        // Outer stopwatch ring
        drawCircle(
            color = color,
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.58f),
            style = Stroke(width = strokeW)
        )
        // Teardrop / pointer needle inside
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
