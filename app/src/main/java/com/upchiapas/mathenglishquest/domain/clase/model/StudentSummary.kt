package com.upchiapas.mathenglishquest.domain.clase.model

/** Un estudiante vinculado a la clase, con su resumen de actividad. */
data class StudentSummary(
    val id: Int,
    val name: String,
    val email: String,
    val evidenceCount: Int,
    /** Momento de su última evidencia; null si todavía no ha subido ninguna. */
    val lastActivityMillis: Long?
)
