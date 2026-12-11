package com.android.shopsphere.feature.splash.ui

import app.cash.turbine.test
import com.android.shopsphere.testing.FakeUserPreferencesDataSource
import com.android.shopsphere.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    // Routes viewModelScope onto a test dispatcher so `advanceTimeBy` controls the delay.
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private fun viewModel(loggedIn: Boolean, onboardingCompleted: Boolean = false) = SplashViewModel(
        preferences = FakeUserPreferencesDataSource(loggedIn, onboardingCompleted),
        minimumDisplayMillis = MIN_DISPLAY,
    )

    @Test
    fun `starts in Loading and stays there until the minimum display time elapses`() = runTest {
        val viewModel = viewModel(loggedIn = true)

        viewModel.uiState.test {
            assertEquals(SplashUiState.Loading, awaitItem())
            advanceTimeBy(MIN_DISPLAY - 1)
            expectNoEvents()
        }
    }

    @Test
    fun `emits Ready(HOME) for a logged-in user`() = runTest {
        val viewModel = viewModel(loggedIn = true)

        viewModel.uiState.test {
            assertEquals(SplashUiState.Loading, awaitItem())
            advanceTimeBy(MIN_DISPLAY + 1)
            assertEquals(SplashUiState.Ready(StartDestination.HOME), awaitItem())
        }
    }

    @Test
    fun `emits Ready(LOGIN) for a guest who already finished onboarding`() = runTest {
        val viewModel = viewModel(loggedIn = false, onboardingCompleted = true)

        viewModel.uiState.test {
            assertEquals(SplashUiState.Loading, awaitItem())
            advanceTimeBy(MIN_DISPLAY + 1)
            assertEquals(SplashUiState.Ready(StartDestination.LOGIN), awaitItem())
        }
    }

    @Test
    fun `emits Ready(ONBOARDING) for a first-time guest`() = runTest {
        val viewModel = viewModel(loggedIn = false)

        viewModel.uiState.test {
            assertEquals(SplashUiState.Loading, awaitItem())
            advanceTimeBy(MIN_DISPLAY + 1)
            assertEquals(SplashUiState.Ready(StartDestination.ONBOARDING), awaitItem())
        }
    }

    private companion object {
        const val MIN_DISPLAY = 1_000L
    }
}
