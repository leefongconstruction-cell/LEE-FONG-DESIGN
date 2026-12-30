package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.LocalStrings
import java.io.File
import kotlin.math.roundToInt

@Composable
fun BeforeAfterSlider(
    beforeImagePath: String,
    afterImagePath: String,
    beforeLabel: String,
    afterLabel: String,
    modifier: Modifier = Modifier
) {
    var splitFraction by remember(beforeImagePath, afterImagePath) { mutableFloatStateOf(0.52f) }
    val density = LocalDensity.current
    val s = LocalStrings.current

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .semantics { contentDescription = s.dragCompareCd }
            .pointerInput(beforeImagePath, afterImagePath) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    splitFraction = (change.position.x / width).coerceIn(0.05f, 0.95f)
                }
            }
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val handleX = (widthPx * splitFraction).roundToInt()

        // Full base: AFTER image
        AsyncImage(
            model = File(afterImagePath),
            contentDescription = afterLabel,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Left clipped overlay: BEFORE image
        AsyncImage(
            model = File(beforeImagePath),
            contentDescription = beforeLabel,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    clipRect(right = size.width * splitFraction) {
                        this@drawWithContent.drawContent()
                    }
                },
            contentScale = ContentScale.Crop
        )

        // Divider line
        Box(
            modifier = Modifier
                .offset { IntOffset(handleX - with(density) { 1.dp.roundToPx() }, 0) }
                .fillMaxHeight()
                .width(2.dp)
                .background(Color.White.copy(alpha = 0.92f))
        )

        // Circular drag handle
        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(handleX - with(density) { 20.dp.roundToPx() }, 0) }
                .size(40.dp)
                .border(2.dp, Color.White, CircleShape),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = s.dragCompareCd,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Top-left Before badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            shape = RoundedCornerShape(999.dp),
            color = Color.Black.copy(alpha = 0.56f)
        ) {
            Text(
                text = beforeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // Top-right After badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
        ) {
            Text(
                text = afterLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
