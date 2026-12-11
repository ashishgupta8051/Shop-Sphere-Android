package com.android.shopsphere.feature.onboarding.ui

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.android.shopsphere.R
import com.android.shopsphere.core.designsystem.theme.ShopSphereColors
import com.android.shopsphere.core.designsystem.theme.ShopSphereDimens
import com.android.shopsphere.core.designsystem.theme.ShopSphereTheme
import org.koin.androidx.compose.koinViewModel

// Tags used by UI tests to find nodes that have no visible text.
const val ONBOARDING_PAGER_TEST_TAG = "onboarding_pager"
const val ONBOARDING_NEXT_TEST_TAG = "onboarding_next"
const val ONBOARDING_INDICATOR_TEST_TAG = "onboarding_indicator"

// Sizes of the "expanding dots" indicator, matching Flutter's ExpandingDotsEffect
// (dotHeight 6, dotWidth 16, expansionFactor 3 → the active dot is 48 wide).
private val DotHeight = 6.dp
private val DotWidth = 16.dp
private val ActiveDotWidth = 48.dp
private val DotSpacing = 8.dp
private val NextButtonSize = 56.dp

// "Route" composable = the stateful entry point. It owns the ViewModel, collects its state and
// forwards the "onboarding finished" decision upward so the NavHost can navigate.
@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    // koinViewModel() asks Koin for an OnboardingViewModel scoped to this navigation destination.
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    // Collect the StateFlow as Compose State; collection pauses when the app goes to background.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // rememberUpdatedState keeps the latest lambda without restarting the effect on recomposition.
    val currentOnFinished by rememberUpdatedState(onFinished)
    // Navigation is a side effect, so it runs in a LaunchedEffect, once, when the flag turns true.
    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) currentOnFinished()
    }

    OnboardingScreen(
        uiState = uiState,
        // Function reference: every UI event goes straight to the ViewModel's single entry point.
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

// "Screen" composable = stateless UI: state comes in, events go out. That makes it renderable
// in @Preview and in UI tests without a ViewModel or Koin.
// Flutter built this with Stack + Positioned offsets; a Column (skip row, pager, bottom row)
// gives the same look in Compose without hard-coded positions, and nothing can overlap.
@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    onEvent: (OnboardingUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // PagerState holds the scroll position; the lambda tells it how many pages exist.
    val pagerState = rememberPagerState(initialPage = uiState.currentPage) { uiState.pages.size }
    val currentOnEvent by rememberUpdatedState(onEvent)

    // State → pager: when the ViewModel changes the page (Next button), scroll there smoothly.
    // The check avoids a pointless scroll when the change came from the user's own swipe.
    LaunchedEffect(uiState.currentPage) {
        if (pagerState.currentPage != uiState.currentPage) {
            pagerState.animateScrollToPage(uiState.currentPage)
        }
    }
    // Pager → state: snapshotFlow turns Compose state into a Flow, so we can report each page
    // the pager comes to rest on. `settledPage` only changes once scrolling has stopped.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            currentOnEvent(OnboardingUiEvent.PageChanged(page))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            // The app draws edge to edge; this keeps content clear of the status/navigation bars.
            .safeDrawingPadding(),
    ) {
        // Skip button, pushed to the end (right in left-to-right languages).
        TextButton(
            onClick = { onEvent(OnboardingUiEvent.SkipClicked) },
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = ShopSphereDimens.SpaceBtwItems),
        ) {
            Text(text = stringResource(R.string.onboarding_skip))
        }

        // Horizontally swipeable pages, the Compose equivalent of Flutter's PageView.
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                // weight(1f) = take all the height left over by the skip row and the bottom row.
                .weight(1f)
                .testTag(ONBOARDING_PAGER_TEST_TAG),
            // A stable key per page lets Compose keep each page's state while scrolling.
            key = { index -> uiState.pages[index].title },
        ) { index ->
            OnboardingPageContent(page = uiState.pages[index])
        }

        // Bottom row: dots on the start side, round "next" button on the end side.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ShopSphereDimens.DefaultSpace),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OnboardingPageIndicator(
                pageCount = uiState.pages.size,
                currentPage = uiState.currentPage,
            )
            OnboardingNextButton(
                isLastPage = uiState.isLastPage,
                onClick = { onEvent(OnboardingUiEvent.NextClicked) },
            )
        }
    }
}

// One slide: animated illustration, then a centred title and subtitle.
@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = ShopSphereDimens.DefaultSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Coil's AsyncImage loads off the main thread and, with coil-gif, plays the animation
        // (plain Image/painterResource would only show a GIF's first frame, or fail).
        AsyncImage(
            model = page.image,
            // Decorative: the title below already says what the slide is about, so TalkBack skips it.
            contentDescription = null,
            modifier = Modifier
                // 80% of the width, like the Flutter page...
                .fillMaxWidth(0.8f)
                // ...and whatever height the texts below leave free, so it fits any screen size.
                .weight(1f),
            // Fit = scale the whole image inside the box without cropping.
            contentScale = ContentScale.Fit,
        )
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(ShopSphereDimens.SpaceBtwItems))
        Text(
            text = stringResource(page.subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(ShopSphereDimens.SpaceBtwSections))
    }
}

// "Expanding dots" indicator: the dot of the current page stretches into a pill.
@Composable
private fun OnboardingPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    // Announced by TalkBack as one node ("Page 1 of 3") instead of three meaningless dots.
    val description = stringResource(R.string.onboarding_page_indicator, currentPage + 1, pageCount)
    Row(
        modifier = modifier
            .testTag(ONBOARDING_INDICATOR_TEST_TAG)
            .semantics { contentDescription = description },
        // spacedBy puts the same gap between every pair of children.
        horizontalArrangement = Arrangement.spacedBy(DotSpacing),
    ) {
        // repeat() is fine here: the count is tiny and fixed, so no lazy list is needed.
        repeat(pageCount) { index ->
            val isActive = index == currentPage
            // animate*AsState smoothly animates towards the new target whenever it changes.
            val width by animateDpAsState(
                targetValue = if (isActive) ActiveDotWidth else DotWidth,
                label = "dotWidth",
            )
            val color by animateColorAsState(
                // onBackground is near-black in light theme and white in dark theme, as in Flutter.
                targetValue = if (isActive) MaterialTheme.colorScheme.onBackground else ShopSphereColors.Grey,
                label = "dotColor",
            )
            Box(
                modifier = Modifier
                    .height(DotHeight)
                    .width(width)
                    // Modifier order matters: clip first so the background is drawn rounded.
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

// Round arrow button: advances a slide, or finishes onboarding on the last one.
@Composable
private fun OnboardingNextButton(
    isLastPage: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Same colors as Flutter: black button in light mode, brand blue in dark mode.
    val containerColor = if (isSystemInDarkTheme()) ShopSphereColors.Primary else ShopSphereColors.Black
    FilledIconButton(
        onClick = onClick,
        modifier = modifier
            .size(NextButtonSize)
            .testTag(ONBOARDING_NEXT_TEST_TAG),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = containerColor,
            contentColor = ShopSphereColors.White,
        ),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            // The icon has no text, so TalkBack needs a label; it changes on the last slide.
            contentDescription = stringResource(
                if (isLastPage) R.string.onboarding_get_started else R.string.onboarding_next,
            ),
        )
    }
}

// Two previews so Android Studio renders both light and dark variants side by side.
// (The GIF is loaded at runtime by Coil, so the illustration area stays empty in previews.)
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OnboardingScreenPreview() {
    ShopSphereTheme {
        Surface {
            OnboardingScreen(uiState = OnboardingUiState(), onEvent = {})
        }
    }
}
