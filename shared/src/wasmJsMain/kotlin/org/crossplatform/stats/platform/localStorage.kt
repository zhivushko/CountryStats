@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.crossplatform.stats.platform

fun localStorageGetItem(key: String): String? = js("window.localStorage.getItem(key)")

fun localStorageSetItem(key: String, value: String) {
    js("window.localStorage.setItem(key, value)")
}

fun localStorageRemoveItem(key: String) {
    js("window.localStorage.removeItem(key)")
}
