package com.mediaflow.downloader

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.ElectricCyan
import com.mediaflow.downloader.theme.RoyalBlue
import com.mediaflow.downloader.ui.downloads.DownloadsScreen
import com.mediaflow.downloader.ui.home.HomeScreen
import com.mediaflow.downloader.ui.home.HomeViewModel
import com.mediaflow.downloader.ui.library.LibraryScreen
import com.mediaflow.downloader.ui.settings.SettingsScreen
import com.mediaflow.downloader.ui.tools.MediaToolsScreen

enum class AppTab(val title: String) {
    HOME("Home"),
    TOOLS("Tools"),
    STUDIO("Studio"),
    LIBRARY("Library"),
    SETTINGS("Settings")
}

private data class NavDest(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun MainNavigation(
    initialSharedUrl: String? = null,
    homeViewModel: HomeViewModel = viewModel()
) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var showDownloadManager by rememberSaveable { mutableStateOf(false) }
    var selectedToolsTab by rememberSaveable { mutableIntStateOf(-1) }
    var selectedStudioTab by rememberSaveable { mutableIntStateOf(-1) }
    var selectedToolHint by rememberSaveable { mutableStateOf<String?>(null) }

    val activeProgress by homeViewModel.activeProgress.collectAsState()
    val hasActiveDownloads = activeProgress.isNotEmpty()

    LaunchedEffect(initialSharedUrl) {
        if (!initialSharedUrl.isNullOrBlank()) {
            showDownloadManager = false
            currentTab = AppTab.HOME
            homeViewModel.onUrlChanged(initialSharedUrl)
            homeViewModel.analyzeUrl()
        }
    }

    val destinations = remember {
        listOf(
            NavDest(AppTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
            NavDest(AppTab.TOOLS, Icons.Filled.GridView, Icons.Outlined.GridView),
            NavDest(AppTab.STUDIO, Icons.Filled.Movie, Icons.Outlined.Movie),
            NavDest(AppTab.LIBRARY, Icons.Filled.Folder, Icons.Outlined.Folder),
            NavDest(AppTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(
                        thickness = DesignTokens.hairline,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        destinations.forEach { dest ->
                            val selected = !showDownloadManager && currentTab == dest.tab
                            val isStudio = dest.tab == AppTab.STUDIO

                            if (isStudio) {
                                // Signature elevated Studio center pill matching reference screens
                                val studioPillElevated = selected || (!showDownloadManager && currentTab == AppTab.HOME)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(DesignTokens.radiusMd)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                showDownloadManager = false
                                                selectedToolHint = null
                                                selectedStudioTab = -1
                                                currentTab = AppTab.STUDIO
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (studioPillElevated) {
                                        Column(
                                            modifier = Modifier
                                                .width(64.dp)
                                                .shadow(
                                                    elevation = if (selected) 14.dp else 10.dp,
                                                    shape = DesignTokens.radiusMd,
                                                    ambientColor = ElectricCyan.copy(alpha = 0.55f),
                                                    spotColor = RoyalBlue.copy(alpha = 0.65f)
                                                )
                                                .clip(DesignTokens.radiusMd)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(ElectricCyan, RoyalBlue)
                                                    )
                                                )
                                                .border(
                                                    width = if (selected) 1.2.dp else 0.8.dp,
                                                    color = Color.White.copy(alpha = if (selected) 0.45f else 0.2f),
                                                    shape = DesignTokens.radiusMd
                                                )
                                                .padding(vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = dest.selectedIcon,
                                                contentDescription = dest.tab.title,
                                                tint = Color.White,
                                                modifier = Modifier.size(21.dp)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = dest.tab.title,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier.padding(vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Box {
                                                Icon(
                                                    imageVector = dest.unselectedIcon,
                                                    contentDescription = dest.tab.title,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = 4.dp, y = (-2).dp)
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = dest.tab.title,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                val tint = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(DesignTokens.radiusSm)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                showDownloadManager = false
                                                selectedToolHint = null
                                                if (dest.tab == AppTab.TOOLS) {
                                                    selectedToolsTab = -1
                                                }
                                                currentTab = dest.tab
                                            }
                                        )
                                        .padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.title,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = dest.tab.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(if (selected) 20.dp else 0.dp)
                                            .height(2.5.dp)
                                            .clip(DesignTokens.radiusPill)
                                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val routeScreen: Any = if (showDownloadManager) "DOWNLOAD_MANAGER" else currentTab
        Crossfade(
            targetState = routeScreen,
            label = "tab_crossfade",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { target ->
            when (target) {
                "DOWNLOAD_MANAGER" -> {
                    DownloadsScreen(
                        homeViewModel = homeViewModel,
                        onBackClick = { showDownloadManager = false }
                    )
                }
                AppTab.HOME -> {
                    HomeScreen(
                        onNavigateToDownloader = { showDownloadManager = true },
                        onNavigateToTools = { targetTab ->
                            showDownloadManager = false
                            selectedToolHint = null
                            if (targetTab >= 3) {
                                selectedStudioTab = targetTab
                                currentTab = AppTab.STUDIO
                            } else {
                                selectedToolsTab = targetTab
                                currentTab = AppTab.TOOLS
                            }
                        },
                        onLaunchSpecificTool = { targetTab, toolKey ->
                            showDownloadManager = false
                            selectedToolHint = toolKey
                            if (targetTab >= 3) {
                                selectedStudioTab = targetTab
                                currentTab = AppTab.STUDIO
                            } else {
                                selectedToolsTab = targetTab
                                currentTab = AppTab.TOOLS
                            }
                        },
                        onNavigateToLibrary = {
                            showDownloadManager = false
                            currentTab = AppTab.LIBRARY
                        },
                        onNavigateToSettings = {
                            showDownloadManager = false
                            currentTab = AppTab.SETTINGS
                        },
                        viewModel = homeViewModel
                    )
                }
                AppTab.TOOLS -> {
                    MediaToolsScreen(
                        initialTab = selectedToolsTab,
                        studioOnly = false,
                        launchToolKey = selectedToolHint,
                        onLaunchKeyConsumed = { selectedToolHint = null },
                        onOpenQueue = { showDownloadManager = true },
                        hasActiveDownloads = hasActiveDownloads
                    )
                }
                AppTab.STUDIO -> {
                    MediaToolsScreen(
                        initialTab = selectedStudioTab,
                        studioOnly = true,
                        launchToolKey = selectedToolHint,
                        onLaunchKeyConsumed = { selectedToolHint = null },
                        onOpenQueue = { showDownloadManager = true },
                        onNavigateToLibrary = {
                            showDownloadManager = false
                            currentTab = AppTab.LIBRARY
                        },
                        onLaunchSpecificTool = { targetTab, toolKey ->
                            showDownloadManager = false
                            selectedToolHint = toolKey
                            if (targetTab >= 3) {
                                selectedStudioTab = targetTab
                                currentTab = AppTab.STUDIO
                            } else {
                                selectedToolsTab = targetTab
                                currentTab = AppTab.TOOLS
                            }
                        },
                        hasActiveDownloads = hasActiveDownloads
                    )
                }
                AppTab.LIBRARY -> {
                    LibraryScreen(
                        onNavigateToDownloader = { showDownloadManager = true },
                        onNewDownloadClick = {
                            showDownloadManager = false
                            currentTab = AppTab.HOME
                        }
                    )
                }
                AppTab.SETTINGS -> {
                    SettingsScreen()
                }
            }
        }
    }
}
