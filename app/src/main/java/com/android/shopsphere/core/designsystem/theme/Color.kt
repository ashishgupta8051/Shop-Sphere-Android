package com.android.shopsphere.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// Brand palette ported from the Flutter app's SColors. Raw colors live here; screens should
// prefer MaterialTheme.colorScheme roles and only reach for these for one-off brand accents.
object ShopSphereColors {
    // App basic colors
    val Primary = Color(0xFF4B68FF)
    val Secondary = Color(0xFFFFE24B)
    val Accent = Color(0xFFB0C7FF)

    // Text colors
    val TextPrimary = Color(0xFF4B68FF)
    val TextSecondary = Color(0xFF6C7570)
    val TextWhite = Color(0xFFFFFFFF)

    // Background colors
    val Light = Color(0xFFF6F6F6)
    val Dark = Color(0xFF272727)
    val PrimaryBackground = Color(0xFFF3F5FF)

    // Container colors
    val LightContainer = Color(0xFFFFF6F6)
    val DarkContainer = Color(0x1AFFFFFF)

    // Button colors
    val ButtonPrimary = Color(0xFF4B68FF)
    val ButtonSecondary = Color(0xFF6C757D)
    val ButtonDisabled = Color(0xFFC4C4C4)

    // Border colors
    val BorderPrimary = Color(0xFFD9D9D9)
    val BorderSecondary = Color(0xFFE6E6E6)

    // Error and validation colors
    val Error = Color(0xFFD32F2F)
    val Success = Color(0xFF388E3C)
    val Warning = Color(0xFFF57C00)
    val Info = Color(0xFF1976D2)

    // Neutral shades
    val Black = Color(0xFF232323)
    val DarkerGrey = Color(0xFF4F4F4F)
    val DarkGrey = Color(0xFF939393)
    val Grey = Color(0xFFE0E0E0)
    val SoftGrey = Color(0xFFF4F4F4)
    val LightGrey = Color(0xFFF9F9F9)
    val White = Color(0xFFFFFFFF)
}
