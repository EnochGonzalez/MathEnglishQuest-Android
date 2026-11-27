package com.upchiapas.mathenglishquest.ui.screens.auth.registro

import com.upchiapas.mathenglishquest.data.model.AuthError
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.model.QrMessage

/** Estado del formulario de registro de estudiante. */
data class RegisterStudentUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val classCode: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val isSuccess: Boolean = false,
    val qrMessage: QrMessage? = null
)
