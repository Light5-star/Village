package village.xuhh.`fun`

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import village.xuhh.`fun`.api.TokenStorage
import village.xuhh.`fun`.di.appModule
import village.xuhh.`fun`.ui.screens.setAppContext
import village.xuhh.`fun`.ui.screens.setMainActivity

class MainActivity : ComponentActivity() {
    private var lastBackTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setAppContext(this)

        if (GlobalContext.getOrNull() == null) {
            org.koin.core.context.startKoin {
                androidContext(this@MainActivity)
                modules(appModule)
            }
        }

        // 初始化 TokenStorage（需要 Android Context）
        val tokenStorage = GlobalContext.get().get<TokenStorage>()
        tokenStorage.init(this@MainActivity)

        // 注册 Activity 引用给支付功能使用
        setMainActivity(this@MainActivity)

        val navState = NavigationState()

        setContent {
            App(navState = navState)
        }

        onBackPressedDispatcher.addCallback(object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!navState.navigateBack()) {
                    // 在根页面，双击退出
                    val now = System.currentTimeMillis()
                    if (now - lastBackTime < 2000) {
                        finish()
                    } else {
                        lastBackTime = now
                        Toast.makeText(this@MainActivity, "再按一次退出应用", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
