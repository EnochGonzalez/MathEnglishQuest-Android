package com.upchiapas.mathenglishquest.domain.dictionary.model

/** Un significado de la palabra según su categoría gramatical (sustantivo, verbo...). */
data class WordMeaning(
    val partOfSpeech: String,
    val definitions: List<WordDefinition>
)
