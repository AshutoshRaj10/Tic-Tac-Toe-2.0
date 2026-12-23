package com.ashutosh.tictactoe2

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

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
