package village.xuhh.`fun`.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import village.xuhh.`fun`.ui.theme.LocalIsLightTheme

@Composable
actual fun HtmlContent(html: String, modifier: Modifier) {
    val isLight = LocalIsLightTheme.current
    val textColor = if (isLight) "#333333" else "#E0E0E0"
    val bgColor = "transparent"

    val styledHtml = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body {
                    color: $textColor;
                    background-color: $bgColor;
                    font-size: 14px;
                    line-height: 1.6;
                    margin: 0;
                    padding: 0;
                    word-wrap: break-word;
                    overflow-wrap: break-word;
                }
                img {
                    max-width: 100%;
                    height: auto;
                    border-radius: 8px;
                    margin: 4px 0;
                }
                a {
                    color: #4CAF50;
                }
                p {
                    margin: 4px 0;
                }
            </style>
        </head>
        <body>$html</body>
        </html>
    """.trimIndent()

    var webViewHeight by remember { mutableStateOf(100.dp) }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.setSupportZoom(false)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                setBackgroundColor(0) // transparent
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.evaluateJavascript("document.body.scrollHeight") { heightStr ->
                            val height = heightStr.trim().removeSuffix(";").toIntOrNull() ?: 0
                            webViewHeight = (height * resources.displayMetrics.density).toInt().dp
                        }
                    }
                }
            }
        },
        update = { webView ->
            webView.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            webView.loadDataWithBaseURL(null, styledHtml, "text/html", "UTF-8", null)
        },
        modifier = modifier.fillMaxWidth().height(webViewHeight)
    )
}
