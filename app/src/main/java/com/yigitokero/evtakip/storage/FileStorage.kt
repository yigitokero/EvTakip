package com.yigitokero.evtakip.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class StoredFile(
    val path: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
)

class FileStorage(private val context: Context) {

    private val directory: File
        get() = File(context.filesDir, "attachments").apply { if (!exists()) mkdirs() }

    fun import(uri: Uri, typePrefix: String): StoredFile? {
        return runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            val displayName = queryDisplayName(uri) ?: "belge"
            val isImage = mime.startsWith("image/")
            val extension = when {
                isImage -> "jpg"
                displayName.substringAfterLast('.', "").isNotBlank() ->
                    displayName.substringAfterLast('.').take(8).lowercase()
                else -> "bin"
            }
            val target = File(directory, "${typePrefix}_${UUID.randomUUID()}.$extension")

            if (isImage && saveScaledImage(uri, target)) {
                StoredFile(target.absolutePath, displayName, "image/jpeg", target.length())
            } else {
                val stream = resolver.openInputStream(uri) ?: return null
                stream.use { input ->
                    FileOutputStream(target).use { output -> input.copyTo(output) }
                }
                StoredFile(target.absolutePath, displayName, mime, target.length())
            }
        }.getOrNull()
    }

    fun delete(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }

    private fun saveScaledImage(uri: Uri, target: File): Boolean {
        return runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

            var sample = 1
            val maxDimension = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDimension / sample > 1600) sample *= 2

            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return false

            FileOutputStream(target).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            bitmap.recycle()
            true
        }.getOrDefault(false)
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }
}
