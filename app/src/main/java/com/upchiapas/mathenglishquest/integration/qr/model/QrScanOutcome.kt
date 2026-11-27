package com.upchiapas.mathenglishquest.integration.qr.model

/** Cómo terminó un escaneo. */
sealed interface QrScanOutcome {
    /** Se leyó un QR. [rawValue] es el texto que traía. */
    data class Scanned(val rawValue: String?) : QrScanOutcome

    /** La persona cerró el lector sin escanear nada. */
    data object Canceled : QrScanOutcome

    /** No se pudo abrir o usar el lector (por ejemplo, Google Play Services no está disponible). */
    data class Failed(val message: String?) : QrScanOutcome
}
