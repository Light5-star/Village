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
import village.xuhh.`fun`.api.ProductApi
import village.xuhh.`fun`.model.Product
import village.xuhh.`fun`.viewmodel.CartViewModel
import village.xuhh.`fun`.ui.theme.*

@Composable
fun ProductDetailScreen(
    id: Long,
    onBack: () -> Unit,
    requireLogin: ((() -> Unit) -> Unit)
) {
    val api: ProductApi = koinInject()
    val cartViewModel: CartViewModel = koinInject()
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var cartMsg by remember { mutableStateOf<String?>(null) }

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

    // 加入购物车提示
    LaunchedEffect(cartMsg) {
        if (cartMsg != null) cartMsg = null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = product?.name ?: "商品详情",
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
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(product!!.name ?: "", style = MaterialTheme.typography.headlineSmall, color = AppColors.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        product!!.originalPrice?.let {
                            Text("原价：¥$it", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                        }
                        Text("销量：${product!!.sales ?: 0}", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary, modifier = Modifier.padding(top = 4.dp))
                        Spacer(Modifier.height(16.dp))
                        GlassDivider()
                        Spacer(Modifier.height(16.dp))
                        Text(product!!.description ?: "", style = MaterialTheme.typography.bodyLarge, color = AppColors.textPrimary)
                    }
                }

                // 底部操作栏
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    alpha = 0.15f
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("¥${product!!.price ?: 0}", style = MaterialTheme.typography.headlineSmall, color = AppColors.accent)
                        GlassButton(
                            text = "加入购物车",
                            onClick = {
                                requireLogin {
                                    cartViewModel.addToCart(product!!.id ?: 0) {
                                        cartMsg = "已加入购物车"
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
