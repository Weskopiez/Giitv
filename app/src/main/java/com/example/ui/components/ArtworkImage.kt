package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.MediaItem
import com.example.ui.theme.PosterTintPalette

@Composable
fun MediaArtwork(
    item: MediaItem,
    useBackdrop: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    applyPaletteTint: Boolean = false
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(item.fallbackRes)
    } else {
        null
    }
    val url = if (useBackdrop) item.backdropUrl ?: item.posterUrl else item.posterUrl
    val model = if (!url.isNullOrBlank()) {
        ImageRequest.Builder(context)
            .data(url)
            .error(item.fallbackRes)
            .fallback(item.fallbackRes)
            .crossfade(true)
            .build()
    } else {
        item.fallbackRes
    }

    Box(modifier = modifier) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (applyPaletteTint && url.isNullOrBlank()) {
            val pair = PosterTintPalette[item.cardPaletteIndex % PosterTintPalette.size]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                pair.first.copy(alpha = 0.42f),
                                Color.Transparent,
                                pair.second.copy(alpha = 0.38f)
                            )
                        )
                    )
            )
        }
    }
}
