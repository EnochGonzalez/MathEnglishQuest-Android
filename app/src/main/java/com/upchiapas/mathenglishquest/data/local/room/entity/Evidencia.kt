package com.upchiapas.mathenglishquest.data.local.room.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Foto del procedimiento de un ejercicio, guardada en el portafolio del estudiante. */
@Entity(
    tableName = "evidencias",
    indices = [
        Index(value = ["usuarioId"]),
        Index(value = ["firebaseId"], name = "index_evidencias_firebaseId"),
        Index(value = ["usuarioId", "fecha"], name = "index_evidencias_usuarioId_fecha")
    ]
)
data class Evidencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    /** Archivo de la foto, relativo a la carpeta privada de la app (por ejemplo "evidencias/u1_1730000000000.jpg"). */
    val rutaImagen: String,
    val fecha: Long,
    val dificultad: String,
    /** Operaciones del ejercicio separadas por "|" (por ejemplo "Suma|Resta"). */
    val categorias: String,
    /** El ejercicio tal como lo vio el estudiante (por ejemplo "3 + (4 × 2)"). Vacío en fotos anteriores a la versión 4. */
    val ejercicio: String,
    /** Id del documento en Firestore. null si la foto solo existe en este celular. */
    val firebaseId: String? = null,
    /** Ruta en Firebase Storage, por ejemplo "evidencias/{uid}/1730000000000.jpg". */
    val storagePath: String? = null
)
