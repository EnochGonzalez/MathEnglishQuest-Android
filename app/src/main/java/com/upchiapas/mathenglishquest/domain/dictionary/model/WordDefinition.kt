package com.upchiapas.mathenglishquest.domain.dictionary.model

/** Una definición de una palabra, con un ejemplo si la API lo trae. */
data class WordDefinition(
    val text: String,
    val example: String? = null
)
