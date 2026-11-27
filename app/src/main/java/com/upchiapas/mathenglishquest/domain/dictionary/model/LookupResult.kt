package com.upchiapas.mathenglishquest.domain.dictionary.model

/** Resultado de una búsqueda tal como lo necesita la pantalla. */
sealed interface LookupResult {
    /** [fromCache] = true si no hubo internet y se mostró lo guardado de una búsqueda anterior. */
    data class Success(val entry: WordEntry, val fromCache: Boolean) : LookupResult
    data object InvalidInput : LookupResult
    data object NotFound : LookupResult
    data object NoConnection : LookupResult
    data class ServerError(val code: Int?) : LookupResult
}
