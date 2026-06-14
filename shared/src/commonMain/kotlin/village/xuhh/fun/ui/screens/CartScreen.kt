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
import village.xuhh.`fun`.model.CartItem
import village.xuhh.`fun`.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBack: () -> Unit = {},
    onOrderCreated: () -> Unit = {}
) {
    val viewModel: CartViewModel = koinInject()
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadCart() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("购物车") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } },
                actions = {
                    if (items.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearCart() }) { Text("清空") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        bottomBar = {
            if (items.isNotEmpty()) {
                val selectedItems = items.filter { it.selected == true }
                val totalPrice = selectedItems.sumOf { it.totalPrice ?: 0.0 }
                BottomAppBar {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("已选 ${selectedItems.size} 件", style = MaterialTheme.typography.bodyMedium)
                        Text("¥${(totalPrice * 100).toInt() / 100.0}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.weight(1f))
                        Button(onClick = { /* TODO: 结算 */ }, enabled = selectedItems.isNotEmpty()) {
                            Text("结算(${selectedItems.size})")
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text("购物车是空的", style = MaterialTheme.typography.bodyLarge) }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(padding)) {
                items(items, key = { it.id ?: 0 }) { item ->
                    CartItemCard(item, onUpdateQuantity = { qty -> viewModel.updateQuantity(item.productId ?: 0, qty) }, onRemove = { viewModel.removeItems(listOf(item.productId ?: 0)) })
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(item: CartItem, onUpdateQuantity: (Int) -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(8.dp).height(90.dp)) {
            item.productImage?.let { img ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + "/file/download/" + img,
                    contentDescription = item.productName,
                    modifier = Modifier.width(90.dp).fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(start = 8.dp).weight(1f)) {
                Text(item.productName ?: "", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("¥${item.productPrice ?: 0.0}/${item.productUnit ?: "件"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
                Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if ((item.quantity ?: 1) > 1) onUpdateQuantity((item.quantity ?: 1) - 1) }, modifier = Modifier.size(28.dp)) { Text("-") }
                    Text("${item.quantity ?: 1}", modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { onUpdateQuantity((item.quantity ?: 1) + 1) }, modifier = Modifier.size(28.dp)) { Text("+") }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onRemove) { Text("删除", style = MaterialTheme.typography.bodySmall) }
                Text("小计: ¥${((item.totalPrice ?: 0.0) * 100).toInt() / 100.0}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
