package org.crossplatform.stats.store

actual fun createKeyValueStore(): KeyValueStore = LocalStorageKeyValueStore()
