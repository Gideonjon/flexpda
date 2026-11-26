package com.flexplus.pda.data

import android.content.Context
import androidx.core.content.edit
import java.time.LocalDate

/** Persists the signed-in client/user so the app can reopen straight onto the dashboard. */
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("flex_session", Context.MODE_PRIVATE)

    val clientId: String? get() = prefs.getString(KEY_CLIENT_ID, null)
    val server: String? get() = prefs.getString(KEY_SERVER, null)
    val userId: String? get() = prefs.getString(KEY_USER_ID, null)
    val storeName: String? get() = prefs.getString(KEY_STORE_NAME, null)
    val phone: String? get() = prefs.getString(KEY_PHONE, null)
    val isLoggedIn: Boolean get() = prefs.getBoolean(KEY_LOGGED_IN, false)

    var accountYear: Int
        get() = prefs.getInt(KEY_ACCOUNT_YEAR, LocalDate.now().year)
        set(value) = prefs.edit { putInt(KEY_ACCOUNT_YEAR, value) }

    /** Step 1: client + server chosen on the first login screen. */
    fun startClientSession(clientId: String, server: String) = prefs.edit {
        putString(KEY_CLIENT_ID, clientId)
        putString(KEY_SERVER, server)
        putBoolean(KEY_LOGGED_IN, false)
    }

    /** Step 2: user authenticated on the second login screen. */
    fun completeLogin(userId: String, storeName: String, phone: String) = prefs.edit {
        putString(KEY_USER_ID, userId)
        putString(KEY_STORE_NAME, storeName)
        putString(KEY_PHONE, phone)
        putBoolean(KEY_LOGGED_IN, true)
    }

    /** Keeps the last server so the dropdown is pre-filled next time. */
    fun logout() {
        val lastServer = server
        prefs.edit {
            clear()
            putString(KEY_SERVER, lastServer)
        }
    }

    private companion object {
        const val KEY_CLIENT_ID = "client_id"
        const val KEY_SERVER = "server"
        const val KEY_USER_ID = "user_id"
        const val KEY_STORE_NAME = "store_name"
        const val KEY_PHONE = "phone"
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_ACCOUNT_YEAR = "account_year"
    }
}
