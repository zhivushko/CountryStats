package org.crossplatform.stats.store

import android.content.Context
import org.crossplatform.stats.platform.AndroidStoreContext

actual fun createKeyValueStore(): KeyValueStore {
    val context = requireNotNull(AndroidStoreContext.value)
    return SharedPreferencesKeyValueStore(
        prefs = context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE),
    )
}
