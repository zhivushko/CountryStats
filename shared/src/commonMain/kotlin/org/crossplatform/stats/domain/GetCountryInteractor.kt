package org.crossplatform.stats.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import org.crossplatform.stats.core.isNetworkOrTimeoutError
import org.crossplatform.stats.data.FavoritesStore
import org.crossplatform.stats.domain.model.Country
import org.crossplatform.stats.domain.model.LoadStatus
import org.crossplatform.stats.domain.repository.CountryLocalRepository
import org.crossplatform.stats.domain.repository.CountryRepository
import org.crossplatform.stats.domain.repository.filterByName
import org.crossplatform.stats.domain.repository.findNeighbours

data class CountryDetailsResult(
    val country: Country,
    val isFromCache: Boolean,
)

class GetCountryInteractor(
    private val loadCountryUseCase: LoadCountryUseCase,
    private val remote: CountryRepository,
    private val local: CountryLocalRepository,
    private val favoritesStore: FavoritesStore? = null,
) {
    val countryList: Flow<List<Country>> = local.observeAll()

    private val _status = MutableStateFlow<LoadStatus>(LoadStatus.Loading)
    val status: StateFlow<LoadStatus> = _status.asStateFlow()

    private val _isFromCache = MutableStateFlow(false)
    val isFromCache: StateFlow<Boolean> = _isFromCache.asStateFlow()

    private val mutex = Mutex()

    suspend fun loadMore() {
        if (!mutex.tryLock()) return
        try {
            loadNextPage()
        } finally {
            mutex.unlock()
        }
    }

    suspend fun search(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return

        _status.value = LoadStatus.Loading
        val result = remote.searchCountries(clean)
        result.fold(
            onSuccess = { countries ->
                local.upsertAll(countries)
                _isFromCache.value = false
                _status.value = LoadStatus.Loaded
            },
            onFailure = { error ->
                val hasLocal = local.getAll().filterByName(clean).isNotEmpty()
                if (error.isNetworkOrTimeoutError() && hasLocal) {
                    _isFromCache.value = true
                    _status.value = LoadStatus.Loaded
                } else {
                    _isFromCache.value = false
                    _status.value = LoadStatus.Failed(error)
                }
            }
        )
    }

    suspend fun getById(id: String): Result<CountryDetailsResult> {
        val cached = local.getCountry(id).getOrNull() ?: favoritesStore?.getById(id)
        return remote.getCountry(id).fold(
            onSuccess = { country ->
                local.upsert(country)
                Result.success(CountryDetailsResult(country = country, isFromCache = false))
            },
            onFailure = { error ->
                if (error.isNetworkOrTimeoutError() && cached != null) {
                    Result.success(CountryDetailsResult(country = cached, isFromCache = true))
                } else {
                    Result.failure(error)
                }
            },
        )
    }

    suspend fun getNeighbours(country: Country): List<Country> {
        return local.getAll().findNeighbours(country)
    }

    private suspend fun loadNextPage() {
        _status.value = LoadStatus.Loading
        var failure: Throwable? = null
        val pageItems = mutableListOf<Country>()
        loadCountryUseCase.loadNext().collect { result ->
            result.fold(
                onSuccess = { pageItems += it },
                onFailure = { failure = it },
            )
        }
        if (pageItems.isNotEmpty()) {
            local.upsertAll(pageItems)
        }
        val error = failure
        if (error != null) {
            if (error.isNetworkOrTimeoutError() && local.getAll().isNotEmpty()) {
                _isFromCache.value = true
                _status.value = LoadStatus.Loaded
            } else {
                _isFromCache.value = false
                _status.value = LoadStatus.Failed(error)
            }
        } else {
            _isFromCache.value = false
            _status.value = LoadStatus.Loaded
        }
    }
}
