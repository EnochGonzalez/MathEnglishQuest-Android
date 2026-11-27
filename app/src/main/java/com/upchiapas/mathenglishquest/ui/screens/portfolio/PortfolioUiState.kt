package com.upchiapas.mathenglishquest.ui.screens.portfolio

import com.upchiapas.mathenglishquest.domain.portfolio.PortfolioFilter
import com.upchiapas.mathenglishquest.domain.portfolio.PortfolioGrouping
import com.upchiapas.mathenglishquest.domain.portfolio.model.DayGroup
import com.upchiapas.mathenglishquest.domain.portfolio.model.EvidenceEntry

/** Estado del portafolio de evidencias. */
data class PortfolioUiState(
    /** Evidencias ya filtradas y agrupadas por día (la más reciente primero). */
    val groups: List<DayGroup> = emptyList(),
    /** Dificultad elegida en los filtros; null = todas. */
    val difficultyFilter: String? = null,
    /** Total de evidencias sin filtrar (para distinguir "no hay nada" de "no hay nada con este filtro"). */
    val totalCount: Int = 0,
    val isLoading: Boolean = true
) {
    companion object {
        fun from(entries: List<EvidenceEntry>, difficultyFilter: String?) = PortfolioUiState(
            groups = PortfolioGrouping.groupByDay(PortfolioFilter.byDifficulty(entries, difficultyFilter)),
            difficultyFilter = difficultyFilter,
            totalCount = entries.size,
            isLoading = false
        )
    }
}
