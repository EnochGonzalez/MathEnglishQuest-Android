package com.upchiapas.mathenglishquest.data.model

/** Usuario con sesión abierta, tal como lo necesita la interfaz. */
data class SessionUser(
    val name: String,
    val role: UserRole,
    val email: String?,
    val classCode: String?
) {
    val firstName: String get() = name.trim().substringBefore(' ')
}
