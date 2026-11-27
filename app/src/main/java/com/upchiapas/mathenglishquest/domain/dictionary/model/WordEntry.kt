package com.upchiapas.mathenglishquest.domain.dictionary.model

/** Lo que la app muestra de una palabra del diccionario. */
data class WordEntry(
    val word: String,
    /** Cómo se pronuncia, escrito (por ejemplo "/fɔːˈtiːn/"). */
    val phonetic: String? = null,
    /** Dirección de un audio con la pronunciación; null si la API no trae ninguno. */
    val audioUrl: String? = null,
    val meanings: List<WordMeaning> = emptyList()
)
