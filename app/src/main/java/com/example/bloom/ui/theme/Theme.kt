package com.example.bloom.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Updated DarkColorScheme using Bloom colors
private val DarkColorScheme = darkColorScheme(
    primary = BloomPinkDark, // Menggunakan pink yang lebih gelap untuk dark mode
    onPrimary = BloomTextOnPink,
    primaryContainer = Color(0xFF5E2A3A), // Shade pink yang sangat gelap untuk container
    onPrimaryContainer = BloomPinkContainer,
    secondary = BloomPinkDark,
    onSecondary = BloomTextOnPink,
    tertiary = BloomPinkDark, // Samakan dengan primary atau secondary untuk konsistensi
    onTertiary = BloomTextOnPink,
    background = Color(0xFF1C1B1F), // Latar belakang gelap standar
    onBackground = BloomPageBackground, // Teks terang di atas latar gelap
    surface = Color(0xFF2C2B2F), // Permukaan sedikit lebih terang dari background
    onSurface = BloomPageBackground,
    error = Color(0xFFCF6679), // Warna error standar untuk tema gelap
    onError = Color(0xFF000000) // Teks hitam di atas warna error
)

// Updated LightColorScheme using Bloom colors
private val LightColorScheme = lightColorScheme(
    primary = BloomPinkPrimary,
    onPrimary = BloomTextOnPink,
    primaryContainer = BloomPinkContainer,
    onPrimaryContainer = BloomPinkDark, // Teks pink gelap di atas container pink muda
    secondary = BloomPinkPrimary, // Bisa disamakan dengan primary atau variasi lain
    onSecondary = BloomTextOnPink,
    tertiary = BloomPinkPrimary, // Bisa disamakan dengan primary atau variasi lain
    onTertiary = BloomTextOnPink,
    background = BloomPageBackground,
    onBackground = BloomTextDark,
    surface = BloomWhite, // Untuk Card agar terlihat putih bersih di atas background
    onSurface = BloomTextDark,
    error = Color(0xFFB00020), // Warna error standar
    onError = Color.White // Teks putih di atas warna error
)

@Composable
fun BloomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    // Kita set false untuk dynamicColor agar tema pink kita yang dominan,
    // kecuali jika Anda secara spesifik ingin warna wallpaper mengambil alih.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Mengatur warna status bar dan navigation bar agar serasi dengan tema
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb() // Warna status bar = pink primer
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
            // Untuk navigation bar, Anda bisa memilih warna yang sesuai, misalnya background atau surface
            // window.navigationBarColor = colorScheme.background.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Pastikan Anda memiliki file Typography.kt
        shapes = Shapes,         // Pastikan Anda memiliki file Shapes.kt
        content = content
    )
}
