package com.shpak.quicktimer.ui.onboarding

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shpak.quicktimer.R
import com.shpak.quicktimer.core.designsystem.component.PrimaryButton
import com.shpak.quicktimer.core.designsystem.theme.QuickTimerTheme
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onPageView: (pageIndex: Int) -> Unit,
    onSkip: (pageIndex: Int) -> Unit,
    onComplete: () -> Unit
) {
    val pages = OnboardingPage.entries
    val pagerState = rememberPagerState(
        pageCount = pages::size
    )
    val scope = rememberCoroutineScope()
    val currentOnPageView by rememberUpdatedState(onPageView)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { pageIndex ->
            currentOnPageView(pageIndex)
        }
    }

    BackHandler(
        enabled = pagerState.currentPage > 0
    ) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        TextButton(
            onClick = {
                val pageIndex = pagerState.currentPage
                onSkip(pageIndex)
            },
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(stringResource(R.string.onboarding_button_skip))
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { index ->
            OnboardingPageContent(
                page = pages[index],
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            )
        }

        PageIndicator(
            pageCount = pages.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 24.dp)
        )

        PrimaryButton(
            onClick = {
                if (pagerState.currentPage == pages.lastIndex) {
                    onComplete()
                } else {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
            label = stringResource(R.string.onboarding_button_continue),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        )
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        OnboardingIllustration(
            page = page,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(28.dp))

        // Fixed line counts keep the illustration the same size on every page
        Text(
            text = stringResource(page.titleId),
            style = MaterialTheme.typography.headlineLarge.copy(lineBreak = LineBreak.Heading),
            color = MaterialTheme.colorScheme.onBackground,
            minLines = 2
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(page.messageId),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = 3
        )
    }
}

private val IndicatorDotSize = 8.dp
private val IndicatorSelectedWidth = 28.dp

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isSelected) IndicatorSelectedWidth else IndicatorDotSize,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "indicatorWidth"
            )
            val color by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "indicatorColor"
            )

            Box(
                modifier = Modifier
                    .height(IndicatorDotSize)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun OnboardingScreenPreview(darkTheme: Boolean = false) =
    QuickTimerTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            OnboardingScreen(
                onPageView = { _ -> },
                onSkip = { _ -> },
                onComplete = {}
            )
        }
    }

@Preview(showBackground = true, widthDp = 400, heightDp = 844)
@Preview(name = "Narrow", showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun OnboardingScreenLightPreview() = OnboardingScreenPreview()

@Preview(
    showBackground = true,
    widthDp = 400,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun OnboardingScreenDarkPreview() = OnboardingScreenPreview(darkTheme = true)