package com.upchiapas.mathenglishquest.ui.screens.frases

import com.upchiapas.mathenglishquest.ui.screens.frases.model.FrasesMode
import com.upchiapas.mathenglishquest.ui.screens.frases.model.FrasesQuestion
import com.upchiapas.mathenglishquest.ui.util.UiText

/** Estado de la pantalla de Frases. */
data class FrasesUiState(
    val activeMode: FrasesMode = FrasesMode.SOLO_LETRAS,
    val currentQuestion: FrasesQuestion? = null,
    val attemptCount: Int = 1,
    val showVoiceModal: Boolean = false,
    val showResultModal: Boolean = false,
    val resultModalAnswer: String = "",
    val selectedOption: String? = null,
    val correctOption: String? = null,
    val isAnswered: Boolean = false,
    val voiceInlineMessage: UiText? = null,
    val speechToSpeak: UiText? = null
)
