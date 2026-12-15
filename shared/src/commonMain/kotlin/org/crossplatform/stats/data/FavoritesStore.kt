package org.crossplatform.stats.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.crossplatform.stats.data.local.CountryCacheModel
import org.crossplatform.stats.data.local.toCacheModel
import org.crossplatform.stats.data.local.toDomain
import org.crossplatform.stats.domain.model.Country
import org.crossplatform.stats.store.KeyValueStore
import org.crossplatform.stats.store.createKeyValueStore

class FavoritesStore(private val store: KeyValueStore = createKeyValueStore()) {

    private val json = Json { ignoreUnknownKeys = true }

    private val _favorites = MutableStateFlow(read())
    val favorites: StateFlow<List<Country>> = _favorites.asStateFlow()

    private val _ids = MutableStateFlow(_favorites.value.map { it.id.uppercase() }.toSet())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(country: Country) {
        val normalizedId = country.id.uppercase()
        _favorites.update { current ->
            val exists = current.any { it.id.equals(normalizedId, ignoreCase = true) }
            val next = if (exists) {
                current.filterNot { it.id.equals(normalizedId, ignoreCase = true) }
            } else {
                current + country
            }
            _ids.value = next.map { it.id.uppercase() }.toSet()
            save(next)
            next
        }
    }

    fun isFavorite(id: String): Boolean = id.uppercase() in _ids.value

    fun getById(id: String): Country? =
        _favorites.value.firstOrNull { it.id.equals(id, ignoreCase = true) }

    private fun read(): List<Country> {
        val raw = store.getString(KEY) ?: return emptyList()
        return try {
            json.decodeFromString<List<CountryCacheModel>>(raw).map { it.toDomain() }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun save(list: List<Country>) {
        if (list.isEmpty()) {
            store.remove(KEY)
        } else {
            try {
                store.putString(KEY, json.encodeToString(list.map { it.toCacheModel() }))
            } catch (_: Throwable) {
            }
        }
    }

    private companion object {
        const val KEY = "favorites_countries"
    }
}
