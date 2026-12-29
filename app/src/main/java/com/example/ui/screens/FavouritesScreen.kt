package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MediaItem
import com.example.domain.Profile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PosterCard
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary

@Composable
fun FavouritesScreen(
    activeProfile: Profile,
    items: List<MediaItem>,
    favouriteKeys: Set<String>,
    isCompact: Boolean,
    onOpenDetail: (MediaItem) -> Unit,
    onAmbientItemChange: (MediaItem) -> Unit,
    onExploreHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPad = if (isCompact) 14.dp else 22.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPad)
    ) {
        Text(
            text = stringResource(R.string.favourites_title),
            style = MaterialTheme.typography.displayMedium,
            color = GiiTextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.favourites_subtitle, activeProfile.name),
            style = MaterialTheme.typography.bodyMedium,
            color = GiiTextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (items.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.FavoriteBorder,
                title = stringResource(R.string.favourites_empty_title),
                body = stringResource(R.string.favourites_empty_body),
                actionLabel = stringResource(R.string.favourites_empty_cta),
                onAction = onExploreHome,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isCompact) 118.dp else 136.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.stableKey }) { item ->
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
