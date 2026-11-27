package com.upchiapas.mathenglishquest.ui.screens.clase

import com.upchiapas.mathenglishquest.domain.clase.model.RosterOrder
import com.upchiapas.mathenglishquest.domain.clase.model.StudentSummary

/** Estado de la pantalla Mi Clase (panel del maestro). */
data class ClassUiState(
    /** null = quien entró no es maestro, o todavía no se sabe (mira [isLoading]). */
    val classCode: String? = null,
    /** Estudiantes ya buscados y ordenados. */
    val students: List<StudentSummary> = emptyList(),
    /** Total de estudiantes de la clase, sin filtrar. */
    val totalStudents: Int = 0,
    val query: String = "",
    val order: RosterOrder = RosterOrder.NOMBRE,
    val isLoading: Boolean = true
)
