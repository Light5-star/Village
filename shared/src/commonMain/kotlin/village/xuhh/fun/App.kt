package village.xuhh.`fun`

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import village.xuhh.`fun`.navigation.AppTab
import village.xuhh.`fun`.ui.screens.*

@Composable
fun App() {
    MaterialTheme {
        var currentTab by remember { mutableStateOf(AppTab.HOME) }
        var showLogin by remember { mutableStateOf(false) }

        if (showLogin) {
            LoginScreen(
                onLoginSuccess = { showLogin = false },
                onBack = { showLogin = false }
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
                        AppTab.HOME -> HomeScreen()
                        AppTab.ATTRACTIONS -> AttractionsScreen()
                        AppTab.MALL -> MallScreen()
                        AppTab.FORUM -> ForumScreen()
                        AppTab.PROFILE -> ProfileScreen(
                            onLoginClick = { showLogin = true },
                            onLogoutClick = { currentTab = AppTab.HOME }
                        )
                    }
                }
            }
        }
    }
}
