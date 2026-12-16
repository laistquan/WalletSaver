package com.isep.walletsaver.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class WalletColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val primary: Color,
    val primarySoft: Color,
    val coral: Color,
    val coralSoft: Color,
    val mint: Color,
    val mintSoft: Color,
    val sky: Color,
    val skySoft: Color,
    val lav: Color,
    val lavSoft: Color,
    val pink: Color,
    val pinkLight: Color,
    val pinkSoft: Color,
    val isDark: Boolean,
)

val InkDeep = Color(0xFF2B2342)

val LightWalletColors = WalletColors(
    bg = Color(0xFFFFF2D9),
    surface = Color(0xFFFFFCF6),
    surface2 = Color(0xFFFFF6E7),
    ink = Color(0xFF2B2342),
    ink2 = Color(0xFF7A6E94),
    ink3 = Color(0xFFA99FC2),
    line = Color(0xFF2B2342),
    primary = Color(0xFFFFC83D),
    primarySoft = Color(0xFFFFE7A3),
    coral = Color(0xFFFF6F81),
    coralSoft = Color(0xFFFFD7DD),
    mint = Color(0xFF3DD6BC),
    mintSoft = Color(0xFFC9F4EC),
    sky = Color(0xFF5BC8F0),
    skySoft = Color(0xFFD3EEFF),
    lav = Color(0xFFB69CFF),
    lavSoft = Color(0xFFE8DEFF),
    pink = Color(0xFFFFA0C0),
    pinkLight = Color(0xFFFFD3E0),
    pinkSoft = Color(0xFFFFE2EC),
    isDark = false,
)

val DarkWalletColors = WalletColors(
    bg = Color(0xFF17122C),
    surface = Color(0xFF2A2148),
    surface2 = Color(0xFF342A58),
    ink = Color(0xFFFFF4E2),
    ink2 = Color(0xFFBDB1DC),
    ink3 = Color(0xFF8E82B2),
    line = Color(0xFF0C0919),
    primary = Color(0xFFFFD24A),
    primarySoft = Color(0xFF57431D),
    coral = Color(0xFFFF7C8E),
    coralSoft = Color(0xFF55283B),
    mint = Color(0xFF42E2C7),
    mintSoft = Color(0xFF1D4A47),
    sky = Color(0xFF69CDFF),
    skySoft = Color(0xFF1E3B58),
    lav = Color(0xFFC3ACFF),
    lavSoft = Color(0xFF3C2E66),
    pink = Color(0xFFFF9DC2),
    pinkLight = Color(0xFFFFB6D0),
    pinkSoft = Color(0xFF4A2A42),
    isDark = true,
)
