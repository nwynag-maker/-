package com.example.mozakerati.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ألوان التطبيق (من الأيقونة)
val Maroon = Color(0xFF6B1A22)

// الوضع النهاري
val LightBg = Color(0xFFF5F0E9)
val LightCard = Color(0xFFFAF7F2)
val LightInk = Color(0xFF1C1C1C)

// الوضع الليلي
val NightBg = Color(0xFF1A1412)
val NightCard = Color(0xFF2A2220)
val NightInk = Color(0xFFF5F0E9)
val NightMuted = Color(0xFFB8A99A)

data class AppColors(
    val background: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color = Maroon,
    val isDark: Boolean = false
)

val LightColors = AppColors(
    background = LightBg,
    card = LightCard,
    ink = LightInk,
    muted = LightInk.copy(alpha = 0.65f),
    isDark = false
)

val DarkColors = AppColors(
    background = NightBg,
    card = NightCard,
    ink = NightInk,
    muted = NightMuted,
    isDark = true
)

val LocalAppColors = staticCompositionLocalOf { LightColors }

// الأسماء القديمة صارت تتبع الوضع الحالي تلقائيًا (نهاري/ليلي).
// تُستخدم داخل الدوال المركّبة (Composable) فقط.
val Cream: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.background

val CardCream: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.card

val Ink: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.ink
