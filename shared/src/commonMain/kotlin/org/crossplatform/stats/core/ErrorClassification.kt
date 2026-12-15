package org.crossplatform.stats.core

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import kotlinx.io.IOException
import org.crossplatform.stats.domain.repository.CountryNotFound

fun Throwable.isNetworkOrTimeoutError(): Boolean {
    var current: Throwable? = this
    while (current != null) {
        if (current is ResponseException || current is CountryNotFound) return false
        if (current is HttpRequestTimeoutException || current is IOException) return true

        val name = current::class.simpleName?.lowercase().orEmpty()
        if (name.contains("unresolvedaddress") ||
            name.contains("unknownhost") ||
            name.contains("connect") ||
            name.contains("socket") ||
            name.contains("timeout")
        ) {
            return true
        }

        val msg = current.message?.lowercase().orEmpty()
        if (msg.contains("timeout") ||
            msg.contains("network") ||
            msg.contains("connect") ||
            msg.contains("fetch") ||
            msg.contains("unresolved") ||
            msg.contains("unable to resolve host")
        ) {
            return true
        }
        current = current.cause
    }
    return false
}
