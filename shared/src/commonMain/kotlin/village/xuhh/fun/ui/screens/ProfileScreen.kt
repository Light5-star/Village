package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.TokenManager
import village.xuhh.`fun`.viewmodel.AuthViewModel
import village.xuhh.`fun`.viewmodel.AuthUiState
import village.xuhh.`fun`.viewmodel.ProfileViewModel
import village.xuhh.`fun`.ui.theme.*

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
    onMyPostsClick: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
    isLightTheme: Boolean = false
) {
    val viewModel: AuthViewModel = koinInject()
    val profileViewModel: ProfileViewModel = koinInject()
    val tokenManager: TokenManager = koinInject()
    val uiState by viewModel.uiState.collectAsState()
    val user by profileViewModel.user.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) viewModel.resetState()
    }

    LaunchedEffect(tokenManager.isLoggedIn) {
        if (tokenManager.isLoggedIn) profileViewModel.loadUserInfo()
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        if (tokenManager.isLoggedIn) {
            GlassAvatar(
                text = user?.realName?.firstOrNull()?.uppercase()
                    ?: tokenManager.username?.firstOrNull()?.uppercase()
                    ?: "",
                modifier = Modifier.clickable { onEditProfileClick() }
            )
            Spacer(Modifier.height(12.dp))
            Text(
                user?.realName ?: tokenManager.username ?: "",
                color = AppColors.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            user?.email?.let { email ->
                if (email.isNotEmpty()) {
                    Text(email, color = AppColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                GlassStatItem("订单", "📋", onOrderClick)
                GlassStatItem("活动", "🎯", onMyActivitiesClick)
                GlassStatItem("帖子", "📝", onMyPostsClick)
                GlassStatItem("购物车", "🛒", onCartClick)
            }

            Spacer(Modifier.height(20.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                GlassMenuItem("✏️", "编辑资料", onClick = onEditProfileClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("📦", "我的订单", onClick = onOrderClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("🎯", "我的活动", onClick = onMyActivitiesClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("📝", "我的帖子", onClick = onMyPostsClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("🛒", "购物车", onClick = onCartClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("📍", "我的地址", onClick = onAddressClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("🤖", "智能客服", onClick = onChatClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem("🔒", "修改密码", onClick = onChangePasswordClick)
                GlassDivider(Modifier.padding(horizontal = 16.dp))
                GlassMenuItem(
                    if (isLightTheme) "🌙" else "☀️",
                    if (isLightTheme) "暗黑模式" else "明亮模式",
                    onClick = onToggleTheme
                )
            }

            Spacer(Modifier.height(16.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = { viewModel.logout(); onLogoutClick() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("退出登录", color = AppColors.accentWarm, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(Modifier.height(24.dp))
        } else {
            GlassAvatar(text = "?")
            Spacer(Modifier.height(12.dp))
            Text("未登录", color = AppColors.textPrimary, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(24.dp))
            GlassButton("登录 / 注册", onClick = onLoginClick, isPrimary = true)

            Spacer(Modifier.height(16.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                GlassMenuItem(
                    if (isLightTheme) "🌙" else "☀️",
                    if (isLightTheme) "暗黑模式" else "明亮模式",
                    onClick = onToggleTheme
                )
            }
        }
    }
}

@Composable
private fun GlassMenuItem(icon: String, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 18.sp)
        Spacer(Modifier.width(12.dp))
        Text(title, color = AppColors.textPrimary, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text("›", color = AppColors.textHint, fontSize = 18.sp)
    }
}
