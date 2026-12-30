package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun normalizeYaw(deg: Float): Float {
    var v = deg % 360f
    if (v < 0f) v += 360f
    return v
}

/**
 * Interactive room canvas combining:
 * 1) Draggable furniture pins locked onto normalized room coordinates (x, y)
 * 2) 360° horizontal (yaw) & vertical (pitch) rotation + zoom where pins stay locked to the room
 * 3) Dedicated framed "Selected Furniture Tray" holding all customer-chosen pieces
 * 4) Fine-tune inspector (size scale, facing direction, reset, AI re-generate with locked positions)
 */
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

    // 360° orbit camera state (yaw wraps 0..360, pitch -45..45)
    var yawDeg by remember { mutableFloatStateOf(0f) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }

    val activeBackgroundPath = if (showStagedBackground && !stagedImagePath.isNullOrBlank()) {
        stagedImagePath
    } else {
        clearedImagePath
    }

    val effectiveRotationY = remember(yawDeg) {
        // Map continuous 0..360 yaw smoothly into a tactile 3D tilt/turn while wrapping seamlessly
        sin(Math.toRadians(yawDeg.toDouble())).toFloat() * 34f
    }
    val effectiveShiftX = remember(yawDeg) {
        sin(Math.toRadians(yawDeg.toDouble())).toFloat()
    }
    val effectiveShiftY = remember(pitchDeg) {
        (pitchDeg / 45f).coerceIn(-1f, 1f)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Background switcher + Reset 360 angle chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (stagedImagePath != null) {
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
            if (yawDeg != 0f || pitchDeg != 0f || zoom != 1f) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            yawDeg = 0f
                            pitchDeg = 0f
                            zoom = 1f
                        }
                        .testTag("placement_reset_angle_chip")
                ) {
                    Text(
                        text = s.orbitResetBtn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Interactive Room Image + 360° Perspective + Locked Draggable Furniture Pins
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0F1629))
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

            // Same transformed plane holds BOTH the room image AND all furniture pins
            // so turning 360° left/right/up/down keeps furniture locked to exact placed positions.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        cameraDistance = 16f * density.density
                        rotationY = effectiveRotationY
                        rotationX = (-pitchDeg * 0.65f).coerceIn(-30f, 30f)
                        scaleX = zoom
                        scaleY = zoom
                        translationX = -effectiveShiftX * canvasWidthPx * 0.06f * zoom
                        translationY = effectiveShiftY * canvasHeightPx * 0.06f * zoom
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            if (!isDraggingAny) {
                                yawDeg = normalizeYaw(yawDeg + pan.x * 0.35f)
                                pitchDeg = (pitchDeg - pan.y * 0.22f).coerceIn(-45f, 45f)
                                zoom = (zoom * gestureZoom).coerceIn(1f, 2.2f)
                            }
                        }
                    }
            ) {
                AsyncImage(
                    model = File(activeBackgroundPath),
                    contentDescription = s.adjustLayoutBtn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle dark scrim so draggable labels remain crisp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (isDraggingAny) 0.24f else 0.12f))
                )

                // Subtle architectural rule-of-thirds grid while dragging
                if (isDraggingAny) {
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

                // Render every furniture pin in the exact room coordinate plane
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

            // Fixed HUD badges (outside the rotated plane so text is always upright & readable)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.65f),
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

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF16244E).copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RotateRight,
                        contentDescription = null,
                        tint = Color(0xFFE7C18B),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${yawDeg.roundToInt()}° · ${pitchDeg.roundToInt()}°",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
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
            }
        }

        // Compact 360° Up/Down/Left/Right + Zoom controls
        OrbitDirectionControlBar(
            yawDeg = yawDeg,
            pitchDeg = pitchDeg,
            zoom = zoom,
            onTurnLeft = { yawDeg = normalizeYaw(yawDeg - 30f) },
            onTurnRight = { yawDeg = normalizeYaw(yawDeg + 30f) },
            onTiltUp = { pitchDeg = (pitchDeg + 15f).coerceIn(-45f, 45f) },
            onTiltDown = { pitchDeg = (pitchDeg - 15f).coerceIn(-45f, 45f) },
            onZoomIn = { zoom = (zoom + 0.25f).coerceIn(1f, 2.2f) },
            onZoomOut = { zoom = (zoom - 0.25f).coerceIn(1f, 2.2f) },
            onReset = {
                yawDeg = 0f
                pitchDeg = 0f
                zoom = 1f
            }
        )

        // DEDICATED FRAMED "SELECTED FURNITURE TRAY" holding all chosen pieces
        SelectedFurnitureTrayCard(
            bundleItems = bundleItems,
            selectedKey = selectedKey,
            onSelectPiece = { key -> selectedKey = key },
            onAddMoreFurniture = onGoPackages
        )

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

/**
 * Full 360° Up/Down/Left/Right interactive room viewer for staged/cleared previews.
 * Optionally overlays locked furniture markers at the exact customer-placed coordinates.
 */
@Composable
fun Room360OrbitViewer(
    imagePath: String,
    bundleItems: List<SelectedBundleItem>,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val lang = LocalAppLanguage.current
    val density = LocalDensity.current

    var yawDeg by remember { mutableFloatStateOf(0f) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var showMarkers by remember { mutableStateOf(true) }

    val effectiveRotationY = remember(yawDeg) {
        sin(Math.toRadians(yawDeg.toDouble())).toFloat() * 38f
    }
    val backViewHint = remember(yawDeg) {
        val c = cos(Math.toRadians(yawDeg.toDouble())).toFloat()
        c < 0f
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0F1629))
                .border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .testTag("room_360_orbit_viewer")
        ) {
            val canvasWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val canvasHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            yawDeg = normalizeYaw(yawDeg + pan.x * 0.45f)
                            pitchDeg = (pitchDeg - pan.y * 0.28f).coerceIn(-45f, 45f)
                            zoom = (zoom * gestureZoom).coerceIn(1f, 2.4f)
                        }
                    }
                    .graphicsLayer {
                        cameraDistance = 14f * density.density
                        rotationY = effectiveRotationY
                        rotationX = (-pitchDeg * 0.7f).coerceIn(-32f, 32f)
                        scaleX = zoom
                        scaleY = zoom
                        translationX = -sin(Math.toRadians(yawDeg.toDouble())).toFloat() * canvasWidthPx * 0.08f * zoom
                        translationY = (pitchDeg / 45f) * canvasHeightPx * 0.08f * zoom
                    }
            ) {
                AsyncImage(
                    model = File(imagePath),
                    contentDescription = s.orbit360Btn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Locked furniture position pins projected onto the exact same 3D plane
                if (showMarkers && bundleItems.isNotEmpty()) {
                    bundleItems.forEachIndexed { index, entry ->
                        val p = entry.placement
                            ?: FurniturePlacement.defaultFor(entry.item.category, index)
                        var pinSize by remember { mutableStateOf(IntSize.Zero) }
                        val ox = (p.x * canvasWidthPx - pinSize.width / 2f).roundToInt()
                        val oy = (p.y * canvasHeightPx - pinSize.height / 2f).roundToInt()
                        val shortName = remember(entry.item.id, lang) {
                            val full = CatalogLocalizer.itemName(entry.item, lang)
                            if (full.length > 8) full.take(7) + "…" else full
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF16244E).copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, Color(0xFFE7C18B)),
                            modifier = Modifier
                                .offset { IntOffset(ox, oy) }
                                .onSizeChanged { pinSize = it }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(entry.finish.colorHex))
                                )
                                Text(
                                    text = shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Upright 360° Compass HUD
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.65f),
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
                        imageVector = Icons.Outlined.RotateRight,
                        contentDescription = null,
                        tint = Color(0xFFE7C18B),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = s.orbit360Hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF16244E).copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = if (backViewHint) {
                        "360° · ${yawDeg.roundToInt()}° · ${pitchDeg.roundToInt()}° · ${(zoom * 100).roundToInt()}%"
                    } else {
                        "${yawDeg.roundToInt()}° · ${pitchDeg.roundToInt()}° · ${(zoom * 100).roundToInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        OrbitDirectionControlBar(
            yawDeg = yawDeg,
            pitchDeg = pitchDeg,
            zoom = zoom,
            onTurnLeft = { yawDeg = normalizeYaw(yawDeg - 30f) },
            onTurnRight = { yawDeg = normalizeYaw(yawDeg + 30f) },
            onTiltUp = { pitchDeg = (pitchDeg + 15f).coerceIn(-45f, 45f) },
            onTiltDown = { pitchDeg = (pitchDeg - 15f).coerceIn(-45f, 45f) },
            onZoomIn = { zoom = (zoom + 0.25f).coerceIn(1f, 2.4f) },
            onZoomOut = { zoom = (zoom - 0.25f).coerceIn(1f, 2.4f) },
            onReset = {
                yawDeg = 0f
                pitchDeg = 0f
                zoom = 1f
            }
        )
    }
}

@Composable
private fun OrbitDirectionControlBar(
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    onTurnLeft: () -> Unit,
    onTurnRight: () -> Unit,
    onTiltUp: () -> Unit,
    onTiltDown: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onReset: () -> Unit
) {
    val s = LocalStrings.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onTurnLeft,
                    modifier = Modifier.testTag("orbit_turn_left")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowLeft,
                        contentDescription = s.turnLeftCd,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onTiltUp,
                    modifier = Modifier.testTag("orbit_tilt_up")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = s.tiltUpCd,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onTiltDown,
                    modifier = Modifier.testTag("orbit_tilt_down")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = s.tiltDownCd,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onTurnRight,
                    modifier = Modifier.testTag("orbit_turn_right")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowRight,
                        contentDescription = s.turnRightCd,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onZoomOut,
                    modifier = Modifier.testTag("orbit_zoom_out")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = s.zoomOutCd,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onZoomIn,
                    modifier = Modifier.testTag("orbit_zoom_in")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = s.zoomInCd,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onReset,
                    enabled = yawDeg != 0f || pitchDeg != 0f || zoom != 1f,
                    modifier = Modifier.testTag("orbit_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = s.orbitResetBtn,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Dedicated framed card tray showing all furniture selected by the customer during AI Design.
 */
@Composable
private fun SelectedFurnitureTrayCard(
    bundleItems: List<SelectedBundleItem>,
    selectedKey: String?,
    onSelectPiece: (String) -> Unit,
    onAddMoreFurniture: () -> Unit
) {
    val s = LocalStrings.current
    val lang = LocalAppLanguage.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_furniture_tray_card")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.furnitureTrayTitle(bundleItems.sumOf { it.quantity }),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.furnitureTrayHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onAddMoreFurniture)
                        .testTag("tray_add_more_furniture_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.addMoreFurnitureBtn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (bundleItems.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(
                        items = bundleItems,
                        key = { _, entry -> "${entry.item.id}_${entry.finish.id}" }
                    ) { index, entry ->
                        val key = "${entry.item.id}_${entry.finish.id}"
                        val isSelected = selectedKey == key
                        val p = entry.placement
                            ?: FurniturePlacement.defaultFor(entry.item.category, index)

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .width(118.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectPiece(key) }
                                .testTag("tray_item_${entry.item.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    FurnitureThumbnail(
                                        item = entry.item,
                                        selectedSwatchHex = entry.finish.colorHex,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (entry.quantity > 1) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                        ) {
                                            Text(
                                                text = "×${entry.quantity}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = CatalogLocalizer.itemName(entry.item, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatZoneLabel(p, s),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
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
