package com.ashutosh.tictactoe2

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private val GitHubIcon: ImageVector by lazy {
    val pathData = "M12 0.297c-6.63 0-12 5.373-12 12 0 5.303 3.438 9.8 8.205 11.385" +
        ".6.113.82-.258.82-.577 0-.285-.01-1.04-.015-2.04-3.338.724-4.042-1.61-4.042-1.61" +
        "C4.422 18.07 3.633 17.7 3.633 17.7c-1.087-.744.084-.729.084-.729" +
        " 1.205.084 1.838 1.236 1.838 1.236 1.07 1.835 2.809 1.305 3.495.998" +
        ".108-.776.417-1.305.76-1.605-2.665-.3-5.466-1.332-5.466-5.93" +
        " 0-1.31.465-2.38 1.235-3.22-.135-.303-.54-1.523.105-3.176 0 0 1.005-.322 3.3 1.23" +
        ".96-.267 1.98-.399 3-.405 1.02.006 2.04.138 3 .405 2.28-1.552 3.285-1.23 3.285-1.23" +
        ".645 1.653.24 2.873.12 3.176.765.84 1.23 1.91 1.23 3.22 0 4.61-2.805 5.625-5.475 5.92" +
        ".42.36.81 1.096.81 2.22 0 1.606-.015 2.896-.015 3.286 0 .315.21.69.825.57" +
        "C20.565 22.092 24 17.592 24 12.297c0-6.627-5.373-12-12-12"

    ImageVector.Builder(
        name = "GitHub",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        fill = androidx.compose.ui.graphics.SolidColor(Color.White)
    ).build()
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
    onTutorialClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    showTutorialSpotlight: Boolean = false,
    onSkipTutorialOnboarding: () -> Unit = {}
) {
    var tutorialButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var scrimOrigin by remember { mutableStateOf(Offset.Zero) }
    var tooltipSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
    ) {
        HomeContent(
            showHeaderLogo = true,
            interactive = true,
            onPassAndPlayClick = onPassAndPlayClick,
            onTutorialClick = onTutorialClick,
            onInfoClick = onInfoClick,
            tutorialSpotlight = showTutorialSpotlight,
            onTutorialButtonBoundsChanged = { tutorialButtonBounds = it }
        )

        if (showTutorialSpotlight) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .onGloballyPositioned { scrimOrigin = it.boundsInRoot().topLeft }
            ) {
                drawRect(Color.Black.copy(alpha = 0.65f))
                tutorialButtonBounds?.let { target ->
                    val inset = 4.dp.toPx()
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(
                            target.left - scrimOrigin.x - inset,
                            target.top - scrimOrigin.y - inset
                        ),
                        size = Size(
                            target.width + inset * 2f,
                            target.height + inset * 2f
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
                        blendMode = BlendMode.Clear
                    )
                }
            }

            tutorialButtonBounds?.let { target ->
                val maxTooltipWidth = minOf(280.dp, (maxWidth - 16.dp).coerceAtLeast(1.dp))
                val screenWidthPx = with(density) { maxWidth.toPx() }
                Column(
                    modifier = Modifier
                        .offset {
                            val marginPx = with(density) { 8.dp.toPx() }
                            val widthPx = tooltipSize.width.toFloat()
                            val heightPx = tooltipSize.height.toFloat()
                            IntOffset(
                                x = (target.center.x - widthPx / 2f).coerceIn(
                                    marginPx,
                                    (screenWidthPx - widthPx - marginPx)
                                        .coerceAtLeast(marginPx)
                                ).roundToInt(),
                                y = (target.top - heightPx - with(density) { 8.dp.toPx() })
                                    .coerceAtLeast(marginPx)
                                    .roundToInt()
                            )
                        }
                        .widthIn(max = maxTooltipWidth)
                        .onSizeChanged { tooltipSize = it }
                        .clip(RoundedCornerShape(14.dp))
                        .background(DialogSurface)
                        .border(1.5.dp, TutorialRed, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tutorial, Highly Recommended!",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = onSkipTutorialOnboarding,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp)
                    .heightIn(min = 52.dp)
                    .widthIn(min = 140.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
            ) {
                Text(
                    "Skip",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    showHeaderLogo: Boolean,
    interactive: Boolean,
    onPassAndPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTutorialClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    tutorialSpotlight: Boolean = false,
    onTutorialButtonBoundsChanged: (Rect) -> Unit = {}
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val buttonGroup: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 24.dp,
                        end = 24.dp,
                        top = 14.dp,
                        bottom = 14.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val cardShape = RoundedCornerShape(14.dp)

                Button(
                    onClick = onTutorialClick,
                    enabled = interactive,
                    modifier = Modifier
                        .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                        .fillMaxWidth()
                        .heightIn(min = 62.dp)
                        .then(
                            if (tutorialSpotlight) {
                                Modifier
                                    .border(2.dp, TutorialRed, RoundedCornerShape(12.dp))
                                    .onGloballyPositioned {
                                        onTutorialButtonBoundsChanged(it.boundsInRoot())
                                    }
                            } else {
                                Modifier
                            }
                        ),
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
                        fontSize = 21.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onPassAndPlayClick,
                    enabled = interactive && !tutorialSpotlight,
                    modifier = Modifier
                        .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                        .fillMaxWidth()
                        .heightIn(min = 62.dp),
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
                        fontSize = 21.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier
                        .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 72.dp)
                            .clip(cardShape)
                            .background(GlassColor)
                            .border(1.dp, GlassBorderColor, cardShape)
                            .clickable(
                                enabled = interactive && !tutorialSpotlight,
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://github.com/AshutoshRaj10/Tic-Tac-Toe-2.0")
                                    }.onFailure {
                                        Toast.makeText(context, "No browser is available.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = GitHubIcon,
                            contentDescription = "GitHub",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 72.dp)
                            .clip(cardShape)
                            .background(GlassColor)
                            .border(1.dp, GlassBorderColor, cardShape)
                            .clickable(
                                enabled = interactive && !tutorialSpotlight,
                                onClick = onInfoClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Info",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

            }
        }

        val header: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            ) {
                header()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                buttonGroup()
            }
        }
    }
}

@Composable
internal fun InfoScreen(onBackToHome: () -> Unit) {
    var termsExpanded by remember { mutableStateOf(false) }
    var privacyExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val supportEmail = "aashutoshraj2004@gmail.com"
    val openSupportEmail = {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:$supportEmail".toUri()
            putExtra(Intent.EXTRA_SUBJECT, "Tic Tac Toe 2.0 Support")
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No email app is available.", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = MAX_CONTENT_WIDTH_DP.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GameTopBar(
                isLive = true,
                timeControlLabel = "Info",
                onExitToMenu = onBackToHome
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoExpandableSection(
                    title = "Terms & Conditions",
                    expanded = termsExpanded,
                    onToggle = { termsExpanded = !termsExpanded }
                ) {
                    Text(
                        text = "By using Tic Tac Toe 2.0, you agree to the following terms:",
                        color = MutedText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    InfoBullet("Free to play offline for personal entertainment.")
                    InfoBullet("Design, code, and branding belong to Ashutosh Raj.")
                    InfoBullet("Provided \"as is\" without warranties of any kind.")
                    InfoBullet("Features or terms may be updated in future releases.")
                }

                InfoExpandableSection(
                    title = "Privacy Policy",
                    expanded = privacyExpanded,
                    onToggle = { privacyExpanded = !privacyExpanded }
                ) {
                    Text(
                        text = "Tic Tac Toe 2.0 runs 100% offline with zero personal data collection, analytics, ads, or accounts.",
                        color = MutedText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    InfoBullet("Local storage: Saves only a single SharedPreferences flag to remember if the first-time tutorial prompt was seen or skipped.")
                    InfoBullet("Removal: Clearing app storage or uninstalling deletes this flag immediately.")
                    InfoBullet("No tracking: No third-party trackers, SDKs, or external servers are used.")
                    InfoBullet("Children's privacy: No data is collected from users of any age, including children under 13.")
                    InfoBullet(
                        text = "Contact: For privacy questions or support, email $supportEmail.",
                        modifier = Modifier.clickable { openSupportEmail() }
                    )

                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Created by Ashutosh Raj",
                    color = MutedText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Support: $supportEmail",
                    color = MutedText,
                    fontSize = 13.sp,
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clickable { openSupportEmail() }
                )
            }

        }
    }
}

@Composable
private fun InfoBullet(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = text,
            color = MutedText,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InfoExpandableSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(14.dp)
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(cardShape)
                .background(GlassColor)
                .border(1.dp, GlassBorderColor, cardShape)
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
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
                    .border(1.dp, GlassBorderColor, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content
            )
        }
    }
}

