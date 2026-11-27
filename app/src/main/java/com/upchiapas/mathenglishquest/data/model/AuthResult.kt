package com.upchiapas.mathenglishquest.data.model

/** Resultado de iniciar sesión o registrarse. */
sealed interface AuthResult {
    data class Success(val user: SessionUser) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}
