package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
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
import village.xuhh.`fun`.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLoginClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onOrderClick: () -> Unit = {},
    onAddressClick: () -> Unit = {},
    onChangePasswordClick: () -> Unit = {},
    onCartClick: () -> Unit = {},
    onChatClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onMyActivitiesClick: () -> Unit = {},
    onMyPostsClick: () -> Unit = {}
) {
    val viewModel: AuthViewModel = koinInject()
    val profileViewModel: ProfileViewModel = koinInject()
    val tokenManager: TokenManager = koinInject()
    val uiState by viewModel.uiState.collectAsState()
    val user by profileViewModel.user.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            viewModel.resetState()
        }
    }

    LaunchedEffect(tokenManager.isLoggedIn) {
        if (tokenManager.isLoggedIn) {
            profileViewModel.loadUserInfo()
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
            Spacer(Modifier.height(24.dp))

            if (tokenManager.isLoggedIn) {
                // 头像区域 - 可点击编辑资料
                Surface(
                    modifier = Modifier.size(80.dp).clickable { onEditProfileClick() },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            user?.realName?.firstOrNull()?.uppercase()
                                ?: tokenManager.username?.firstOrNull()?.uppercase()
                                ?: "",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    user?.realName ?: tokenManager.username ?: "",
                    style = MaterialTheme.typography.titleLarge
                )
                user?.email?.let { email ->
                    if (email.isNotEmpty()) {
                        Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 统计卡片
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("订单", onOrderClick)
                    StatItem("活动", onMyActivitiesClick)
                    StatItem("帖子", onMyPostsClick)
                    StatItem("购物车", onCartClick)
                }

                Spacer(Modifier.height(16.dp))

                // 功能列表
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            ProfileMenuItem("编辑资料", onClick = onEditProfileClick, showDivider = true)
                            ProfileMenuItem("我的订单", onClick = onOrderClick, showDivider = true)
                            ProfileMenuItem("我的活动", onClick = onMyActivitiesClick, showDivider = true)
                            ProfileMenuItem("我的帖子", onClick = onMyPostsClick, showDivider = true)
                            ProfileMenuItem("购物车", onClick = onCartClick, showDivider = true)
                            ProfileMenuItem("我的地址", onClick = onAddressClick, showDivider = true)
                            ProfileMenuItem("智能客服", onClick = onChatClick, showDivider = true)
                            ProfileMenuItem("修改密码", onClick = onChangePasswordClick)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(modifier = Modifier.fillMaxWidth()) {
                        ProfileMenuItem(
                            "退出登录",
                            isDestructive = true,
                            onClick = {
                                viewModel.logout()
                                onLogoutClick()
                            }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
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
private fun StatItem(label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable { onClick() }.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label.first().toString(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ProfileMenuItem(title: String, isDestructive: Boolean = false, showDivider: Boolean = false, onClick: () -> Unit = {}) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text("›", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (showDivider) {
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
    }
}
