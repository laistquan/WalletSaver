package com.isep.walletsaver.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LightColorScheme = lightColorScheme(
    primary = LightWalletColors.primary,
    onPrimary = LightWalletColors.primaryInk,
    secondary = LightWalletColors.coral,
    onSecondary = LightWalletColors.ink,
    tertiary = LightWalletColors.mint,
    onTertiary = LightWalletColors.ink,
    background = LightWalletColors.bg,
    onBackground = LightWalletColors.ink,
    surface = LightWalletColors.surface,
    onSurface = LightWalletColors.ink,
    surfaceVariant = LightWalletColors.surface2,
    onSurfaceVariant = LightWalletColors.ink2,
    outline = LightWalletColors.line,
    outlineVariant = LightWalletColors.line2,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkWalletColors.primary,
    onPrimary = DarkWalletColors.primaryInk,
    secondary = DarkWalletColors.coral,
    onSecondary = DarkWalletColors.ink,
    tertiary = DarkWalletColors.mint,
    onTertiary = DarkWalletColors.ink,
    background = DarkWalletColors.bg,
    onBackground = DarkWalletColors.ink,
    surface = DarkWalletColors.surface,
    onSurface = DarkWalletColors.ink,
    surfaceVariant = DarkWalletColors.surface2,
    onSurfaceVariant = DarkWalletColors.ink2,
    outline = DarkWalletColors.line,
    outlineVariant = DarkWalletColors.line2,
)

val LocalWalletColors = staticCompositionLocalOf { LightWalletColors }

object WalletTheme {
    val colors: WalletColors
        @Composable
        @ReadOnlyComposable
        get() = LocalWalletColors.current
}

@Composable
fun WalletSaverTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val walletColors = if (darkTheme) DarkWalletColors else LightWalletColors

    CompositionLocalProvider(LocalWalletColors provides walletColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
