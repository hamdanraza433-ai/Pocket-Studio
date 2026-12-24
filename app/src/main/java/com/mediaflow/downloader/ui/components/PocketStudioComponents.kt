package com.mediaflow.downloader.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.R
import com.mediaflow.downloader.theme.CapCutOnAccent
import com.mediaflow.downloader.theme.CheckerDarkA
import com.mediaflow.downloader.theme.CheckerDarkB
import com.mediaflow.downloader.theme.CheckerLightA
import com.mediaflow.downloader.theme.CheckerLightB
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.GradientCyan
import com.mediaflow.downloader.theme.PocketStudioTheme
import com.mediaflow.downloader.theme.TabularTelemetryStyle

/**
 * Official POCKET STUDIO application logo mark rendered from the brand icon asset.
 */
@Composable
fun PocketStudioLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_pocket_studio_logo),
        contentDescription = "Pocket Studio Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape((size.value * 0.24f).dp))
    )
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
 * CapCut-style card: charcoal surface on the black canvas (white card in
 * light theme), soft 16dp corners and a subtle hairline border.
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
        .let {
            if (onClick != null) {
                it
                    .defaultMinSize(minHeight = DesignTokens.touchTargetMin)
                    .semantics { role = Role.Button }
                    .clickable(onClick = onClick)
            } else {
                it
            }
        }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Bold section header with optional cyan eyebrow label and right action slot.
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
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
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
 * Pill-shaped selectable chip. Selected chips use the cyan gradient (or the
 * given [accentColor]) with bold contrasting text; unselected chips sit on
 * the card surface. Minimum 48dp touch target.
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
    val useGradient = selected && accentColor == MaterialTheme.colorScheme.primary
    val fg = when {
        !selected -> MaterialTheme.colorScheme.onSurfaceVariant
        useGradient || accentColor.luminance() > 0.3f -> CapCutOnAccent
        else -> Color.White
    }
    val border = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier
            .height(DesignTokens.chipHeight)
            .clip(DesignTokens.radiusPill)
            .border(DesignTokens.hairline, border, DesignTokens.radiusPill)
            .then(
                when {
                    useGradient -> Modifier.background(GradientCyan)
                    selected -> Modifier.background(accentColor)
                    else -> Modifier.background(MaterialTheme.colorScheme.surface)
                }
            )
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            // Decorative: the chip label already names the action.
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg
            ),
            maxLines = 1
        )
    }
}

/**
 * Full-width gradient call-to-action button (cyan by default; pass any
 * Category gradient from the theme). Minimum 52dp touch target.
 */
@Composable
fun StudioGradientButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    gradient: Brush = GradientCyan,
    contentColor: Color = CapCutOnAccent
) {
    val fg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(DesignTokens.controlHeight)
            .clip(DesignTokens.radiusPill)
            .then(
                if (enabled) Modifier.background(gradient)
                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
            )
            .semantics { role = Role.Button }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = fg
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Switch row for parameter panels. Whole row toggles; minimum 56dp height.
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
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(value = checked, role = Role.Switch) { onCheckedChange(it) }
            .padding(vertical = 8.dp),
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        Switch(
            checked = checked,
            // Row owns the toggle semantics; switch is visual only.
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CapCutOnAccent,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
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
 * Pill-style horizontal filter/mode tab strip. Selected tab is a cyan
 * gradient pill with bold black text; every tab is a 48dp touch target.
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
            val fgColor = if (selected) CapCutOnAccent else MaterialTheme.colorScheme.onSurfaceVariant
            val borderColor = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant

            Row(
                modifier = Modifier
                    .height(DesignTokens.compactControlHeight)
                    .clip(DesignTokens.radiusPill)
                    .border(DesignTokens.hairline, borderColor, DesignTokens.radiusPill)
                    .then(
                        if (selected) Modifier.background(GradientCyan)
                        else Modifier.background(MaterialTheme.colorScheme.surface)
                    )
                    .semantics {
                        role = Role.Tab
                        this.selected = selected
                    }
                    .clickable { onSelect(item.id) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.icon != null) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fgColor
                    ),
                    maxLines = 1
                )
                if (!item.badge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${item.badge})",
                        style = TabularTelemetryStyle.copy(
                            fontSize = 12.sp,
                            color = if (selected) CapCutOnAccent.copy(alpha = 0.8f)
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
                fontSize = 12.sp
            ),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TabularTelemetryStyle.copy(
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Empty-state card with a gradient icon well and a direct filled action.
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
                    .size(48.dp)
                    .clip(DesignTokens.radiusMd)
                    .background(GradientCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    // Decorative: title text next to it carries the meaning.
                    contentDescription = null,
                    tint = CapCutOnAccent,
                    modifier = Modifier.size(24.dp)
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
            StudioGradientButton(label = actionLabel, onClick = onAction)
        }
    }
}

/**
 * Error banner with optional retry CTA.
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
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.height(DesignTokens.compactControlHeight)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (dark = primary CapCut look, plus a light-theme check)
// ---------------------------------------------------------------------------

@Preview(name = "Components — Dark", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PocketStudioComponentsDarkPreview() {
    PocketStudioTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(DesignTokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceMd)
        ) {
            WorkstationSectionHeader(title = "Create", eyebrow = "Pocket Studio")
            StudioTabStrip(
                items = listOf(
                    StudioTabItem(0, "Video"),
                    StudioTabItem(1, "Image", badge = "12"),
                    StudioTabItem(2, "Audio")
                ),
                selectedId = 0,
                onSelect = {}
            )
            Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.spaceSm)) {
                StudioSelectableChip(label = "1080p", selected = true, onClick = {})
                StudioSelectableChip(label = "720p", selected = false, onClick = {})
            }
            WorkstationPanel {
                StudioSwitchRow(
                    title = "Download over Wi-Fi only",
                    subtitle = "Pause downloads on mobile data",
                    checked = true,
                    onCheckedChange = {}
                )
                Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
                Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.spaceLg)) {
                    SpecReadoutCell(label = "Size", value = "24.6 MB")
                    SpecReadoutCell(label = "Format", value = "MP4")
                }
            }
            StudioGradientButton(label = "Download", onClick = {}, icon = Icons.Filled.Download)
            WorkstationEmptyState(
                icon = Icons.Filled.Folder,
                title = "Nothing here yet",
                description = "Your downloads and creations will appear in your library.",
                actionLabel = "Start creating",
                onAction = {}
            )
            WorkstationErrorBanner(
                title = "Download failed",
                message = "The link could not be reached. Check your connection and try again.",
                actionLabel = "Retry",
                onRetry = {}
            )
        }
    }
}

@Preview(name = "Components — Light", showBackground = true, backgroundColor = 0xFFF5F5F7)
@Composable
private fun PocketStudioComponentsLightPreview() {
    PocketStudioTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(DesignTokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceMd)
        ) {
            WorkstationSectionHeader(title = "Create", eyebrow = "Pocket Studio")
            Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.spaceSm)) {
                StudioSelectableChip(label = "1080p", selected = true, onClick = {})
                StudioSelectableChip(label = "720p", selected = false, onClick = {})
            }
            StudioGradientButton(label = "Download", onClick = {}, icon = Icons.Filled.Download)
        }
    }
}
