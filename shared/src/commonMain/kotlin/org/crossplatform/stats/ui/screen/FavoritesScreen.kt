package org.crossplatform.stats.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.crossplatform.stats.export.ExportResult
import org.crossplatform.stats.resources.Res
import org.crossplatform.stats.resources.download
import org.crossplatform.stats.resources.export_downloaded
import org.crossplatform.stats.resources.export_error
import org.crossplatform.stats.resources.export_favorites
import org.crossplatform.stats.resources.export_saved
import org.crossplatform.stats.resources.export_unsupported
import org.crossplatform.stats.resources.favorites_empty
import org.crossplatform.stats.resources.favorites_title
import org.crossplatform.stats.ui.components.CountryCard
import org.crossplatform.stats.ui.model.CountryCardUI
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FavoritesScreen(
    favorites: List<CountryCardUI>,
    onCountryClick: (String) -> Unit,
    onExportClick: () -> ExportResult,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    var lastExportResult by remember { mutableStateOf<ExportResult?>(null) }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.favorites_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Button(
                onClick = { lastExportResult = onExportClick() },
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.download),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.export_favorites))
            }
        }

        lastExportResult?.let { result ->
            Spacer(Modifier.height(12.dp))
            ExportResultBanner(result = result)
        }

        Spacer(Modifier.height(12.dp))

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.favorites_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(favorites, key = { it.id }) { country ->
                    CountryCard(
                        country = country,
                        onClick = { onCountryClick(country.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportResultBanner(
    result: ExportResult,
    modifier: Modifier = Modifier,
) {
    val isError = result is ExportResult.Error || result is ExportResult.Unsupported
    val message = when (result) {
        is ExportResult.Downloaded -> stringResource(Res.string.export_downloaded, result.fileName)
        is ExportResult.SavedToFile -> stringResource(Res.string.export_saved, result.path)
        ExportResult.Unsupported -> stringResource(Res.string.export_unsupported)
        is ExportResult.Error -> stringResource(Res.string.export_error, result.message)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isError) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            },
        ),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.padding(12.dp),
        )
    }
}
