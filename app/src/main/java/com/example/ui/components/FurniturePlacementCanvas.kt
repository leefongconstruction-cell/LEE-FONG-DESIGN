package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FurnitureCategory
import com.example.data.FurnitureFacing
import com.example.data.FurniturePlacement
import com.example.data.SelectedBundleItem
import com.example.i18n.AppStrings
import com.example.i18n.CatalogLocalizer
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalStrings
import java.io.File
import kotlin.math.roundToInt

@Composable
fun FurniturePlacementCanvas(
    clearedImagePath: String,
    stagedImagePath: String?,
    bundleItems: List<SelectedBundleItem>,
    isStaging: Boolean,
    onUpdatePlacement: (itemId: String, finishId: String, placement: FurniturePlacement) -> Unit,
    onResetPlacements: () -> Unit,
    onApplyWithAi: () -> Unit,
    onGoPackages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val lang = LocalAppLanguage.current
    val density = LocalDensity.current

    var showStagedBackground by remember(stagedImagePath) {
        mutableStateOf(stagedImagePath != null)
    }
    var selectedKey by remember(bundleItems.map { "${it.item.id}_${it.finish.id}" }) {
        mutableStateOf(bundleItems.firstOrNull()?.let { "${it.item.id}_${it.finish.id}" })
    }
    var isDraggingAny by remember { mutableStateOf(false) }

    val activeBackgroundPath = if (showStagedBackground && !stagedImagePath.isNullOrBlank()) {
        stagedImagePath
    } else {
        clearedImagePath
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (stagedImagePath != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !showStagedBackground,
                    onClick = { showStagedBackground = false },
                    label = { Text(s.layoutBgCleared, maxLines = 1) },
                    modifier = Modifier.testTag("layout_bg_cleared_chip")
                )
                FilterChip(
                    selected = showStagedBackground,
                    onClick = { showStagedBackground = true },
                    label = { Text(s.layoutBgStaged, maxLines = 1) },
                    modifier = Modifier.testTag("layout_bg_staged_chip")
                )
            }
        }

        // Interactive Room Image + Draggable Furniture Pins
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    width = 1.5.dp,
                    color = if (isDraggingAny) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(22.dp)
                )
                .testTag("furniture_placement_canvas")
        ) {
            val canvasWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val canvasHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

            AsyncImage(
                model = File(activeBackgroundPath),
                contentDescription = s.adjustLayoutBtn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle dark scrim so draggable labels always remain legible
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isDraggingAny) 0.24f else 0.12f))
            )

            // Subtle architectural rule-of-thirds grid while dragging
            androidx.compose.animation.AnimatedVisibility(visible = isDraggingAny) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                    val gridColor = Color.White.copy(alpha = 0.55f)
                    for (i in 1..2) {
                        val x = size.width * (i / 3f)
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1.5f, pathEffect = dash)
                        val y = size.height * (i / 3f)
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1.5f, pathEffect = dash)
                    }
                }
            }

            // Hint pill on top
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.62f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DragIndicator,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = s.layoutDragHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (bundleItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.layoutNoItemsHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = onGoPackages,
                            modifier = Modifier.testTag("placement_go_packages_button")
                        ) {
                            Text(s.layoutGoPackagesBtn)
                        }
                    }
                }
            } else {
                bundleItems.forEachIndexed { index, entry ->
                    val key = "${entry.item.id}_${entry.finish.id}"
                    val savedPlacement = entry.placement
                        ?: FurniturePlacement.defaultFor(entry.item.category, index)
                    val isSelected = selectedKey == key

                    DraggableFurniturePin(
                        key = key,
                        entry = entry,
                        savedPlacement = savedPlacement,
                        canvasWidthPx = canvasWidthPx,
                        canvasHeightPx = canvasHeightPx,
                        isSelected = isSelected,
                        onSelect = { selectedKey = key },
                        onDragStateChange = { isDraggingAny = it },
                        onCommitPlacement = { next ->
                            onUpdatePlacement(entry.item.id, entry.finish.id, next)
                        }
                    )
                }
            }
        }

        // Selected item fine-tuning inspector (Scale + Facing Direction + Reset + AI Apply)
        if (bundleItems.isNotEmpty()) {
            val selectedIndex = bundleItems.indexOfFirst { "${it.item.id}_${it.finish.id}" == selectedKey }
                .takeIf { it >= 0 } ?: 0
            val selectedEntry = bundleItems[selectedIndex]
            val selectedPlacement = selectedEntry.placement
                ?: FurniturePlacement.defaultFor(selectedEntry.item.category, selectedIndex)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(selectedEntry.finish.colorHex))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Text(
                                text = CatalogLocalizer.itemName(selectedEntry.item, lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = formatZoneLabel(selectedPlacement, s),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Scale Slider
                    var sliderValue by remember(selectedKey, selectedPlacement.scale) {
                        mutableFloatStateOf(selectedPlacement.scale)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.layoutSizeLabel((sliderValue * 100).roundToInt()),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.widthIn(min = 84.dp)
                        )
                        Slider(
                            value = sliderValue,
                            onValueChange = { sliderValue = it },
                            onValueChangeFinished = {
                                onUpdatePlacement(
                                    selectedEntry.item.id,
                                    selectedEntry.finish.id,
                                    selectedPlacement.copy(scale = sliderValue).clamped()
                                )
                            },
                            valueRange = 0.6f..1.4f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("placement_scale_slider")
                        )
                    }

                    // Facing Direction Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.layoutFacingLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(FurnitureFacing.entries, key = { it.name }) { facing ->
                                FilterChip(
                                    selected = selectedPlacement.facing == facing,
                                    onClick = {
                                        onUpdatePlacement(
                                            selectedEntry.item.id,
                                            selectedEntry.finish.id,
                                            selectedPlacement.copy(facing = facing).clamped()
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = facingIcon(facing),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = {
                                        Text(facingLabel(facing, s), maxLines = 1)
                                    },
                                    modifier = Modifier.testTag("placement_facing_${facing.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onResetPlacements,
                            enabled = !isStaging,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("placement_reset_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(s.layoutResetBtn, maxLines = 1)
                        }

                        Button(
                            onClick = onApplyWithAi,
                            enabled = !isStaging,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("placement_apply_ai_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = s.layoutApplyWithAiBtn,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableFurniturePin(
    key: String,
    entry: SelectedBundleItem,
    savedPlacement: FurniturePlacement,
    canvasWidthPx: Float,
    canvasHeightPx: Float,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDragStateChange: (Boolean) -> Unit,
    onCommitPlacement: (FurniturePlacement) -> Unit
) {
    val lang = LocalAppLanguage.current
    var dragX by remember(key, savedPlacement.x) { mutableFloatStateOf(savedPlacement.x) }
    var dragY by remember(key, savedPlacement.y) { mutableFloatStateOf(savedPlacement.y) }
    var pinSize by remember { mutableStateOf(IntSize.Zero) }

    val currentW by rememberUpdatedState(canvasWidthPx)
    val currentH by rememberUpdatedState(canvasHeightPx)
    val currentPlacement by rememberUpdatedState(savedPlacement)

    val offsetX = (dragX * canvasWidthPx - pinSize.width / 2f)
        .roundToInt()
        .coerceIn(0, (canvasWidthPx - pinSize.width).roundToInt().coerceAtLeast(0))
    val offsetY = (dragY * canvasHeightPx - pinSize.height / 2f)
        .roundToInt()
        .coerceIn(0, (canvasHeightPx - pinSize.height).roundToInt().coerceAtLeast(0))

    val shortName = remember(entry.item.id, lang) {
        val full = CatalogLocalizer.itemName(entry.item, lang)
        if (full.length > 10) full.take(9) + "…" else full
    }

    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.93f)
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (isSelected) {
        Color(0xFFE7C18B)
    } else {
        Color.White.copy(alpha = 0.7f)
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX, offsetY) }
            .onSizeChanged { pinSize = it }
            .minimumInteractiveComponentSize()
            .shadow(if (isSelected) 8.dp else 4.dp, RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(999.dp))
            .clickable { onSelect() }
            .pointerInput(key) {
                detectDragGestures(
                    onDragStart = {
                        onSelect()
                        onDragStateChange(true)
                    },
                    onDragEnd = {
                        onDragStateChange(false)
                        onCommitPlacement(
                            currentPlacement.copy(x = dragX, y = dragY).clamped()
                        )
                    },
                    onDragCancel = {
                        onDragStateChange(false)
                        dragX = currentPlacement.x
                        dragY = currentPlacement.y
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragX = (dragX + dragAmount.x / currentW).coerceIn(0.08f, 0.92f)
                        dragY = (dragY + dragAmount.y / currentH).coerceIn(0.14f, 0.90f)
                    }
                )
            }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("placement_pin_${entry.item.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Color(entry.finish.colorHex))
                    .border(0.8.dp, Color.White, CircleShape)
            )
            Icon(
                imageVector = categoryIcon(entry.item.category),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = shortName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1
            )
            Icon(
                imageVector = facingIcon(savedPlacement.facing),
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.85f),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

private fun categoryIcon(category: FurnitureCategory): ImageVector = when (category) {
    FurnitureCategory.SOFA -> Icons.Outlined.Weekend
    FurnitureCategory.TABLE -> Icons.Outlined.TableRestaurant
    FurnitureCategory.CHAIR -> Icons.Outlined.Chair
    FurnitureCategory.DINING -> Icons.Outlined.TableRestaurant
    FurnitureCategory.STORAGE -> Icons.Outlined.Kitchen
    FurnitureCategory.BED -> Icons.Outlined.Bed
    FurnitureCategory.LIGHTING -> Icons.Outlined.Lightbulb
    FurnitureCategory.DECOR -> Icons.Outlined.Park
    FurnitureCategory.ALL -> Icons.Outlined.Weekend
}

private fun facingIcon(facing: FurnitureFacing): ImageVector = when (facing) {
    FurnitureFacing.FRONT -> Icons.Rounded.ArrowDownward
    FurnitureFacing.LEFT -> Icons.Rounded.ArrowBack
    FurnitureFacing.RIGHT -> Icons.Rounded.ArrowForward
    FurnitureFacing.BACK -> Icons.Rounded.ArrowUpward
}

private fun facingLabel(facing: FurnitureFacing, s: AppStrings): String = when (facing) {
    FurnitureFacing.FRONT -> s.facingFront
    FurnitureFacing.LEFT -> s.facingLeft
    FurnitureFacing.RIGHT -> s.facingRight
    FurnitureFacing.BACK -> s.facingBack
}

private fun formatZoneLabel(placement: FurniturePlacement, s: AppStrings): String {
    val h = when {
        placement.x < 0.36f -> s.zoneLeft
        placement.x > 0.64f -> s.zoneRight
        else -> s.zoneCenter
    }
    val v = when {
        placement.y < 0.40f -> s.zoneBack
        placement.y > 0.68f -> s.zoneFront
        else -> s.zoneMid
    }
    return "$h · $v"
}
