package com.android.shopsphere.feature.splash.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.shopsphere.core.datastore.UserPreferencesDataSource
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Holds screen state across configuration changes (rotation) and runs the splash logic.
// It knows nothing about Compose or navigation; it only publishes a UiState.
class SplashViewModel(
    private val preferences: UserPreferencesDataSource,
    // Injected so tests can shorten the wait instead of sleeping for real.
    private val minimumDisplayMillis: Long = DEFAULT_MINIMUM_DISPLAY_MILLIS,
) : ViewModel() {

    // Private mutable flow: only the ViewModel may change state (unidirectional data flow).
    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    // Public read-only view of the same flow for the UI to collect.
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        // Kick off the work as soon as the ViewModel is created.
        resolveStartDestination()
    }

    private fun resolveStartDestination() {
        // viewModelScope is cancelled automatically when the ViewModel is cleared, so no leaks.
        viewModelScope.launch {
            // `async` starts the lookup immediately, in parallel with the delay below.
            // `first()` takes the current value from the Flow and stops collecting.
            val destination = async {
                // `when` with no subject picks the first branch whose condition is true.
                when {
                    preferences.isLoggedIn.first() -> StartDestination.HOME
                    preferences.isOnboardingCompleted.first() -> StartDestination.LOGIN
                    else -> StartDestination.ONBOARDING
                }
            }
            // Keep the logo on screen for at least this long so it does not just flash.
            delay(minimumDisplayMillis)
            // `await()` returns instantly if the lookup already finished during the delay.
            _uiState.value = SplashUiState.Ready(destination.await())
        }
    }

    private companion object {
        const val DEFAULT_MINIMUM_DISPLAY_MILLIS = 1_500L
    }
}
