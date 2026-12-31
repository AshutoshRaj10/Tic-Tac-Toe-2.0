package com.aajmove.tictactoe2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
internal fun ConfirmActionDialog(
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
                .verticalScroll(rememberScrollState())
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

@Composable
fun GameOverDialog(
    title: String,
    titleColor: Color,
    playerXName: String,
    playerOName: String,
    xBoxes: Int,
    oBoxes: Int,
    onReplay: () -> Unit,
    onDismiss: () -> Unit,
    buttonText: String = "Replay"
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
                        .verticalScroll(rememberScrollState())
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
                            text = buttonText,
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

/**
 * Shared 3x3 grid of [BigBox]es used by both the live match screen and tutorial lessons.
 */
@Composable
internal fun UltimateBoardGrid(
    gameState: GameState,
    isBigBoxPlayable: (Int) -> Boolean,
    onCellClick: (bigIndex: Int, smallIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    highlightLines: (Int) -> Boolean = { false },
    boxContentAlpha: ((Int, SmallBoard) -> Float)? = null,
    allowedCell: Pair<Int, Int>? = null,
    overlay: (@Composable BoxScope.() -> Unit)? = null
) {
    Box(
        modifier = modifier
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
                        val smallBoard = gameState.boards[bigIndex]
                        val targetAlpha = boxContentAlpha?.invoke(bigIndex, smallBoard) ?: when {
                            smallBoard.status == BoardStatus.DRAW -> 0.35f
                            smallBoard.status.isFinished() -> 0.25f
                            gameState.isBoardPlayable(bigIndex) -> 1f
                            else -> 0.32f
                        }
                        val contentAlpha by animateFloatAsState(
                            targetValue = targetAlpha,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "boxAlpha"
                        )
                        BigBox(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            bigIndex = bigIndex,
                            smallBoard = smallBoard,
                            isPlayable = isBigBoxPlayable(bigIndex),
                            highlightLines = highlightLines(bigIndex),
                            contentAlpha = contentAlpha,
                            lastMove = gameState.lastMove,
                            onCellClick = { smallIndex -> onCellClick(bigIndex, smallIndex) },
                            allowedCell = allowedCell
                        )
                    }
                }
            }
        }
        overlay?.invoke(this)
    }
}

/**
 * Shared responsive portrait/landscape scaffold for the game and tutorial lesson screens.
 */
@Composable
internal fun MatchScreenScaffold(
    topBar: @Composable () -> Unit,
    playerOBar: @Composable () -> Unit,
    playerXBar: @Composable () -> Unit,
    bottomActionBar: @Composable () -> Unit,
    boardContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    middleBanner: (@Composable () -> Unit)? = null,
    boardModifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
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
                    boardModifier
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
                    topBar()
                    playerOBar()
                    middleBanner?.invoke()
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
                topBar()
                playerOBar()
                middleBanner?.invoke()
                boardContent(
                    boardModifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                playerXBar()
                bottomActionBar()
            }
        }
    }
}

