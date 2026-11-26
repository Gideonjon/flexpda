package com.flexplus.pda.data

import android.content.Context
import androidx.core.content.edit

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("flex_settings", Context.MODE_PRIVATE)

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean("notifications", true)
        set(value) = prefs.edit { putBoolean("notifications", value) }

    var autoPrintReceipts: Boolean
        get() = prefs.getBoolean("auto_print", false)
        set(value) = prefs.edit { putBoolean("auto_print", value) }

    var offlineMode: Boolean
        get() = prefs.getBoolean("offline", false)
        set(value) = prefs.edit { putBoolean("offline", value) }
}
