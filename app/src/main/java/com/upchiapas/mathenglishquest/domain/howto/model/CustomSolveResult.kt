package com.upchiapas.mathenglishquest.domain.howto.model

/** Resultado de la calculadora "¿Quieres resolver otra operación?". */
sealed interface CustomSolveResult {
    data class Success(val solution: HowToSolution) : CustomSolveResult
    data class Failure(val message: String) : CustomSolveResult
}
