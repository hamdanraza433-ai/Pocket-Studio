package com.mediaflow.downloader.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object DesignTokens {
    // CapCut-style radii: soft, chunky corners on black cards.
    val radiusXs = RoundedCornerShape(8.dp)
    val radiusSm = RoundedCornerShape(12.dp)
    val radiusMd = RoundedCornerShape(16.dp)
    val radiusLg = RoundedCornerShape(20.dp)
    val radiusXl = RoundedCornerShape(24.dp)
    val radiusPill = RoundedCornerShape(999.dp)

    // Consistent 4dp / 8dp Spacing Grid
    val spaceXs = 4.dp
    val spaceSm = 8.dp
    val spaceMd = 12.dp
    val spaceLg = 16.dp
    val spaceXl = 20.dp
    val space2xl = 24.dp
    val space3xl = 32.dp

    /** Standard horizontal screen padding. */
    val screenPadding = 16.dp

    val hairline = 1.dp

    // Accessibility: no interactive element smaller than 48dp.
    val touchTargetMin = 48.dp

    // Standardized Control Heights (all >= touchTargetMin)
    val controlHeight = 52.dp
    val compactControlHeight = 48.dp
    val chipHeight = 48.dp
    val inputHeight = 56.dp
    val iconButtonSize = 48.dp

    /** Bottom navigation bar height (excluding system navigation inset). */
    val bottomNavHeight = 68.dp
}
