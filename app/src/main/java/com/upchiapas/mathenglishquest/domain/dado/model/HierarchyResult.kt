package com.upchiapas.mathenglishquest.domain.dado.model

import com.upchiapas.mathenglishquest.data.model.ExerciseStep
import com.upchiapas.mathenglishquest.data.model.Operation

/** Resultado de evaluar una expresión respetando la jerarquía de operaciones. */
data class HierarchyResult(
    val result: Double,
    val steps: List<ExerciseStep>,
    /** Operaciones finales: una resta que daría negativo se cambia por suma cuando no se permiten negativos. */
    val operations: List<Operation>
)
