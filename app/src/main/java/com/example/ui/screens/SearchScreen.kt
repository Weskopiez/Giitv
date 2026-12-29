package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MediaItem
import com.example.domain.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GridSkeleton
import com.example.ui.components.PosterCard
import com.example.ui.theme.GiiCardSurface
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPillSurface
import com.example.ui.theme.GiiStrokeStrong
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextMuted
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.tvFocusable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    suggestions: List<String>,
    resultsState: UiState<List<MediaItem>>,
    favouriteKeys: Set<String>,
    isCompact: Boolean,
    onQueryChange: (String) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onRetry: () -> Unit,
    onOpenDetail: (MediaItem) -> Unit,
    onAmbientItemChange: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPad = if (isCompact) 14.dp else 22.dp
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPad)
    ) {
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.displayMedium,
            color = GiiTextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = GiiTextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = GiiTextMuted
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = GiiPeriwinkle
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.clear_search_cd),
                            tint = GiiTextSecondary
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GiiCardSurface,
                unfocusedContainerColor = GiiCardSurface.copy(alpha = 0.85f),
                focusedBorderColor = GiiPeriwinkle,
                unfocusedBorderColor = GiiStrokeStrong,
                focusedTextColor = GiiTextPrimary,
                unfocusedTextColor = GiiTextPrimary,
                cursorColor = GiiPeriwinkle
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Trending suggestion chips
        if (query.trim().length < 2) {
            Text(
                text = stringResource(R.string.search_suggestions_label),
                style = MaterialTheme.typography.labelMedium,
                color = GiiTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                suggestions.forEach { chip ->
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .tvFocusable(
                                shape = RoundedCornerShape(24.dp),
                                scaleOnFocus = 1.06f,
                                ringWidth = 2.dp,
                                unfocusedBorder = BorderStroke(1.dp, GiiStrokeSubtle),
                                onClick = { onSuggestionClick(chip) }
                            )
                            .background(GiiPillSurface)
                            .padding(horizontal = 18.dp)
                            .testTag("search_chip_${chip.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = GiiPeriwinkle,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelLarge,
                            color = GiiTextPrimary
                        )
                    }
                }
            }
            if (query.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.search_hint_min_chars),
                    style = MaterialTheme.typography.bodySmall,
                    color = GiiTextMuted
                )
            }
        } else {
            when (resultsState) {
                UiState.Loading -> GridSkeleton()
                is UiState.Error -> ErrorStateView(message = resultsState.message, onRetry = onRetry)
                is UiState.Success -> {
                    if (resultsState.data.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Outlined.SearchOff,
                            title = stringResource(R.string.search_no_results_title, query.trim()),
                            body = stringResource(R.string.search_no_results_body)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = if (isCompact) 118.dp else 136.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(resultsState.data, key = { it.stableKey }) { item ->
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
}
