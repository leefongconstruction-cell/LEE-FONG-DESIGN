package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Dining
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Light
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FurnitureCategory
import com.example.data.FurnitureItem
import com.example.i18n.CatalogLocalizer
import com.example.i18n.LocalAppLanguage

fun FurnitureCategory.icon(): ImageVector = when (this) {
    FurnitureCategory.SOFA -> Icons.Outlined.Weekend
    FurnitureCategory.TABLE -> Icons.Outlined.TableRestaurant
    FurnitureCategory.CHAIR -> Icons.Outlined.Chair
    FurnitureCategory.DINING -> Icons.Outlined.Dining
    FurnitureCategory.STORAGE -> Icons.Outlined.Inventory2
    FurnitureCategory.BED -> Icons.Outlined.Bed
    FurnitureCategory.LIGHTING -> Icons.Outlined.Light
    FurnitureCategory.DECOR -> Icons.Outlined.LocalFlorist
    FurnitureCategory.ALL -> Icons.Outlined.Weekend
}

@Composable
fun FurnitureThumbnail(
    item: FurnitureItem,
    modifier: Modifier = Modifier,
    selectedSwatchHex: Long? = null
) {
    val lang = LocalAppLanguage.current
    val localizedName = CatalogLocalizer.itemName(item, lang)
    val localizedCategory = CatalogLocalizer.categoryLabel(item.category, lang)
    val swatchColor = Color(selectedSwatchHex ?: item.finishes.first().colorHex)
    val previewPainter = if (LocalInspectionMode.current && item.imageRes != null) {
        painterResource(item.imageRes)
    } else {
        null
    }

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        if (item.imageRes != null) {
            AsyncImage(
                model = item.imageRes,
                contentDescription = localizedName,
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Refined editorial studio placeholder card using item finish tone
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                swatchColor.copy(alpha = 0.24f),
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = swatchColor.copy(alpha = 0.32f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.category.icon(),
                                contentDescription = localizedCategory,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedCategory,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
