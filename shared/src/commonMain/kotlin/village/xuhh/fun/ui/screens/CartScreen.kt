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
import village.xuhh.`fun`.ui.theme.*

@Composable
fun CartScreen(
    onBack: () -> Unit = {},
    onOrderCreated: () -> Unit = {}
) {
    val viewModel: CartViewModel = koinInject()
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }

    // 本地选中状态（覆盖服务端的 selected 字段）
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    // 当 items 变化时，默认选中已有的 selected=true 的商品
    LaunchedEffect(items) {
        val serverSelected = items.filter { it.selected == true }.mapNotNull { it.productId }
        if (serverSelected.isNotEmpty() && selectedIds.isEmpty()) {
            selectedIds = serverSelected.toSet()
        }
    }

    LaunchedEffect(Unit) { viewModel.loadCart() }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "购物车",
            onBack = onBack,
            actions = {
                if (items.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // 全选/取消全选
                        val allSelected = items.isNotEmpty() && items.all { selectedIds.contains(it.productId ?: 0) }
                        TextButton(onClick = {
                            selectedIds = if (allSelected) emptySet() else items.mapNotNull { it.productId }.toSet()
                        }) { Text(if (allSelected) "取消全选" else "全选", color = AppColors.textPrimary) }
                        TextButton(onClick = { showClearDialog = true }) { Text("清空", color = AppColors.accentWarm) }
                    }
                }
            }
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("购物车是空的", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary) }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(items, key = { it.id ?: 0 }) { item ->
                    CartItemCard(
                        item = item,
                        isSelected = selectedIds.contains(item.productId ?: 0),
                        onSelectChange = { selected ->
                            selectedIds = if (selected) selectedIds + (item.productId ?: 0) else selectedIds - (item.productId ?: 0)
                        },
                        onUpdateQuantity = { qty -> viewModel.updateQuantity(item.productId ?: 0, qty) },
                        onRemove = { viewModel.removeItems(listOf(item.productId ?: 0)) }
                    )
                }
            }

            // 底部结算栏
            val selectedItems = items.filter { selectedIds.contains(it.productId ?: 0) }
            val totalPrice = selectedItems.sumOf { it.totalPrice ?: 0.0 }
            GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.15f, cornerRadius = 0.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("已选 ${selectedItems.size} 件", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary)
                    Text("¥${(totalPrice * 100).toInt() / 100.0}", style = MaterialTheme.typography.titleMedium, color = AppColors.accent)
                    Spacer(Modifier.weight(1f))
                    GlassButton(
                        text = "结算(${selectedItems.size})",
                        onClick = { openAlipay() },
                        enabled = selectedItems.isNotEmpty()
                    )
                }
            }
        }
    }

    // 清空购物车确认弹窗
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("清空购物车", color = AppColors.textPrimary) },
            text = { Text("确定要清空购物车中的所有商品吗？此操作不可撤销。", color = AppColors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearCart()
                    selectedIds = emptySet()
                    showClearDialog = false
                }) { Text("确定清空", color = AppColors.accentWarm) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("取消", color = AppColors.textSecondary) }
            }
        )
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    isSelected: Boolean,
    onSelectChange: (Boolean) -> Unit,
    onUpdateQuantity: (Int) -> Unit,
    onRemove: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(90.dp)) {
            // 选择框
            Checkbox(
                checked = isSelected,
                onCheckedChange = onSelectChange,
                modifier = Modifier.align(Alignment.CenterVertically).padding(start = 8.dp),
                colors = CheckboxDefaults.colors(checkedColor = AppColors.accent)
            )
            // 商品图片
            item.productImage?.let { img ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + img,
                    contentDescription = item.productName,
                    modifier = Modifier.width(80.dp).fillMaxHeight().padding(vertical = 8.dp),
                    contentScale = ContentScale.Crop
                )
            }
            // 商品信息
            Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp).weight(1f)) {
                Text(item.productName ?: "", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = AppColors.textPrimary)
                Text("¥${item.productPrice ?: 0.0}/${item.productUnit ?: "件"}", style = MaterialTheme.typography.bodySmall, color = AppColors.accent, modifier = Modifier.padding(top = 2.dp))
                Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if ((item.quantity ?: 1) > 1) onUpdateQuantity((item.quantity ?: 1) - 1) }, modifier = Modifier.size(28.dp)) { Text("-", color = AppColors.textPrimary) }
                    Text("${item.quantity ?: 1}", modifier = Modifier.padding(horizontal = 8.dp), color = AppColors.textPrimary)
                    IconButton(onClick = { onUpdateQuantity((item.quantity ?: 1) + 1) }, modifier = Modifier.size(28.dp)) { Text("+", color = AppColors.textPrimary) }
                }
            }
            // 右侧：删除 + 小计
            Column(modifier = Modifier.padding(end = 12.dp, top = 10.dp, bottom = 10.dp), horizontalAlignment = Alignment.End) {
                TextButton(onClick = onRemove) { Text("删除", style = MaterialTheme.typography.bodySmall, color = AppColors.accentWarm) }
                Text("小计: ¥${((item.totalPrice ?: 0.0) * 100).toInt() / 100.0}", style = MaterialTheme.typography.bodySmall, color = AppColors.accent)
            }
        }
    }
}
