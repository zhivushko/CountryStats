package org.crossplatform.stats.ui.list

sealed interface CountryListIntent {
    data class CardClicked(val id: String) : CountryListIntent
    data class QueryChanged(val value: String) : CountryListIntent
    data object Retry : CountryListIntent
    data object LoadMoreRequested : CountryListIntent
    data object FavoritesClicked : CountryListIntent
}
