package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

@Composable
fun ProductArtwork(
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val photoResId = when (imageKey) {
        "photo_headphones" -> R.drawable.img_prod_headphones_1797192811848
        "photo_ceramics" -> R.drawable.img_prod_ceramics_1797192813848
        "photo_tote" -> R.drawable.img_prod_tote_1797192811737
        else -> null
    }

    if (photoResId != null) {
        Image(
            painter = painterResource(id = photoResId),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        StudioObjectIllustration(
            imageKey = imageKey,
            modifier = modifier,
        )
    }
}

@Composable
private fun StudioObjectIllustration(
    imageKey: String,
    modifier: Modifier = Modifier,
) {
    val bgTop = MaterialTheme.colorScheme.surfaceContainerLow
    val bgBottom = MaterialTheme.colorScheme.surfaceContainerHigh
    val terracotta = MaterialTheme.colorScheme.primary
    val sage = MaterialTheme.colorScheme.secondary
    val ink = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(listOf(bgTop, bgBottom))
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Subtle architectural travertine plinth
            drawRoundRect(
                color = ink.copy(alpha = 0.06f),
                topLeft = Offset(w * 0.16f, h * 0.72f),
                size = Size(w * 0.68f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            )

            when (imageKey) {
                "art_lamp" -> {
                    val brass = Color(0xFFC29A52)
                    val brassDark = Color(0xFF8C6B32)
                    // Base
                    drawRoundRect(
                        color = brassDark,
                        topLeft = Offset(cx - w * 0.16f, h * 0.68f),
                        size = Size(w * 0.32f, h * 0.055f),
                        cornerRadius = CornerRadius(16f, 16f),
                    )
                    // Stem
                    drawLine(
                        color = brass,
                        start = Offset(cx, h * 0.68f),
                        end = Offset(cx, h * 0.36f),
                        strokeWidth = w * 0.035f,
                        cap = StrokeCap.Round,
                    )
                    // Warm light cone
                    val glowPath = Path().apply {
                        moveTo(cx - w * 0.21f, h * 0.38f)
                        lineTo(cx + w * 0.21f, h * 0.38f)
                        lineTo(cx + w * 0.31f, h * 0.68f)
                        lineTo(cx - w * 0.31f, h * 0.68f)
                        close()
                    }
                    drawPath(
                        path = glowPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x55F7C97E), Color(0x00F7C97E)),
                            startY = h * 0.38f,
                            endY = h * 0.68f,
                        ),
                    )
                    // Dome shade
                    drawArc(
                        color = brass,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.23f, h * 0.23f),
                        size = Size(w * 0.46f, h * 0.30f),
                    )
                }

                "art_speaker" -> {
                    // Speaker cabinet
                    drawRoundRect(
                        color = Color(0xFF2B2A27),
                        topLeft = Offset(cx - w * 0.24f, h * 0.24f),
                        size = Size(w * 0.48f, h * 0.48f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    )
                    // Terracotta acoustic ring
                    drawCircle(
                        color = terracotta,
                        radius = w * 0.145f,
                        center = Offset(cx, cy + h * 0.02f),
                        style = Stroke(width = w * 0.032f),
                    )
                    // Woofer cone
                    drawCircle(
                        color = Color(0xFF45433E),
                        radius = w * 0.11f,
                        center = Offset(cx, cy + h * 0.02f),
                    )
                    drawCircle(
                        color = Color(0xFFEAE3D8),
                        radius = w * 0.032f,
                        center = Offset(cx, cy + h * 0.02f),
                    )
                    // Top metallic dial
                    drawRoundRect(
                        color = Color(0xFFD5CFC4),
                        topLeft = Offset(cx - w * 0.08f, h * 0.20f),
                        size = Size(w * 0.16f, h * 0.04f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                }

                "art_tray" -> {
                    val walnut = Color(0xFF6B4830)
                    val walnutInner = Color(0xFF8A5F41)
                    drawRoundRect(
                        color = walnut,
                        topLeft = Offset(w * 0.18f, h * 0.46f),
                        size = Size(w * 0.64f, h * 0.24f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    drawRoundRect(
                        color = walnutInner,
                        topLeft = Offset(w * 0.23f, h * 0.495f),
                        size = Size(w * 0.54f, h * 0.17f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    )
                    // Resting brass watch/object accent
                    drawCircle(
                        color = Color(0xFFD4B272),
                        radius = w * 0.065f,
                        center = Offset(w * 0.37f, h * 0.575f),
                    )
                    drawRoundRect(
                        color = Color(0xFF282623),
                        topLeft = Offset(w * 0.50f, h * 0.54f),
                        size = Size(w * 0.19f, h * 0.075f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    )
                }

                "art_blanket" -> {
                    val rust = Color(0xFFB85A3A)
                    val cream = Color(0xFFE7DFD2)
                    // Folded wool layers
                    drawRoundRect(
                        color = rust.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.22f, h * 0.48f),
                        size = Size(w * 0.56f, h * 0.22f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    )
                    drawRoundRect(
                        color = cream,
                        topLeft = Offset(w * 0.25f, h * 0.35f),
                        size = Size(w * 0.50f, h * 0.17f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    )
                    drawRoundRect(
                        color = sage,
                        topLeft = Offset(w * 0.29f, h * 0.24f),
                        size = Size(w * 0.42f, h * 0.14f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    )
                }

                "art_notebook" -> {
                    val cover = Color(0xFF2D2C29)
                    val brass = Color(0xFFC29A52)
                    drawRoundRect(
                        color = cover,
                        topLeft = Offset(w * 0.27f, h * 0.22f),
                        size = Size(w * 0.40f, h * 0.50f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    )
                    // Terracotta spine band
                    drawRect(
                        color = terracotta,
                        topLeft = Offset(w * 0.27f, h * 0.22f),
                        size = Size(w * 0.06f, h * 0.50f),
                    )
                    // Brass pen alongside
                    drawRoundRect(
                        color = brass,
                        topLeft = Offset(w * 0.72f, h * 0.26f),
                        size = Size(w * 0.045f, h * 0.42f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                }

                "art_folio" -> {
                    val cognac = Color(0xFF8F4B2A)
                    val stitch = Color(0xFFE3C29B)
                    drawRoundRect(
                        color = cognac,
                        topLeft = Offset(w * 0.22f, h * 0.28f),
                        size = Size(w * 0.56f, h * 0.42f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    drawRoundRect(
                        color = stitch,
                        topLeft = Offset(w * 0.25f, h * 0.31f),
                        size = Size(w * 0.50f, h * 0.36f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                        style = Stroke(width = 2.5f),
                    )
                    // Brass zip tab
                    drawRoundRect(
                        color = Color(0xFFD5B16B),
                        topLeft = Offset(cx - w * 0.06f, h * 0.45f),
                        size = Size(w * 0.12f, h * 0.04f),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                }

                else -> {
                    // Ceramic espresso cup duo
                    val ivory = Color(0xFFF3EFE8)
                    val rim = terracotta
                    // Cup 1
                    drawRoundRect(
                        color = ivory,
                        topLeft = Offset(w * 0.23f, h * 0.42f),
                        size = Size(w * 0.23f, h * 0.28f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    drawRect(
                        color = rim,
                        topLeft = Offset(w * 0.23f, h * 0.42f),
                        size = Size(w * 0.23f, h * 0.035f),
                    )
                    // Cup 2
                    drawRoundRect(
                        color = ivory,
                        topLeft = Offset(w * 0.52f, h * 0.36f),
                        size = Size(w * 0.25f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    drawRect(
                        color = sage,
                        topLeft = Offset(w * 0.52f, h * 0.36f),
                        size = Size(w * 0.25f, h * 0.035f),
                    )
                }
            }
        }
    }
}
