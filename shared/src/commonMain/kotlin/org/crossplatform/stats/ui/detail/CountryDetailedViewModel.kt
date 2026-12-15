package org.crossplatform.stats.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.crossplatform.stats.data.FavoritesStore
import org.crossplatform.stats.domain.GetCountryInteractor
import org.crossplatform.stats.ui.model.toCardsUI
import org.crossplatform.stats.ui.model.toErrorMessageRes
import org.crossplatform.stats.ui.navigation.AppViewModel
import org.crossplatform.stats.ui.navigation.Screen

class CountryDetailedViewModel(
    private val countryId: String,
    private val navigator: AppViewModel,
    private val interactor: GetCountryInteractor,
    private val favoritesStore: FavoritesStore,
) : ViewModel() {

    private val _loadState = MutableStateFlow<CountryDetailedState>(CountryDetailedState.Loading)

    val state: StateFlow<CountryDetailedState> = combine(
        _loadState,
        favoritesStore.ids,
    ) { loadState, favoriteIds ->
        when (loadState) {
            is CountryDetailedState.Success -> loadState.copy(
                isFavorite = loadState.country.id.uppercase() in favoriteIds,
            )
            else -> loadState
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CountryDetailedState.Loading)

    init {
        load()
    }

    private fun load() {
        _loadState.value = CountryDetailedState.Loading

        viewModelScope.launch {
            _loadState.value = interactor.getById(countryId).fold(
                onSuccess = { result ->
                    val neighbours = interactor.getNeighbours(result.country)
                    CountryDetailedState.Success(
                        country = result.country,
                        neighbours = neighbours.toCardsUI(),
                        isFromCache = result.isFromCache,
                        isFavorite = favoritesStore.isFavorite(result.country.id),
                    )
                },
                onFailure = { e ->
                    CountryDetailedState.Error(e.toErrorMessageRes())
                }
            )
        }
    }

    fun onIntent(intent: CountryDetailIntent) {
        when (intent) {
            is CountryDetailIntent.NeighbourClicked -> navigator.addToBackStack(Screen.Detail(intent.id))
            CountryDetailIntent.RetryRequested -> load()
            CountryDetailIntent.ToggleFavorite -> {
                val current = _loadState.value
                if (current is CountryDetailedState.Success) {
                    favoritesStore.toggle(current.country)
                }
            }
        }
    }
}
