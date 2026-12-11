package com.android.shopsphere.core.designsystem.theme

import androidx.compose.ui.unit.dp

// Shared spacing constants ported from the Flutter app's SSizes, so screens never hard-code
// magic numbers. `dp` = density-independent pixels: the same physical size on every screen.
object ShopSphereDimens {
    // Default padding around screen content.
    val DefaultSpace = 24.dp
    // Gap between related items (e.g. a title and its subtitle).
    val SpaceBtwItems = 16.dp
    // Gap between unrelated sections of a screen.
    val SpaceBtwSections = 32.dp
}
