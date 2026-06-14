package village.xuhh.`fun`.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import village.xuhh.`fun`.model.*

private const val API = "api/"

class AuthApi(private val client: HttpClient) {

    suspend fun login(request: LoginRequest): ApiResponse<LoginResponse> =
        client.post("${API}auth/login") {
            setBody(request)
        }.body()

    suspend fun register(request: RegisterRequest): ApiResponse<User> =
        client.post("${API}auth/register") {
            setBody(request)
        }.body()

    suspend fun getUserInfo(): ApiResponse<User> =
        client.get("${API}user/info").body()

    suspend fun logout(): ApiResponse<Unit> =
        client.post("${API}auth/logout").body()

    suspend fun updateProfile(request: UserUpdateRequest): ApiResponse<Unit> =
        client.put("${API}user/profile") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun changePassword(oldPassword: String, newPassword: String): ApiResponse<Unit> =
        client.put("${API}user/change-password") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("oldPassword" to oldPassword, "newPassword" to newPassword))
        }.body()
}

class HomeApi(private val client: HttpClient) {

    suspend fun getHomeData(): ApiResponse<HomeData> =
        client.get("${API}home/data").body()

    suspend fun getOverview(): ApiResponse<OverviewData> =
        client.get("${API}home/overview").body()
}

class AttractionApi(private val client: HttpClient) {

    suspend fun getAttractions(
        current: Long = 1,
        size: Long = 10,
        keyword: String? = null
    ): ApiResponse<PageResponse<Attraction>> =
        client.get("${API}attractions/page") {
            url.parameters.append("pageNum", current.toString())
            url.parameters.append("pageSize", size.toString())
            keyword?.let { url.parameters.append("keyword", it) }
        }.body()

    suspend fun getAttraction(id: Long): ApiResponse<Attraction> =
        client.get("${API}attractions/$id").body()

    suspend fun getHotAttractions(): ApiResponse<List<Attraction>> =
        client.get("${API}attractions/hot").body()

    suspend fun getFeaturedAttractions(): ApiResponse<List<Attraction>> =
        client.get("${API}attractions/featured").body()
}

class ProductApi(private val client: HttpClient) {

    suspend fun getProducts(
        current: Long = 1,
        size: Long = 10,
        keyword: String? = null
    ): ApiResponse<PageResponse<Product>> =
        client.get("${API}products/page") {
            url.parameters.append("pageNum", current.toString())
            url.parameters.append("pageSize", size.toString())
            keyword?.let { url.parameters.append("keyword", it) }
        }.body()

    suspend fun getProduct(id: Long): ApiResponse<Product> =
        client.get("${API}products/$id").body()

    suspend fun getFeaturedProducts(): ApiResponse<List<Product>> =
        client.get("${API}products/featured").body()

    suspend fun getHotProducts(): ApiResponse<List<Product>> =
        client.get("${API}products/hot").body()
}

class NewsApi(private val client: HttpClient) {

    suspend fun getNewsList(
        current: Long = 1,
        size: Long = 10,
        keyword: String? = null
    ): ApiResponse<PageResponse<News>> =
        client.get("${API}news/page") {
            url.parameters.append("pageNum", current.toString())
            url.parameters.append("pageSize", size.toString())
            keyword?.let { url.parameters.append("keyword", it) }
        }.body()

    suspend fun getNews(id: Long): ApiResponse<News> =
        client.get("${API}news/$id").body()

    suspend fun getTopNews(): ApiResponse<List<News>> =
        client.get("${API}news/top").body()

    suspend fun getFeaturedNews(): ApiResponse<List<News>> =
        client.get("${API}news/featured").body()
}

class ForumApi(private val client: HttpClient) {

    suspend fun getPosts(
        current: Long = 1,
        size: Long = 10,
        keyword: String? = null
    ): ApiResponse<PageResponse<ForumPost>> =
        client.get("${API}forum/posts/page") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
            keyword?.let { url.parameters.append("keyword", it) }
        }.body()

    suspend fun getPost(id: Long): ApiResponse<ForumPost> =
        client.get("${API}forum/posts/$id").body()

    suspend fun createPost(request: ForumPostCreateRequest): ApiResponse<Long> =
        client.post("${API}forum/posts") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun likePost(id: Long): ApiResponse<Boolean> =
        client.post("${API}forum/posts/$id/like").body()

    suspend fun getComments(postId: Long): ApiResponse<List<ForumComment>> =
        client.get("${API}forum/comments/post/$postId").body()

    suspend fun addComment(request: ForumCommentCreateRequest): ApiResponse<Long> =
        client.post("${API}forum/comments") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun likeComment(id: Long): ApiResponse<Boolean> =
        client.post("${API}forum/comments/$id/like").body()
}

class ActivityApi(private val client: HttpClient) {

    suspend fun getActivities(current: Long = 1, size: Long = 10): ApiResponse<PageResponse<Activity>> =
        client.get("${API}activities/page") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
        }.body()

    suspend fun getActivity(id: Long): ApiResponse<Activity> =
        client.get("${API}activities/$id").body()
}

class ActivityRegistrationApi(private val client: HttpClient) {

    suspend fun register(registration: ActivityRegistration): ApiResponse<ActivityRegistration> =
        client.post("${API}activity-registrations") {
            contentType(ContentType.Application.Json)
            setBody(registration)
        }.body()

    suspend fun checkRegistration(activityId: Long): ApiResponse<Map<String, kotlinx.serialization.json.JsonElement>> =
        client.get("${API}activity-registrations/check/$activityId").body()

    suspend fun cancelRegistration(id: Long): ApiResponse<Unit> =
        client.post("${API}activity-registrations/$id/cancel").body()

    suspend fun getMyRegistrations(current: Int = 1, size: Int = 10): ApiResponse<PageResponse<ActivityRegistration>> =
        client.get("${API}activity-registrations/my-registrations") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
        }.body()
}

class ChatApi(private val client: HttpClient) {

    suspend fun chat(request: ChatRequest): ApiResponse<ChatResponse> =
        client.post("${API}chatbot/chat") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getHistory(): ApiResponse<List<ChatMessage>> =
        client.get("${API}chatbot/history").body()

    suspend fun clearHistory(): ApiResponse<Unit> =
        client.delete("${API}chatbot/history").body()
}

class CartApi(private val client: HttpClient) {

    suspend fun getCart(): ApiResponse<List<CartItem>> =
        client.get("${API}cart").body()

    suspend fun addToCart(productId: Long, quantity: Int = 1): ApiResponse<CartItem> =
        client.post("${API}cart/add") {
            url.parameters.append("productId", productId.toString())
            url.parameters.append("quantity", quantity.toString())
        }.body()

    suspend fun updateCartItem(productId: Long, quantity: Int): ApiResponse<CartItem> =
        client.put("${API}cart/update") {
            url.parameters.append("productId", productId.toString())
            url.parameters.append("quantity", quantity.toString())
        }.body()

    suspend fun removeItems(productIds: List<Long>): ApiResponse<Unit> =
        client.delete("${API}cart/remove") {
            contentType(ContentType.Application.Json)
            setBody(productIds)
        }.body()

    suspend fun clearCart(): ApiResponse<Unit> =
        client.delete("${API}cart/clear").body()

    suspend fun getCartCount(): ApiResponse<Int> =
        client.get("${API}cart/count").body()
}

class OrderApi(private val client: HttpClient) {

    suspend fun getOrders(
        pageNum: Int = 1,
        pageSize: Int = 10,
        orderStatus: Int? = null
    ): ApiResponse<PageResponse<Order>> =
        client.get("${API}orders/user-orders") {
            url.parameters.append("pageNum", pageNum.toString())
            url.parameters.append("pageSize", pageSize.toString())
            orderStatus?.let { url.parameters.append("status", it.toString()) }
        }.body()

    suspend fun getOrder(id: Long): ApiResponse<Order> =
        client.get("${API}orders/$id").body()

    suspend fun createOrderFromCart(request: CreateOrderFromCartRequest): ApiResponse<Order> =
        client.post("${API}orders/from-cart") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun cancelOrder(id: Long, cancelReason: String? = null): ApiResponse<Order> =
        client.put("${API}orders/$id/cancel") {
            cancelReason?.let { url.parameters.append("cancelReason", it) }
        }.body()

    suspend fun confirmOrder(id: Long): ApiResponse<Order> =
        client.put("${API}orders/$id/confirm").body()

    suspend fun payOrder(request: PaymentRequest): ApiResponse<Boolean> =
        client.post("${API}orders/pay") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getOrderStatistics(): ApiResponse<OrderStatistics> =
        client.get("${API}orders/statistics").body()
}

class AddressApi(private val client: HttpClient) {

    suspend fun getAddresses(): ApiResponse<List<Address>> =
        client.get("${API}addresses").body()

    suspend fun getAddress(id: Long): ApiResponse<Address> =
        client.get("${API}addresses/$id").body()

    suspend fun addAddress(address: Address): ApiResponse<Address> =
        client.post("${API}addresses") {
            contentType(ContentType.Application.Json)
            setBody(address)
        }.body()

    suspend fun updateAddress(id: Long, address: Address): ApiResponse<Address> =
        client.put("${API}addresses/$id") {
            contentType(ContentType.Application.Json)
            setBody(address)
        }.body()

    suspend fun deleteAddress(id: Long): ApiResponse<Unit> =
        client.delete("${API}addresses/$id").body()

    suspend fun setDefault(id: Long): ApiResponse<Unit> =
        client.put("${API}addresses/$id/default").body()
}

class DiseaseApi(private val client: HttpClient) {

    suspend fun uploadImage(imageBytes: ByteArray, fileName: String): ApiResponse<String> =
        client.submitFormWithBinaryData(
            url = "${API}disease/upload/image",
            formData = formData {
                append("file", imageBytes, Headers.build {
                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    append(HttpHeaders.ContentType, "image/*")
                })
            }
        ).body()

    suspend fun detectImage(
        imageUrl: String,
        kind: String,
        conf: Double = 0.25,
        username: String = "anonymous"
    ): ApiResponse<DiseaseDetectionResult> =
        client.post("${API}disease/detect/image") {
            url.parameters.append("imageUrl", imageUrl)
            url.parameters.append("kind", kind)
            url.parameters.append("conf", conf.toString())
            url.parameters.append("username", username)
        }.body()

    suspend fun getImageRecords(page: Int = 1, pageSize: Int = 10): ApiResponse<PageResponse<DiseaseRecord>> =
        client.get("${API}disease/record/img/list") {
            url.parameters.append("page", page.toString())
            url.parameters.append("pageSize", pageSize.toString())
        }.body()

    suspend fun deleteImageRecord(id: Long): ApiResponse<Unit> =
        client.delete("${API}disease/record/img/$id").body()
}

@Serializable
data class HomeData(
    val recommendAttractions: List<Attraction>? = null,
    val hotAttractions: List<Attraction>? = null,
    val attractionCategories: List<Category>? = null,
    val featuredProducts: List<Product>? = null,
    val hotProducts: List<Product>? = null,
    val productCategories: List<Category>? = null,
    val topNews: List<News>? = null,
    val featuredNews: List<News>? = null,
    val latestNews: List<News>? = null,
    val latestPolicies: List<News>? = null,
    val latestActivities: List<News>? = null
)

@Serializable
data class Category(
    val id: Long? = null,
    val name: String? = null,
    val icon: String? = null,
    val sort: Int? = null
)

@Serializable
data class OverviewData(
    val title: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val honors: List<String>? = null,
    val features: List<String>? = null,
    val attractionCount: Int? = null,
    val productCount: Int? = null,
    val newsCount: Int? = null
)
