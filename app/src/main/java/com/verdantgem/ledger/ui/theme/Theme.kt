package com.verdantgem.ledger.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.theme.defaultTextStyles
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

/**
 * Miuix palette used by the application. This is intentionally not derived
 * from Material 3 dynamic colors so the UI remains stable across wallpapers.
 */
@Immutable
data class LedgerUiColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
)

private val MiuixLightPalette = LedgerUiColorScheme(
    primary = Color(0xFF1677FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF00356B),
    secondary = Color(0xFF5D6B7A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7EDF4),
    onSecondaryContainer = Color(0xFF1B252F),
    tertiary = Color(0xFF9A5D00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE1BA),
    onTertiaryContainer = Color(0xFF3A1F00),
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFEEF0F3),
    onSurfaceVariant = Color(0xFF5F6368),
    outline = Color(0xFF73787E),
    outlineVariant = Color(0xFFD9DDE2),
    error = Color(0xFFC5221F),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF2F3033),
    inverseOnSurface = Color(0xFFF2F2F5),
)

private val MiuixDarkPalette = LedgerUiColorScheme(
    primary = Color(0xFF75ACFF),
    onPrimary = Color(0xFF002E6A),
    primaryContainer = Color(0xFF004A93),
    onPrimaryContainer = Color(0xFFD7E6FF),
    secondary = Color(0xFFB9C6D5),
    onSecondary = Color(0xFF24313D),
    secondaryContainer = Color(0xFF3B4856),
    onSecondaryContainer = Color(0xFFDCE5EE),
    tertiary = Color(0xFFFFB86A),
    onTertiary = Color(0xFF4A2800),
    tertiaryContainer = Color(0xFF6A3D00),
    onTertiaryContainer = Color(0xFFFFDCB4),
    background = Color(0xFF101214),
    onBackground = Color(0xFFE6E8EA),
    surface = Color(0xFF181A1D),
    onSurface = Color(0xFFE6E8EA),
    surfaceVariant = Color(0xFF25282C),
    onSurfaceVariant = Color(0xFFB4B8BE),
    outline = Color(0xFF8F959C),
    outlineVariant = Color(0xFF41454A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFE6E8EA),
    inverseOnSurface = Color(0xFF1A1C1E),
)

private fun materialCompatibilityColors(palette: LedgerUiColorScheme, darkTheme: Boolean) = if (darkTheme) {
    darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondaryContainer,
        tertiary = palette.tertiary,
        onTertiary = palette.onTertiary,
        tertiaryContainer = palette.tertiaryContainer,
        onTertiaryContainer = palette.onTertiaryContainer,
        background = palette.background,
        onBackground = palette.onBackground,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = palette.onSurfaceVariant,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
    )
} else {
    lightColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondaryContainer,
        tertiary = palette.tertiary,
        onTertiary = palette.onTertiary,
        tertiaryContainer = palette.tertiaryContainer,
        onTertiaryContainer = palette.onTertiaryContainer,
        background = palette.background,
        onBackground = palette.onBackground,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = palette.onSurfaceVariant,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
    )
}

private fun miuixColors(palette: LedgerUiColorScheme, darkTheme: Boolean) = if (darkTheme) {
    miuixDarkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryVariant = palette.primary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        background = palette.background,
        onBackground = palette.onBackground,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceSecondary = palette.onSurfaceVariant,
        onSurfaceVariantSummary = palette.onSurfaceVariant.copy(alpha = 0.72f),
        onSurfaceVariantActions = palette.onSurfaceVariant.copy(alpha = 0.55f),
        outline = palette.outline,
        dividerLine = palette.outlineVariant,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
    )
} else {
    miuixLightColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryVariant = palette.primary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        background = palette.background,
        onBackground = palette.onBackground,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceSecondary = palette.onSurfaceVariant,
        onSurfaceVariantSummary = palette.onSurfaceVariant.copy(alpha = 0.72f),
        onSurfaceVariantActions = palette.onSurfaceVariant.copy(alpha = 0.55f),
        outline = palette.outline,
        dividerLine = palette.outlineVariant,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
    )
}

/**
 * 校准后的 Miuix 全局字号阶梯（略微紧凑于 Miuix 原生大字号，同时兼顾手机端可读性与信息密度）。
 */
fun ledgerMiuixTextStyles(): TextStyles = defaultTextStyles(
    main = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    paragraph = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    body1 = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    body2 = TextStyle(fontSize = 14.sp, lineHeight = 19.sp),
    button = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 21.sp),
    footnote1 = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    footnote2 = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    headline1 = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Medium, lineHeight = 23.sp),
    headline2 = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp),
    subtitle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp),
    title1 = TextStyle(fontSize = 30.sp, lineHeight = 38.sp),
    title2 = TextStyle(fontSize = 23.sp, lineHeight = 30.sp),
    title3 = TextStyle(fontSize = 20.sp, lineHeight = 26.sp),
    title4 = TextStyle(fontSize = 18.sp, lineHeight = 24.sp),
)

/** 金额与统计数字统一启用等宽数字（tnum），保证列表与卡片纵向对齐。 */
fun TextStyle.tabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")

val LocalLedgerUiColorScheme = staticCompositionLocalOf { MiuixLightPalette }

/**
 * UI-facing color facade backed by MiuixTheme. Business screens use this
 * facade instead of the Material 3 color scheme, so Material 3 cannot leak
 * wallpaper-derived colors into the rendered UI.
 */
object LedgerUiTheme {
    val colorScheme: LedgerUiColorScheme
        @Composable get() = LocalLedgerUiColorScheme.current

    val ledgerColors: LedgerColors
        @Composable get() = LocalLedgerColors.current
}

@Composable
fun LedgerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (darkTheme) MiuixDarkPalette else MiuixLightPalette
    val colorScheme = materialCompatibilityColors(palette, darkTheme)
    val miuixColorScheme = miuixColors(palette, darkTheme)
    val miuixTextStyles = ledgerMiuixTextStyles()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // 某些 Android 版本会在 Activity 初始化后恢复 decor fitting，
            // 导致透明导航栏下方露出系统背景，形成悬浮底栏的第二层矩形。
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            window.navigationBarDividerColor = Color.Transparent.toArgb()
            // Edge-to-edge 下导航栏必须保持真正透明；否则 Android 会自动绘制
            // 对比度保护层，悬浮底栏下方就会出现一块伪“第二层底栏”。
            window.isNavigationBarContrastEnforced = false
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalDimens provides Dimens(),
        LocalLedgerColors provides if (darkTheme) DarkLedgerColors else LightLedgerColors,
        LocalLedgerUiColorScheme provides palette,
    ) {
        MiuixTheme(colors = miuixColorScheme, textStyles = miuixTextStyles) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                content = {
                    // Miuix provides its own content-color local. Material 3 Text
                    // reads the Material 3 local instead, so bridge it explicitly
                    // or dark mode falls back to black text on dark surfaces.
                    CompositionLocalProvider(
                        LocalContentColor provides miuixColorScheme.onBackground,
                        content = content,
                    )
                }
            )
        }
    }
}
