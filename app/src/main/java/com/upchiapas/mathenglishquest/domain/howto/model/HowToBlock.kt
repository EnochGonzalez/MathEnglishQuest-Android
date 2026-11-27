package com.upchiapas.mathenglishquest.domain.howto.model

/** Pieza de un procedimiento. La pantalla solo sabe dibujar estas piezas. */
sealed interface HowToBlock {
    /** Tabla en columna. [carryRow] = acarreos (arriba, en rojo). [borrowRow] = lo que se "pide prestado" en una resta. */
    data class Table(
        val rows: List<TableRow>,
        val carryRow: List<String>? = null,
        val borrowRow: List<String>? = null
    ) : HowToBlock

    data class Text(val text: String, val style: HowToTextStyle) : HowToBlock

    /**
     * La división larga como en el cuaderno: el cociente arriba, el divisor a la izquierda, el dividendo adentro
     * y debajo las restas, bajando cifras. Todo vive en una cuadrícula de columnas ([columnIsDot] dice cuáles
     * son de punto decimal, que son más angostas); la columna 0 es solo para el signo "−".
     */
    data class DivisionCasita(
        val divisor: String,
        val columnIsDot: List<Boolean>,
        val quotient: List<String>,
        val dividend: List<String>,
        /** Primera columna con ceros que se agregaron al dividendo (se dibujan atenuados); -1 si no hay. */
        val appendedFromCol: Int,
        val rows: List<DivisionRow>
    ) : HowToBlock
}
