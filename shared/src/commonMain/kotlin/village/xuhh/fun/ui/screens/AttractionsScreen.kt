package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import coil3.compose.AsyncImage
import village.xuhh.`fun`.api.AttractionApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Attraction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttractionsScreen(
    onAttractionClick: (Long) -> Unit = {}
) {
    val api: AttractionApi = koinInject()
    var attractions by remember { mutableStateOf<List<Attraction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val response = api.getAttractions()
            if (response.isSuccess && response.data != null) {
                attractions = response.data.records
            }
        } catch (_: Exception) {
            // Handle error
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("景点导览") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(attractions) { attraction ->
                    AttractionListItem(attraction, onClick = { onAttractionClick(attraction.id ?: 0) })
                }
            }
        }
    }
}

@Composable
private fun AttractionListItem(attraction: Attraction, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(120.dp)) {
            attraction.imageUrl?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + "/file/download/" + url,
                    contentDescription = attraction.name,
                    modifier = Modifier.width(140.dp).fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(attraction.name ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                attraction.address?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                }
                attraction.description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
