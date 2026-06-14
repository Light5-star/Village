package village.xuhh.`fun`.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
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
}

class HomeApi(private val client: HttpClient) {

    suspend fun getHomeData(): ApiResponse<HomeData> =
        client.get("${API}home/data").body()

    suspend fun getOverview(): ApiResponse<OverviewData> =
        client.get("${API}home/overview").body()
}

class AttractionApi(private val client: HttpClient) {

    suspend fun getAttractions(current: Long = 1, size: Long = 10): ApiResponse<PageResponse<Attraction>> =
        client.get("${API}attractions/page") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
        }.body()

    suspend fun getAttraction(id: Long): ApiResponse<Attraction> =
        client.get("${API}attractions/$id").body()

    suspend fun getHotAttractions(): ApiResponse<List<Attraction>> =
        client.get("${API}attractions/hot").body()

    suspend fun getFeaturedAttractions(): ApiResponse<List<Attraction>> =
        client.get("${API}attractions/featured").body()
}

class ProductApi(private val client: HttpClient) {

    suspend fun getProducts(current: Long = 1, size: Long = 10): ApiResponse<PageResponse<Product>> =
        client.get("${API}products/page") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
        }.body()

    suspend fun getProduct(id: Long): ApiResponse<Product> =
        client.get("${API}products/$id").body()

    suspend fun getFeaturedProducts(): ApiResponse<List<Product>> =
        client.get("${API}products/featured").body()

    suspend fun getHotProducts(): ApiResponse<List<Product>> =
        client.get("${API}products/hot").body()
}

class NewsApi(private val client: HttpClient) {

    suspend fun getNewsList(current: Long = 1, size: Long = 10): ApiResponse<PageResponse<News>> =
        client.get("${API}news/page") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
        }.body()

    suspend fun getNews(id: Long): ApiResponse<News> =
        client.get("${API}news/$id").body()

    suspend fun getTopNews(): ApiResponse<List<News>> =
        client.get("${API}news/top").body()

    suspend fun getFeaturedNews(): ApiResponse<List<News>> =
        client.get("${API}news/featured").body()
}

class ForumApi(private val client: HttpClient) {

    suspend fun getPosts(current: Long = 1, size: Long = 10): ApiResponse<PageResponse<ForumPost>> =
        client.get("${API}forum/posts/page") {
            url.parameters.append("current", current.toString())
            url.parameters.append("size", size.toString())
        }.body()

    suspend fun getPost(id: Long): ApiResponse<ForumPost> =
        client.get("${API}forum/posts/$id").body()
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

@Serializable
data class HomeData(
    val attractions: List<Attraction>? = null,
    val products: List<Product>? = null,
    val news: List<News>? = null
)

@Serializable
data class OverviewData(
    val description: String? = null,
    val imageUrl: String? = null,
    val statistics: Map<String, Int>? = null
)
