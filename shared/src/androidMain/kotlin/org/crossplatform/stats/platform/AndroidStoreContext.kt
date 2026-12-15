package org.crossplatform.stats.platform

import org.crossplatform.stats.StatsApplication

object AndroidStoreContext {
    internal var value: StatsApplication? = null
        private set

    fun install(context: StatsApplication) {
        value = context
    }
}
