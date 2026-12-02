package com.example.mozakerati.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density

/**
 * ثيم التطبيق مع دعم الوضع الليلي وحجم الخط.
 * لتخصيص خط ثابت ضع في assets/fonts/:
 *   app_regular.ttf و (اختياري) app_bold.ttf
 */
@Composable
fun MozakeratiTheme(
    darkTheme: Boolean? = null,
    fontScaleKey: String = "default",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDark = darkTheme ?: isSystemInDarkTheme()
    val colors = if (useDark) DarkColors else LightColors

    val typography = remember {
        val family = loadAppFont(context)
        if (family == null) Typography() else Typography().withFontFamily(family)
    }

    val scale = when (fontScaleKey) {
        "large" -> 1.15f
        "larger" -> 1.3f
        else -> 1f
    }
    val density = LocalDensity.current

    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale * scale
        )
    ) {
        MaterialTheme(
            colorScheme = if (useDark) {
                darkColorScheme(
                    primary = Maroon,
                    onPrimary = NightInk,
                    background = NightBg,
                    onBackground = NightInk,
                    surface = NightCard,
                    onSurface = NightInk
                )
            } else {
                lightColorScheme(
                    primary = Maroon,
                    onPrimary = Cream,
                    background = Cream,
                    onBackground = Ink,
                    surface = CardCream,
                    onSurface = Ink
                )
            },
            typography = typography,
            content = content
        )
    }
}

private fun loadAppFont(context: Context): FontFamily? {
    val files = context.assets.list("fonts")?.toSet().orEmpty()
    if ("app_regular.ttf" !in files) return null
    val bold = if ("app_bold.ttf" in files) "app_bold.ttf" else "app_regular.ttf"
    return FontFamily(
        Font("fonts/app_regular.ttf", context.assets, FontWeight.Normal),
        Font("fonts/$bold", context.assets, FontWeight.Bold)
    )
}

private fun Typography.withFontFamily(family: FontFamily) = copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)
