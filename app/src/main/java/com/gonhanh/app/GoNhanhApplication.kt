package com.gonhanh.app

import android.app.Application
import com.gonhanh.app.data.local.TypingPreferencesDataStore
import com.gonhanh.app.data.repository.TypingRepository
import com.gonhanh.app.data.source.PassageRepository

class GoNhanhApplication : Application() {

    lateinit var typingRepository: TypingRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val passageRepository = PassageRepository()
        val dataStore = TypingPreferencesDataStore(applicationContext)
        typingRepository = TypingRepository(passageRepository, dataStore)
    }
}
