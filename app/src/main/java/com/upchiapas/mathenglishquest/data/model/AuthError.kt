package com.upchiapas.mathenglishquest.data.model

/** Motivos por los que puede fallar entrar o registrarse. La pantalla decide el texto. */
enum class AuthError {
    CAMPOS_VACIOS,
    NOMBRE_INCOMPLETO,
    CORREO_INVALIDO,
    PASSWORD_CORTA,
    CORREO_EXISTENTE,
    CODIGO_INEXISTENTE,
    CREDENCIALES_INCORRECTAS,
    SIN_CONEXION,
    DESCONOCIDO
}
