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
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.AttractionApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Attraction
import village.xuhh.`fun`.ui.theme.*
import village.xuhh.`fun`.ui.util.formatHtmlContent

@Composable
fun AttractionDetailScreen(id: Long, onBack: () -> Unit) {
    val api: AttractionApi = koinInject()
    var attraction by remember { mutableStateOf<Attraction?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(id) {
        try {
            val response = api.getAttraction(id)
            if (response.isSuccess) attraction = response.data
            else error = response.message
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "景点详情",
            onBack = onBack
        )

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(error!!, color = AppColors.accentWarm) }
            attraction != null -> {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    attraction!!.coverImage?.let { url ->
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + url,
                            contentDescription = attraction!!.name,
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(attraction!!.name ?: "", style = MaterialTheme.typography.headlineSmall, color = AppColors.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        attraction!!.address?.let {
                            Text("地址：$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textSecondary)
                        }
                        attraction!!.openTime?.let {
                            Text("开放时间：$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textSecondary, modifier = Modifier.padding(top = 4.dp))
                        }
                        attraction!!.ticketPrice?.let {
                            Text("门票：¥$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.accent, modifier = Modifier.padding(top = 4.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        GlassDivider()
                        Spacer(Modifier.height(16.dp))
                        // 处理 HTML 标签
                        Text(formatHtmlContent(attraction!!.description ?: ""), style = MaterialTheme.typography.bodyLarge, color = AppColors.textPrimary)
                    }
                }
            }
        }
    }
}
