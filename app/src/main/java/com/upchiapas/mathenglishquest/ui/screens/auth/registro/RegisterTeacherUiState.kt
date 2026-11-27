package com.upchiapas.mathenglishquest.ui.screens.auth.registro

import com.upchiapas.mathenglishquest.data.model.AuthError

/** Estado del formulario de registro de maestro. */
data class RegisterTeacherUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    /** Código de clase generado; cuando deja de ser null, se muestra la pantalla "¡Listo!". */
    val generatedCode: String? = null
)
