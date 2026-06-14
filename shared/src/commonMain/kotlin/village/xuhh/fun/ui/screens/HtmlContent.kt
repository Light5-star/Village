package village.xuhh.`fun`.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Platform-specific HTML content renderer.
 * On Android, uses WebView for proper HTML rendering.
 * On other platforms, falls back to plain text with basic HTML tag removal.
 */
@Composable
expect fun HtmlContent(html: String, modifier: Modifier = Modifier)
