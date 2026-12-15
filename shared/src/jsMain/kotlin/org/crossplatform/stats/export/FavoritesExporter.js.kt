package org.crossplatform.stats.export

import kotlinx.browser.document
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import org.w3c.files.BlobPropertyBag

actual fun exportFavoritesFile(fileName: String, content: String): ExportResult {
    return try {
        val blob = Blob(arrayOf(content), BlobPropertyBag(type = "application/json;charset=utf-8"))
        val url = URL.createObjectURL(blob)
        val anchor = document.createElement("a") as HTMLAnchorElement
        anchor.href = url
        anchor.download = fileName
        document.body?.appendChild(anchor)
        anchor.click()
        anchor.remove()
        URL.revokeObjectURL(url)
        ExportResult.Downloaded(fileName)
    } catch (e: Throwable) {
        ExportResult.Error(e.message ?: "Unknown error")
    }
}
