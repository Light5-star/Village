package village.xuhh.`fun`.ui.screens

import java.awt.Desktop
import java.net.URI

actual fun openAlipay() {
    try {
        Desktop.getDesktop().browse(URI("https://qr.alipay.com/fkx13741qojunpob0eyr283"))
    } catch (_: Exception) {}
}
