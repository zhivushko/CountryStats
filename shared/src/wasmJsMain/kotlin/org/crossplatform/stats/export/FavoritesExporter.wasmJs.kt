package org.crossplatform.stats.export

import org.crossplatform.stats.platform.triggerBrowserDownload

actual fun exportFavoritesFile(fileName: String, content: String): ExportResult {
    return try {
        triggerBrowserDownload(fileName, content)
        ExportResult.Downloaded(fileName)
    } catch (e: Throwable) {
        ExportResult.Error(e.message ?: "Unknown error")
    }
}
