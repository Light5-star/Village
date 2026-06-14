package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class Attraction(
    val id: Long? = null,
    val name: String? = null,
    val description: String? = null,
    val coverImage: String? = null,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val address: String? = null,
    val openTime: String? = null,
    val ticketPrice: Double? = null,
    val rating: Double? = null,
    val viewCount: Int? = null,
    val featured: Boolean? = null,
    val createTime: String? = null
)

@Serializable
data class Product(
    val id: Long? = null,
    val name: String? = null,
    val description: String? = null,
    val coverImage: String? = null,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val price: Double? = null,
    val originalPrice: Double? = null,
    val stock: Int? = null,
    val sales: Int? = null,
    val rating: Double? = null,
    val featured: Boolean? = null,
    val createTime: String? = null
)

@Serializable
data class News(
    val id: Long? = null,
    val title: String? = null,
    val content: String? = null,
    val summary: String? = null,
    val coverImage: String? = null,
    val category: String? = null,
    val author: String? = null,
    val viewCount: Int? = null,
    val top: Boolean? = null,
    val featured: Boolean? = null,
    val published: Boolean? = null,
    val createTime: String? = null
)

@Serializable
data class ForumPost(
    val id: Long? = null,
    val title: String? = null,
    val content: String? = null,
    val category: String? = null,
    val images: String? = null,
    val userId: Long? = null,
    val username: String? = null,
    val realName: String? = null,
    val userAvatar: String? = null,
    val categoryDesc: String? = null,
    val statusDesc: String? = null,
    val viewCount: Int? = null,
    val likeCount: Int? = null,
    val commentCount: Int? = null,
    val isTop: Boolean? = null,
    val isFeatured: Boolean? = null,
    val isLiked: Boolean? = null,
    val status: Int? = null,
    val adminReply: String? = null,
    val adminReplyTime: String? = null,
    val rejectReason: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class Activity(
    val id: Long? = null,
    val title: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val coverImage: String? = null,
    val images: String? = null,
    val category: String? = null,
    val location: String? = null,
    val longitude: Double? = null,
    val latitude: Double? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val registrationStartTime: String? = null,
    val registrationEndTime: String? = null,
    val maxParticipants: Int? = null,
    val currentParticipants: Int? = null,
    val registrationFee: Double? = null,
    val organizer: String? = null,
    val contactPerson: String? = null,
    val contactPhone: String? = null,
    val status: Int? = null,
    val isFeatured: Int? = null,
    val viewCount: Int? = null,
    val sortOrder: Int? = null,
    val createdBy: Long? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
