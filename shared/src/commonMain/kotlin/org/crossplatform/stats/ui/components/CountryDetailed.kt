package org.crossplatform.stats.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.crossplatform.stats.domain.model.Country
import org.crossplatform.stats.resources.Res
import org.crossplatform.stats.resources.add_to_favorites
import org.crossplatform.stats.resources.country_neighbours
import org.crossplatform.stats.resources.label_with_colon
import org.crossplatform.stats.resources.remove_from_favorites
import org.crossplatform.stats.resources.star
import org.crossplatform.stats.resources.star_border
import org.crossplatform.stats.ui.model.CountryCardUI
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CountryDetailed(
    modifier: Modifier,
    country: Country,
    neighbours: List<CountryCardUI>,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCountryClick: (String) -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = country.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    painter = painterResource(
                        if (isFavorite) Res.drawable.star else Res.drawable.star_border
                    ),
                    contentDescription = stringResource(
                        if (isFavorite) Res.string.remove_from_favorites else Res.string.add_to_favorites
                    ),
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }

        StatBlock(country = country)

        if (country.urb_tot > 0f || country.rur_tot > 0f) {
            UrbGraphic(country = country)
        }

        if (neighbours.isNotEmpty()) {
            Column {
                Text(
                    text = stringResource(
                        Res.string.label_with_colon,
                        stringResource(Res.string.country_neighbours),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(16.dp))
                CountryList(
                    countries = neighbours,
                    onCountryClick = onCountryClick,
                )
            }
        }
    }
}
