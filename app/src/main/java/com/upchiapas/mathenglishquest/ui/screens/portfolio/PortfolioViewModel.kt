package com.upchiapas.mathenglishquest.ui.screens.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.mathenglishquest.domain.portfolio.model.EvidenceEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.io.File

/** Portafolio del estudiante con la sesión abierta. */
class PortfolioViewModel(
    entries: Flow<List<EvidenceEntry>>,
    private val fileResolver: (EvidenceEntry) -> File
) : ViewModel() {

    private val difficultyFilter = MutableStateFlow<String?>(null)

    /** Se actualiza sola cada vez que se guarda una foto nueva o cambia el filtro. */
    val uiState: StateFlow<PortfolioUiState> = combine(entries, difficultyFilter) { list, filter ->
        PortfolioUiState.from(list, filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PortfolioUiState()
    )

    fun onDifficultyFilterSelected(difficultyName: String?) {
        difficultyFilter.value = difficultyName
    }

    fun fileFor(entry: EvidenceEntry): File = fileResolver(entry)
}
