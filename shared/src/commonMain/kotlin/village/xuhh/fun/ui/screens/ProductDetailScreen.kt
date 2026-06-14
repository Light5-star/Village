package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.api.ProductApi
import village.xuhh.`fun`.model.Product
import village.xuhh.`fun`.viewmodel.CartViewModel
import village.xuhh.`fun`.ui.theme.*
import village.xuhh.`fun`.ui.util.formatHtmlContent

@Composable
fun ProductDetailScreen(
    id: Long,
    onBack: () -> Unit,
    requireLogin: ((() -> Unit) -> Unit),
    onGoToCart: (() -> Unit)? = null
) {
    val api: ProductApi = koinInject()
    val cartViewModel: CartViewModel = koinInject()
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCartDialog by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        try {
            val response = api.getProduct(id)
            if (response.isSuccess) product = response.data
            else error = response.message
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "商品详情",
            onBack = onBack
        )

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(error!!, color = AppColors.accentWarm) }
            product != null -> {
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    product!!.coverImage?.let { url ->
                        AsyncImage(
                            model = HttpClientFactory.BASE_URL + url,
                            contentDescription = product!!.name,
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(product!!.name ?: "", style = MaterialTheme.typography.headlineSmall, color = AppColors.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        // 当前价格
                        Text("¥${product!!.price ?: 0}", style = MaterialTheme.typography.headlineSmall, color = AppColors.accent, fontWeight = FontWeight.Bold)
                        product!!.originalPrice?.let { orig ->
                            if (orig > (product!!.price ?: 0.0)) {
                                Text("原价：¥$orig", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("销量：${product!!.sales ?: 0}", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        Spacer(Modifier.height(16.dp))
                        GlassDivider()
                        Spacer(Modifier.height(16.dp))
                        Text(formatHtmlContent(product!!.description ?: ""), style = MaterialTheme.typography.bodyLarge, color = AppColors.textPrimary)
                    }
                }

                // 底部操作栏：加购物车 + 立即购买
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    alpha = 0.15f
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassButton(
                            text = "加入购物车",
                            onClick = {
                                requireLogin {
                                    cartViewModel.addToCart(product!!.id ?: 0) {
                                        showCartDialog = true
                                    }
                                }
                            },
                            isPrimary = false,
                            modifier = Modifier.weight(1f)
                        )
                        GlassButton(
                            text = "立即购买",
                            onClick = {
                                requireLogin {
                                    cartViewModel.addToCart(product!!.id ?: 0) {
                                        onGoToCart?.invoke()
                                    }
                                }
                            },
                            isPrimary = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // 加入购物车成功弹窗
    if (showCartDialog) {
        AlertDialog(
            onDismissRequest = { showCartDialog = false },
            title = { Text("已加入购物车", color = AppColors.textPrimary) },
            confirmButton = {
                TextButton(onClick = {
                    showCartDialog = false
                    onGoToCart?.invoke()
                }) { Text("去购物车", color = AppColors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showCartDialog = false }) { Text("继续逛逛", color = AppColors.textSecondary) }
            }
        )
    }
}
