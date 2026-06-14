package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val code: Int,
    val message: String? = null,
    val data: T? = null
) {
    val isSuccess: Boolean get() = code == 200

    fun getDataOrThrow(): T {
        if (!isSuccess) throw ApiException(code, message ?: "Unknown error")
        return data ?: throw ApiException(code, "Response data is null")
    }
}

class ApiException(val code: Int, override val message: String) : Exception(message)
