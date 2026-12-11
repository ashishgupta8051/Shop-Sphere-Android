package com.android.shopsphere.core.navigation

import kotlinx.serialization.Serializable

// Type-safe Navigation Compose routes. Each screen is a @Serializable object (no arguments)
// or data class (with arguments), replacing error-prone string routes like "product/{id}".

@Serializable
data object SplashRoute

@Serializable
data object OnboardingRoute

@Serializable
data object LoginRoute

@Serializable
data object HomeRoute
