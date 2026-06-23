package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.api.ProductApi
import village.xuhh.`fun`.model.Product
import village.xuhh.`fun`.ui.theme.*

@Composable
fun MallScreen(
    onProductClick: (Long) -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val api: ProductApi = koinInject()
    val scope = rememberCoroutineScope()
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isRequesting by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    var keyword by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }

    suspend fun loadWithRetry(page: Int, maxRetries: Int = 3): Boolean {
        repeat(maxRetries) { attempt ->
            try {
                val response = api.getProducts(
                    current = page.toLong(),
                    size = 10,
                    keyword = searchQuery.ifBlank { null }
                )
                if (response.isSuccess && response.data != null) {
                    val newItems = response.data.records
                    products = if (page == 1) newItems else products + newItems
                    currentPage = page
                    hasMore = newItems.size >= 10
                    return true
                }
            } catch (_: Exception) {
            }
            if (attempt < maxRetries - 1) {
                delay(1000L * (attempt + 1))
            }
        }
        return false
    }

    fun loadPage(page: Int, reset: Boolean = false) {
        if (isRequesting) return
        isRequesting = true
        if (reset) {
            isLoading = true
            loadError = false
        } else {
            isLoadingMore = true
        }
        scope.launch {
            val success = loadWithRetry(page)
            if (!success && page == 1) {
                loadError = true
            }
            isRequesting = false
            isLoading = false
            isLoadingMore = false
        }
    }

    LaunchedEffect(Unit) { loadPage(1, reset = true) }
    LaunchedEffect(searchQuery) {
        currentPage = 1
        hasMore = true
        loadPage(1, reset = true)
    }


    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "特产商城",
            actions = {
                if (showSearch) {
                    TextButton(onClick = { searchQuery = keyword; showSearch = false }) { Text("搜索", color = AppColors.textPrimary) }
                    TextButton(onClick = { keyword = ""; if (searchQuery.isNotBlank()) searchQuery = ""; showSearch = false }) { Text("取消", color = AppColors.textPrimary) }
                } else {
                    TextButton(onClick = { showSearch = true }) { Text("搜索", color = AppColors.textPrimary) }
                    TextButton(onClick = { loadPage(1, reset = true) }) { Text("刷新", color = AppColors.textPrimary) }
                }
            }
        )

        if (showSearch) {
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                alpha = 0.15f
            ) {
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    placeholder = { Text("搜索商品", color = AppColors.textHint) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppColors.textPrimary,
                        unfocusedTextColor = AppColors.textPrimary,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
                        focusedLabelColor = AppColors.accent,
                        unfocusedLabelColor = AppColors.textSecondary,
                        cursorColor = AppColors.accent
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
            loadError -> Box(Modifier.fillMaxSize().pointerInput(Unit) {
                detectTapGestures(onTap = { loadPage(1, reset = true) })
            }, contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("加载失败", style = MaterialTheme.typography.titleLarge, color = AppColors.textPrimary)
                    Text("点击屏幕或点击上方刷新按钮重试", style = MaterialTheme.typography.bodyMedium, color = AppColors.textSecondary, modifier = Modifier.padding(top = 8.dp))
                }
            }
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(products) { product ->
                    ProductListItem(product, onClick = { onProductClick(product.id ?: 0) })
                }
                if (isLoadingMore) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AppColors.accent)
                        }
                    }
                }
                if (!hasMore && products.isNotEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("没有更多了", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        }
                    }
                }
                if (products.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("暂无商品", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary)
                        }
                    }
                }
            }
        }

        // 自动加载更多（仅在非请求中、非错误状态下）
        if (!isRequesting && !loadError) {
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            LaunchedEffect(lastVisibleIndex, totalItems) {
                if (lastVisibleIndex >= totalItems - 2 && hasMore) {
                    loadPage(currentPage + 1)
                }
            }
        }
    }
}

@Composable
private fun ProductListItem(product: Product, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.height(120.dp)) {
            product.coverImage?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + url,
                    contentDescription = product.name,
                    modifier = Modifier.width(140.dp).fillMaxHeight().clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(
                    product.name ?: "",
                    color = AppColors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "¥${product.price ?: 0}",
                    color = AppColors.accent,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                product.description?.let {
                    Text(
                        it,
                        color = AppColors.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
