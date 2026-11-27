package com.upchiapas.mathenglishquest.domain.howto.model

/** Estilo visual de un bloque de texto dentro de un procedimiento paso a paso. */
enum class HowToTextStyle {
    /** Una frase del paso a paso, alineada a la izquierda ("En 22, el 5 cabe 4 veces..."). */
    STEP,
    /** Texto pequeño que explica un paso. */
    LABEL,
    /** Aclaración centrada (signos, decimales, redondeo). */
    NOTE,
    /** "Resultado: ..." */
    RESULT
}
