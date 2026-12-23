package com.ashutosh.tictactoe2

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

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
