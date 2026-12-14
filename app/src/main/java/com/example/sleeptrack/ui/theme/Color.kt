package com.example.sleeptrack.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Mode Color Tokens
val CreamBackground = Color(0xFFFDFBF7)
val CreamSurface = Color(0xFFF6F2EA)
val PeriwinklePrimary = Color(0xFF6C7EE1)
val PeriwinkleContainer = Color(0xFFE3E7FA)
val LavenderAccent = Color(0xFFB8A9E6)
val MintAccent = Color(0xFF8FD9B6)
val PeachAccent = Color(0xFFF7B59C)
val ButterYellowAccent = Color(0xFFFCE181)
val TextPrimaryLight = Color(0xFF23263A)
val TextSecondaryLight = Color(0xFF626780)
val OutlineLight = Color(0xFFE2DDD3)

// Night Mode Color Tokens
val NightBackground = Color(0xFF141625)
val NightSurface = Color(0xFF1E2136)
val PeriwinkleNight = Color(0xFF96A4F7)
val PeriwinkleContainerNight = Color(0xFF282D4F)
val LavenderNight = Color(0xFFC7BAFA)
val MintNight = Color(0xFF74C6A0)
val PeachNight = Color(0xFFE89E84)
val ButterYellowNight = Color(0xFFEBD06D)
val TextPrimaryNight = Color(0xFFF2F4FC)
val TextSecondaryNight = Color(0xFFA4A9C4)
val OutlineNight = Color(0xFF2E324D)

@Immutable
data class MimpyColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val primaryContainer: Color,
    val lavenderAccent: Color,
    val mintAccent: Color,
    val peachAccent: Color,
    val butterYellowAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val innerHighlight: Color,
    val outerShadow: Color,
    val gradientTop: Color,
    val gradientBottom: Color,
    val isLight: Boolean
)

val LightMimpyColors = MimpyColors(
    background = CreamBackground,
    surface = CreamSurface,
    primary = PeriwinklePrimary,
    primaryContainer = PeriwinkleContainer,
    lavenderAccent = LavenderAccent,
    mintAccent = MintAccent,
    peachAccent = PeachAccent,
    butterYellowAccent = ButterYellowAccent,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    outline = OutlineLight,
    innerHighlight = Color(0xCCFFFFFF), // 1.5dp inner top-left highlight (Light mode)
    outerShadow = Color(0x266C7EE1),    // 15% opacity periwinkle drop shadow
    gradientTop = CreamBackground,
    gradientBottom = PeriwinkleContainer,
    isLight = true
)

val DarkMimpyColors = MimpyColors(
    background = NightBackground,
    surface = NightSurface,
    primary = PeriwinkleNight,
    primaryContainer = PeriwinkleContainerNight,
    lavenderAccent = LavenderNight,
    mintAccent = MintNight,
    peachAccent = PeachNight,
    butterYellowAccent = ButterYellowNight,
    textPrimary = TextPrimaryNight,
    textSecondary = TextSecondaryNight,
    outline = OutlineNight,
    innerHighlight = Color(0x26FFFFFF), // 15% white highlight (Night mode)
    outerShadow = Color(0x40000000),    // Darker drop shadow for night mode
    gradientTop = NightBackground,
    gradientBottom = NightSurface,
    isLight = false
)

val LocalMimpyColors = staticCompositionLocalOf { LightMimpyColors }
