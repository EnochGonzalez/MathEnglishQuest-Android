package com.upchiapas.mathenglishquest.ui.screens.dado.model

import com.upchiapas.mathenglishquest.data.model.Difficulty
import com.upchiapas.mathenglishquest.domain.howto.model.HowToSolution

/** Ventanas emergentes del módulo del Dado. */
sealed interface DadoDialog {
    data class RushWarning(val level: Difficulty, val effective: Difficulty) : DadoDialog
    data class GameOver(val hadProgressedBeyondEasy: Boolean) : DadoDialog
    /** El procedimiento de cada paso del ejercicio que se acaba de responder. */
    data class HowTo(val solutions: List<HowToSolution>) : DadoDialog
}
