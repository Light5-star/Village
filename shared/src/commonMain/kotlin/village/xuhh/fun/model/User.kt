package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long? = null,
    val username: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val realName: String? = null,
    val avatar: String? = null,
    val role: String? = null,
    val enabled: Boolean? = null,
    val createTime: String? = null,
    val updateTime: String? = null
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String? = null,
    val phone: String? = null
)

@Serializable
data class LoginResponse(
    val id: Long? = null,
    val username: String? = null,
    val token: String? = null,
    val role: String? = null,
    val avatar: String? = null,
    val email: String? = null,
    val realName: String? = null
)

@Serializable
data class UserUpdateRequest(
    val realName: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val avatar: String? = null
)

@Serializable
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)
