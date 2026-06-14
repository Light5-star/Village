package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.api.ProductApi
import village.xuhh.`fun`.model.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MallScreen(
    onProductClick: (Long) -> Unit = {}
) {
    val api: ProductApi = koinInject()
    val scope = rememberCoroutineScope()
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    var keyword by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    fun loadPage(page: Int, reset: Boolean = false) {
        if (isLoading || isLoadingMore) return
        if (reset) isLoading = true else isLoadingMore = true
        scope.launch {
            try {
                val response = api.getProducts(
                    current = page.toLong(),
                    size = 10,
                    keyword = searchQuery.ifBlank { null }
                )
                if (response.isSuccess && response.data != null) {
                    val newItems = response.data.records
                    products = if (reset) newItems else products + newItems
                    currentPage = page
                    hasMore = newItems.size >= 10
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
                isLoadingMore = false
            }
        }
    }

    LaunchedEffect(Unit) { loadPage(1, reset = true) }
    LaunchedEffect(searchQuery) { loadPage(1, reset = true) }

    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (showSearch) {
                        OutlinedTextField(
                            value = keyword,
                            onValueChange = { keyword = it },
                            placeholder = { Text("搜索商品") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        Text("特产商城")
                    }
                },
                actions = {
                    if (showSearch) {
                        TextButton(onClick = { searchQuery = keyword; showSearch = false }) { Text("搜索") }
                        TextButton(onClick = { keyword = ""; if (searchQuery.isNotBlank()) searchQuery = ""; showSearch = false }) { Text("取消") }
                    } else {
                        TextButton(onClick = { showSearch = true }) { Text("搜索") }
                        TextButton(onClick = { loadPage(1, reset = true) }) { Text("刷新") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(products) { product ->
                    ProductListItem(product, onClick = { onProductClick(product.id ?: 0) })
                }
                if (isLoadingMore) {
                    item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(modifier = Modifier.size(24.dp)) } }
                }
                if (!hasMore && products.isNotEmpty()) {
                    item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { Text("没有更多了", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                }
                if (products.isEmpty()) {
                    item { Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) { Text("暂无商品", style = MaterialTheme.typography.bodyLarge) } }
                }
            }

            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            LaunchedEffect(lastVisibleIndex, totalItems) {
                if (lastVisibleIndex >= totalItems - 2 && hasMore && !isLoading && !isLoadingMore) loadPage(currentPage + 1)
            }
        }
    }
}

@Composable
private fun ProductListItem(product: Product, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(120.dp)) {
            product.imageUrl?.let { url ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + "/file/download/" + url,
                    contentDescription = product.name,
                    modifier = Modifier.width(140.dp).fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(product.name ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("¥${product.price ?: 0}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
                product.description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
