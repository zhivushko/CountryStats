package org.crossplatform.stats.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.crossplatform.stats.resources.Res
import org.crossplatform.stats.resources.no_results
import org.crossplatform.stats.resources.search
import org.crossplatform.stats.ui.components.CachedDataBanner
import org.crossplatform.stats.ui.components.CountryCard
import org.crossplatform.stats.ui.components.FullScreenError
import org.crossplatform.stats.ui.components.FullScreenLoading
import org.crossplatform.stats.ui.components.LoadingMoreError
import org.crossplatform.stats.ui.list.CountryListState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CountryListScreen(
    state: CountryListState,
    onQueryChange: (String) -> Unit,
    onCountryClick: (String) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val screenModifier = modifier.background(MaterialTheme.colorScheme.background)

    when (state) {
        CountryListState.Loading -> FullScreenLoading(screenModifier)

        is CountryListState.Error -> FullScreenError(
            message = stringResource(state.messageRes),
            onRetry = onRetry,
            modifier = screenModifier,
        )

        is CountryListState.Success -> {
            CountryListContent(
                state = state,
                onQueryChange = onQueryChange,
                onCountryClick = onCountryClick,
                onLoadMore = onLoadMore,
                onRetry = onRetry,
                listState = listState,
                modifier = screenModifier,
            )
        }
    }
}

@Composable
private fun CountryListContent(
    state: CountryListState.Success,
    onQueryChange: (String) -> Unit,
    onCountryClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(top = 16.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = {
                Icon(
                    painter = painterResource(Res.drawable.search),
                    contentDescription = null,
                )
            },
            placeholder = { Text(text = stringResource(Res.string.search)) },
            singleLine = true,
        )

        if (state.isFromCache) {
            Spacer(Modifier.height(8.dp))
            CachedDataBanner(onRetry = onRetry)
        }

        if (state.isSearching && state.items.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
            Spacer(Modifier.height(6.dp))
        } else {
            Spacer(Modifier.height(12.dp))
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (state.items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isSearching) {
                        CircularProgressIndicator()
                    } else if (state.loadMoreFailed) {
                        LoadingMoreError(onRetry = onRetry)
                    } else {
                        Text(
                            text = stringResource(Res.string.no_results),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            } else {
                val lastVisibleIndex by remember {
                    derivedStateOf { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
                }

                LaunchedEffect(lastVisibleIndex, state.items.size) {
                    if (lastVisibleIndex >= state.items.size - 3) {
                        onLoadMore()
                    }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { country ->
                        CountryCard(
                            country = country,
                            onClick = { onCountryClick(country.id) },
                        )
                    }

                    if (state.loadMoreFailed) {
                        item {
                            LoadingMoreError(onRetry = onRetry)
                        }
                    }
                }

                if (state.isLoadingMore) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp),
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp),
                            strokeWidth = 2.5.dp,
                        )
                    }
                }
            }
        }
    }
}
