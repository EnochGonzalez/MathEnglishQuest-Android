package com.upchiapas.mathenglishquest.domain.dictionary

/** Guarda en el celular el audio de pronunciación para que suene al instante y sin internet. */
interface PronunciationCache {
    /** Ruta del archivo si ese audio ya está guardado; null si no. */
    fun cachedPath(url: String): String?
    /** Descarga y guarda el audio. Devuelve la ruta del archivo, o null si no se pudo. */
    suspend fun download(url: String): String?
}
