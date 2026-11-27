package com.upchiapas.mathenglishquest.ui.screens.numeros.model

import androidx.annotation.StringRes
import com.upchiapas.mathenglishquest.R

/** Categoría de números en inglés para filtrar la lista. */
enum class NumberCategory(@StringRes val titleRes: Int) {
    BASICOS(R.string.category_basicos),
    DECENAS(R.string.category_decenas),
    CENTENAS(R.string.category_centenas),
    MILES(R.string.category_miles)
}
