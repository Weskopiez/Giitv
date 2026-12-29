package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.LibraryCategory
import com.example.domain.LibraryFilter
import com.example.domain.MediaItem
import com.example.domain.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GridSkeleton
import com.example.ui.components.PosterCard
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPillSurface
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.theme.GiiVoid
import com.example.ui.tvFocusable

@Composable
fun LibraryScreen(
    category: LibraryCategory,
    selectedFilter: LibraryFilter,
    availableFilters: List<LibraryFilter>,
    state: UiState<List<MediaItem>>,
    favouriteKeys: Set<String>,
    isCompact: Boolean,
    onSelectFilter: (LibraryFilter) -> Unit,
    onRetry: () -> Unit,
    onOpenDetail: (MediaItem) -> Unit,
    onAmbientItemChange: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPad = if (isCompact) 14.dp else 22.dp
    val titleRes = if (category == LibraryCategory.MOVIES) R.string.movies_title else R.string.series_title
    val subtitleRes = if (category == LibraryCategory.MOVIES) R.string.movies_subtitle else R.string.series_subtitle

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPad)
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.displayMedium,
            color = GiiTextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(subtitleRes),
            style = MaterialTheme.typography.bodyMedium,
            color = GiiTextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableFilters.forEach { filter ->
                val selected = filter == selectedFilter
                val labelRes = when (filter) {
                    LibraryFilter.POPULAR -> R.string.filter_popular
                    LibraryFilter.NOW_PLAYING -> R.string.filter_now_playing
                    LibraryFilter.TOP_RATED -> R.string.filter_top_rated
                    LibraryFilter.ALL -> R.string.filter_all
                }
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(
                            shape = RoundedCornerShape(24.dp),
                            scaleOnFocus = 1.06f,
                            ringWidth = 2.dp,
                            unfocusedBorder = BorderStroke(
                                1.dp,
                                if (selected) GiiPeriwinkle else GiiStrokeSubtle
                            ),
                            onClick = { onSelectFilter(filter) }
                        )
                        .background(if (selected) GiiPeriwinkle else GiiPillSurface)
                        .padding(horizontal = 18.dp)
                        .testTag("filter_chip_${filter.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) GiiVoid else GiiTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (state) {
            UiState.Loading -> GridSkeleton()
            is UiState.Error -> ErrorStateView(message = state.message, onRetry = onRetry)
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Outlined.Movie,
                        title = stringResource(R.string.error_empty_title),
                        body = stringResource(R.string.error_empty_body),
                        actionLabel = stringResource(R.string.action_retry),
                        onAction = onRetry
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = if (isCompact) 118.dp else 136.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.data, key = { it.stableKey }) { item ->
                            PosterCard(
                                item = item,
                                isFavourite = item.stableKey in favouriteKeys,
                                width = if (isCompact) 124.dp else 142.dp,
                                height = if (isCompact) 186.dp else 210.dp,
                                onFocused = { onAmbientItemChange(item) },
                                onClick = { onOpenDetail(item) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
