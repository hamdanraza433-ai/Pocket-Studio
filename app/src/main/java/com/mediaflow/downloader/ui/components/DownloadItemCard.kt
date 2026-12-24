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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.DownloadStatus
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.downloader.DownloadProgress
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.MediaFrameDark
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.util.FormatUtils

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

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(DesignTokens.radiusMd)
            .let {
                if (item.status == DownloadStatus.COMPLETED && !item.localUri.isNullOrBlank()) {
                    it.clickable(onClick = onOpenClick)
                } else it
            },
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(DesignTokens.radiusSm)
                    .background(MediaFrameDark)
                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm),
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
                        imageVector = when (item.fileType) {
                            MediaType.VIDEO -> Icons.Default.Videocam
                            MediaType.AUDIO -> Icons.Default.Audiotrack
                            MediaType.IMAGE -> Icons.Default.Image
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Middle metadata + progress bar
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.ifBlank { item.fileName },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1,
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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = if (effectiveStatus == DownloadStatus.FAILED) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (effectiveStatus == DownloadStatus.DOWNLOADING || effectiveStatus == DownloadStatus.PAUSED) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { currentProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(DesignTokens.radiusPill),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        Text(
                            text = "${(currentProgress * 100).toInt()}%",
                            style = TabularTelemetryStyle.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right compact action icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when (effectiveStatus) {
                    DownloadStatus.DOWNLOADING -> {
                        if (onPauseClick != null) {
                            CircularActionIcon(
                                icon = Icons.Default.Pause,
                                contentDescription = "Pause",
                                onClick = onPauseClick
                            )
                        }
                        IconButton(onClick = onCancelClick, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    DownloadStatus.PAUSED -> {
                        if (onResumeClick != null) {
                            CircularActionIcon(
                                icon = Icons.Default.PlayArrow,
                                contentDescription = "Resume",
                                filled = true,
                                onClick = onResumeClick
                            )
                        }
                        IconButton(onClick = onCancelClick, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    DownloadStatus.QUEUED -> {
                        CircularActionIcon(
                            icon = Icons.Default.Close,
                            contentDescription = "Cancel",
                            onClick = onCancelClick
                        )
                    }
                    DownloadStatus.COMPLETED -> {
                        if (!item.localUri.isNullOrBlank()) {
                            CircularActionIcon(
                                icon = Icons.Default.PlayArrow,
                                contentDescription = "Open",
                                filled = true,
                                onClick = onOpenClick
                            )
                            IconButton(onClick = onShareClick, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            }
                            if (onOpenFolderClick != null) {
                                IconButton(onClick = onOpenFolderClick, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.FolderOpen, contentDescription = "Folder", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                                }
                            }
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                        }
                    }
                    DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                        if (onRetryClick != null) {
                            CircularActionIcon(
                                icon = Icons.Default.Refresh,
                                contentDescription = "Retry",
                                filled = true,
                                onClick = onRetryClick
                            )
                        } else {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                        }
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
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                DesignTokens.hairline,
                if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(17.dp)
        )
    }
}
