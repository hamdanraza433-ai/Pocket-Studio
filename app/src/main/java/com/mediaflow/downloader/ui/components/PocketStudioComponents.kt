package com.mediaflow.downloader.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.theme.CheckerDarkA
import com.mediaflow.downloader.theme.CheckerDarkB
import com.mediaflow.downloader.theme.CheckerLightA
import com.mediaflow.downloader.theme.CheckerLightB
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.ElectricCyan
import com.mediaflow.downloader.theme.RoyalBlue
import com.mediaflow.downloader.theme.StudioGold
import com.mediaflow.downloader.theme.StudioMagenta
import com.mediaflow.downloader.theme.StudioViolet
import com.mediaflow.downloader.theme.TabularTelemetryStyle

/**
 * Official POCKET STUDIO neon Play-Prism logo mark matching the Obsidian & Cyan identity.
 */
@Composable
fun PocketStudioLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Subtle ambient neon cyan/violet aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = 0.24f),
                    StudioViolet.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Outer rounded play-triangle ribbon (Cyan -> Royal Blue -> Violet)
        val outerPath = Path().apply {
            moveTo(w * 0.22f, h * 0.16f)
            quadraticTo(w * 0.22f, h * 0.08f, w * 0.30f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.43f)
            quadraticTo(w * 0.92f, h * 0.50f, w * 0.84f, h * 0.57f)
            lineTo(w * 0.30f, h * 0.88f)
            quadraticTo(w * 0.22f, h * 0.92f, w * 0.22f, h * 0.84f)
            close()
        }

        drawPath(
            path = outerPath,
            brush = Brush.linearGradient(
                colors = listOf(ElectricCyan, RoyalBlue, StudioViolet),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            style = Stroke(
                width = w * 0.145f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Inner crisp cyan highlight triangle
        val innerPath = Path().apply {
            moveTo(w * 0.40f, h * 0.34f)
            lineTo(w * 0.65f, h * 0.50f)
            lineTo(w * 0.40f, h * 0.66f)
            close()
        }

        drawPath(
            path = innerPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF7CF7FF), ElectricCyan),
                start = Offset(w * 0.35f, h * 0.30f),
                end = Offset(w * 0.70f, h * 0.70f)
            )
        )
    }
}

/**
 * Branded top app bar matching Pocket Studio screens:
 * Neon Play-Prism mark + "Pocket Studio" wordmark + optional subtitle/pill + right action slot.
 */
@Composable
fun PocketStudioBrandBar(
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitlePill: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            PocketStudioLogoMark(size = 32.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("Pocket ")
                        }
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("Studio")
                        }
                    },
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    if (subtitlePill) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .clip(DesignTokens.radiusPill)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ElectricCyan, RoyalBlue, StudioMagenta)
                                    )
                                )
                                .padding(horizontal = 7.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = subtitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    } else {
                        Text(
                            text = subtitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.4.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions
        )
    }
}

/**
 * Circular dark glass action button used in top headers across Home, Tools, Studio, and Library.
 */
@Composable
fun StudioCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    badgeDotColor: Color? = null,
    tint: Color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
) {
    Box(modifier = modifier.size(38.dp)) {
        Surface(
            shape = CircleShape,
            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                DesignTokens.hairline,
                if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        if (badgeDotColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(badgeDotColor)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
            )
        }
    }
}

/**
 * Compact dark pill showing Gold Crown + PRO label matching the Tools header.
 */
@Composable
fun StudioProBadge(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = DesignTokens.radiusPill,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .clip(DesignTokens.radiusPill)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = "Pocket Studio Pro",
                tint = StudioGold,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "PRO",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = StudioGold
                )
            )
        }
    }
}

/**
 * Oversized display headline with signature electric cyan / gradient brushstroke underline.
 */
@Composable
fun StudioDisplayHeader(
    title: String,
    modifier: Modifier = Modifier,
    underlineBrush: Brush = Brush.horizontalGradient(listOf(ElectricCyan, RoyalBlue)),
    underlineWidth: Dp = 76.dp,
    badgeText: String? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
    rightSlot: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                if (!badgeText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = TabularTelemetryStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                if (titleTrailing != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    titleTrailing()
                }
            }
            if (underlineWidth > 0.dp) {
                Spacer(modifier = Modifier.height(2.dp))
                Canvas(
                    modifier = Modifier
                        .width(underlineWidth)
                        .height(5.dp)
                ) {
                    drawRoundRect(
                        brush = underlineBrush,
                        topLeft = Offset(0f, 0f),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }
        }

        if (rightSlot != null) {
            rightSlot()
        }
    }
}

/**
 * Glowing circular gradient orb icon button used for Quick Tools and Studio Create actions.
 */
@Composable
fun StudioGradientOrb(
    icon: ImageVector,
    label: String,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    orbSize: Dp = 56.dp,
    badgeSparkle: Boolean = false,
    isNeutral: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(orbSize)
                    .then(
                        if (!isNeutral) {
                            Modifier.shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = gradientColors.first().copy(alpha = 0.55f),
                                spotColor = gradientColors.last().copy(alpha = 0.6f)
                            )
                        } else Modifier
                    )
                    .clip(CircleShape)
                    .background(
                        if (isNeutral) {
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        } else {
                            Brush.linearGradient(gradientColors)
                        }
                    )
                    .then(
                        if (isNeutral) {
                            Modifier.border(
                                DesignTokens.hairline,
                                MaterialTheme.colorScheme.outline,
                                CircleShape
                            )
                        } else {
                            Modifier.border(
                                1.dp,
                                Color.White.copy(alpha = 0.16f),
                                CircleShape
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isNeutral) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    modifier = Modifier.size(orbSize * 0.44f)
                )
            }

            if (badgeSparkle) {
                Text(
                    text = "✦",
                    fontSize = 11.sp,
                    color = ElectricCyan,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subLabel.isNullOrBlank()) {
            Text(
                text = subLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Theme-adaptive transparency checkerboard canvas for image & sticker viewports.
 */
@Composable
fun CheckerboardBackdrop(modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cellA = if (isDark) CheckerDarkA else CheckerLightA
    val cellB = if (isDark) CheckerDarkB else CheckerLightB
    Canvas(modifier = modifier) {
        val cell = 12.dp.toPx()
        val cols = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1
        for (r in 0..rows) {
            for (c in 0..cols) {
                drawRect(
                    color = if ((r + c) % 2 == 0) cellA else cellB,
                    topLeft = Offset(c * cell, r * cell),
                    size = Size(cell, cell)
                )
            }
        }
    }
}

/**
 * Clean surface container with subtle 1dp hairline border and balanced 14dp corners.
 */
@Composable
fun WorkstationPanel(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = DesignTokens.spaceMd,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = DesignTokens.radiusMd
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .border(DesignTokens.hairline, borderColor, shape)
        .background(containerColor)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Disciplined section header with optional eyebrow label and right action slot.
 */
@Composable
fun WorkstationSectionHeader(
    title: String,
    eyebrow: String? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Sleek pill-shaped selectable chip matching the Electric Cyan & Obsidian design system.
 */
@Composable
fun StudioSelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val bg = if (selected) accentColor else MaterialTheme.colorScheme.surface
    val fg = if (selected) {
        if (accentColor.luminance() > 0.55f) Color(0xFF04131A) else Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val border = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier
            .height(DesignTokens.chipHeight)
            .clip(DesignTokens.radiusPill)
            .border(DesignTokens.hairline, border, DesignTokens.radiusPill)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg
            ),
            maxLines = 1
        )
    }
}

/**
 * Compact, consistent switch row for workstation parameter panels.
 */
@Composable
fun StudioSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

data class StudioTabItem(
    val id: Int,
    val label: String,
    val icon: ImageVector? = null,
    val badge: String? = null
)

/**
 * Pill-style horizontal filter/mode tab strip matching the Electric Cyan & Obsidian Pocket Studio UI.
 */
@Composable
fun StudioTabStrip(
    items: List<StudioTabItem>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val selected = item.id == selectedId
            val bgColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
            val fgColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

            Row(
                modifier = Modifier
                    .height(DesignTokens.compactControlHeight)
                    .clip(DesignTokens.radiusPill)
                    .border(DesignTokens.hairline, borderColor, DesignTokens.radiusPill)
                    .background(bgColor)
                    .clickable { onSelect(item.id) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.icon != null) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fgColor
                    ),
                    maxLines = 1
                )
                if (!item.badge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.badge,
                        style = TabularTelemetryStyle.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}

/**
 * Technical spec cell (tabular digits) used inside inspectors, comparisons, and readouts.
 */
@Composable
fun SpecReadoutCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.5.sp
            ),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TabularTelemetryStyle.copy(
                color = accent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Understated, balanced empty-state panel with restrained framing and direct action.
 */
@Composable
fun WorkstationEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    WorkstationPanel(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        contentPadding = DesignTokens.spaceLg
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(DesignTokens.radiusSm)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), DesignTokens.radiusSm),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(DesignTokens.spaceMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(DesignTokens.spaceMd))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
            OutlinedButton(
                onClick = onAction,
                shape = DesignTokens.radiusPill,
                border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.compactControlHeight)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

/**
 * Clean error banner with optional retry CTA.
 */
@Composable
fun WorkstationErrorBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onRetry: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(DesignTokens.spaceMd)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(DesignTokens.spaceSm))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                )
            }
            Spacer(modifier = Modifier.height(DesignTokens.spaceXs))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            )
            if (!actionLabel.isNullOrBlank() && onRetry != null) {
                Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
                Button(
                    onClick = onRetry,
                    shape = DesignTokens.radiusPill,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.height(DesignTokens.compactControlHeight)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
