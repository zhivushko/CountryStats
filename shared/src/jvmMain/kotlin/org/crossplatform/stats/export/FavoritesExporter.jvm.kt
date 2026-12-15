package org.crossplatform.stats.export

import java.io.File

actual fun exportFavoritesFile(fileName: String, content: String): ExportResult {
    return try {
        val home = File(System.getProperty("user.home"))
        val downloads = File(home, "Downloads")
        val targetDir = if (downloads.isDirectory) downloads else home
        targetDir.mkdirs()
        val file = File(targetDir, fileName)
        file.writeText(content, Charsets.UTF_8)
        ExportResult.SavedToFile(file.absolutePath)
    } catch (e: Throwable) {
        ExportResult.Error(e.message ?: "Unknown error")
    }
}
