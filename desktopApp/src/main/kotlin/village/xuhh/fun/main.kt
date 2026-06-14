package village.xuhh.`fun`

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.koin.core.context.GlobalContext
import village.xuhh.`fun`.di.appModule

fun main() = application {
    if (GlobalContext.getOrNull() == null) {
        org.koin.core.context.startKoin {
            modules(appModule)
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "新桃源智界",
    ) {
        App()
    }
}
