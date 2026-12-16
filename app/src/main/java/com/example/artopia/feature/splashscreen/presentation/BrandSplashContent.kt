package com.example.artopia.feature.splashscreen.presentation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.ui.theme.artopiaColors

@Composable
fun BrandSplashContent(
    progress: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    var startAnimation by remember { mutableStateOf(isPreview) }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    val animatedAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "SplashFadeIn"
    )
    val contentAlpha = if (isPreview) 1f else animatedAlpha

    val customColors = MaterialTheme.artopiaColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(customColors.splashBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
    ) {
        // Artistic background with gold marble waves & glowing dust
        SculptureArtBackground(
            goldColor = customColors.brandGold,
            goldLight = customColors.brandGoldLight,
            goldDark = customColors.brandGoldDark
        )

        // Gradient overlay for bottom text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = customColors.overlayGradientStops.toTypedArray()
                    )
                )
        )

        // Branding and progress indicator
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 32.dp, end = 32.dp, bottom = 56.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Gold Artist Palette Icon with Radial Glow
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    customColors.brandGold.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = stringResource(id = R.string.brand_logo_desc),
                    tint = customColors.brandGold,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(id = R.string.brand_name),
                fontSize = 38.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = customColors.textPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(id = R.string.brand_tagline),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = customColors.textPrimary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                letterSpacing = 0.6.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Bottom loading progress indicator bar
            Box(
                modifier = Modifier
                    .width(130.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.20f))
            ) {
                val currentWidth = (130 * progress.coerceIn(0.05f, 1f)).dp
                Box(
                    modifier = Modifier
                        .width(currentWidth)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    customColors.brandGoldDark,
                                    customColors.brandGold,
                                    customColors.brandGoldLight
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun SculptureArtBackground(
    goldColor: Color,
    goldLight: Color,
    goldDark: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Dark marble base radial glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF33271A),
                    Color(0xFF1B1510),
                    Color(0xFF100D0A)
                ),
                center = Offset(w * 0.5f, h * 0.35f),
                radius = w * 0.85f
            )
        )

        // Flowing liquid gold marble paths
        val goldPath1 = Path().apply {
            moveTo(w * 0.8f, 0f)
            cubicTo(w * 0.95f, h * 0.25f, w * 0.55f, h * 0.45f, w * 0.9f, h * 0.7f)
            cubicTo(w * 1.1f, h * 0.85f, w * 0.4f, h * 0.95f, w * 0.2f, h)
            lineTo(w, h)
            lineTo(w, 0f)
            close()
        }
        drawPath(
            path = goldPath1,
            brush = Brush.linearGradient(
                colors = listOf(
                    goldDark.copy(alpha = 0.65f),
                    goldColor.copy(alpha = 0.45f),
                    goldLight.copy(alpha = 0.25f)
                ),
                start = Offset(w * 0.5f, 0f),
                end = Offset(w, h)
            )
        )

        val goldLinePath = Path().apply {
            moveTo(0f, h * 0.15f)
            cubicTo(w * 0.6f, h * 0.1f, w * 0.3f, h * 0.55f, w, h * 0.5f)
        }
        drawPath(
            path = goldLinePath,
            brush = Brush.horizontalGradient(
                colors = listOf(goldColor.copy(alpha = 0.8f), goldLight.copy(alpha = 0.4f))
            ),
            style = Stroke(width = 6f)
        )

        // Classic statue silhouette graphic simulation in canvas
        val statueColor = Color(0xFFE8DCCB).copy(alpha = 0.55f)
        drawCircle(
            color = statueColor,
            radius = w * 0.24f,
            center = Offset(w * 0.42f, h * 0.25f)
        )
        drawCircle(
            color = statueColor,
            radius = w * 0.32f,
            center = Offset(w * 0.38f, h * 0.42f)
        )
    }
}
