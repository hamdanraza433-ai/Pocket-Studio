package com.mediaflow.downloader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.data.model.Platform
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.PocketStudioTheme

/**
 * Platform pill badge, designed to sit on top of media thumbnails:
 * translucent black fill, brand-color dot + ring, bold white label.
 */
@Composable
fun PlatformBadge(
    platform: Platform,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(DesignTokens.radiusPill)
            .background(Color.Black.copy(alpha = 0.65f))
            .border(DesignTokens.hairline, platform.brandColor.copy(alpha = 0.7f), DesignTokens.radiusPill)
            .semantics(mergeDescendants = true) { contentDescription = "Platform: ${platform.displayName}" }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(platform.brandColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = platform.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.sp,
                color = Color.White
            )
        )
    }
}

@Preview(name = "PlatformBadge — Dark", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlatformBadgePreview() {
    PocketStudioTheme(darkTheme = true) {
        PlatformBadge(platform = Platform.INSTAGRAM, modifier = Modifier.padding(16.dp))
    }
}
