package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ActivityApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Activity
import village.xuhh.`fun`.model.Attraction
import village.xuhh.`fun`.model.News
import village.xuhh.`fun`.model.Product
import village.xuhh.`fun`.viewmodel.HomeViewModel
import village.xuhh.`fun`.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAttractionClick: (Long) -> Unit = {},
    onProductClick: (Long) -> Unit = {},
    onNewsClick: (Long) -> Unit = {},
    onActivityClick: (Long) -> Unit = {}
) {
    val viewModel: HomeViewModel = koinInject()
    val homeData by viewModel.homeData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // 乡野活动独立数据源
    val activityApi: ActivityApi = koinInject()
    val scope = rememberCoroutineScope()
    var activities by remember { mutableStateOf<List<Activity>>(emptyList()) }
    var activitiesLoading by remember { mutableStateOf(true) }
    var activityPage by remember { mutableLongStateOf(1) }
    var hasMoreActivities by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
        // 加载活动列表
        try {
            val resp = activityApi.getActivities(current = 1)
            if (resp.isSuccess && resp.data != null) {
                activities = resp.data.records
                hasMoreActivities = resp.data.records.size >= 10
            }
        } catch (_: Exception) {
        } finally {
            activitiesLoading = false
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding()
    ) {
        // 顶部标题
        item {
            Column {
                Text(
                    "乡村农旅",
                    color = AppColors.textPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "探索乡村振兴的智慧之旅",
                    color = AppColors.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        homeData?.recommendAttractions?.takeIf { it.isNotEmpty() }?.let { attractions ->
            item { SectionTitle("乡野活动") }
            items(activities.take(3)) { activity ->
                ActivityCard(activity, onClick = { onActivityClick(activity.id ?: 0) })
            }
        }

        // 乡野活动（直接展示活动列表，点击进详情）


        // 悦游乡村（景点）
        homeData?.recommendAttractions?.takeIf { it.isNotEmpty() }?.let { attractions ->
            item { SectionTitle("悦游乡村") }
            items(attractions) { attraction ->
                GlassAttractionCard(attraction, onClick = { onAttractionClick(attraction.id ?: 0) })
            }
        }

        // 特色特产
        homeData?.featuredProducts?.takeIf { it.isNotEmpty() }?.let { products ->
            item { SectionTitle("特色特产") }
            items(products) { product ->
                GlassProductCard(product, onClick = { onProductClick(product.id ?: 0) })
            }
        }

        // 推荐资讯
        homeData?.featuredNews?.takeIf { it.isNotEmpty() }?.let { news ->
            item { SectionTitle("推荐资讯") }
            items(news) { newsItem ->
                GlassNewsCard(newsItem, onClick = { onNewsClick(newsItem.id ?: 0) })
            }
        }

        // 加载中
        if (isLoading && homeData == null) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppColors.accent)
                }
            }
        }

        val hasData = homeData?.let {
            it.recommendAttractions.orEmpty().isNotEmpty() ||
            it.featuredProducts.orEmpty().isNotEmpty() ||
            it.topNews.orEmpty().isNotEmpty() ||
            it.featuredNews.orEmpty().isNotEmpty()
        } ?: false || activities.isNotEmpty()

        if (!hasData && !isLoading && !activitiesLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                    Text("暂无数据", color = AppColors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            color = AppColors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f).height(0.5.dp).background(Color.White.copy(alpha = 0.2f)))
    }
}

@Composable
private fun ActivityCard(activity: Activity, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.height(100.dp)) {
            activity.coverImage?.let { img ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + img,
                    contentDescription = activity.title,
                    modifier = Modifier.width(120.dp).fillMaxHeight().clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(activity.title ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, color = AppColors.textPrimary)
                Spacer(Modifier.height(4.dp))
                activity.location?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = AppColors.textSecondary) }
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    activity.registrationFee?.let { fee ->
                        if (fee > 0) Text("¥$fee", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                        else Text("免费", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                    }
                    Text("${activity.currentParticipants ?: 0}/${activity.maxParticipants ?: 0}人", style = MaterialTheme.typography.labelSmall, color = AppColors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun GlassAttractionCard(attraction: Attraction, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.height(100.dp)) {
            attraction.coverImage?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + url,
                    contentDescription = attraction.name,
                    modifier = Modifier.width(120.dp).fillMaxHeight().clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(attraction.name ?: "", color = AppColors.textPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(attraction.description ?: "", color = AppColors.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun GlassProductCard(product: Product, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.height(100.dp)) {
            product.coverImage?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + url,
                    contentDescription = product.name,
                    modifier = Modifier.width(120.dp).fillMaxHeight().clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(product.name ?: "", color = AppColors.textPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("¥${product.price ?: 0}", color = AppColors.accent, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GlassNewsCard(news: News, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(news.title ?: "", color = AppColors.textPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(news.summary ?: "", color = AppColors.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
