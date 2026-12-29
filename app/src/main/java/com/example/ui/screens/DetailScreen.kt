package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.MediaItem
import com.example.domain.MediaType
import com.example.domain.UiState
import com.example.ui.components.ErrorStateView
import com.example.ui.components.MediaArtwork
import com.example.ui.components.MediaRow
import com.example.ui.components.SectionHeader
import com.example.ui.heroBottomScrimBrush
import com.example.ui.heroScrimBrush
import com.example.ui.shimmerBackground
import com.example.ui.theme.GiiCardSurface
import com.example.ui.theme.GiiGold
import com.example.ui.theme.GiiHeart
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPillSurface
import com.example.ui.theme.GiiStrokeStrong
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.theme.GiiVoid
import com.example.ui.theme.TvDimens
import com.example.ui.tvFocusable
import com.example.ui.viewmodel.DetailPayload

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    state: UiState<DetailPayload>,
    favouriteKeys: Set<String>,
    isCompact: Boolean,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayClick: (MediaItem) -> Unit,
    onToggleFavourite: (MediaItem) -> Unit,
    onOpenSimilar: (MediaItem) -> Unit,
    onAmbientItemChange: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val horizontalPad = if (isCompact) 14.dp else 22.dp

    when (state) {
        UiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .shimmerBackground(RoundedCornerShape(22.dp))
                )
                Box(
                    modifier = Modifier
                        .width(240.dp)
                        .height(28.dp)
                        .shimmerBackground(RoundedCornerShape(8.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(64.dp)
                        .shimmerBackground(RoundedCornerShape(10.dp))
                )
            }
        }

        is UiState.Error -> {
            Column(modifier = modifier.fillMaxSize().padding(horizontal = horizontalPad)) {
                BackPillButton(onClick = onBack)
                ErrorStateView(message = state.message, onRetry = onRetry)
            }
        }

        is UiState.Success -> {
            val item = state.data.item
            val similar = state.data.similar
            val isFav = item.stableKey in favouriteKeys

            LaunchedEffect(item.stableKey) {
                onAmbientItemChange(item)
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "detail_hero") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad)
                            .height(if (isCompact) 290.dp else 270.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, GiiStrokeStrong.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                    ) {
                        MediaArtwork(
                            item = item,
                            useBackdrop = true,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().background(heroScrimBrush()))
                        Box(modifier = Modifier.fillMaxSize().background(heroBottomScrimBrush()))

                        // Back button top-left
                        BackPillButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = if (isCompact) 18.dp else 24.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (!isCompact) {
                                Box(
                                    modifier = Modifier
                                        .width(106.dp)
                                        .height(156.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, GiiStrokeStrong, RoundedCornerShape(14.dp))
                                ) {
                                    MediaArtwork(
                                        item = item,
                                        useBackdrop = false,
                                        contentDescription = null,
                                        applyPaletteTint = true,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BadgeChip(
                                        text = stringResource(
                                            if (item.mediaType == MediaType.MOVIE) R.string.media_type_movie
                                            else R.string.media_type_tv
                                        ).uppercase(),
                                        accent = true
                                    )
                                    BadgeChip(text = item.releaseYear)
                                    item.runtimeLabel?.let { BadgeChip(text = it) }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = GiiGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = item.formattedRating,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GiiTextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = if (isCompact) 26.sp else 32.sp,
                                        lineHeight = if (isCompact) 30.sp else 36.sp
                                    ),
                                    color = GiiTextPrimary
                                )

                                item.tagline?.let { tagline ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tagline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GiiPeriwinkle
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .tvFocusable(
                                                shape = RoundedCornerShape(24.dp),
                                                scaleOnFocus = 1.07f,
                                                onClick = { onPlayClick(item) }
                                            )
                                            .background(GiiTextPrimary)
                                            .padding(horizontal = 22.dp)
                                            .testTag("detail_play_button"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = GiiVoid,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.action_play),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = GiiVoid
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .tvFocusable(
                                                shape = RoundedCornerShape(24.dp),
                                                scaleOnFocus = 1.07f,
                                                unfocusedBorder = BorderStroke(
                                                    1.dp,
                                                    if (isFav) GiiHeart.copy(alpha = 0.7f) else GiiStrokeStrong
                                                ),
                                                onClick = { onToggleFavourite(item) }
                                            )
                                            .background(
                                                if (isFav) GiiHeart.copy(alpha = 0.2f)
                                                else GiiPillSurface.copy(alpha = 0.8f)
                                            )
                                            .padding(horizontal = 18.dp)
                                            .testTag("detail_mylist_button"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Filled.Check else Icons.Filled.Add,
                                            contentDescription = null,
                                            tint = if (isFav) GiiHeart else GiiTextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(if (isFav) R.string.action_in_list else R.string.action_my_list),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GiiTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Synopsis & Genres / Cast
                item(key = "detail_meta") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad)
                            .clip(RoundedCornerShape(18.dp))
                            .background(GiiCardSurface)
                            .border(1.dp, GiiStrokeSubtle, RoundedCornerShape(18.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.detail_synopsis_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = GiiTextPrimary
                        )
                        Text(
                            text = item.overview,
                            style = MaterialTheme.typography.bodyLarge,
                            color = GiiTextSecondary,
                            modifier = Modifier.widthIn(max = 720.dp)
                        )

                        if (item.genres.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item.genres.forEach { genre ->
                                    BadgeChip(text = genre)
                                }
                            }
                        }

                        if (item.cast.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.detail_cast_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = GiiPeriwinkle
                            )
                            Text(
                                text = item.cast.joinToString("  •  "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = GiiTextSecondary
                            )
                        }
                    }
                }

                if (similar.isNotEmpty()) {
                    item(key = "detail_similar") {
                        SectionHeader(
                            title = stringResource(R.string.section_more_like_this),
                            seeAllLabel = null,
                            onSeeAllClick = null,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MediaRow(
                            items = similar,
                            favouriteKeys = favouriteKeys,
                            onItemClick = onOpenSimilar,
                            onItemFocused = onAmbientItemChange,
                            contentPadding = PaddingValues(horizontal = horizontalPad)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BackPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .tvFocusable(
                shape = CircleShape,
                scaleOnFocus = 1.08f,
                ringWidth = 2.dp,
                unfocusedBorder = BorderStroke(1.dp, GiiStrokeStrong),
                onClick = onClick
            )
            .background(GiiPillSurface.copy(alpha = 0.85f))
            .testTag("detail_back_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back_cd),
            tint = GiiTextPrimary
        )
    }
}

@Composable
private fun BadgeChip(
    text: String,
    accent: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (accent) GiiPeriwinkle.copy(alpha = 0.2f)
                else GiiPillSurface.copy(alpha = 0.8f)
            )
            .border(
                1.dp,
                if (accent) GiiPeriwinkle.copy(alpha = 0.5f) else GiiStrokeSubtle,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) GiiPeriwinkle else GiiTextPrimary
        )
    }
}
