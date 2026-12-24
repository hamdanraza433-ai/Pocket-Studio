package com.mediaflow.downloader.ui.downloads

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediaflow.downloader.data.model.DownloadStatus
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.ui.components.DownloadItemCard
import com.mediaflow.downloader.ui.components.MediaPreviewCard
import com.mediaflow.downloader.ui.components.PlatformBadge
import com.mediaflow.downloader.ui.components.StudioTabItem
import com.mediaflow.downloader.ui.components.StudioTabStrip
import com.mediaflow.downloader.ui.components.WorkstationEmptyState
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.ui.home.AnalyzeUiState
import com.mediaflow.downloader.ui.home.HomeViewModel
import com.mediaflow.downloader.util.MediaStoreUtils
import kotlinx.coroutines.launch

@Composable
fun DownloadsScreen(
    modifier: Modifier = Modifier,
    viewModel: DownloadsViewModel = viewModel(),
    homeViewModel: HomeViewModel? = null,
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val downloads by viewModel.downloads.collectAsState()
    val activeProgress by viewModel.activeProgress.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showUrlBar by remember { mutableStateOf(false) }

    val activeItems = downloads.filter { item ->
        item.status == DownloadStatus.DOWNLOADING ||
            item.status == DownloadStatus.QUEUED ||
            item.status == DownloadStatus.PAUSED ||
            activeProgress.containsKey(item.id)
    }
    val completedItems = downloads.filter { item ->
        item.status == DownloadStatus.COMPLETED && !activeProgress.containsKey(item.id)
    }
    val failedItems = downloads.filter { item ->
        (item.status == DownloadStatus.FAILED || item.status == DownloadStatus.CANCELLED) && !activeProgress.containsKey(item.id)
    }

    val storageDest = remember { MediaStoreUtils.getStorageDisplayPath(context) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun showSnack(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    // Snackbar with Open action when a download newly completes while
    // this screen is visible (initial list is not announced).
    var seenCompletedIds by remember { mutableStateOf<Set<Long>?>(null) }
    LaunchedEffect(completedItems.map { it.id }) {
        val currentIds = completedItems.map { it.id }.toSet()
        val previous = seenCompletedIds
        seenCompletedIds = currentIds
        if (previous != null) {
            val newlyCompleted = completedItems.firstOrNull { it.id !in previous }
            if (newlyCompleted != null) {
                val result = snackbarHostState.showSnackbar(
                    message = "Download complete: ${newlyCompleted.title.ifBlank { newlyCompleted.fileName }}",
                    actionLabel = if (!newlyCompleted.localUri.isNullOrBlank()) "Open" else null,
                    withDismissAction = true
                )
                if (result == SnackbarResult.ActionPerformed) {
                    newlyCompleted.localUri?.let { uri ->
                        MediaStoreUtils.openMediaFile(
                            context, uri,
                            MediaStoreUtils.getMimeTypeForFileName(newlyCompleted.fileName)
                        )
                    }
                }
            }
        }
    }

    // Snackbar with Retry action when a download newly fails.
    var seenFailedIds by remember { mutableStateOf<Set<Long>?>(null) }
    LaunchedEffect(failedItems.map { it.id }) {
        val currentIds = failedItems.map { it.id }.toSet()
        val previous = seenFailedIds
        seenFailedIds = currentIds
        if (previous != null) {
            val newlyFailed = failedItems.firstOrNull {
                it.id !in previous && it.status == DownloadStatus.FAILED
            }
            if (newlyFailed != null) {
                val result = snackbarHostState.showSnackbar(
                    message = "Download failed: ${newlyFailed.title.ifBlank { newlyFailed.fileName }}",
                    actionLabel = "Retry",
                    withDismissAction = true
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.retryDownload(newlyFailed)
                }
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
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (onBackClick != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(DesignTokens.radiusSm)
                            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = "Download Manager",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (homeViewModel != null) {
                    OutlinedButton(
                        onClick = { showUrlBar = !showUrlBar },
                        shape = DesignTokens.radiusPill,
                        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (showUrlBar) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showUrlBar) "Close" else "Add URL", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (completedItems.isNotEmpty() || failedItems.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(DesignTokens.radiusSm)
                            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { showClearDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear History",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Collapsible New URL Panel
        if (homeViewModel != null) {
            val urlInput by homeViewModel.urlInput.collectAsState()
            val detectionResult by homeViewModel.detectionResult.collectAsState()
            val analyzeState by homeViewModel.analyzeState.collectAsState()

            AnimatedVisibility(
                visible = showUrlBar,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                WorkstationPanel(
                    modifier = Modifier.padding(bottom = 12.dp),
                    contentPadding = 12.dp
                ) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { homeViewModel.onUrlChanged(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Paste link to queue...", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 4.dp)) {
                                if (urlInput.isNotEmpty()) {
                                    IconButton(onClick = { homeViewModel.onUrlChanged("") }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(15.dp))
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        val clip = clipboardManager.getText()?.text
                                        if (!clip.isNullOrBlank()) {
                                            homeViewModel.pasteFromClipboard(clip)
                                        } else {
                                            showSnack("Clipboard is empty")
                                        }
                                    },
                                    shape = DesignTokens.radiusSm,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Paste", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        },
                        singleLine = true,
                        shape = DesignTokens.radiusSm,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    detectionResult?.let { det ->
                        Spacer(modifier = Modifier.height(6.dp))
                        PlatformBadge(platform = det.platform)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { homeViewModel.analyzeUrl() },
                        enabled = urlInput.isNotBlank() && analyzeState !is AnalyzeUiState.Loading,
                        shape = DesignTokens.radiusSm,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (analyzeState is AnalyzeUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing...", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Text("Analyze & Add to Queue", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    when (val st = analyzeState) {
                        is AnalyzeUiState.Success -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            MediaPreviewCard(
                                mediaInfo = st.mediaInfo,
                                existingDownload = st.existingDownload,
                                onDownloadClick = { format ->
                                    homeViewModel.downloadFormat(st.mediaInfo, format)
                                    showUrlBar = false
                                    selectedTab = 0
                                    showSnack("Added to queue")
                                }
                            )
                        }
                        is AnalyzeUiState.Error -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            WorkstationErrorBanner(
                                title = "Unable to extract link",
                                message = st.message,
                                actionLabel = "Retry",
                                onRetry = { homeViewModel.analyzeUrl() }
                            )
                        }
                        else -> {}
                    }
                }
            }
        }

        // Queue Filter Pills (Active / Completed / Failed)
        StudioTabStrip(
            items = listOf(
                StudioTabItem(0, "Active", badge = activeItems.size.toString()),
                StudioTabItem(1, "Completed", badge = completedItems.size.toString()),
                StudioTabItem(2, "Failed", badge = failedItems.size.toString())
            ),
            selectedId = selectedTab,
            onSelect = { selectedTab = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> {
                    if (activeItems.isEmpty()) {
                        WorkstationEmptyState(
                            icon = Icons.Default.CloudDownload,
                            title = "Queue is clear",
                            description = "Paste a link on Home or tap Add URL above to start downloading.",
                            actionLabel = if (homeViewModel != null) "Add Download URL" else null,
                            onAction = if (homeViewModel != null) { { showUrlBar = true } } else null
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val hasDownloading = activeItems.any { it.status == DownloadStatus.DOWNLOADING || activeProgress.containsKey(it.id) }
                                val hasPaused = activeItems.any { it.status == DownloadStatus.PAUSED }

                                if (hasDownloading) {
                                    OutlinedButton(
                                        onClick = { viewModel.pauseAll() },
                                        shape = DesignTokens.radiusPill,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pause All", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }

                                if (hasPaused) {
                                    OutlinedButton(
                                        onClick = { viewModel.resumeAll() },
                                        shape = DesignTokens.radiusPill,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Resume All", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }

                                OutlinedButton(
                                    onClick = { viewModel.cancelAll() },
                                    shape = DesignTokens.radiusPill,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cancel All", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(activeItems, key = { it.id }) { item ->
                                    val live = activeProgress[item.id]
                                    DownloadItemCard(
                                        item = item,
                                        liveProgress = live,
                                        onOpenClick = {
                                            item.localUri?.let { uri ->
                                                MediaStoreUtils.openMediaFile(
                                                    context,
                                                    uri,
                                                    MediaStoreUtils.getMimeTypeForFileName(item.fileName)
                                                )
                                            }
                                        },
                                        onShareClick = {
                                            item.localUri?.let { uri ->
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = MediaStoreUtils.getMimeTypeForFileName(item.fileName)
                                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(uri))
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Share ${item.title}"))
                                            }
                                        },
                                        onDeleteClick = { viewModel.deleteDownload(item) },
                                        onCancelClick = { viewModel.cancelDownload(item.id) },
                                        onRetryClick = { viewModel.retryDownload(item) },
                                        onPauseClick = { viewModel.pauseDownload(item.id) },
                                        onResumeClick = { viewModel.resumeDownload(item.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (completedItems.isEmpty()) {
                        WorkstationEmptyState(
                            icon = Icons.Default.DownloadDone,
                            title = "No completed downloads",
                            description = "Finished videos, audio tracks, and images appear here and in Media Library."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(completedItems, key = { it.id }) { item ->
                                DownloadItemCard(
                                    item = item,
                                    liveProgress = null,
                                    onOpenClick = {
                                        item.localUri?.let { uri ->
                                            MediaStoreUtils.openMediaFile(
                                                context,
                                                uri,
                                                MediaStoreUtils.getMimeTypeForFileName(item.fileName)
                                            )
                                        }
                                    },
                                    onShareClick = {
                                        item.localUri?.let { uri ->
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = MediaStoreUtils.getMimeTypeForFileName(item.fileName)
                                                putExtra(Intent.EXTRA_STREAM, Uri.parse(uri))
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share ${item.title}"))
                                        }
                                    },
                                    onOpenFolderClick = {
                                        val uri = item.localUri
                                        if (!uri.isNullOrBlank()) {
                                            MediaStoreUtils.openFolderForMedia(context, uri)
                                        } else {
                                            showSnack("Saved in: $storageDest")
                                        }
                                    },
                                    onDeleteClick = { viewModel.deleteDownload(item) },
                                    onCancelClick = {},
                                    onRetryClick = { viewModel.retryDownload(item) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (failedItems.isEmpty()) {
                        WorkstationEmptyState(
                            icon = Icons.Default.ErrorOutline,
                            title = "No failed transfers",
                            description = "Interrupted or cancelled downloads appear here with one-tap retry."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(failedItems, key = { it.id }) { item ->
                                DownloadItemCard(
                                    item = item,
                                    liveProgress = null,
                                    onOpenClick = {},
                                    onShareClick = {},
                                    onDeleteClick = { viewModel.deleteDownload(item) },
                                    onCancelClick = {},
                                    onRetryClick = { viewModel.retryDownload(item) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Library Info Strip (matching Emerald/Mint reference banner)
        Surface(
            shape = DesignTokens.radiusLg,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Downloads are saved in Pocket Studio Library",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = storageDest,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = DesignTokens.radiusMd,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Clear Queue Records", fontWeight = FontWeight.Bold) },
            text = { Text("Remove finished and failed download records? Files saved on your device remain untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearCompleted(deleteFiles = false)
                        viewModel.clearFailed()
                        showClearDialog = false
                    },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear Records", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
