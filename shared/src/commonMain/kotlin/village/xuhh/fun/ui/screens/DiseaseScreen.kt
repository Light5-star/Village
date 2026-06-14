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

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("病虫害检测") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 作物类型选择
            Text("选择作物类型", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
                crops.forEach { (key, label) ->
                    FilterChip(selected = selectedKind == key, onClick = { selectedKind = key }, label = { Text(label) })
                }
            }

            // 置信度滑块
            Text("置信度阈值: ${(confidence * 100).toInt() / 100.0}", style = MaterialTheme.typography.titleMedium)
            Slider(value = confidence.toFloat(), onValueChange = { confidence = it.toDouble() }, valueRange = 0.1f..0.9f, steps = 7)

            // 图片选择
            Button(
                onClick = { imagePicker.launch() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploading && !isDetecting
            ) {
                if (isUploading) Text("上传中...") else Text("选择图片")
            }

            // 已选图片预览
            imageUrl?.let { url ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + url,
                            contentDescription = "检测图片",
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                        if (isUploading) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        }
                    }
                }

                // 检测按钮
                Button(
                    onClick = {
                        scope.launch {
                            isDetecting = true
                            error = null
                            result = null
                            try {
                                val response = api.detectImage(url, selectedKind, confidence)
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
                ) {
                    if (isDetecting) Text("检测中...") else Text("开始检测")
                }
            }

            // 检测结果
            result?.let { res ->
                HorizontalDivider()
                Text("检测结果", style = MaterialTheme.typography.titleMedium)
                res.outImg?.let { outImgUrl ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + outImgUrl,
                            contentDescription = "检测结果图",
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                res.label?.let { label ->
                    Text("检测标签: $label", style = MaterialTheme.typography.bodyMedium)
                }
                res.confidence?.let { conf ->
                    Text("置信度: $conf", style = MaterialTheme.typography.bodyMedium)
                }
                res.allTime?.let { time ->
                    Text("检测耗时: ${time}ms", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // 错误提示
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            if (isDetecting) {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
