package org.crossplatform.stats.ui.navigation

import androidx.compose.foundation.ScrollState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AppViewModel : ViewModel() {

    private val _backStack = MutableStateFlow<List<Screen>>(listOf(Screen.List))
    val backStack: StateFlow<List<Screen>> = _backStack.asStateFlow()

    private val detailStores = mutableMapOf<String, ViewModelStore>()
    private val detailScrollStates = mutableMapOf<String, ScrollState>()

    var isWideLayout: Boolean = false

    val current: Screen
        get() = _backStack.value.last()

    val canGoBack: Boolean
        get() = _backStack.value.size > 1

    fun detailStoreFor(id: String): ViewModelStore =
        detailStores.getOrPut(id) { ViewModelStore() }

    fun detailScrollStateFor(id: String): ScrollState =
        detailScrollStates.getOrPut(id) { ScrollState(0) }

    fun addToBackStack(screen: Screen) {
        _backStack.update { it + screen }
    }

    fun openFromList(screen: Screen) {
        _backStack.update { oldStack ->
            val newStack = if (isWideLayout) {
                listOf(Screen.List, screen)
            } else {
                oldStack + screen
            }
            cleanupRemovedDetailStores(oldStack, newStack)
            newStack
        }
    }

    fun onBack() {
        _backStack.update { oldStack ->
            if (oldStack.size > 1) {
                val newStack = oldStack.dropLast(1)
                cleanupRemovedDetailStores(oldStack, newStack)
                newStack
            } else {
                oldStack
            }
        }
    }

    private fun cleanupRemovedDetailStores(oldStack: List<Screen>, newStack: List<Screen>) {
        val activeIds = newStack.filterIsInstance<Screen.Detail>().map { it.id }.toSet()
        oldStack.filterIsInstance<Screen.Detail>()
            .map { it.id }
            .filter { it !in activeIds }
            .forEach { removedId ->
                detailStores.remove(removedId)?.clear()
                detailScrollStates.remove(removedId)
            }
    }

    override fun onCleared() {
        detailStores.values.forEach { it.clear() }
        detailStores.clear()
        detailScrollStates.clear()
    }
}
