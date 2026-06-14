package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class DiseaseDetectionResult(
    val outImg: String? = null,
    val startTime: String? = null,
    val allTime: String? = null,
    val kind: String? = null,
    val conf: Double? = null,
    val label: String? = null,
    val confidence: String? = null,
    val recordId: Long? = null
)

@Serializable
data class DiseaseRecord(
    val id: Long? = null,
    val inputImg: String? = null,
    val outImg: String? = null,
    val confidence: String? = null,
    val allTime: String? = null,
    val conf: Double? = null,
    val weight: String? = null,
    val username: String? = null,
    val startTime: String? = null,
    val label: String? = null,
    val kind: String? = null,
    val createdAt: String? = null
)
