package com.isep.walletsaver.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class WalletColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val line2: Color,
    val primary: Color,
    val primaryInk: Color,
    val primarySoft: Color,
    val coral: Color,
    val coralInk: Color,
    val coralSoft: Color,
    val mint: Color,
    val mintInk: Color,
    val mintSoft: Color,
    val link: Color,
)

val LightWalletColors = WalletColors(
    bg = Color(0xFFF7F4EF),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF1ECE4),
    surface3 = Color(0xFFE9E3DA),
    ink = Color(0xFF23202E),
    ink2 = Color(0xFF6E6877),
    ink3 = Color(0xFFA19CAA),
    line = Color(0xFFE8E1D8),
    line2 = Color(0xFFD6CEC3),
    primary = Color(0xFFF2BC45),
    primaryInk = Color(0xFF3D2E0A),
    primarySoft = Color(0xFFFBF0D2),
    coral = Color(0xFFE2707E),
    coralInk = Color(0xFF9B3C49),
    coralSoft = Color(0xFFFAEAEC),
    mint = Color(0xFF2EA98F),
    mintInk = Color(0xFF1F6B5C),
    mintSoft = Color(0xFFE2F3EE),
    link = Color(0xFF9A650B),
)

val DarkWalletColors = WalletColors(
    bg = Color(0xFF121019),
    surface = Color(0xFF1C1926),
    surface2 = Color(0xFF262231),
    surface3 = Color(0xFF322D3E),
    ink = Color(0xFFF4F0E8),
    ink2 = Color(0xFFADA7B8),
    ink3 = Color(0xFF7A7488),
    line = Color(0xFF2D2838),
    line2 = Color(0xFF3A3448),
    primary = Color(0xFFF4C558),
    primaryInk = Color(0xFF2E2208),
    primarySoft = Color(0xFF3A2F1B),
    coral = Color(0xFFF08A96),
    coralInk = Color(0xFFF5B0B8),
    coralSoft = Color(0xFF3A242A),
    mint = Color(0xFF5AC8B0),
    mintInk = Color(0xFF9BE3D3),
    mintSoft = Color(0xFF1A3B35),
    link = Color(0xFFF4C558),
)
