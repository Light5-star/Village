package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import village.xuhh.`fun`.model.Order
import village.xuhh.`fun`.viewmodel.OrderViewModel
import village.xuhh.`fun`.ui.theme.*

@Composable
fun OrdersScreen(onBack: () -> Unit = {}) {
    val viewModel: OrderViewModel = koinInject()
    val orders by viewModel.orders.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("全部", "待支付", "待发货", "已发货", "已完成")

    LaunchedEffect(selectedTab) {
        val status = when (selectedTab) {
            1 -> 1; 2 -> 2; 3 -> 3; 4 -> 4; else -> null
        }
        viewModel.loadOrders(status)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(title = "我的订单", onBack = onBack)

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            tabs.forEachIndexed { index, title ->
                GlassChip(text = title, selected = selectedTab == index, onClick = { selectedTab = index })
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else if (orders.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("暂无订单", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary) }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(orders) { order -> OrderCard(order, onCancel = { viewModel.cancelOrder(order.id ?: 0) }, onConfirm = { viewModel.confirmOrder(order.id ?: 0) }) }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onCancel: () -> Unit, onConfirm: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(order.orderNo ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = AppColors.textSecondary)
                Text(order.statusDesc ?: "", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
            }
            order.orderItems?.forEach { item ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("${item.productName} x${item.quantity}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), color = AppColors.textPrimary)
                    Text("¥${item.totalPrice ?: 0.0}", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary)
                }
            }
            GlassDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("实付: ¥${((order.actualAmount ?: 0.0) * 100).toInt() / 100.0}", style = MaterialTheme.typography.titleSmall, color = AppColors.accent)
                Row {
                    when (order.orderStatus) {
                        1 -> GlassButton(text = "取消", onClick = onCancel, isPrimary = false)
                        3 -> GlassButton(text = "确认收货", onClick = onConfirm)
                    }
                }
            }
        }
    }
}
