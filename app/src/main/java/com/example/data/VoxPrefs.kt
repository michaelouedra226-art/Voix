package com.example.data

import android.content.Context
import android.content.SharedPreferences

class VoxPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("vox_gemini_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_API_KEY_ENCRYPTED = "api_key_encrypted"
        private const val KEY_LAST_TEXT = "last_text"
        private const val KEY_SELECTED_VOICE = "selected_voice"
        private const val KEY_PITCH = "pitch"
        private const val KEY_SPEED = "speed"
        private const val KEY_STYLE_PROMPT = "style_prompt"
    }

    var apiKey: String
        get() {
            val encrypted = prefs.getString(KEY_API_KEY_ENCRYPTED, "") ?: ""
            return if (encrypted.isNotEmpty()) {
                CryptoManager.decrypt(encrypted)
            } else {
                ""
            }
        }
        set(value) {
            val encrypted = CryptoManager.encrypt(value)
            prefs.edit().putString(KEY_API_KEY_ENCRYPTED, encrypted).apply()
        }

    var lastText: String
        get() = prefs.getString(KEY_LAST_TEXT, "Bonjour, bienvenue sur Vox Gemini. Saisissez votre texte pour générer une voix hyper-réaliste.") ?: ""
        set(value) = prefs.edit().putString(KEY_LAST_TEXT, value).apply()

    var selectedVoice: String
        get() = prefs.getString(KEY_SELECTED_VOICE, "Kore") ?: "Kore"
        set(value) = prefs.edit().putString(KEY_SELECTED_VOICE, value).apply()

    var pitch: Float
        get() = prefs.getFloat(KEY_PITCH, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_PITCH, value).apply()

    var speed: Float
        get() = prefs.getFloat(KEY_SPEED, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_SPEED, value).apply()

    var stylePrompt: String
        get() = prefs.getString(KEY_STYLE_PROMPT, "Voix chaleureuse, posée, style livre audio.") ?: ""
        set(value) = prefs.edit().putString(KEY_STYLE_PROMPT, value).apply()

    fun clearApiKey() {
        prefs.edit().remove(KEY_API_KEY_ENCRYPTED).apply()
    }
}
