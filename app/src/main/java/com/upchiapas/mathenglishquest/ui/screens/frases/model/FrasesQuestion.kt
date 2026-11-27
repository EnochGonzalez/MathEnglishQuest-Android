package com.upchiapas.mathenglishquest.ui.screens.frases.model

/** Pregunta generada en el módulo de Frases. */
data class FrasesQuestion(
    val num1: Int,
    val num2: Int,
    val isAddition: Boolean,
    val options: List<String>
) {
    val result: Int = if (isAddition) num1 + num2 else num1 - num2
}
