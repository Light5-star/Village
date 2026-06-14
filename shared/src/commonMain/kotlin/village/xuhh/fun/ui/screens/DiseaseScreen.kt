package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.DiseaseApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.DiseaseDetectionResult
import village.xuhh.`fun`.ui.theme.*

@Composable
fun DiseaseScreen(onBack: () -> Unit = {}) {
    val api: DiseaseApi = koinInject()
    val scope = rememberCoroutineScope()
    var selectedKind by remember { mutableStateOf("corn") }
    var confidence by remember { mutableStateOf(0.25) }
    var imageUrl by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var isDetecting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<DiseaseDetectionResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val crops = mapOf(
        "corn" to "玉米",
        "rice" to "水稻",
        "strawberry" to "草莓",
        "tomato" to "番茄"
    )

    // 默认展示图（根据作物类型）
    val defaultImages = mapOf(
        "corn" to "https://images.unsplash.com/photo-1604329760661-e71dc83f8f26?w=400&h=300&fit=crop",
        "rice" to "https://images.unsplash.com/photo-1536054953991-5765e1e09750?w=400&h=300&fit=crop",
        "strawberry" to "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=400&h=300&fit=crop",
        "tomato" to "https://images.unsplash.com/photo-1592841200221-a6898f307baa?w=400&h=300&fit=crop"
    )

    // 图片选择器
    val imagePicker = rememberImagePicker { bytes, name ->
        scope.launch {
            isUploading = true
            error = null
            try {
                val response = api.uploadImage(bytes, name)
                if (response.isSuccess && response.data != null) {
                    imageUrl = response.data
                } else {
                    error = response.message ?: "上传失败"
                }
            } catch (e: Exception) {
                error = e.message
            } finally {
                isUploading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(title = "病虫害检测", onBack = onBack)

        Column(
            modifier = Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 作物类型选择
            Text("选择作物类型", style = MaterialTheme.typography.titleMedium, color = AppColors.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
                crops.forEach { (key, label) ->
                    GlassChip(text = label, selected = selectedKind == key, onClick = { selectedKind = key })
                }
            }

            // 置信度滑块
            Text("置信度阈值: ${(confidence * 100).toInt() / 100.0}", style = MaterialTheme.typography.titleMedium, color = AppColors.textPrimary)
            Slider(
                value = confidence.toFloat(),
                onValueChange = { confidence = it.toDouble() },
                valueRange = 0.1f..0.9f,
                steps = 7,
                colors = SliderDefaults.colors(thumbColor = AppColors.accent, activeTrackColor = AppColors.accent)
            )

            // 图片选择
            GlassButton(
                text = if (isUploading) "上传中..." else "选择图片",
                onClick = { imagePicker.launch() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading && !isDetecting
            )

            // 已选图片预览（有上传图片时显示上传的，否则显示默认图）
            val displayImageUrl = imageUrl ?: defaultImages[selectedKind]
            displayImageUrl?.let { url ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = if (imageUrl != null) HttpClientFactory.BASE_URL + url else url,
                            contentDescription = "检测图片",
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                        if (isUploading) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp), color = AppColors.accent)
                        }
                        // 标识图片来源
                        if (imageUrl == null) {
                            Surface(
                                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                                shape = GlassShape.icon,
                                color = AppColors.glassBg.copy(alpha = 0.7f)
                            ) {
                                Text("示例图片", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = AppColors.textSecondary)
                            }
                        }
                    }
                }
            }

            // 检测按钮（仅在已上传图片后可用）
            if (imageUrl != null) {
                GlassButton(
                    text = if (isDetecting) "检测中..." else "开始检测",
                    onClick = {
                        scope.launch {
                            isDetecting = true
                            error = null
                            result = null
                            try {
                                val response = api.detectImage(imageUrl!!, selectedKind, confidence)
                                if (response.isSuccess && response.data != null) {
                                    result = response.data
                                } else {
                                    error = response.message ?: "检测失败"
                                }
                            } catch (e: Exception) {
                                error = e.message
                            } finally {
                                isDetecting = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isDetecting
                )
            }

            // 检测结果
            result?.let { res ->
                GlassDivider()
                Text("检测结果", style = MaterialTheme.typography.titleMedium, color = AppColors.textPrimary)
                res.outImg?.let { outImgUrl ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + outImgUrl,
                            contentDescription = "检测结果图",
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                res.label?.let { label ->
                    Text("检测标签: $label", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary)
                }
                res.confidence?.let { conf ->
                    Text("置信度: $conf", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary)
                }
                res.allTime?.let { time ->
                    Text("检测耗时: ${time}ms", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                }
            }

            // 错误提示
            error?.let {
                Text(it, color = AppColors.accentWarm, style = MaterialTheme.typography.bodyMedium)
            }

            if (isDetecting) {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppColors.accent)
                }
            }
        }
    }
}
