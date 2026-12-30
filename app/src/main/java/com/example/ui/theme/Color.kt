package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class AppThemeId(val label: String, val swatchHex: Long) {
    ELECTRIC_SKY("Electric Sky", 0xFF3762FE),
    SUNSET_POP("Sunset Pop", 0xFFFF5A5F),
    MINT_ARCADE("Mint Arcade", 0xFF0FA987),
    MIDNIGHT_STUDIO("Midnight Studio", 0xFF7B61FF);

    companion object {
        fun fromName(name: String?): AppThemeId =
            entries.firstOrNull { it.name == name } ?: ELECTRIC_SKY
    }
}

// Brand Accent Tokens
val ElectricCobalt = Color(0xFF3762FE)
val ElectricCoral = Color(0xFFFF5D73)
val ElectricMint = Color(0xFF14B894)
val ElectricAmber = Color(0xFFFFB020)
val ElectricSkySoft = Color(0xFFE7EEFF)

val SlateInk = Color(0xFF14182B)
val SlateMuted = Color(0xFF5D647D)
val PaperCanvas = Color(0xFFF5F7FC)
val SurfacePure = Color(0xFFFFFFFF)
val SurfaceSubtle = Color(0xFFEEF2FA)

// Sunset Pop
val SunsetPrimary = Color(0xFFFF5A5F)
val SunsetSecondary = Color(0xFFFF9F1C)
val SunsetTertiary = Color(0xFF3A86FF)
val SunsetBg = Color(0xFFFFF8F5)

// Mint Arcade
val MintPrimary = Color(0xFF0FA987)
val MintSecondary = Color(0xFF3B82F6)
val MintTertiary = Color(0xFFFF8C42)
val MintBg = Color(0xFFF2FBF9)

// Midnight Studio (Dark)
val MidnightPrimary = Color(0xFF8C75FF)
val MidnightSecondary = Color(0xFF2CE0B8)
val MidnightTertiary = Color(0xFFFF7A93)
val MidnightBg = Color(0xFF0F1221)
val MidnightSurface = Color(0xFF181C32)
val MidnightSurfaceHigh = Color(0xFF232844)

private val ElectricSkyScheme = lightColorScheme(
    primary = ElectricCobalt,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF0E2270),
    secondary = ElectricCoral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0E5),
    onSecondaryContainer = Color(0xFF5C0A18),
    tertiary = ElectricMint,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD2F7EE),
    onTertiaryContainer = Color(0xFF054537),
    background = PaperCanvas,
    onBackground = SlateInk,
    surface = SurfacePure,
    onSurface = SlateInk,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = SlateMuted,
    outline = Color(0xFFD0D7EA),
    outlineVariant = Color(0xFFE4E9F5),
    error = Color(0xFFD92D4A),
    onError = Color.White,
)

private val SunsetPopScheme = lightColorScheme(
    primary = SunsetPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE1DF),
    onPrimaryContainer = Color(0xFF5A0B0E),
    secondary = SunsetSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECC9),
    onSecondaryContainer = Color(0xFF4F2F00),
    tertiary = SunsetTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCEAFF),
    onTertiaryContainer = Color(0xFF082D69),
    background = SunsetBg,
    onBackground = Color(0xFF231817),
    surface = Color.White,
    onSurface = Color(0xFF231817),
    surfaceVariant = Color(0xFFFAECE8),
    onSurfaceVariant = Color(0xFF6B534E),
    outline = Color(0xFFE5CEC8),
    outlineVariant = Color(0xFFF2E2DD),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val MintArcadeScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCBF5EA),
    onPrimaryContainer = Color(0xFF043D30),
    secondary = MintSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E8FF),
    onSecondaryContainer = Color(0xFF092A5E),
    tertiary = MintTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE4D1),
    onTertiaryContainer = Color(0xFF592500),
    background = MintBg,
    onBackground = Color(0xFF102420),
    surface = Color.White,
    onSurface = Color(0xFF102420),
    surfaceVariant = Color(0xFFE3F2EE),
    onSurfaceVariant = Color(0xFF43635C),
    outline = Color(0xFFC1DBD4),
    outlineVariant = Color(0xFFD8EBE6),
    error = Color(0xFFD92D4A),
    onError = Color.White,
)

private val MidnightStudioScheme = darkColorScheme(
    primary = MidnightPrimary,
    onPrimary = Color(0xFF160B47),
    primaryContainer = Color(0xFF2F236B),
    onPrimaryContainer = Color(0xFFE5DEFF),
    secondary = MidnightSecondary,
    onSecondary = Color(0xFF00382C),
    secondaryContainer = Color(0xFF0F4C40),
    onSecondaryContainer = Color(0xFFC2FFEF),
    tertiary = MidnightTertiary,
    onTertiary = Color(0xFF4A0718),
    tertiaryContainer = Color(0xFF5E1B2B),
    onTertiaryContainer = Color(0xFFFFD8E0),
    background = MidnightBg,
    onBackground = Color(0xFFF0F2FF),
    surface = MidnightSurface,
    onSurface = Color(0xFFF0F2FF),
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = Color(0xFFA7B0CC),
    outline = Color(0xFF394066),
    outlineVariant = Color(0xFF282E4D),
    error = Color(0xFFFF6B81),
    onError = Color(0xFF42000B),
)

fun colorSchemeFor(themeId: AppThemeId): ColorScheme = when (themeId) {
    AppThemeId.ELECTRIC_SKY -> ElectricSkyScheme
    AppThemeId.SUNSET_POP -> SunsetPopScheme
    AppThemeId.MINT_ARCADE -> MintArcadeScheme
    AppThemeId.MIDNIGHT_STUDIO -> MidnightStudioScheme
}
