package com.upchiapas.mathenglishquest.ui.screens.numeros

import com.upchiapas.mathenglishquest.ui.screens.numeros.model.NumberCategory
import com.upchiapas.mathenglishquest.ui.screens.numeros.model.NumberItem

/** Estado de la pantalla de Números. */
data class NumerosUiState(
    val selectedCategory: NumberCategory = NumberCategory.BASICOS,
    val selectedDecade: Int? = null,
    val numbersList: List<NumberItem> = emptyList()
)
