package com.upchiapas.mathenglishquest.ui.screens.auth.login

import com.upchiapas.mathenglishquest.data.model.AuthError

/** Estado de la pantalla de inicio de sesión. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val isSuccess: Boolean = false
)
