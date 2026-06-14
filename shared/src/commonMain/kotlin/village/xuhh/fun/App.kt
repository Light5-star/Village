package village.xuhh.`fun`

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.TokenManager
import village.xuhh.`fun`.navigation.AppTab
import village.xuhh.`fun`.ui.screens.*

@Composable
fun App() {
    MaterialTheme {
        val tokenManager: TokenManager = koinInject()
        var currentTab by remember { mutableStateOf(AppTab.HOME) }
        var showLogin by remember { mutableStateOf(false) }
        var showDetail by remember { mutableStateOf<DetailRoute?>(null) }

        // 登录状态恢复：TokenManager 从持久化存储读取，isLoggedIn 自动生效
        // 路由守卫：需要登录的操作
        val requireLogin: (() -> Unit) -> Unit = { action ->
            if (tokenManager.isLoggedIn) action()
            else showLogin = true
        }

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
                bottomBar = {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                icon = {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            tab.iconChar,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                selected = currentTab == tab,
                                onClick = { currentTab = tab }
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
                        AppTab.ATTRACTIONS -> AttractionsScreen(
                            onAttractionClick = { showDetail = DetailRoute.Attraction(it) }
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
                            onMyPostsClick = { requireLogin { showDetail = DetailRoute.MyPosts } }
                        )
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
        is DetailRoute.Product -> ProductDetailScreen(id = route.id, onBack = onBack, requireLogin = requireLogin)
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
    }
}
