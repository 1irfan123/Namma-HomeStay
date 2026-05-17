package com.namma.homestay.utils

import android.content.Context
import android.net.Uri
import java.io.File

object LocalImageStore {
    fun saveImage(context: Context, sourceUri: Uri, folderName: String): String {
        val imageDir = File(context.filesDir, "images/$folderName")
        if (!imageDir.exists()) imageDir.mkdirs()

        val imageFile = File(imageDir, "${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            imageFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return Uri.fromFile(imageFile).toString()
    }
}
