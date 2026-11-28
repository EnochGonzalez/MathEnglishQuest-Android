package com.upchiapas.mathenglishquest.ui.theme

/**
 * Clasificación estándar de ancho de ventana (Material 3) para adaptar el diseño de forma elástica
 * entre teléfonos compactos, pantallas medianas/horizontales y tablets.
 */
enum class WindowWidthClass {
    /** Teléfonos en vertical (< 600 dp). */
    COMPACT,
    /** Teléfonos en horizontal, plegables o tablets pequeñas (600 dp .. 839 dp). */
    MEDIUM,
    /** Tablets y pantallas amplias (>= 840 dp). */
    EXPANDED;

    /** Padding horizontal recomendado según el espacio disponible. */
    fun horizontalPaddingDp(): Int = when (this) {
        COMPACT -> 20
        MEDIUM -> 28
        EXPANDED -> 32
    }

    /** Cantidad sugerida de columnas para tarjetas de módulos en Inicio. */
    fun moduleColumns(): Int = when (this) {
        COMPACT -> 1
        MEDIUM, EXPANDED -> 2
    }

    companion object {
        const val MEDIUM_BREAKPOINT_DP = 600
        const val EXPANDED_BREAKPOINT_DP = 840

        fun fromWidthDp(widthDp: Int): WindowWidthClass = when {
            widthDp < MEDIUM_BREAKPOINT_DP -> COMPACT
            widthDp < EXPANDED_BREAKPOINT_DP -> MEDIUM
            else -> EXPANDED
        }
    }
}
