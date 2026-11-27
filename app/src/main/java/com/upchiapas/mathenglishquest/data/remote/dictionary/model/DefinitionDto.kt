package com.upchiapas.mathenglishquest.data.remote.dictionary.model

/** Definición individual con ejemplo opcional devuelta por la Free Dictionary API. */
data class DefinitionDto(
    val definition: String? = null,
    val example: String? = null
)
