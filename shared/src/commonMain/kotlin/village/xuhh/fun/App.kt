package village.xuhh.`fun`

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import village.xuhh.`fun`.navigation.AppTab
import village.xuhh.`fun`.ui.screens.*
import village.xuhh.`fun`.ui.theme.*

/**
 * 导航状态，用于暴露给 Android 端处理返回键
 */
class NavigationState {
    var currentTab: AppTab = AppTab.HOME
        private set
    var showLogin: Boolean = false
        private set
    var showDetail: DetailRoute? = null
        private set

    internal var onNavigateBack: (() -> Boolean)? = null

    internal fun update(tab: AppTab, login: Boolean, detail: DetailRoute?) {
        currentTab = tab
        showLogin = login
        showDetail = detail
    }

    /** 在首页且没有详情页时返回 true */
    val isAtRoot: Boolean get() = currentTab == AppTab.HOME && showDetail == null && !showLogin

    /** 执行返回操作，返回 true 表示成功返回，false 表示已在根页面 */
    fun navigateBack(): Boolean = onNavigateBack?.invoke() ?: false
}

@Composable
fun rememberNavigationState(): NavigationState {
    return remember { NavigationState() }
}

@Composable
fun App(navState: NavigationState = rememberNavigationState()) {
    var isLightTheme by remember { mutableStateOf(false) }

    GlassTheme(isLight = isLightTheme) {
        val tokenManager: TokenManager = koinInject()
        var currentTab by remember { mutableStateOf(AppTab.HOME) }
        var showLogin by remember { mutableStateOf(false) }
        var showDetail by remember { mutableStateOf<DetailRoute?>(null) }

        // 保持 HomeScreen 的滚动位置
        val homeListState = rememberLazyListState()

        // 同步状态到 navState
        LaunchedEffect(currentTab, showLogin, showDetail) {
            navState.update(currentTab, showLogin, showDetail)
        }

        // 处理返回导航
        navState.onNavigateBack = {
            when {
                showLogin -> { showLogin = false; true }
                showDetail != null -> { showDetail = null; true }
                currentTab != AppTab.HOME -> { currentTab = AppTab.HOME; true }
                else -> false
            }
        }

        val requireLogin: (() -> Unit) -> Unit = { action ->
            if (tokenManager.isLoggedIn) action()
            else showLogin = true
        }

        GradientBackground(modifier = Modifier.fillMaxSize()) {
            if (showLogin) {
                LoginScreen(
                    onLoginSuccess = { showLogin = false },
                    onBack = { showLogin = false }
                )
            } else if (showDetail != null) {
                DetailScreen(
                    route = showDetail!!,
                    onBack = { showDetail = null },
                    requireLogin = requireLogin,
                    onNavigate = { showDetail = it }
                )
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        NavigationBar(
                            containerColor = AppColors.glassBg.copy(alpha = 0.15f),
                            contentColor = AppColors.textPrimary,
                            tonalElevation = 0.dp,
                            modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    icon = {
                                        Text(
                                            tab.icon,
                                            fontSize = 20.sp,
                                            color = if (selected) AppColors.accent else AppColors.textHint
                                        )
                                    },
                                    label = {
                                        Text(
                                            tab.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) AppColors.accent else AppColors.textHint
                                        )
                                    },
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                onAttractionClick = { showDetail = DetailRoute.Attraction(it) },
                                onProductClick = { showDetail = DetailRoute.Product(it) },
                                onNewsClick = { showDetail = DetailRoute.News(it) },
                                onActivityClick = { showDetail = DetailRoute.ActivityList },
                                onDiseaseClick = { showDetail = DetailRoute.Disease }
                            )
                            AppTab.MALL -> MallScreen(
                                onProductClick = { showDetail = DetailRoute.Product(it) }
                            )
                            AppTab.FORUM -> ForumScreen(
                                onPostClick = { showDetail = DetailRoute.ForumPost(it) },
                                onCreatePost = { requireLogin { showDetail = DetailRoute.CreatePost } }
                            )
                            AppTab.PROFILE -> ProfileScreen(
                                onLoginClick = { showLogin = true },
                                onLogoutClick = { currentTab = AppTab.HOME },
                                onOrderClick = { requireLogin { showDetail = DetailRoute.Orders } },
                                onAddressClick = { requireLogin { showDetail = DetailRoute.Addresses } },
                                onChangePasswordClick = { requireLogin { showDetail = DetailRoute.ChangePassword } },
                                onCartClick = { requireLogin { showDetail = DetailRoute.Cart } },
                                onChatClick = { showDetail = DetailRoute.Chat },
                                onEditProfileClick = { requireLogin { showDetail = DetailRoute.EditProfile } },
                                onMyActivitiesClick = { requireLogin { showDetail = DetailRoute.MyActivities } },
                                onMyPostsClick = { requireLogin { showDetail = DetailRoute.MyPosts } },
                                onToggleTheme = { isLightTheme = !isLightTheme },
                                isLightTheme = isLightTheme
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class DetailRoute {
    data class Attraction(val id: Long) : DetailRoute()
    data class Product(val id: Long) : DetailRoute()
    data class News(val id: Long) : DetailRoute()
    data class ForumPost(val id: Long) : DetailRoute()
    data class Activity(val id: Long) : DetailRoute()
    data object Cart : DetailRoute()
    data object Orders : DetailRoute()
    data object Addresses : DetailRoute()
    data object ChangePassword : DetailRoute()
    data object CreatePost : DetailRoute()
    data object Chat : DetailRoute()
    data object ActivityList : DetailRoute()
    data object Disease : DetailRoute()
    data object EditProfile : DetailRoute()
    data object MyActivities : DetailRoute()
    data object MyPosts : DetailRoute()
    data object NewsList : DetailRoute()
    data object AttractionList : DetailRoute()
}

@Composable
private fun DetailScreen(
    route: DetailRoute,
    onBack: () -> Unit,
    requireLogin: ((() -> Unit) -> Unit),
    onNavigate: (DetailRoute) -> Unit
) {
    when (route) {
        is DetailRoute.Attraction -> AttractionDetailScreen(id = route.id, onBack = onBack)
        is DetailRoute.Product -> ProductDetailScreen(
            id = route.id,
            onBack = onBack,
            requireLogin = requireLogin,
            onGoToCart = { onNavigate(DetailRoute.Cart) }
        )
        is DetailRoute.News -> NewsDetailScreen(id = route.id, onBack = onBack)
        is DetailRoute.ForumPost -> ForumPostDetailScreen(id = route.id, onBack = onBack, requireLogin = requireLogin)
        is DetailRoute.Activity -> ActivityDetailScreen(id = route.id, onBack = onBack, requireLogin = requireLogin)
        is DetailRoute.Cart -> CartScreen(onBack = onBack)
        is DetailRoute.Orders -> OrdersScreen(onBack = onBack)
        is DetailRoute.Addresses -> AddressScreen(onBack = onBack)
        is DetailRoute.ChangePassword -> ChangePasswordScreen(onBack = onBack)
        is DetailRoute.CreatePost -> CreatePostScreen(onBack = onBack, onPostCreated = onBack)
        is DetailRoute.Chat -> ChatScreen(onBack = onBack)
        is DetailRoute.ActivityList -> ActivityListScreen(
            onActivityClick = { onNavigate(DetailRoute.Activity(it)) },
            onBack = onBack
        )
        is DetailRoute.Disease -> DiseaseScreen(onBack = onBack)
        is DetailRoute.EditProfile -> EditProfileScreen(onBack = onBack)
        is DetailRoute.MyActivities -> MyActivitiesScreen(onBack = onBack)
        is DetailRoute.MyPosts -> MyPostsScreen(
            onPostClick = { onNavigate(DetailRoute.ForumPost(it)) },
            onBack = onBack
        )
        is DetailRoute.NewsList -> NewsListScreen(
            onNewsClick = { onNavigate(DetailRoute.News(it)) },
            onBack = onBack
        )
        is DetailRoute.AttractionList -> AttractionsScreen(
            onAttractionClick = { onNavigate(DetailRoute.Attraction(it)) },
            onBack = onBack
        )
    }
}
