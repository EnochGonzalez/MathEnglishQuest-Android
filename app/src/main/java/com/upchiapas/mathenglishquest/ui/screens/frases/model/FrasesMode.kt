package com.upchiapas.mathenglishquest.ui.screens.frases.model

import androidx.annotation.StringRes
import com.upchiapas.mathenglishquest.R

/** Modalidades de práctica del módulo de Frases. */
enum class FrasesMode(@StringRes val titleRes: Int) {
    SOLO_LETRAS(R.string.frases_mode_sololetras),
    NUMEROS_Y_LETRAS(R.string.frases_mode_numerosyletras),
    TODO_EN_INGLES(R.string.frases_mode_todoeningles)
}
