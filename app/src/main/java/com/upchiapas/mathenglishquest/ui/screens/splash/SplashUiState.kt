package com.upchiapas.mathenglishquest.ui.screens.splash

import com.upchiapas.mathenglishquest.ui.screens.splash.model.SplashDestination

/** Estado de la pantalla de carga inicial. */
data class SplashUiState(
    /** null mientras carga; al terminar indica a qué pantalla ir. */
    val destination: SplashDestination? = null
)
