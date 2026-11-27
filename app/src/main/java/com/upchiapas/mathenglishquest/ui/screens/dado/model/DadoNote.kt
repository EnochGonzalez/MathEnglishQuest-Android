package com.upchiapas.mathenglishquest.ui.screens.dado.model

/** Texto pequeño debajo de la ecuación. La pantalla decide las palabras exactas. */
sealed interface DadoNote {
    data object None : DadoNote
    data object Hierarchy : DadoNote
    data class ChainStep(val current: Int, val total: Int) : DadoNote
    data class ChainDone(val finalResult: String) : DadoNote
}
