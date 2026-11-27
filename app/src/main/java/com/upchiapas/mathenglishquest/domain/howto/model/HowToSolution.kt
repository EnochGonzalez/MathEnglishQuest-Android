package com.upchiapas.mathenglishquest.domain.howto.model

/** El procedimiento de un paso, con el título que se muestra encima ("Paso 1: Suma — 3 + 4"). */
data class HowToSolution(
    val title: String,
    val blocks: List<HowToBlock>
)
