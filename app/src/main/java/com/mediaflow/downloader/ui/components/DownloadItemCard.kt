package com.mediaflow.downloader.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.DownloadStatus
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.data.model.Platform
import com.mediaflow.downloader.downloader.DownloadProgress
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.MediaFrameDark
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.util.FormatUtils

/**
 * CapCut-style download card: big thumbnail with progress ring, bold title,
 * cyan progress bar, and a primary circular action. Secondary actions sit
 * on their own row so every icon button keeps a >=48dp touch target.
 * All callbacks/status logic are unchanged from the previous card.
 */
@Composable
fun DownloadItemCard(
    item: DownloadItem,
    liveProgress: DownloadProgress?,
    onOpenClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCancelClick: () -> Unit,
    onRetryClick: (() -> Unit)? = null,
    onPauseClick: (() -> Unit)? = null,
    onResumeClick: (() -> Unit)? = null,
    onOpenFolderClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isActivelyDownloading = liveProgress != null && !liveProgress.isComplete
    val currentProgress = if (isActivelyDownloading) liveProgress.fraction else item.progressFraction
    val downloadedBytes = if (isActivelyDownloading) liveProgress.downloadedBytes else item.downloadedBytes
    val totalBytes = if (isActivelyDownloading) liveProgress.totalBytes else item.totalBytes
    val speed = if (isActivelyDownloading) liveProgress.speedBytesPerSec else item.speedBytesPerSec
    val effectiveStatus = if (isActivelyDownloading) DownloadStatus.DOWNLOADING else item.status
    val isActive = effectiveStatus == DownloadStatus.DOWNLOADING ||
        effectiveStatus == DownloadStatus.PAUSED

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(DesignTokens.radiusLg)
            .let {
                if (item.status == DownloadStatus.COMPLETED && !item.localUri.isNullOrBlank()) {
                    it.clickable(onClick = onOpenClick)
                } else it
            },
        shape = DesignTokens.radiusLg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Thumbnail with progress ring while active
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(DesignTokens.radiusMd)
                        .background(MediaFrameDark)
                        .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusMd),
                    contentAlignment = Alignment.Center
                ) {
                    if (!item.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = item.title.ifBlank { item.fileName },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        Icon(
                            imageVector = when (item.fileType) {
                                MediaType.VIDEO -> Icons.Default.Videocam
                                MediaType.AUDIO -> Icons.Default.Audiotrack
                                MediaType.IMAGE -> Icons.Default.Image
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { currentProgress.coerceIn(0f, 1f) },
                                modifier = Modifier.size(42.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = Color.White.copy(alpha = 0.25f),
                                strokeWidth = 4.dp
                            )
                            Text(
                                text = "${(currentProgress * 100).toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title.ifBlank { item.fileName },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    val statusText = when (effectiveStatus) {
                        DownloadStatus.DOWNLOADING -> {
                            val sizePart = "${FormatUtils.formatFileSize(downloadedBytes)} / ${FormatUtils.formatFileSize(totalBytes)}"
                            val speedPart = if (speed > 0) " · ${FormatUtils.formatSpeed(speed)}" else ""
                            "$sizePart$speedPart"
                        }
                        DownloadStatus.PAUSED -> "Paused · ${FormatUtils.formatFileSize(downloadedBytes)} / ${FormatUtils.formatFileSize(totalBytes)}"
                        DownloadStatus.QUEUED -> "Waiting in queue..."
                        DownloadStatus.COMPLETED -> {
                            val sizeStr = if (item.totalBytes > 0L) FormatUtils.formatFileSize(item.totalBytes) else item.quality
                            "$sizeStr · ${item.platform.displayName}"
                        }
                        DownloadStatus.FAILED -> "Transfer failed · Tap retry"
                        DownloadStatus.CANCELLED -> "Cancelled"
                    }

                    Text(
                        text = statusText,
                        style = TabularTelemetryStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = if (effectiveStatus == DownloadStatus.FAILED) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (isActive) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { currentProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(DesignTokens.radiusPill),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Primary action (48dp touch target)
                when (effectiveStatus) {
                    DownloadStatus.DOWNLOADING -> {
                        if (onPauseClick != null) {
                            CircularActionIcon(Icons.Default.Pause, "Pause", onClick = onPauseClick)
                        }
                    }
                    DownloadStatus.PAUSED -> {
                        if (onResumeClick != null) {
                            CircularActionIcon(Icons.Default.PlayArrow, "Resume", filled = true, onClick = onResumeClick)
                        }
                    }
                    DownloadStatus.QUEUED -> {
                        CircularActionIcon(Icons.Default.Close, "Cancel", onClick = onCancelClick)
                    }
                    DownloadStatus.COMPLETED -> {
                        if (!item.localUri.isNullOrBlank()) {
                            CircularActionIcon(Icons.Default.PlayArrow, "Open", filled = true, onClick = onOpenClick)
                        } else {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Completed",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                        if (onRetryClick != null) {
                            CircularActionIcon(Icons.Default.Refresh, "Retry", filled = true, onClick = onRetryClick)
                        } else {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = "Failed",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Secondary actions row (each >=48dp)
            val hasSecondary = when (effectiveStatus) {
                DownloadStatus.DOWNLOADING, DownloadStatus.PAUSED -> true // cancel
                DownloadStatus.COMPLETED -> true // share / folder / delete
                DownloadStatus.FAILED, DownloadStatus.CANCELLED -> true // delete
                DownloadStatus.QUEUED -> false
            }
            if (hasSecondary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (effectiveStatus) {
                        DownloadStatus.DOWNLOADING, DownloadStatus.PAUSED -> {
                            IconButton(onClick = onCancelClick, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                        }
                        DownloadStatus.COMPLETED -> {
                            if (!item.localUri.isNullOrBlank()) {
                                IconButton(onClick = onShareClick, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                }
                                if (onOpenFolderClick != null) {
                                    IconButton(onClick = onOpenFolderClick, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = "Open folder", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            IconButton(onClick = onDeleteClick, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                            }
                        }
                        DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                            IconButton(onClick = onDeleteClick, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                            }
                        }
                        DownloadStatus.QUEUED -> {}
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    filled: Boolean = false,
    onClick: () -> Unit
) {
    // 48dp touch target around a 40dp visual circle.
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    DesignTokens.hairline,
                    if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun DownloadItemCardPreview() {
    MaterialTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            DownloadItemCard(
                item = DownloadItem(
                    id = 1, originalUrl = "https://example.com/v", title = "Downloading Sample",
                    thumbnailUrl = null, platform = Platform.YOUTUBE, fileName = "sample.mp4",
                    fileType = MediaType.VIDEO, quality = "1080p", localUri = null,
                    status = DownloadStatus.DOWNLOADING, totalBytes = 20_000_000L,
                    downloadedBytes = 9_000_000L
                ),
                liveProgress = null,
                onOpenClick = {}, onShareClick = {}, onDeleteClick = {}, onCancelClick = {},
                onPauseClick = {}
            )
            DownloadItemCard(
                item = DownloadItem(
                    id = 2, originalUrl = "https://example.com/v", title = "Completed Sample",
                    thumbnailUrl = null, platform = Platform.TIKTOK, fileName = "done.mp4",
                    fileType = MediaType.VIDEO, quality = "720p", localUri = "content://done",
                    status = DownloadStatus.COMPLETED, totalBytes = 8_000_000L,
                    downloadedBytes = 8_000_000L
                ),
                liveProgress = null,
                onOpenClick = {}, onShareClick = {}, onDeleteClick = {}, onCancelClick = {},
                onOpenFolderClick = {}
            )
        }
    }
}
