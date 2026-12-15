package org.crossplatform.stats.ui.model

import org.crossplatform.stats.platform.setBrowserLocale

actual fun applyPlatformLocale(locale: String) {
    setBrowserLocale(locale)
}
