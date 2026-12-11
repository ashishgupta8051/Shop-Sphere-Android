package com.android.shopsphere.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.shopsphere.core.datastore.UserPreferencesDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Owns the onboarding state and logic: which slide is showing, and what Next/Skip do.
// It knows nothing about Compose, the pager or navigation; it only publishes a UiState.
class OnboardingViewModel(
    private val preferences: UserPreferencesDataSource,
) : ViewModel() {

    // Private mutable flow: only the ViewModel may change state (unidirectional data flow).
    private val _uiState = MutableStateFlow(OnboardingUiState())
    // Public read-only view of the same flow for the UI to collect.
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // Single entry point for UI events; `when` on a sealed interface must cover every case.
    fun onEvent(event: OnboardingUiEvent) {
        when (event) {
            is OnboardingUiEvent.PageChanged -> showPage(event.page)
            OnboardingUiEvent.NextClicked -> onNext()
            OnboardingUiEvent.SkipClicked -> completeOnboarding()
        }
    }

    private fun showPage(page: Int) {
        // `update` applies the change atomically; `copy` creates a new immutable state.
        // coerceIn guards against an out-of-range index ever reaching the pager.
        _uiState.update { it.copy(currentPage = page.coerceIn(0, it.pages.lastIndex)) }
    }

    private fun onNext() {
        // On the last slide "next" means "done"; otherwise advance by one slide.
        val state = _uiState.value
        if (state.isLastPage) completeOnboarding() else showPage(state.currentPage + 1)
    }

    private fun completeOnboarding() {
        // viewModelScope is cancelled automatically when the ViewModel is cleared, so no leaks.
        viewModelScope.launch {
            // Persist first, so the splash skips onboarding on the next launch...
            preferences.setOnboardingCompleted(true)
            // ...then tell the UI it can navigate away.
            _uiState.update { it.copy(isCompleted = true) }
        }
    }
}
