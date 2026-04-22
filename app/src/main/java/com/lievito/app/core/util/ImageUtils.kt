package com.lievito.app.core.util

import android.content.Context
import android.net.Uri
import java.io.File

fun copyImageToAppStorage(context: Context, uri: Uri): String? {
    return try {
        val fileName = "starter_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}