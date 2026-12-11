package com.android.shopsphere.feature.splash.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.shopsphere.R
import com.android.shopsphere.core.designsystem.theme.ShopSphereColors
import com.android.shopsphere.core.designsystem.theme.ShopSphereTheme
import org.koin.androidx.compose.koinViewModel

// Tag used by UI tests to find the logo node.
const val SPLASH_LOGO_TEST_TAG = "splash_logo"

// "Route" composable = the stateful entry point. It owns the ViewModel and forwards the
// navigation decision upward. Kept thin so the real UI below stays previewable and testable.
@Composable
fun SplashRoute(
    onNavigate: (StartDestination) -> Unit,
    modifier: Modifier = Modifier,
    // koinViewModel() asks Koin for a SplashViewModel scoped to this navigation destination.
    viewModel: SplashViewModel = koinViewModel(),
) {
    // Collect the StateFlow as Compose State; collection pauses when the app goes to background.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SplashScreen(uiState = uiState, onNavigate = onNavigate, modifier = modifier)
}

// "Screen" composable = stateless UI. It only receives state and emits events, so it can be
// rendered in @Preview and in UI tests without a ViewModel or Koin.
// Matches the Flutter native splash: white + black logo in light mode, #272727 + white logo in dark.
@Composable
fun SplashScreen(
    uiState: SplashUiState,
    onNavigate: (StartDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Pick background and logo variant from the system theme, like Flutter's color/color_dark.
    val darkTheme = isSystemInDarkTheme()
    val background = if (darkTheme) ShopSphereColors.Dark else ShopSphereColors.White
    val logo = if (darkTheme) R.drawable.logo_splash_light else R.drawable.logo_splash_dark

    // rememberUpdatedState keeps the latest lambda without restarting the effect on recomposition.
    val currentOnNavigate by rememberUpdatedState(onNavigate)
    // LaunchedEffect runs a coroutine when `uiState` changes; navigate exactly once when Ready.
    LaunchedEffect(uiState) {
        if (uiState is SplashUiState.Ready) currentOnNavigate(uiState.destination)
    }

    // Animatable = a value that can be animated over time; `remember` keeps it across recompositions.
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.8f) }
    // `Unit` key = run once when the screen first appears. Fade the logo in...
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }
    // ...and grow it slightly at the same time (separate effect so both run in parallel).
    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    // Box stacks children; fillMaxSize + background gives the full-bleed splash color.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background),
        // Centre the logo both horizontally and vertically.
        contentAlignment = Alignment.Center,
    ) {
        Image(
            // painterResource loads a drawable; the PNG lives in drawable-nodpi so it is never scaled.
            painter = painterResource(id = logo),
            // Read by TalkBack for accessibility.
            contentDescription = stringResource(R.string.splash_logo_content_description),
            modifier = Modifier
                .size(220.dp)
                // graphicsLayer reads the animated values at draw time, so animation frames
                // don't trigger recomposition of this composable (cheaper than Modifier.alpha/scale).
                .graphicsLayer {
                    this.alpha = alpha.value
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .testTag(SPLASH_LOGO_TEST_TAG),
        )
    }
}

// Two previews so Android Studio renders both light and dark variants side by side.
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashScreenPreview() {
    ShopSphereTheme {
        SplashScreen(uiState = SplashUiState.Loading, onNavigate = {})
    }
}
