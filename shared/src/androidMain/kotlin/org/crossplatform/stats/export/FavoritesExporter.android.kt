package org.crossplatform.stats.export

import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import org.crossplatform.stats.platform.AndroidStoreContext
import java.io.File

actual fun exportFavoritesFile(fileName: String, content: String): ExportResult {
    val context = AndroidStoreContext.value
        ?: return ExportResult.Error("Application context is not initialized")

    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return ExportResult.Error("Failed to create file in Downloads")
            resolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
            } ?: return ExportResult.Error("Failed to open output stream")
            ExportResult.SavedToFile("${Environment.DIRECTORY_DOWNLOADS}/$fileName")
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: context.filesDir
            dir.mkdirs()
            val file = File(dir, fileName)
            file.writeText(content, Charsets.UTF_8)
            ExportResult.SavedToFile(file.absolutePath)
        }
    } catch (e: Throwable) {
        ExportResult.Error(e.message ?: "Unknown error")
    }
}
