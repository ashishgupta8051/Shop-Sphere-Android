package com.android.shopsphere.feature.splash.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.android.shopsphere.core.designsystem.theme.ShopSphereTheme
import com.android.shopsphere.feature.splash.ui.StartDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SplashScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsLogo_whileLoading_andDoesNotNavigate() {
        var navigatedTo: StartDestination? = null
        composeRule.setContent {
            ShopSphereTheme {
                SplashScreen(uiState = SplashUiState.Loading, onNavigate = { navigatedTo = it })
            }
        }

        composeRule.onNodeWithTag(SPLASH_LOGO_TEST_TAG).assertIsDisplayed()
        assertNull(navigatedTo)
    }

    @Test
    fun navigates_whenStateBecomesReady() {
        var navigatedTo: StartDestination? = null
        composeRule.setContent {
            ShopSphereTheme {
                SplashScreen(
                    uiState = SplashUiState.Ready(StartDestination.HOME),
                    onNavigate = { navigatedTo = it },
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(StartDestination.HOME, navigatedTo)
    }
}
