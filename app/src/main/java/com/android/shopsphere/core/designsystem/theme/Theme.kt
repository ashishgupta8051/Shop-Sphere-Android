package com.android.shopsphere.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Material 3 color roles filled with the brand palette. Components (Button, Card, TextField...)
// read these roles automatically, so we rarely hard-code a color in a screen.
private val LightColorScheme = lightColorScheme(
    primary = ShopSphereColors.Primary,
    onPrimary = ShopSphereColors.TextWhite,
    primaryContainer = ShopSphereColors.Accent,
    secondary = ShopSphereColors.Secondary,
    onSecondary = ShopSphereColors.Black,
    background = ShopSphereColors.White,
    onBackground = ShopSphereColors.Black,
    surface = ShopSphereColors.White,
    onSurface = ShopSphereColors.Black,
    surfaceVariant = ShopSphereColors.SoftGrey,
    onSurfaceVariant = ShopSphereColors.DarkerGrey,
    outline = ShopSphereColors.BorderPrimary,
    outlineVariant = ShopSphereColors.BorderSecondary,
    error = ShopSphereColors.Error,
)

private val DarkColorScheme = darkColorScheme(
    primary = ShopSphereColors.Primary,
    onPrimary = ShopSphereColors.TextWhite,
    primaryContainer = ShopSphereColors.Accent,
    secondary = ShopSphereColors.Secondary,
    onSecondary = ShopSphereColors.Black,
    background = ShopSphereColors.Black,
    onBackground = ShopSphereColors.White,
    surface = ShopSphereColors.Dark,
    onSurface = ShopSphereColors.White,
    surfaceVariant = ShopSphereColors.DarkerGrey,
    onSurfaceVariant = ShopSphereColors.Grey,
    outline = ShopSphereColors.DarkGrey,
    outlineVariant = ShopSphereColors.DarkerGrey,
    error = ShopSphereColors.Error,
)

// App theme wrapper, the Compose equivalent of Flutter's `theme:` / `darkTheme:` on MaterialApp.
// Dynamic (wallpaper-based) color is intentionally off so the app matches the Flutter design.
@Composable
fun ShopSphereTheme(
    // Follows the system setting by default; previews/tests can force a value.
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = ShopSphereTypography,
        content = content,
    )
}
