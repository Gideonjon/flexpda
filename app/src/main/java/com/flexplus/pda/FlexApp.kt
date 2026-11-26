package com.flexplus.pda

import android.app.Application
import android.content.Context
import com.flexplus.pda.data.AuthRepository
import com.flexplus.pda.data.SalesRepository
import com.flexplus.pda.data.SessionManager
import com.flexplus.pda.data.SettingsStore

/**
 * Tiny service locator. Swap the repositories for real API-backed ones (or Hilt) later
 * without touching the UI layer.
 */
class FlexApp : Application() {

    lateinit var session: SessionManager
        private set

    lateinit var settings: SettingsStore
        private set

    val authRepository: AuthRepository by lazy { AuthRepository(session) }
    val salesRepository: SalesRepository by lazy { SalesRepository() }

    override fun onCreate() {
        super.onCreate()
        session = SessionManager(this)
        settings = SettingsStore(this)
    }
}

val Context.flexApp: FlexApp
    get() = applicationContext as FlexApp
