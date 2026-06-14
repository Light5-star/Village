package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.TokenManager
import village.xuhh.`fun`.viewmodel.AuthViewModel
import village.xuhh.`fun`.viewmodel.AuthUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLoginClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onOrderClick: () -> Unit = {},
    onAddressClick: () -> Unit = {},
    onChangePasswordClick: () -> Unit = {},
    onCartClick: () -> Unit = {},
    onChatClick: () -> Unit = {}
) {
    val viewModel: AuthViewModel = koinInject()
    val tokenManager: TokenManager = koinInject()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            if (tokenManager.isLoggedIn) {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            tokenManager.username?.firstOrNull()?.uppercase() ?: "",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(tokenManager.username ?: "", style = MaterialTheme.typography.titleLarge)

                Spacer(Modifier.height(24.dp))

                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    ProfileMenuItem("我的订单", onClick = onOrderClick)
                    ProfileMenuItem("购物车", onClick = onCartClick)
                    ProfileMenuItem("我的地址", onClick = onAddressClick)
                    ProfileMenuItem("智能客服", onClick = onChatClick)
                    ProfileMenuItem("我的活动") {}
                    ProfileMenuItem("我的建议") {}
                    ProfileMenuItem("修改密码", onClick = onChangePasswordClick)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ProfileMenuItem("退出登录", isDestructive = true) {
                        viewModel.logout()
                        onLogoutClick()
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("?", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("未登录", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(24.dp))
                Button(onClick = onLoginClick) {
                    Text("登录 / 注册")
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(title: String, isDestructive: Boolean = false, onClick: () -> Unit = {}) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}
