package com.upchiapas.mathenglishquest.domain.auth

import com.upchiapas.mathenglishquest.data.model.AuthResult
import com.upchiapas.mathenglishquest.data.model.SessionUser

/** Contrato de autenticación y sesión desacoplado de Firebase/Room para escalar y probar fácilmente. */
interface AuthDataSource {
    suspend fun hasValidSession(): Boolean
    suspend fun currentUser(): SessionUser?
    fun continueAsGuest()
    fun logout()
    suspend fun login(email: String, password: String): AuthResult
    suspend fun registerStudent(name: String, email: String, password: String, classCode: String): AuthResult
    suspend fun registerTeacher(name: String, email: String, password: String): AuthResult
}
