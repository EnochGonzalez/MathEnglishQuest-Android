package com.upchiapas.mathenglishquest.data.remote.dictionary.model

/** Fonética y URL de audio devueltos por la Free Dictionary API. */
data class PhoneticDto(
    val text: String? = null,
    val audio: String? = null
)
