package com.upchiapas.mathenglishquest.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.Timestamp
import com.upchiapas.mathenglishquest.data.local.prefs.SessionManager
import com.upchiapas.mathenglishquest.data.local.room.dao.EvidenciaDao
import com.upchiapas.mathenglishquest.data.local.room.dao.UsuarioDao
import com.upchiapas.mathenglishquest.data.local.room.entity.Evidencia
import com.upchiapas.mathenglishquest.data.remote.firebase.FirestoreDataSource
import com.upchiapas.mathenglishquest.data.remote.firebase.StorageDataSource
import com.upchiapas.mathenglishquest.data.remote.firebase.model.EvidenciaDoc
import com.upchiapas.mathenglishquest.domain.portfolio.PortfolioDataSource
import com.upchiapas.mathenglishquest.domain.portfolio.model.EvidenceEntry
import com.upchiapas.mathenglishquest.utils.archivos.EvidenceFiles
import com.upchiapas.mathenglishquest.utils.imagen.ImageCompressor
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Fotos del portafolio.
 *
 * Se comprimen, se suben a **Firebase Storage**, se registran en Firestore (`evidencias`) y
 * se guardan también en Room. Room es la copia que pinta la pantalla (y sirve sin internet);
 * las fotos de otros celulares se descargan a la carpeta privada la primera vez que se ven.
 */
class EvidenceRepository(
    context: Context,
    private val evidenciaDao: EvidenciaDao,
    private val usuarioDao: UsuarioDao,
    private val session: SessionManager,
    private val firestore: FirestoreDataSource,
    private val storage: StorageDataSource,
    private val mirror: UsuarioMirror,
    private val scope: CoroutineScope
) : PortfolioDataSource {

    private val appContext = context.applicationContext

    /** Evidencias ya sincronizadas, para no abrir una escucha por cada consulta de la pantalla. */
    private val uidsSincronizados = ConcurrentHashMap.newKeySet<String>()

    /** Usuarios con una cola de subida offline en curso, evitando envíos duplicados concurrentes. */
    private val usuariosSubiendoPendientes = ConcurrentHashMap.newKeySet<Int>()

    override suspend fun save(
        source: String,
        difficultyName: String,
        categories: List<String>,
        exerciseText: String
    ): Boolean {
        val userId = session.userId()
        if (userId == null) {
            Log.e(TAG, "No hay una cuenta con sesión abierta: las evidencias solo se guardan para estudiantes con cuenta")
            return false
        }
        val usuario = usuarioDao.buscarPorId(userId)
        val uri = Uri.parse(source)

        val now = System.currentTimeMillis()
        val relativeName = "$EVIDENCE_DIR/u${userId}_$now.jpg"
        val file = File(appContext.filesDir, relativeName)

        if (!ImageCompressor.compressToFile(appContext, uri, file)) {
            Log.e(TAG, "La foto no se pudo comprimir ($source). Mira el mensaje anterior de ImageCompressor.")
            return false
        }

        // Sin UID todavía no hay nube (cuenta vieja de Room): se guarda solo en el teléfono.
        val uid = usuario?.firebaseUid
        val claseId = usuario?.claseId
        var firebaseId: String? = null
        var storagePath: String? = null

        if (uid != null && claseId != null) {
            try {
                storagePath = storage.subirEvidencia(uid, file, "$now.jpg")
                firebaseId = firestore.guardarEvidencia(
                    claseId,
                    EvidenciaDoc(
                        uid = uid,
                        claseId = claseId,
                        rutaStorage = storagePath,
                        fecha = Timestamp(now / 1000, 0),
                        dificultad = difficultyName,
                        categorias = categories.joinToString(SEPARATOR),
                        ejercicio = exerciseText
                    )
                )
                firestore.registrarEvidenciaEnPerfil(uid, now)
                mirror.registrarEvidenciaLocal(uid, now)
            } catch (e: Exception) {
                // La foto NO se pierde: queda guardada en el teléfono y se puede volver a subir.
                Log.w(TAG, "No se pudo subir la foto a Firebase: ${e.javaClass.simpleName}: ${e.message}")
                firebaseId = null
                storagePath = null
            }
        }

        return try {
            evidenciaDao.insertar(
                Evidencia(
                    usuarioId = userId,
                    rutaImagen = relativeName,
                    fecha = now,
                    dificultad = difficultyName,
                    categorias = categories.joinToString(SEPARATOR),
                    ejercicio = exerciseText,
                    firebaseId = firebaseId,
                    storagePath = storagePath
                )
            )
            EvidenceFiles.deleteTemp(appContext, uri)
            true
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo registrar la foto en la base de datos: ${e.javaClass.simpleName}: ${e.message}")
            file.delete()
            false
        }
    }

    /** Evidencias del usuario con sesión abierta, de la más reciente a la más antigua. */
    override fun observeMine(): Flow<List<EvidenceEntry>> {
        val userId = session.userId() ?: return emptyFlow()
        return observeFor(userId)
    }

    /** Evidencias de un usuario concreto (el maestro las usa para ver el portafolio de sus estudiantes). */
    override fun observeFor(userId: Int): Flow<List<EvidenceEntry>> {
        scope.launch {
            sincronizarPendientes(userId)
            iniciarSincronizacion(userId)
        }
        return evidenciaDao.observarPorUsuario(userId).map { list -> list.map { it.toEntry() } }
    }

    override fun fileFor(entry: EvidenceEntry): File = File(appContext.filesDir, entry.imageFileName)

    /** Reintenta subir en segundo plano las evidencias guardadas sin internet del usuario actual. */
    override fun syncPending() {
        val userId = session.userId() ?: return
        scope.launch { sincronizarPendientes(userId) }
    }

    /**
     * Reintenta subir evidencias locales que quedaron con `firebaseId == null` (por ejemplo al guardar sin internet).
     * Si vuelve a fallar la red, se detiene limpiamente y reintentará en la siguiente apertura.
     */
    private suspend fun sincronizarPendientes(userId: Int) {
        if (!usuariosSubiendoPendientes.add(userId)) return
        try {
            val usuario = usuarioDao.buscarPorId(userId) ?: return
            val uid = usuario.firebaseUid ?: return
            val claseId = usuario.claseId ?: return
            val pendientes = evidenciaDao.buscarPendientesPorUsuario(userId)
            for (pendiente in pendientes) {
                val file = File(appContext.filesDir, pendiente.rutaImagen)
                if (!file.exists()) continue
                try {
                    val storagePath = storage.subirEvidencia(uid, file, "${pendiente.fecha}.jpg")
                    val firebaseId = firestore.guardarEvidencia(
                        claseId,
                        EvidenciaDoc(
                            uid = uid,
                            claseId = claseId,
                            rutaStorage = storagePath,
                            fecha = Timestamp(pendiente.fecha / 1000, 0),
                            dificultad = pendiente.dificultad,
                            categorias = pendiente.categorias,
                            ejercicio = pendiente.ejercicio
                        )
                    )
                    firestore.registrarEvidenciaEnPerfil(uid, pendiente.fecha)
                    mirror.registrarEvidenciaLocal(uid, pendiente.fecha)
                    evidenciaDao.actualizar(pendiente.copy(firebaseId = firebaseId, storagePath = storagePath))
                } catch (e: Exception) {
                    Log.w(TAG, "Reintento offline detenido para evidencia ${pendiente.id}: ${e.message}")
                    break
                }
            }
        } finally {
            usuariosSubiendoPendientes.remove(userId)
        }
    }

    /**
     * Escucha las evidencias de la clase y las copia a Room, descargando las fotos que falten.
     * Así el maestro ve las fotos que el estudiante subió desde su celular.
     */
    private suspend fun iniciarSincronizacion(userId: Int) {
        val usuario = usuarioDao.buscarPorId(userId) ?: return
        val uid = usuario.firebaseUid ?: return
        val claseId = usuario.claseId ?: return
        if (!uidsSincronizados.add(uid)) return

        scope.launch {
            firestore.observarEvidencias(claseId, uid)
                .catch { error ->
                    Log.w(TAG, "No se pudieron sincronizar las evidencias de $uid: ${error.message}")
                    uidsSincronizados.remove(uid)
                }
                .collect { docs ->
                    docs.forEach { doc -> guardarDesdeNube(doc) }
                }
        }
    }

    private suspend fun guardarDesdeNube(doc: EvidenciaDoc) {
        val usuario = usuarioDao.buscarPorFirebaseUid(doc.uid) ?: return
        val fecha = doc.fecha?.toDate()?.time ?: System.currentTimeMillis()
        val relativeName = "$EVIDENCE_DIR/u${usuario.id}_$fecha.jpg"

        val existente = evidenciaDao.buscarPorFirebaseId(doc.id)
        val fila = if (existente == null) {
            val nueva = Evidencia(
                usuarioId = usuario.id,
                rutaImagen = relativeName,
                fecha = fecha,
                dificultad = doc.dificultad,
                categorias = doc.categorias,
                ejercicio = doc.ejercicio,
                firebaseId = doc.id,
                storagePath = doc.rutaStorage
            )
            val id = evidenciaDao.insertar(nueva)
            nueva.copy(id = id.toInt())
        } else {
            existente
        }

        // La foto se descarga una sola vez; después se reutiliza la del teléfono.
        val archivo = File(appContext.filesDir, fila.rutaImagen)
        if (!archivo.exists() && doc.rutaStorage.isNotBlank()) {
            if (storage.descargar(doc.rutaStorage, archivo)) {
                // Tocar la fila hace que Room avise a la pantalla y la foto aparezca.
                evidenciaDao.actualizar(fila)
            }
        }
    }

    private fun Evidencia.toEntry() = EvidenceEntry(
        id = id,
        imageFileName = rutaImagen,
        dateMillis = fecha,
        difficulty = dificultad,
        categories = categorias.split(SEPARATOR).filter { it.isNotBlank() },
        exercise = ejercicio
    )

    private companion object {
        const val TAG = "EvidenceRepository"
        const val EVIDENCE_DIR = "evidencias"
        const val SEPARATOR = "|"
    }
}
