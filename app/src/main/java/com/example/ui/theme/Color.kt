package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Natural Tones Palette
val NaturalPrimary = Color(0xFF386B1F)       // Forest Olive Green (Primary brand)
val NaturalPrimaryLight = Color(0xFF528734)  // Slightly lighter green
val NaturalPrimaryDark = Color(0xFF204E0C)   // Deep forest green
val NaturalPrimaryContainer = Color(0xFFDDE6D3) // Sage/Moss Container
val NaturalOnPrimaryContainer = Color(0xFF151E0E) // Dark Forest text

val NaturalAccentLime = Color(0xFFB8F397)   // Bright fresh lime accent
val NaturalAccentDark = Color(0xFF151E0E)   // Deep charcoal green for text on lime

val NaturalSecondary = Color(0xFF54634D)    // Slate/Moss secondary
val NaturalSecondaryContainer = Color(0xFFF3F4EE) // Warm soft neutral surface
val NaturalOnSecondaryContainer = Color(0xFF191C19)

val NaturalTertiary = Color(0xFF386568)     // Subtle teal-tinted moss
val NaturalTertiaryContainer = Color(0xFFD8E7E7)

// Neutral Canvas & Surface
val NaturalBackground = Color(0xFFFBFDF8)   // Warm nature off-white
val NaturalSurface = Color(0xFFFFFFFF)      // Pure white card surfaces
val NaturalSurfaceVariant = Color(0xFFF3F4EE) // Soft neutral secondary surface
val NaturalOutline = Color(0xFFDDE6D3)      // Subtle sage border
val NaturalOutlineVariant = Color(0xFFC2C9BD) // Slightly darker outline

val NaturalTextPrimary = Color(0xFF191C19)  // Dark slate green-black
val NaturalTextSecondary = Color(0xFF43493E) // Muted slate secondary text
val NaturalTextMuted = Color(0xFF73796E)    // Tertiary placeholder text

// Functional Result Status Colors
val PassGreen = Color(0xFF2E6B27)
val PassGreenLight = Color(0xFFDDE6D3)
val FailRed = Color(0xFFBA1A1A)
val FailRedLight = Color(0xFFFFDAD6)
val WarningAmber = Color(0xFF7C5800)
val WarningAmberLight = Color(0xFFFFE088)
val InfoBlue = Color(0xFF206487)
val InfoBlueLight = Color(0xFFD4E7F5)

// Compatibility aliases mapping to Natural Tones theme
val NavyPrimary = NaturalPrimary
val NavyLight = NaturalPrimaryLight
val NavyDark = NaturalPrimaryDark
val TealSecondary = NaturalSecondary
val TealLight = NaturalSecondaryContainer
val GoldTertiary = NaturalAccentLime
val GoldDark = NaturalPrimary
val GoldLight = NaturalPrimaryContainer
val BackgroundLight = NaturalBackground
val SurfaceLight = NaturalSurface
val SurfaceVariantLight = NaturalSurfaceVariant
val OutlineLight = NaturalOutline
val TextPrimaryLight = NaturalTextPrimary
val TextSecondaryLight = NaturalTextSecondary
val TextMutedLight = NaturalTextMuted

// Dark Theme Variants
val BackgroundDark = Color(0xFF11140E)
val SurfaceDark = Color(0xFF191C16)
val SurfaceVariantDark = Color(0xFF252921)
val OutlineDark = Color(0xFF3B4036)
val TextPrimaryDark = Color(0xFFE2E4DA)
val TextSecondaryDark = Color(0xFFC3C8BC)
val PrimaryDark = Color(0xFF9DD67E)
