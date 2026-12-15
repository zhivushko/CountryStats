package org.crossplatform.stats.export

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
actual fun exportFavoritesFile(fileName: String, content: String): ExportResult {
    val paths = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
    val dir = paths.firstOrNull() as? String ?: return ExportResult.Unsupported
    val path = "$dir/$fileName"
    val nsString = NSString.create(string = content)
    val ok = nsString.writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    return if (ok) {
        ExportResult.SavedToFile(path)
    } else {
        ExportResult.Error("Failed to write file")
    }
}
