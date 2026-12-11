package app.clone.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Space { val s1 = 4.dp; val s2 = 8.dp; val s3 = 12.dp; val s4 = 16.dp; val s6 = 24.dp; val s8 = 32.dp; val s12 = 48.dp }

object Radius {
    val sm = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(16.dp)
    val lg = RoundedCornerShape(24.dp)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val pill = RoundedCornerShape(CornerSize(percent = 50))
}

object Motion { const val Fast = 150; const val Base = 250; const val Slow = 350 }

object Layout {
    val MinTouchTarget = 48.dp
    val DefaultIcon = 56.dp
    val DockHeight = 84.dp
    val SearchPillHeight = 48.dp
    val TabBarHeight = 56.dp
    val Hairline = 1.dp
}

data class AppTypography(
    val label: TextStyle, val body: TextStyle, val title: TextStyle, val headline: TextStyle,
    val display: TextStyle, val clockHome: TextStyle, val clockLock: TextStyle,
)

/** UI font and clock font are replaced at runtime by the user's Google Font choice (feature: Google Fonts picker). */
fun appTypography(ui: FontFamily = FontFamily.Default, clock: FontFamily = FontFamily.Default) = AppTypography(
    label = TextStyle(fontFamily = ui, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    body = TextStyle(fontFamily = ui, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    title = TextStyle(fontFamily = ui, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    headline = TextStyle(fontFamily = ui, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    display = TextStyle(fontFamily = ui, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
    clockHome = TextStyle(fontFamily = clock, fontSize = 56.sp, lineHeight = 60.sp, fontWeight = FontWeight.SemiBold),
    clockLock = TextStyle(fontFamily = clock, fontSize = 96.sp, lineHeight = 96.sp, fontWeight = FontWeight.Light),
)

val LocalColors = staticCompositionLocalOf { DarkColors }
val LocalType = staticCompositionLocalOf { appTypography() }

object AppTheme {
    val colors: AppColors @Composable get() = LocalColors.current
    val type: AppTypography @Composable get() = LocalType.current
}

@Composable
fun AppTheme(
    dark: Boolean = isSystemInDarkTheme(),
    colors: AppColors = if (dark) DarkColors else LightColors, // swap in ambient / Material You colours here
    typography: AppTypography = appTypography(),
    content: @Composable () -> Unit,
) = CompositionLocalProvider(LocalColors provides colors, LocalType provides typography, content = content)
