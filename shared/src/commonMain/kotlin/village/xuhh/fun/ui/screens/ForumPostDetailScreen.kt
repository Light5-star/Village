package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ForumApi
import village.xuhh.`fun`.model.ForumComment
import village.xuhh.`fun`.model.ForumCommentCreateRequest
import village.xuhh.`fun`.model.ForumPost
import village.xuhh.`fun`.ui.theme.*
import village.xuhh.`fun`.ui.util.formatHtmlContent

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

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "帖子详情",
            onBack = onBack
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else if (error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(error!!, color = AppColors.accentWarm) }
        } else if (post != null) {
            LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                item {
                    Text(post!!.title ?: "", style = MaterialTheme.typography.headlineSmall, color = AppColors.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post!!.username ?: "", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        Spacer(Modifier.width(12.dp))
                        Text(post!!.categoryDesc ?: post!!.category ?: "", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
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
                            Text("$likeIcon ${post!!.likeCount ?: 0}", style = MaterialTheme.typography.bodySmall, color = AppColors.textPrimary)
                        }
                        Text("${post!!.commentCount ?: 0} 评论", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary, modifier = Modifier.padding(start = 8.dp, top = 10.dp))
                        Text("${post!!.viewCount ?: 0} 浏览", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary, modifier = Modifier.padding(start = 8.dp, top = 10.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    GlassDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(formatHtmlContent(post!!.content ?: ""), style = MaterialTheme.typography.bodyLarge, color = AppColors.textPrimary)
                    if (post!!.adminReply != null) {
                        Spacer(Modifier.height(16.dp))
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("管理员回复", style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
                            Text(post!!.adminReply ?: "", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    GlassDivider()
                    Spacer(Modifier.height(8.dp))
                    Text("评论 (${comments.size})", style = MaterialTheme.typography.titleMedium, color = AppColors.textPrimary)
                    Spacer(Modifier.height(8.dp))
                }

                items(comments) { comment ->
                    CommentItem(comment, onLike = {
                        requireLogin {
                            scope.launch {
                                try { api.likeComment(comment.id ?: 0); loadData() } catch (_: Exception) {}
                            }
                        }
                    })
                    GlassDivider(modifier = Modifier.padding(vertical = 4.dp))
                }

                if (comments.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                            Text("暂无评论", style = MaterialTheme.typography.bodyMedium, color = AppColors.textSecondary)
                        }
                    }
                }
            }

            // 底部评论输入栏
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                alpha = 0.15f
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("写评论...", color = AppColors.textHint) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppColors.textPrimary,
                            unfocusedTextColor = AppColors.textPrimary,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
                            focusedLabelColor = AppColors.accent,
                            unfocusedLabelColor = AppColors.textSecondary,
                            cursorColor = AppColors.accent
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassButton(
                        text = "发送",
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
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: ForumComment, onLike: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(comment.username ?: comment.realName ?: "匿名", style = MaterialTheme.typography.titleSmall, color = AppColors.textPrimary)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onLike, contentPadding = PaddingValues(0.dp)) {
                val likeIcon = if (comment.isLiked == true) "已赞" else "赞"
                Text("$likeIcon ${comment.likeCount ?: 0}", style = MaterialTheme.typography.bodySmall, color = AppColors.textPrimary)
            }
        }
        Text(comment.content ?: "", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary, modifier = Modifier.padding(top = 2.dp))
        Text(comment.createdAt ?: "", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary, modifier = Modifier.padding(top = 2.dp))
        comment.replies?.forEach { reply ->
            GlassCard(modifier = Modifier.padding(start = 24.dp, top = 4.dp), alpha = 0.1f) {
                Text(reply.username ?: "匿名", style = MaterialTheme.typography.labelMedium, color = AppColors.textPrimary)
                Text(reply.content ?: "", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}
