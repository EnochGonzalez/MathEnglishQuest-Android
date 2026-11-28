package com.upchiapas.mathenglishquest.di

import com.upchiapas.mathenglishquest.domain.auth.AuthDataSource
import com.upchiapas.mathenglishquest.domain.clase.ClassDataSource
import com.upchiapas.mathenglishquest.domain.dado.DadoProgressStore
import com.upchiapas.mathenglishquest.domain.dictionary.DictionaryDataSource
import com.upchiapas.mathenglishquest.domain.portfolio.PortfolioDataSource
import com.upchiapas.mathenglishquest.utils.audio.TextToSpeechHelper

/** Contrato central de dependencias de la app para permitir intercambiar fuentes en pruebas o nuevos entornos. */
interface AppDependencies {
    val authRepository: AuthDataSource
    val dadoProgressRepository: DadoProgressStore
    val evidenceRepository: PortfolioDataSource
    val classRepository: ClassDataSource
    val dictionaryRepository: DictionaryDataSource
    val textToSpeech: TextToSpeechHelper
}
