package com.upchiapas.mathenglishquest.data.local.room.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["correo"], unique = true),
        Index(value = ["claseId"], name = "index_usuarios_claseId"),
        Index(value = ["firebaseUid"], name = "index_usuarios_firebaseUid")
    ]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombreCompleto: String,
    val correo: String,        // siempre en minúsculas
    val passwordHash: String,  // "algoritmo$iteraciones$sal$hash". Nunca se guarda la contraseña en texto plano
    val rol: String,           // "estudiante" o "maestro" (ver UserRole.dbValue)
    val claseId: String? = null, // maestro: su código de clase; estudiante: el código al que se unió
    /** UID de Firebase Auth. null en las cuentas viejas, creadas antes de migrar a Firebase. */
    val firebaseUid: String? = null,
    /** Total de evidencias según la nube (lo mantiene Firestore con `increment`). */
    val totalEvidencias: Int = 0,
    /** Fecha de la última evidencia, o null si nunca ha subido ninguna. */
    val ultimaEvidencia: Long? = null
)
