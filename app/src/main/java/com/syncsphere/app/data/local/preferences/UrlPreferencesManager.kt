package com.syncsphere.app.data.local.preferences

import android.content.Context
import android.content.SharedPreferences

class UrlPreferencesManager(context: Context) {

    private val prefs: SharedPreferences? = try {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    } catch (e: Exception) {
        null
    }

    fun getServerUrl(): String {
        return try {
            val saved = prefs?.getString(KEY_SERVER_URL, DEFAULT_URL)
            if (saved.isNullOrBlank()) DEFAULT_URL else saved
        } catch (e: Exception) {
            DEFAULT_URL
        }
    }

    fun setServerUrl(url: String) {
        try {
            val trimmed = url.trim().removeSuffix("/")
            val target = if (trimmed.isBlank()) DEFAULT_URL else trimmed
            prefs?.edit()?.putString(KEY_SERVER_URL, target)?.apply()
        } catch (e: Exception) {
            // Ignore SharedPreferences write errors
        }
    }

    companion object {
        private const val PREF_NAME = "syncsphere_preferences"
        private const val KEY_SERVER_URL = "server_base_url"
        const val DEFAULT_URL = "http://10.0.2.2:5000/api"
    }
}
