package com.example.sleeptrack.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sleeptrack_session", Context.MODE_PRIVATE)

    var activeProfileId: Long
        get() = prefs.getLong(KEY_ACTIVE_PROFILE_ID, -1L)
        set(value) {
            prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, value).apply()
        }

    fun clearSession() {
        prefs.edit().remove(KEY_ACTIVE_PROFILE_ID).apply()
    }

    companion object {
        private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"
    }
}
