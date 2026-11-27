package com.upchiapas.mathenglishquest.ui.screens.diccionario.model

/** Estado de la búsqueda actual en el diccionario. */
enum class DictionaryStatus {
    /** Todavía no se ha buscado nada. */
    IDLE,
    LOADING,
    SUCCESS,
    NOT_FOUND,
    /** Lo escrito no parece una palabra en inglés. */
    INVALID,
    NO_CONNECTION,
    SERVER_ERROR
}
