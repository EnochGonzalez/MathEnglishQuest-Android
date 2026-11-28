package com.upchiapas.mathenglishquest.di

import android.content.Context
import com.upchiapas.mathenglishquest.data.local.files.PronunciationFileCache
import com.upchiapas.mathenglishquest.data.local.prefs.DictionaryPrefsStore
import com.upchiapas.mathenglishquest.data.local.prefs.SessionManager
import com.upchiapas.mathenglishquest.data.local.room.DatabaseProvider
import com.upchiapas.mathenglishquest.data.remote.dictionary.DictionaryClient
import com.upchiapas.mathenglishquest.data.remote.dictionary.RetrofitDictionaryRemote
import com.upchiapas.mathenglishquest.data.remote.firebase.FirebaseAuthDataSource
import com.upchiapas.mathenglishquest.data.remote.firebase.FirestoreDataSource
import com.upchiapas.mathenglishquest.data.remote.firebase.StorageDataSource
import com.upchiapas.mathenglishquest.data.remote.translation.MlKitTextTranslator
import com.upchiapas.mathenglishquest.data.repository.AuthRepository
import com.upchiapas.mathenglishquest.data.repository.ClassRepository
import com.upchiapas.mathenglishquest.data.repository.DadoProgressRepository
import com.upchiapas.mathenglishquest.data.repository.DictionaryRepository
import com.upchiapas.mathenglishquest.data.repository.EvidenceRepository
import com.upchiapas.mathenglishquest.data.repository.UsuarioMirror
import com.upchiapas.mathenglishquest.domain.auth.AuthDataSource
import com.upchiapas.mathenglishquest.domain.clase.ClassDataSource
import com.upchiapas.mathenglishquest.domain.dado.DadoProgressStore
import com.upchiapas.mathenglishquest.domain.dictionary.DictionaryDataSource
import com.upchiapas.mathenglishquest.domain.portfolio.PortfolioDataSource
import com.upchiapas.mathenglishquest.utils.audio.TextToSpeechHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Crea y comparte los objetos de la app (base de datos, sesión, Firebase, repositorios).
 * Implementa [AppDependencies] para desacoplar las pantallas/ViewModels de las implementaciones concretas.
 */
class AppContainer(context: Context) : AppDependencies {
    private val database = DatabaseProvider.getDatabase(context)
    private val sessionManager = SessionManager(context)

    // ---------- Nube ----------
    private val firebaseAuth = FirebaseAuthDataSource()
    private val firestore = FirestoreDataSource()
    private val storage = StorageDataSource()

    /** Copia local de los perfiles que vienen de Firestore. */
    private val usuarioMirror = UsuarioMirror(database.usuarioDao())

    /** Para escuchar cambios de la nube sin atarlos a la pantalla que los pidió. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // ---------- Repositorios ----------
    override val authRepository: AuthDataSource = AuthRepository(
        usuarioDao = database.usuarioDao(),
        session = sessionManager,
        firebaseAuth = firebaseAuth,
        firestore = firestore,
        mirror = usuarioMirror
    )
    override val dadoProgressRepository: DadoProgressStore =
        DadoProgressRepository(context, firebaseAuth, firestore, appScope)
    override val evidenceRepository: PortfolioDataSource = EvidenceRepository(
        context = context,
        evidenciaDao = database.evidenciaDao(),
        usuarioDao = database.usuarioDao(),
        session = sessionManager,
        firestore = firestore,
        storage = storage,
        mirror = usuarioMirror,
        scope = appScope
    )
    override val classRepository: ClassDataSource = ClassRepository(
        usuarioDao = database.usuarioDao(),
        session = sessionManager,
        evidenceRepository = evidenceRepository,
        firestore = firestore,
        mirror = usuarioMirror,
        scope = appScope
    )

    /** Voz en inglés compartida por todos los módulos: arranca con la app, no al primer toque. */
    override val textToSpeech = TextToSpeechHelper(context)

    // API externa del diccionario (Retrofit) + copia local de lo ya buscado para verlo sin internet,
    // audio de pronunciación guardado en el celular y traducción al español dentro del celular (ML Kit)
    override val dictionaryRepository: DictionaryDataSource = DictionaryRepository(
        remote = RetrofitDictionaryRemote(DictionaryClient.createApi()),
        store = DictionaryPrefsStore(context),
        pronunciation = PronunciationFileCache(context, DictionaryClient.httpClient),
        translator = MlKitTextTranslator()
    )

    companion object {
        @Volatile private var INSTANCE: AppContainer? = null

        fun getInstance(context: Context): AppContainer =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppContainer(context.applicationContext).also { INSTANCE = it }
            }
    }
}
