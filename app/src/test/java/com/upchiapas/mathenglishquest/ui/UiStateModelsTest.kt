package com.upchiapas.mathenglishquest.ui

import com.upchiapas.mathenglishquest.data.model.AuthError
import com.upchiapas.mathenglishquest.data.model.AuthResult
import com.upchiapas.mathenglishquest.data.model.GameMode
import com.upchiapas.mathenglishquest.data.model.SessionUser
import com.upchiapas.mathenglishquest.data.model.UserRole
import com.upchiapas.mathenglishquest.domain.clase.model.RosterOrder
import com.upchiapas.mathenglishquest.domain.dado.model.DadoGameState
import com.upchiapas.mathenglishquest.domain.portfolio.model.EvidenceEntry
import com.upchiapas.mathenglishquest.ui.screens.auth.login.LoginUiState
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterStudentUiState
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterTeacherUiState
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.model.QrMessage
import com.upchiapas.mathenglishquest.ui.screens.clase.ClassUiState
import com.upchiapas.mathenglishquest.ui.screens.dado.DadoUiState
import com.upchiapas.mathenglishquest.ui.screens.dado.model.DadoNote
import com.upchiapas.mathenglishquest.ui.screens.diccionario.DictionaryUiState
import com.upchiapas.mathenglishquest.ui.screens.diccionario.model.DictionaryStatus
import com.upchiapas.mathenglishquest.ui.screens.diccionario.model.TranslationStatus
import com.upchiapas.mathenglishquest.ui.screens.frases.FrasesUiState
import com.upchiapas.mathenglishquest.ui.screens.frases.model.FrasesMode
import com.upchiapas.mathenglishquest.ui.screens.frases.model.FrasesQuestion
import com.upchiapas.mathenglishquest.ui.screens.numeros.NumerosUiState
import com.upchiapas.mathenglishquest.ui.screens.numeros.model.NumberCategory
import com.upchiapas.mathenglishquest.ui.screens.portfolio.PortfolioUiState
import com.upchiapas.mathenglishquest.ui.screens.portfolio.StudentPortfolioUiState
import com.upchiapas.mathenglishquest.ui.screens.splash.SplashUiState
import com.upchiapas.mathenglishquest.ui.screens.splash.model.SplashDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifica el estado inicial y las reglas derivadas de los UiState y modelos separados. */
class UiStateModelsTest {

    @Test
    fun sessionUser_extraePrimerNombre() {
        val user = SessionUser(
            name = "  Leonardo Nucamendi Ruiz  ",
            role = UserRole.ESTUDIANTE,
            email = "leo@upchiapas.edu.mx",
            classCode = "K7M2QP"
        )
        assertEquals("Leonardo", user.firstName)
        val ok: AuthResult = AuthResult.Success(user)
        assertTrue(ok is AuthResult.Success)
        val err: AuthResult = AuthResult.Failure(AuthError.CODIGO_INEXISTENTE)
        assertTrue(err is AuthResult.Failure)
    }

    @Test
    fun mainYAuthUiStates_valoresInicialesSeguros() {
        assertEquals(UserRole.INVITADO, MainUiState().role)

        val login = LoginUiState()
        assertFalse(login.isLoading)
        assertFalse(login.isSuccess)
        assertNull(login.error)

        val student = RegisterStudentUiState(qrMessage = QrMessage.SCANNED)
        assertEquals(QrMessage.SCANNED, student.qrMessage)
        assertFalse(student.isLoading)

        val teacher = RegisterTeacherUiState()
        assertNull(teacher.generatedCode)
    }

    @Test
    fun classYPortfolioUiStates_filtrarYAgruparCorrectamente() {
        val classState = ClassUiState()
        assertTrue(classState.isLoading)
        assertEquals(RosterOrder.NOMBRE, classState.order)

        val entries = listOf(
            EvidenceEntry(1, "a.jpg", 1_700_000_000_000L, "Fácil", listOf("Suma")),
            EvidenceEntry(2, "b.jpg", 1_700_000_100_000L, "Medio", listOf("Resta"))
        )
        val filtered = PortfolioUiState.from(entries, "Medio")
        assertFalse(filtered.isLoading)
        assertEquals(2, filtered.totalCount)
        assertEquals("Medio", filtered.difficultyFilter)
        assertEquals(1, filtered.groups.sumOf { it.entries.size })

        val studentPortfolio = StudentPortfolioUiState(studentName = "Ana", portfolio = filtered)
        assertFalse(studentPortfolio.accessDenied)
        assertEquals("Ana", studentPortfolio.studentName)
    }

    @Test
    fun dadoUiState_propiedadesCalculadasConsistentes() {
        val initial = DadoUiState()
        assertTrue(initial.canRoll)
        assertFalse(initial.canUseWildcard)
        assertFalse(initial.canOpenHowTo)
        assertEquals(DadoNote.None, initial.note)

        val active = initial.copy(exercisePending = true, howToUnlocked = true)
        assertFalse(active.canRoll)
        assertTrue(active.canUseWildcard)
        assertTrue(active.canOpenHowTo)

        val rush = active.copy(game = DadoGameState(mode = GameMode.RUSH))
        assertFalse(rush.canOpenHowTo)

        val uploading = active.copy(evidenceUploading = true)
        assertFalse(uploading.canUseWildcard)
    }

    @Test
    fun inglesYDiccionarioYSplashUiStates_defaults() {
        val dict = DictionaryUiState()
        assertEquals(DictionaryStatus.IDLE, dict.status)
        assertEquals(TranslationStatus.IDLE, dict.translationStatus)
        assertTrue(dict.showSpanish)

        val qAdd = FrasesQuestion(num1 = 7, num2 = 5, isAddition = true, options = listOf("twelve"))
        val qSub = FrasesQuestion(num1 = 9, num2 = 4, isAddition = false, options = listOf("five"))
        assertEquals(12, qAdd.result)
        assertEquals(5, qSub.result)
        assertEquals(FrasesMode.SOLO_LETRAS, FrasesUiState().activeMode)

        assertEquals(NumberCategory.BASICOS, NumerosUiState().selectedCategory)
        assertNull(SplashUiState().destination)
        assertEquals(SplashDestination.HOME, SplashUiState(SplashDestination.HOME).destination)
    }
}
