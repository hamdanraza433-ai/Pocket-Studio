package com.mediaflow.downloader.ui.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Transform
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
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.StudioGold
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.ui.audio.AudioToolType
import com.mediaflow.downloader.ui.audio.AudioToolsScreen
import com.mediaflow.downloader.ui.components.CheckerboardBackdrop
import com.mediaflow.downloader.ui.components.SpecReadoutCell
import com.mediaflow.downloader.ui.components.StudioSelectableChip
import com.mediaflow.downloader.ui.components.StudioSwitchRow
import com.mediaflow.downloader.ui.components.StudioTabItem
import com.mediaflow.downloader.ui.components.StudioTabStrip
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.ui.image.ImageToolType
import com.mediaflow.downloader.ui.image.ImageToolsScreen
import com.mediaflow.downloader.ui.video.VideoToolType
import com.mediaflow.downloader.ui.video.VideoToolsScreen
import com.mediaflow.downloader.util.FormatUtils
import com.mediaflow.downloader.util.MediaStoreUtils
import com.mediaflow.downloader.util.media.GeneratorMode
import com.mediaflow.downloader.util.media.StickerAndGifGenerator

private data class UnifiedToolCardItem(
    val title: String,
    val subtitle: String,
    val suiteTab: Int,
    val toolKey: String,
    val icon: ImageVector,
    val suiteLabel: String
)

@Composable
fun MediaToolsScreen(
    modifier: Modifier = Modifier,
    initialTab: Int = 0,
    studioOnly: Boolean = false,
    launchToolKey: String? = null,
    onLaunchKeyConsumed: () -> Unit = {},
    viewModel: MediaToolsViewModel = viewModel()
) {
    // Tools mode tabs: -1 = All 72 tools grid, 0 = Video, 1 = Image, 2 = Audio
    // Studio mode tabs: 3 = Sticker Studio, 4 = Mockup Studio
    var selectedToolTab by rememberSaveable(studioOnly, initialTab) {
        mutableIntStateOf(
            if (studioOnly) {
                if (initialTab == 4) 4 else 3
            } else {
                if (launchToolKey != null && initialTab in 0..2) initialTab else -1
            }
        )
    }
    var pendingToolKey by remember(launchToolKey) { mutableStateOf(launchToolKey) }
    var directorySearch by rememberSaveable { mutableStateOf("") }

    val recentVideos by viewModel.recentDownloadedVideos.collectAsState()

    LaunchedEffect(initialTab, launchToolKey, studioOnly) {
        if (studioOnly) {
            selectedToolTab = if (initialTab == 4) 4 else 3
        } else if (launchToolKey != null && initialTab in 0..2) {
            selectedToolTab = initialTab
            pendingToolKey = launchToolKey
        }
    }

    val animVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onAnimVideoSelected(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (studioOnly) {
                        if (selectedToolTab == 4) "Mockup Studio" else "Sticker Studio"
                    } else {
                        when (selectedToolTab) {
                            0 -> "Video Tools"
                            1 -> "Image Tools"
                            2 -> "Audio Tools"
                            else -> "Media Tools"
                        }
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (studioOnly) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Creative Studio",
                    tint = StudioGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (studioOnly) {
            // Creative Studio Switcher: Sticker Studio vs Mockup Studio
            StudioTabStrip(
                items = listOf(
                    StudioTabItem(3, "Sticker Studio", Icons.Default.Gif),
                    StudioTabItem(4, "Mockup Studio", Icons.Default.AutoAwesome)
                ),
                selectedId = selectedToolTab,
                onSelect = { selectedToolTab = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedToolTab) {
                3 -> {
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
                    FakeImageGenScreen(
                        modifier = Modifier.fillMaxSize(),
                        initialPlatformKey = pendingToolKey,
                        onKeyConsumed = {
                            pendingToolKey = null
                            onLaunchKeyConsumed()
                        }
                    )
                }
            }
        } else {
            // Unified Media Tools Mode: All / Video / Audio / Image
            StudioTabStrip(
                items = listOf(
                    StudioTabItem(-1, "All"),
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
                        onSelectTool = { item ->
                            pendingToolKey = item.toolKey
                            selectedToolTab = item.suiteTab
                        },
                        onSelectSuite = { tab -> selectedToolTab = tab }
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
    onSelectTool: (UnifiedToolCardItem) -> Unit,
    onSelectSuite: (Int) -> Unit
) {
    val allTools = remember {
        buildList {
            // Featured popular tools first matching Reference #3
            add(UnifiedToolCardItem("Trim", "Edit & Cut", 0, VideoToolType.TRIM_CUT.name, Icons.Default.ContentCut, "Video"))
            add(UnifiedToolCardItem("Compress", "Reduce Size", 0, VideoToolType.COMPRESS.name, Icons.Default.Compress, "Video"))
            add(UnifiedToolCardItem("Convert", "Change Format", 0, VideoToolType.CONVERT.name, Icons.Default.Transform, "Video"))
            add(UnifiedToolCardItem("Crop", "Resize Area", 1, ImageToolType.CROP.name, Icons.Default.Crop, "Image"))
            add(UnifiedToolCardItem("Resize", "Change Size", 1, ImageToolType.RESIZE.name, Icons.Default.PhotoSizeSelectLarge, "Image"))
            add(UnifiedToolCardItem("Remove BG", "Erase Backdrop", 1, ImageToolType.AI_REMOVE_BG.name, Icons.Default.AutoFixHigh, "Image"))
            add(UnifiedToolCardItem("Merge", "Combine Clips", 0, VideoToolType.MERGE.name, Icons.AutoMirrored.Filled.CallMerge, "Video"))
            add(UnifiedToolCardItem("Extract Audio", "Get Audio", 0, VideoToolType.EXTRACT_AUDIO.name, Icons.Default.Audiotrack, "Audio"))
            add(UnifiedToolCardItem("Speed", "Slow / Fast", 0, VideoToolType.SPEED_CONTROL.name, Icons.Default.Speed, "Video"))

            val featuredKeys = map { "${it.suiteTab}:${it.toolKey}" }.toSet()

            VideoToolType.entries.forEach { t ->
                if ("0:${t.name}" !in featuredKeys) {
                    add(UnifiedToolCardItem(t.title, t.description, 0, t.name, Icons.Default.Videocam, "Video"))
                }
            }
            AudioToolType.entries.forEach { t ->
                if ("2:${t.name}" !in featuredKeys) {
                    add(UnifiedToolCardItem(t.title, t.description, 2, t.name, Icons.Default.GraphicEq, "Audio"))
                }
            }
            ImageToolType.entries.forEach { t ->
                if ("1:${t.name}" !in featuredKeys) {
                    add(UnifiedToolCardItem(t.title, t.description, 1, t.name, Icons.Default.Image, "Image"))
                }
            }
        }
    }

    val filtered = remember(searchQuery, allTools) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allTools
        else allTools.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true) ||
                it.suiteLabel.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                modifier = Modifier.fillMaxWidth(),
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
        }

        val rows = filtered.chunked(3)
        items(rows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    Surface(
                        shape = DesignTokens.radiusMd,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(DesignTokens.radiusMd)
                            .clickable { onSelectTool(item) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(DesignTokens.radiusSm)
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Bottom CTA Banner matching Reference #3 ("Powerful Tools At Your Fingertips")
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = DesignTokens.radiusMd,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DesignTokens.radiusMd)
                    .clickable { onSelectSuite(0) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "72 Offline Utilities",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Video, Audio & Image processing at your fingertips",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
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
                .clip(DesignTokens.radiusMd)
                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusMd),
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
                        )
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("FRAME RATE", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 15, 20).forEach { fps ->
                            StudioSelectableChip(
                                label = "${fps}fps",
                                selected = selectedFps == fps,
                                onClick = { viewModel.onAnimFpsChanged(fps) }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("SPEED", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            shape = DesignTokens.radiusSm,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Preview")
                        }
                        if (selectedMode == GeneratorMode.WHATSAPP_STICKER) {
                            OutlinedButton(
                                onClick = { StickerAndGifGenerator.shareSticker(context, state.outputUri, "com.whatsapp") },
                                shape = DesignTokens.radiusSm,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { MediaStoreUtils.shareMediaFile(context, state.outputUri.toString(), outMime, "Share Sticker / GIF") },
                                shape = DesignTokens.radiusSm,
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
