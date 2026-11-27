package com.upchiapas.mathenglishquest.domain.portfolio.model

/** Una evidencia del portafolio. [imageFileName] es relativo a la carpeta privada de la app. */
data class EvidenceEntry(
    val id: Int,
    val imageFileName: String,
    val dateMillis: Long,
    val difficulty: String,
    val categories: List<String>,
    /** El ejercicio tal como lo vio el estudiante (por ejemplo "3 + (4 × 2)"). Vacío en fotos antiguas. */
    val exercise: String = ""
)
