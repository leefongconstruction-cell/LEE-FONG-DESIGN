package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BundlePreset
import com.example.data.FurnitureCatalog
import com.example.data.PackageTier
import com.example.data.RoomStatus
import com.example.ui.components.AiScanningOverlay
import com.example.ui.components.BeforeAfterSlider
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.WorkflowStepperBar
import com.example.ui.components.formatRm
import com.example.viewmodel.MainUiState
import java.io.File

@Composable
fun StudioScreen(
    uiState: MainUiState,
    onUploadPhotoClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onRetryClear: (Long) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onGoCatalog: () -> Unit,
    onGoBundle: () -> Unit,
    onApplyPreset: (BundlePreset) -> Unit,
    onSaveStaged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = uiState.activeProject
    var showRenameDialog by remember { mutableStateOf(false) }
    var compareMode by remember(active?.id, active?.stagedImagePath) { mutableIntStateOf(0) }

    if (showRenameDialog && active != null) {
        RenameRoomDialog(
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Header with Lee Fong Construction Logo
            item {
                val logoPreview = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_company_logo)
                } else {
                    null
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_company_logo,
                            contentDescription = "Lee Fong Construction Logo",
                            placeholder = logoPreview,
                            error = logoPreview,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "LEE FONG",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "先清空旧家具 · 定制 RM 30k / 50k / 100k 配套",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (uiState.isImportingPhoto) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                }
            }

            // Workflow Progress Stepper
            item {
                WorkflowStepperBar(
                    hasPhoto = active != null,
                    isCleared = active?.isCleared == true,
                    isStaged = active?.statusEnum == RoomStatus.STAGED && active.stagedImagePath != null,
                    isClearingNow = active?.statusEnum == RoomStatus.CLEARING
                )
            }

            if (active == null) {
                // Hero Upload Showcase
                item {
                    HeroOnboardingCard(
                        onUploadPhotoClick = onUploadPhotoClick,
                        onTakePhotoClick = onTakePhotoClick
                    )
                }

                // 3-Step Craft Explanation
                item {
                    StudioProcessHighlights()
                }
            } else {
                // Active Room Header
                item {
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { showRenameDialog = true },
                                modifier = Modifier.testTag("rename_room_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "重命名空间",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        StatusBadge(status = active.statusEnum)
                    }
                }

                // Interactive Compare Mode Selector (when staged exists)
                if (active.clearedImagePath != null && active.stagedImagePath != null && active.statusEnum == RoomStatus.STAGED) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("原图 ↔ 搭配", "清空 ↔ 搭配", "原图 ↔ 清空").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = compareMode == idx,
                                    onClick = { compareMode = idx },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("compare_mode_$idx")
                                )
                            }
                        }
                    }
                }

                // Primary Room Canvas
                item {
                    val canvasModifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)

                    when (active.statusEnum) {
                        RoomStatus.CLEARING -> {
                            AiScanningOverlay(
                                backgroundImagePath = active.originalImagePath,
                                title = "AI 正在清空原有家具",
                                subtitle = "保留墙面、地板、门窗与采光，重建干净毛坯感空间（约需 30–60 秒）",
                                modifier = canvasModifier
                            )
                        }

                        RoomStatus.STAGING -> {
                            val basePath = active.clearedImagePath ?: active.originalImagePath
                            AiScanningOverlay(
                                backgroundImagePath = basePath,
                                title = "AI 正在按你的配套布置空间",
                                subtitle = "根据真实透视比例摆入家具并融合室内自然光影…",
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
                                        beforeLabel = "AI 已清空",
                                        afterLabel = "实景搭配",
                                        modifier = canvasModifier
                                    )
                                    2 -> BeforeAfterSlider(
                                        beforeImagePath = active.originalImagePath,
                                        afterImagePath = cleared,
                                        beforeLabel = "原始实景",
                                        afterLabel = "AI 已清空",
                                        modifier = canvasModifier
                                    )
                                    else -> BeforeAfterSlider(
                                        beforeImagePath = active.originalImagePath,
                                        afterImagePath = staged,
                                        beforeLabel = "原始实景",
                                        afterLabel = "实景搭配",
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
                                    beforeLabel = "原始实景",
                                    afterLabel = "AI 已清空",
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
                                    contentDescription = "待清空的房间照片",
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
                                        text = "未完成清空 · 暂不可选配生成",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Error Banner if Clear or Stage failed
                if (!active.lastError.isNullOrBlank()) {
                    item {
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
                                        Text("重试 AI 清空旧家具")
                                    }
                                }
                            }
                        )
                    }
                }

                // Contextual Primary Actions
                item {
                    if (active.isCleared && active.statusEnum != RoomStatus.STAGING) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (uiState.bundleItems.isEmpty()) onGoCatalog() else onGoBundle()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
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
                                            "去挑选我的家具配套"
                                        } else {
                                            "查看已选 (${uiState.pricing.totalCount}件) 去生成"
                                        },
                                        maxLines = 1
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onUploadPhotoClick,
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
                                    Text("换新照片", maxLines = 1)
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
                                        Text("存到相册", maxLines = 1)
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
                                        Text("重新清空", maxLines = 1)
                                    }
                                }
                            }
                        }
                    } else if (active.statusEnum == RoomStatus.CLEAR_FAILED) {
                        OutlinedButton(
                            onClick = onUploadPhotoClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("更换其他房间照片")
                        }
                    }
                }
            }

            // Curated Bundle Presets Strip
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "灵感整套配套",
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(
                        onClick = onGoCatalog,
                        modifier = Modifier.testTag("browse_all_furniture_button")
                    ) {
                        Text("全部单品")
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(FurnitureCatalog.presets, key = { it.id }) { preset ->
                        PresetCard(
                            preset = preset,
                            onClick = {
                                onApplyPreset(preset)
                                onGoBundle()
                            }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HeroOnboardingCard(
    onUploadPhotoClick: () -> Unit,
    onTakePhotoClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_studio)
    } else {
        null
    }
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_studio,
                    contentDescription = "阳光现代原木客厅示例",
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF17221E).copy(alpha = 0.78f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFF5DFC8),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "上传后自动 AI 清空旧家具",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "拍下你现在的家，\n看见理想中的新模样",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onUploadPhotoClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upload_photo_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "从相册上传房间照片",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onTakePhotoClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("take_photo_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("直接拍照上传")
                }
            }
        }
    }
}

@Composable
private fun StudioProcessHighlights() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HighlightRow(
                icon = Icons.Outlined.PhotoLibrary,
                title = "实景上传，无需量尺建模",
                desc = "手机随手拍客厅、卧室或餐厅照片即可开始"
            )
            HighlightRow(
                icon = Icons.Outlined.CleaningServices,
                title = "AI 强制先清空旧家具",
                desc = "自动移除沙发、床铺、杂物，精准保留墙面与采光"
            )
            HighlightRow(
                icon = Icons.Outlined.Weekend,
                title = "自选专属配套，一键预览",
                desc = "自由搭配风格、材质与件数，一键合成实景效果图"
            )
        }
    }
}

@Composable
private fun HighlightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PresetCard(
    preset: BundlePreset,
    onClick: () -> Unit
) {
    val isDark = preset.tier == PackageTier.RM_100K
    Surface(
        modifier = Modifier
            .width(226.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("preset_card_${preset.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) Color(0xFF21346C) else Color(preset.accentHex)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isDark) {
                    Color(0xFFC29052).copy(alpha = 0.25f)
                } else {
                    Color.White.copy(alpha = 0.88f)
                }
            ) {
                Text(
                    text = preset.tier.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) Color(0xFFF3D4A5) else Color(0xFF21346C),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = preset.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDark) Color.White else Color(0xFF191D26),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (isDark) Color.White.copy(alpha = 0.82f) else Color(0xFF4F5563),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "整包配套 ${formatRm(preset.tier.budgetRm)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFE7C18B) else Color(0xFF21346C)
            )
        }
    }
}

@Composable
private fun RenameRoomDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var draft by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("重命名房间空间") },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                label = { Text("例如：阳光客厅、主卧") },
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
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
