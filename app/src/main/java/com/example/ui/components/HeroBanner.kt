package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.MediaItem
import com.example.ui.heroBottomScrimBrush
import com.example.ui.heroScrimBrush
import com.example.ui.theme.GiiGold
import com.example.ui.theme.GiiHeart
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPillSurface
import com.example.ui.theme.GiiStrokeStrong
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.theme.GiiVoid
import com.example.ui.theme.TvDimens
import com.example.ui.tvFocusable
import kotlinx.coroutines.delay

@Composable
fun HeroBanner(
    items: List<MediaItem>,
    favouriteKeys: Set<String>,
    isCompact: Boolean,
    onActiveItemChange: (MediaItem) -> Unit,
    onPlayClick: (MediaItem) -> Unit,
    onToggleFavourite: (MediaItem) -> Unit,
    onMoreInfoClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    var activeIndex by remember(items.size) { mutableIntStateOf(0) }
    var isHeroFocused by remember { mutableStateOf(false) }

    val currentItem = items[activeIndex.coerceIn(0, items.lastIndex)]

    LaunchedEffect(currentItem.stableKey) {
        onActiveItemChange(currentItem)
    }

    // Auto-rotate every 9s; pauses immediately when hero receives D-pad focus
    LaunchedEffect(items.size, isHeroFocused, activeIndex) {
        if (items.size <= 1 || isHeroFocused) return@LaunchedEffect
        delay(9_000L)
        activeIndex = (activeIndex + 1) % items.size
    }

    val bannerHeight = if (isCompact) TvDimens.HeroHeightCompact else TvDimens.HeroHeight
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .clip(shape)
            .border(1.dp, GiiStrokeStrong.copy(alpha = 0.25f), shape)
    ) {
        AnimatedContent(
            targetState = currentItem,
            transitionSpec = { fadeIn(tween(600)) togetherWith fadeOut(tween(450)) },
            label = "hero_crossfade"
        ) { item ->
            Box(modifier = Modifier.fillMaxSize()) {
                MediaArtwork(
                    item = item,
                    useBackdrop = true,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(heroScrimBrush()))
                Box(modifier = Modifier.fillMaxSize().background(heroBottomScrimBrush()))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isCompact) 18.dp else 26.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Eyebrow badges
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GiiPeriwinkle.copy(alpha = 0.22f))
                        .border(1.dp, GiiPeriwinkle.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hero_featured_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = GiiPeriwinkle
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.42f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = GiiGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = currentItem.formattedRating,
                        style = MaterialTheme.typography.labelSmall,
                        color = GiiTextPrimary
                    )
                }
                Text(
                    text = "${currentItem.releaseYear}  •  ${currentItem.primaryGenreLine}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GiiTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = currentItem.title,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = if (isCompact) 26.sp else 34.sp,
                    lineHeight = if (isCompact) 30.sp else 38.sp
                ),
                color = GiiTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = currentItem.tagline ?: currentItem.overview,
                style = MaterialTheme.typography.bodyMedium,
                color = GiiTextSecondary.copy(alpha = 0.92f),
                maxLines = if (isCompact) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 520.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Actions + carousel dots row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isFav = currentItem.stableKey in favouriteKeys

                // Play primary CTA
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(
                            shape = RoundedCornerShape(24.dp),
                            scaleOnFocus = 1.07f,
                            ringWidth = 2.5.dp,
                            onFocusedChange = { isHeroFocused = it },
                            onClick = { onPlayClick(currentItem) }
                        )
                        .background(GiiTextPrimary)
                        .padding(horizontal = 20.dp)
                        .testTag("hero_play_button"),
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

                // My List toggle
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(
                            shape = RoundedCornerShape(24.dp),
                            scaleOnFocus = 1.07f,
                            ringWidth = 2.dp,
                            unfocusedBorder = BorderStroke(
                                1.dp,
                                if (isFav) GiiHeart.copy(alpha = 0.7f) else GiiStrokeStrong
                            ),
                            onFocusedChange = { isHeroFocused = it },
                            onClick = { onToggleFavourite(currentItem) }
                        )
                        .background(
                            if (isFav) GiiHeart.copy(alpha = 0.22f)
                            else GiiPillSurface.copy(alpha = 0.78f)
                        )
                        .padding(horizontal = if (isCompact) 14.dp else 18.dp)
                        .testTag("hero_mylist_button"),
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
                        color = GiiTextPrimary,
                        maxLines = 1
                    )
                }

                // More Info (visible on wide/landscape or compact icon pill)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(
                            shape = RoundedCornerShape(24.dp),
                            scaleOnFocus = 1.07f,
                            ringWidth = 2.dp,
                            unfocusedBorder = BorderStroke(1.dp, GiiStrokeStrong),
                            onFocusedChange = { isHeroFocused = it },
                            onClick = { onMoreInfoClick(currentItem) }
                        )
                        .background(GiiPillSurface.copy(alpha = 0.72f))
                        .padding(horizontal = if (isCompact) 14.dp else 18.dp)
                        .testTag("hero_more_info_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = if (isCompact) stringResource(R.string.action_more_info) else null,
                        tint = GiiPeriwinkle,
                        modifier = Modifier.size(18.dp)
                    )
                    if (!isCompact) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_more_info),
                            style = MaterialTheme.typography.labelLarge,
                            color = GiiTextPrimary
                        )
                    }
                }

                if (!isCompact && items.size > 1) {
                    Spacer(modifier = Modifier.weight(1f))
                    CarouselDots(
                        count = items.size,
                        selectedIndex = activeIndex,
                        onSelect = { activeIndex = it }
                    )
                }
            }
        }

        if (isCompact && items.size > 1) {
            CarouselDots(
                count = items.size,
                selectedIndex = activeIndex,
                onSelect = { activeIndex = it },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )
        }
    }
}

@Composable
private fun CarouselDots(
    count: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            val selected = index == selectedIndex
            val width by animateDpAsState(
                targetValue = if (selected) 22.dp else 8.dp,
                animationSpec = tween(220),
                label = "carousel_dot_width"
            )
            val color by animateColorAsState(
                targetValue = if (selected) GiiPeriwinkle else Color.White.copy(alpha = 0.35f),
                animationSpec = tween(220),
                label = "carousel_dot_color"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onSelect(index) }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(width)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}
