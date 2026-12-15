package org.crossplatform.stats.ui.model

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import org.crossplatform.stats.core.isNetworkOrTimeoutError
import org.crossplatform.stats.domain.repository.CountryNotFound
import org.crossplatform.stats.resources.Res
import org.crossplatform.stats.resources.error_network
import org.crossplatform.stats.resources.error_not_found
import org.crossplatform.stats.resources.error_server
import org.crossplatform.stats.resources.error_timeout
import org.jetbrains.compose.resources.StringResource

fun Throwable.toErrorMessageRes(): StringResource = when (this) {
    is CountryNotFound, is NoSuchElementException -> Res.string.error_not_found
    is HttpRequestTimeoutException -> Res.string.error_timeout
    is ResponseException -> Res.string.error_server
    else -> {
        val msg = message?.lowercase().orEmpty()
        when {
            msg.contains("timeout") -> Res.string.error_timeout
            isNetworkOrTimeoutError() -> Res.string.error_network
            else -> Res.string.error_server
        }
    }
}
