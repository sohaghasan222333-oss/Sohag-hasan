package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = NeonPink,
    onPrimary = Color.White,
    secondary = BorderGrey,
    onSecondary = Color.White,
    tertiary = GoldAccent,
    background = DeepBlack,
    onBackground = Color.White,
    surface = CardGreyBg,
    onSurface = Color.White,
    surfaceVariant = DarkGreyBg,
    onSurfaceVariant = Color.LightGray,
    outline = BorderGrey
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for the modern gaming style
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce the neon pink preset
    content: @Composable () -> Unit
) {
    // We enforce our premium esports design system for a unified scoreboard styling
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        dynamicDarkColorScheme(context)
    } else {
        DarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
