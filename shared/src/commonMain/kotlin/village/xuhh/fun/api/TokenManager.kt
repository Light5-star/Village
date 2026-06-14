package village.xuhh.`fun`.api

class TokenManager {

    private var _token: String? = null
    private var _userId: Long? = null
    private var _username: String? = null
    private var _userRole: String? = null

    var token: String?
        get() = _token
        set(value) { _token = value }

    var userId: Long?
        get() = _userId
        set(value) { _userId = value }

    var username: String?
        get() = _username
        set(value) { _username = value }

    var userRole: String?
        get() = _userRole
        set(value) { _userRole = value }

    val isLoggedIn: Boolean get() = token != null

    fun clear() {
        _token = null
        _userId = null
        _username = null
        _userRole = null
    }
}
