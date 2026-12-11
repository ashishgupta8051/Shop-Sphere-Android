package com.android.shopsphere.feature.onboarding.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.android.shopsphere.R
import com.android.shopsphere.core.designsystem.theme.ShopSphereTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {

    // createAndroidComposeRule gives access to the Activity, so tests can read string resources.
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    // Reads the real string resource, so tests keep passing if the wording changes.
    private fun string(id: Int, vararg args: Any) = composeRule.activity.getString(id, *args)

    // Hosts the stateless screen with a tiny state holder standing in for the ViewModel,
    // and records every event the screen emits.
    private fun setScreen(initial: OnboardingUiState = OnboardingUiState()): MutableList<OnboardingUiEvent> {
        val events = mutableListOf<OnboardingUiEvent>()
        // Created outside setContent so the value survives recomposition (no `remember` needed).
        var uiState by mutableStateOf(initial)
        composeRule.setContent {
            ShopSphereTheme {
                OnboardingScreen(
                    uiState = uiState,
                    onEvent = { event ->
                        events += event
                        // Mirror what the ViewModel does, so the pager and dots can react.
                        uiState = when (event) {
                            is OnboardingUiEvent.PageChanged -> uiState.copy(currentPage = event.page)
                            OnboardingUiEvent.NextClicked ->
                                if (uiState.isLastPage) uiState else uiState.copy(currentPage = uiState.currentPage + 1)
                            OnboardingUiEvent.SkipClicked -> uiState
                        }
                    },
                )
            }
        }
        return events
    }

    @Test
    fun showsFirstPage_withSkipAndIndicator() {
        setScreen()

        // onNodeWithText finds a composable by its visible text in the semantics tree.
        composeRule.onNodeWithText(string(R.string.onboarding_title_1)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.onboarding_subtitle_1)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.onboarding_skip)).assertIsDisplayed()
        // The dots have no text, so they are found by test tag and checked via their TalkBack label.
        composeRule.onNodeWithTag(ONBOARDING_INDICATOR_TEST_TAG)
            .assertContentDescriptionEquals(string(R.string.onboarding_page_indicator, 1, 3))
    }

    @Test
    fun nextButton_scrollsToSecondPage() {
        val events = setScreen()

        composeRule.onNodeWithTag(ONBOARDING_NEXT_TEST_TAG).performClick()

        // Assertions wait for the UI to be idle, so the scroll animation has finished by now.
        composeRule.onNodeWithText(string(R.string.onboarding_title_2)).assertIsDisplayed()
        composeRule.onNodeWithTag(ONBOARDING_INDICATOR_TEST_TAG)
            .assertContentDescriptionEquals(string(R.string.onboarding_page_indicator, 2, 3))
        assertTrue(OnboardingUiEvent.NextClicked in events)
    }

    @Test
    fun swipe_reportsPageChanged() {
        val events = setScreen()

        // Swiping left drags the next page in from the right.
        composeRule.onNodeWithTag(ONBOARDING_PAGER_TEST_TAG).performTouchInput { swipeLeft() }
        // Let the pager finish snapping before checking the result.
        composeRule.waitForIdle()

        composeRule.onNodeWithText(string(R.string.onboarding_title_2)).assertIsDisplayed()
        // The screen must report the swipe upward so the ViewModel's page stays in sync.
        assertEquals(OnboardingUiEvent.PageChanged(1), events.last())
    }

    @Test
    fun skip_emitsSkipClicked() {
        val events = setScreen()

        composeRule.onNodeWithText(string(R.string.onboarding_skip)).performClick()

        // The screen only reports the tap; deciding what Skip means is the ViewModel's job.
        assertTrue(OnboardingUiEvent.SkipClicked in events)
    }

    @Test
    fun lastPage_nextButtonEmitsNextClicked() {
        // Start directly on the last page by passing a custom initial state.
        val events = setScreen(OnboardingUiState(currentPage = 2))

        composeRule.onNodeWithText(string(R.string.onboarding_title_3)).assertIsDisplayed()
        composeRule.onNodeWithTag(ONBOARDING_NEXT_TEST_TAG).performClick()

        assertTrue(OnboardingUiEvent.NextClicked in events)
    }
}
