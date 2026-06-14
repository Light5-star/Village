package village.xuhh.`fun`.api

import android.content.Context
import android.content.SharedPreferences

actual class TokenStorage {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences("village_auth", Context.MODE_PRIVATE)
    }

    private fun requirePrefs(): SharedPreferences {
        return prefs ?: throw IllegalStateException("TokenStorage not initialized. Call init(context) first.")
    }

    actual fun getString(key: String): String? = requirePrefs().getString(key, null)

    actual fun putString(key: String, value: String) = requirePrefs().edit().putString(key, value).apply()

    actual fun getLong(key: String): Long? {
        val v = requirePrefs().getLong(key, -1L)
        return if (v == -1L) null else v
    }

    actual fun putLong(key: String, value: Long) = requirePrefs().edit().putLong(key, value).apply()

    actual fun remove(key: String) = requirePrefs().edit().remove(key).apply()

    actual fun clear() = requirePrefs().edit().clear().apply()
}
