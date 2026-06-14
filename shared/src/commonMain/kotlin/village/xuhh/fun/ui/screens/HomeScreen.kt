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
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Attraction
import village.xuhh.`fun`.model.News
import village.xuhh.`fun`.model.Product
import village.xuhh.`fun`.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAttractionClick: (Long) -> Unit = {},
    onProductClick: (Long) -> Unit = {},
    onNewsClick: (Long) -> Unit = {}
) {
    val viewModel: HomeViewModel = koinInject()
    val homeData by viewModel.homeData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("新桃源智界") },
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 景点推荐
                homeData?.attractions?.takeIf { it.isNotEmpty() }?.let { attractions ->
                    item {
                        SectionTitle("热门景点")
                    }
                    items(attractions.take(4)) { attraction ->
                        AttractionCard(attraction, onClick = { onAttractionClick(attraction.id ?: 0) })
                    }
                }

                // 特产推荐
                homeData?.products?.takeIf { it.isNotEmpty() }?.let { products ->
                    item {
                        SectionTitle("特色特产")
                    }
                    items(products.take(4)) { product ->
                        ProductCard(product, onClick = { onProductClick(product.id ?: 0) })
                    }
                }

                // 最新资讯
                homeData?.news?.takeIf { it.isNotEmpty() }?.let { news ->
                    item {
                        SectionTitle("最新资讯")
                    }
                    items(news.take(4)) { newsItem ->
                        NewsCard(newsItem, onClick = { onNewsClick(newsItem.id ?: 0) })
                    }
                }

                // 无数据占位
                if (homeData == null) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("暂无数据", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun AttractionCard(attraction: Attraction, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(100.dp)) {
            attraction.imageUrl?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + "/file/download/" + url,
                    contentDescription = attraction.name,
                    modifier = Modifier.width(120.dp).fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(attraction.name ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(attraction.description ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(100.dp)) {
            product.imageUrl?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + "/file/download/" + url,
                    contentDescription = product.name,
                    modifier = Modifier.width(120.dp).fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(product.name ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("¥${product.price ?: 0}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun NewsCard(news: News, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(news.title ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(news.summary ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
