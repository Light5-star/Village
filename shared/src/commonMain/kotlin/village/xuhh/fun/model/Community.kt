package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class ForumComment(
    val id: Long? = null,
    val postId: Long? = null,
    val userId: Long? = null,
    val parentId: Long? = null,
    val content: String? = null,
    val images: String? = null,
    val likeCount: Int? = null,
    val status: Int? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val username: String? = null,
    val realName: String? = null,
    val userAvatar: String? = null,
    val statusDesc: String? = null,
    val isLiked: Boolean? = null,
    val replies: List<ForumComment>? = null
)

@Serializable
data class ForumPostCreateRequest(
    val title: String,
    val content: String,
    val category: String,
    val images: String? = null
)

@Serializable
data class ForumCommentCreateRequest(
    val postId: Long,
    val content: String,
    val parentId: Long? = null,
    val images: String? = null
)

@Serializable
data class ActivityRegistration(
    val id: Long? = null,
    val activityId: Long? = null,
    val userId: Long? = null,
    val registrationNo: String? = null,
    val participantName: String? = null,
    val participantPhone: String? = null,
    val participantIdcard: String? = null,
    val participantCount: Int? = null,
    val companions: String? = null,
    val registrationFee: Double? = null,
    val paymentStatus: Int? = null,
    val paymentMethod: String? = null,
    val paymentTime: String? = null,
    val checkInStatus: Int? = null,
    val checkInTime: String? = null,
    val status: Int? = null,
    val remarks: String? = null,
    val adminRemarks: String? = null,
    val createdAt: String? = null
)

@Serializable
data class ChatRequest(
    val message: String,
    val sessionId: String? = null
)

@Serializable
data class ChatResponse(
    val message: String? = null,
    val type: String? = null,
    val items: List<RecommendItem>? = null
)

@Serializable
data class RecommendItem(
    val id: Long? = null,
    val type: String? = null,
    val title: String? = null,
    val description: String? = null,
    val image: String? = null,
    val price: String? = null,
    val path: String? = null
)

@Serializable
data class ChatMessage(
    val isUser: Boolean? = null,
    val text: String? = null,
    val items: List<RecommendItem>? = null,
    val timestamp: String? = null
)
