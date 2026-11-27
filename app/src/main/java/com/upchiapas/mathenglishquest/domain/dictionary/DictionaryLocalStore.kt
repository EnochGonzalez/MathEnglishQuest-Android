package com.upchiapas.mathenglishquest.domain.dictionary

import com.upchiapas.mathenglishquest.domain.dictionary.model.TranslatedEntry
import com.upchiapas.mathenglishquest.domain.dictionary.model.WordEntry

/** Dónde se guardan en el celular las palabras buscadas, para verlas sin internet. */
interface DictionaryLocalStore {
    fun loadHistory(): List<String>
    fun saveHistory(words: List<String>)
    fun loadEntry(word: String): WordEntry?
    fun saveEntry(word: String, entry: WordEntry)
    fun removeEntry(word: String)

    /** La traducción al español de una palabra ya buscada (para verla sin internet). */
    fun loadTranslation(word: String): TranslatedEntry?
    fun saveTranslation(word: String, translation: TranslatedEntry)
}
