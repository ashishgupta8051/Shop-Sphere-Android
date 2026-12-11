package com.android.shopsphere.feature.splash.ui

// Where the app lands after the splash: logged in → shop, onboarding already seen → login,
// otherwise (first launch) → onboarding.
// A plain enum (not a nav route) so the ViewModel stays independent of Navigation Compose.
enum class StartDestination {
    ONBOARDING,
    LOGIN,
    HOME,
}

// Everything the splash UI needs to render, as ONE immutable value (single source of truth).
// A sealed interface forces `when` to handle every state, so the UI cannot forget a case.
sealed interface SplashUiState {
    // Still deciding where to go; show the logo.
    data object Loading : SplashUiState
    // Decision made; the UI should navigate to `destination`.
    data class Ready(val destination: StartDestination) : SplashUiState
}
