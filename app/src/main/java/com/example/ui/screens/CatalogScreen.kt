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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FinishOption
import com.example.data.FurnitureCatalog
import com.example.data.FurnitureCategory
import com.example.data.FurnitureItem
import com.example.data.PackageTier
import com.example.i18n.CatalogLocalizer
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.ColorSwatchDot
import com.example.ui.components.FurnitureThumbnail
import com.example.ui.components.LanguageChipButton
import com.example.ui.components.formatRm
import com.example.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: MainUiState,
    onSelectTier: (PackageTier) -> Unit,
    onSelectCategory: (FurnitureCategory) -> Unit,
    onAddItem: (FurnitureItem, FinishOption, Int) -> Unit,
    onApplyTierPackage: (PackageTier) -> Unit,
    onOpenBundle: () -> Unit,
    onOpenAiDesign: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val s = LocalStrings.current
    var detailItem by remember { mutableStateOf<FurnitureItem?>(null) }

    val tierItems = remember(uiState.selectedTier) {
        FurnitureCatalog.itemsForTier(uiState.selectedTier)
    }

    val availableCategories = remember(tierItems) {
        listOf(FurnitureCategory.ALL) + tierItems.map { it.category }.distinct()
    }

    val filteredItems = remember(tierItems, uiState.selectedCategory) {
        tierItems.filter { item ->
            uiState.selectedCategory == FurnitureCategory.ALL || item.category == uiState.selectedCategory
        }
    }

    val selectedCountById = remember(uiState.bundleItems) {
        uiState.bundleItems.groupBy { it.item.id }.mapValues { entry -> entry.value.sumOf { it.quantity } }
    }

    if (detailItem != null) {
        FurnitureDetailSheet(
            item = detailItem!!,
            onDismiss = { detailItem = null },
            onAddToBundle = { finish, qty ->
                onAddItem(detailItem!!, finish, qty)
                detailItem = null
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.catalogTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (uiState.activeProject?.isCleared == true) {
                                    s.catalogSubtitleCleared(uiState.activeProject.name)
                                } else {
                                    s.catalogSubtitleDefault
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        LanguageChipButton(onClick = onOpenLanguageSettings)
                    }
                }

                // 3-Tier Selector Row (RM 30k / RM 50k / RM 100k)
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PackageTier.entries.forEach { tier ->
                            val isSelected = uiState.selectedTier == tier
                            TierSelectorCard(
                                tier = tier,
                                selected = isSelected,
                                onClick = { onSelectTier(tier) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tier_tab_${tier.name.lowercase()}")
                            )
                        }
                    }
                }

                // Selected Tier Summary Card with 1-Tap Apply
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val activeTier = uiState.selectedTier
                    val isDarkTier = activeTier == PackageTier.RM_100K
                    val isAlreadyApplied = uiState.pricing.matchedTier == activeTier

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (isDarkTier) Color(0xFF21346C) else Color(activeTier.accentHex),
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isDarkTier) {
                                            Color(0xFFC29052).copy(alpha = 0.25f)
                                        } else {
                                            Color(0xFF21346C).copy(alpha = 0.1f)
                                        }
                                    ) {
                                        Text(
                                            text = CatalogLocalizer.tierBadge(activeTier, lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDarkTier) Color(0xFFF3D4A5) else Color(0xFF21346C),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = CatalogLocalizer.tierTitle(activeTier, lang),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTier) Color.White else Color(0xFF191D26)
                                    )
                                    Text(
                                        text = CatalogLocalizer.tierSubtitle(activeTier, lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isDarkTier) Color.White.copy(alpha = 0.82f) else Color(0xFF4F5563)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatRm(activeTier.budgetRm),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTier) Color(0xFFE7C18B) else Color(0xFF21346C)
                                    )
                                    Text(
                                        text = s.tierConfigCount(tierItems.size),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDarkTier) Color.White.copy(alpha = 0.78f) else Color(0xFF5D6373)
                                    )
                                }
                            }

                            Text(
                                text = s.tierRoomCoverage(CatalogLocalizer.tierCoverage(activeTier, lang)),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDarkTier) Color.White.copy(alpha = 0.9f) else Color(0xFF2D3342)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = if (isDarkTier) Color(0xFFE7C18B) else Color(0xFF8C6230),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = s.tierSampleDisclaimer,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDarkTier) Color.White.copy(alpha = 0.76f) else Color(0xFF6B5335)
                                )
                            }

                            Button(
                                onClick = { onApplyTierPackage(activeTier) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkTier) Color(0xFFC29052) else Color(0xFF21346C),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("apply_tier_package_button")
                            ) {
                                if (isAlreadyApplied) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.appliedWholeTierBtn(activeTier.shortLabel), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.applyWholeTierBtn(activeTier.shortLabel), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // Category chips scoped to the selected tier
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.tierIncludedHeading(uiState.selectedTier.shortLabel),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availableCategories) { cat ->
                                FilterChip(
                                    selected = uiState.selectedCategory == cat,
                                    onClick = { onSelectCategory(cat) },
                                    label = { Text(CatalogLocalizer.categoryLabel(cat, lang)) },
                                    modifier = Modifier.testTag("category_chip_${cat.name}")
                                )
                            }
                        }
                    }
                }

                items(filteredItems, key = { it.id }) { item ->
                    FurnitureProductCard(
                        item = item,
                        selectedQuantity = selectedCountById[item.id] ?: 0,
                        onCardClick = { detailItem = item },
                        onQuickAdd = { onAddItem(item, item.finishes.first(), 1) }
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Sticky Bundle Summary Bar (no individual prices)
            if (uiState.pricing.totalCount > 0) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = s.stickySelectedCount(uiState.pricing.totalCount),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = uiState.pricing.matchedTier?.let { s.stickyMatchedTier(it.shortLabel) }
                                        ?: s.stickyCustomCombo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFEBD0A4),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenBundle)
                                    .testTag("sticky_open_bundle_button"),
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = s.viewPackageBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    maxLines = 1
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenAiDesign)
                                    .testTag("sticky_open_ai_design_button"),
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = s.goAiDesignBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    maxLines = 1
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
private fun TierSelectorCard(
    tier: PackageTier,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    val subFg = if (selected) Color(0xFFE8C692) else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) {
        BorderStroke(1.5.dp, Color(0xFFC29052))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = border,
        tonalElevation = if (selected) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = tier.shortLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1
            )
            Text(
                text = CatalogLocalizer.tierBadge(tier, lang),
                style = MaterialTheme.typography.labelSmall,
                color = subFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FurnitureProductCard(
    item: FurnitureItem,
    selectedQuantity: Int,
    onCardClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val s = LocalStrings.current
    val localizedBadge = CatalogLocalizer.itemBadge(item, lang)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
            .testTag("furniture_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                FurnitureThumbnail(
                    item = item,
                    modifier = Modifier.fillMaxSize()
                )
                if (localizedBadge != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                    ) {
                        Text(
                            text = localizedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (selectedQuantity > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary
                    ) {
                        Text(
                            text = "×$selectedQuantity",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = CatalogLocalizer.itemName(item, lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${CatalogLocalizer.categoryLabel(item.category, lang)} · ${CatalogLocalizer.itemDimensions(item, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = CatalogLocalizer.styleLabel(item.style, lang),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            item.finishes.take(3).forEach { finish ->
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(finish.colorHex))
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onQuickAdd,
                        modifier = Modifier.testTag("quick_add_${item.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (selectedQuantity > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (selectedQuantity > 0) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = s.quickAddCd,
                                    tint = if (selectedQuantity > 0) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FurnitureDetailSheet(
    item: FurnitureItem,
    onDismiss: () -> Unit,
    onAddToBundle: (FinishOption, Int) -> Unit
) {
    val lang = LocalAppLanguage.current
    val s = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedFinish by remember(item.id) { mutableStateOf(item.finishes.first()) }
    var quantity by remember(item.id) { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FurnitureThumbnail(
                item = item,
                selectedSwatchHex = selectedFinish.colorHex,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(18.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CatalogLocalizer.itemName(item, lang),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${CatalogLocalizer.tierTitle(item.tier, lang)} · ${CatalogLocalizer.categoryLabel(item.category, lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = item.tier.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = CatalogLocalizer.itemDescription(item, lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = s.detailDimensionsLabel(
                    CatalogLocalizer.itemDimensions(item, lang),
                    CatalogLocalizer.itemMaterial(item, lang)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = s.detailChooseFinish(CatalogLocalizer.finishName(selectedFinish, lang)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(item.finishes, key = { it.id }) { finish ->
                    val isSelected = finish.id == selectedFinish.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedFinish = finish },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorSwatchDot(colorHex = finish.colorHex, selected = isSelected)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = CatalogLocalizer.finishName(finish, lang),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Rounded.Remove, contentDescription = s.decreaseQtyCd)
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { if (quantity < 9) quantity++ }) {
                            Icon(Icons.Rounded.Add, contentDescription = s.increaseQtyCd)
                        }
                    }
                }

                Button(
                    onClick = { onAddToBundle(selectedFinish, quantity) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("sheet_add_bundle_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.addToPackageBtn(quantity))
                }
            }
        }
    }
}
