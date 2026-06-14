package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ForumApi
import village.xuhh.`fun`.model.ForumPostCreateRequest
import village.xuhh.`fun`.ui.theme.*

@Composable
fun CreatePostScreen(onBack: () -> Unit = {}, onPostCreated: () -> Unit = {}) {
    val api: ForumApi = koinInject()
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("other") }
    var isSubmitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val categories = mapOf(
        "environment" to "生态环境",
        "infrastructure" to "基础设施",
        "agriculture" to "农业发展",
        "tourism" to "旅游开发",
        "education" to "教育文化",
        "other" to "其他"
    )

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AppColors.textPrimary, unfocusedTextColor = AppColors.textPrimary,
        focusedBorderColor = AppColors.accent, unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
        focusedLabelColor = AppColors.accent, unfocusedLabelColor = AppColors.textSecondary,
        cursorColor = AppColors.accent
    )

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "发表建议",
            onBack = onBack,
            actions = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isSubmitting = true
                            error = null
                            try {
                                val response = api.createPost(ForumPostCreateRequest(title = title, content = content, category = category))
                                if (response.isSuccess) onPostCreated()
                                else error = response.message
                            } catch (e: Exception) {
                                error = e.message
                            } finally {
                                isSubmitting = false
                            }
                        }
                    },
                    enabled = title.isNotBlank() && content.isNotBlank() && !isSubmitting
                ) { Text("发布", color = AppColors.accent) }
            }
        )

        Column(modifier = Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // 分类选择
            Text("建议类型", style = MaterialTheme.typography.titleSmall, color = AppColors.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
                categories.forEach { (key, label) ->
                    GlassChip(text = label, selected = category == key, onClick = { category = key })
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("标题") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = textFieldColors)

            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("内容") }, modifier = Modifier.fillMaxWidth().height(200.dp), maxLines = 10, colors = textFieldColors)

            if (error != null) {
                Text(error!!, color = AppColors.accentWarm, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
