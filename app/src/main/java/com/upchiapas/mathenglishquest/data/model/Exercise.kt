package com.upchiapas.mathenglishquest.data.model

/** Un ejercicio: términos y operaciones entre ellos. Siempre hay una operación menos que términos. */
data class Exercise(
    val terms: List<Int>,
    val operations: List<Operation>
)
