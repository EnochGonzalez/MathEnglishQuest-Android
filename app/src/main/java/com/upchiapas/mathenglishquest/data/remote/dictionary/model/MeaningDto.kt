package com.upchiapas.mathenglishquest.data.remote.dictionary.model

/** Significado agrupado por categoría gramatical devuelto por la Free Dictionary API. */
data class MeaningDto(
    val partOfSpeech: String? = null,
    val definitions: List<DefinitionDto>? = null
)
