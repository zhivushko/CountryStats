@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.crossplatform.stats.platform

fun setBrowserLocale(locale: String) {
    js(
        """
        try {
            document.documentElement.setAttribute('lang', locale);
            Object.defineProperty(window.navigator, 'language', { get: function() { return locale; }, configurable: true });
            Object.defineProperty(window.navigator, 'languages', { get: function() { return [locale]; }, configurable: true });
        } catch (e) {}
        """
    )
}
