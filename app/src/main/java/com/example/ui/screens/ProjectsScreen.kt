package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BundleSerializer
import com.example.data.FurniturePlacement
import com.example.data.RoomProjectEntity
import com.example.data.RoomStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.AiScanningOverlay
import com.example.ui.components.BeforeAfterSlider
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FurniturePlacementCanvas
import com.example.ui.components.LanguageChipButton
import com.example.ui.components.Room360OrbitViewer
import com.example.ui.components.StatusBadge
import com.example.viewmodel.MainUiState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    uiState: MainUiState,
    onSelectProject: (Long) -> Unit,
    onDeleteProject: (RoomProjectEntity) -> Unit,
    onUploadNewRoom: () -> Unit,
    onTakeNewRoomPhoto: () -> Unit,
    onRetryClear: (Long) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onGoCatalog: () -> Unit,
    onGoBundle: () -> Unit,
    onSaveStaged: (String) -> Unit,
    onUpdatePlacement: (itemId: String, finishId: String, placement: FurniturePlacement) -> Unit,
    onResetPlacements: () -> Unit,
    onGenerateStaging: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    startInAdjustMode: Boolean = false,
    onConsumeStartInAdjustMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val s = LocalStrings.current
    val active = uiState.activeProject

    var pendingDelete by remember { mutableStateOf<RoomProjectEntity?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var compareMode by remember(active?.id, active?.stagedImagePath) { mutableIntStateOf(0) }
    // 0 = Compare, 1 = Adjust Positions (+ Furniture Tray), 2 = 360° View
    var designViewMode by rememberSaveable(active?.id) { mutableIntStateOf(0) }

    androidx.compose.runtime.LaunchedEffect(startInAdjustMode) {
        if (startInAdjustMode) {
            designViewMode = 1
            onConsumeStartInAdjustMode()
        }
    }

    val locale = remember(lang) {
        when (lang) {
            AppLanguage.EN_GB -> Locale.UK
            AppLanguage.MS -> Locale("ms", "MY")
            AppLanguage.ZH_CN -> Locale.SIMPLIFIED_CHINESE
            AppLanguage.ZH_TW -> Locale.TRADITIONAL_CHINESE
        }
    }

    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(s.deleteDialogTitle) },
            text = { Text(s.deleteDialogBody(pendingDelete?.name.orEmpty())) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDelete?.let(onDeleteProject)
                        pendingDelete = null
                    }
                ) { Text(s.confirmDeleteBtn) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(s.cancelBtn) }
            }
        )
    }

    if (showRenameDialog && active != null) {
        AiDesignRenameDialog(
            currentName = active.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                onRenameProject(active.id, newName)
                showRenameDialog = false
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: AI Design + Language + New Space
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.projectsTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = s.projectsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (uiState.isImportingPhoto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp
                                )
                            }
                            LanguageChipButton(onClick = onOpenLanguageSettings)
                        }
                    }

                    if (active != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onTakeNewRoomPhoto,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("ai_design_take_photo_header"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(s.aiDesignTakePhotoBtn, maxLines = 1)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = onUploadNewRoom,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("projects_new_room_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(s.newRoomBtn, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (active == null) {
                // Empty Onboarding Card inside AI Design
                item(key = "empty_ai_design") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Text(
                                text = s.emptyProjectsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = s.emptyProjectsDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onUploadNewRoom,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("projects_new_room_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(s.aiDesignUploadBtn, style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onTakeNewRoomPhoto,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_design_take_photo_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(s.aiDesignTakePhotoBtn, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                // Active AI Room Header
                item(key = "active_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = active.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { showRenameDialog = true },
                                modifier = Modifier.testTag("rename_room_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = s.renameRoomCd,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        StatusBadge(status = active.statusEnum)
                    }
                }

                // View Mode Switcher: Compare ↔ Adjust Furniture Positions ↔ 360° View
                val canAdjustLayout = active.isCleared &&
                    active.clearedImagePath != null &&
                    active.statusEnum != RoomStatus.CLEARING &&
                    active.statusEnum != RoomStatus.STAGING

                if (canAdjustLayout) {
                    item(key = "view_mode_switcher") {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = designViewMode == 0,
                                    onClick = { designViewMode = 0 },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Compare,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    label = { Text(s.compareViewBtn, maxLines = 1) },
                                    modifier = Modifier.testTag("ai_mode_compare_chip")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = designViewMode == 1,
                                    onClick = { designViewMode = 1 },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.OpenWith,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    label = { Text(s.adjustLayoutBtn, maxLines = 1) },
                                    modifier = Modifier.testTag("ai_mode_adjust_positions_chip")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = designViewMode == 2,
                                    onClick = { designViewMode = 2 },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.RotateRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    label = { Text(s.orbit360Btn, maxLines = 1) },
                                    modifier = Modifier.testTag("ai_mode_360_chip")
                                )
                            }
                        }
                    }
                }

                // Compare Sub-modes (only when in Compare mode & staged exists)
                if (designViewMode == 0 &&
                    active.clearedImagePath != null &&
                    active.stagedImagePath != null &&
                    active.statusEnum == RoomStatus.STAGED
                ) {
                    item(key = "compare_submodes") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val labels = listOf(s.compareOrigStaged, s.compareClearedStaged, s.compareOrigCleared)
                            items(labels.size) { idx ->
                                FilterChip(
                                    selected = compareMode == idx,
                                    onClick = { compareMode = idx },
                                    label = { Text(labels[idx], maxLines = 1) },
                                    modifier = Modifier.testTag("compare_mode_$idx")
                                )
                            }
                        }
                    }
                }

                // Main AI Canvas (Compare OR Interactive Placement + Tray OR 360° Orbit Viewer)
                item(key = "main_canvas") {
                    val canvasModifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)

                    if (canAdjustLayout && designViewMode == 1) {
                        FurniturePlacementCanvas(
                            clearedImagePath = active.clearedImagePath.orEmpty(),
                            stagedImagePath = active.stagedImagePath,
                            bundleItems = uiState.bundleItems,
                            isStaging = active.statusEnum == RoomStatus.STAGING,
                            onUpdatePlacement = onUpdatePlacement,
                            onResetPlacements = onResetPlacements,
                            onApplyWithAi = {
                                designViewMode = 0
                                onGenerateStaging()
                            },
                            onGoPackages = onGoCatalog
                        )
                    } else if (canAdjustLayout && designViewMode == 2) {
                        Room360OrbitViewer(
                            imagePath = active.stagedImagePath ?: active.clearedImagePath.orEmpty(),
                            bundleItems = uiState.bundleItems
                        )
                    } else {
                        when (active.statusEnum) {
                            RoomStatus.CLEARING -> {
                                AiScanningOverlay(
                                    backgroundImagePath = active.originalImagePath,
                                    title = s.clearingTitle,
                                    subtitle = s.clearingSubtitle,
                                    modifier = canvasModifier
                                )
                            }

                            RoomStatus.STAGING -> {
                                val basePath = active.clearedImagePath ?: active.originalImagePath
                                AiScanningOverlay(
                                    backgroundImagePath = basePath,
                                    title = s.stagingTitle,
                                    subtitle = s.stagingSubtitle,
                                    modifier = canvasModifier
                                )
                            }

                            RoomStatus.STAGED -> {
                                val cleared = active.clearedImagePath
                                val staged = active.stagedImagePath
                                if (cleared != null && staged != null) {
                                    when (compareMode) {
                                        1 -> BeforeAfterSlider(
                                            beforeImagePath = cleared,
                                            afterImagePath = staged,
                                            beforeLabel = s.labelCleared,
                                            afterLabel = s.labelStaged,
                                            modifier = canvasModifier
                                        )
                                        2 -> BeforeAfterSlider(
                                            beforeImagePath = active.originalImagePath,
                                            afterImagePath = cleared,
                                            beforeLabel = s.labelOriginal,
                                            afterLabel = s.labelCleared,
                                            modifier = canvasModifier
                                        )
                                        else -> BeforeAfterSlider(
                                            beforeImagePath = active.originalImagePath,
                                            afterImagePath = staged,
                                            beforeLabel = s.labelOriginal,
                                            afterLabel = s.labelStaged,
                                            modifier = canvasModifier
                                        )
                                    }
                                }
                            }

                            RoomStatus.CLEARED -> {
                                val cleared = active.clearedImagePath
                                if (cleared != null) {
                                    BeforeAfterSlider(
                                        beforeImagePath = active.originalImagePath,
                                        afterImagePath = cleared,
                                        beforeLabel = s.labelOriginal,
                                        afterLabel = s.labelCleared,
                                        modifier = canvasModifier
                                    )
                                }
                            }

                            RoomStatus.CLEAR_FAILED, RoomStatus.PENDING_CLEAR -> {
                                Box(
                                    modifier = canvasModifier
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    AsyncImage(
                                        model = File(active.originalImagePath),
                                        contentDescription = s.labelNotClearedGate,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.Black.copy(alpha = 0.62f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = s.labelNotClearedGate,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Error Banner if Clear or Stage failed
                if (!active.lastError.isNullOrBlank()) {
                    item(key = "error_banner") {
                        ErrorBannerCard(
                            message = active.lastError,
                            action = {
                                if (!active.isCleared) {
                                    Button(
                                        onClick = { onRetryClear(active.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier.testTag("retry_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.retryClearBtn)
                                    }
                                }
                            }
                        )
                    }
                }

                // Contextual Actions below canvas
                item(key = "active_actions") {
                    if (active.isCleared && active.statusEnum != RoomStatus.STAGING) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (designViewMode == 0 && active.statusEnum == RoomStatus.STAGED && uiState.bundleItems.isNotEmpty()) {
                                Button(
                                    onClick = { designViewMode = 1 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("open_adjust_positions_cta"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.OpenWith,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.adjustLayoutBtn, maxLines = 1)
                                }
                            } else if (designViewMode == 0) {
                                Button(
                                    onClick = {
                                        if (uiState.bundleItems.isEmpty()) onGoCatalog() else onGoBundle()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("studio_next_cta"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.bundleItems.isEmpty()) {
                                            Icons.Outlined.Weekend
                                        } else {
                                            Icons.Rounded.AutoAwesome
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (uiState.bundleItems.isEmpty()) {
                                            s.ctaPickPackage
                                        } else {
                                            s.ctaReviewBundle(uiState.pricing.totalCount)
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onUploadNewRoom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("reupload_photo_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.changePhotoBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (active.stagedImagePath != null) {
                                    OutlinedButton(
                                        onClick = { onSaveStaged(active.stagedImagePath) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("save_staged_button"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.saveGalleryBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onRetryClear(active.id) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("redo_clear_button"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.redoClearBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    } else if (active.statusEnum == RoomStatus.CLEAR_FAILED) {
                        OutlinedButton(
                            onClick = onUploadNewRoom,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.chooseAnotherPhotoBtn)
                        }
                    }
                }
            }

            // Saved Spaces List
            if (uiState.projects.isNotEmpty()) {
                item(key = "saved_spaces_divider") {
                    HorizontalDivider(
                        modifier = Modifier.padding(top = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                item(key = "saved_spaces_heading") {
                    Text(
                        text = "${s.savedSpacesHeading} (${uiState.projects.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                items(uiState.projects, key = { it.id }) { project ->
                    val isSelected = uiState.activeProject?.id == project.id
                    val previewPath = project.stagedImagePath
                        ?: project.clearedImagePath
                        ?: project.originalImagePath
                    val bundleItems = remember(project.selectedBundleJson) {
                        BundleSerializer.decode(project.selectedBundleJson)
                    }
                    val totalQty = bundleItems.sumOf { it.quantity }
                    val distinctTiers = bundleItems.map { it.item.tier }.distinct()
                    val matchedTierLabel = if (distinctTiers.size == 1) distinctTiers.first().shortLabel else null
                    val dateLabel = remember(project.updatedAtMillis, s.datePattern, locale) {
                        SimpleDateFormat(s.datePattern, locale)
                            .format(Date(project.updatedAtMillis))
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectProject(project.id) }
                            .testTag("project_card_${project.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        },
                        tonalElevation = if (isSelected) 3.dp else 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = File(previewPath),
                                contentDescription = project.name,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = project.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusBadge(status = project.statusEnum)
                                Text(
                                    text = if (totalQty > 0) {
                                        if (matchedTierLabel != null) {
                                            s.projectTierItems(matchedTierLabel, totalQty)
                                        } else {
                                            s.projectCustomItems(totalQty)
                                        }
                                    } else {
                                        s.projectNoItems
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            IconButton(
                                onClick = { pendingDelete = project },
                                modifier = Modifier.testTag("delete_project_${project.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = s.deleteProjectCd,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item(key = "bottom_spacer") { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AiDesignRenameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val s = LocalStrings.current
    var draft by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.renameDialogTitle) },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                label = { Text(s.renameDialogHint) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_room_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draft) },
                enabled = draft.isNotBlank()
            ) {
                Text(s.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancelBtn)
            }
        }
    )
}
