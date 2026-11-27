package com.upchiapas.mathenglishquest.domain.howto.model

/** Una fila de la casita (un producto que se resta, o el número que queda al bajar una cifra). */
data class DivisionRow(
    val cells: List<String>,
    /** Raya debajo de la fila, de la columna [underlineFromCol] a la [underlineToCol]; -1 = sin raya. */
    val underlineFromCol: Int = -1,
    val underlineToCol: Int = -1
)
