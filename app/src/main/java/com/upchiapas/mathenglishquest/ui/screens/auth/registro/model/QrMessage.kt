package com.upchiapas.mathenglishquest.ui.screens.auth.registro.model

/** Qué pasó con el último escaneo de QR, para avisárselo a la persona. */
enum class QrMessage {
    /** Se leyó el QR de una clase y el código ya está escrito. */
    SCANNED,
    /** El QR no era de una clase de la app. */
    INVALID,
    /** No se pudo abrir el lector de QR. */
    FAILED
}
