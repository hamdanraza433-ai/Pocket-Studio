package com.mediaflow.downloader.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.data.model.Platform
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.PocketStudioTheme

/**
 * Horizontally scrolling supported-platform pills. Tapping a pill shows what
 * can be downloaded from that platform. Pills are 48dp touch targets.
 */
@Composable
fun SupportedPlatformsBar(
    modifier: Modifier = Modifier
) {
    val platforms = listOf(
        Platform.INSTAGRAM,
        Platform.YOUTUBE,
        Platform.TIKTOK,
        Platform.FACEBOOK,
        Platform.TWITTER,
        Platform.PINTEREST,
        Platform.REDDIT
    )

    var selectedPlatformHint by rememberSaveable { mutableStateOf<Platform?>(null) }

    val platformHints = mapOf(
        Platform.INSTAGRAM to "Public posts, reels, carousels & /share/ links",
        Platform.YOUTUBE to "MP4 videos, Shorts, M4A / WAV audio",
        Platform.TIKTOK to "Videos without watermark, photo carousels, audio",
        Platform.FACEBOOK to "Public Reels & video clips",
        Platform.TWITTER to "X/Twitter video posts, images & GIFs",
        Platform.PINTEREST to "High-res image & video pins",
        Platform.REDDIT to "Posts with synced video/audio & galleries"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            platforms.forEach { platform ->
                val isSelected = selectedPlatformHint == platform
                val activeBorder = if (isSelected) platform.brandColor else MaterialTheme.colorScheme.outlineVariant

                Surface(
                    shape = DesignTokens.radiusPill,
                    color = if (isSelected) platform.brandColor.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else DesignTokens.hairline,
                        activeBorder
                    ),
                    modifier = Modifier
                        .clip(DesignTokens.radiusPill)
                        .semantics {
                            role = Role.Tab
                            this.selected = isSelected
                        }
                        .clickable {
                            selectedPlatformHint = if (isSelected) null else platform
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = DesignTokens.touchTargetMin)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(platform.brandColor)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = platform.displayName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                letterSpacing = 0.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = selectedPlatformHint != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            selectedPlatformHint?.let { platform ->
                Surface(
                    shape = DesignTokens.radiusMd,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(DesignTokens.hairline, platform.brandColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "${platform.displayName} supported formats",
                            tint = platform.brandColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${platform.displayName}: ${platformHints[platform] ?: "Public media supported"}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "SupportedPlatformsBar — Dark", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SupportedPlatformsBarPreview() {
    PocketStudioTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(DesignTokens.screenPadding)
        ) {
            SupportedPlatformsBar()
        }
    }
}
