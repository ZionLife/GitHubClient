package com.example.githubclient.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object TokenManager {
    private const val SP_NAME = "github_login_state"
    private const val KEY_TOKEN = "token"
    private var cachedToken: String? = null
    private var sp: SharedPreferences? = null

    fun init(context: Context) {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        sp = EncryptedSharedPreferences.create(
            context,
            SP_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        cachedToken = sp?.getString(KEY_TOKEN, null)
    }

    fun getToken(): String? {
        if (cachedToken == null) {
            cachedToken = sp?.getString(KEY_TOKEN, null)
        }
        return cachedToken
    }

    fun setToken(token: String) {
        cachedToken = token
        sp?.edit()?.putString(KEY_TOKEN, token)?.apply()
    }

    fun hasToken(): Boolean = !getToken().isNullOrBlank()


    fun clearToken() {
        cachedToken = null
        sp?.edit()?.remove(KEY_TOKEN)?.apply()
    }
}
