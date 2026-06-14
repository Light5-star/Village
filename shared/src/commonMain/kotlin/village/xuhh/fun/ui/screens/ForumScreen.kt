package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    var keyword by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    fun loadPage(page: Int, reset: Boolean = false) {
        if (isLoading || isLoadingMore) return
        if (reset) isLoading = true else isLoadingMore = true
        scope.launch {
            try {
                val response = api.getPosts(
                    current = page.toLong(),
                    size = 10,
                    keyword = searchQuery.ifBlank { null }
                )
                if (response.isSuccess && response.data != null) {
                    val newItems = response.data.records
                    posts = if (reset) newItems else posts + newItems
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
    LaunchedEffect(searchQuery) { loadPage(1, reset = true) }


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

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else {
            LazyColumn(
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

            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            LaunchedEffect(lastVisibleIndex, totalItems) {
                if (lastVisibleIndex >= totalItems - 2 && hasMore && !isLoading && !isLoadingMore) loadPage(currentPage + 1)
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
