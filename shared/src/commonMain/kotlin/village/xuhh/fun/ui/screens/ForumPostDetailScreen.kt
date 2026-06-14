package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ForumApi
import village.xuhh.`fun`.model.ForumComment
import village.xuhh.`fun`.model.ForumCommentCreateRequest
import village.xuhh.`fun`.model.ForumPost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumPostDetailScreen(
    id: Long,
    onBack: () -> Unit,
    requireLogin: ((() -> Unit) -> Unit)
) {
    val api: ForumApi = koinInject()
    val scope = rememberCoroutineScope()
    var post by remember { mutableStateOf<ForumPost?>(null) }
    var comments by remember { mutableStateOf<List<ForumComment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var commentText by remember { mutableStateOf("") }
    var isSendingComment by remember { mutableStateOf(false) }

    suspend fun loadData() {
        try {
            val postResponse = api.getPost(id)
            if (postResponse.isSuccess) post = postResponse.data
            val commentsResponse = api.getComments(id)
            if (commentsResponse.isSuccess) comments = commentsResponse.data ?: emptyList()
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(id) { loadData() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(post?.title ?: "帖子详情", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        },
        bottomBar = {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("写评论...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        requireLogin {
                            if (commentText.isNotBlank()) {
                                scope.launch {
                                    isSendingComment = true
                                    try {
                                        api.addComment(ForumCommentCreateRequest(postId = id, content = commentText))
                                        commentText = ""
                                        loadData()
                                    } catch (_: Exception) {
                                    } finally {
                                        isSendingComment = false
                                    }
                                }
                            }
                        }
                    },
                    enabled = commentText.isNotBlank() && !isSendingComment
                ) { Text("发送") }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (error != null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(error!!, color = MaterialTheme.colorScheme.error) }
        } else if (post != null) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                // 帖子内容
                item {
                    Text(post!!.title ?: "", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post!!.username ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text(post!!.categoryDesc ?: post!!.category ?: "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row {
                        TextButton(onClick = {
                            requireLogin {
                                scope.launch {
                                    try { api.likePost(id); loadData() } catch (_: Exception) {}
                                }
                            }
                        }) {
                            val likeIcon = if (post!!.isLiked == true) "已赞" else "赞"
                            Text("$likeIcon ${post!!.likeCount ?: 0}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${post!!.commentCount ?: 0} 评论", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp, top = 10.dp))
                        Text("${post!!.viewCount ?: 0} 浏览", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp, top = 10.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(post!!.content ?: "", style = MaterialTheme.typography.bodyLarge)
                    if (post!!.adminReply != null) {
                        Spacer(Modifier.height(16.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("管理员回复", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(post!!.adminReply ?: "", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Text("评论 (${comments.size})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                }

                // 评论列表
                items(comments) { comment ->
                    CommentItem(comment, onLike = {
                        requireLogin {
                            scope.launch {
                                try { api.likeComment(comment.id ?: 0); loadData() } catch (_: Exception) {}
                            }
                        }
                    })
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }

                if (comments.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                            Text("暂无评论", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: ForumComment, onLike: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(comment.username ?: comment.realName ?: "匿名", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onLike, contentPadding = PaddingValues(0.dp)) {
                val likeIcon = if (comment.isLiked == true) "已赞" else "赞"
                Text("$likeIcon ${comment.likeCount ?: 0}", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(comment.content ?: "", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
        Text(comment.createdAt ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
        // 子评论
        comment.replies?.forEach { reply ->
            Card(modifier = Modifier.padding(start = 24.dp, top = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(reply.username ?: "匿名", style = MaterialTheme.typography.labelMedium)
                    Text(reply.content ?: "", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}
