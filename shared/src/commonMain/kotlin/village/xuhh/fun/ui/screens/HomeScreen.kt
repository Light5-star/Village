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
    onNewsClick: (Long) -> Unit = {},
    onActivityClick: () -> Unit = {},
    onDiseaseClick: () -> Unit = {}
) {
    val viewModel: HomeViewModel = koinInject()
    val homeData by viewModel.homeData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadHomeData() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("新桃源智界") },
                actions = {
                    TextButton(onClick = { viewModel.loadHomeData() }) { Text("刷新") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        if (isLoading && homeData == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                // 快捷入口
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        QuickEntry("景点", onClick = { /* 已在景点Tab */ })
                        QuickEntry("活动", onClick = onActivityClick)
                        QuickEntry("商城", onClick = { /* 已在商城Tab */ })
                        QuickEntry("病虫害", onClick = onDiseaseClick)
                    }
                }

                // 推荐景点
                homeData?.recommendAttractions?.takeIf { it.isNotEmpty() }?.let { attractions ->
                    item { SectionTitle("推荐景点") }
                    items(attractions) { attraction ->
                        AttractionCard(attraction, onClick = { onAttractionClick(attraction.id ?: 0) })
                    }
                }

                // 热门景点
                homeData?.hotAttractions?.takeIf { it.isNotEmpty() }?.let { attractions ->
                    item { SectionTitle("热门景点") }
                    items(attractions) { attraction ->
                        AttractionCard(attraction, onClick = { onAttractionClick(attraction.id ?: 0) })
                    }
                }

                // 推荐商品
                homeData?.featuredProducts?.takeIf { it.isNotEmpty() }?.let { products ->
                    item { SectionTitle("特色特产") }
                    items(products) { product ->
                        ProductCard(product, onClick = { onProductClick(product.id ?: 0) })
                    }
                }

                // 热销商品
                homeData?.hotProducts?.takeIf { it.isNotEmpty() }?.let { products ->
                    item { SectionTitle("热销商品") }
                    items(products) { product ->
                        ProductCard(product, onClick = { onProductClick(product.id ?: 0) })
                    }
                }

                // 置顶资讯
                homeData?.topNews?.takeIf { it.isNotEmpty() }?.let { news ->
                    item { SectionTitle("置顶资讯") }
                    items(news) { newsItem ->
                        NewsCard(newsItem, onClick = { onNewsClick(newsItem.id ?: 0) })
                    }
                }

                // 推荐资讯
                homeData?.featuredNews?.takeIf { it.isNotEmpty() }?.let { news ->
                    item { SectionTitle("推荐资讯") }
                    items(news) { newsItem ->
                        NewsCard(newsItem, onClick = { onNewsClick(newsItem.id ?: 0) })
                    }
                }

                val hasData = homeData?.let {
                    it.recommendAttractions.orEmpty().isNotEmpty() ||
                    it.hotAttractions.orEmpty().isNotEmpty() ||
                    it.featuredProducts.orEmpty().isNotEmpty() ||
                    it.hotProducts.orEmpty().isNotEmpty() ||
                    it.topNews.orEmpty().isNotEmpty() ||
                    it.featuredNews.orEmpty().isNotEmpty()
                } ?: false

                if (!hasData) {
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
    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun QuickEntry(label: String, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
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
