package village.xuhh.`fun`.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object GlassShape {
    val card = RoundedCornerShape(20.dp)
    val cardSmall = RoundedCornerShape(14.dp)
    val button = RoundedCornerShape(12.dp)
    val topBar = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    val chip = RoundedCornerShape(10.dp)
    val dialog = RoundedCornerShape(24.dp)
    val avatar = RoundedCornerShape(16.dp)
    val icon = RoundedCornerShape(12.dp)
}

// 当前主题色快捷访问
object AppColors {
    val dark: Boolean
        @Composable get() = !LocalIsLightTheme.current

    val accent: Color @Composable get() = if (dark) GlassColors.Dark.accent else GlassColors.Light.accent
    val accentSecondary: Color @Composable get() = if (dark) GlassColors.Dark.accentSecondary else GlassColors.Light.accentSecondary
    val accentWarm: Color @Composable get() = if (dark) GlassColors.Dark.accentWarm else GlassColors.Light.accentWarm
    val accentGold: Color @Composable get() = if (dark) GlassColors.Dark.accentGold else GlassColors.Light.accentGold

    val textPrimary: Color @Composable get() = if (dark) GlassColors.Dark.textPrimary else GlassColors.Light.textPrimary
    val textSecondary: Color @Composable get() = if (dark) GlassColors.Dark.textSecondary else GlassColors.Light.textSecondary
    val textHint: Color @Composable get() = if (dark) GlassColors.Dark.textHint else GlassColors.Light.textHint

    val glassBg: Color @Composable get() = if (dark) GlassColors.Dark.glassBackground else GlassColors.Light.glassBackground
    val glassBorder: Color @Composable get() = if (dark) GlassColors.Dark.glassBorder else GlassColors.Light.glassBorder

    val onSurface: Color @Composable get() = if (dark) GlassColors.Dark.onSurface else GlassColors.Light.onSurface
}

val LocalIsLightTheme = compositionLocalOf { true }

@Composable
fun GlassTheme(isLight: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalIsLightTheme provides isLight) {
        val colors = if (isLight) lightColorScheme(
            primary = GlassColors.Light.accent,
            secondary = GlassColors.Light.accentSecondary,
            surface = Color.Transparent,
            background = Color.Transparent,
            error = GlassColors.Light.accentWarm,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onSurface = GlassColors.Light.onSurface,
            onBackground = GlassColors.Light.onSurface
        ) else darkColorScheme(
            primary = GlassColors.Dark.accent,
            secondary = GlassColors.Dark.accentSecondary,
            surface = Color.Transparent,
            background = Color.Transparent,
            error = GlassColors.Dark.accentWarm,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onSurface = GlassColors.Dark.onSurface,
            onBackground = GlassColors.Dark.onSurface
        )
        MaterialTheme(colorScheme = colors, typography = MaterialTheme.typography, content = content)
    }
}

@Composable
fun GradientBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val isLight = LocalIsLightTheme.current
    val colors = if (isLight)
        listOf(GlassColors.Light.gradientStart, GlassColors.Light.gradientMid, GlassColors.Light.gradientEnd)
    else
        listOf(GlassColors.Dark.gradientStart, GlassColors.Dark.gradientMid, GlassColors.Dark.gradientEnd)

    Box(modifier = modifier.background(brush = Brush.linearGradient(colors))) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    alpha: Float = 0.2f,
    cornerRadius: Dp = 20.dp,
    borderAlpha: Float = 0.35f,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val bgColor = AppColors.glassBg
    val borderColor = AppColors.glassBorder
    Surface(
        modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
        shape = RoundedCornerShape(cornerRadius),
        color = bgColor.copy(alpha = alpha),
        border = BorderStroke(1.dp, borderColor.copy(alpha = borderAlpha)),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        content = {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    )
}

@Composable
fun GlassTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val textColor = AppColors.textPrimary
    Surface(
        modifier = Modifier.clip(GlassShape.topBar),
        color = AppColors.glassBg.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, AppColors.glassBorder.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                TextButton(onClick = onBack) {
                    Text("‹", color = textColor, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                title,
                color = textColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            actions()
        }
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimary: Boolean = true
) {
    val accent = AppColors.accent
    val textColor = if (isPrimary) Color.White else accent
    Surface(
        onClick = onClick,
        modifier = modifier.clip(GlassShape.button),
        shape = GlassShape.button,
        color = if (isPrimary) accent.copy(alpha = 0.7f) else AppColors.glassBg.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        enabled = enabled
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(text, color = textColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = AppColors.accent
    Surface(
        onClick = onClick,
        modifier = modifier.clip(GlassShape.chip),
        shape = GlassShape.chip,
        color = if (selected) accent.copy(alpha = 0.5f) else AppColors.glassBg.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.6f) else AppColors.glassBorder.copy(alpha = 0.2f))
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(text, color = AppColors.textPrimary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(0.5.dp).background(AppColors.glassBorder.copy(alpha = 0.15f)))
}

@Composable
fun GlassAvatar(text: String, modifier: Modifier = Modifier, size: Dp = 72.dp) {
    Surface(
        modifier = modifier.size(size).clip(GlassShape.avatar),
        shape = GlassShape.avatar,
        color = AppColors.accent.copy(alpha = 0.3f),
        border = BorderStroke(1.5.dp, AppColors.glassBorder.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, color = AppColors.textPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GlassStatItem(label: String, icon: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = GlassShape.icon,
        color = AppColors.glassBg.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, AppColors.glassBorder.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.width(72.dp).height(68.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(icon, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(label, color = AppColors.textSecondary, style = MaterialTheme.typography.labelSmall)
        }
    }
}

// 统一图标尺寸
object AppIcon {
    const val HOME = "⌂"
    const val ATTRACTION = "◈"
    const val MALL = "⬡"
    const val FORUM = "✦"
    const val PROFILE = "◉"
    const val BACK = "‹"
    const val SEARCH = "⌕"
    const val DISEASE = "✿"
    const val ACTIVITY = "★"
    const val CART = "⬡"
    const val ORDER = "☐"
    const val ADDRESS = "◉"
    const val CHAT = "◈"
    const val PASSWORD = "◈"
    const val EDIT = "✎"
    const val POST = "✎"
    const val SEND = "▸"
}
