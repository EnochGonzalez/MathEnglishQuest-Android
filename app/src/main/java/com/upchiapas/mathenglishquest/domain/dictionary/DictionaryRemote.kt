package com.upchiapas.mathenglishquest.domain.dictionary

import com.upchiapas.mathenglishquest.domain.dictionary.model.RemoteLookup

/** Quien sabe preguntarle una palabra a la API externa. */
interface DictionaryRemote {
    suspend fun lookup(word: String): RemoteLookup
}
