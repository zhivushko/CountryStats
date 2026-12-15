package org.crossplatform.stats

import android.app.Application
import org.crossplatform.stats.platform.AndroidStoreContext

class StatsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidStoreContext.install(this)
    }
}
