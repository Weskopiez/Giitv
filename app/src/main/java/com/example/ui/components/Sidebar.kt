package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.Profile
import com.example.domain.ProfileAccent
import com.example.ui.theme.GiiCardElevated
import com.example.ui.theme.GiiCoral
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPeriwinkleDeep
import com.example.ui.theme.GiiRailSurface
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextMuted
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.theme.GiiViolet
import com.example.ui.theme.TvDimens
import com.example.ui.tvFocusable

enum class GiiDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        route = "home",
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    MOVIES(
        route = "movies",
        labelRes = R.string.nav_movies,
        selectedIcon = Icons.Filled.Movie,
        unselectedIcon = Icons.Outlined.Movie,
        testTag = "nav_movies"
    ),
    SERIES(
        route = "series",
        labelRes = R.string.nav_series,
        selectedIcon = Icons.Filled.Tv,
        unselectedIcon = Icons.Outlined.Tv,
        testTag = "nav_series"
    ),
    FAVOURITES(
        route = "favourites",
        labelRes = R.string.nav_favourites,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favourites"
    ),
    SEARCH(
        route = "search",
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    )
}

@Composable
fun GiiBrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 32.dp else 38.dp)
                .clip(RoundedCornerShape(if (compact) 10.dp else 12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(GiiPeriwinkle, GiiViolet, GiiPeriwinkleDeep)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (compact) 20.dp else 24.dp)
            )
        }
        Spacer(modifier = Modifier.width(if (compact) 8.dp else 12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(R.string.brand_wordmark),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (compact) 19.sp else 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = GiiTextPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.brand_wordmark_suffix),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (compact) 12.sp else 13.sp,
                    letterSpacing = 1.6.sp
                ),
                color = GiiPeriwinkle,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
fun ProfileAvatar(
    profile: Profile,
    sizeDp: Int = 36,
    modifier: Modifier = Modifier
) {
    val gradient = when (profile.accent) {
        ProfileAccent.PERIWINKLE -> listOf(GiiPeriwinkle, GiiPeriwinkleDeep)
        ProfileAccent.CORAL -> listOf(GiiCoral, Color(0xFFC94B61))
    }
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(gradient))
            .border(1.5.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = profile.initials,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = (sizeDp * 0.42f).sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )
    }
}

@Composable
fun GiiSidebar(
    currentRoute: String?,
    activeProfile: Profile,
    favouritesCount: Int,
    onNavigate: (GiiDestination) -> Unit,
    onSwitchProfileClick: () -> Unit,
    onLogOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(TvDimens.SidebarWidth)
            .fillMaxHeight()
            .background(GiiRailSurface)
            .padding(horizontal = 16.dp, vertical = 22.dp)
    ) {
        GiiBrandMark(modifier = Modifier.padding(horizontal = 8.dp))

        Spacer(modifier = Modifier.height(26.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GiiDestination.entries.forEach { dest ->
                val selected = currentRoute == dest.route
                SidebarNavItem(
                    destination = dest,
                    selected = selected,
                    badgeCount = if (dest == GiiDestination.FAVOURITES) favouritesCount else 0,
                    onClick = { onNavigate(dest) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider(
            color = GiiStrokeSubtle,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Active profile card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusable(
                    shape = RoundedCornerShape(16.dp),
                    scaleOnFocus = 1.04f,
                    ringWidth = 2.dp,
                    unfocusedBorder = BorderStroke(1.dp, GiiStrokeSubtle),
                    onClick = onSwitchProfileClick
                )
                .background(GiiCardElevated.copy(alpha = 0.6f))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("sidebar_profile_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileAvatar(profile = activeProfile, sizeDp = 36)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeProfile.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = GiiTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.profile_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = GiiTextMuted,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Log Out pinned to bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .tvFocusable(
                    shape = RoundedCornerShape(14.dp),
                    scaleOnFocus = 1.04f,
                    ringWidth = 2.dp,
                    onClick = onLogOutClick
                )
                .padding(horizontal = 12.dp)
                .testTag("sidebar_logout_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = stringResource(R.string.nav_log_out),
                tint = GiiTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.nav_log_out),
                style = MaterialTheme.typography.labelLarge,
                color = GiiTextSecondary
            )
        }
    }
}

@Composable
private fun SidebarNavItem(
    destination: GiiDestination,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) GiiPeriwinkle.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = tween(160),
        label = "nav_item_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) GiiTextPrimary else GiiTextSecondary,
        animationSpec = tween(160),
        label = "nav_item_tint"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .tvFocusable(
                shape = RoundedCornerShape(14.dp),
                scaleOnFocus = 1.05f,
                ringWidth = 2.dp,
                onClick = onClick
            )
            .background(bgColor)
            .padding(end = 12.dp)
            .testTag(destination.testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Active accent tick
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(if (selected) 24.dp else 0.dp)
                .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                .background(if (selected) GiiPeriwinkle else Color.Transparent)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
            contentDescription = stringResource(destination.labelRes),
            tint = if (selected) GiiPeriwinkle else contentColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(destination.labelRes),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = contentColor,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(GiiPeriwinkle.copy(alpha = 0.22f))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = GiiPeriwinkle
                )
            }
        }
    }
}

/**
 * Compact bottom navigation bar for narrow handheld portrait screens so the app stays
 * ergonomic across both 10-foot TV / landscape tablets and mobile streaming emulators.
 */
@Composable
fun GiiCompactBottomBar(
    currentRoute: String?,
    onNavigate: (GiiDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(GiiRailSurface.copy(alpha = 0.96f))
            .border(width = 1.dp, color = GiiStrokeSubtle)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GiiDestination.entries.forEach { dest ->
            val selected = currentRoute == dest.route
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .tvFocusable(
                        shape = RoundedCornerShape(14.dp),
                        scaleOnFocus = 1.05f,
                        ringWidth = 2.dp,
                        onClick = { onNavigate(dest) }
                    )
                    .background(if (selected) GiiPeriwinkle.copy(alpha = 0.16f) else Color.Transparent)
                    .testTag("bottom_${dest.testTag}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                    tint = if (selected) GiiPeriwinkle else GiiTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) GiiTextPrimary else GiiTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
