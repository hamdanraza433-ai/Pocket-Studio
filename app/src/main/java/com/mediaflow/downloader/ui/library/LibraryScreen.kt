package com.mediaflow.downloader.ui.library

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.DownloadStatus
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.downloader.DownloadProgress
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.ElectricCyan
import com.mediaflow.downloader.theme.MediaFrameDark
import com.mediaflow.downloader.theme.RoyalBlue
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.ui.components.DownloadItemCard
import com.mediaflow.downloader.ui.components.PocketStudioBrandBar
import com.mediaflow.downloader.ui.components.SpecReadoutCell
import com.mediaflow.downloader.ui.components.StudioCircleIconButton
import com.mediaflow.downloader.ui.components.StudioDisplayHeader
import com.mediaflow.downloader.ui.components.StudioSelectableChip
import com.mediaflow.downloader.ui.components.WorkstationEmptyState
import com.mediaflow.downloader.util.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface LibraryFeedEntry {
    data class Active(val item: DownloadItem, val liveProgress: DownloadProgress?) : LibraryFeedEntry
    data class Completed(val item: DownloadItem) : LibraryFeedEntry
}

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    onNavigateToDownloader: () -> Unit = {},
    onNewDownloadClick: () -> Unit = onNavigateToDownloader,
    viewModel: LibraryViewModel = viewModel()
) {
    val context = LocalContext.current
    val items by viewModel.filteredLibrary.collectAsState()
    val activeDownloads by viewModel.activeDownloads.collectAsState()
    val activeProgress by viewModel.activeProgress.collectAsState()
    val storageStats by viewModel.storageStats.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val viewMode by viewModel.viewMode.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val filterFavoritesOnly by viewModel.filterFavoritesOnly.collectAsState()

    var showSortMenu by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<DownloadItem?>(null) }
    var deletePhysicalFile by remember { mutableStateOf(true) }
    var itemForDetails by remember { mutableStateOf<DownloadItem?>(null) }

    val gridEntries = remember(activeDownloads, activeProgress, items) {
        buildList {
            activeDownloads.forEach { active ->
                add(LibraryFeedEntry.Active(active, activeProgress[active.id]))
            }
            items.forEach { completed ->
                add(LibraryFeedEntry.Completed(completed))
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // 1. Top Brand Header matching Reference #2/#3
            PocketStudioBrandBar {
                StudioCircleIconButton(
                    icon = Icons.Default.Search,
                    contentDescription = "Search Library",
                    active = showSearchBar || searchQuery.isNotEmpty(),
                    onClick = { showSearchBar = !showSearchBar }
                )

                Box {
                    StudioCircleIconButton(
                        icon = Icons.Default.MoreVert,
                        contentDescription = "Library options",
                        active = filterFavoritesOnly,
                        onClick = { showOverflowMenu = true }
                    )

                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (viewMode == LibraryViewMode.GRID) "Switch to List View" else "Switch to Grid View") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (viewMode == LibraryViewMode.GRID) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                viewModel.toggleViewMode()
                                showOverflowMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (filterFavoritesOnly) "Show All Media" else "Favorites Only") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (filterFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (filterFavoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                viewModel.toggleFilterFavorites()
                                showOverflowMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Open Download Manager") },
                            leadingIcon = { Icon(Icons.Default.CloudDownload, contentDescription = null) },
                            onClick = {
                                showOverflowMenu = false
                                onNavigateToDownloader()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Oversized "Library" Title + Cyan Count Badge
            StudioDisplayHeader(
                title = "Library",
                badgeText = "${items.size + activeDownloads.size}",
                underlineWidth = 0.dp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Subtitle + Real Storage Meter Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (filterFavoritesOnly) "Pinned favorites" else "Your clips, projects & media",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                StorageMeterPill(
                    usedBytes = storageStats.usedBytes,
                    totalBytes = storageStats.totalBytes
                )
            }

            AnimatedVisibility(visible = showSearchBar || searchQuery.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    placeholder = { Text("Search by title, filename or platform...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }, modifier = Modifier.size(30.dp)) {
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

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Category Pills + Sort Pill Row matching Reference #2/#3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LibraryCategory.entries.forEach { category ->
                    val icon = when (category) {
                        LibraryCategory.ALL -> Icons.Default.GridView
                        LibraryCategory.VIDEOS -> Icons.Default.SmartDisplay
                        LibraryCategory.AUDIO -> Icons.Default.Audiotrack
                        LibraryCategory.IMAGES -> Icons.Default.Image
                        LibraryCategory.GIFS -> Icons.Default.Gif
                    }
                    StudioSelectableChip(
                        label = category.label,
                        selected = selectedCategory == category,
                        onClick = { viewModel.onCategorySelected(category) },
                        icon = icon
                    )
                }

                Box {
                    Surface(
                        shape = DesignTokens.radiusPill,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(DesignTokens.chipHeight)
                            .clip(DesignTokens.radiusPill)
                            .clickable { showSortMenu = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = sortOrder.shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        LibrarySort.entries.forEach { sort ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = sort.displayName,
                                        fontWeight = if (sort == sortOrder) FontWeight.Bold else FontWeight.Normal,
                                        color = if (sort == sortOrder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    viewModel.onSortOrderChanged(sort)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Media Feed (2-Column Staggered Grid with Active Download Ring Card or List View)
            if (gridEntries.isEmpty()) {
                WorkstationEmptyState(
                    icon = Icons.Default.VideoLibrary,
                    title = if (filterFavoritesOnly) "No favorites yet" else "Library is empty",
                    description = if (filterFavoritesOnly) {
                        "Star any saved item to pin it to your Favorites view."
                    } else {
                        "Downloaded videos, audio tracks, images, and exported studio creations appear here."
                    },
                    actionLabel = if (!filterFavoritesOnly) "Start New Download" else "Show All Media",
                    onAction = {
                        if (filterFavoritesOnly) viewModel.toggleFilterFavorites()
                        else onNewDownloadClick()
                    }
                )
            } else if (viewMode == LibraryViewMode.GRID) {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 92.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 14.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = gridEntries,
                        key = { _, entry ->
                            when (entry) {
                                is LibraryFeedEntry.Active -> "active_${entry.item.id}"
                                is LibraryFeedEntry.Completed -> "done_${entry.item.id}"
                            }
                        }
                    ) { index, entry ->
                        when (entry) {
                            is LibraryFeedEntry.Active -> {
                                ActiveDownloadRingCard(
                                    item = entry.item,
                                    liveProgress = entry.liveProgress,
                                    onOpenQueue = onNavigateToDownloader,
                                    onCancel = { viewModel.cancelActiveDownload(entry.item.id) }
                                )
                            }
                            is LibraryFeedEntry.Completed -> {
                                val isFavorite = favoriteIds.contains(entry.item.id)
                                // Alternating aspect ratios to mirror the editorial masonry look
                                val ratio = when (index % 3) {
                                    0 -> 0.86f
                                    1 -> 1.24f
                                    else -> 1.06f
                                }
                                LibraryPosterGridCard(
                                    item = entry.item,
                                    aspectRatio = ratio,
                                    isFavorite = isFavorite,
                                    onOpen = { openMediaItem(context, entry.item) },
                                    onShare = { shareMediaItem(context, entry.item) },
                                    onToggleFavorite = { viewModel.toggleFavorite(entry.item.id) },
                                    onShowDetails = { itemForDetails = entry.item },
                                    onDelete = { itemToDelete = entry.item }
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(activeDownloads, key = { "active_${it.id}" }) { activeItem ->
                        DownloadItemCard(
                            item = activeItem,
                            liveProgress = activeProgress[activeItem.id],
                            onOpenClick = onNavigateToDownloader,
                            onShareClick = { shareMediaItem(context, activeItem) },
                            onDeleteClick = { itemToDelete = activeItem },
                            onCancelClick = { viewModel.cancelActiveDownload(activeItem.id) }
                        )
                    }
                    items(items, key = { it.id }) { item ->
                        val isFavorite = favoriteIds.contains(item.id)
                        LibraryListCard(
                            item = item,
                            isFavorite = isFavorite,
                            onOpen = { openMediaItem(context, item) },
                            onShare = { shareMediaItem(context, item) },
                            onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                            onShowDetails = { itemForDetails = item },
                            onDelete = { itemToDelete = item }
                        )
                    }
                }
            }
        }

        // 5. Floating '+' Action Button matching Reference #2/#3
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .size(58.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = ElectricCyan.copy(alpha = 0.6f),
                    spotColor = RoyalBlue.copy(alpha = 0.7f)
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(ElectricCyan, RoyalBlue)))
                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                .clickable(onClick = onNewDownloadClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New Download",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            shape = DesignTokens.radiusMd,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete Media", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Remove \"${item.title}\" from Library?", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { deletePhysicalFile = !deletePhysicalFile },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = deletePhysicalFile, onCheckedChange = { deletePhysicalFile = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Also delete file from device storage", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteItem(item, deletePhysicalFile)
                        itemToDelete = null
                        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    itemForDetails?.let { item ->
        val dateFormatted = remember(item.timestamp) {
            SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
        }

        AlertDialog(
            onDismissRequest = { itemForDetails = null },
            shape = DesignTokens.radiusMd,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("File Inspector", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpecReadoutCell(label = "Title", value = item.title)
                    SpecReadoutCell(label = "File Name", value = item.fileName)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SpecReadoutCell(label = "Size", value = FormatUtils.formatFileSize(item.totalBytes))
                        SpecReadoutCell(label = "Quality", value = item.quality)
                        SpecReadoutCell(label = "Type", value = item.fileType.name)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SpecReadoutCell(label = "Added", value = dateFormatted)
                    item.localUri?.let { path ->
                        Text(
                            text = path,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { itemForDetails = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun StorageMeterPill(
    usedBytes: Long,
    totalBytes: Long
) {
    val ratio = (usedBytes.toFloat() / totalBytes.coerceAtLeast(1L).toFloat()).coerceIn(0.05f, 1f)
    val usedGb = usedBytes / (1024.0 * 1024.0 * 1024.0)
    val totalGb = totalBytes / (1024.0 * 1024.0 * 1024.0)
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(6.dp)
                    .clip(DesignTokens.radiusPill)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(6.dp)
                        .clip(DesignTokens.radiusPill)
                        .background(Brush.horizontalGradient(listOf(primary, RoyalBlue)))
                )
            }
            Spacer(modifier = Modifier.width(7.dp))
            Column {
                Text(
                    text = String.format(Locale.US, "%.1f GB", usedGb),
                    style = TabularTelemetryStyle.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = String.format(Locale.US, "of %.0f GB", totalGb),
                    style = TabularTelemetryStyle.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun ActiveDownloadRingCard(
    item: DownloadItem,
    liveProgress: DownloadProgress?,
    onOpenQueue: () -> Unit,
    onCancel: () -> Unit
) {
    val fraction = (liveProgress?.fraction ?: item.progressFraction).coerceIn(0f, 1f)
    val percent = (fraction * 100).toInt()
    val downloaded = liveProgress?.downloadedBytes ?: item.downloadedBytes
    val total = liveProgress?.totalBytes ?: item.totalBytes
    val statusLabel = when (if (liveProgress != null && !liveProgress.isComplete) DownloadStatus.DOWNLOADING else item.status) {
        DownloadStatus.PAUSED -> "Paused"
        DownloadStatus.QUEUED -> "Queued..."
        else -> "Downloading..."
    }
    val ringColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Surface(
        shape = DesignTokens.radiusLg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(DesignTokens.radiusLg)
            .clickable(onClick = onOpenQueue)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle bottom atmospheric wave matching Reference #2/#3
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
            ) {
                val w = size.width
                val h = size.height
                val wave = Path().apply {
                    moveTo(0f, h * 0.55f)
                    cubicTo(w * 0.35f, h * 0.1f, w * 0.65f, h * 0.85f, w, h * 0.35f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(wave, ringColor.copy(alpha = 0.08f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 7.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(ringColor, RoyalBlue, ringColor)),
                            startAngle = -90f,
                            sweepAngle = (360f * fraction).coerceAtLeast(10f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$percent%",
                        style = TabularTelemetryStyle.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = item.fileName.ifBlank { item.title },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (total > 0L) {
                            "${FormatUtils.formatFileSize(downloaded)} of ${FormatUtils.formatFileSize(total)}"
                        } else {
                            FormatUtils.formatFileSize(downloaded)
                        },
                        style = TabularTelemetryStyle.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clip(DesignTokens.radiusXs)
                            .clickable(onClick = onCancel)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryPosterGridCard(
    item: DownloadItem,
    aspectRatio: Float,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowDetails: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val dateShort = remember(item.timestamp) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(item.timestamp))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DesignTokens.radiusLg)
            .clickable(onClick = onOpen)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(DesignTokens.radiusLg)
                .background(MediaFrameDark)
                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusLg)
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (item.fileType) {
                            MediaType.VIDEO -> Icons.Default.Videocam
                            MediaType.AUDIO -> Icons.Default.Audiotrack
                            MediaType.IMAGE -> if (item.fileName.contains("gif")) Icons.Default.Gif else Icons.Default.Image
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Centered Frosted Play Icon (for videos/audio)
            if (item.fileType != MediaType.IMAGE) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.fileType == MediaType.AUDIO) Icons.Default.Audiotrack else Icons.Default.PlayArrow,
                        contentDescription = "Open",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Top-right favorite & menu actions
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) ElectricCyan else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Box {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Open File") },
                            onClick = { onOpen(); showMenu = false },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Share") },
                            onClick = { onShare(); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Details") },
                            onClick = { onShowDetails(); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { onDelete(); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }

            // Bottom-right duration / type badge
            Surface(
                shape = DesignTokens.radiusXs,
                color = Color.Black.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(7.dp)
            ) {
                Text(
                    text = item.quality.ifBlank { item.fileType.name },
                    style = TabularTelemetryStyle.copy(fontSize = 10.sp, color = Color.White),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = item.title.ifBlank { item.fileName },
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${item.quality.ifBlank { item.fileType.name }} • ${FormatUtils.formatFileSize(item.totalBytes)} • $dateShort",
            style = TabularTelemetryStyle.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LibraryListCard(
    item: DownloadItem,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowDetails: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onOpen),
        shape = DesignTokens.radiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.spaceSm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 64.dp, height = 48.dp)
                    .clip(DesignTokens.radiusSm)
                    .background(MediaFrameDark)
            ) {
                if (!item.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (item.fileType) {
                                MediaType.VIDEO -> Icons.Default.Videocam
                                MediaType.AUDIO -> Icons.Default.Audiotrack
                                MediaType.IMAGE -> if (item.fileName.contains("gif")) Icons.Default.Gif else Icons.Default.Image
                            },
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${FormatUtils.formatFileSize(item.totalBytes)} • ${item.quality}",
                    style = TabularTelemetryStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }

            IconButton(onClick = onShare, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
            }

            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(16.dp))
                }

                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Details") },
                        onClick = { onShowDetails(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                        onClick = { onDelete(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                    )
                }
            }
        }
    }
}

private fun openMediaItem(context: android.content.Context, item: DownloadItem) {
    val localUri = item.localUri
    if (localUri.isNullOrBlank()) {
        Toast.makeText(context, "File path not available", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        val uri = Uri.parse(localUri)
        val mime = when (item.fileType) {
            MediaType.VIDEO -> "video/*"
            MediaType.AUDIO -> "audio/*"
            MediaType.IMAGE -> if (item.fileName.contains("gif")) "image/gif" else "image/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No app available to open this file", Toast.LENGTH_SHORT).show()
    }
}

private fun shareMediaItem(context: android.content.Context, item: DownloadItem) {
    val localUri = item.localUri
    if (localUri.isNullOrBlank()) {
        Toast.makeText(context, "File path not available", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        val uri = Uri.parse(localUri)
        val mime = when (item.fileType) {
            MediaType.VIDEO -> "video/*"
            MediaType.AUDIO -> "audio/*"
            MediaType.IMAGE -> if (item.fileName.contains("gif")) "image/gif" else "image/*"
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share ${item.title}"))
    } catch (_: Exception) {
        Toast.makeText(context, "Error sharing media", Toast.LENGTH_SHORT).show()
    }
}
