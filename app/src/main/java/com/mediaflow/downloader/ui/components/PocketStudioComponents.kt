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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.theme.CheckerDarkA
import com.mediaflow.downloader.theme.CheckerDarkB
import com.mediaflow.downloader.theme.CheckerLightA
import com.mediaflow.downloader.theme.CheckerLightB
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.LightBackground
import com.mediaflow.downloader.theme.StudioPine
import com.mediaflow.downloader.theme.StudioTerracotta
import com.mediaflow.downloader.theme.TabularTelemetryStyle

/**
 * Geometric POCKET STUDIO mark:
 * Deep Pine square chassis + Ivory folded-corner pocket frame + Terracotta play prism.
 */
@Composable
fun PocketStudioLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val s = w / 72f

        drawRoundRect(
            color = StudioPine,
            topLeft = Offset.Zero,
            size = this.size,
            cornerRadius = CornerRadius(14f * s, 14f * s)
        )

        val framePath = Path().apply {
            moveTo(19f * s, 24f * s)
            cubicTo(19f * s, 20.5f * s, 21f * s, 18.5f * s, 24.5f * s, 18.5f * s)
            lineTo(42.5f * s, 18.5f * s)
            lineTo(53f * s, 29f * s)
            lineTo(53f * s, 48f * s)
            cubicTo(53f * s, 51.5f * s, 51f * s, 53.5f * s, 47.5f * s, 53.5f * s)
            lineTo(24.5f * s, 53.5f * s)
            cubicTo(21f * s, 53.5f * s, 19f * s, 51.5f * s, 19f * s, 48f * s)
            close()
        }
        drawPath(
            path = framePath,
            color = LightBackground,
            style = Stroke(width = 4.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val foldPath = Path().apply {
            moveTo(42.5f * s, 18.5f * s)
            lineTo(42.5f * s, 29f * s)
            lineTo(53f * s, 29f * s)
        }
        drawPath(
            path = foldPath,
            color = LightBackground,
            style = Stroke(width = 3.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val prism = Path().apply {
            moveTo(30f * s, 29f * s)
            lineTo(43.5f * s, 36.5f * s)
            lineTo(30f * s, 44f * s)
            close()
        }
        drawPath(path = prism, color = StudioTerracotta)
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
 * Clean desktop-inspired workstation panel with 1dp hairline border and 8dp corners.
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
 * Disciplined section header with optional uppercase eyebrow and right action slot.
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
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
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
 * Compact, crisp 30dp selectable chip replacing oversized Material FilterChips.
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
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier
            .height(DesignTokens.chipHeight)
            .clip(DesignTokens.radiusSm)
            .border(DesignTokens.hairline, border, DesignTokens.radiusSm)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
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
 * Crisp horizontal workstation segmented switcher.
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
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { item ->
            val selected = item.id == selectedId
            val bgColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
            val fgColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

            Row(
                modifier = Modifier
                    .height(DesignTokens.compactControlHeight)
                    .clip(DesignTokens.radiusSm)
                    .border(DesignTokens.hairline, borderColor, DesignTokens.radiusSm)
                    .background(bgColor)
                    .clickable { onSelect(item.id) }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.icon != null) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fgColor
                    ),
                    maxLines = 1
                )
                if (!item.badge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = item.badge,
                        style = TabularTelemetryStyle.copy(
                            fontSize = 10.sp,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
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
                    .size(36.dp)
                    .clip(DesignTokens.radiusSm)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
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
                shape = DesignTokens.radiusSm,
                border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.compactControlHeight)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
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
                    shape = DesignTokens.radiusSm,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.height(DesignTokens.compactControlHeight)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
