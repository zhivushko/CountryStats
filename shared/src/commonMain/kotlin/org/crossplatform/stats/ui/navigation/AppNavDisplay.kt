package org.crossplatform.stats.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.crossplatform.stats.data.FavoritesStore
import org.crossplatform.stats.domain.GetCountryInteractor
import org.crossplatform.stats.export.exportFavorites
import org.crossplatform.stats.resources.Res
import org.crossplatform.stats.resources.select_country_hint
import org.crossplatform.stats.ui.AppScaffold
import org.crossplatform.stats.ui.detail.CountryDetailedViewModel
import org.crossplatform.stats.ui.list.CountryListIntent
import org.crossplatform.stats.ui.list.CountryListViewModel
import org.crossplatform.stats.ui.model.toCardsUI
import org.crossplatform.stats.ui.screen.CountryDetailScreen
import org.crossplatform.stats.ui.screen.CountryListScreen
import org.crossplatform.stats.ui.screen.FavoritesScreen
import org.jetbrains.compose.resources.stringResource

private val WideLayoutThreshold = 840.dp

@Composable
fun AppNavDisplay(
    navigator: AppViewModel,
    interactor: GetCountryInteractor,
    favoritesStore: FavoritesStore,
    listViewModel: CountryListViewModel,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val backStack by navigator.backStack.collectAsState()
    val favorites by favoritesStore.favorites.collectAsState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= WideLayoutThreshold
        SideEffect {
            navigator.isWideLayout = isWide
        }

        val showFavoritesAction = if (isWide) {
            backStack.lastOrNull() !is Screen.Favorites
        } else {
            backStack.lastOrNull() is Screen.List
        }

        AppScaffold(
            onBack = if (backStack.size > 1) navigator::onBack else null,
            onFavoritesClick = if (showFavoritesAction) {
                { listViewModel.onIntent(CountryListIntent.FavoritesClicked) }
            } else {
                null
            },
            actions = actions,
        ) {
            if (isWide) {
                val listStateUi by listViewModel.state.collectAsState()
                val rightBackStack = backStack.drop(1).ifEmpty { listOf(Screen.EmptyDetail) }

                Row(modifier = Modifier.fillMaxSize()) {
                    CountryListScreen(
                        state = listStateUi,
                        onQueryChange = { value -> listViewModel.onIntent(CountryListIntent.QueryChanged(value)) },
                        onCountryClick = { id -> listViewModel.onIntent(CountryListIntent.CardClicked(id)) },
                        onRetry = { listViewModel.onIntent(CountryListIntent.Retry) },
                        onLoadMore = { listViewModel.onIntent(CountryListIntent.LoadMoreRequested) },
                        listState = listState,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                    )

                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 16.dp),
                    )

                    NavDisplay(
                        backStack = rightBackStack,
                        onBack = navigator::onBack,
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .clipToBounds(),
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider {
                            entry<Screen.EmptyDetail> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.select_country_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            entry<Screen.Detail> { key ->
                                val owner = remember(key.id) {
                                    object : ViewModelStoreOwner {
                                        override val viewModelStore: ViewModelStore =
                                            navigator.detailStoreFor(key.id)
                                    }
                                }
                                val detailViewModel: CountryDetailedViewModel = viewModel(
                                    viewModelStoreOwner = owner,
                                    key = key.id,
                                ) {
                                    CountryDetailedViewModel(
                                        countryId = key.id,
                                        navigator = navigator,
                                        interactor = interactor,
                                        favoritesStore = favoritesStore,
                                    )
                                }
                                val state by detailViewModel.state.collectAsState()
                                CountryDetailScreen(
                                    state = state,
                                    onIntent = detailViewModel::onIntent,
                                    scrollState = navigator.detailScrollStateFor(key.id),
                                )
                            }

                            entry<Screen.Favorites> {
                                FavoritesScreen(
                                    favorites = favorites.toCardsUI(),
                                    onCountryClick = { id -> navigator.addToBackStack(Screen.Detail(id)) },
                                    onExportClick = { exportFavorites(favorites) },
                                )
                            }
                        },
                        popTransitionSpec = {
                            slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(300)) togetherWith
                                    slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300))
                        },
                        transitionSpec = {
                            slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) togetherWith
                                    slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(300))
                        },
                    )
                }
            } else {
                NavDisplay(
                    backStack = backStack,
                    onBack = navigator::onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds(),
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entry<Screen.List> {
                            val state by listViewModel.state.collectAsState()
                            CountryListScreen(
                                state = state,
                                onQueryChange = { value -> listViewModel.onIntent(CountryListIntent.QueryChanged(value)) },
                                onCountryClick = { id -> listViewModel.onIntent(CountryListIntent.CardClicked(id)) },
                                onRetry = { listViewModel.onIntent(CountryListIntent.Retry) },
                                onLoadMore = { listViewModel.onIntent(CountryListIntent.LoadMoreRequested) },
                                listState = listState,
                            )
                        }

                        entry<Screen.Detail> { key ->
                            val owner = remember(key.id) {
                                object : ViewModelStoreOwner {
                                    override val viewModelStore: ViewModelStore =
                                        navigator.detailStoreFor(key.id)
                                }
                            }
                            val detailViewModel: CountryDetailedViewModel = viewModel(
                                viewModelStoreOwner = owner,
                                key = key.id,
                            ) {
                                CountryDetailedViewModel(
                                    countryId = key.id,
                                    navigator = navigator,
                                    interactor = interactor,
                                    favoritesStore = favoritesStore,
                                )
                            }
                            val state by detailViewModel.state.collectAsState()
                            CountryDetailScreen(
                                state = state,
                                onIntent = detailViewModel::onIntent,
                                scrollState = navigator.detailScrollStateFor(key.id),
                            )
                        }

                        entry<Screen.Favorites> {
                            FavoritesScreen(
                                favorites = favorites.toCardsUI(),
                                onCountryClick = { id -> navigator.addToBackStack(Screen.Detail(id)) },
                                onExportClick = { exportFavorites(favorites) },
                            )
                        }
                    },
                    popTransitionSpec = {
                        slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(300)) togetherWith
                                slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300))
                    },
                    transitionSpec = {
                        slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) togetherWith
                                slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(300))
                    },
                )
            }
        }
    }
}
