package com.mediaflow.downloader.ui.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.ElectricCyan
import com.mediaflow.downloader.theme.RoyalBlue
import com.mediaflow.downloader.theme.StudioAmber
import com.mediaflow.downloader.theme.StudioCoral
import com.mediaflow.downloader.theme.StudioCrimson
import com.mediaflow.downloader.theme.StudioEmerald
import com.mediaflow.downloader.theme.StudioEmeraldDeep
import com.mediaflow.downloader.theme.StudioIndigo
import com.mediaflow.downloader.theme.StudioMagenta
import com.mediaflow.downloader.theme.StudioOrange
import com.mediaflow.downloader.theme.StudioPurpleDeep
import com.mediaflow.downloader.theme.StudioViolet
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.ui.audio.AudioToolType
import com.mediaflow.downloader.ui.audio.AudioToolsScreen
import com.mediaflow.downloader.ui.components.CheckerboardBackdrop
import com.mediaflow.downloader.ui.components.PocketStudioBrandBar
import com.mediaflow.downloader.ui.components.SpecReadoutCell
import com.mediaflow.downloader.ui.components.StudioDisplayHeader
import com.mediaflow.downloader.ui.components.StudioProBadge
import com.mediaflow.downloader.ui.components.StudioSelectableChip
import com.mediaflow.downloader.ui.components.StudioSwitchRow
import com.mediaflow.downloader.ui.components.StudioTabItem
import com.mediaflow.downloader.ui.components.StudioTabStrip
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.ui.image.ImageToolType
import com.mediaflow.downloader.ui.image.ImageToolsScreen
import com.mediaflow.downloader.ui.studio.StudioHubOverview
import com.mediaflow.downloader.ui.video.VideoToolType
import com.mediaflow.downloader.ui.video.VideoToolsScreen
import com.mediaflow.downloader.util.FormatUtils
import com.mediaflow.downloader.util.MediaStoreUtils
import com.mediaflow.downloader.util.media.GeneratorMode
import com.mediaflow.downloader.util.media.StickerAndGifGenerator

private data class FeaturedGradientTool(
    val title: String,
    val subtitle: String,
    val suiteTab: Int,
    val toolKey: String,
    val icon: ImageVector,
    val gradientColors: List<Color>
)

private data class DirectoryUtilityItem(
    val title: String,
    val subtitle: String,
    val suiteTab: Int,
    val toolKey: String,
    val icon: ImageVector,
    val suiteLabel: String,
    val accentColors: List<Color>
)

@Composable
fun MediaToolsScreen(
    modifier: Modifier = Modifier,
    initialTab: Int = -1,
    studioOnly: Boolean = false,
    launchToolKey: String? = null,
    onLaunchKeyConsumed: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onNavigateToLibrary: () -> Unit = {},
    onLaunchSpecificTool: (Int, String?) -> Unit = { _, _ -> },
    hasActiveDownloads: Boolean = false,
    viewModel: MediaToolsViewModel = viewModel()
) {
    // Tools mode tabs: -1 = All 72 tools hub, 0 = Video, 1 = Image, 2 = Audio
    // Studio mode routes: -1 = Studio Hub banners, 3 = Sticker Studio, 4 = Mockup Studio
    var selectedToolTab by rememberSaveable(studioOnly, initialTab) {
        mutableIntStateOf(
            if (studioOnly) {
                when {
                    launchToolKey != null || initialTab == 4 -> 4
                    initialTab == 3 -> 3
                    else -> -1
                }
            } else {
                if (launchToolKey != null && initialTab in 0..2) initialTab else -1
            }
        )
    }
    var pendingToolKey by remember(launchToolKey) { mutableStateOf(launchToolKey) }
    var directorySearch by rememberSaveable { mutableStateOf("") }

    val recentVideos by viewModel.recentDownloadedVideos.collectAsState()
    val libraryCount by viewModel.libraryCount.collectAsState()

    LaunchedEffect(initialTab, launchToolKey, studioOnly) {
        if (studioOnly) {
            when {
                launchToolKey != null -> {
                    selectedToolTab = 4
                    pendingToolKey = launchToolKey
                }
                initialTab == 4 -> selectedToolTab = 4
                initialTab == 3 -> selectedToolTab = 3
                else -> selectedToolTab = -1
            }
        } else {
            if (launchToolKey != null && initialTab in 0..2) {
                selectedToolTab = initialTab
                pendingToolKey = launchToolKey
            } else if (initialTab in -1..2) {
                selectedToolTab = initialTab
            }
        }
    }

    val animVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.onAnimVideoSelected(it)
            if (studioOnly) selectedToolTab = 3
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (studioOnly) {
            when (selectedToolTab) {
                -1 -> {
                    StudioHubOverview(
                        draftCount = libraryCount,
                        hasActiveDownloads = hasActiveDownloads,
                        onOpenStickerStudio = { selectedToolTab = 3 },
                        onOpenWhatsAppMockup = {
                            pendingToolKey = "WA"
                            selectedToolTab = 4
                        },
                        onOpenXMockup = {
                            pendingToolKey = "X"
                            selectedToolTab = 4
                        },
                        onOpenNewsMockup = {
                            pendingToolKey = "NEWS"
                            selectedToolTab = 4
                        },
                        onOpenSocialMockup = {
                            pendingToolKey = "SOCIAL"
                            selectedToolTab = 4
                        },
                        onOpenMockupGallery = {
                            pendingToolKey = null
                            selectedToolTab = 4
                        },
                        onOpenQueue = onOpenQueue,
                        onNavigateToLibrary = onNavigateToLibrary,
                        onImportToStickerStudio = { animVideoPicker.launch("video/*") },
                        onLaunchSpecificTool = onLaunchSpecificTool,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                3 -> {
                    // Sticker Studio Workspace with Back-to-Studio pill
                    PocketStudioBrandBar(subtitle = "STICKER STUDIO", subtitlePill = true) {
                        StudioProBadge()
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(DesignTokens.radiusPill)
                                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusPill)
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { selectedToolTab = -1 }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back to Studio", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Text(
                            text = "512×512 WebP & GIF",
                            style = TabularTelemetryStyle.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        StickerStudioWorkspace(
                            viewModel = viewModel,
                            recentVideos = recentVideos,
                            onPickVideo = { animVideoPicker.launch("video/*") }
                        )
                    }
                }

                else -> {
                    PocketStudioBrandBar(subtitle = "MOCKUP STUDIO", subtitlePill = true) {
                        StudioProBadge()
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FakeImageGenScreen(
                        modifier = Modifier.fillMaxSize(),
                        initialPlatformKey = pendingToolKey,
                        onBackToStudioHub = {
                            pendingToolKey = null
                            selectedToolTab = -1
                        },
                        onKeyConsumed = {
                            pendingToolKey = null
                            onLaunchKeyConsumed()
                        }
                    )
                }
            }
        } else {
            // 1. Branded Header Bar matching Reference #4 ("Pocket Studio VIDEO EDITOR" + PRO pill)
            val subtitle = when (selectedToolTab) {
                0 -> "VIDEO EDITOR"
                1 -> "IMAGE SUITE"
                2 -> "AUDIO LAB"
                else -> "VIDEO EDITOR"
            }
            PocketStudioBrandBar(subtitle = subtitle) {
                StudioProBadge()
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Oversized "Tools" Display Title + Cyan Underline + Right Caption
            StudioDisplayHeader(
                title = "Tools",
                underlineWidth = 66.dp,
                underlineBrush = Brush.horizontalGradient(listOf(ElectricCyan, RoyalBlue)),
                rightSlot = {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "All your edits.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = "One place.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. All / Video / Audio / Image Cyan Pill Strip
            StudioTabStrip(
                items = listOf(
                    StudioTabItem(-1, "All", Icons.Default.GridView),
                    StudioTabItem(0, "Video", Icons.Default.Videocam, "22"),
                    StudioTabItem(2, "Audio", Icons.Default.Audiotrack, "28"),
                    StudioTabItem(1, "Image", Icons.Default.Image, "22")
                ),
                selectedId = selectedToolTab,
                onSelect = {
                    pendingToolKey = null
                    selectedToolTab = it
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedToolTab) {
                0 -> VideoToolsScreen(
                    modifier = Modifier.fillMaxSize(),
                    launchToolKey = pendingToolKey,
                    onLaunchKeyConsumed = {
                        pendingToolKey = null
                        onLaunchKeyConsumed()
                    }
                )
                1 -> ImageToolsScreen(
                    modifier = Modifier.fillMaxSize(),
                    launchToolKey = pendingToolKey,
                    onLaunchKeyConsumed = {
                        pendingToolKey = null
                        onLaunchKeyConsumed()
                    }
                )
                2 -> AudioToolsScreen(
                    modifier = Modifier.fillMaxSize(),
                    launchToolKey = pendingToolKey,
                    onLaunchKeyConsumed = {
                        pendingToolKey = null
                        onLaunchKeyConsumed()
                    }
                )
                else -> {
                    AllMediaToolsDirectory(
                        searchQuery = directorySearch,
                        onSearchChanged = { directorySearch = it },
                        onSelectTool = { tab, key ->
                            pendingToolKey = key
                            selectedToolTab = tab
                        },
                        onOpenBatchTools = {
                            pendingToolKey = VideoToolType.BATCH_STUDIO.name
                            selectedToolTab = 0
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AllMediaToolsDirectory(
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    onSelectTool: (Int, String) -> Unit,
    onOpenBatchTools: () -> Unit
) {
    val featuredCards = remember {
        listOf(
            FeaturedGradientTool(
                title = "Video\nCompressor",
                subtitle = "Reduce size",
                suiteTab = 0,
                toolKey = VideoToolType.COMPRESS.name,
                icon = Icons.Default.OndemandVideo,
                gradientColors = listOf(Color(0xFF6D28D9), Color(0xFF9333EA))
            ),
            FeaturedGradientTool(
                title = "Trim",
                subtitle = "Cut clips precisely",
                suiteTab = 0,
                toolKey = VideoToolType.TRIM_CUT.name,
                icon = Icons.Default.ContentCut,
                gradientColors = listOf(Color(0xFFFF6B00), Color(0xFFFB923C))
            ),
            FeaturedGradientTool(
                title = "Merge",
                subtitle = "Join videos together",
                suiteTab = 0,
                toolKey = VideoToolType.MERGE.name,
                icon = Icons.AutoMirrored.Filled.CallMerge,
                gradientColors = listOf(Color(0xFFDB2777), Color(0xFFF43F5E))
            ),
            FeaturedGradientTool(
                title = "Convert",
                subtitle = "MP4, MOV & more",
                suiteTab = 0,
                toolKey = VideoToolType.CONVERT.name,
                icon = Icons.Default.Sync,
                gradientColors = listOf(Color(0xFF1D4ED8), Color(0xFF00B4FF))
            ),
            FeaturedGradientTool(
                title = "Extract\nAudio",
                subtitle = "MP3 in seconds",
                suiteTab = 0,
                toolKey = VideoToolType.EXTRACT_AUDIO.name,
                icon = Icons.Default.Audiotrack,
                gradientColors = listOf(StudioEmeraldDeep, StudioEmerald)
            ),
            FeaturedGradientTool(
                title = "GIF Maker",
                subtitle = "Make looping GIFs",
                suiteTab = 0,
                toolKey = VideoToolType.VIDEO_TO_GIF.name,
                icon = Icons.Default.Gif,
                gradientColors = listOf(Color(0xFFDC2626), Color(0xFFFB7185))
            ),
            FeaturedGradientTool(
                title = "Background\nRemover",
                subtitle = "One-tap cutout",
                suiteTab = 1,
                toolKey = ImageToolType.AI_REMOVE_BG.name,
                icon = Icons.Default.AutoFixHigh,
                gradientColors = listOf(Color(0xFF3730A3), Color(0xFF7C3AED))
            ),
            FeaturedGradientTool(
                title = "Photo\nEditor",
                subtitle = "Filters & effects",
                suiteTab = 1,
                toolKey = ImageToolType.ADJUST_COLORS.name,
                icon = Icons.Default.Photo,
                gradientColors = listOf(Color(0xFFEC4899), Color(0xFFFB923C))
            )
        )
    }

    val allUtilities = remember {
        buildList {
            VideoToolType.entries.forEach { t ->
                add(
                    DirectoryUtilityItem(
                        title = t.title,
                        subtitle = t.description,
                        suiteTab = 0,
                        toolKey = t.name,
                        icon = Icons.Default.Videocam,
                        suiteLabel = "Video",
                        accentColors = listOf(StudioOrange, StudioAmber)
                    )
                )
            }
            AudioToolType.entries.forEach { t ->
                add(
                    DirectoryUtilityItem(
                        title = t.title,
                        subtitle = t.description,
                        suiteTab = 2,
                        toolKey = t.name,
                        icon = Icons.Default.GraphicEq,
                        suiteLabel = "Audio",
                        accentColors = listOf(StudioEmerald, StudioEmeraldDeep)
                    )
                )
            }
            ImageToolType.entries.forEach { t ->
                add(
                    DirectoryUtilityItem(
                        title = t.title,
                        subtitle = t.description,
                        suiteTab = 1,
                        toolKey = t.name,
                        icon = Icons.Default.Image,
                        suiteLabel = "Image",
                        accentColors = listOf(StudioIndigo, StudioViolet)
                    )
                )
            }
        }
    }

    val filteredAll = remember(searchQuery, allUtilities) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allUtilities
        else allUtilities.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true) ||
                it.suiteLabel.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search + Filter/Batch button row matching Reference #4
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChanged,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search tools...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChanged("") }, modifier = Modifier.size(30.dp)) {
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

                Surface(
                    shape = DesignTokens.radiusMd,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(DesignTokens.radiusMd)
                        .clickable(onClick = onOpenBatchTools)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Batch Studio",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (searchQuery.isBlank()) {
            // Featured 2-Column Gradient Cards Grid matching Reference #4
            val featuredRows = featuredCards.chunked(2)
            items(featuredRows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { card ->
                        FeaturedGradientToolCard(
                            card = card,
                            onClick = { onSelectTool(card.suiteTab, card.toolKey) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ALL 72 OFFLINE UTILITIES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.9.sp
                        )
                    )
                    Text(
                        text = "22 Video · 28 Audio · 22 Image",
                        style = TabularTelemetryStyle.copy(
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }

        val rows = filteredAll.chunked(2)
        items(rows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    Surface(
                        shape = DesignTokens.radiusLg,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(DesignTokens.radiusLg)
                            .clickable { onSelectTool(item.suiteTab, item.toolKey) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(DesignTokens.radiusSm)
                                        .background(Brush.linearGradient(item.accentColors)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = item.suiteLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(9.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FeaturedGradientToolCard(
    card: FeaturedGradientTool,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 142.dp)
            .shadow(
                elevation = 10.dp,
                shape = DesignTokens.radiusLg,
                ambientColor = card.gradientColors.first().copy(alpha = 0.4f),
                spotColor = card.gradientColors.last().copy(alpha = 0.45f)
            )
            .clip(DesignTokens.radiusLg)
            .background(
                Brush.linearGradient(
                    colors = card.gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(420f, 360f)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), DesignTokens.radiusLg)
            .clickable(onClick = onClick)
    ) {
        // Translucent orb glow matching Reference #4
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = 42.dp.toPx(),
                center = Offset(28.dp.toPx(), 24.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = 40.dp.toPx(),
                center = Offset(size.width - 14.dp.toPx(), size.height - 8.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = card.icon,
                    contentDescription = card.title,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )

                Text(
                    text = "< >",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.42f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.title,
                        color = Color.White,
                        fontSize = 17.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = card.subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StickerStudioWorkspace(
    viewModel: MediaToolsViewModel,
    recentVideos: List<DownloadItem>,
    onPickVideo: () -> Unit
) {
    val context = LocalContext.current
    val videoUri by viewModel.animVideoUri.collectAsState()
    val videoMeta by viewModel.animVideoMeta.collectAsState()
    val selectedMode by viewModel.selectedAnimMode.collectAsState()
    val selectedFps by viewModel.selectedFps.collectAsState()
    val selectedSpeed by viewModel.selectedSpeed.collectAsState()
    val cropToSquare by viewModel.cropToSquare.collectAsState()
    val startMs by viewModel.animStartMs.collectAsState()
    val endMs by viewModel.animEndMs.collectAsState()
    val conversionState by viewModel.animConversionState.collectAsState()

    val isSticker = selectedMode != GeneratorMode.ANIMATED_GIF
    val maxAllowedSec = if (isSticker) 6 else 15

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Format Mode Pills (Animated GIF / WhatsApp / Telegram)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GeneratorMode.entries.forEach { mode ->
                StudioSelectableChip(
                    label = when (mode) {
                        GeneratorMode.ANIMATED_GIF -> "Animated GIF"
                        GeneratorMode.WHATSAPP_STICKER -> "WhatsApp"
                        GeneratorMode.TELEGRAM_STICKER -> "Telegram"
                        GeneratorMode.GIF_STICKER -> "GIF Sticker"
                    },
                    selected = selectedMode == mode,
                    onClick = { viewModel.onAnimModeChanged(mode) }
                )
            }
        }

        // 2. Transparent Checkerboard Sticker Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(DesignTokens.radiusLg)
                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusLg),
            contentAlignment = Alignment.Center
        ) {
            CheckerboardBackdrop(modifier = Modifier.fillMaxSize())

            if (conversionState is ConversionState.Success) {
                val success = conversionState as ConversionState.Success
                AsyncImage(
                    model = success.outputUri,
                    contentDescription = "Generated Sticker",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(176.dp)
                        .clip(DesignTokens.radiusSm)
                        .border(DesignTokens.hairline, MaterialTheme.colorScheme.primary, DesignTokens.radiusSm)
                )
            } else if (videoMeta != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(DesignTokens.radiusMd)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                        .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusMd)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = videoMeta!!.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${videoMeta!!.width}×${videoMeta!!.height} · ${FormatUtils.formatDurationMs(videoMeta!!.durationMs)}",
                        style = TabularTelemetryStyle.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(DesignTokens.radiusMd)
                        .clickable(onClick = onPickVideo)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Gif,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap to load video clip onto sticker canvas",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            OutlinedButton(
                onClick = onPickVideo,
                shape = DesignTokens.radiusPill,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .height(32.dp)
            ) {
                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(if (videoUri == null) "Select Clip" else "Change", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (videoMeta == null && recentVideos.isNotEmpty()) {
            Text(
                text = "RECENT VIDEO CLIPS",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentVideos) { item ->
                    Surface(
                        shape = DesignTokens.radiusSm,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(136.dp)
                            .clip(DesignTokens.radiusSm)
                            .clickable {
                                item.localUri?.let { uriStr ->
                                    viewModel.onAnimVideoSelected(Uri.parse(uriStr))
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Sticker Editing Controls Panel
        WorkstationPanel(contentPadding = 12.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpecReadoutCell(label = "Start", value = "%.1fs".format(startMs / 1000f))
                SpecReadoutCell(
                    label = "Canvas",
                    value = if (isSticker) "512×512 ${selectedMode.extension.uppercase()}" else "GIF · ${selectedFps}fps",
                    accent = MaterialTheme.colorScheme.primary
                )
                SpecReadoutCell(label = "Span", value = "%.1fs / %ds".format((endMs - startMs) / 1000f, maxAllowedSec))
            }

            if (videoMeta != null && videoMeta!!.durationMs > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                val maxDur = videoMeta!!.durationMs.coerceAtLeast(1000L).toFloat()
                val maxAllowedMs = maxAllowedSec * 1000f
                var sliderRange by remember(startMs, endMs, maxDur) {
                    val s = startMs.toFloat().coerceIn(0f, (maxDur - 400f).coerceAtLeast(0f))
                    val e = endMs.toFloat().coerceIn((s + 400f).coerceAtMost(maxDur), maxDur)
                    mutableStateOf(s..e)
                }

                RangeSlider(
                    value = sliderRange,
                    onValueChange = { range ->
                        val clampedStart = range.start
                        val clampedEnd = if (range.endInclusive - clampedStart > maxAllowedMs) {
                            (clampedStart + maxAllowedMs).coerceAtMost(maxDur)
                        } else {
                            range.endInclusive.coerceAtLeast((clampedStart + 400f).coerceAtMost(maxDur))
                        }
                        sliderRange = clampedStart..clampedEnd
                        viewModel.onAnimTrimRangeChanged(clampedStart.toLong(), clampedEnd.toLong())
                    },
                    valueRange = 0f..maxDur,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "FRAME RATE",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(10, 15, 20).forEach { fps ->
                            StudioSelectableChip(
                                label = "${fps}fps",
                                selected = selectedFps == fps,
                                onClick = { viewModel.onAnimFpsChanged(fps) }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "SPEED",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.75f, 1.0f, 1.5f).forEach { spd ->
                            StudioSelectableChip(
                                label = "${spd}x",
                                selected = selectedSpeed == spd,
                                onClick = { viewModel.onAnimSpeedChanged(spd) }
                            )
                        }
                    }
                }
            }

            if (isSticker) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(6.dp))
                StudioSwitchRow(
                    title = "Center-Crop Square Fill (512×512)",
                    subtitle = if (cropToSquare) "Crops clip to fill the 512×512 canvas" else "Letterboxed with transparent margins",
                    checked = cropToSquare,
                    onCheckedChange = { viewModel.onCropToSquareToggled(it) }
                )
            }
        }

        // 4. Create Sticker CTA Button
        val isProcessing = conversionState is ConversionState.Processing
        Button(
            onClick = { viewModel.generateGifOrSticker() },
            enabled = videoUri != null && !isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .height(DesignTokens.controlHeight),
            shape = DesignTokens.radiusPill
        ) {
            if (isProcessing) {
                val proc = conversionState as ConversionState.Processing
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${proc.status} (${proc.percent}%)", style = MaterialTheme.typography.labelLarge)
            } else {
                Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (selectedMode) {
                        GeneratorMode.ANIMATED_GIF -> "Create Animated GIF"
                        GeneratorMode.WHATSAPP_STICKER -> "Create Sticker"
                        GeneratorMode.TELEGRAM_STICKER -> "Create Telegram Sticker"
                        GeneratorMode.GIF_STICKER -> "Create GIF Sticker"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        when (val state = conversionState) {
            is ConversionState.Processing -> {
                LinearProgressIndicator(
                    progress = { state.percent / 100f },
                    modifier = Modifier.fillMaxWidth().height(4.dp)
                )
            }
            is ConversionState.Success -> {
                val outMime = if (selectedMode == GeneratorMode.WHATSAPP_STICKER) "image/webp" else "image/gif"
                WorkstationPanel(borderColor = MaterialTheme.colorScheme.primary, contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(state.message, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { MediaStoreUtils.openMediaFile(context, state.outputUri.toString(), outMime) },
                            shape = DesignTokens.radiusPill,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Preview")
                        }
                        if (selectedMode == GeneratorMode.WHATSAPP_STICKER) {
                            OutlinedButton(
                                onClick = { StickerAndGifGenerator.shareSticker(context, state.outputUri, "com.whatsapp") },
                                shape = DesignTokens.radiusPill,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { MediaStoreUtils.shareMediaFile(context, state.outputUri.toString(), outMime, "Share Sticker / GIF") },
                                shape = DesignTokens.radiusPill,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
            is ConversionState.Error -> {
                WorkstationErrorBanner(
                    title = "Sticker generation failed",
                    message = state.error
                )
            }
            ConversionState.Idle -> {}
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
