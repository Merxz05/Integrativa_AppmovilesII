package com.example.quevemos.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Utilidad para copiar fotos seleccionadas desde la galería al almacenamiento interno privado
 * de la aplicación, garantizando persistencia permanente sin requerir permisos de lectura externos.
 */
object AvatarStorageHelper {

    private const val AVATARS_DIR = "avatars"

    suspend fun copyAvatarToInternalStorage(
        context: Context,
        sourceUri: Uri,
        profileId: Int
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val avatarsDir = File(context.filesDir, AVATARS_DIR).apply {
                if (!exists()) mkdirs()
            }

            // Eliminar avatares anteriores de este perfil para no acumular archivos huérfanos
            avatarsDir.listFiles { file ->
                file.name.startsWith("avatar_${profileId}_")
            }?.forEach { it.delete() }

            val destination = File(avatarsDir, "avatar_${profileId}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            destination.absolutePath
        }.getOrNull()
    }

    fun deleteAvatarFile(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }
}
