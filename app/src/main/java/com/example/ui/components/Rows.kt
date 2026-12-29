package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MediaItem
import com.example.ui.cardScrimBrush
import com.example.ui.theme.GiiGold
import com.example.ui.theme.GiiHeart
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.theme.TvDimens
import com.example.ui.tvFocusable

@Composable
fun SectionHeader(
    title: String,
    seeAllLabel: String? = stringResource(R.string.action_see_all),
    onSeeAllClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = GiiTextPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (onSeeAllClick != null && seeAllLabel != null) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .tvFocusable(
                        shape = RoundedCornerShape(14.dp),
                        scaleOnFocus = 1.05f,
                        ringWidth = 2.dp,
                        onClick = onSeeAllClick
                    )
                    .padding(horizontal = 10.dp)
                    .testTag("see_all_${title.lowercase().replace(" ", "_")}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = seeAllLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = GiiPeriwinkle
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = GiiPeriwinkle,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun MediaRow(
    items: List<MediaItem>,
    favouriteKeys: Set<String>,
    onItemClick: (MediaItem) -> Unit,
    onItemFocused: ((MediaItem) -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp),
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items, key = { it.stableKey }) { item ->
            PosterCard(
                item = item,
                isFavourite = item.stableKey in favouriteKeys,
                onClick = { onItemClick(item) },
                onFocused = { onItemFocused?.invoke(item) }
            )
        }
    }
}

@Composable
fun PosterCard(
    item: MediaItem,
    isFavourite: Boolean,
    width: Dp = TvDimens.PosterWidth,
    height: Dp = TvDimens.PosterHeight,
    onFocused: (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .tvFocusable(
                shape = RoundedCornerShape(TvDimens.CardRadius),
                scaleOnFocus = 1.09f,
                ringWidth = TvDimens.FocusBorderWidth,
                unfocusedBorder = BorderStroke(1.dp, GiiStrokeSubtle),
                onFocusedChange = { nowFocused ->
                    focused = nowFocused
                    if (nowFocused) onFocused?.invoke()
                },
                onClick = onClick
            )
            .testTag("poster_card_${item.id}")
    ) {
        MediaArtwork(
            item = item,
            useBackdrop = false,
            contentDescription = item.title,
            applyPaletteTint = true,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardScrimBrush())
        )

        // Top-left rating pill fades up on focus (or subtle always-visible star on live cards)
        AnimatedVisibility(
            visible = focused || item.rating >= 8.5,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = GiiGold,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = item.formattedRating,
                    style = MaterialTheme.typography.labelSmall,
                    color = GiiTextPrimary
                )
            }
        }

        // Top-right heart badge when saved in My List
        if (isFavourite) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = stringResource(R.string.detail_added_heart_cd),
                    tint = GiiHeart,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Bottom title + genre band
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = GiiTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.primaryGenreLine,
                style = MaterialTheme.typography.labelSmall,
                color = GiiTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
