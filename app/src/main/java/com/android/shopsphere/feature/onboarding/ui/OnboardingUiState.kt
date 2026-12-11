package com.android.shopsphere.feature.onboarding.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.android.shopsphere.R

// One slide of the onboarding pager. It stores resource IDs (plain Ints), not loaded strings or
// images, so the ViewModel never needs a Context. @DrawableRes/@StringRes let lint catch mix-ups.
data class OnboardingPage(
    @DrawableRes val image: Int,
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
)

// The three slides, in the same order as the Flutter app: delivery, searching, shopping.
val DefaultOnboardingPages: List<OnboardingPage> = listOf(
    OnboardingPage(
        image = R.drawable.onboarding_delivery,
        title = R.string.onboarding_title_1,
        subtitle = R.string.onboarding_subtitle_1,
    ),
    OnboardingPage(
        image = R.drawable.onboarding_searching,
        title = R.string.onboarding_title_2,
        subtitle = R.string.onboarding_subtitle_2,
    ),
    OnboardingPage(
        image = R.drawable.onboarding_shopping,
        title = R.string.onboarding_title_3,
        subtitle = R.string.onboarding_subtitle_3,
    ),
)

// Everything the onboarding UI needs to render, as ONE immutable value (single source of truth).
// A data class gives us `copy()`, which is how the ViewModel produces each new state.
data class OnboardingUiState(
    val pages: List<OnboardingPage> = DefaultOnboardingPages,
    // Index of the slide currently shown (0-based).
    val currentPage: Int = 0,
    // Becomes true once the user skips or finishes; the Route reacts by navigating away.
    val isCompleted: Boolean = false,
) {
    // Derived from the fields above instead of stored, so it can never get out of sync.
    val isLastPage: Boolean get() = currentPage == pages.lastIndex
}

// Every action the user can take on this screen. The UI sends these UP to the ViewModel
// (unidirectional data flow) instead of changing state itself.
sealed interface OnboardingUiEvent {
    // The pager settled on a new slide after a swipe or an animated scroll.
    data class PageChanged(val page: Int) : OnboardingUiEvent
    // The round arrow button was tapped.
    data object NextClicked : OnboardingUiEvent
    // The "Skip" text button was tapped.
    data object SkipClicked : OnboardingUiEvent
}
