package org.crossplatform.stats.ui.model

import kotlinx.browser.document

actual fun applyPlatformLocale(locale: String) {
    document.documentElement?.setAttribute("lang", locale)
    js(
        """
        try {
            Object.defineProperty(window.navigator, 'language', { get: function() { return locale; }, configurable: true });
            Object.defineProperty(window.navigator, 'languages', { get: function() { return [locale]; }, configurable: true });
        } catch (e) {}
        """
    )
}
