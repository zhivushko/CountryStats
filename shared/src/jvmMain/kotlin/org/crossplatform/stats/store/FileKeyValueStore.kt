package org.crossplatform.stats.store

import java.io.File
import java.util.Properties

class FileKeyValueStore(private val file: File) : KeyValueStore {

    private val properties = Properties().apply {
        if (file.isFile) {
            try {
                file.inputStream().use { load(it) }
            } catch (_: Throwable) {
            }
        }
    }

    override fun getString(key: String): String? = properties.getProperty(key)

    override fun putString(key: String, value: String) {
        properties.setProperty(key, value)
        flush()
    }

    override fun remove(key: String) {
        properties.remove(key)
        flush()
    }

    private fun flush() {
        file.parentFile?.mkdirs()
        file.outputStream().use { properties.store(it, STORE_NAME) }
    }
}
