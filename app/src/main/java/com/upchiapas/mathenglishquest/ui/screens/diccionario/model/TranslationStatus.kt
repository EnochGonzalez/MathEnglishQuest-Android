package com.upchiapas.mathenglishquest.ui.screens.diccionario.model

/** Cómo va la traducción al español de la palabra que se muestra. */
enum class TranslationStatus {
    IDLE,
    LOADING,
    DONE,
    /** No se pudo traducir (por ejemplo, sin internet la primera vez, cuando todavía falta bajar el idioma). */
    UNAVAILABLE
}
