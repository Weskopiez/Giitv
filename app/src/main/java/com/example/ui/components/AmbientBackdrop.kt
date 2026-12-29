package com.example.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.MediaItem
import com.example.ui.theme.GiiAmbientDusk
import com.example.ui.theme.GiiAmbientIndigo
import com.example.ui.theme.GiiAmbientPeriwinkle
import com.example.ui.theme.GiiViolet
import com.example.ui.theme.GiiVoid

/**
 * Blurred periwinkle ambient field floating behind the rounded ink app surface.
 */
@Composable
fun AmbientBackdrop(
    mediaItem: MediaItem?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        GiiAmbientPeriwinkle.copy(alpha = 0.72f),
                        GiiAmbientIndigo,
                        GiiAmbientDusk,
                        GiiVoid
                    ),
                    start = Offset.Zero,
                    end = Offset(1400f, 950f)
                )
            )
    ) {
        Crossfade(
            targetState = mediaItem,
            animationSpec = tween(durationMillis = 850),
            label = "ambient_backdrop_crossfade"
        ) { current ->
            if (current != null) {
                val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(70.dp)
                } else {
                    Modifier
                }
                AsyncImage(
                    model = current.backdropUrl ?: current.fallbackRes,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                        .alpha(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.58f else 0.30f)
                )
            }
        }

        // Luminous periwinkle/violet radial wash to lock in the signature Gii TV look
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GiiAmbientPeriwinkle.copy(alpha = 0.36f),
                            GiiViolet.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(220f, 160f),
                        radius = 1200f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to GiiAmbientPeriwinkle.copy(alpha = 0.18f),
                        0.5f to GiiAmbientIndigo.copy(alpha = 0.28f),
                        1.0f to GiiVoid.copy(alpha = 0.65f)
                    )
                )
        )
    }
}
