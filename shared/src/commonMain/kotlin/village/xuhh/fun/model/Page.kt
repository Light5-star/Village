package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class PageResponse<T>(
    val records: List<T>,
    val total: Long,
    val size: Long,
    val current: Long,
    val pages: Long
)

@Serializable
data class PageRequest(
    val current: Long = 1,
    val size: Long = 10
)
