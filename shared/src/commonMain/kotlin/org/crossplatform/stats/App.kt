package org.crossplatform.stats

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import org.crossplatform.stats.data.FavoritesStore
import org.crossplatform.stats.data.InMemoryCountryRepository
import org.crossplatform.stats.data.NetworkCountryRepositoryImpl
import org.crossplatform.stats.data.SettingsStore
import org.crossplatform.stats.data.network.WorldBankApi
import org.crossplatform.stats.data.network.createHttpClient
import org.crossplatform.stats.domain.GetCountryInteractor
import org.crossplatform.stats.domain.LoadCountryUseCase
import org.crossplatform.stats.resources.Res
import org.crossplatform.stats.resources.language
import org.crossplatform.stats.resources.tonality
import org.crossplatform.stats.store.createKeyValueStore
import org.crossplatform.stats.ui.AppTheme
import org.crossplatform.stats.ui.list.CountryListViewModel
import org.crossplatform.stats.ui.model.AppLocaleKey
import org.crossplatform.stats.ui.model.initLanguage
import org.crossplatform.stats.ui.model.toggleLanguage
import org.crossplatform.stats.ui.navigation.AppNavDisplay
import org.crossplatform.stats.ui.navigation.AppViewModel
import org.jetbrains.compose.resources.painterResource

@Composable
fun App() {
    val store = remember { createKeyValueStore() }
    val settingsStore = remember(store) { SettingsStore(store) }
    val favoritesStore = remember(store) { FavoritesStore(store) }

    val interactor: GetCountryInteractor = remember(store, favoritesStore) {
        val httpClient = createHttpClient()
        val api = WorldBankApi(httpClient)
        val remote = NetworkCountryRepositoryImpl(api)
        val local = InMemoryCountryRepository(store)
        val loadCountryUseCase = LoadCountryUseCase(remote, pageSize = 15)
        GetCountryInteractor(loadCountryUseCase, remote, local, favoritesStore)
    }

    val navigator: AppViewModel = viewModel { AppViewModel() }
    val listViewModel: CountryListViewModel = viewModel {
        CountryListViewModel(navigator = navigator, getCountryInteractor = interactor)
    }
    val listState = rememberLazyListState()

    var darkTheme by remember(settingsStore) { mutableStateOf(settingsStore.isDarkTheme()) }
    remember(settingsStore) {
        initLanguage(settingsStore.getLanguage())
    }

    AppLocaleKey {
        AppTheme(darkTheme) {
            AppNavDisplay(
                navigator = navigator,
                interactor = interactor,
                favoritesStore = favoritesStore,
                listViewModel = listViewModel,
                listState = listState,
                actions = {
                    IconButton(
                        onClick = {
                            val next = !darkTheme
                            darkTheme = next
                            settingsStore.setDarkTheme(next)
                        },
                    ) {
                        Icon(
                            contentDescription = "",
                            painter = painterResource(Res.drawable.tonality),
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = toggleLanguage()
                            settingsStore.setLanguage(next)
                        },
                    ) {
                        Icon(
                            contentDescription = "",
                            painter = painterResource(Res.drawable.language),
                        )
                    }
                },
            )
        }
    }
}
