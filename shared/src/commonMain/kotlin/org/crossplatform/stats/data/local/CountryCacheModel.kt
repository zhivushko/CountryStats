package org.crossplatform.stats.data.local

import kotlinx.serialization.Serializable
import org.crossplatform.stats.domain.model.Country

@Serializable
data class CountryCacheModel(
    val id: String,
    val code: String,
    val name: String,
    val capital: String,
    val region: String,
    val popularity: Int,
    val urbTot: Float,
    val rurTot: Float,
    val gdp: Long,
)

fun Country.toCacheModel(): CountryCacheModel = CountryCacheModel(
    id = id,
    code = code,
    name = name,
    capital = capital,
    region = region,
    popularity = popularity,
    urbTot = urb_tot,
    rurTot = rur_tot,
    gdp = GDP,
)

fun CountryCacheModel.toDomain(): Country = Country(
    id = id,
    code = code,
    name = name,
    capital = capital,
    region = region,
    popularity = popularity,
    urb_tot = urbTot,
    rur_tot = rurTot,
    GDP = gdp,
)
