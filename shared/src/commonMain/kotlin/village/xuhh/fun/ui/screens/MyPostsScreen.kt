package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ForumApi
import village.xuhh.`fun`.model.ForumPost
import village.xuhh.`fun`.ui.theme.*

@Composable
fun MyPostsScreen(onPostClick: (Long) -> Unit = {}, onBack: () -> Unit = {}) {
    val api: ForumApi = koinInject()
    val scope = rememberCoroutineScope()
    var posts by remember { mutableStateOf<List<ForumPost>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = api.getPosts(current = 1, size = 50)
                if (response.isSuccess && response.data != null) {
                    posts = response.data.records ?: emptyList()
                } else {
                    error = response.message ?: "加载失败"
                }
            } catch (e: Exception) {
                error = e.message
            } finally {
                isLoading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(title = "我的帖子", onBack = onBack)

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(error ?: "加载失败", color = AppColors.accentWarm)
            }
            posts.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无帖子", color = AppColors.textSecondary)
            }
            else -> Column(
                modifier = Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                posts.forEach { post ->
                    PostCard(post = post, onClick = { post.id?.let { onPostClick(it) } })
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: ForumPost, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).clickable { onClick() }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(post.title ?: "", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = AppColors.textPrimary)
            Text(post.content ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = AppColors.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                post.likeCount?.let { Text("赞 $it", style = MaterialTheme.typography.labelSmall, color = AppColors.textSecondary) }
                post.commentCount?.let { Text("评论 $it", style = MaterialTheme.typography.labelSmall, color = AppColors.textSecondary) }
                post.createdAt?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = AppColors.textSecondary) }
            }
        }
    }
}
