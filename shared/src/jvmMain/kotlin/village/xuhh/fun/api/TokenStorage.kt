package village.xuhh.`fun`.api

import java.util.prefs.Preferences

actual class TokenStorage {
    private val prefs: Preferences = Preferences.userRoot().node("village_auth")

    actual fun getString(key: String): String? = prefs.get(key, null)

    actual fun putString(key: String, value: String) = prefs.put(key, value)

    actual fun getLong(key: String): Long? {
        val v = prefs.getLong(key, -1L)
        return if (v == -1L) null else v
    }

    actual fun putLong(key: String, value: Long) = prefs.putLong(key, value)

    actual fun remove(key: String) = prefs.remove(key)

    actual fun clear() {
        for (key in prefs.keys()) {
            prefs.remove(key)
        }
    }
}
