package com.upchiapas.mathenglishquest.ui

import com.upchiapas.mathenglishquest.data.local.files.PronunciationFileCache
import com.upchiapas.mathenglishquest.data.model.AuthError
import com.upchiapas.mathenglishquest.data.model.AuthResult
import com.upchiapas.mathenglishquest.data.model.DadoProgress
import com.upchiapas.mathenglishquest.data.model.GameMode
import com.upchiapas.mathenglishquest.data.model.SessionUser
import com.upchiapas.mathenglishquest.data.model.UserRole
import com.upchiapas.mathenglishquest.data.remote.dictionary.DictionaryClient
import com.upchiapas.mathenglishquest.data.remote.firebase.FirestoreDataSource
import com.upchiapas.mathenglishquest.domain.auth.AuthDataSource
import com.upchiapas.mathenglishquest.domain.dado.DadoProgressStore
import com.upchiapas.mathenglishquest.domain.portfolio.PortfolioDataSource
import com.upchiapas.mathenglishquest.domain.portfolio.model.EvidenceEntry
import com.upchiapas.mathenglishquest.ui.screens.auth.login.LoginViewModel
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterStudentViewModel
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterTeacherViewModel
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.model.QrMessage
import com.upchiapas.mathenglishquest.ui.theme.WindowWidthClass
import com.upchiapas.mathenglishquest.utils.imagen.BitmapLoader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

/**
 * Pruebas de elasticidad (UI adaptativa, caché LRU acotada, red resiliente) y escalabilidad
 * (contratos desacoplados en dominio, ViewModels probables sin Firebase/Room y límites en Firestore).
 */
class ElasticityScalabilityTest {

    // ---------- Elasticidad de UI (breakpoints adaptativos) ----------

    @Test
    fun windowWidthClass_clasificaCompactMediumYExpanded() {
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidthDp(360))
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidthDp(599))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidthDp(600))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidthDp(839))
        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidthDp(840))
        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidthDp(1280))
    }

    @Test
    fun windowWidthClass_adaptaColumnasYPadding() {
        assertEquals(1, WindowWidthClass.COMPACT.moduleColumns())
        assertEquals(2, WindowWidthClass.MEDIUM.moduleColumns())
        assertEquals(2, WindowWidthClass.EXPANDED.moduleColumns())

        assertTrue(WindowWidthClass.COMPACT.horizontalPaddingDp() < WindowWidthClass.MEDIUM.horizontalPaddingDp())
        assertTrue(WindowWidthClass.MEDIUM.horizontalPaddingDp() < WindowWidthClass.EXPANDED.horizontalPaddingDp())
    }

    // ---------- Elasticidad de recursos (caché LRU de pronunciaciones y clave de Bitmaps) ----------

    @Test
    fun pronunciationCache_podaArchivosMasAntiguosAlSuperarLimite() {
        val tempDir = createTempDirectory("meq_audio_cache_test").toFile()
        try {
            val cache = PronunciationFileCache(
                directory = tempDir,
                httpClient = OkHttpClient(),
                maxFiles = 2,
                maxBytes = 1024L * 1024L
            )
            val f1 = cache.fileFor("https://example.com/a.mp3").apply { writeBytes(ByteArray(100)); setLastModified(1_000L) }
            val f2 = cache.fileFor("https://example.com/b.mp3").apply { writeBytes(ByteArray(100)); setLastModified(2_000L) }
            val f3 = cache.fileFor("https://example.com/c.mp3").apply { writeBytes(ByteArray(100)); setLastModified(3_000L) }

            cache.trimCache(protectedFile = f3)

            assertFalse("El archivo más antiguo debe eliminarse por LRU", f1.exists())
            assertTrue(f2.exists())
            assertTrue(f3.exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun pronunciationCache_podaPorLimiteDeBytesYRespetaUltimoAcceso() {
        val tempDir = createTempDirectory("meq_audio_bytes_test").toFile()
        try {
            val cache = PronunciationFileCache(
                directory = tempDir,
                httpClient = OkHttpClient(),
                maxFiles = 10,
                maxBytes = 250L
            )
            val urlA = "https://example.com/old.mp3"
            val urlB = "https://example.com/mid.mp3"
            val urlC = "https://example.com/new.mp3"
            val fA = cache.fileFor(urlA).apply { writeBytes(ByteArray(100)); setLastModified(1_000L) }
            val fB = cache.fileFor(urlB).apply { writeBytes(ByteArray(100)); setLastModified(2_000L) }
            val fC = cache.fileFor(urlC).apply { writeBytes(ByteArray(100)); setLastModified(3_000L) }

            // Al consultar urlA, se marca como reciente (LRU), así que urlB pasa a ser la más vieja
            assertNotNull(cache.cachedPath(urlA))
            cache.trimCache(protectedFile = fC)

            assertTrue("El archivo consultado recientemente debe conservarse", fA.exists())
            assertFalse("El menos usado recientemente debe eliminarse al superar maxBytes", fB.exists())
            assertTrue(fC.exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun bitmapLoader_claveDeCacheCambiaConResolucionOTamano() {
        val tempFile = createTempDirectory("meq_bmp_key_test").toFile().resolve("img.jpg")
        try {
            tempFile.writeBytes(ByteArray(64))
            val keySmall = BitmapLoader.buildCacheKey(tempFile, 400)
            val keyLarge = BitmapLoader.buildCacheKey(tempFile, 1280)
            assertNotEquals(keySmall, keyLarge)

            tempFile.writeBytes(ByteArray(128))
            val keyUpdated = BitmapLoader.buildCacheKey(tempFile, 400)
            assertNotEquals(keySmall, keyUpdated)
        } finally {
            tempFile.parentFile?.deleteRecursively()
        }
    }

    // ---------- Elasticidad de red y límites defensivos en Firestore ----------

    @Test
    fun redYFirestore_configuranResilienciaYLimitesDefensivos() {
        assertTrue(DictionaryClient.httpClient.retryOnConnectionFailure)
        assertTrue(FirestoreDataSource.DEFAULT_CLASS_LIMIT > 0L)
        assertTrue(FirestoreDataSource.DEFAULT_EVIDENCE_LIMIT > 0L)
    }

    // ---------- Escalabilidad arquitectónica: ViewModels desacoplados con FakeAuthDataSource ----------

    @Test
    fun authViewModels_funcionanConContratoDesacopladoSinFirebaseNiRoom() {
        val fakeAuth = FakeAuthDataSource()

        val loginVm = LoginViewModel(fakeAuth)
        loginVm.onEmailChange("alumno@upchiapas.edu.mx")
        loginVm.onPasswordChange("123456")
        assertEquals("alumno@upchiapas.edu.mx", loginVm.uiState.value.email)
        loginVm.continueAsGuest()
        assertTrue(fakeAuth.guestSelected)
        assertTrue(loginVm.uiState.value.isSuccess)

        val studentVm = RegisterStudentViewModel(fakeAuth)
        studentVm.onQrScanned("MEQ-CLASE:K7M2QP")
        assertEquals("K7M2QP", studentVm.uiState.value.classCode)
        assertEquals(QrMessage.SCANNED, studentVm.uiState.value.qrMessage)

        studentVm.onQrScanned("texto-invalido")
        assertEquals(QrMessage.INVALID, studentVm.uiState.value.qrMessage)

        studentVm.onQrScanFailed()
        assertEquals(QrMessage.FAILED, studentVm.uiState.value.qrMessage)

        val teacherVm = RegisterTeacherViewModel(fakeAuth)
        teacherVm.onNameChange("Enoch González Pérez")
        teacherVm.onEmailChange("maestro@upchiapas.edu.mx")
        assertEquals("Enoch González Pérez", teacherVm.uiState.value.name)
        assertNull(teacherVm.uiState.value.generatedCode)
    }

    @Test
    fun contratosDeDominio_permiteImplementarPortfolioYDadoProgressStoreEnPruebas() {
        val store = object : DadoProgressStore {
            var saved: DadoProgress? = null
            override fun load(userKey: String): DadoProgress? = saved
            override fun save(userKey: String, progress: DadoProgress) { saved = progress }
        }
        val progress = DadoProgress(
            halfHearts = 5,
            streak = 4,
            maxUnlockedLevel = 1,
            currentLevel = 1,
            mode = GameMode.NORMAL,
            hadProgressedBeyondEasy = true,
            allowNegatives = false
        )
        store.save("guest", progress)
        assertEquals(progress, store.load("guest"))

        var syncCalls = 0
        val portfolio = object : PortfolioDataSource {
            override fun observeMine(): Flow<List<EvidenceEntry>> = emptyFlow()
            override fun observeFor(userId: Int): Flow<List<EvidenceEntry>> = emptyFlow()
            override fun fileFor(entry: EvidenceEntry): File = File(entry.imageFileName)
            override fun syncPending() { syncCalls++ }
            override suspend fun save(
                source: String,
                difficultyName: String,
                categories: List<String>,
                exerciseText: String
            ): Boolean = true
        }
        portfolio.syncPending()
        assertEquals(1, syncCalls)
    }

    private class FakeAuthDataSource : AuthDataSource {
        var guestSelected = false
        var loggedOut = false
        override suspend fun hasValidSession(): Boolean = false
        override suspend fun currentUser(): SessionUser? =
            SessionUser("Ana López Pérez", UserRole.ESTUDIANTE, "ana@mail.com", "K7M2QP")
        override fun continueAsGuest() { guestSelected = true }
        override fun logout() { loggedOut = true }
        override suspend fun login(email: String, password: String): AuthResult =
            AuthResult.Failure(AuthError.CREDENCIALES_INCORRECTAS)
        override suspend fun registerStudent(
            name: String,
            email: String,
            password: String,
            classCode: String
        ): AuthResult = AuthResult.Failure(AuthError.CODIGO_INEXISTENTE)
        override suspend fun registerTeacher(name: String, email: String, password: String): AuthResult =
            AuthResult.Failure(AuthError.DESCONOCIDO)
    }
}
