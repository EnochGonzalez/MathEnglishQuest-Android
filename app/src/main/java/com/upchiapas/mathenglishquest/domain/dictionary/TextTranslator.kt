package com.upchiapas.mathenglishquest.domain.dictionary

/** Traduce del inglés al español. En la app lo hace ML Kit dentro del celular. */
interface TextTranslator {
    /** Deja listo el traductor (la primera vez baja el idioma). false si no se pudo. */
    suspend fun prepare(): Boolean
    /** El texto en español, o null si no se pudo traducir. */
    suspend fun translate(text: String): String?
}
