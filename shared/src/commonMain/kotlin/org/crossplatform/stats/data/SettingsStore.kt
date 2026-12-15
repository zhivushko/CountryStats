package org.crossplatform.stats.data

import org.crossplatform.stats.store.KeyValueStore
import org.crossplatform.stats.store.createKeyValueStore
import org.crossplatform.stats.ui.model.AppLanguage

class SettingsStore(private val store: KeyValueStore = createKeyValueStore()) {

    fun isDarkTheme(): Boolean = store.getString(KEY_DARK_THEME)?.toBooleanStrictOrNull() ?: false

    fun setDarkTheme(enabled: Boolean) {
        store.putString(KEY_DARK_THEME, enabled.toString())
    }

    fun getLanguage(): AppLanguage = AppLanguage.fromCode(store.getString(KEY_LANGUAGE))

    fun setLanguage(language: AppLanguage) {
        store.putString(KEY_LANGUAGE, language.code)
    }

    private companion object {
        const val KEY_DARK_THEME = "settings_dark_theme"
        const val KEY_LANGUAGE = "settings_language"
    }
}
