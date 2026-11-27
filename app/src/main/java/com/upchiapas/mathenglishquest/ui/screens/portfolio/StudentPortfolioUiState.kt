package com.upchiapas.mathenglishquest.ui.screens.portfolio

/** Estado de la vista de portafolio de un estudiante (solo lectura desde el panel del maestro). */
data class StudentPortfolioUiState(
    val studentName: String? = null,
    /** true si ese estudiante no es de la clase del maestro con la sesión abierta. */
    val accessDenied: Boolean = false,
    val portfolio: PortfolioUiState = PortfolioUiState()
)
