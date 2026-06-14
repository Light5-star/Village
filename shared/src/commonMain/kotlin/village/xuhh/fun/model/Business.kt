package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class Attraction(
    val id: Long? = null,
    val name: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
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
    val imageUrl: String? = null,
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
    val imageUrl: String? = null,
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
    val userId: Long? = null,
    val username: String? = null,
    val userAvatar: String? = null,
    val categoryName: String? = null,
    val viewCount: Int? = null,
    val likeCount: Int? = null,
    val commentCount: Int? = null,
    val top: Boolean? = null,
    val featured: Boolean? = null,
    val status: String? = null,
    val createTime: String? = null
)

@Serializable
data class Activity(
    val id: Long? = null,
    val title: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    val location: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val maxParticipants: Int? = null,
    val currentParticipants: Int? = null,
    val status: String? = null,
    val createTime: String? = null
)
