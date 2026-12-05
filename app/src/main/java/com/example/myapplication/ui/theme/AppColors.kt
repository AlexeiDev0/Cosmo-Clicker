package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Color

/** Semantic palette for the shared stylized-cosmic visual language. */
object AppColors {
    val Primary = Color(0xFF75D6C1)
    val Secondary = Color(0xFF8CBFCE)
    val Danger = Color(0xFFE68C91)
    val Warning = Color(0xFFE6BD77)

    val SpaceBlack = Color(0xFF030817)
    val BackgroundStart = Color(0xFF0B1522)
    val BackgroundMid = Color(0xFF142436)
    val BackgroundEnd = Color(0xFF0A1421)

    val CardBackground = Color(0xFF142333)
    val Surface = Color(0xFF1B3041)
    val SurfaceRaised = Color(0xFF263C4D)
    val Outline = Color(0xFF496172)
    val OutlineActive = Primary
    val TextPrimary = Color(0xFFF0F2EF)
    val TextMuted = Color(0xFFB2C2C7)
    val TextDisabled = Color(0xFF81939C)
    val CargoColor = Color(0xFFE0AE70)

    val RarityCommon = Color(0xFFB8C5D1)
    val RarityRare = Color(0xFF55D9E8)
    val RarityLegendary = Color(0xFFB49CFF)
    val RarityLegendaryWarm = Warning

    val Locked = Color(0xFF596779)
    val Disabled = Color(0xFF778394)
    val Completed = Color(0xFF69CFAE)
    val Reward = Warning

    val EventSolar = Color(0xFFFF9A52)
    val EventAnomaly = RarityLegendary
    val EventSignal = Secondary
    val EventHostile = Danger

    val WhiteAlpha20 = Color.White.copy(alpha = 0.2f)
    val WhiteAlpha10 = Color.White.copy(alpha = 0.1f)
    val WhiteAlpha05 = Color.White.copy(alpha = 0.05f)
}
