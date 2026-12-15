package org.crossplatform.stats.ui.screen

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.crossplatform.stats.ui.components.CachedDataBanner
import org.crossplatform.stats.ui.components.CountryDetailed
import org.crossplatform.stats.ui.components.FullScreenError
import org.crossplatform.stats.ui.components.FullScreenLoading
import org.crossplatform.stats.ui.detail.CountryDetailIntent
import org.crossplatform.stats.ui.detail.CountryDetailedState
import org.jetbrains.compose.resources.stringResource

@Composable
fun CountryDetailScreen(
    state: CountryDetailedState,
    onIntent: (CountryDetailIntent) -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val screenModifier = modifier.background(MaterialTheme.colorScheme.background)

    when (state) {
        CountryDetailedState.Loading -> FullScreenLoading(screenModifier)

        is CountryDetailedState.Error -> FullScreenError(
            message = stringResource(state.messageRes),
            onRetry = { onIntent(CountryDetailIntent.RetryRequested) },
            modifier = screenModifier,
        )

        is CountryDetailedState.Success -> Column(
            modifier = screenModifier
                .verticalScroll(scrollState)
                .padding(vertical = 16.dp),
        ) {
            if (state.isFromCache) {
                CachedDataBanner(
                    onRetry = { onIntent(CountryDetailIntent.RetryRequested) },
                )
                Spacer(Modifier.height(12.dp))
            }
            CountryDetailed(
                country = state.country,
                neighbours = state.neighbours,
                isFavorite = state.isFavorite,
                onToggleFavorite = { onIntent(CountryDetailIntent.ToggleFavorite) },
                modifier = Modifier.fillMaxSize(),
                onCountryClick = { id -> onIntent(CountryDetailIntent.NeighbourClicked(id)) },
            )
        }
    }
}
