package org.crossplatform.stats.export

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.crossplatform.stats.data.local.toCacheModel
import org.crossplatform.stats.domain.model.Country

sealed interface ExportResult {
    data class Downloaded(val fileName: String) : ExportResult
    data class SavedToFile(val path: String) : ExportResult
    data object Unsupported : ExportResult
    data class Error(val message: String) : ExportResult
}

expect fun exportFavoritesFile(fileName: String, content: String): ExportResult

fun exportFavorites(favorites: List<Country>): ExportResult {
    val json = Json { prettyPrint = true }
    val content = json.encodeToString(favorites.map { it.toCacheModel() })
    return exportFavoritesFile(
        fileName = "countrystats_favorites.json",
        content = content,
    )
}
