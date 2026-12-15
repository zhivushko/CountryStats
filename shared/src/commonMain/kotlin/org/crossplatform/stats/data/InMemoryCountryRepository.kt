package org.crossplatform.stats.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.crossplatform.stats.data.local.CountryCacheModel
import org.crossplatform.stats.data.local.toCacheModel
import org.crossplatform.stats.data.local.toDomain
import org.crossplatform.stats.domain.model.Country
import org.crossplatform.stats.domain.repository.CountryLocalRepository
import org.crossplatform.stats.domain.repository.CountryNotFound
import org.crossplatform.stats.domain.repository.filterByName
import org.crossplatform.stats.store.KeyValueStore

class InMemoryCountryRepository(
    private val store: KeyValueStore? = null,
) : CountryLocalRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val countries = MutableStateFlow(readCache())

    override fun observeAll(): Flow<List<Country>> = countries.asStateFlow()

    override suspend fun getAll(): List<Country> = countries.value

    override fun getCountries(page: Int, pageSize: Int): Flow<Result<Country>> {
        val offset = ((page - 1) * pageSize).coerceAtLeast(0)
        return countries.value
            .drop(offset)
            .take(pageSize)
            .map { Result.success(it) }
            .asFlow()
    }

    override suspend fun getCountry(id: String): Result<Country> =
        countries.value.firstOrNull { it.id.equals(id, ignoreCase = true) }
            ?.let { Result.success(it) }
            ?: Result.failure(CountryNotFound(id))

    override suspend fun searchCountries(query: String): Result<List<Country>> =
        Result.success(countries.value.filterByName(query))

    override suspend fun upsert(country: Country) {
        countries.update { list -> mergeCountry(list, country) }
        saveCache(countries.value)
    }

    override suspend fun upsertAll(countries: List<Country>) {
        if (countries.isEmpty()) return
        this.countries.update { current ->
            countries.fold(current) { acc, item -> mergeCountry(acc, item) }
        }
        saveCache(this.countries.value)
    }

    override suspend fun clear() {
        countries.value = emptyList()
        store?.remove(KEY_CACHE)
    }

    private fun mergeCountry(list: List<Country>, country: Country): List<Country> {
        val index = list.indexOfFirst { it.id.equals(country.id, ignoreCase = true) }
        return if (index >= 0) {
            val existing = list[index]
            val merged = if (country.urb_tot == 0f && country.rur_tot == 0f &&
                (existing.urb_tot > 0f || existing.rur_tot > 0f)
            ) {
                country.copy(urb_tot = existing.urb_tot, rur_tot = existing.rur_tot)
            } else {
                country
            }
            list.toMutableList().also { it[index] = merged }
        } else {
            list + country
        }
    }

    private fun readCache(): List<Country> {
        val raw = store?.getString(KEY_CACHE) ?: return emptyList()
        return try {
            json.decodeFromString<List<CountryCacheModel>>(raw).map { it.toDomain() }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun saveCache(list: List<Country>) {
        val target = store ?: return
        try {
            val encoded = json.encodeToString(list.map { it.toCacheModel() })
            target.putString(KEY_CACHE, encoded)
        } catch (_: Throwable) {
        }
    }

    private companion object {
        const val KEY_CACHE = "countries_cache"
    }
}
