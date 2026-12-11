package app.clone.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Role-based colours. Values come from design/tokens.json; only accent roles change on rebrand. */
@Immutable
data class AppColors(
    val bg: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val borderInput: Color,
    val text: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val scrim: Color,
    val glassFill: Color,
    val glassStroke: Color,
    val onGlass: Color,
)

val DarkColors = AppColors(
    bg = Color(0xFF131313), surface = Color(0xFF1A1A1A), surfaceRaised = Color(0xFF2D3037),
    border = Color(0xFF454952), borderInput = Color(0xFF8B909B),
    text = Color(0xFFF2F2F4), textMuted = Color(0xFFA9ADB8),
    accent = Color(0xFF6FB7A8), onAccent = Color(0xFF08201B),
    danger = Color(0xFFFF7B7B), success = Color(0xFF3DD68C), warning = Color(0xFFF5C451),
    scrim = Color(0xFF000000), glassFill = Color(0xFFFFFFFF), glassStroke = Color(0xFFFFFFFF),
    onGlass = Color(0xFFFFFFFF),
)

val LightColors = AppColors(
    bg = Color(0xFFF4F7F9), surface = Color(0xFFFFFFFF), surfaceRaised = Color(0xFFDFE8EC),
    border = Color(0xFFB8C4CC), borderInput = Color(0xFF66737D),
    text = Color(0xFF14181C), textMuted = Color(0xFF4A5560),
    accent = Color(0xFF1F6F60), onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFB3261E), success = Color(0xFF17703F), warning = Color(0xFF7A4F00),
    scrim = Color(0xFF000000), glassFill = Color(0xFFFFFFFF), glassStroke = Color(0xFFFFFFFF),
    onGlass = Color(0xFFFFFFFF),
)

object Alpha {
    const val GlassFill = 0.18f
    const val GlassStroke = 0.32f
    const val ScrimWallpaper = 0.35f
    const val ScrimLock = 0.28f
    const val Disabled = 0.38f
    const val Pressed = 0.12f
}
