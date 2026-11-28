package com.upchiapas.mathenglishquest.domain.portfolio

import com.upchiapas.mathenglishquest.domain.dado.EvidenceSaver
import com.upchiapas.mathenglishquest.domain.portfolio.model.EvidenceEntry
import java.io.File
import kotlinx.coroutines.flow.Flow

/** Contrato del portafolio de evidencias (lectura local/nube, archivos y sincronización offline). */
interface PortfolioDataSource : EvidenceSaver {
    fun observeMine(): Flow<List<EvidenceEntry>>
    fun observeFor(userId: Int): Flow<List<EvidenceEntry>>
    fun fileFor(entry: EvidenceEntry): File
    fun syncPending()
}
