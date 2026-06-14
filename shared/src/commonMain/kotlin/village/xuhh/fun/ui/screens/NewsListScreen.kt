package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.NewsApi
import village.xuhh.`fun`.model.News
import village.xuhh.`fun`.ui.theme.*

@Composable
fun NewsListScreen(
    onNewsClick: (Long) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val api: NewsApi = koinInject()
    val scope = rememberCoroutineScope()
    var newsList by remember { mutableStateOf<List<News>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    var keyword by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    var isRefreshing by remember { mutableStateOf(false) }

    fun loadPage(page: Int, reset: Boolean = false) {
        if (isLoading || isLoadingMore || isRefreshing) return
        if (reset) { isLoading = true; isRefreshing = true } else isLoadingMore = true
        scope.launch {
            try {
                val response = api.getNewsList(
                    current = page.toLong(),
                    size = 10,
                    keyword = searchQuery.ifBlank { null }
                )
                if (response.isSuccess && response.data != null) {
                    val newItems = response.data.records
                    newsList = if (reset) newItems else newsList + newItems
                    currentPage = page
                    hasMore = newItems.size >= 10
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
                isLoadingMore = false
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) { loadPage(1, reset = true) }
    LaunchedEffect(searchQuery) { loadPage(1, reset = true) }

    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "资讯列表",
            onBack = onBack,
            actions = {
                if (showSearch) {
                    TextButton(onClick = { searchQuery = keyword; showSearch = false }) { Text("搜索", color = AppColors.textPrimary) }
                    TextButton(onClick = { keyword = ""; if (searchQuery.isNotBlank()) searchQuery = ""; showSearch = false }) { Text("取消", color = AppColors.textPrimary) }
                } else {
                    TextButton(onClick = { showSearch = true }) { Text("搜索", color = AppColors.textPrimary) }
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
                    placeholder = { Text("搜索资讯", color = AppColors.textHint) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppColors.textPrimary,
                        unfocusedTextColor = AppColors.textPrimary,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
                        cursorColor = AppColors.accent
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        if (isLoading && !isRefreshing) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { loadPage(1, reset = true) }
            ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(newsList) { news ->
                    NewsListItem(news, onClick = { onNewsClick(news.id ?: 0) })
                }
                if (isLoadingMore) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AppColors.accent)
                        }
                    }
                }
                if (!hasMore && newsList.isNotEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("没有更多了", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        }
                    }
                }
                if (newsList.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("暂无资讯", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary)
                        }
                    }
                }
            }

            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            LaunchedEffect(lastVisibleIndex, totalItems) {
                if (lastVisibleIndex >= totalItems - 2 && hasMore && !isLoading && !isLoadingMore && !isRefreshing) loadPage(currentPage + 1)
            }
            } // PullToRefreshBox
        }
    }
}

@Composable
private fun NewsListItem(news: News, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }, contentPadding = PaddingValues(12.dp)) {
        Text(
            news.title ?: "",
            color = AppColors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        news.summary?.let {
            Text(
                it,
                color = AppColors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(4.dp))
        Row {
            news.author?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = AppColors.textHint)
                Spacer(Modifier.width(12.dp))
            }
            news.createTime?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = AppColors.textHint)
            }
        }
    }
}
