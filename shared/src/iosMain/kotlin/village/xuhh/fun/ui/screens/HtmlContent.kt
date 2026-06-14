package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import village.xuhh.`fun`.ui.theme.AppColors
import village.xuhh.`fun`.ui.util.formatHtmlContent

@Composable
actual fun HtmlContent(html: String, modifier: Modifier) {
    // 非Android平台使用文本回退
    Text(
        formatHtmlContent(html),
        style = MaterialTheme.typography.bodyLarge,
        color = AppColors.textPrimary,
        modifier = modifier.fillMaxWidth()
    )
}
