package village.xuhh.`fun`.api

class TokenManager(private val storage: TokenStorage) {

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_USER_ROLE = "user_role"
    }

    var token: String?
        get() = storage.getString(KEY_TOKEN)
        set(value) {
            if (value != null) storage.putString(KEY_TOKEN, value)
            else storage.remove(KEY_TOKEN)
        }

    var userId: Long?
        get() = storage.getLong(KEY_USER_ID)
        set(value) {
            if (value != null) storage.putLong(KEY_USER_ID, value)
            else storage.remove(KEY_USER_ID)
        }

    var username: String?
        get() = storage.getString(KEY_USERNAME)
        set(value) {
            if (value != null) storage.putString(KEY_USERNAME, value)
            else storage.remove(KEY_USERNAME)
        }

    var userRole: String?
        get() = storage.getString(KEY_USER_ROLE)
        set(value) {
            if (value != null) storage.putString(KEY_USER_ROLE, value)
            else storage.remove(KEY_USER_ROLE)
        }

    val isLoggedIn: Boolean get() = token != null

    fun clear() {
        storage.clear()
    }
}
