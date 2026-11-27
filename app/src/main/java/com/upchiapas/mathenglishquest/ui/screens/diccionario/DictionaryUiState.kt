package com.upchiapas.mathenglishquest.ui.screens.diccionario

import com.upchiapas.mathenglishquest.domain.dictionary.model.TranslatedEntry
import com.upchiapas.mathenglishquest.domain.dictionary.model.WordEntry
import com.upchiapas.mathenglishquest.ui.screens.diccionario.model.DictionaryStatus
import com.upchiapas.mathenglishquest.ui.screens.diccionario.model.TranslationStatus

/** Estado de la pantalla del Diccionario. */
data class DictionaryUiState(
    val query: String = "",
    val status: DictionaryStatus = DictionaryStatus.IDLE,
    val entry: WordEntry? = null,
    /** true si no hubo internet y se muestra lo guardado de una búsqueda anterior. */
    val fromCache: Boolean = false,
    /** La palabra que se buscó, para mensajes como «No encontramos "x"». */
    val searchedWord: String = "",
    val serverErrorCode: Int? = null,
    val history: List<String> = emptyList(),
    /** Ruta del audio ya guardado en el celular (suena al instante); null mientras se descarga o si no hay. */
    val audioFilePath: String? = null,
    val translation: TranslatedEntry? = null,
    val translationStatus: TranslationStatus = TranslationStatus.IDLE,
    /** true = se muestra el significado en español (cuando ya está traducido). */
    val showSpanish: Boolean = true
)
