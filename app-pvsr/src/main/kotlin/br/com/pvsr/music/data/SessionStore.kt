// PVSR Music — cofre das sessões de login.
//
// Os cookies (cookie do YouTube, poToken, sp_dc do Spotify) e os tokens
// ficam guardados criptografados neste aparelho (EncryptedSharedPreferences,
// AES256-SIV nas chaves e AES256-GCM nos valores), como exige o PLANO.md.
// O app nunca pede a senha do Spotify nem do YouTube — só os cookies,
// colados pelo usuário na tela de Contas.
package br.com.pvsr.music.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionStore(context: Context) {
    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context.applicationContext,
            "pvsr_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    // YouTube Music
    var youtubeCookie: String?
        get() = prefs.getString(KEY_YT_COOKIE, null)
        set(value) = put(KEY_YT_COOKIE, value)
    var youtubeVisitorData: String?
        get() = prefs.getString(KEY_YT_VISITOR_DATA, null)
        set(value) = put(KEY_YT_VISITOR_DATA, value)
    var youtubeDataSyncId: String?
        get() = prefs.getString(KEY_YT_DATA_SYNC_ID, null)
        set(value) = put(KEY_YT_DATA_SYNC_ID, value)
    var youtubePoToken: String?
        get() = prefs.getString(KEY_YT_POTOKEN, null)
        set(value) = put(KEY_YT_POTOKEN, value)
    var youtubeAccountName: String?
        get() = prefs.getString(KEY_YT_ACCOUNT_NAME, null)
        set(value) = put(KEY_YT_ACCOUNT_NAME, value)

    // Spotify
    var spotifySpDc: String?
        get() = prefs.getString(KEY_SP_DC, null)
        set(value) = put(KEY_SP_DC, value)
    var spotifyAccessToken: String?
        get() = prefs.getString(KEY_SP_TOKEN, null)
        set(value) = put(KEY_SP_TOKEN, value)
    var spotifyAccessTokenExpiresAt: Long
        get() = prefs.getLong(KEY_SP_TOKEN_EXPIRES_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_SP_TOKEN_EXPIRES_AT, value).apply()
    var spotifyAccountName: String?
        get() = prefs.getString(KEY_SP_ACCOUNT_NAME, null)
        set(value) = put(KEY_SP_ACCOUNT_NAME, value)

    fun clearYouTube() {
        prefs.edit()
            .remove(KEY_YT_COOKIE)
            .remove(KEY_YT_VISITOR_DATA)
            .remove(KEY_YT_DATA_SYNC_ID)
            .remove(KEY_YT_POTOKEN)
            .remove(KEY_YT_ACCOUNT_NAME)
            .apply()
    }

    fun clearSpotify() {
        prefs.edit()
            .remove(KEY_SP_DC)
            .remove(KEY_SP_TOKEN)
            .remove(KEY_SP_TOKEN_EXPIRES_AT)
            .remove(KEY_SP_ACCOUNT_NAME)
            .apply()
    }

    private fun put(key: String, value: String?) {
        val editor = prefs.edit()
        if (value.isNullOrBlank()) editor.remove(key) else editor.putString(key, value)
        editor.apply()
    }

    companion object {
        private const val KEY_YT_COOKIE = "yt_cookie"
        private const val KEY_YT_VISITOR_DATA = "yt_visitor_data"
        private const val KEY_YT_DATA_SYNC_ID = "yt_data_sync_id"
        private const val KEY_YT_POTOKEN = "yt_potoken"
        private const val KEY_YT_ACCOUNT_NAME = "yt_account_name"
        private const val KEY_SP_DC = "sp_dc"
        private const val KEY_SP_TOKEN = "sp_access_token"
        private const val KEY_SP_TOKEN_EXPIRES_AT = "sp_access_token_expires_at"
        private const val KEY_SP_ACCOUNT_NAME = "sp_account_name"
    }
}
