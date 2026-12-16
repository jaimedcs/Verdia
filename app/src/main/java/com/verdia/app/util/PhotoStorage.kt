package com.verdia.app.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Gestiona los ficheros de las fotos en el almacenamiento interno privado de la app. */
object PhotoStorage {

    fun createImageFile(context: Context): File {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        return File(dir, "plant_${System.currentTimeMillis()}.jpg")
    }

    /** Uri content:// que la app de cámara puede escribir gracias al FileProvider. */
    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun delete(path: String?) {
        if (path != null) runCatching { File(path).delete() }
    }
}
