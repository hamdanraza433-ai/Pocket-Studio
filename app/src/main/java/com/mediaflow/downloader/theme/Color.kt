package com.mediaflow.downloader.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// POCKET STUDIO — CapCut-style palette
// Pure black canvas, bold white text, electric cyan-teal accent, and one
// vivid gradient per tool category. Other screens should prefer
// MaterialTheme.colorScheme for surfaces/text and the Category* / Gradient*
// tokens below for colorful category tiles, chips and CTAs.
// ---------------------------------------------------------------------------

// Core canvas (dark)
val CapCutBlack = Color(0xFF000000)          // App background (pure black)
val CapCutCard = Color(0xFF141416)           // Card / surface on black
val CapCutCardElevated = Color(0xFF1E1E21)   // Elevated card / surfaceVariant
val CapCutCardHighlight = Color(0xFF2A2A2E)  // Highest container / pressed
val CapCutBorder = Color(0xFF333338)         // Outline on black
val CapCutBorderSubtle = Color(0xFF222226)   // Hairline divider on black
val CapCutWhite = Color(0xFFFFFFFF)          // Primary text on black
val CapCutTextSecondary = Color(0xFFB8B8BE)  // Secondary text on black
val CapCutTextTertiary = Color(0xFF8E8E96)   // Tertiary / hint text on black

// Electric cyan-teal accent
val CapCutCyan = Color(0xFF00E5CC)           // Primary accent (dark theme)
val CapCutCyanBright = Color(0xFF00F5D4)     // Gradient start / glow
val CapCutCyanDeep = Color(0xFF00B8A9)       // Gradient end / pressed
val CapCutBlue = Color(0xFF00B4FF)           // Cyan-gradient partner / secondary
val CapCutOnAccent = Color(0xFF000000)       // Text/icons on cyan fills
val CapCutCyanContainer = Color(0xFF00332C)  // Tonal cyan container (dark)
val CapCutOnCyanContainer = Color(0xFF7DF9E8)

// Light-theme accent: same hue, deepened so it stays readable on white.
val CapCutCyanLight = Color(0xFF009B84)      // Primary accent (light theme)
val CapCutCyanLightContainer = Color(0xFFCCF7EF)
val CapCutOnCyanLightContainer = Color(0xFF00382F)

// Category solids — one vivid color per tool family.
val CategoryPurple = Color(0xFF8B5CF6)
val CategoryOrange = Color(0xFFFF7A1A)
val CategoryPink = Color(0xFFFF4D8D)
val CategoryBlue = Color(0xFF2E9BFF)
val CategoryGreen = Color(0xFF22C55E)
val CategoryRed = Color(0xFFFF4747)
val CategoryYellow = Color(0xFFFFC61A)
val CategoryCyan = CapCutCyan

// Category gradients — use for tiles, chips, icon wells and hero CTAs.
// Text on these gradients should be white, except GradientCyan/GradientYellow
// which take black text (CapCutOnAccent).
val GradientCyan: Brush = Brush.linearGradient(listOf(CapCutCyanBright, CapCutCyanDeep))
val GradientPurple: Brush = Brush.linearGradient(listOf(Color(0xFFB07CFF), Color(0xFF6D28D9)))
val GradientOrange: Brush = Brush.linearGradient(listOf(Color(0xFFFFB03A), Color(0xFFFF5E1A)))
val GradientPink: Brush = Brush.linearGradient(listOf(Color(0xFFFF7EB6), Color(0xFFFF2E7E)))
val GradientBlue: Brush = Brush.linearGradient(listOf(Color(0xFF38C6FF), Color(0xFF2563EB)))
val GradientGreen: Brush = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A)))
val GradientRed: Brush = Brush.linearGradient(listOf(Color(0xFFFF7A6B), Color(0xFFE11D48)))
val GradientYellow: Brush = Brush.linearGradient(listOf(Color(0xFFFFE14D), Color(0xFFFFA61A)))

/** Ordered category gradients for grids that cycle colors by index. */
val CategoryGradients: List<Brush> = listOf(
    GradientCyan, GradientPurple, GradientOrange, GradientPink,
    GradientBlue, GradientGreen, GradientRed, GradientYellow
)

/** Ordered category solids matching [CategoryGradients] by index. */
val CategoryColors: List<Color> = listOf(
    CategoryCyan, CategoryPurple, CategoryOrange, CategoryPink,
    CategoryBlue, CategoryGreen, CategoryRed, CategoryYellow
)

// Premium / semantic
val StudioGold = Color(0xFFFFC61A)           // Premium badge / Crown accent
val StudioCrimson = Color(0xFFE11D48)        // Error (light)
val StudioRoseMuted = Color(0xFFFF6B81)      // Error (dark)

// Light Mode Surfaces (clean white + soft neutral grey, cyan accent)
val LightBackground = Color(0xFFF5F5F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFECECF0)
val LightSurfaceHighlight = Color(0xFFDFDFE6)
val LightBorder = Color(0xFFC9C9D2)
val LightBorderSubtle = Color(0xFFE4E4EA)
val LightOnBackground = Color(0xFF0A0A0C)
val LightOnSurface = Color(0xFF121216)
val LightOnSurfaceVariant = Color(0xFF55555F)

// Dark Mode Surfaces (pure black + charcoal cards)
val DarkBackground = CapCutBlack
val DarkSurface = CapCutCard
val DarkSurfaceElevated = CapCutCardElevated
val DarkSurfaceHighlight = CapCutCardHighlight
val DarkBorder = CapCutBorder
val DarkBorderSubtle = CapCutBorderSubtle
val DarkOnBackground = CapCutWhite
val DarkOnSurface = CapCutWhite
val DarkOnSurfaceVariant = CapCutTextSecondary

// Semantic Media & Studio Surface Tokens
val MediaFrameDark = Color(0xFF0A0A0C)
val CheckerLightA = Color(0xFFE8E8EC)
val CheckerLightB = Color(0xFFF7F7F9)
val CheckerDarkA = Color(0xFF1A1A1E)
val CheckerDarkB = Color(0xFF26262B)

// Platform brand accents (mockup CTAs — keep true brand colors)
val WhatsAppBrandGreen = Color(0xFF00A884)
val WhatsAppHeaderGreen = Color(0xFF008069)
val XBrandBlue = Color(0xFF1D9BF0)
val NewsBrandCrimson = Color(0xFF991B1B)
val SocialBrandRose = Color(0xFFE11D48)

// ---------------------------------------------------------------------------
// Legacy aliases (pre-redesign Emerald/Mint names still referenced by other
// screens). Remapped onto the cyan-teal system so those screens pick up the
// new palette without code changes. Prefer the CapCut*/Category* names in
// new code.
// ---------------------------------------------------------------------------
val EmeraldDeep = CapCutCyanLight
val EmeraldBright = CapCutCyanDeep
val MintFresh = CapCutCyan
val MintGlow = CapCutCyanBright
val MintSoftLight = CapCutCyanLightContainer
val MintSoftDark = CapCutCyanContainer
val StudioCobalt = CategoryBlue
val StudioSkyMuted = Color(0xFF38C6FF)
val StudioPine = CapCutCyanLight
val StudioPineBright = CapCutCyan
val StudioTerracotta = CategoryOrange
val StudioAmberWarm = StudioGold
