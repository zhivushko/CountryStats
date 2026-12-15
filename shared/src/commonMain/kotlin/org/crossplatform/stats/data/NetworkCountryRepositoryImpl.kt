package org.crossplatform.stats.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.crossplatform.stats.core.suspendRunCatching
import org.crossplatform.stats.data.network.WorldBankApi
import org.crossplatform.stats.data.network.WorldBankIndicators
import org.crossplatform.stats.data.network.dto.CountryDto
import org.crossplatform.stats.data.network.toModel
import org.crossplatform.stats.domain.model.Country
import org.crossplatform.stats.domain.repository.CountryNotFound
import org.crossplatform.stats.domain.repository.CountryRepository

class NetworkCountryRepositoryImpl(
    private val api: WorldBankApi,
) : CountryRepository {

    private val metaMutex = Mutex()
    private var cachedMeta: List<CountryDto>? = null

    override fun getCountries(page: Int, pageSize: Int): Flow<Result<Country>> = flow {
        val pageResult = api.fetchCountriesPage(page = page, perPage = pageSize)
            .getOrElse {
                emit(Result.failure(it))
                return@flow
            }

        val validDtos = pageResult.items.filter {
            !it.isAggregate && it.name.isNotBlank() && it.id.isNotBlank()
        }
        if (validDtos.isEmpty()) return@flow

        val codes = validDtos.map { it.id.trim().uppercase() }
        val (popMap, gdpMap) = coroutineScope {
            val popAsync = async { api.fetchBatchIndicator(codes, WorldBankIndicators.population) }
            val gdpAsync = async { api.fetchBatchIndicator(codes, WorldBankIndicators.gdp) }
            popAsync.await() to gdpAsync.await()
        }

        val popError = popMap.exceptionOrNull()
        val gdpError = gdpMap.exceptionOrNull()
        if (popError != null) {
            emit(Result.failure(popError))
            return@flow
        }
        if (gdpError != null) {
            emit(Result.failure(gdpError))
            return@flow
        }

        val populations = popMap.getOrDefault(emptyMap())
        val gdps = gdpMap.getOrDefault(emptyMap())

        validDtos.forEach { dto ->
            val key = dto.id.trim().uppercase()
            val pop = populations[key]?.toInt() ?: 0
            val gdp = gdps[key]?.toLong() ?: 0L
            if (pop > 0 && gdp > 0) {
                emit(Result.success(dto.toModel(popularity = pop, gdp = gdp)))
            }
        }
    }

    override suspend fun getCountry(id: String): Result<Country> = suspendRunCatching {
        coroutineScope {
            val dto = api.fetchCountry(id).getOrThrow() ?: throw CountryNotFound(id)

            val popAsync = async {
                api.fetchCountryIndicator(id, WorldBankIndicators.population, WorldBankIndicators.year).getOrNull()
            }
            val gdpAsync = async {
                api.fetchCountryIndicator(id, WorldBankIndicators.gdp, WorldBankIndicators.year).getOrNull()
            }
            val urbAsync = async {
                api.fetchCountryIndicator(id, WorldBankIndicators.urbanShare, WorldBankIndicators.year).getOrNull()
            }
            val rurAsync = async {
                api.fetchCountryIndicator(id, WorldBankIndicators.ruralShare, WorldBankIndicators.year).getOrNull()
            }

            val pop = popAsync.await()?.toInt() ?: 0
            val gdp = gdpAsync.await()?.toLong() ?: 0L
            val urb = urbAsync.await()?.toFloat() ?: 0f
            val rur = rurAsync.await()?.toFloat() ?: 0f

            dto.toModel(popularity = pop, gdp = gdp, urbTot = urb, rurTot = rur)
        }
    }

    override suspend fun searchCountries(query: String): Result<List<Country>> = suspendRunCatching {
        val needle = query.trim()
        if (needle.isBlank()) return@suspendRunCatching emptyList()

        coroutineScope {
            val allMeta = getOrFetchAllCountryMeta()
            val matches = allMeta.filter { dto ->
                !dto.isAggregate && (
                    dto.name.contains(needle, ignoreCase = true) ||
                    dto.id.equals(needle, ignoreCase = true) ||
                    dto.iso2Code.equals(needle, ignoreCase = true)
                )
            }.take(10)

            if (matches.isEmpty()) return@coroutineScope emptyList()

            val codes = matches.map { it.id.trim().uppercase() }
            val popAsync = async { api.fetchBatchIndicator(codes, WorldBankIndicators.population) }
            val gdpAsync = async { api.fetchBatchIndicator(codes, WorldBankIndicators.gdp) }

            val populations = popAsync.await().getOrThrow()
            val gdps = gdpAsync.await().getOrThrow()

            matches.mapNotNull { dto ->
                val key = dto.id.trim().uppercase()
                val pop = populations[key]?.toInt() ?: 0
                val gdp = gdps[key]?.toLong() ?: 0L
                if (pop > 0 && gdp > 0) dto.toModel(popularity = pop, gdp = gdp) else null
            }
        }
    }

    private suspend fun getOrFetchAllCountryMeta(): List<CountryDto> = metaMutex.withLock {
        cachedMeta?.let { return it }
        val result = api.fetchCountriesPage(page = 1, perPage = 300).getOrThrow().items
        cachedMeta = result
        result
    }
}
