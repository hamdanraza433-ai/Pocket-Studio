package com.mediaflow.downloader.ui.social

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaflow.downloader.theme.DesignTokens
import com.mediaflow.downloader.theme.SocialBrandRose
import com.mediaflow.downloader.ui.components.StudioSelectableChip
import com.mediaflow.downloader.ui.components.StudioSwitchRow
import com.mediaflow.downloader.ui.components.WorkstationErrorBanner
import com.mediaflow.downloader.ui.components.WorkstationPanel
import com.mediaflow.downloader.util.MediaStoreUtils
import com.mediaflow.downloader.util.fakegen.ExportAspectRatio
import com.mediaflow.downloader.util.fakegen.FakeExportFormat
import com.mediaflow.downloader.util.social.*

@Composable
fun SocialToolsScreen(
    modifier: Modifier = Modifier,
    viewModel: SocialMockupViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()
    val exportState by viewModel.exportState.collectAsState()

    var showFullPreview by remember { mutableStateOf(false) }
    var newDmText by remember { mutableStateOf("") }
    var newDmOutgoing by remember { mutableStateOf(true) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.updateState { s -> s.copy(avatarUri = it.toString()) } }
    }
    val mediaImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.updateState { s -> s.copy(mediaUri = it.toString(), isVideoMedia = false) } }
    }
    val mediaVideoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.updateState { s -> s.copy(mediaUri = it.toString(), isVideoMedia = true) } }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.spaceMd)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SocialPlatformMode.entries.forEach { m ->
                StudioSelectableChip(
                    label = m.title,
                    selected = state.mode == m,
                    onClick = { viewModel.switchMode(m) },
                    accentColor = SocialBrandRose
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                IconButton(onClick = { viewModel.undo() }, enabled = canUndo, modifier = Modifier.size(DesignTokens.iconButtonSize)) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { viewModel.redo() }, enabled = canRedo, modifier = Modifier.size(DesignTokens.iconButtonSize)) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo", modifier = Modifier.size(18.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { viewModel.randomizeSample() },
                    shape = DesignTokens.radiusSm,
                    border = BorderStroke(DesignTokens.hairline, MaterialTheme.colorScheme.outlineVariant),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(DesignTokens.compactControlHeight)
                ) {
                    Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sample Fill", fontSize = 11.5.sp)
                }
                IconButton(onClick = { viewModel.reset() }, modifier = Modifier.size(DesignTokens.iconButtonSize)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Live Preview Panel + Export
        WorkstationPanel(contentPadding = DesignTokens.spaceMd) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Live ${state.mode.title} Preview", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    TextButton(onClick = { showFullPreview = true }, modifier = Modifier.height(DesignTokens.compactControlHeight)) {
                        Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Full View", fontSize = 12.sp)
                    }
                }

                SocialLivePreview(
                    state = state,
                    modifier = Modifier
                        .width(205.dp)
                        .clickable { showFullPreview = true }
                )

                Spacer(modifier = Modifier.height(DesignTokens.spaceMd))

                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExportAspectRatio.entries.forEach { ratio ->
                        StudioSelectableChip(
                            label = ratio.title,
                            selected = state.aspectRatio == ratio,
                            onClick = { viewModel.updateState { it.copy(aspectRatio = ratio) } }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(DesignTokens.spaceSm))

                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SocialThemeMode.entries.forEach { tm ->
                        StudioSelectableChip(
                            label = tm.title,
                            selected = state.themeMode == tm,
                            onClick = { viewModel.updateState { it.copy(themeMode = tm) } }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(DesignTokens.spaceXs))
                StudioSwitchRow(
                    title = "Watermark",
                    checked = state.showWatermark,
                    onCheckedChange = { w -> viewModel.updateState { it.copy(showWatermark = w) } }
                )
                Spacer(modifier = Modifier.height(DesignTokens.spaceSm))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FakeExportFormat.entries.forEach { fmt ->
                        StudioSelectableChip(
                            label = fmt.name,
                            selected = state.exportFormat == fmt,
                            onClick = { viewModel.updateState { it.copy(exportFormat = fmt) } },
                            accentColor = SocialBrandRose
                        )
                    }
                    Button(
                        onClick = { viewModel.exportMockup(state.exportFormat) },
                        enabled = exportState !is SocialExportState.Exporting,
                        shape = DesignTokens.radiusSm,
                        colors = ButtonDefaults.buttonColors(containerColor = SocialBrandRose),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.weight(1f).height(DesignTokens.controlHeight)
                    ) {
                        if (exportState is SocialExportState.Exporting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Save ${state.exportFormat.name}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                when (val es = exportState) {
                    is SocialExportState.Success -> {
                        Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DesignTokens.radiusSm)
                                .border(DesignTokens.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), DesignTokens.radiusSm)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                .padding(DesignTokens.spaceSm)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(es.details, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { MediaStoreUtils.openMediaFile(context, es.outputUri.toString(), state.exportFormat.mimeType) },
                                    shape = DesignTokens.radiusSm,
                                    modifier = Modifier.weight(1f).height(DesignTokens.compactControlHeight)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("View", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { MediaStoreUtils.shareMediaFile(context, es.outputUri.toString(), state.exportFormat.mimeType, "Share Social Mockup") },
                                    shape = DesignTokens.radiusSm,
                                    modifier = Modifier.weight(1f).height(DesignTokens.compactControlHeight)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Share", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    is SocialExportState.Error -> {
                        Spacer(modifier = Modifier.height(DesignTokens.spaceSm))
                        WorkstationErrorBanner(title = "Export failed", message = es.message)
                    }
                    else -> Unit
                }
            }
        }

        // Controls
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { avatarPicker.launch("image/*") }, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f).height(DesignTokens.controlHeight)) { Text("Pick Avatar") }
            if (state.mode != SocialPlatformMode.IG_DM) {
                Button(onClick = { mediaImagePicker.launch("image/*") }, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f).height(DesignTokens.controlHeight)) { Text("Pick Photo") }
                OutlinedButton(onClick = { mediaVideoPicker.launch("video/*") }, shape = DesignTokens.radiusSm, modifier = Modifier.height(DesignTokens.controlHeight)) { Text("Video") }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = state.username, onValueChange = { u -> viewModel.updateState { it.copy(username = u) } }, label = { Text("Username") }, singleLine = true, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f))
            OutlinedTextField(value = state.locationOrSubtitle, onValueChange = { l -> viewModel.updateState { it.copy(locationOrSubtitle = l) } }, label = { Text("Location / Sub") }, singleLine = true, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f))
        }

        StudioSwitchRow(
            title = "Verified Badge",
            checked = state.isVerified,
            onCheckedChange = { v -> viewModel.updateState { it.copy(isVerified = v) } }
        )

        if (state.mode == SocialPlatformMode.IG_DM) {
            Text("DIRECT MESSAGES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StudioSelectableChip(label = "Incoming", selected = !newDmOutgoing, onClick = { newDmOutgoing = false })
                StudioSelectableChip(label = "Sent (Me)", selected = newDmOutgoing, onClick = { newDmOutgoing = true })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newDmText, onValueChange = { newDmText = it }, label = { Text("Add DM Message") }, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f))
                Button(onClick = { viewModel.addDmMessage(newDmText, newDmOutgoing); newDmText = "" }, shape = DesignTokens.radiusSm, modifier = Modifier.height(DesignTokens.controlHeight)) { Text("Add") }
            }
            state.dmMessages.forEachIndexed { idx, msg ->
                if (idx > 0) HorizontalDivider(thickness = DesignTokens.hairline, color = MaterialTheme.colorScheme.outlineVariant)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text("${if (msg.isOutgoing) "Me" else state.username}: ${msg.text}", modifier = Modifier.weight(1f), fontSize = 12.sp)
                    IconButton(onClick = { viewModel.deleteDmMessage(msg.id) }, modifier = Modifier.size(DesignTokens.iconButtonSize)) { Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp)) }
                }
            }
        } else {
            OutlinedTextField(value = state.caption, onValueChange = { c -> viewModel.updateState { it.copy(caption = c) } }, label = { Text("Caption") }, shape = DesignTokens.radiusSm, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.audioTrackLabel, onValueChange = { a -> viewModel.updateState { it.copy(audioTrackLabel = a) } }, label = { Text("Audio Track Label") }, singleLine = true, shape = DesignTokens.radiusSm, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = state.likesCount, onValueChange = { v -> viewModel.updateState { it.copy(likesCount = v) } }, label = { Text("Likes") }, singleLine = true, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f))
                OutlinedTextField(value = state.commentsCount, onValueChange = { v -> viewModel.updateState { it.copy(commentsCount = v) } }, label = { Text("Comments") }, singleLine = true, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f))
                OutlinedTextField(value = state.sharesCount, onValueChange = { v -> viewModel.updateState { it.copy(sharesCount = v) } }, label = { Text("Shares") }, singleLine = true, shape = DesignTokens.radiusSm, modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(DesignTokens.space2xl))
    }

    if (showFullPreview) {
        Dialog(onDismissRequest = { showFullPreview = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f)).padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                SocialLivePreview(state = state, modifier = Modifier.fillMaxWidth(0.92f))
                IconButton(onClick = { showFullPreview = false }, modifier = Modifier.align(Alignment.TopEnd).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f))) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SocialLivePreview(state: SocialMockupState, modifier: Modifier = Modifier) {
    val isDark = state.themeMode == SocialThemeMode.DARK
    val bg = when (state.mode) {
        SocialPlatformMode.TIKTOK_REEL -> Color(0xFF09090B)
        SocialPlatformMode.IG_STORY -> Color(0xFF111827)
        else -> if (isDark) Color.Black else Color.White
    }
    val fg = if (state.mode == SocialPlatformMode.TIKTOK_REEL || state.mode == SocialPlatformMode.IG_STORY || isDark) Color.White else Color(0xFF0F1419)
    val sub = if (isDark) Color(0xFFA8A8A8) else Color(0xFF737373)

    Surface(
        modifier = modifier.aspectRatio(state.aspectRatio.aspectFloat),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 6.dp,
        color = bg
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (state.mode) {
                SocialPlatformMode.IG_POST -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            SocialAvatar(state.avatarUri, state.username, 22)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(state.username, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    if (state.isVerified) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF0095F6)), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(7.dp))
                                        }
                                    }
                                }
                                Text(state.locationOrSubtitle, color = sub, fontSize = 8.sp)
                            }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(if (isDark) Color(0xFF1F2937) else Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                            if (!state.mediaUri.isNullOrBlank()) {
                                AsyncImage(model = state.mediaUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Text("POST MEDIA", color = sub, fontSize = 9.sp)
                            }
                        }
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(if (state.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = if (state.isLiked) Color(0xFFE11D48) else fg, modifier = Modifier.size(14.dp))
                                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                                }
                                Icon(if (state.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                            }
                            Text("${state.likesCount} likes", color = fg, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            Text("${state.username} ${state.caption}", color = fg, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                SocialPlatformMode.IG_STORY -> {
                    if (!state.mediaUri.isNullOrBlank()) {
                        AsyncImage(model = state.mediaUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color.White, RoundedCornerShape(1.dp)))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SocialAvatar(state.avatarUri, state.username, 20)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${state.username} • ${state.storyAgeText}", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (state.caption.isNotBlank()) {
                                Text(state.caption, color = Color.White, fontSize = 9.5.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                            Surface(shape = RoundedCornerShape(16.dp), color = Color.Black.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                                Text("Send message...", color = Color.White.copy(alpha = 0.85f), fontSize = 8.5.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                SocialPlatformMode.IG_DM -> {
                    Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SocialAvatar(state.avatarUri, state.username, 22)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(state.displayName, color = fg, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            state.dmMessages.forEach { msg ->
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (msg.isOutgoing) Alignment.CenterEnd else Alignment.CenterStart) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = if (msg.isOutgoing) Color(0xFF3797F0) else if (isDark) Color(0xFF262626) else Color(0xFFEFEFEF)) {
                                        Text(msg.text, color = if (msg.isOutgoing) Color.White else fg, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                SocialPlatformMode.TIKTOK_REEL -> {
                    if (!state.mediaUri.isNullOrBlank()) {
                        AsyncImage(model = state.mediaUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                    Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        Text("Following | For You", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopCenter))
                        Column(modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SocialAvatar(state.avatarUri, state.username, 22)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Text(state.likesCount, color = Color.White, fontSize = 8.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text(state.commentsCount, color = Color.White, fontSize = 8.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text(state.sharesCount, color = Color.White, fontSize = 8.sp)
                            }
                        }
                        Column(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(0.75f)) {
                            Text("@${state.username}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(state.caption, color = Color.White, fontSize = 8.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                Text(state.audioTrackLabel, color = Color.White, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
            if (state.showWatermark) {
                Surface(shape = RoundedCornerShape(6.dp), color = Color.Black.copy(alpha = 0.45f), modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)) {
                    Text("Pocket Studio", color = Color.White.copy(alpha = 0.85f), fontSize = 6.5.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun SocialAvatar(uri: String?, name: String, sizeDp: Int) {
    val igRing = androidx.compose.ui.graphics.Brush.linearGradient(
        colors = listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
    )
    Box(
        modifier = Modifier
            .size((sizeDp + 4).dp)
            .clip(CircleShape)
            .background(igRing)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!uri.isNullOrBlank()) {
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(sizeDp.dp).clip(CircleShape)
            )
        } else {
            Box(modifier = Modifier.size(sizeDp.dp).clip(CircleShape).background(Color(0xFFE11D48)), contentAlignment = Alignment.Center) {
                Text(name.take(2).uppercase().ifBlank { "M" }, color = Color.White, fontSize = (sizeDp * 0.36f).sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

