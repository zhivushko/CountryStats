package org.crossplatform.stats.store

import org.crossplatform.stats.platform.localStorageGetItem
import org.crossplatform.stats.platform.localStorageRemoveItem
import org.crossplatform.stats.platform.localStorageSetItem

class LocalStorageKeyValueStore : KeyValueStore {
    override fun getString(key: String): String? = localStorageGetItem(scoped(key))

    override fun putString(key: String, value: String) = localStorageSetItem(scoped(key), value)

    override fun remove(key: String) = localStorageRemoveItem(scoped(key))

    private fun scoped(key: String) = "$STORE_NAME.$key"
}
