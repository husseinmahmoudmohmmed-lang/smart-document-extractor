package com.example.sde.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

// ألوان هادئة كما في المواصفات
private val Primary = Color(0xFF2F6F73)
private val OnPrimary = Color(0xFFFFFFFF)
private val Secondary = Color(0xFF5B6B7A)
private val Background = Color(0xFFF7F9FA)
private val Surface = Color(0xFFFFFFFF)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    background = Background,
    surface = Surface,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CCFD3),
    onPrimary = Color(0xFF003739),
    secondary = Color(0xFFB7C6D3),
)

/**
 * الثيم الرئيسي للتطبيق. الاتجاه مفروض من اليمين إلى اليسار (RTL)
 * لأن واجهة التطبيق عربية بالكامل.
 */
@Composable
fun SmartDocumentExtractorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    androidx.compose.runtime.CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}
