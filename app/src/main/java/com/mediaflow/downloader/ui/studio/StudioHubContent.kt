package com.mediaflow.downloader.ui.studio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.ElectricCyan
import com.mediaflow.downloader.theme.RoyalBlue
import com.mediaflow.downloader.theme.StudioAmber
import com.mediaflow.downloader.theme.StudioCrimson
import com.mediaflow.downloader.theme.StudioEmerald
import com.mediaflow.downloader.theme.StudioEmeraldDeep
import com.mediaflow.downloader.theme.StudioIndigo
import com.mediaflow.downloader.theme.StudioMagenta
import com.mediaflow.downloader.theme.StudioOrange
import com.mediaflow.downloader.theme.StudioViolet
import com.mediaflow.downloader.ui.components.PocketStudioBrandBar
import com.mediaflow.downloader.ui.components.StudioCircleIconButton
import com.mediaflow.downloader.ui.components.StudioDisplayHeader
import com.mediaflow.downloader.ui.components.StudioGradientOrb
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.ui.image.ImageToolType

@Composable
fun StudioHubOverview(
    draftCount: Int,
    hasActiveDownloads: Boolean,
    onOpenStickerStudio: () -> Unit,
    onOpenWhatsAppMockup: () -> Unit,
    onOpenXMockup: () -> Unit,
    onOpenNewsMockup: () -> Unit,
    onOpenSocialMockup: () -> Unit,
    onOpenMockupGallery: () -> Unit,
    onOpenQueue: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onImportToStickerStudio: () -> Unit,
    onLaunchSpecificTool: (Int, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showNewProjectChooser by remember { mutableStateOf(false) }

    val quickSearchEntries = remember {
        listOf(
            Triple("Sticker Studio", "Memes · Emojis · WebP & GIF", onOpenStickerStudio),
            Triple("WhatsApp Mockup", "Chats · Status · Calls", onOpenWhatsAppMockup),
            Triple("X Post Mockup", "Posts · Threads · Likes", onOpenXMockup),
            Triple("News Mockup", "Headlines · Breaking · Live TV", onOpenNewsMockup),
            Triple("IG & TikTok Mockup", "Posts · Stories · Reels · DMs", onOpenSocialMockup),
            Triple("AI Background Remover", "On-device transparent cutout", { onLaunchSpecificTool(1, ImageToolType.AI_REMOVE_BG.name) })
        )
    }

    val filteredSearch = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyList()
        else quickSearchEntries.filter {
            it.first.contains(q, ignoreCase = true) || it.second.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp)
    ) {
        // 1. Top Header Bar matching Studio mockup (#5)
        PocketStudioBrandBar(
            subtitle = "STUDIO",
            subtitlePill = true
        ) {
            StudioCircleIconButton(
                icon = Icons.Default.Search,
                contentDescription = "Search studios",
                active = showSearch,
                onClick = { showSearch = !showSearch }
            )
            StudioCircleIconButton(
                icon = Icons.Default.Notifications,
                contentDescription = "Active queue & notifications",
                badgeDotColor = if (hasActiveDownloads) ElectricCyan else StudioMagenta,
                onClick = onOpenQueue
            )
        }

        AnimatedVisibility(visible = showSearch) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search Sticker Studio, WhatsApp, X, News, IG...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = DesignTokens.radiusPill,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                if (searchQuery.isNotBlank()) {
                    WorkstationPanel(modifier = Modifier.padding(top = 8.dp), contentPadding = 10.dp) {
                        if (filteredSearch.isEmpty()) {
                            Text(
                                text = "No studio matches \"$searchQuery\"",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        } else {
                            filteredSearch.forEachIndexed { index, entry ->
                                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            searchQuery = ""
                                            showSearch = false
                                            entry.third()
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.first, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(entry.second, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Oversized "Studio" Display Header + gradient underline + sparkle + subtitle
        StudioDisplayHeader(
            title = "Studio",
            underlineBrush = Brush.horizontalGradient(listOf(ElectricCyan, RoyalBlue, StudioMagenta)),
            underlineWidth = 106.dp,
            titleTrailing = { FourPointSparkle(modifier = Modifier.size(22.dp)) }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                    append("Create scroll-stopping ")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)) {
                    append("mockups")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                    append(" in seconds")
                }
            },
            fontSize = 13.5.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Full-Width Illustrated Studio Banner Cards
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StickerStudioBannerCard(onClick = onOpenStickerStudio)
            WhatsAppStudioBannerCard(onClick = onOpenWhatsAppMockup)
            XStudioBannerCard(onClick = onOpenXMockup)
            NewsStudioBannerCard(onClick = onOpenNewsMockup)
            SocialStudioBannerCard(onClick = onOpenSocialMockup)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Bottom "Create" Circular Orbs Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Create",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(52.dp)
                        .height(3.dp)
                        .clip(DesignTokens.radiusPill)
                        .background(Brush.horizontalGradient(listOf(ElectricCyan, RoyalBlue)))
                )
            }

            Row(
                modifier = Modifier
                    .clip(DesignTokens.radiusXs)
                    .clickable(onClick = onOpenMockupGallery)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StudioGradientOrb(
                icon = Icons.Default.Add,
                label = "New",
                subLabel = "Project",
                gradientColors = listOf(ElectricCyan, RoyalBlue),
                badgeSparkle = true,
                orbSize = 52.dp,
                onClick = { showNewProjectChooser = true },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.Dashboard,
                label = "Templates",
                gradientColors = listOf(StudioMagenta, StudioOrange),
                orbSize = 52.dp,
                onClick = onOpenMockupGallery,
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.AutoFixHigh,
                label = "AI Magic",
                gradientColors = listOf(StudioIndigo, StudioViolet),
                orbSize = 52.dp,
                onClick = { onLaunchSpecificTool(1, ImageToolType.AI_REMOVE_BG.name) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.Download,
                label = "Import",
                gradientColors = listOf(StudioEmerald, StudioEmeraldDeep),
                orbSize = 52.dp,
                onClick = onImportToStickerStudio,
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.Folder,
                label = "Drafts",
                subLabel = "$draftCount",
                gradientColors = listOf(Color(0xFF1E2534), Color(0xFF131722)),
                isNeutral = true,
                orbSize = 52.dp,
                onClick = onNavigateToLibrary,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showNewProjectChooser) {
        AlertDialog(
            onDismissRequest = { showNewProjectChooser = false },
            shape = DesignTokens.radiusLg,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Start New Studio Project", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NewProjectOptionRow("Sticker & Animated GIF Studio", "Memes, WhatsApp & Telegram stickers") {
                        showNewProjectChooser = false
                        onOpenStickerStudio()
                    }
                    NewProjectOptionRow("WhatsApp Chat & Status Mockup", "Chats, channels, status frames") {
                        showNewProjectChooser = false
                        onOpenWhatsAppMockup()
                    }
                    NewProjectOptionRow("X / Twitter Post & Thread", "Posts, quotes, profile headers") {
                        showNewProjectChooser = false
                        onOpenXMockup()
                    }
                    NewProjectOptionRow("Breaking News & Newspaper", "Live TV chyron & front-page press") {
                        showNewProjectChooser = false
                        onOpenNewsMockup()
                    }
                    NewProjectOptionRow("IG & TikTok Social Mockup", "Posts, stories, reels & DMs") {
                        showNewProjectChooser = false
                        onOpenSocialMockup()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNewProjectChooser = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun NewProjectOptionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    WorkstationPanel(onClick = onClick, contentPadding = 10.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FourPointSparkle(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val star = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, w, cy)
            quadraticTo(cx, cy, cx, h)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
            close()
        }
        drawPath(
            path = star,
            brush = Brush.linearGradient(listOf(ElectricCyan, StudioMagenta))
        )
    }
}

@Composable
private fun StudioBannerShell(
    gradientColors: List<Color>,
    badgeText: String,
    badgeIcon: ImageVector,
    badgeTint: Color,
    title: String,
    underlineColor: Color,
    subtitle: String,
    ctaLabel: String,
    ctaIcon: ImageVector,
    extraBadge: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    rightPreview: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 152.dp)
            .shadow(
                elevation = 10.dp,
                shape = DesignTokens.radiusXl,
                ambientColor = gradientColors.first().copy(alpha = 0.45f),
                spotColor = gradientColors.last().copy(alpha = 0.45f)
            )
            .clip(DesignTokens.radiusXl)
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 380f)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), DesignTokens.radiusXl)
            .clickable(onClick = onClick)
    ) {
        // Subtle geometric sheen circles in background
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.height * 0.72f,
                center = Offset(size.width * 0.85f, size.height * 0.25f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.height * 0.55f,
                center = Offset(size.width * 0.52f, size.height * 0.85f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Pill + Title + Underline + Subtitle + White CTA
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = DesignTokens.radiusPill,
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = badgeTint
                        )
                    }
                }

                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 21.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp,
                            maxLines = 2
                        )
                        if (extraBadge != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            extraBadge()
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(84.dp)
                            .height(3.dp)
                            .clip(DesignTokens.radiusPill)
                            .background(underlineColor)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = DesignTokens.radiusPill,
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = ctaIcon,
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = ctaLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B1220)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Illustration + Translucent Arrow Circle
            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                rightPreview()

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StickerStudioBannerCard(onClick: () -> Unit) {
    StudioBannerShell(
        gradientColors = listOf(Color(0xFF6B21A8), Color(0xFFC026D3), Color(0xFFEC4899)),
        badgeText = "TRENDING",
        badgeIcon = Icons.Default.Star,
        badgeTint = Color(0xFF7E22CE),
        title = "Sticker\nStudio",
        underlineColor = Color(0xFFFDE047),
        subtitle = "Memes · Emojis · Elements",
        ctaLabel = "Make yours",
        ctaIcon = Icons.Default.Star,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 28.dp)
        ) {
            // Yellow Sticker Bubble
            Surface(
                shape = CircleShape,
                color = Color(0xFFFACC15),
                border = BorderStroke(2.5.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 4.dp, y = 4.dp)
                    .size(46.dp)
                    .rotate(-10f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("😂", fontSize = 24.sp)
                }
            }

            // Lightning Sticker
            Surface(
                shape = DesignTokens.radiusSm,
                color = Color(0xFFFDE047),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = 14.dp, y = 0.dp)
                    .size(30.dp)
                    .rotate(14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(18.dp))
                }
            }

            // Pink Heart Sticker
            Surface(
                shape = CircleShape,
                color = Color(0xFFF43F5E),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = 10.dp)
                    .size(30.dp)
                    .rotate(8f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            // Cool Sunglasses Sticker
            Surface(
                shape = CircleShape,
                color = Color(0xFF9333EA),
                border = BorderStroke(2.5.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 10.dp, y = (-4).dp)
                    .size(42.dp)
                    .rotate(6f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("😎", fontSize = 22.sp)
                }
            }

            // WOW! Comic Sticker Badge
            Surface(
                shape = DesignTokens.radiusSm,
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF090E1A)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (-4).dp)
                    .rotate(-6f)
            ) {
                Text(
                    text = "WOW!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF090E1A),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun WhatsAppStudioBannerCard(onClick: () -> Unit) {
    StudioBannerShell(
        gradientColors = listOf(Color(0xFF065F46), Color(0xFF16A34A), Color(0xFF22C55E)),
        badgeText = "MOCKUP",
        badgeIcon = Icons.AutoMirrored.Filled.Chat,
        badgeTint = Color(0xFF047857),
        title = "WhatsApp\nMockup",
        underlineColor = Color(0xFFA7F3D0),
        subtitle = "Chats · Status · Calls",
        ctaLabel = "Create chat",
        ctaIcon = Icons.AutoMirrored.Filled.Chat,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = DesignTokens.radiusMd,
                color = Color(0xFFEFEAE2),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .width(114.dp)
                    .height(114.dp)
                    .rotate(6f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF008069))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF34D399))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text("Alex", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text("online", color = Color.White.copy(alpha = 0.8f), fontSize = 6.sp)
                        }
                    }
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(shape = DesignTokens.radiusXs, color = Color.White) {
                            Text(
                                "That edit is 🔥",
                                fontSize = 7.5.sp,
                                color = Color(0xFF111827),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = DesignTokens.radiusXs,
                            color = Color(0xFFD9FDD3),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                "Posting tonight! ✓✓",
                                fontSize = 7.5.sp,
                                color = Color(0xFF111827),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(28.dp)
                                .align(Alignment.End)
                                .clip(DesignTokens.radiusXs)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFFB923C), Color(0xFF0284C7))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Surface(
                shape = DesignTokens.radiusSm,
                color = Color(0xFF22C55E),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 0.dp, y = (-4).dp)
                    .size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun XStudioBannerCard(onClick: () -> Unit) {
    StudioBannerShell(
        gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFF22D3EE)),
        badgeText = "MOCKUP",
        badgeIcon = Icons.Default.Verified,
        badgeTint = Color(0xFF0F172A),
        title = "X Post\nMockup",
        underlineColor = ElectricCyan,
        subtitle = "Posts · Threads · Likes",
        ctaLabel = "Make a post",
        ctaIcon = Icons.Default.Verified,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = DesignTokens.radiusMd,
                color = Color.White,
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier
                    .width(114.dp)
                    .height(112.dp)
                    .rotate(-5f)
            ) {
                Column(modifier = Modifier.padding(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ElectricCyan, RoyalBlue)))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Creator", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF1D9BF0), modifier = Modifier.size(9.dp))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        "My new Pocket Studio edit ✨",
                        fontSize = 7.5.sp,
                        color = Color(0xFF1E293B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(DesignTokens.radiusXs)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E1B4B), StudioMagenta, ElectricCyan)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(9.dp))
                        Text("128", fontSize = 7.sp, color = Color(0xFF64748B))
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(9.dp))
                        Text("1.2K", fontSize = 7.sp, color = Color(0xFF64748B))
                    }
                }
            }

            Surface(
                shape = DesignTokens.radiusSm,
                color = Color(0xFF090D16),
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 0.dp, y = (-4).dp)
                    .size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("𝕏", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun NewsStudioBannerCard(onClick: () -> Unit) {
    StudioBannerShell(
        gradientColors = listOf(Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFFEF4444)),
        badgeText = "BREAKING",
        badgeIcon = Icons.Default.Public,
        badgeTint = Color(0xFFDC2626),
        title = "News\nMockup",
        underlineColor = Color(0xFFFCA5A5),
        subtitle = "Headlines · Breaking · Real",
        ctaLabel = "Go live",
        ctaIcon = Icons.Default.Newspaper,
        extraBadge = {
            Surface(
                shape = DesignTokens.radiusXs,
                color = Color(0xFFB91C1C),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "▶ LIVE",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        },
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = DesignTokens.radiusMd,
                color = Color(0xFFF8FAFC),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .width(114.dp)
                    .height(102.dp)
                    .rotate(5f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1D4ED8)))
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFDC2626))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "BREAKING NEWS",
                            color = Color.White,
                            fontSize = 6.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) {
                        Text(
                            text = "Creators Are Taking Over!",
                            color = Color(0xFF0F172A),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(shape = DesignTokens.radiusXs, color = Color(0xFFDC2626)) {
                            Text(
                                text = "▶ LIVE",
                                color = Color.White,
                                fontSize = 6.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFFDC2626),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-10).dp, y = 2.dp)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SocialStudioBannerCard(onClick: () -> Unit) {
    StudioBannerShell(
        gradientColors = listOf(Color(0xFF831843), Color(0xFFE11D48), Color(0xFFF97316)),
        badgeText = "SOCIAL",
        badgeIcon = Icons.Default.CameraAlt,
        badgeTint = Color(0xFFE11D48),
        title = "IG & TikTok\nMockup",
        underlineColor = Color(0xFFFDE047),
        subtitle = "Posts · Stories · Reels · DMs",
        ctaLabel = "Create reel",
        ctaIcon = Icons.Default.CameraAlt,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = DesignTokens.radiusMd,
                color = Color(0xFF111827),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .width(94.dp)
                    .height(112.dp)
                    .rotate(-5f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(StudioViolet, StudioMagenta, StudioOrange))
                        )
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(26.dp)
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomEnd),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(12.dp))
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                    Text(
                        text = "@pocketstudio",
                        color = Color.White,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }
        }
    }
}
