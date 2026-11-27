package com.upchiapas.mathenglishquest.domain.portfolio.model

/** Evidencias de un mismo día. [dayStartMillis] es la medianoche de ese día. */
data class DayGroup(
    val dayStartMillis: Long,
    val entries: List<EvidenceEntry>
)
