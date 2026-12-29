package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.RoomStatus
import com.example.data.SelectedBundleItem
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FurnitureThumbnail
import com.example.viewmodel.MainUiState
import com.example.viewmodel.StylistUiState
import java.io.File

@Composable
fun BundleScreen(
    uiState: MainUiState,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemoveItem: (String, String) -> Unit,
    onClearBundle: () -> Unit,
    onNotesChanged: (String) -> Unit,
    onAskStylist: () -> Unit,
    onGenerateStaging: () -> Unit,
    onGoStudio: () -> Unit,
    onGoCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = uiState.activeProject
    val isRoomReady = active?.isCleared == true
    val isStaging = active?.statusEnum == RoomStatus.STAGING

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "我的家具配套",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "自由增减单品、估算预算，并在清空房间后生成实景效果",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (uiState.bundleItems.isNotEmpty()) {
                        TextButton(
                            onClick = onClearBundle,
                            modifier = Modifier.testTag("clear_bundle_button")
                        ) {
                            Text("清空")
                        }
                    }
                }
            }

            // Room Gate Banner (Crucial requirement: MUST clear room before staging!)
            item {
                if (isRoomReady && active?.clearedImagePath != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = File(active.clearedImagePath),
                                contentDescription = "已清空的房间底图",
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "目标空间：${active.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "已完成 AI 清空旧家具 · 可将以下配套融入此空房生成效果图",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "需先完成 AI 清空旧家具",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = "请先在「工作台」上传家里实景照片，待 AI 自动清空照片内的原有家具后，再生成本配套的实景搭配图。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            OutlinedButton(
                                onClick = onGoStudio,
                                modifier = Modifier.testTag("go_studio_unlock_button")
                            ) {
                                Text("前往工作台上传 / 清空")
                            }
                        }
                    }
                }
            }

            if (uiState.bundleItems.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Weekend,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = "你的配套清单还是空的",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "去家具库挑选沙发、茶几、灯具或一键套用灵感配套吧",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onGoCatalog,
                                modifier = Modifier.testTag("empty_bundle_go_catalog")
                            ) {
                                Text("去挑选家具")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.bundleItems,
                    key = { "${it.item.id}_${it.finish.id}" }
                ) { entry ->
                    BundleItemRow(
                        entry = entry,
                        onDecrease = {
                            onUpdateQuantity(entry.item.id, entry.finish.id, entry.quantity - 1)
                        },
                        onIncrease = {
                            onUpdateQuantity(entry.item.id, entry.finish.id, entry.quantity + 1)
                        },
                        onDelete = { onRemoveItem(entry.item.id, entry.finish.id) }
                    )
                }

                // Placement preferences input
                item {
                    OutlinedTextField(
                        value = uiState.placementNotes,
                        onValueChange = onNotesChanged,
                        label = { Text("摆放与氛围备注（选填）") },
                        placeholder = { Text("例如：沙发靠左侧主墙，茶几居中，保留落地窗采光") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("placement_notes_input"),
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                // Budget Summary Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "配套清单汇总",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("已选家具数量", style = MaterialTheme.typography.bodyMedium)
                                Text("共 ${uiState.pricing.totalCount} 件单品", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "所属配套档位",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.pricing.packageSummaryLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "注：单品不单独标价，具体金额以所选整包配套（RM 30k / 50k / 100k）报价为准。",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // AI Stylist Section
                item {
                    StylistAdviceSection(
                        state = uiState.stylistState,
                        onAskStylist = onAskStylist
                    )
                }

                // Primary Staging Action Button
                item {
                    Button(
                        onClick = {
                            onGenerateStaging()
                            if (isRoomReady) {
                                onGoStudio()
                            }
                        },
                        enabled = isRoomReady && !isStaging,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("generate_staging_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isStaging) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("AI 正在生成实景搭配…")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isRoomReady) {
                                    "AI 生成实景搭配效果"
                                } else {
                                    "请先上传并清空房间照片"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BundleItemRow(
    entry: SelectedBundleItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FurnitureThumbnail(
                item = entry.item,
                selectedSwatchHex = entry.finish.colorHex,
                modifier = Modifier
                    .size(76.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(entry.finish.colorHex))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = entry.finish.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${entry.item.tier.shortLabel} · ${entry.item.category.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "删除单品",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrease) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "减少数量",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = entry.quantity.toString(),
                        style = MaterialTheme.typography.labelLarge
                    )
                    IconButton(onClick = onIncrease) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "增加数量",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StylistAdviceSection(
    state: StylistUiState,
    onAskStylist: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "AI 软装搭配顾问",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                OutlinedButton(
                    onClick = onAskStylist,
                    enabled = state !is StylistUiState.Loading,
                    modifier = Modifier.testTag("ask_stylist_button")
                ) {
                    Text(
                        text = when (state) {
                            is StylistUiState.Loading -> "分析中…"
                            is StylistUiState.Success -> "重新评估"
                            else -> "点评配套"
                        }
                    )
                }
            }

            when (state) {
                is StylistUiState.Idle -> {
                    Text(
                        text = "结合你清空后的空房光线与所选家具材质，获取比例评分、摆位与配色建议。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
                is StylistUiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("AI 顾问正在审视你的空间比例与材质搭配…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is StylistUiState.Error -> {
                    ErrorBannerCard(message = state.message)
                }
                is StylistUiState.Success -> {
                    val advice = state.advice
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "${advice.harmonyScore} 分",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = advice.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = advice.summary, style = MaterialTheme.typography.bodyMedium)
                    if (advice.layoutTips.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("摆位建议", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            advice.layoutTips.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (advice.lightingTip.isNotBlank()) {
                        Text(
                            text = "光影建议：${advice.lightingTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (advice.recommendedItemNames.isNotEmpty()) {
                        Text(
                            text = "可补充单品：${advice.recommendedItemNames.joinToString("、")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
