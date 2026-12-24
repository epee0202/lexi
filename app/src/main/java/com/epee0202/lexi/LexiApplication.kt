package com.epee0202.lexi

import android.app.Application
import com.epee0202.lexi.audio.TtsManager
import com.epee0202.lexi.data.assets.AssetContentLoader
import com.epee0202.lexi.data.local.LexiDatabase
import com.epee0202.lexi.data.local.UserPreferences
import com.epee0202.lexi.data.repository.LexiRepository

class LexiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        if (::container.isInitialized) {
            container.ttsManager.shutdown()
        }
    }
}

class AppContainer(application: Application) {
    private val database: LexiDatabase = LexiDatabase.getInstance(application)
    private val assetLoader: AssetContentLoader = AssetContentLoader(application)
    val userPreferences: UserPreferences = UserPreferences(application)

    val repository: LexiRepository = LexiRepository(
        assetLoader = assetLoader,
        learningDao = database.learningDao(),
        vocabDao = database.vocabDao(),
        userPreferences = userPreferences
    )

    val ttsManager: TtsManager = TtsManager(
        context = application,
        initialAccent = userPreferences.settings.value.ttsAccent
    )
}
