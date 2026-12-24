package com.mediaflow.downloader.ui.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.NewsBrandCrimson
import com.mediaflow.downloader.theme.SocialBrandRose
import com.mediaflow.downloader.theme.WhatsAppBrandGreen
import com.mediaflow.downloader.theme.XBrandBlue
import com.mediaflow.downloader.ui.components.StudioTabItem
import com.mediaflow.downloader.ui.components.StudioTabStrip
import com.mediaflow.downloader.ui.news.NewsToolsScreen
import com.mediaflow.downloader.ui.social.SocialToolsScreen
import com.mediaflow.downloader.ui.whatsapp.WhatsAppToolsScreen
import com.mediaflow.downloader.ui.x.XToolsScreen

/**
 * Unified Mockup Studio Hub:
 * -1 - 2x2 Visual Category Gallery (Social, News, Chat, X/Reels)
 *  0 - WhatsApp (Chat, Group, Channel, Status)
 *  1 - X / Twitter (Post, Thread, Profile, Reply/Quote)
 *  2 - Breaking News & Newspaper Front-Page Studio
 *  3 - Instagram & TikTok / Reel Generator
 */
@Composable
fun FakeImageGenScreen(
    modifier: Modifier = Modifier,
    initialPlatformKey: String? = null,
    onKeyConsumed: () -> Unit = {}
) {
    // -1 shows the clean 2x2 studio preview gallery; 0..3 opens the active editor
    var selectedPlatform by rememberSaveable { mutableIntStateOf(-1) }

    LaunchedEffect(initialPlatformKey) {
        when (initialPlatformKey) {
            "WA" -> { selectedPlatform = 0; onKeyConsumed() }
            "X" -> { selectedPlatform = 1; onKeyConsumed() }
            "NEWS" -> { selectedPlatform = 2; onKeyConsumed() }
            "SOCIAL" -> { selectedPlatform = 3; onKeyConsumed() }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        StudioTabStrip(
            items = listOf(
                StudioTabItem(3, "Social", Icons.Default.CameraAlt),
                StudioTabItem(2, "News", Icons.Default.Newspaper),
                StudioTabItem(0, "Chat", Icons.AutoMirrored.Filled.Chat),
                StudioTabItem(1, "X / Thread", Icons.Default.AlternateEmail)
            ),
            selectedId = selectedPlatform,
            onSelect = { selectedPlatform = it }
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedPlatform == -1) {
            MockupGalleryOverview(onSelectStudio = { selectedPlatform = it })
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(DesignTokens.radiusPill)
                        .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusPill)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { selectedPlatform = -1 }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("All Mockups", style = MaterialTheme.typography.labelMedium)
                }
            }

            when (selectedPlatform) {
                0 -> WhatsAppToolsScreen(modifier = Modifier.fillMaxSize())
                1 -> XToolsScreen(modifier = Modifier.fillMaxSize())
                2 -> NewsToolsScreen(modifier = Modifier.fillMaxSize())
                3 -> SocialToolsScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun MockupGalleryOverview(
    onSelectStudio: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MockupCategoryPreviewCard(
                title = "Social & Reels",
                subtitle = "IG Post · Story · DM · TikTok",
                badge = "SOCIAL",
                icon = Icons.Default.CameraAlt,
                accent = SocialBrandRose,
                onClick = { onSelectStudio(3) },
                modifier = Modifier.weight(1f)
            )
            MockupCategoryPreviewCard(
                title = "Press & News",
                subtitle = "Front Page · Breaking TV",
                badge = "BREAKING",
                icon = Icons.Default.Newspaper,
                accent = NewsBrandCrimson,
                onClick = { onSelectStudio(2) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MockupCategoryPreviewCard(
                title = "WhatsApp Studio",
                subtitle = "Chat · Group · Channel · Status",
                badge = "CHAT",
                icon = Icons.AutoMirrored.Filled.Chat,
                accent = WhatsAppBrandGreen,
                onClick = { onSelectStudio(0) },
                modifier = Modifier.weight(1f)
            )
            MockupCategoryPreviewCard(
                title = "X / Thread",
                subtitle = "Post · Thread · Profile · Quote",
                badge = "POST",
                icon = Icons.Default.AlternateEmail,
                accent = XBrandBlue,
                onClick = { onSelectStudio(1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MockupCategoryPreviewCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .aspectRatio(1.05f)
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(DesignTokens.radiusSm)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                }

                Box(
                    modifier = Modifier
                        .clip(DesignTokens.radiusXs)
                        .background(accent.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
