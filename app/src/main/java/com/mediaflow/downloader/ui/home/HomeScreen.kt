package com.mediaflow.downloader.ui.home

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Facebook
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaflow.downloader.R
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.Platform
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.MediaFrameDark
import com.mediaflow.downloader.theme.NewsBrandCrimson
import com.mediaflow.downloader.theme.SocialBrandRose
import com.mediaflow.downloader.theme.StudioGold
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.theme.WhatsAppBrandGreen
import com.mediaflow.downloader.ui.audio.AudioToolType
import com.mediaflow.downloader.ui.components.MediaPreviewCard
import com.mediaflow.downloader.ui.components.PlatformBadge
import com.mediaflow.downloader.ui.components.PocketStudioLogoMark
import com.mediaflow.downloader.ui.components.SupportedPlatformsBar
import com.mediaflow.downloader.ui.components.WorkstationEmptyState
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.ui.image.ImageToolType
import com.mediaflow.downloader.ui.video.VideoToolType
import com.mediaflow.downloader.util.FormatUtils
import com.mediaflow.downloader.util.MediaStoreUtils
import kotlinx.coroutines.launch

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

    var showMorePlatforms by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var workstationSearch by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.checkClipboard()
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

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val urlFocusRequester = remember { FocusRequester() }
    fun showSnack(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    // Notification permission is requested only when the first download
    // actually starts (Android 13+), never on launch. The queued download
    // runs either way once the system dialog is answered.
    var pendingDownload by remember { mutableStateOf<(() -> Unit)?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        pendingDownload?.invoke()
        pendingDownload = null
    }
    fun startDownload(action: () -> Unit) {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingDownload = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    // Platform chips do real work: paste a matching copied link, otherwise
    // focus the input so the user can paste/type straight away.
    fun onPlatformChip(platform: Platform) {
        val clip = readClipboard()?.trim().orEmpty()
        val matches = clip.isNotBlank() &&
            platform.domainKeywords.any { clip.contains(it, ignoreCase = true) }
        when {
            matches -> {
                viewModel.pasteFromClipboard(clip)
                showSnack("${platform.displayName} link pasted - tap Download")
            }
            clip.startsWith("http", ignoreCase = true) -> {
                viewModel.pasteFromClipboard(clip)
                showSnack("Link pasted - tap Download")
            }
            else -> {
                urlFocusRequester.requestFocus()
                showSnack("Copy a ${platform.displayName} link, then tap again - or paste it here")
            }
        }
    }

    fun submitUrl() {
        if (urlInput.isNotBlank()) {
            viewModel.analyzeUrl()
        } else {
            val clip = readClipboard()
            if (!clip.isNullOrBlank()) {
                viewModel.pasteFromClipboard(clip)
                viewModel.analyzeUrl()
            } else {
                urlFocusRequester.requestFocus()
                showSnack("Paste a media link first")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // 1. Branded Header Bar (Pocket Studio + Pro Badge + Queue + Search + Settings)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PocketStudioLogoMark(size = 32.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)) {
                            append("Pocket ")
                        }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)) {
                            append("Studio")
                        }
                    },
                    fontSize = 18.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Active Queue Shortcut Pill
                Surface(
                    shape = DesignTokens.radiusPill,
                    color = if (activeCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        DesignTokens.hairline,
                        if (activeCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .clip(DesignTokens.radiusPill)
                        .clickable(onClick = onNavigateToDownloader)
                ) {
                    Row(
                        modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeCount > 0) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$activeCount",
                                style = TabularTelemetryStyle.copy(fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudDownload,
                                contentDescription = "Download Manager",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Pro Edition Indicator
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Pocket Studio Pro",
                    tint = StudioGold,
                    modifier = Modifier.size(20.dp)
                )

                // Quick Search Toggle
                IconButton(
                    onClick = { showSearchSheet = !showSearchSheet },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search tools & files",
                        tint = if (showSearchSheet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Settings Shortcut
                if (onNavigateToSettings != null) {
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Collapsible Quick Search
        AnimatedVisibility(visible = showSearchSheet) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                OutlinedTextField(
                    value = workstationSearch,
                    onValueChange = { workstationSearch = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search media tools, studios, or files...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (workstationSearch.isNotEmpty()) {
                            IconButton(onClick = { workstationSearch = "" }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = DesignTokens.radiusMd,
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
                                        .heightIn(min = 48.dp).padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(hit.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                                    Text(hit.category, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary))
                                }
                            }
                            matchingFiles.forEach { item ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            item.localUri?.let {
                                                MediaStoreUtils.openMediaFile(context, it, MediaStoreUtils.getMimeTypeForFileName(item.fileName))
                                            }
                                        }
                                        .heightIn(min = 48.dp).padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(FormatUtils.formatFileSize(item.totalBytes), style = TabularTelemetryStyle.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Hero Welcome & Focal Downloader Section
        // CapCut-style hero: huge cyan-gradient New Download card.
        // Gradient comes from the theme (primary -> secondary -> tertiary),
        // which the theme agent is setting to pure black + cyan + colour.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DesignTokens.radiusLg)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New Download",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        )
                    }
                    PocketStudioLogoMark(size = 54.dp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Prominent Pill Downloader Bar (Focal Point)
                Surface(
                    shape = DesignTokens.radiusPill,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        DesignTokens.hairline,
                        if (urlInput.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (urlInput.isEmpty()) {
                                Text(
                                    text = "Paste video or media link...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = urlInput,
                                onValueChange = { viewModel.onUrlChanged(it) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth().focusRequester(urlFocusRequester)
                            )
                        }

                        if (urlInput.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.onUrlChanged("") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val clip = readClipboard()
                                    if (!clip.isNullOrBlank()) {
                                        viewModel.pasteFromClipboard(clip)
                                    } else {
                                        showSnack("Clipboard is empty")
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Crisp Emerald Arrow Submit CTA
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (urlInput.isNotBlank()) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                                )
                                .clickable(enabled = analyzeState !is AnalyzeUiState.Loading) { submitUrl() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (analyzeState is AnalyzeUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Analyze & Download",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clip = readClipboard()
                            if (!clip.isNullOrBlank()) {
                                viewModel.pasteFromClipboard(clip)
                            } else {
                                urlFocusRequester.requestFocus()
                                showSnack("Clipboard is empty")
                            }
                        },
                        shape = DesignTokens.radiusPill,
                        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Paste", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { submitUrl() },
                        enabled = analyzeState !is AnalyzeUiState.Loading,
                        shape = DesignTokens.radiusPill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1.4f).height(52.dp)
                    ) {
                        if (analyzeState is AnalyzeUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing...", fontWeight = FontWeight.ExtraBold)
                        } else {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                if (detectionResult != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    detectionResult?.let { PlatformBadge(platform = it.platform) }
                }

                // Auto-detected Clipboard Banner
                AnimatedVisibility(visible = clipboardUrl != null && urlInput.isBlank()) {
                    clipboardUrl?.let { detected ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(DesignTokens.radiusSm)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), DesignTokens.radiusSm)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Copied link: $detected",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.useClipboardUrl() },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Paste", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            IconButton(onClick = { viewModel.dismissClipboardBanner() }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Clear, contentDescription = "Dismiss", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // Extraction Feedback (Preview Card or Error)
        when (val state = analyzeState) {
            is AnalyzeUiState.Idle -> {}
            is AnalyzeUiState.Loading -> {
                Spacer(modifier = Modifier.height(10.dp))
                WorkstationPanel(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Extracting available streams...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is AnalyzeUiState.Success -> {
                Spacer(modifier = Modifier.height(10.dp))
                MediaPreviewCard(
                    mediaInfo = state.mediaInfo,
                    existingDownload = state.existingDownload,
                    onDownloadClick = { format ->
                        startDownload {
                            viewModel.downloadFormat(state.mediaInfo, format)
                            showSnack("Queued: ${format.qualityLabel}")
                        }
                    }
                )
            }
            is AnalyzeUiState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                WorkstationErrorBanner(
                    title = "Extraction Failed",
                    message = state.message,
                    actionLabel = "Retry",
                    onRetry = { viewModel.analyzeUrl() }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Platform Quick Shortcuts Row (YouTube, TikTok, Instagram, More)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PlatformQuickShortcut(
                label = "YouTube",
                icon = Icons.Default.PlayCircleFilled,
                tint = Platform.YOUTUBE.brandColor,
                onClick = { onPlatformChip(Platform.YOUTUBE) }
            )
            PlatformQuickShortcut(
                label = "TikTok",
                icon = Icons.Default.Audiotrack,
                tint = Platform.TIKTOK.brandColor,
                onClick = { onPlatformChip(Platform.TIKTOK) }
            )
            PlatformQuickShortcut(
                label = "Instagram",
                icon = Icons.Default.CameraAlt,
                tint = Platform.INSTAGRAM.brandColor,
                onClick = { onPlatformChip(Platform.INSTAGRAM) }
            )
            PlatformQuickShortcut(
                label = "Facebook",
                icon = Icons.Default.Facebook,
                tint = Platform.FACEBOOK.brandColor,
                onClick = { onPlatformChip(Platform.FACEBOOK) }
            )
            PlatformQuickShortcut(
                label = "More",
                icon = Icons.Default.MoreHoriz,
                tint = MaterialTheme.colorScheme.primary,
                onClick = { showMorePlatforms = !showMorePlatforms }
            )
        }

        AnimatedVisibility(visible = showMorePlatforms) {
            Box(modifier = Modifier.padding(top = 10.dp)) {
                SupportedPlatformsBar()
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 4. Recent Downloads Section (with See All -> Download Manager)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Downloads",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
            Row(
                modifier = Modifier
                    .clip(DesignTokens.radiusXs)
                    .clickable(onClick = onNavigateToDownloader)
                    .heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "See All",
                    style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (recentDownloads.isEmpty()) {
            WorkstationEmptyState(
                icon = Icons.Default.CloudDownload,
                title = "No downloads yet",
                description = "Paste a video, audio, or image link above to save media directly to your library.",
                actionLabel = "Open Download Manager",
                onAction = onNavigateToDownloader
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recentDownloads.take(3).forEach { item ->
                    RecentDownloadCompactRow(
                        item = item,
                        onOpen = {
                            item.localUri?.let {
                                MediaStoreUtils.openMediaFile(context, it, MediaStoreUtils.getMimeTypeForFileName(item.fileName))
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 5. Quick Access to Tools & Studios
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Tools",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
            TextButton(
                onClick = { onNavigateToTools(0) },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("${VideoToolType.entries.size + AudioToolType.entries.size + ImageToolType.entries.size} Tools", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickWorkspaceButton(
                title = "Video",
                subtitle = "${VideoToolType.entries.size} tools",
                icon = Icons.Default.Videocam,
                gradient = HomeToolGradients[0],
                onClick = { onNavigateToTools(0) },
                modifier = Modifier.weight(1f)
            )
            QuickWorkspaceButton(
                title = "Audio",
                subtitle = "${AudioToolType.entries.size} tools",
                icon = Icons.Default.Audiotrack,
                gradient = HomeToolGradients[1],
                onClick = { onNavigateToTools(2) },
                modifier = Modifier.weight(1f)
            )
            QuickWorkspaceButton(
                title = "Image",
                subtitle = "${ImageToolType.entries.size} tools",
                icon = Icons.Default.Image,
                gradient = HomeToolGradients[2],
                onClick = { onNavigateToTools(1) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioQuickPill("Sticker Studio", Icons.Default.Gif, MaterialTheme.colorScheme.primary) {
                onLaunchSpecificTool(3, null)
            }
            StudioQuickPill("WhatsApp", Icons.AutoMirrored.Filled.Chat, WhatsAppBrandGreen) {
                onLaunchSpecificTool(4, "WA")
            }
            StudioQuickPill("X / Twitter", Icons.Default.AlternateEmail, MaterialTheme.colorScheme.onBackground) {
                onLaunchSpecificTool(4, "X")
            }
            StudioQuickPill("News", Icons.Default.Newspaper, NewsBrandCrimson) {
                onLaunchSpecificTool(4, "NEWS")
            }
            StudioQuickPill("IG & TikTok", Icons.Default.CameraAlt, SocialBrandRose) {
                onLaunchSpecificTool(4, "SOCIAL")
            }
            StudioQuickPill("Library", Icons.Default.VideoLibrary, MaterialTheme.colorScheme.primary) {
                onNavigateToLibrary()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
    }
}

// Colourful design accents for circular quick-tool / platform icons.
private val HomeToolGradients = listOf(
    listOf(Color(0xFF00E5FF), Color(0xFF2979FF)),
    listOf(Color(0xFFFF4081), Color(0xFFAA00FF)),
    listOf(Color(0xFFFFC400), Color(0xFFFF6D00))
)

@Composable
private fun PlatformQuickShortcut(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(tint, tint.copy(alpha = 0.55f)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = "Paste $label link", tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            maxLines = 1
        )
    }
}

@Composable
private fun RecentDownloadCompactRow(
    item: DownloadItem,
    onOpen: () -> Unit
) {
    Surface(
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(DesignTokens.radiusSm)
                    .background(MediaFrameDark),
                contentAlignment = Alignment.Center
            ) {
                if (!item.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title.ifBlank { item.fileName },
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
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.ifBlank { item.fileName },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${FormatUtils.formatFileSize(item.totalBytes)} · ${item.platform.displayName}",
                    style = TabularTelemetryStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Open",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickWorkspaceButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(
                text = subtitle,
                style = TabularTelemetryStyle.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun StudioQuickPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(DesignTokens.radiusPill)
            .background(MaterialTheme.colorScheme.surface)
            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusPill)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlatformQuickShortcutPreview() {
    MaterialTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            PlatformQuickShortcut("YouTube", Icons.Default.PlayCircleFilled, Platform.YOUTUBE.brandColor) {}
            PlatformQuickShortcut("TikTok", Icons.Default.Audiotrack, Platform.TIKTOK.brandColor) {}
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun QuickWorkspaceButtonPreview() {
    MaterialTheme {
        QuickWorkspaceButton("Video", "${VideoToolType.entries.size} tools", Icons.Default.Videocam, HomeToolGradients[0], onClick = {})
    }
}
