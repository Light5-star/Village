package village.xuhh.`fun`.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

private var appContext: Context? = null
private var mainActivity: Activity? = null

fun setAppContext(context: Context?) {
    appContext = context
}

fun setMainActivity(activity: Activity?) {
    mainActivity = activity
}

actual fun openAlipay() {
    val context = appContext ?: return
    val qrCode = "https://qr.alipay.com/fkx13741qojunpob0eyr283"

    try {
        val encodedQrCode = URLEncoder.encode(qrCode, "UTF-8")
        val alipayUrl = "alipayqr://platformapi/startapp?saId=10000007&qrcode=$encodedQrCode"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(alipayUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        // 降级跳转网页版
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(qrCode)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // 跳转失败静默处理
        }
    }
}