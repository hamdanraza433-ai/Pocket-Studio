package com.mediaflow.downloader.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.DownloadStatus
import com.mediaflow.downloader.data.model.MediaFormat
import com.mediaflow.downloader.data.model.MediaInfo
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.data.model.Platform
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.MediaFrameDark
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.util.FormatUtils
import com.mediaflow.downloader.util.MediaStoreUtils

@Composable
fun MediaPreviewCard(
    mediaInfo: MediaInfo,
    onDownloadClick: (MediaFormat) -> Unit,
    modifier: Modifier = Modifier,
    existingDownload: DownloadItem? = null
) {
    val context = LocalContext.current
    val breakdown = remember(mediaInfo) { mediaInfo.getBreakdownSummary() }

    val videoFormats = remember(mediaInfo) {
        mediaInfo.formats.filter { it.mediaType == MediaType.VIDEO }
    }
    val audioFormats = remember(mediaInfo) {
        mediaInfo.formats.filter { it.mediaType == MediaType.AUDIO }
    }
    val imageFormats = remember(mediaInfo) {
        mediaInfo.formats.filter { it.mediaType == MediaType.IMAGE }
    }

    // View mode: 0 = Single / Best Quality, 1 = Download Separately (Item Breakdown)
    var selectedViewMode by remember(mediaInfo) {
        mutableIntStateOf(if (breakdown.totalItems > 1) 1 else 0)
    }

    val availableTabs = remember(videoFormats, audioFormats, imageFormats) {
        mutableListOf<MediaType>().apply {
            if (videoFormats.isNotEmpty()) add(MediaType.VIDEO)
            if (audioFormats.isNotEmpty()) add(MediaType.AUDIO)
            if (imageFormats.isNotEmpty()) add(MediaType.IMAGE)
        }
    }

    var selectedTypeIndex by remember(mediaInfo) { mutableIntStateOf(0) }
    var showAdvancedOptions by remember { mutableStateOf(false) }

    val currentMediaType = availableTabs.getOrElse(selectedTypeIndex) {
        availableTabs.firstOrNull() ?: MediaType.VIDEO
    }

    val currentFormats = remember(currentMediaType, videoFormats, audioFormats, imageFormats) {
        when (currentMediaType) {
            MediaType.VIDEO -> videoFormats
            MediaType.AUDIO -> audioFormats
            MediaType.IMAGE -> imageFormats
        }
    }

    var selectedFormat by remember(currentFormats) {
        mutableStateOf(currentFormats.firstOrNull())
    }

    LaunchedEffect(currentFormats) {
        if (selectedFormat == null || !currentFormats.contains(selectedFormat)) {
            selectedFormat = currentFormats.firstOrNull()
        }
    }

    // Selected state for individual items in "Download Separately" mode
    val selectedItemIds = remember(breakdown) {
        mutableStateMapOf<Int, Boolean>().apply {
            breakdown.items.forEach { this[it.index] = true }
        }
    }

    WorkstationPanel(
        modifier = modifier,
        contentPadding = 0.dp
    ) {
        // 1. Media Thumbnail & Status Badges (flat, zero gradient scrim)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.spaceMd)
                .aspectRatio(16f / 9f)
                .clip(DesignTokens.radiusSm)
                .background(MediaFrameDark)
        ) {
            if (!mediaInfo.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = mediaInfo.thumbnailUrl,
                    contentDescription = mediaInfo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Box(
                    modifier = Modifier.matchParentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (currentMediaType) {
                            MediaType.VIDEO -> Icons.Default.Videocam
                            MediaType.AUDIO -> Icons.Default.Audiotrack
                            MediaType.IMAGE -> Icons.Default.Image
                        },
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            PlatformBadge(
                platform = mediaInfo.platform,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(DesignTokens.spaceSm)
            )

            if (mediaInfo.durationSeconds > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(DesignTokens.spaceSm)
                        .clip(DesignTokens.radiusXs)
                        .background(MediaFrameDark.copy(alpha = 0.88f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = FormatUtils.formatDuration(mediaInfo.durationSeconds),
                        color = Color.White,
                        style = TabularTelemetryStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        // 2. Title, Author & Stream Breakdown Line
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.spaceMd)
        ) {
            Text(
                text = mediaInfo.title.ifBlank { "Media Stream" },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(DesignTokens.spaceXs))

            val metaParts = buildList {
                if (mediaInfo.author.isNotBlank()) add(mediaInfo.author)
                if (breakdown.videoCount > 0) add("${breakdown.videoCount} video${if (breakdown.videoCount > 1) "s" else ""}")
                if (breakdown.imageCount > 0) add("${breakdown.imageCount} image${if (breakdown.imageCount > 1) "s" else ""}")
                if (breakdown.audioCount > 0) add("${breakdown.audioCount} audio")
            }
            Text(
                text = metaParts.joinToString(" · "),
                style = TabularTelemetryStyle.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Duplicate Detection Strip
        if (existingDownload != null && !existingDownload.localUri.isNullOrBlank() && existingDownload.status == DownloadStatus.COMPLETED) {
            Spacer(modifier = Modifier.height(DesignTokens.spaceMd))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DesignTokens.spaceMd)
                    .clip(DesignTokens.radiusSm)
                    .border(
                        DesignTokens.hairline,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                        DesignTokens.radiusSm
                    )
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f))
                    .padding(horizontal = DesignTokens.spaceMd, vertical = DesignTokens.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(DesignTokens.spaceSm))
                    Column {
                        Text(
                            text = "Already in library",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        )
                        Text(
                            text = existingDownload.fileName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(DesignTokens.spaceSm))
                OutlinedButton(
                    onClick = {
                        MediaStoreUtils.openMediaFile(
                            context,
                            existingDownload.localUri,
                            MediaStoreUtils.getMimeTypeForFileName(existingDownload.fileName)
                        )
                    },
                    shape = DesignTokens.radiusSm,
                    border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(DesignTokens.spaceMd))
        HorizontalDivider(thickness = DesignTokens.hairline, color = MaterialTheme.colorScheme.outlineVariant)

        // 3. View Mode Switcher & Format Body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.spaceMd),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceMd)
        ) {
            if (breakdown.totalItems > 1) {
                StudioTabStrip(
                    items = listOf(
                        StudioTabItem(1, "Items", Icons.Default.Layers, "${breakdown.totalItems}"),
                        StudioTabItem(0, "Single stream", Icons.Default.Tune)
                    ),
                    selectedId = selectedViewMode,
                    onSelect = { selectedViewMode = it }
                )
            }

            if (selectedViewMode == 1 && breakdown.totalItems > 1) {
                // ==================== MODE 1: DOWNLOAD SEPARATELY / ALL ====================
                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceSm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INDIVIDUAL ITEMS (${breakdown.totalItems})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        val allSelected = breakdown.items.all { selectedItemIds[it.index] == true }
                        TextButton(
                            onClick = {
                                val target = !allSelected
                                breakdown.items.forEach { selectedItemIds[it.index] = target }
                            },
                            contentPadding = PaddingValues(horizontal = DesignTokens.spaceSm, vertical = 2.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = if (allSelected) "Deselect all" else "Select all",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            breakdown.items.forEach { item ->
                                onDownloadClick(item.bestFormat)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = DesignTokens.radiusSm,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Download all (${breakdown.totalItems} items)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    val selectedCount = breakdown.items.count { selectedItemIds[it.index] == true }
                    if (selectedCount in 1 until breakdown.totalItems) {
                        OutlinedButton(
                            onClick = {
                                breakdown.items
                                    .filter { selectedItemIds[it.index] == true }
                                    .forEach { item -> onDownloadClick(item.bestFormat) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = DesignTokens.radiusSm,
                            border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Download selected ($selectedCount)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }

                    // Divided clean list of individual items
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DesignTokens.radiusSm)
                            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                    ) {
                        breakdown.items.forEachIndexed { idx, item ->
                            val isChecked = selectedItemIds[item.index] == true
                            var itemSelectedFormat by remember(item) { mutableStateOf(item.bestFormat) }

                            if (idx > 0) {
                                HorizontalDivider(
                                    thickness = DesignTokens.hairline,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = DesignTokens.spaceMd, vertical = DesignTokens.spaceSm)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { selectedItemIds[item.index] = it },
                                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                                    )

                                    Spacer(modifier = Modifier.width(DesignTokens.spaceMd))

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(DesignTokens.radiusXs)
                                            .background(MediaFrameDark),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!item.thumbnailUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = item.thumbnailUrl,
                                                contentDescription = item.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.matchParentSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = when (item.mediaType) {
                                                    MediaType.VIDEO -> Icons.Default.Videocam
                                                    MediaType.AUDIO -> Icons.Default.Audiotrack
                                                    MediaType.IMAGE -> Icons.Default.Image
                                                },
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.65f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(DesignTokens.spaceMd))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${item.mediaType.name} · ${itemSelectedFormat.container.uppercase()} ${itemSelectedFormat.resolution ?: ""}".trim(),
                                            style = TabularTelemetryStyle.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(DesignTokens.spaceSm))

                                    Button(
                                        onClick = { onDownloadClick(itemSelectedFormat) },
                                        shape = DesignTokens.radiusSm,
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Save",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }

                                if (item.formats.size > 1) {
                                    Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        item.formats.take(3).forEach { fmt ->
                                            StudioSelectableChip(
                                                label = fmt.qualityLabel,
                                                selected = itemSelectedFormat == fmt,
                                                onClick = { itemSelectedFormat = fmt }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ==================== MODE 0: SINGLE / PRIMARY FORMAT VIEW ====================
                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceSm)) {
                    if (availableTabs.size > 1) {
                        StudioTabStrip(
                            items = availableTabs.mapIndexed { index, type ->
                                StudioTabItem(
                                    id = index,
                                    label = when (type) {
                                        MediaType.VIDEO -> "Video"
                                        MediaType.AUDIO -> "Audio"
                                        MediaType.IMAGE -> "Images"
                                    },
                                    icon = when (type) {
                                        MediaType.VIDEO -> Icons.Default.Videocam
                                        MediaType.AUDIO -> Icons.Default.Audiotrack
                                        MediaType.IMAGE -> Icons.Default.Image
                                    }
                                )
                            },
                            selectedId = selectedTypeIndex,
                            onSelect = { selectedTypeIndex = it }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (currentMediaType) {
                                MediaType.VIDEO -> "QUALITY TRACKS"
                                MediaType.AUDIO -> "AUDIO FORMATS"
                                MediaType.IMAGE -> "RESOLUTION"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        Text(
                            text = "${currentFormats.size} available",
                            style = TabularTelemetryStyle.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        currentFormats.forEach { format ->
                            val isSelected = selectedFormat == format
                            val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(DesignTokens.radiusSm)
                                    .border(DesignTokens.hairline, borderColor, DesignTokens.radiusSm)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    )
                                    .clickable { selectedFormat = format }
                                    .padding(horizontal = DesignTokens.spaceMd, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (isSelected) "Selected ${format.qualityLabel}" else "Select ${format.qualityLabel}",
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(18.dp)
                                )

                                Spacer(modifier = Modifier.width(DesignTokens.spaceMd))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = format.qualityLabel,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                            )
                                        )
                                        if (format.audioUrl != null || format.mediaType == MediaType.VIDEO) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(DesignTokens.radiusXs)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "AUDIO",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = buildString {
                                            append(format.container.uppercase())
                                            append(
                                                if (format.estimatedSizeBytes > 0) " · ${FormatUtils.formatFileSize(format.estimatedSizeBytes)}"
                                                else " · Direct stream"
                                            )
                                        },
                                        style = TabularTelemetryStyle.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(DesignTokens.radiusXs)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = format.resolution ?: format.container.uppercase(),
                                        style = TabularTelemetryStyle.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(DesignTokens.spaceXs))

                    Button(
                        onClick = { selectedFormat?.let { onDownloadClick(it) } },
                        enabled = selectedFormat != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = DesignTokens.radiusSm,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedFormat != null) {
                                "Download · ${selectedFormat!!.qualityLabel} ${selectedFormat!!.container.uppercase()}"
                            } else {
                                "Download"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    if (breakdown.totalItems > 1) {
                        OutlinedButton(
                            onClick = {
                                breakdown.items.forEach { item -> onDownloadClick(item.bestFormat) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = DesignTokens.radiusSm,
                            border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.primary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Download all (${breakdown.totalItems} items)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = DesignTokens.hairline, color = MaterialTheme.colorScheme.outlineVariant)

        // 4. Advanced Options & Storage Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.spaceMd, vertical = DesignTokens.spaceSm)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DesignTokens.radiusXs)
                    .clickable { showAdvancedOptions = !showAdvancedOptions }
                    .heightIn(min = 48.dp)
                    .padding(vertical = DesignTokens.spaceXs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showAdvancedOptions) "Hide stream specs & destination" else "Stream specs & save destination",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                Icon(
                    imageVector = if (showAdvancedOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(
                visible = showAdvancedOptions,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = DesignTokens.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceSm)
                ) {
                    selectedFormat?.let { format ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DesignTokens.radiusSm)
                                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .padding(DesignTokens.spaceMd),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "STREAM SPECIFICATIONS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Spacer(modifier = Modifier.height(DesignTokens.spaceXs))
                            Text(text = "Container: ${format.container.uppercase()}", style = TabularTelemetryStyle.copy(fontSize = 12.sp))
                            if (format.videoCodec != null) {
                                Text(text = "Video codec: ${format.videoCodec}", style = TabularTelemetryStyle.copy(fontSize = 12.sp))
                            }
                            if (format.audioCodec != null) {
                                Text(text = "Audio codec: ${format.audioCodec}", style = TabularTelemetryStyle.copy(fontSize = 12.sp))
                            }
                            if (format.resolution != null) {
                                Text(text = "Resolution: ${format.resolution}", style = TabularTelemetryStyle.copy(fontSize = 12.sp))
                            }
                            if (format.estimatedSizeBytes > 0) {
                                Text(
                                    text = "Estimated size: ${FormatUtils.formatFileSize(format.estimatedSizeBytes)}",
                                    style = TabularTelemetryStyle.copy(fontSize = 12.sp)
                                )
                            }
                        }
                    }

                    var currentStorageDisplay by remember(currentMediaType) {
                        mutableStateOf(MediaStoreUtils.getStorageDisplayPath(context, currentMediaType))
                    }
                    val folderPickerLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocumentTree()
                    ) { uri ->
                        if (uri != null) {
                            MediaStoreUtils.setCustomStorageUri(context, uri)
                            currentStorageDisplay = MediaStoreUtils.getStorageDisplayPath(context, currentMediaType)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DesignTokens.radiusSm)
                            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                            .padding(horizontal = DesignTokens.spaceMd, vertical = DesignTokens.spaceSm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(DesignTokens.spaceSm))
                            Column {
                                Text(
                                    text = "Save location",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                Text(
                                    text = currentStorageDisplay,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        TextButton(
                            onClick = { folderPickerLauncher.launch(null) },
                            contentPadding = PaddingValues(horizontal = DesignTokens.spaceSm),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = "Change",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MediaPreviewCardPreview() {
    MaterialTheme {
        MediaPreviewCard(
            mediaInfo = MediaInfo(
                id = "preview", originalUrl = "https://example.com/v",
                platform = Platform.YOUTUBE, title = "Sample Video Title",
                author = "Sample Channel", durationSeconds = 125L,
                formats = listOf(
                    MediaFormat(
                        id = "v1", qualityLabel = "1080p", mediaType = MediaType.VIDEO,
                        container = "mp4", downloadUrl = "https://example.com/v.mp4",
                        estimatedSizeBytes = 20_000_000L, resolution = "1920x1080"
                    ),
                    MediaFormat(
                        id = "a1", qualityLabel = "128kbps", mediaType = MediaType.AUDIO,
                        container = "mp3", downloadUrl = "https://example.com/a.mp3",
                        estimatedSizeBytes = 3_000_000L
                    )
                )
            ),
            onDownloadClick = {}
        )
    }
}
