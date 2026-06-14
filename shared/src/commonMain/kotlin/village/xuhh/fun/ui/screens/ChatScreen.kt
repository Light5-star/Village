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
import village.xuhh.`fun`.api.ChatApi
import village.xuhh.`fun`.model.ChatMessage
import village.xuhh.`fun`.model.ChatRequest
import village.xuhh.`fun`.model.RecommendItem
import village.xuhh.`fun`.ui.theme.*

@Composable
fun ChatScreen(onBack: () -> Unit = {}) {
    val api: ChatApi = koinInject()
    val scope = rememberCoroutineScope()
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AppColors.textPrimary, unfocusedTextColor = AppColors.textPrimary,
        focusedBorderColor = AppColors.accent, unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
        focusedLabelColor = AppColors.accent, unfocusedLabelColor = AppColors.textSecondary,
        cursorColor = AppColors.accent
    )

    LaunchedEffect(Unit) {
        try {
            val response = api.getHistory()
            if (response.isSuccess && response.data != null) {
                messages = response.data
            }
        } catch (_: Exception) {}
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "智能客服",
            onBack = onBack,
            actions = {
                TextButton(onClick = {
                    scope.launch {
                        try { api.clearHistory(); messages = emptyList() } catch (_: Exception) {}
                    }
                }) { Text("清空", color = AppColors.textPrimary) }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                MessageBubble(msg)
            }
            if (isLoading) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        GlassCard(alpha = 0.1f) {
                            Text("思考中...", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = AppColors.textSecondary)
                        }
                    }
                }
            }
            if (messages.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        Text("你好！我是新桃源智界智能客服，有什么可以帮你的？", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary)
                    }
                }
            }
        }

        // 底部输入栏
        GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.15f, cornerRadius = 0.dp) {
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("输入消息...", color = AppColors.textHint) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = textFieldColors
                )
                Spacer(Modifier.width(8.dp))
                GlassButton(
                    text = "发送",
                    onClick = {
                        if (inputText.isNotBlank()) {
                            val userMsg = inputText
                            inputText = ""
                            messages = messages + ChatMessage(isUser = true, text = userMsg)
                            scope.launch {
                                isLoading = true
                                try {
                                    val response = api.chat(ChatRequest(message = userMsg))
                                    if (response.isSuccess && response.data != null) {
                                        messages = messages + ChatMessage(
                                            isUser = false,
                                            text = response.data.message,
                                            items = response.data.items
                                        )
                                    } else {
                                        messages = messages + ChatMessage(isUser = false, text = response.message ?: "服务暂时不可用")
                                    }
                                } catch (_: Exception) {
                                    messages = messages + ChatMessage(isUser = false, text = "抱歉，服务暂时不可用")
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    enabled = inputText.isNotBlank() && !isLoading
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.isUser == true
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(0.8f),
            alpha = if (isUser) 0.25f else 0.1f
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(msg.text ?: "", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary)
                msg.items?.forEach { item ->
                    Spacer(Modifier.height(8.dp))
                    RecommendCard(item)
                }
            }
        }
    }
}

@Composable
private fun RecommendCard(item: RecommendItem) {
    GlassCard(alpha = 0.08f) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(item.title ?: "", style = MaterialTheme.typography.titleSmall, color = AppColors.textPrimary)
            item.description?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = AppColors.textSecondary) }
            item.price?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = AppColors.accent) }
        }
    }
}
