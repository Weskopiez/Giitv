package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MediaItem
import com.example.domain.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.HeroBanner
import com.example.ui.components.HomeSkeleton
import com.example.ui.components.MediaRow
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.HomeFeed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MovieFilter

@Composable
fun HomeScreen(
    state: UiState<HomeFeed>,
    favouriteKeys: Set<String>,
    isCompact: Boolean,
    onRetry: () -> Unit,
    onAmbientItemChange: (MediaItem) -> Unit,
    onTrendingLoaded: (List<MediaItem>) -> Unit,
    onPlayClick: (MediaItem) -> Unit,
    onToggleFavourite: (MediaItem) -> Unit,
    onOpenDetail: (MediaItem) -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllSeries: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPad = if (isCompact) 14.dp else 22.dp

    when (state) {
        UiState.Loading -> {
            HomeSkeleton(
                isCompact = isCompact,
                modifier = modifier.padding(top = 4.dp)
            )
        }

        is UiState.Error -> {
            ErrorStateView(
                message = state.message,
                onRetry = onRetry,
                modifier = modifier.fillMaxSize()
            )
        }

        is UiState.Success -> {
            val feed = state.data
            LaunchedEffect(feed.trending) {
                if (feed.trending.isNotEmpty()) {
                    onTrendingLoaded(feed.trending)
                }
            }

            if (feed.heroItems.isEmpty() && feed.trending.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.MovieFilter,
                    title = stringResource(R.string.error_empty_title),
                    body = stringResource(R.string.error_empty_body),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = onRetry,
                    modifier = modifier
                )
                return
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "hero_banner") {
                    HeroBanner(
                        items = feed.heroItems,
                        favouriteKeys = favouriteKeys,
                        isCompact = isCompact,
                        onActiveItemChange = onAmbientItemChange,
                        onPlayClick = onPlayClick,
                        onToggleFavourite = onToggleFavourite,
                        onMoreInfoClick = onOpenDetail,
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    )
                }

                if (feed.trending.isNotEmpty()) {
                    item(key = "trending_shelf") {
                        SectionHeader(
                            title = stringResource(R.string.section_trending),
                            seeAllLabel = stringResource(R.string.action_see_all),
                            onSeeAllClick = onSeeAllMovies,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MediaRow(
                            items = feed.trending,
                            favouriteKeys = favouriteKeys,
                            onItemClick = onOpenDetail,
                            onItemFocused = onAmbientItemChange,
                            contentPadding = PaddingValues(horizontal = horizontalPad)
                        )
                    }
                }

                if (feed.popularMovies.isNotEmpty()) {
                    item(key = "popular_movies_shelf") {
                        SectionHeader(
                            title = stringResource(R.string.section_popular_movies),
                            seeAllLabel = stringResource(R.string.action_see_all),
                            onSeeAllClick = onSeeAllMovies,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MediaRow(
                            items = feed.popularMovies,
                            favouriteKeys = favouriteKeys,
                            onItemClick = onOpenDetail,
                            onItemFocused = onAmbientItemChange,
                            contentPadding = PaddingValues(horizontal = horizontalPad)
                        )
                    }
                }

                if (feed.popularSeries.isNotEmpty()) {
                    item(key = "popular_series_shelf") {
                        SectionHeader(
                            title = stringResource(R.string.section_popular_series),
                            seeAllLabel = stringResource(R.string.action_see_all),
                            onSeeAllClick = onSeeAllSeries,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MediaRow(
                            items = feed.popularSeries,
                            favouriteKeys = favouriteKeys,
                            onItemClick = onOpenDetail,
                            onItemFocused = onAmbientItemChange,
                            contentPadding = PaddingValues(horizontal = horizontalPad)
                        )
                    }
                }
            }
        }
    }
}
