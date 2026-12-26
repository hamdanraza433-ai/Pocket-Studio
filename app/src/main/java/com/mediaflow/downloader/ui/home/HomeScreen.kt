package com.mediaflow.downloader.ui.home

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.ElectricCyan
import com.mediaflow.downloader.theme.MediaFrameDark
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
import com.mediaflow.downloader.ui.components.MediaPreviewCard
import com.mediaflow.downloader.ui.components.PlatformBadge
import com.mediaflow.downloader.ui.components.PocketStudioBrandBar
import com.mediaflow.downloader.ui.components.StudioCircleIconButton
import com.mediaflow.downloader.ui.components.StudioGradientOrb
import com.mediaflow.downloader.ui.components.SupportedPlatformsBar
import com.mediaflow.downloader.ui.components.WorkstationEmptyState
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.ui.image.ImageToolType
import com.mediaflow.downloader.ui.video.VideoToolType
import com.mediaflow.downloader.util.FormatUtils
import com.mediaflow.downloader.util.MediaStoreUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class HomeSearchHit(
    val title: String,
    val category: String,
    val tabIndex: Int,
    val toolKey: String?
)

@Composable
fun HomeScreen(
    onNavigateToDownloader: () -> Unit,
    onNavigateToTools: (Int) -> Unit = {},
    onLaunchSpecificTool: (Int, String?) -> Unit = { tab, _ -> onNavigateToTools(tab) },
    onNavigateToLibrary: () -> Unit,
    onNavigateToSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current

    val urlInput by viewModel.urlInput.collectAsState()
    val detectionResult by viewModel.detectionResult.collectAsState()
    val analyzeState by viewModel.analyzeState.collectAsState()
    val clipboardUrl by viewModel.clipboardDetectedUrl.collectAsState()
    val recentDownloads by viewModel.recentDownloads.collectAsState()
    val activeProgress by viewModel.activeProgress.collectAsState()
    val activeCount = activeProgress.size

    var showUrlDock by remember { mutableStateOf(false) }
    var showMorePlatforms by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var workstationSearch by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.checkClipboard()
    }

    LaunchedEffect(urlInput, analyzeState) {
        if (urlInput.isNotBlank() || analyzeState !is AnalyzeUiState.Idle) {
            showUrlDock = true
        }
    }

    val searchHits = remember(workstationSearch) {
        val q = workstationSearch.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            buildList {
                VideoToolType.entries
                    .filter { it.title.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true) }
                    .take(4)
                    .forEach { add(HomeSearchHit(it.title, "Video Tools", 0, it.name)) }
                ImageToolType.entries
                    .filter { it.title.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true) }
                    .take(4)
                    .forEach { add(HomeSearchHit(it.title, "Image Tools", 1, it.name)) }
                AudioToolType.entries
                    .filter { it.title.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true) }
                    .take(4)
                    .forEach { add(HomeSearchHit(it.title, "Audio Tools", 2, it.name)) }
                val studios = listOf(
                    Triple("Sticker & GIF Studio", "Stickers", 3 to null),
                    Triple("WhatsApp Chat & Status Mockup", "Mockup Studio", 4 to "WA"),
                    Triple("X / Twitter Post & Thread Mockup", "Mockup Studio", 4 to "X"),
                    Triple("Breaking News & Newspaper Front Page", "Mockup Studio", 4 to "NEWS"),
                    Triple("Instagram & TikTok Reel Mockup", "Mockup Studio", 4 to "SOCIAL")
                )
                studios.filter { it.first.contains(q, ignoreCase = true) || it.second.contains(q, ignoreCase = true) }
                    .forEach { add(HomeSearchHit(it.first, it.second, it.third.first, it.third.second)) }
            }.take(8)
        }
    }

    val matchingFiles = remember(workstationSearch, recentDownloads) {
        val q = workstationSearch.trim()
        if (q.isEmpty()) emptyList()
        else recentDownloads.filter {
            it.title.contains(q, ignoreCase = true) || it.fileName.contains(q, ignoreCase = true)
        }.take(4)
    }

    val readClipboard: () -> String? = {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // 1. Branded Header Bar (Pocket Studio + Search + Queue/Downloads)
        PocketStudioBrandBar {
            StudioCircleIconButton(
                icon = Icons.Default.Search,
                contentDescription = "Search tools and files",
                active = showSearchSheet,
                onClick = { showSearchSheet = !showSearchSheet }
            )

            StudioCircleIconButton(
                icon = Icons.Default.CloudDownload,
                contentDescription = "Download Manager",
                active = activeCount > 0,
                badgeDotColor = if (activeCount > 0) ElectricCyan else ElectricCyan.copy(alpha = 0.7f),
                onClick = onNavigateToDownloader
            )
        }

        // Collapsible Quick Search
        AnimatedVisibility(visible = showSearchSheet) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                OutlinedTextField(
                    value = workstationSearch,
                    onValueChange = { workstationSearch = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Search 72 media tools, studios, or files...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (workstationSearch.isNotEmpty()) {
                            IconButton(onClick = { workstationSearch = "" }, modifier = Modifier.size(30.dp)) {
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

                if (workstationSearch.isNotBlank()) {
                    WorkstationPanel(modifier = Modifier.padding(top = 8.dp), contentPadding = 10.dp) {
                        if (searchHits.isEmpty() && matchingFiles.isEmpty()) {
                            Text(
                                text = "No matching tools or files for \"$workstationSearch\"",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        } else {
                            searchHits.forEachIndexed { idx, hit ->
                                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            workstationSearch = ""
                                            showSearchSheet = false
                                            onLaunchSpecificTool(hit.tabIndex, hit.toolKey)
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        hit.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        hit.category,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            matchingFiles.forEach { item ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            item.localUri?.let {
                                                MediaStoreUtils.openMediaFile(
                                                    context,
                                                    it,
                                                    MediaStoreUtils.getMimeTypeForFileName(item.fileName)
                                                )
                                            }
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        FormatUtils.formatFileSize(item.totalBytes),
                                        style = TabularTelemetryStyle.copy(
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Hero "New Download" Cyan-to-Blue Card (Matches Reference #1)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = DesignTokens.radiusXl,
                    ambientColor = ElectricCyan.copy(alpha = 0.45f),
                    spotColor = RoyalBlue.copy(alpha = 0.55f)
                )
                .clip(DesignTokens.radiusXl)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF23EEFF),
                            Color(0xFF00B4FF),
                            Color(0xFF1565FF)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(900f, 450f)
                    )
                )
                .clickable {
                    if (!showUrlDock) {
                        showUrlDock = true
                        val clip = readClipboard()
                        if (!clip.isNullOrBlank() && (clip.startsWith("http://") || clip.startsWith("https://")) && urlInput.isBlank()) {
                            viewModel.pasteFromClipboard(clip)
                        }
                    } else if (urlInput.isBlank() && analyzeState is AnalyzeUiState.Idle) {
                        showUrlDock = false
                    }
                }
        ) {
            // Subtle geometric backdrop arcs, dot matrix & translucent play mark
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Soft glowing top-left highlight
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)
                    ),
                    radius = w * 0.45f,
                    center = Offset(w * 0.15f, h * 0.1f)
                )

                // Sweeping decorative rings
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = h * 0.95f,
                    center = Offset(w * 0.78f, h * 0.55f),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = h * 1.35f,
                    center = Offset(w * 0.85f, h * 0.45f),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // Right-side giant soft play triangle watermark
                val playPath = Path().apply {
                    moveTo(w * 0.81f, h * 0.14f)
                    lineTo(w * 1.03f, h * 0.50f)
                    lineTo(w * 0.81f, h * 0.86f)
                    close()
                }
                drawPath(
                    path = playPath,
                    color = Color.White.copy(alpha = 0.16f),
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Halftone dot matrix in top-right
                val dotGap = 9.dp.toPx()
                for (row in 0..4) {
                    for (col in 0..7) {
                        val alpha = (0.28f - row * 0.04f - col * 0.02f).coerceAtLeast(0.05f)
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = 1.6.dp.toPx(),
                            center = Offset(w * 0.72f + col * dotGap, 14.dp.toPx() + row * dotGap)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // White Circular '+' Button
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                showUrlDock = true
                                val clip = readClipboard()
                                if (!clip.isNullOrBlank() && (clip.startsWith("http://") || clip.startsWith("https://"))) {
                                    viewModel.pasteFromClipboard(clip)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (analyzeState is AnalyzeUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = RoyalBlue,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Download",
                                tint = RoyalBlue,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New Download",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Paste any link",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Expandable URL Intake Bar inside Hero Card
                AnimatedVisibility(
                    visible = showUrlDock || urlInput.isNotBlank(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        Surface(
                            shape = DesignTokens.radiusPill,
                            color = Color(0xFF07111F).copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 14.dp, end = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (urlInput.isEmpty()) {
                                        Text(
                                            text = "https://youtube.com, instagram, tiktok...",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color.White.copy(alpha = 0.62f)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = urlInput,
                                        onValueChange = { viewModel.onUrlChanged(it) },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                        cursorBrush = SolidColor(ElectricCyan),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (urlInput.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.onUrlChanged("") },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Clear",
                                            tint = Color.White.copy(alpha = 0.78f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            val clip = readClipboard()
                                            if (!clip.isNullOrBlank()) {
                                                viewModel.pasteFromClipboard(clip)
                                            } else {
                                                Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentPaste,
                                            contentDescription = "Paste",
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(ElectricCyan, RoyalBlue)))
                                        .clickable(enabled = analyzeState !is AnalyzeUiState.Loading) {
                                            if (urlInput.isNotBlank()) {
                                                viewModel.analyzeUrl()
                                            } else {
                                                val clip = readClipboard()
                                                if (!clip.isNullOrBlank()) {
                                                    viewModel.pasteFromClipboard(clip)
                                                    viewModel.analyzeUrl()
                                                } else {
                                                    Toast.makeText(context, "Paste a media link first", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Analyze",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (detectionResult != null) {
                                PlatformBadge(platform = detectionResult!!.platform)
                            } else {
                                Text(
                                    text = "YouTube · IG · TikTok · X · Reddit · More",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.85f),
                                        letterSpacing = 0.2.sp
                                    )
                                )
                            }

                            Text(
                                text = if (showMorePlatforms) "Hide sites" else "Supported sites",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .clip(DesignTokens.radiusPill)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .clickable { showMorePlatforms = !showMorePlatforms }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Clipboard Auto-detect Pill
        AnimatedVisibility(visible = clipboardUrl != null && urlInput.isBlank()) {
            clipboardUrl?.let { detected ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(DesignTokens.radiusMd)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), DesignTokens.radiusMd)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = detected,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            showUrlDock = true
                            viewModel.useClipboardUrl()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Analyze", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    IconButton(onClick = { viewModel.dismissClipboardBanner() }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Clear, contentDescription = "Dismiss", modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Supported platforms bar when toggled
        AnimatedVisibility(visible = showMorePlatforms) {
            Box(modifier = Modifier.padding(top = 10.dp)) {
                SupportedPlatformsBar()
            }
        }

        // Active Downloads Live Strip
        if (activeCount > 0) {
            val leadProgress = activeProgress.values.firstOrNull()
            Spacer(modifier = Modifier.height(10.dp))
            WorkstationPanel(
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                onClick = onNavigateToDownloader,
                contentPadding = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$activeCount active download${if (activeCount > 1) "s" else ""}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = if (leadProgress != null) "${(leadProgress.fraction * 100).toInt()}% · Queue >" else "Open Queue >",
                        style = TabularTelemetryStyle.copy(color = MaterialTheme.colorScheme.primary)
                    )
                }
                if (leadProgress != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { leadProgress.fraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(DesignTokens.radiusPill),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                }
            }
        }

        // Extraction Feedback (Preview Card or Error)
        when (val state = analyzeState) {
            is AnalyzeUiState.Idle -> {}
            is AnalyzeUiState.Loading -> {
                Spacer(modifier = Modifier.height(12.dp))
                WorkstationPanel(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Extracting available streams...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is AnalyzeUiState.Success -> {
                Spacer(modifier = Modifier.height(12.dp))
                MediaPreviewCard(
                    mediaInfo = state.mediaInfo,
                    existingDownload = state.existingDownload,
                    onDownloadClick = { format ->
                        viewModel.downloadFormat(state.mediaInfo, format)
                        Toast.makeText(context, "Queued: ${format.qualityLabel}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            is AnalyzeUiState.Error -> {
                Spacer(modifier = Modifier.height(12.dp))
                WorkstationErrorBanner(
                    title = "Extraction Failed",
                    message = state.message,
                    actionLabel = "Retry",
                    onRetry = { viewModel.analyzeUrl() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Discovery / Creator Spotlight Cards (Trending / Shorts / Reels)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TrendingHighlightCard(
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTools(4) }
            )
            ShortsHighlightCard(
                modifier = Modifier.weight(1f),
                onClick = { onLaunchSpecificTool(0, VideoToolType.TRIM_CUT.name) }
            )
            ReelsHighlightCard(
                modifier = Modifier.weight(1f),
                onClick = { onLaunchSpecificTool(4, "SOCIAL") }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Quick Tools Section (2 x 4 Glowing Gradient Orbs)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Tools",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Row(
                modifier = Modifier
                    .clip(DesignTokens.radiusXs)
                    .clickable { onNavigateToTools(-1) }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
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
                icon = Icons.Default.Compress,
                label = "Compress",
                gradientColors = listOf(Color(0xFF9333EA), StudioPurpleDeep),
                onClick = { onLaunchSpecificTool(0, VideoToolType.COMPRESS.name) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.ContentCut,
                label = "Trim",
                gradientColors = listOf(Color(0xFFFF8A00), StudioOrange),
                onClick = { onLaunchSpecificTool(0, VideoToolType.TRIM_CUT.name) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.AutoMirrored.Filled.CallMerge,
                label = "Merge",
                gradientColors = listOf(Color(0xFFF43F5E), StudioMagenta),
                onClick = { onLaunchSpecificTool(0, VideoToolType.MERGE.name) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.Sync,
                label = "Convert",
                gradientColors = listOf(Color(0xFF00C2FF), RoyalBlue),
                onClick = { onLaunchSpecificTool(0, VideoToolType.CONVERT.name) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StudioGradientOrb(
                icon = Icons.Default.GraphicEq,
                label = "Audio",
                gradientColors = listOf(StudioEmerald, StudioEmeraldDeep),
                onClick = { onLaunchSpecificTool(0, VideoToolType.EXTRACT_AUDIO.name) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.Gif,
                label = "GIF",
                gradientColors = listOf(Color(0xFFFACC15), StudioAmber),
                onClick = { onLaunchSpecificTool(0, VideoToolType.VIDEO_TO_GIF.name) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.EmojiEmotions,
                label = "Sticker",
                gradientColors = listOf(Color(0xFFFF4D4D), StudioCoral),
                onClick = { onLaunchSpecificTool(3, null) },
                modifier = Modifier.weight(1f)
            )
            StudioGradientOrb(
                icon = Icons.Default.PhoneIphone,
                label = "Mockup",
                gradientColors = listOf(StudioIndigo, StudioViolet),
                onClick = { onLaunchSpecificTool(4, null) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. Recent Section (2-up Media Cards matching Reference #1)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Row(
                modifier = Modifier
                    .clip(DesignTokens.radiusXs)
                    .clickable(onClick = onNavigateToLibrary)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View all",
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

        Spacer(modifier = Modifier.height(10.dp))

        if (recentDownloads.isEmpty()) {
            WorkstationEmptyState(
                icon = Icons.Default.CloudDownload,
                title = "No recent media yet",
                description = "Paste any video, audio, or image link in New Download above to save media into your Library.",
                actionLabel = "Open Download Manager",
                onAction = onNavigateToDownloader
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recentDownloads.take(6), key = { it.id }) { item ->
                    RecentMediaPosterCard(
                        item = item,
                        onOpen = {
                            item.localUri?.let {
                                MediaStoreUtils.openMediaFile(
                                    context,
                                    it,
                                    MediaStoreUtils.getMimeTypeForFileName(item.fileName)
                                )
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun TrendingHighlightCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(116.dp)
            .clip(DesignTokens.radiusLg)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF33144D), Color(0xFF831843), Color(0xFFEA580C)),
                    start = Offset(0f, 0f),
                    end = Offset(300f, 350f)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), DesignTokens.radiusLg)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            // Atmospheric horizon glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFBBF24).copy(alpha = 0.45f), Color.Transparent)
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.72f, h * 0.42f)
            )
            // Subtle silhouette wave at bottom
            val wave = Path().apply {
                moveTo(0f, h * 0.74f)
                cubicTo(w * 0.32f, h * 0.56f, w * 0.65f, h * 0.84f, w, h * 0.68f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave, Color(0xFF0A0614).copy(alpha = 0.58f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFFF6B00), Color(0xFFEF4444)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }

            Column {
                Text(
                    text = "Trending",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = "Hot templates",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ShortsHighlightCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(116.dp)
            .clip(DesignTokens.radiusLg)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFE11D48), Color(0xFFFF3B30), Color(0xFFFF7A00)),
                    start = Offset(0f, 0f),
                    end = Offset(300f, 350f)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f), DesignTokens.radiusLg)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            rotate(degrees = -12f, pivot = Offset(w * 0.54f, h * 0.42f)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.6f),
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.64f, h * 0.52f),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            val play = Path().apply {
                moveTo(w * 0.46f, h * 0.28f)
                lineTo(w * 0.66f, h * 0.41f)
                lineTo(w * 0.46f, h * 0.54f)
                close()
            }
            drawPath(play, Color.White.copy(alpha = 0.92f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "Shorts",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            Text(
                text = "Vertical videos",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReelsHighlightCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(116.dp)
            .clip(DesignTokens.radiusLg)
            .background(
                Brush.linearGradient(
                    colors = listOf(StudioViolet, StudioMagenta, RoyalBlue),
                    start = Offset(0f, 0f),
                    end = Offset(300f, 350f)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f), DesignTokens.radiusLg)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val wave1 = Path().apply {
                moveTo(0f, h * 0.45f)
                cubicTo(w * 0.35f, h * 0.18f, w * 0.65f, h * 0.72f, w, h * 0.36f)
            }
            drawPath(
                wave1,
                color = Color.White.copy(alpha = 0.22f),
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Reels",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            Text(
                text = "For creators",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentMediaPosterCard(
    item: DownloadItem,
    onOpen: () -> Unit
) {
    val dateLabel = remember(item.timestamp) {
        val diff = System.currentTimeMillis() - item.timestamp
        val dayMs = 24L * 60 * 60 * 1000
        when {
            diff < dayMs -> "Today"
            diff < 2 * dayMs -> "Yesterday"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(item.timestamp))
        }
    }

    Column(
        modifier = Modifier
            .width(166.dp)
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onOpen)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(DesignTokens.radiusMd)
                .background(MediaFrameDark)
                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusMd),
            contentAlignment = Alignment.Center
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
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
                    modifier = Modifier.size(28.dp)
                )
            }

            // Frosted circular play badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Open",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Bottom-right telemetry pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(DesignTokens.radiusXs)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.quality.ifBlank { item.fileType.name },
                    style = TabularTelemetryStyle.copy(fontSize = 9.5.sp, color = Color.White),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = item.title.ifBlank { item.fileName },
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${item.platform.displayName} • ${FormatUtils.formatFileSize(item.totalBytes)}",
            style = TabularTelemetryStyle.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1
            )
        }
    }
}
