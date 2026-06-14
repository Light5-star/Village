package village.xuhh.`fun`.api

import platform.Foundation.NSUserDefaults

actual class TokenStorage {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    actual fun getString(key: String): String? = defaults.stringForKey(key)

    actual fun putString(key: String, value: String) = defaults.setObject(value, forKey = key)

    actual fun getLong(key: String): Long? {
        val v = defaults.objectForKey(key) as? Double
        return v?.toLong()
    }

    actual fun putLong(key: String, value: Long) = defaults.setDouble(value.toDouble(), forKey = key)

    actual fun remove(key: String) = defaults.removeObjectForKey(key)

    actual fun clear() {
        val keys = listOf("auth_token", "user_id", "username", "user_role")
        keys.forEach { remove(it) }
    }
}
