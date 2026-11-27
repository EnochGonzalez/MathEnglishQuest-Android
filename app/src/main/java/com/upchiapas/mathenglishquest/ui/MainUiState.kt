package com.upchiapas.mathenglishquest.ui

import com.upchiapas.mathenglishquest.data.model.UserRole

/** Estado global de sesión para adaptar la navegación inferior al rol activo. */
data class MainUiState(
    val role: UserRole = UserRole.INVITADO
)
