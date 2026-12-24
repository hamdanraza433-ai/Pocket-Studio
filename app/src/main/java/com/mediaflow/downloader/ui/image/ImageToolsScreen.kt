package com.mediaflow.downloader.ui.image

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.foundation.layout.Box
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.BrandingWatermark
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.MonoCodeStyle
import com.mediaflow.downloader.theme.TabularTelemetryStyle
import com.mediaflow.downloader.ui.components.CheckerboardBackdrop
import com.mediaflow.downloader.ui.components.SpecReadoutCell
import com.mediaflow.downloader.ui.components.StudioSelectableChip
import com.mediaflow.downloader.ui.components.StudioSwitchRow
import com.mediaflow.downloader.ui.components.StudioTabItem
import com.mediaflow.downloader.ui.components.StudioTabStrip
import com.mediaflow.downloader.ui.components.WorkstationEmptyState
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.util.MediaStoreUtils
import com.mediaflow.downloader.util.image.*

@Composable
fun ImageToolsScreen(
    modifier: Modifier = Modifier,
    launchToolKey: String? = null,
    onLaunchKeyConsumed: () -> Unit = {},
    viewModel: ImageToolsViewModel = viewModel()
) {
    val activeTool by viewModel.activeTool.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    fun showMessage(message: String) { snackbarScope.launch { snackbarHostState.showSnackbar(message) } }

    LaunchedEffect(launchToolKey) {
        if (!launchToolKey.isNullOrBlank()) {
            val matched = ImageToolType.entries.firstOrNull { it.name == launchToolKey }
            if (matched != null) {
                viewModel.selectTool(matched)
                onLaunchKeyConsumed()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (activeTool == null) {
            ToolDirectoryView(
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize(),
                onShowMessage = ::showMessage
            )
        } else {
            ToolWorkspaceView(
                tool = activeTool!!,
                viewModel = viewModel,
                onBack = { viewModel.selectTool(null) },
                modifier = Modifier.fillMaxSize(),
                onShowMessage = ::showMessage
            )
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}

@Composable
private fun ToolDirectoryView(
    viewModel: ImageToolsViewModel,
    modifier: Modifier = Modifier,
    onShowMessage: (String) -> Unit = {}
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val recentImages by viewModel.recentDownloadedImages.collectAsState()

    val filteredTools = remember(searchQuery, selectedCategory) {
        ImageToolType.entries.filter { tool ->
            val matchesCategory = selectedCategory == ImageToolCategory.ALL || tool.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                tool.title.contains(searchQuery, ignoreCase = true) ||
                tool.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    val singlePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onImageSelected(it) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF), Color(0xFF651FFF))))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Image Studio", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = Color.White))
                    Text("Crop, resize, enhance & transform", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.9f)))
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search image tools...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(15.dp))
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

                OutlinedButton(
                    onClick = { singlePicker.launch("image/*") },
                    shape = DesignTokens.radiusMd,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Add photo", modifier = Modifier.size(18.dp))
                }
            }
        }

        item {
            StudioTabStrip(
                items = ImageToolCategory.entries.mapIndexed { idx, cat -> StudioTabItem(idx, cat.title) },
                selectedId = ImageToolCategory.entries.indexOf(selectedCategory),
                onSelect = { idx -> viewModel.onCategorySelected(ImageToolCategory.entries[idx]) }
            )
        }

        if (recentImages.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Column {
                    Text(
                        text = "RECENT DOWNLOADED IMAGES",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentImages) { item ->
                            val localUri = item.localUri?.let { Uri.parse(it) }
                            Box(
                                modifier = Modifier
                                    .size(width = 88.dp, height = 64.dp)
                                    .clip(DesignTokens.radiusSm)
                                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        localUri?.let {
                                            viewModel.onImageSelected(it)
                                            onShowMessage("Loaded: ${item.fileName}")
                                        }
                                    }
                            ) {
                                AsyncImage(
                                    model = item.localUri ?: item.thumbnailUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "${filteredTools.size} IMAGE UTILITIES",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }

        val rows = filteredTools.chunked(2)
        items(rows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { tool ->
                    ImageToolGridCell(
                        tool = tool,
                        onClick = { viewModel.selectTool(tool) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ImageToolGridCell(
    tool: ImageToolType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(DesignTokens.radiusMd)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(toolCardGradients[tool.ordinal % toolCardGradients.size])),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getToolIcon(tool.iconName),
                        contentDescription = tool.title,
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
                if (tool.badge != null) {
                    Surface(shape = DesignTokens.radiusXs, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = tool.badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tool.title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToolWorkspaceView(
    tool: ImageToolType,
    viewModel: ImageToolsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onShowMessage: (String) -> Unit = {}
) {
    val scrollState = rememberScrollState()

    val selectedUri by viewModel.selectedImageUri.collectAsState()
    val selectedBitmap by viewModel.selectedImageBitmap.collectAsState()
    val secondaryUri by viewModel.secondaryImageUri.collectAsState()
    val multiUris by viewModel.multiImageUris.collectAsState()
    val executionState by viewModel.executionState.collectAsState()

    val singleImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onImageSelected(it) }
    }
    val secondaryImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onSecondaryImageSelected(it) }
    }
    val multiImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) viewModel.onMultiImagesSelected(uris)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tool.category.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.tertiary)
                )
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        if (tool == ImageToolType.BATCH_STUDIO || tool == ImageToolType.IMAGE_TO_PDF || tool == ImageToolType.DUPLICATE_DETECTOR) {
            MultiImageSelectionCard(
                multiUris = multiUris,
                onPickMultiple = { multiImagePicker.launch("image/*") }
            )
        } else {
            SingleImageSelectionCard(
                tool = tool,
                selectedUri = selectedUri,
                selectedBitmap = selectedBitmap,
                onPickImage = { singleImagePicker.launch("image/*") }
            )
        }

        if (tool == ImageToolType.BG_IMAGE_REPLACE || tool == ImageToolType.IMAGE_COMPARISON) {
            Spacer(modifier = Modifier.height(10.dp))
            WorkstationPanel(contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SpecReadoutCell(
                        label = if (tool == ImageToolType.IMAGE_COMPARISON) "Second Image (After)" else "Replacement Background",
                        value = secondaryUri?.lastPathSegment ?: "Not selected",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = { secondaryImagePicker.launch("image/*") }, shape = DesignTokens.radiusSm) {
                        Text(if (tool == ImageToolType.IMAGE_COMPARISON) "Pick 2nd" else "Pick BG")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ToolParametersSection(tool = tool, viewModel = viewModel)

        Spacer(modifier = Modifier.height(DesignTokens.spaceMd))

        if (tool != ImageToolType.IMAGE_COMPARISON) {
            val canExecute = when (tool) {
                ImageToolType.BATCH_STUDIO -> multiUris.isNotEmpty()
                ImageToolType.IMAGE_TO_PDF -> multiUris.isNotEmpty() || selectedUri != null
                ImageToolType.DUPLICATE_DETECTOR -> multiUris.size >= 2
                ImageToolType.BASE64 -> selectedUri != null || viewModel.base64Input.collectAsState().value.isNotBlank()
                else -> selectedUri != null
            }

            Button(
                onClick = { viewModel.executeCurrentTool() },
                enabled = canExecute && executionState !is ToolExecutionState.Processing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.controlHeight),
                shape = DesignTokens.radiusSm
            ) {
                if (executionState is ToolExecutionState.Processing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text((executionState as ToolExecutionState.Processing).progressMessage)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (tool) {
                            ImageToolType.EXIF_VIEWER -> "Inspect Metadata"
                            ImageToolType.COLOR_PICKER -> "Extract Color Palette"
                            ImageToolType.DUPLICATE_DETECTOR -> "Scan Duplicates"
                            ImageToolType.BATCH_STUDIO -> "Run Batch Pipeline"
                            else -> "Apply & Export"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ExecutionResultSection(
            state = executionState,
            viewModel = viewModel,
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun SingleImageSelectionCard(
    tool: ImageToolType,
    selectedUri: Uri?,
    selectedBitmap: Bitmap?,
    onPickImage: () -> Unit
) {
    val showCheckerboard = tool == ImageToolType.AI_REMOVE_BG ||
        tool == ImageToolType.COLOR_KEY_TRANSPARENT ||
        tool == ImageToolType.BG_COLOR_CHANGE ||
        tool == ImageToolType.BG_IMAGE_REPLACE

    if (selectedUri != null) {
        WorkstationPanel(contentPadding = 12.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(DesignTokens.radiusSm)
                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (showCheckerboard) {
                    CheckerboardBackdrop(modifier = Modifier.fillMaxSize())
                }
                AsyncImage(
                    model = selectedUri,
                    contentDescription = "Selected Image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SpecReadoutCell(label = "File", value = selectedUri.lastPathSegment ?: "Image", modifier = Modifier.weight(1f))
                    if (selectedBitmap != null) {
                        SpecReadoutCell(label = "Resolution", value = "${selectedBitmap.width}×${selectedBitmap.height}", accent = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onPickImage,
                    shape = DesignTokens.radiusSm,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Change", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    } else {
        WorkstationEmptyState(
            icon = Icons.Default.AddPhotoAlternate,
            title = "No image loaded",
            description = "Pick a JPG, PNG, WEBP, BMP, SVG, or HEIC image to launch ${tool.title}.",
            actionLabel = "Select Photo from Gallery",
            onAction = onPickImage
        )
    }
}

@Composable
private fun MultiImageSelectionCard(
    multiUris: List<Uri>,
    onPickMultiple: () -> Unit
) {
    WorkstationPanel(contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpecReadoutCell(
                label = "Image Queue",
                value = if (multiUris.isEmpty()) "0 selected" else "${multiUris.size} images loaded",
                accent = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = onPickMultiple,
                shape = DesignTokens.radiusSm,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(if (multiUris.isEmpty()) "Select Images" else "Add More", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (multiUris.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(multiUris) { uri ->
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(DesignTokens.radiusSm)
                            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolParametersSection(
    tool: ImageToolType,
    viewModel: ImageToolsViewModel
) {
    val selectedBmp by viewModel.selectedImageBitmap.collectAsState()
    val targetFormat by viewModel.targetFormat.collectAsState()
    val compressFormat by viewModel.compressFormat.collectAsState()
    val qualityPercent by viewModel.qualityPercent.collectAsState()
    val resizeMode by viewModel.resizeMode.collectAsState()
    val resizeW by viewModel.resizeWidth.collectAsState()
    val resizeH by viewModel.resizeHeight.collectAsState()
    val resizePct by viewModel.resizePercent.collectAsState()
    val targetKb by viewModel.targetSizeKb.collectAsState()
    val maintainAspect by viewModel.maintainAspect.collectAsState()
    val cropPreset by viewModel.cropPreset.collectAsState()
    val blurSharpenMode by viewModel.blurSharpenMode.collectAsState()
    val blurRadius by viewModel.blurRadius.collectAsState()
    val sharpenIntensity by viewModel.sharpenIntensity.collectAsState()
    val rotateAngle by viewModel.rotateAngle.collectAsState()
    val flipH by viewModel.flipHorizontal.collectAsState()
    val flipV by viewModel.flipVertical.collectAsState()
    val watermarkText by viewModel.watermarkText.collectAsState()
    val watermarkPos by viewModel.watermarkPosition.collectAsState()
    val watermarkPill by viewModel.watermarkPill.collectAsState()
    val watermarkAlpha by viewModel.watermarkAlpha.collectAsState()
    val borderWidth by viewModel.borderWidth.collectAsState()
    val borderColor by viewModel.borderColor.collectAsState()
    val cornerRadius by viewModel.cornerRadius.collectAsState()
    val brightness by viewModel.brightnessValue.collectAsState()
    val contrast by viewModel.contrastValue.collectAsState()
    val applyGrayscale by viewModel.applyGrayscale.collectAsState()
    val chromaTolerance by viewModel.chromaTolerance.collectAsState()
    val chromaColor by viewModel.chromaColor.collectAsState()
    val newBgColor by viewModel.newBgColor.collectAsState()
    val upscaleFactor by viewModel.upscaleFactor.collectAsState()
    val base64Input by viewModel.base64Input.collectAsState()
    val batchOp by viewModel.batchOperation.collectAsState()

    val colorSwatches = remember {
        listOf(
            android.graphics.Color.WHITE to "White",
            android.graphics.Color.BLACK to "Black",
            android.graphics.Color.GREEN to "Green",
            android.graphics.Color.BLUE to "Blue",
            android.graphics.Color.RED to "Red",
            android.graphics.Color.YELLOW to "Yellow",
            android.graphics.Color.GRAY to "Gray"
        )
    }

    WorkstationPanel(contentPadding = 12.dp) {
        when (tool) {
            ImageToolType.CONVERT_FORMAT -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SpecReadoutCell(label = "Source", value = selectedBmp?.let { "${it.width}×${it.height}" } ?: "Not loaded")
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    SpecReadoutCell(label = "Output Container", value = targetFormat.displayName, accent = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(SupportedImageFormat.JPG, SupportedImageFormat.PNG, SupportedImageFormat.WEBP, SupportedImageFormat.BMP, SupportedImageFormat.PDF)) { fmt ->
                        StudioSelectableChip(label = fmt.displayName, selected = targetFormat == fmt, onClick = { viewModel.targetFormat.value = fmt })
                    }
                }
                if (targetFormat == SupportedImageFormat.JPG || targetFormat == SupportedImageFormat.WEBP) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SpecReadoutCell(label = "Encoder Quality", value = "$qualityPercent%", accent = MaterialTheme.colorScheme.primary)
                    Slider(value = qualityPercent.toFloat(), onValueChange = { viewModel.qualityPercent.value = it.toInt() }, valueRange = 10f..100f)
                }
            }

            ImageToolType.COMPRESS -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SpecReadoutCell(label = "Codec", value = compressFormat.displayName)
                    SpecReadoutCell(label = "Quality", value = "$qualityPercent%", accent = MaterialTheme.colorScheme.primary)
                    SpecReadoutCell(label = "Tier", value = when {
                        qualityPercent <= 45 -> "Compact"
                        qualityPercent <= 75 -> "Balanced"
                        else -> "Archive"
                    }, accent = MaterialTheme.colorScheme.secondary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(SupportedImageFormat.JPG, SupportedImageFormat.WEBP).forEach { fmt ->
                        StudioSelectableChip(label = fmt.displayName, selected = compressFormat == fmt, onClick = { viewModel.compressFormat.value = fmt })
                    }
                }
                Slider(value = qualityPercent.toFloat(), onValueChange = { viewModel.qualityPercent.value = it.toInt() }, valueRange = 10f..100f)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudioSelectableChip(label = "Small 40%", selected = qualityPercent == 40, onClick = { viewModel.qualityPercent.value = 40 })
                    StudioSelectableChip(label = "Balanced 70%", selected = qualityPercent == 70, onClick = { viewModel.qualityPercent.value = 70 })
                    StudioSelectableChip(label = "High 90%", selected = qualityPercent == 90, onClick = { viewModel.qualityPercent.value = 90 })
                }
            }

            ImageToolType.RESIZE -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SpecReadoutCell(label = "Source", value = selectedBmp?.let { "${it.width}×${it.height}" } ?: "—")
                    SpecReadoutCell(
                        label = "Target Spec",
                        value = when (resizeMode) {
                            1 -> "${resizePct}% Scale"
                            2 -> "≤ $targetKb KB"
                            else -> "${resizeW}×${resizeH} px"
                        },
                        accent = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Dimensions", 1 to "Percentage", 2 to "Target KB").forEach { (m, label) ->
                        StudioSelectableChip(label = label, selected = resizeMode == m, onClick = { viewModel.resizeMode.value = m })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                when (resizeMode) {
                    1 -> {
                        SpecReadoutCell(label = "Scale", value = "$resizePct%")
                        Slider(value = resizePct.toFloat(), onValueChange = { viewModel.resizePercent.value = it.toInt() }, valueRange = 10f..200f)
                    }
                    2 -> {
                        SpecReadoutCell(label = "Target Ceiling", value = "$targetKb KB")
                        Slider(value = targetKb.toFloat().coerceIn(20f, 2000f), onValueChange = { viewModel.targetSizeKb.value = it.toInt() }, valueRange = 20f..2000f)
                    }
                    else -> {
                        var widthText by remember(resizeW) { mutableStateOf(resizeW.toString()) }
                        var heightText by remember(resizeH) { mutableStateOf(resizeH.toString()) }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = widthText,
                                onValueChange = { input ->
                                    widthText = input.filter { it.isDigit() }
                                    val w = widthText.toIntOrNull()
                                    if (w != null && w > 0) {
                                        viewModel.resizeWidth.value = w
                                        if (maintainAspect && selectedBmp != null) {
                                            val ratio = selectedBmp!!.width.toFloat() / selectedBmp!!.height.coerceAtLeast(1).toFloat()
                                            val newH = (w / ratio).toInt().coerceAtLeast(1)
                                            viewModel.resizeHeight.value = newH
                                            heightText = newH.toString()
                                        }
                                    }
                                },
                                label = { Text("Width (px)") },
                                shape = DesignTokens.radiusSm,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { input ->
                                    heightText = input.filter { it.isDigit() }
                                    val h = heightText.toIntOrNull()
                                    if (h != null && h > 0) {
                                        viewModel.resizeHeight.value = h
                                        if (maintainAspect && selectedBmp != null) {
                                            val ratio = selectedBmp!!.width.toFloat() / selectedBmp!!.height.coerceAtLeast(1).toFloat()
                                            val newW = (h * ratio).toInt().coerceAtLeast(1)
                                            viewModel.resizeWidth.value = newW
                                            widthText = newW.toString()
                                        }
                                    }
                                },
                                label = { Text("Height (px)") },
                                shape = DesignTokens.radiusSm,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = maintainAspect, onCheckedChange = { viewModel.maintainAspect.value = it })
                            Text("Lock Aspect Ratio", style = MaterialTheme.typography.bodySmall)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ResizePreset.entries.filter { it != ResizePreset.CUSTOM }) { preset ->
                                StudioSelectableChip(
                                    label = preset.label,
                                    selected = resizeW == preset.width && resizeH == preset.height,
                                    onClick = {
                                        viewModel.resizeWidth.value = preset.width
                                        viewModel.resizeHeight.value = preset.height
                                    }
                                )
                            }
                        }
                    }
                }
            }

            ImageToolType.CROP -> {
                Text("CROP FRAME PROPORTION", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .clip(DesignTokens.radiusSm)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    val ratio = if (cropPreset.aspectX > 0 && cropPreset.aspectY > 0) {
                        cropPreset.aspectX.toFloat() / cropPreset.aspectY.toFloat()
                    } else 1.2f
                    Box(
                        modifier = Modifier
                            .height(68.dp)
                            .aspectRatio(ratio)
                            .border(2.dp, MaterialTheme.colorScheme.primary, DesignTokens.radiusXs)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cropPreset.label, style = TabularTelemetryStyle.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.primary))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ImageCropPreset.entries) { cp ->
                        StudioSelectableChip(label = cp.label, selected = cropPreset == cp, onClick = { viewModel.cropPreset.value = cp })
                    }
                }
            }

            ImageToolType.AI_REMOVE_BG -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "On-device ML Kit segmentation extracts subjects cleanly onto a transparent PNG canvas without uploading images.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            ImageToolType.COLOR_KEY_TRANSPARENT -> {
                SpecReadoutCell(label = "Key Color Tolerance", value = "${(chromaTolerance * 100).toInt()}%", accent = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(colorSwatches) { (colorVal, label) ->
                        SwatchChip(colorInt = colorVal, label = label, selected = chromaColor == colorVal) {
                            viewModel.chromaColor.value = colorVal
                        }
                    }
                }
                Slider(value = chromaTolerance, onValueChange = { viewModel.chromaTolerance.value = it }, valueRange = 0.05f..0.45f)
            }

            ImageToolType.BG_COLOR_CHANGE -> {
                Text("SOLID BACKGROUND FILL", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(colorSwatches) { (colorVal, label) ->
                        SwatchChip(colorInt = colorVal, label = label, selected = newBgColor == colorVal) {
                            viewModel.newBgColor.value = colorVal
                        }
                    }
                }
            }

            ImageToolType.ROTATE_FLIP -> {
                SpecReadoutCell(label = "Orientation", value = "${rotateAngle.toInt()}° • H:${if (flipH) "ON" else "OFF"} • V:${if (flipV) "ON" else "OFF"}", accent = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0f to "0°", 90f to "90°", 180f to "180°", 270f to "270°").forEach { (deg, lbl) ->
                        StudioSelectableChip(label = lbl, selected = rotateAngle == deg, onClick = { viewModel.rotateAngle.value = deg })
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                StudioSwitchRow(title = "Flip Horizontally", checked = flipH, onCheckedChange = { viewModel.flipHorizontal.value = it })
                StudioSwitchRow(title = "Flip Vertically", checked = flipV, onCheckedChange = { viewModel.flipVertical.value = it })
            }

            ImageToolType.BLUR_SHARPEN -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSelectableChip(label = "Gaussian Blur", selected = blurSharpenMode == 0, onClick = { viewModel.blurSharpenMode.value = 0 })
                    StudioSelectableChip(label = "Edge Sharpen", selected = blurSharpenMode == 1, onClick = { viewModel.blurSharpenMode.value = 1 })
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (blurSharpenMode == 0) {
                    SpecReadoutCell(label = "Blur Radius", value = "$blurRadius px", accent = MaterialTheme.colorScheme.primary)
                    Slider(value = blurRadius.toFloat(), onValueChange = { viewModel.blurRadius.value = it.toInt() }, valueRange = 1f..40f)
                } else {
                    SpecReadoutCell(label = "Sharpen Intensity", value = "${"%.1f".format(sharpenIntensity)}x", accent = MaterialTheme.colorScheme.primary)
                    Slider(value = sharpenIntensity, onValueChange = { viewModel.sharpenIntensity.value = it }, valueRange = 0.2f..2.5f)
                }
            }

            ImageToolType.WATERMARK_TEXT -> {
                OutlinedTextField(
                    value = watermarkText,
                    onValueChange = { viewModel.watermarkText.value = it },
                    label = { Text("Watermark Label") },
                    shape = DesignTokens.radiusSm,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(WatermarkPosition.entries) { pos ->
                        StudioSelectableChip(label = pos.name.replace("_", " "), selected = watermarkPos == pos, onClick = { viewModel.watermarkPosition.value = pos })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SpecReadoutCell(label = "Opacity", value = "${(watermarkAlpha * 100).toInt()}%")
                Slider(value = watermarkAlpha, onValueChange = { viewModel.watermarkAlpha.value = it }, valueRange = 0.2f..1.0f)
                StudioSwitchRow(title = "Background Pill Badge", checked = watermarkPill, onCheckedChange = { viewModel.watermarkPill.value = it })
            }

            ImageToolType.BORDER_CORNERS -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SpecReadoutCell(label = "Border Width", value = "$borderWidth px", accent = MaterialTheme.colorScheme.primary)
                    SpecReadoutCell(label = "Corner Radius", value = "${cornerRadius.toInt()} px")
                }
                Slider(value = borderWidth.toFloat(), onValueChange = { viewModel.borderWidth.value = it.toInt() }, valueRange = 0f..60f)
                Slider(value = cornerRadius, onValueChange = { viewModel.cornerRadius.value = it }, valueRange = 0f..120f)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(colorSwatches) { (colorVal, label) ->
                        SwatchChip(colorInt = colorVal, label = label, selected = borderColor == colorVal) {
                            viewModel.borderColor.value = colorVal
                        }
                    }
                }
            }

            ImageToolType.ADJUST_COLORS -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SpecReadoutCell(label = "Brightness", value = "${brightness.toInt()}", accent = MaterialTheme.colorScheme.primary)
                    SpecReadoutCell(label = "Contrast", value = "${contrast.toInt()}", accent = MaterialTheme.colorScheme.secondary)
                }
                Slider(value = brightness, onValueChange = { viewModel.brightnessValue.value = it }, valueRange = -80f..80f)
                Slider(value = contrast, onValueChange = { viewModel.contrastValue.value = it }, valueRange = -80f..80f)
                StudioSwitchRow(title = "Convert to Monochrome (B&W)", checked = applyGrayscale, onCheckedChange = { viewModel.applyGrayscale.value = it })
            }

            ImageToolType.UPSCALER -> {
                SpecReadoutCell(
                    label = "Output Scale",
                    value = selectedBmp?.let { "${it.width * upscaleFactor}×${it.height * upscaleFactor} px (${upscaleFactor}x)" } ?: "${upscaleFactor}x Super-Resolution",
                    accent = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSelectableChip(label = "2x", selected = upscaleFactor == 2, onClick = { viewModel.upscaleFactor.value = 2 })
                    StudioSelectableChip(label = "4x", selected = upscaleFactor == 4, onClick = { viewModel.upscaleFactor.value = 4 })
                }
            }

            ImageToolType.BASE64 -> {
                OutlinedTextField(
                    value = base64Input,
                    onValueChange = { viewModel.base64Input.value = it },
                    label = { Text("Paste Base64 String to Decode (or leave blank to Encode)") },
                    placeholder = { Text("data:image/png;base64,iVBORw0KGgo...") },
                    textStyle = MonoCodeStyle,
                    shape = DesignTokens.radiusSm,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            }

            ImageToolType.IMAGE_COMPARISON -> {
                val primaryUri by viewModel.selectedImageUri.collectAsState()
                val secUri by viewModel.secondaryImageUri.collectAsState()
                var splitRatio by remember { mutableFloatStateOf(0.5f) }
                if (primaryUri != null && secUri != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SpecReadoutCell(label = "Before", value = "${(splitRatio * 100).toInt()}%")
                        SpecReadoutCell(label = "After", value = "${((1f - splitRatio) * 100).toInt()}%", accent = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(DesignTokens.radiusSm)
                            .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(modifier = Modifier.weight(splitRatio.coerceIn(0.05f, 0.95f)).fillMaxHeight()) {
                            AsyncImage(model = primaryUri, contentDescription = "Before", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
                        Box(modifier = Modifier.weight((1f - splitRatio).coerceIn(0.05f, 0.95f)).fillMaxHeight()) {
                            AsyncImage(model = secUri, contentDescription = "After", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                    }
                    Slider(value = splitRatio, onValueChange = { splitRatio = it }, valueRange = 0.05f..0.95f)
                } else {
                    Text("Pick both a source image and a second image above to compare before/after.", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                }
            }

            ImageToolType.BATCH_STUDIO -> {
                Text("BATCH OPERATION", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BatchOperationType.entries) { op ->
                        StudioSelectableChip(label = op.title, selected = batchOp == op, onClick = { viewModel.batchOperation.value = op })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                when (batchOp) {
                    BatchOperationType.CONVERT -> LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(SupportedImageFormat.JPG, SupportedImageFormat.PNG, SupportedImageFormat.WEBP, SupportedImageFormat.BMP)) { fmt ->
                            StudioSelectableChip(label = fmt.displayName, selected = targetFormat == fmt, onClick = { viewModel.targetFormat.value = fmt })
                        }
                    }
                    BatchOperationType.COMPRESS -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(SupportedImageFormat.JPG, SupportedImageFormat.WEBP).forEach { fmt ->
                                StudioSelectableChip(label = fmt.displayName, selected = compressFormat == fmt, onClick = { viewModel.compressFormat.value = fmt })
                            }
                        }
                        SpecReadoutCell(label = "Quality", value = "$qualityPercent%")
                        Slider(value = qualityPercent.toFloat(), onValueChange = { viewModel.qualityPercent.value = it.toInt() }, valueRange = 10f..100f)
                    }
                    BatchOperationType.RESIZE -> {
                        SpecReadoutCell(label = "Scale", value = "$resizePct%")
                        Slider(value = resizePct.toFloat(), onValueChange = { viewModel.resizePercent.value = it.toInt() }, valueRange = 10f..200f)
                    }
                    else -> {}
                }
            }

            else -> {
                Text("Select media above and run ${tool.title}.", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
    }
}

@Composable
private fun SwatchChip(
    colorInt: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = DesignTokens.radiusSm,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            DesignTokens.hairline,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .clip(DesignTokens.radiusSm)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(colorInt))
                    .border(DesignTokens.hairline, MaterialTheme.colorScheme.outline, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ExecutionResultSection(
    state: ToolExecutionState,
    viewModel: ImageToolsViewModel,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val metadata by viewModel.metadataInfo.collectAsState()
    val dominantColors by viewModel.dominantColors.collectAsState()
    val duplicates by viewModel.duplicateMatches.collectAsState()
    val hasScannedDuplicates by viewModel.hasScannedDuplicates.collectAsState()
    val generatedBase64 by viewModel.generatedBase64.collectAsState()
    val batchState by viewModel.batchState.collectAsState()

    if (state is ToolExecutionState.Success) {
        val resolvedMime = context.contentResolver.getType(state.outputUri)
            ?: MediaStoreUtils.getMimeTypeForFileName(MediaStoreUtils.getFileNameFromUri(context, state.outputUri))
        val isPdfOutput = resolvedMime == "application/pdf" || state.outputUri.toString().endsWith(".pdf", ignoreCase = true)

        WorkstationPanel(borderColor = MaterialTheme.colorScheme.primary, contentPadding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export Complete", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(state.details, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(10.dp))

            if (isPdfOutput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DesignTokens.radiusSm)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = MediaStoreUtils.getFileNameFromUri(context, state.outputUri),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(DesignTokens.radiusSm)
                        .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusSm)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = state.outputUri,
                        contentDescription = "Processed Image",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { MediaStoreUtils.openMediaFile(context, state.outputUri.toString(), resolvedMime) },
                    shape = DesignTokens.radiusSm,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Open")
                }

                Button(
                    onClick = { MediaStoreUtils.shareMediaFile(context, state.outputUri.toString(), resolvedMime, "Pocket Studio Output") },
                    shape = DesignTokens.radiusSm,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Share")
                }
            }
        }
    }

    if (state is ToolExecutionState.Error) {
        WorkstationErrorBanner(title = "Image Processing Error", message = state.message)
    }

    if (metadata != null) {
        Spacer(modifier = Modifier.height(10.dp))
        WorkstationPanel(contentPadding = 12.dp) {
            Text("EXIF & TECHNICAL INSPECTOR", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary))
            Spacer(modifier = Modifier.height(8.dp))
            MetaRow("File Name", metadata!!.fileName)
            MetaRow("File Size", metadata!!.fileSizeFormatted)
            MetaRow("Dimensions", "${metadata!!.width} × ${metadata!!.height} px")
            MetaRow("Format / MIME", "${metadata!!.format} (${metadata!!.mimeType})")
            metadata!!.cameraMake?.let { MetaRow("Camera Make", it) }
            metadata!!.cameraModel?.let { MetaRow("Camera Model", it) }
            metadata!!.iso?.let { MetaRow("ISO Speed", it) }
            metadata!!.exposureTime?.let { MetaRow("Exposure", it) }
            metadata!!.fNumber?.let { MetaRow("Aperture", "f/$it") }
            metadata!!.dateTime?.let { MetaRow("Captured", it) }
            if (metadata!!.latitude != null && metadata!!.longitude != null) {
                MetaRow("GPS", "${metadata!!.latitude}, ${metadata!!.longitude}")
            }
        }
    }

    if (dominantColors.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        WorkstationPanel(contentPadding = 12.dp) {
            Text("DOMINANT PALETTE", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary))
            Spacer(modifier = Modifier.height(8.dp))
            dominantColors.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(DesignTokens.radiusXs)
                                .background(Color(item.colorInt))
                                .border(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant, DesignTokens.radiusXs)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(item.hexCode, style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${String.format("%.1f", item.percentage)}%", style = TabularTelemetryStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Hex Color", item.hexCode))
                            onShowMessage("Copied ${item.hexCode}")
                        }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }

    if (!generatedBase64.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        WorkstationPanel(contentPadding = 12.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("BASE64 DATA URI", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary))
                TextButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Base64", generatedBase64!!))
                    onShowMessage("Copied Base64 URI")
                }) { Text("Copy") }
            }
            Text(generatedBase64!!.take(260) + "...", style = MonoCodeStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    if (hasScannedDuplicates && duplicates.isEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        WorkstationPanel(contentPadding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("No duplicate images found.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else if (duplicates.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        WorkstationPanel(contentPadding = 12.dp) {
            Text("DUPLICATE PAIRS (${duplicates.size})", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary))
            Spacer(modifier = Modifier.height(8.dp))
            duplicates.forEach { match ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(DesignTokens.radiusXs).background(MaterialTheme.colorScheme.surfaceVariant)) {
                            AsyncImage(model = match.uriA, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(44.dp).clip(DesignTokens.radiusXs).background(MaterialTheme.colorScheme.surfaceVariant)) {
                            AsyncImage(model = match.uriB, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                    }
                    Surface(shape = DesignTokens.radiusXs, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text("${match.similarityPercentage}%", style = TabularTelemetryStyle.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.primary), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }

    if (batchState.isRunning || batchState.tasks.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        WorkstationPanel(contentPadding = 12.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Batch (${batchState.completedCount + batchState.failedCount}/${batchState.totalCount})", style = TabularTelemetryStyle)
                if (batchState.isRunning) {
                    TextButton(onClick = { viewModel.cancelBatchProcessing() }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            if (batchState.totalCount > 0) {
                val progress = (batchState.completedCount + batchState.failedCount).toFloat() / batchState.totalCount.toFloat()
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(4.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(batchState.currentItemName, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            Spacer(modifier = Modifier.height(6.dp))
            batchState.tasks.take(6).forEach { task ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(task.sourceName, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(
                        text = task.status.name,
                        style = TabularTelemetryStyle.copy(
                            fontSize = 11.sp,
                            color = when (task.status) {
                                BatchTaskStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                                BatchTaskStatus.FAILED -> MaterialTheme.colorScheme.error
                                BatchTaskStatus.PROCESSING -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(value, style = TabularTelemetryStyle.copy(fontSize = 12.sp))
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

private fun getToolIcon(name: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (name) {
        "Transform" -> Icons.Default.Transform
        "Compress" -> Icons.Default.Compress
        "Aspect_Ratio" -> Icons.Default.AspectRatio
        "Crop" -> Icons.Default.Crop
        "Auto_Fix_High" -> Icons.Default.AutoFixHigh
        "Invert_Colors" -> Icons.Default.InvertColors
        "Palette" -> Icons.Default.Palette
        "Wallpaper" -> Icons.Default.Wallpaper
        "Rotate_Right" -> Icons.AutoMirrored.Filled.RotateRight
        "Blur_On" -> Icons.Default.BlurOn
        "Branding_Watermark" -> Icons.AutoMirrored.Filled.BrandingWatermark
        "Rounded_Corner" -> Icons.Default.RoundedCorner
        "Tune" -> Icons.Default.Tune
        "Zoom_In" -> Icons.Default.ZoomIn
        "Info" -> Icons.Default.Info
        "Security" -> Icons.Default.Security
        "Colorize" -> Icons.Default.Colorize
        "Code" -> Icons.Default.Code
        "Picture_As_Pdf" -> Icons.Default.PictureAsPdf
        "Find_Replace" -> Icons.Default.FindReplace
        "Compare" -> Icons.Default.Compare
        "Dynamic_Feed" -> Icons.Default.DynamicFeed
        else -> Icons.Default.Image
    }
}

private val toolCardGradients = listOf(
    listOf(Color(0xFF00C2FF), Color(0xFF0066FF)),
    listOf(Color(0xFFFF2E9A), Color(0xFF7C3AED)),
    listOf(Color(0xFF00E676), Color(0xFF00897B)),
    listOf(Color(0xFFFF9100), Color(0xFFFF1744)),
    listOf(Color(0xFF651FFF), Color(0xFF00B0FF)),
    listOf(Color(0xFFFFD600), Color(0xFFFF6D00))
)

@Preview(showBackground = true)
@Composable
private fun ImageToolGridCellPreview() {
    MaterialTheme { ImageToolGridCell(tool = ImageToolType.entries.first(), onClick = {}) }
}
