package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.LocalStrings
import kotlinx.coroutines.delay

private val SplashNavyBase = Color(0xFF21346C)
private val SplashNavyDeep = Color(0xFF16244E)
private val SplashGold = Color(0xFFE4BC82)
private val SplashGoldBright = Color(0xFFF3D8AF)

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val prevLightStatus = controller?.isAppearanceLightStatusBars
            val prevLightNav = controller?.isAppearanceLightNavigationBars
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            onDispose {
                if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
                if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
            }
        }
    }

    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.90f) }
    val dividerFraction = remember { Animatable(0f) }
    val line1Alpha = remember { Animatable(0f) }
    val line1OffsetY = remember { Animatable(24f) }
    val line2Alpha = remember { Animatable(0f) }
    val line2OffsetY = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        // 1. Logo fades in smoothly
        logoAlpha.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, tween(durationMillis = 850, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        // 2. Brushed gold divider expands beneath logo
        delay(600L)
        dividerFraction.animateTo(1f, tween(durationMillis = 550, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        // 3. First tagline slowly reveals
        delay(950L)
        line1Alpha.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        delay(950L)
        line1OffsetY.animateTo(0f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        // 4. Second tagline slowly reveals
        delay(1750L)
        line2Alpha.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        delay(1750L)
        line2OffsetY.animateTo(0f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        // Hold so user can read comfortably, then enter app
        delay(3850L)
        onFinished()
    }

    val logoPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_company_logo)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashNavyBase, SplashNavyBase, SplashNavyDeep)
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("splash_screen")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = R.drawable.img_company_logo,
                contentDescription = "Lee Fong Construction Logo",
                placeholder = logoPreview,
                error = logoPreview,
                modifier = Modifier
                    .size(210.dp)
                    .graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    }
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Animated gold accent line
            Box(
                modifier = Modifier
                    .width((120f * dividerFraction.value).dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                SplashGold.copy(alpha = 0.25f),
                                SplashGoldBright,
                                SplashGold.copy(alpha = 0.25f)
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = s.splashLine1,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = line1Alpha.value
                    translationY = line1OffsetY.value
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = s.splashLine2,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = SplashGoldBright,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = line2Alpha.value
                    translationY = line2OffsetY.value
                }
            )
        }

        Text(
            text = s.splashSkip,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.52f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 24.dp)
                .alpha(if (dividerFraction.value > 0.2f) 1f else 0f)
        )
    }
}
