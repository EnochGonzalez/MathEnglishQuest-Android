package com.upchiapas.mathenglishquest.domain.dictionary

import com.upchiapas.mathenglishquest.domain.dictionary.model.LookupResult
import com.upchiapas.mathenglishquest.domain.dictionary.model.TranslatedEntry
import com.upchiapas.mathenglishquest.domain.dictionary.model.WordEntry
import kotlinx.coroutines.flow.StateFlow

/** Contrato del módulo de Diccionario para desacoplar la interfaz de la fuente de datos concreta. */
interface DictionaryDataSource {
    val history: StateFlow<List<String>>
    suspend fun lookup(rawWord: String): LookupResult
    suspend fun preparePronunciation(entry: WordEntry): String?
    suspend fun warmUpTranslator()
    suspend fun translateToSpanish(query: String, entry: WordEntry): TranslatedEntry?
    fun removeFromHistory(word: String)
    fun clearHistory()
}
