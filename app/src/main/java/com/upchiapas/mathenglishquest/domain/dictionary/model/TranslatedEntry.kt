package com.upchiapas.mathenglishquest.domain.dictionary.model

/** La palabra y sus significados ya traducidos al español. [word] es la traducción de la palabra. */
data class TranslatedEntry(
    val word: String,
    val meanings: List<WordMeaning>
)
