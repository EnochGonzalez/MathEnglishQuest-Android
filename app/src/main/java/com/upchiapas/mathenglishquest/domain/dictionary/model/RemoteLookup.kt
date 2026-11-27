package com.upchiapas.mathenglishquest.domain.dictionary.model

/** Respuesta de la API ya traducida a algo que la app entiende (sin saber de Retrofit ni de HTTP). */
sealed interface RemoteLookup {
    data class Found(val entry: WordEntry) : RemoteLookup
    /** La API respondió que esa palabra no existe. */
    data object NotFound : RemoteLookup
    /** No se pudo llegar al servidor (sin internet, tiempo agotado...). */
    data object NoConnection : RemoteLookup
    /** El servidor respondió con un error ([code] es el código HTTP, si lo hay). */
    data class ServerError(val code: Int?) : RemoteLookup
}
