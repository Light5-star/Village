package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class PageResponse<T>(
    val records: List<T> = emptyList(),
    val total: Long? = null,
    val size: Long? = null,
    val current: Long? = null,
    val pages: Long? = null
)

@Serializable
data class PageRequest(
    val current: Long = 1,
    val size: Long = 10
)
