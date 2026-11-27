package com.upchiapas.mathenglishquest.data.model

/** Un paso del procedimiento: a (op) b = result. */
data class ExerciseStep(
    val a: Double,
    val operation: Operation,
    val b: Double,
    val result: Double
)
