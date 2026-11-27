package com.upchiapas.mathenglishquest.domain.howto.model

/** Una fila de una tabla de operaciones en columna. [cells] tiene un texto por columna ("" = vacío). */
data class TableRow(
    /** Símbolo de la fila: "", "+", "-" o "×". */
    val op: String,
    val cells: List<String>,
    /** Raya arriba de la fila (la raya de la suma). */
    val hasLine: Boolean = false,
    /** Fila del resultado (se pinta en azul). */
    val isResult: Boolean = false
)
