package com.upchiapas.mathenglishquest.data.local.files

import android.content.Context
import android.util.Log
import com.upchiapas.mathenglishquest.domain.dictionary.PronunciationCache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest

/**
 * Guarda en una carpeta de la app los audios de pronunciación que manda el diccionario.
 * Aplica poda LRU acotada por cantidad de archivos y tamaño total para que el caché no crezca sin límite.
 */
class PronunciationFileCache internal constructor(
    private val directory: File,
    private val httpClient: OkHttpClient,
    private val maxFiles: Int = DEFAULT_MAX_FILES,
    private val maxBytes: Long = DEFAULT_MAX_BYTES
) : PronunciationCache {

    constructor(
        context: Context,
        httpClient: OkHttpClient,
        maxFiles: Int = DEFAULT_MAX_FILES,
        maxBytes: Long = DEFAULT_MAX_BYTES
    ) : this(
        directory = File(context.applicationContext.filesDir, "pronunciaciones"),
        httpClient = httpClient,
        maxFiles = maxFiles,
        maxBytes = maxBytes
    )

    override fun cachedPath(url: String): String? {
        val file = fileFor(url).takeIf { it.exists() && it.length() > 0 } ?: return null
        // Actualiza la fecha de acceso para política LRU al podar archivos antiguos
        file.setLastModified(System.currentTimeMillis())
        return file.absolutePath
    }

    override suspend fun download(url: String): String? = withContext(Dispatchers.IO) {
        val target = fileFor(url)
        val temp = File(target.parentFile, target.name + ".tmp")
        try {
            directory.mkdirs()
            val request = Request.Builder().url(url).build()
            httpClient.newCall(request).execute().use { response ->
                val body = response.body
                if (!response.isSuccessful || body == null) {
                    Log.w(TAG, "No se pudo bajar el audio ($url): HTTP ${response.code}")
                    return@withContext null
                }
                body.byteStream().use { input -> temp.outputStream().use { output -> input.copyTo(output) } }
            }
            if (temp.length() == 0L) {
                temp.delete()
                return@withContext null
            }
            // Se escribe a un archivo temporal y se renombra: nunca queda un audio a medias
            if (!temp.renameTo(target)) {
                temp.delete()
                return@withContext null
            }
            target.setLastModified(System.currentTimeMillis())
            trimCache(protectedFile = target)
            Log.d(TAG, "Audio guardado: ${target.name} (${target.length()} bytes)")
            target.absolutePath
        } catch (e: CancellationException) {
            temp.delete()
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Falló la descarga del audio ($url): ${e.javaClass.simpleName}: ${e.message}")
            temp.delete()
            null
        }
    }

    /** Elimina los audios menos recientes cuando el caché excede [maxFiles] o [maxBytes]. */
    internal fun trimCache(protectedFile: File? = null) {
        val files = directory.listFiles { file -> file.isFile && file.name.endsWith(".mp3") }
            ?.sortedBy { it.lastModified() }
            ?.toMutableList()
            ?: return

        var totalBytes = files.sumOf { it.length() }
        val iterator = files.iterator()
        while (iterator.hasNext() && (files.size > maxFiles || totalBytes > maxBytes)) {
            val candidate = iterator.next()
            if (protectedFile != null && candidate.absolutePath == protectedFile.absolutePath) continue
            val size = candidate.length()
            if (candidate.delete()) {
                totalBytes -= size
                iterator.remove()
            }
        }
    }

    /** El nombre del archivo sale de la dirección (así no hay caracteres raros ni choques). */
    internal fun fileFor(url: String): File {
        val hash = MessageDigest.getInstance("SHA-256").digest(url.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return File(directory, "$hash.mp3")
    }

    private companion object {
        const val TAG = "PronunciationCache"
        const val DEFAULT_MAX_FILES = 60
        const val DEFAULT_MAX_BYTES = 20L * 1024L * 1024L
    }
}
