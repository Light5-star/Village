package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import village.xuhh.`fun`.api.AttractionApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Attraction
import village.xuhh.`fun`.ui.theme.*

@Composable
fun AttractionsScreen(
    onAttractionClick: (Long) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val api: AttractionApi = koinInject()
    val scope = rememberCoroutineScope()
    var attractions by remember { mutableStateOf<List<Attraction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    var keyword by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    fun loadPage(page: Int, reset: Boolean = false) {
        if (isLoading || isLoadingMore) return
        if (reset) {
            isLoading = true
        } else {
            isLoadingMore = true
        }
        scope.launch {
            try {
                val response = api.getAttractions(
                    current = page.toLong(),
                    size = 10,
                    keyword = searchQuery.ifBlank { null }
                )
                if (response.isSuccess && response.data != null) {
                    val newItems = response.data.records
                    attractions = if (reset) newItems else attractions + newItems
                    currentPage = page
                    hasMore = newItems.size >= 10
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
                isLoadingMore = false
            }
        }
    }

    LaunchedEffect(Unit) { loadPage(1, reset = true) }

    LaunchedEffect(searchQuery) {
        loadPage(1, reset = true)
    }

    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "景点导览",
            onBack = onBack,
            actions = {
                if (showSearch) {
                    TextButton(onClick = {
                        searchQuery = keyword
                        showSearch = false
                    }) { Text("搜索", color = AppColors.textPrimary) }
                    TextButton(onClick = {
                        keyword = ""
                        if (searchQuery.isNotBlank()) {
                            searchQuery = ""
                        }
                        showSearch = false
                    }) { Text("取消", color = AppColors.textPrimary) }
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
                    placeholder = { Text("搜索景点", color = AppColors.textHint) },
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

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(attractions) { attraction ->
                    AttractionListItem(attraction, onClick = { onAttractionClick(attraction.id ?: 0) })
                }
                if (isLoadingMore) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AppColors.accent)
                        }
                    }
                }
                if (!hasMore && attractions.isNotEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("没有更多了", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        }
                    }
                }
                if (attractions.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("暂无景点", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary)
                        }
                    }
                }
            }

            // 自动加载更多
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            LaunchedEffect(lastVisibleIndex, totalItems) {
                if (lastVisibleIndex >= totalItems - 2 && hasMore && !isLoading && !isLoadingMore) {
                    loadPage(currentPage + 1)
                }
            }
        }
    }
}

@Composable
private fun AttractionListItem(attraction: Attraction, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.height(120.dp)) {
            attraction.coverImage?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + url,
                    contentDescription = attraction.name,
                    modifier = Modifier.width(140.dp).fillMaxHeight().clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(
                    attraction.name ?: "",
                    color = AppColors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold
                )
                attraction.address?.let {
                    Text(
                        it,
                        color = AppColors.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                attraction.description?.let {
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
