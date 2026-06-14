package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.DiseaseApi
import village.xuhh.`fun`.api.ForumApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.ForumPostCreateRequest
import village.xuhh.`fun`.ui.theme.*

@Composable
fun CreatePostScreen(onBack: () -> Unit = {}, onPostCreated: () -> Unit = {}) {
    val api: ForumApi = koinInject()
    val uploadApi: DiseaseApi = koinInject()
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("other") }
    var isSubmitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var uploadedImages by remember { mutableStateOf<List<String>>(emptyList()) }
    var isUploadingImage by remember { mutableStateOf(false) }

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

    // 图片选择器
    val imagePicker = rememberImagePicker { bytes, name ->
        scope.launch {
            isUploadingImage = true
            try {
                val response = uploadApi.uploadImage(bytes, name)
                if (response.isSuccess && response.data != null) {
                    uploadedImages = uploadedImages + response.data
                } else {
                    error = "图片上传失败"
                }
            } catch (e: Exception) {
                error = e.message
            } finally {
                isUploadingImage = false
            }
        }
    }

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
                                val imagesStr = uploadedImages.takeIf { it.isNotEmpty() }?.joinToString(",")
                                val response = api.createPost(ForumPostCreateRequest(title = title, content = content, category = category, images = imagesStr))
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

            // 附件图片区域
            Text("附件图片", style = MaterialTheme.typography.titleSmall, color = AppColors.textPrimary)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // 添加图片按钮
                GlassButton(
                    text = if (isUploadingImage) "上传中..." else "添加图片",
                    onClick = { imagePicker.launch() },
                    enabled = !isUploadingImage,
                    isPrimary = false
                )
                if (uploadedImages.isNotEmpty()) {
                    Text("已添加${uploadedImages.size}张", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                }
            }

            // 已上传图片预览
            if (uploadedImages.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uploadedImages) { imgUrl ->
                        Box(modifier = Modifier.size(80.dp).clip(GlassShape.card)) {
                            AsyncImage(
                                model = HttpClientFactory.BASE_URL + imgUrl,
                                contentDescription = "附件图片",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // 删除按钮
                            Surface(
                                onClick = { uploadedImages = uploadedImages - imgUrl },
                                modifier = Modifier.align(Alignment.TopEnd).size(20.dp),
                                shape = GlassShape.icon,
                                color = AppColors.glassBg.copy(alpha = 0.6f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("×", color = AppColors.accentWarm, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            if (error != null) {
                Text(error!!, color = AppColors.accentWarm, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
