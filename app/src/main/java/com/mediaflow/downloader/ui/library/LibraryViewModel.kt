package com.mediaflow.downloader.ui.library

import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediaflow.downloader.MediaFlowApplication
import com.mediaflow.downloader.data.model.DownloadItem
import com.mediaflow.downloader.data.model.DownloadStatus
import com.mediaflow.downloader.data.model.MediaType
import com.mediaflow.downloader.downloader.DownloadProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryCategory(val label: String) {
    ALL("All"),
    VIDEOS("Videos"),
    AUDIO("Audio"),
    IMAGES("Images"),
    GIFS("GIFs")
}

enum class LibrarySort(val displayName: String, val shortLabel: String) {
    DATE_NEWEST("Newest First", "Recent"),
    DATE_OLDEST("Oldest First", "Oldest"),
    NAME_AZ("Name (A to Z)", "A-Z"),
    NAME_ZA("Name (Z to A)", "Z-A"),
    SIZE_LARGEST("Largest First", "Largest"),
    SIZE_SMALLEST("Smallest First", "Smallest")
}

enum class LibraryViewMode {
    GRID,
    LIST
}

data class StorageStats(
    val usedBytes: Long = 0L,
    val totalBytes: Long = 1L
)

class LibraryViewModel : ViewModel() {

    private val app = MediaFlowApplication.instance
    private val repository = app.downloadRepository
    private val downloadManager = app.downloadManager
    private val prefs = app.getSharedPreferences("mediaflow_library_prefs", Context.MODE_PRIVATE)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(LibraryCategory.ALL)
    val selectedCategory: StateFlow<LibraryCategory> = _selectedCategory.asStateFlow()

    private val _sortOrder = MutableStateFlow(LibrarySort.DATE_NEWEST)
    val sortOrder: StateFlow<LibrarySort> = _sortOrder.asStateFlow()

    private val _viewMode = MutableStateFlow(
        if (prefs.getString("view_mode", "GRID") == "LIST") LibraryViewMode.LIST else LibraryViewMode.GRID
    )
    val viewMode: StateFlow<LibraryViewMode> = _viewMode.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Long>>(
        prefs.getStringSet("favorite_ids", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
    )
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds.asStateFlow()

    private val _filterFavoritesOnly = MutableStateFlow(false)
    val filterFavoritesOnly: StateFlow<Boolean> = _filterFavoritesOnly.asStateFlow()

    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    val activeProgress: StateFlow<Map<Long, DownloadProgress>> = downloadManager.activeProgress

    val activeDownloads: StateFlow<List<DownloadItem>> = combine(
        repository.downloadsFlow,
        downloadManager.activeProgress
    ) { allItems, progressMap ->
        allItems.filter { item ->
            item.status == DownloadStatus.DOWNLOADING ||
                item.status == DownloadStatus.QUEUED ||
                item.status == DownloadStatus.PAUSED ||
                progressMap.containsKey(item.id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val favoriteFilterFlow = combine(_filterFavoritesOnly, _favoriteIds) { favOnly, favSet ->
        Pair(favOnly, favSet)
    }

    val filteredLibrary: StateFlow<List<DownloadItem>> = combine(
        repository.downloadsFlow,
        _searchQuery,
        _selectedCategory,
        _sortOrder,
        favoriteFilterFlow
    ) { allItems, query, category, sort, (favOnly, favSet) ->
        val filtered = allItems.filter { item ->
            val isCompleted = item.status == DownloadStatus.COMPLETED

            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.fileName.contains(query, ignoreCase = true) ||
                item.platform.displayName.contains(query, ignoreCase = true)

            val matchesCategory = when (category) {
                LibraryCategory.ALL -> true
                LibraryCategory.VIDEOS -> item.fileType == MediaType.VIDEO && !item.fileName.endsWith(".gif", ignoreCase = true)
                LibraryCategory.IMAGES -> item.fileType == MediaType.IMAGE && !item.fileName.endsWith(".gif", ignoreCase = true)
                LibraryCategory.AUDIO -> item.fileType == MediaType.AUDIO
                LibraryCategory.GIFS -> item.fileName.endsWith(".gif", ignoreCase = true) || item.fileName.contains("gif", ignoreCase = true)
            }

            val matchesFav = !favOnly || favSet.contains(item.id)

            isCompleted && matchesQuery && matchesCategory && matchesFav
        }

        when (sort) {
            LibrarySort.DATE_NEWEST -> filtered.sortedByDescending { it.timestamp }
            LibrarySort.DATE_OLDEST -> filtered.sortedBy { it.timestamp }
            LibrarySort.NAME_AZ -> filtered.sortedBy { it.title.lowercase() }
            LibrarySort.NAME_ZA -> filtered.sortedByDescending { it.title.lowercase() }
            LibrarySort.SIZE_LARGEST -> filtered.sortedByDescending { it.totalBytes }
            LibrarySort.SIZE_SMALLEST -> filtered.sortedBy { it.totalBytes }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSavedBytes: StateFlow<Long> = repository.downloadsFlow
        .map { list -> list.filter { it.status == DownloadStatus.COMPLETED }.sumOf { it.totalBytes.coerceAtLeast(0L) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    init {
        viewModelScope.launch {
            repository.refreshDownloads()
        }
        refreshStorageStats()
    }

    fun refreshStorageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val stat = StatFs(Environment.getDataDirectory().path)
                val total = stat.totalBytes.coerceAtLeast(1L)
                val available = stat.availableBytes.coerceIn(0L, total)
                _storageStats.value = StorageStats(
                    usedBytes = total - available,
                    totalBytes = total
                )
            }
        }
    }

    fun cancelActiveDownload(downloadId: Long) {
        downloadManager.cancelDownload(downloadId)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: LibraryCategory) {
        _selectedCategory.value = category
    }

    fun onSortOrderChanged(sort: LibrarySort) {
        _sortOrder.value = sort
    }

    fun toggleViewMode() {
        val newMode = if (_viewMode.value == LibraryViewMode.GRID) LibraryViewMode.LIST else LibraryViewMode.GRID
        _viewMode.value = newMode
        prefs.edit().putString("view_mode", newMode.name).apply()
    }

    fun toggleFilterFavorites() {
        _filterFavoritesOnly.value = !_filterFavoritesOnly.value
    }

    fun toggleFavorite(itemId: Long) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(itemId)) {
            current.remove(itemId)
        } else {
            current.add(itemId)
        }
        _favoriteIds.value = current
        prefs.edit().putStringSet("favorite_ids", current.map { it.toString() }.toSet()).apply()
    }

    fun deleteItem(item: DownloadItem, deleteFile: Boolean = true) {
        viewModelScope.launch {
            repository.deleteDownload(item, deleteFile)
        }
    }
}
