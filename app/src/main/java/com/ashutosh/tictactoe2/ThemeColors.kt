package com.ashutosh.tictactoe2

import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Chess.com-inspired dark palette + high-contrast X/O colors
internal val SplashBaseColor = Color(0xFF0B1214) // Matches themes.xml windowBackground & BgGradient top
internal val CardDark = Color(0xFF262421)
internal val CardElevated = Color(0xFF3D3B37)
internal val DialogSurface = Color(0xFF252320)
internal val SecondaryButtonBg = Color(0xFF45423E)
internal val GreenAccent = Color(0xFF3A7CA5)
internal val XColor = Color(0xFF4FC3F7)
internal val OColor = Color(0xFFFF8A65)
internal val TutorialRed = Color(0xFFE53935)
// High-contrast variants when rendered on solid white badges/chips
internal val XOnLightColor = Color(0xFF0277BD)
internal val OOnLightColor = Color(0xFFD84315)
internal val LowTimeBg = Color(0xFF8E2424)
internal val LowTimeBorder = Color(0xFFFF8A80)
internal val MutedText = Color(0xFFC2BFB9)
internal val NeutralDrawColor = Color(0xFFB5B2AC)
internal val BgGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0B1214), // Very dark slate-black top
        Color(0xFF132226), // Deep charcoal-teal upper mid
        Color(0xFF213A40), // Muted dark teal lower mid
        Color(0xFF2D4F56)  // Rich deep teal-blue bottom
    )
)
internal val GlassColor = Color.White.copy(alpha = 0.07f)
internal val GlassBorderColor = Color.White.copy(alpha = 0.16f)

internal const val MAX_CONTENT_WIDTH_DP = 560
