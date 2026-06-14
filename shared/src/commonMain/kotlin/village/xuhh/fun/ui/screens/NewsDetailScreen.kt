package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.api.NewsApi
import village.xuhh.`fun`.model.News
import village.xuhh.`fun`.ui.theme.*

@Composable
fun NewsDetailScreen(id: Long, onBack: () -> Unit) {
    val api: NewsApi = koinInject()
    var news by remember { mutableStateOf<News?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(id) {
        try {
            val response = api.getNews(id)
            if (response.isSuccess) news = response.data
            else error = response.message
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = news?.title ?: "资讯详情",
            onBack = onBack
        )

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(error!!, color = AppColors.accentWarm) }
            news != null -> {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    news!!.coverImage?.let { url ->
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + url,
                            contentDescription = news!!.title,
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(news!!.title ?: "", style = MaterialTheme.typography.headlineSmall, color = AppColors.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        Row {
                            news!!.author?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary) }
                            Spacer(Modifier.width(12.dp))
                            news!!.createTime?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary) }
                        }
                        Spacer(Modifier.height(16.dp))
                        GlassDivider()
                        Spacer(Modifier.height(16.dp))
                        Text(news!!.content ?: "", style = MaterialTheme.typography.bodyLarge, color = AppColors.textPrimary)
                    }
                }
            }
        }
    }
}
