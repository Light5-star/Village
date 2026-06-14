package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.AttractionApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Attraction

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(attraction?.name ?: "景点详情", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("返回") }
                }
            )
        }
    ) { padding ->
        when {
            isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            error != null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(error!!, color = MaterialTheme.colorScheme.error) }
            attraction != null -> {
                Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                    attraction!!.imageUrl?.let { url ->
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + "/file/download/" + url,
                            contentDescription = attraction!!.name,
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(attraction!!.name ?: "", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        attraction!!.address?.let {
                            Text("地址：$it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        attraction!!.openTime?.let {
                            Text("开放时间：$it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        }
                        attraction!!.ticketPrice?.let {
                            Text("门票：¥$it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(16.dp))
                        Text(attraction!!.description ?: "", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
