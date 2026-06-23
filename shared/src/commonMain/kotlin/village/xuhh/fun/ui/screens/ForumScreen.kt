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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ForumApi
import village.xuhh.`fun`.model.ForumPost
import village.xuhh.`fun`.ui.theme.*

@Composable
fun ForumScreen(
    onPostClick: (Long) -> Unit = {},
    onCreatePost: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val api: ForumApi = koinInject()
    val scope = rememberCoroutineScope()
    var posts by remember { mutableStateOf<List<ForumPost>>(emptyList()) }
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
                val response = api.getPosts(
                    current = page.toLong(),
                    size = 10,
                    keyword = searchQuery.ifBlank { null }
                )
                if (response.isSuccess && response.data != null) {
                    val newItems = response.data.records
                    posts = if (page == 1) newItems else posts + newItems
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
            title = "建言献策",
            actions = {
                if (showSearch) {
                    TextButton(onClick = { searchQuery = keyword; showSearch = false }) { Text("搜索", color = AppColors.textPrimary) }
                    TextButton(onClick = { keyword = ""; if (searchQuery.isNotBlank()) searchQuery = ""; showSearch = false }) { Text("取消", color = AppColors.textPrimary) }
                } else {
                    TextButton(onClick = onCreatePost) { Text("发帖", color = AppColors.textPrimary) }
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
                    placeholder = { Text("搜索帖子", color = AppColors.textHint) },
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
                items(posts) { post ->
                    PostListItem(post, onClick = { onPostClick(post.id ?: 0) })
                }
                if (isLoadingMore) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AppColors.accent)
                        }
                    }
                }
                if (!hasMore && posts.isNotEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("没有更多了", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        }
                    }
                }
                if (posts.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("暂无帖子", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary)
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
private fun PostListItem(post: ForumPost, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                post.title ?: "",
                color = AppColors.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold
            )
            Row(modifier = Modifier.padding(top = 4.dp)) {
                Text(post.username ?: "", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                Spacer(Modifier.width(12.dp))
                Text("${post.likeCount ?: 0} 赞", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                Spacer(Modifier.width(12.dp))
                Text("${post.commentCount ?: 0} 评论", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
            }
        }
    }
}
