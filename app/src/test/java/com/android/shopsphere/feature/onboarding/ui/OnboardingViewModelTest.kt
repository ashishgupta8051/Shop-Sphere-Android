package com.android.shopsphere.feature.onboarding.ui

import com.android.shopsphere.testing.FakeUserPreferencesDataSource
import com.android.shopsphere.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    // Unconfined test dispatcher (the rule's default): coroutines launched in viewModelScope
    // run immediately, so state can be asserted right after sending an event.
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // In-memory fake instead of DataStore, so the test runs on the JVM and can read what was saved.
    // JUnit creates a new test class instance per test, so each test starts with a fresh ViewModel.
    private val preferences = FakeUserPreferencesDataSource()
    private val viewModel = OnboardingViewModel(preferences)

    @Test
    fun `starts on the first of three pages and is not completed`() {
        // `.value` reads the StateFlow's current state; no collecting needed for a snapshot check.
        val state = viewModel.uiState.value

        assertEquals(3, state.pages.size)
        assertEquals(0, state.currentPage)
        assertFalse(state.isLastPage)
        assertFalse(state.isCompleted)
    }

    @Test
    fun `NextClicked advances one page at a time`() {
        // First tap: page 0 → 1.
        viewModel.onEvent(OnboardingUiEvent.NextClicked)
        assertEquals(1, viewModel.uiState.value.currentPage)

        // Second tap: page 1 → 2, the last page, but onboarding is not finished yet.
        viewModel.onEvent(OnboardingUiEvent.NextClicked)
        assertEquals(2, viewModel.uiState.value.currentPage)
        assertTrue(viewModel.uiState.value.isLastPage)
        assertFalse(viewModel.uiState.value.isCompleted)
    }

    @Test
    // runTest provides a coroutine scope, needed here to call the suspending `first()` below.
    fun `NextClicked on the last page completes onboarding and persists it`() = runTest {
        // Arrange: jump straight to the last page, as if the user had swiped there.
        viewModel.onEvent(OnboardingUiEvent.PageChanged(2))

        // Act: tap the arrow on the last page.
        viewModel.onEvent(OnboardingUiEvent.NextClicked)

        // Assert: the UI is told to leave, and the flag reached the (fake) preferences.
        assertTrue(viewModel.uiState.value.isCompleted)
        assertTrue(preferences.isOnboardingCompleted.first())
    }

    @Test
    fun `SkipClicked completes onboarding from any page and persists it`() = runTest {
        viewModel.onEvent(OnboardingUiEvent.SkipClicked)

        // Skipping finishes onboarding without moving the pager.
        assertTrue(viewModel.uiState.value.isCompleted)
        assertEquals(0, viewModel.uiState.value.currentPage)
        assertTrue(preferences.isOnboardingCompleted.first())
    }

    @Test
    fun `PageChanged follows the pager when the user swipes`() {
        viewModel.onEvent(OnboardingUiEvent.PageChanged(1))

        assertEquals(1, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `PageChanged clamps an out-of-range index`() {
        // Too large → clamped to the last page.
        viewModel.onEvent(OnboardingUiEvent.PageChanged(99))
        assertEquals(2, viewModel.uiState.value.currentPage)

        // Negative → clamped to the first page.
        viewModel.onEvent(OnboardingUiEvent.PageChanged(-1))
        assertEquals(0, viewModel.uiState.value.currentPage)
    }
}
