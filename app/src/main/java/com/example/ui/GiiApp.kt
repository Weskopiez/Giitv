package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.di.ServiceLocator
import com.example.domain.LibraryCategory
import com.example.domain.MediaType
import com.example.ui.components.AmbientBackdrop
import com.example.ui.components.ConfirmationToastPill
import com.example.ui.components.GiiCompactBottomBar
import com.example.ui.components.GiiDestination
import com.example.ui.components.GiiSidebar
import com.example.ui.components.GiiTopBar
import com.example.ui.components.PlayerOverlay
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfilePickerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.GiiInkSurface
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.TvDimens
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.DetailViewModel
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.LibraryViewModel
import com.example.ui.viewmodel.SearchViewModel

private const val ROUTE_DETAIL = "detail/{mediaType}/{mediaId}"

private fun detailRoute(type: MediaType, id: Int): String = "detail/${type.wireValue}/$id"

@Composable
fun GiiApp(
    appViewModel: AppViewModel = viewModel(
        factory = AppViewModel.factory(ServiceLocator.repository, ServiceLocator.favouritesStore)
    )
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val activeProfile by appViewModel.activeProfile.collectAsStateWithLifecycle()
    val isLoggedOut by appViewModel.isLoggedOut.collectAsStateWithLifecycle()
    val favouriteKeys by appViewModel.favouriteKeys.collectAsStateWithLifecycle()
    val favouriteItems by appViewModel.favouriteItems.collectAsStateWithLifecycle()
    val ambientItem by appViewModel.ambientBackdropItem.collectAsStateWithLifecycle()
    val activePlayerItem by appViewModel.activePlayerItem.collectAsStateWithLifecycle()
    val toastMessage by appViewModel.toastMessage.collectAsStateWithLifecycle()
    val notifications by appViewModel.notifications.collectAsStateWithLifecycle()

    val navigateToTab: (GiiDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openDetail: (MediaType, Int) -> Unit = { type, id ->
        navController.navigate(detailRoute(type, id)) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < 720.dp
        val shellInset = if (isCompact) 0.dp else TvDimens.ShellInset
        val shellRadius = if (isCompact) 0.dp else TvDimens.ShellRadius
        val shellShape = RoundedCornerShape(shellRadius)

        // Blurred periwinkle ambient field behind the floating ink surface
        AmbientBackdrop(mediaItem = ambientItem)

        // Main floating rounded ink surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCompact) {
                        Modifier
                    } else {
                        Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(shellInset)
                            .shadow(
                                elevation = 24.dp,
                                shape = shellShape,
                                ambientColor = GiiPeriwinkle.copy(alpha = 0.25f),
                                spotColor = GiiPeriwinkle.copy(alpha = 0.25f)
                            )
                            .border(BorderStroke(1.dp, GiiStrokeSubtle), shellShape)
                    }
                )
                .clip(shellShape)
                .background(GiiInkSurface)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (!isCompact) {
                    GiiSidebar(
                        currentRoute = currentRoute,
                        activeProfile = activeProfile,
                        favouritesCount = favouriteKeys.size,
                        onNavigate = navigateToTab,
                        onSwitchProfileClick = { appViewModel.logOut() },
                        onLogOutClick = { appViewModel.logOut() }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .then(
                            if (isCompact) Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            else Modifier
                        )
                ) {
                    GiiTopBar(
                        profile = activeProfile,
                        isDemoMode = appViewModel.isDemoMode,
                        isCompact = isCompact,
                        notifications = notifications,
                        onSearchClick = { navigateToTab(GiiDestination.SEARCH) },
                        onProfileClick = { appViewModel.logOut() },
                        onNotificationTargetClick = openDetail
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = GiiDestination.HOME.route,
                            enterTransition = { fadeIn(tween(220)) },
                            exitTransition = { fadeOut(tween(180)) }
                        ) {
                            composable(GiiDestination.HOME.route) {
                                val vm: HomeViewModel = viewModel(
                                    factory = HomeViewModel.factory(ServiceLocator.repository)
                                )
                                val state by vm.state.collectAsStateWithLifecycle()
                                HomeScreen(
                                    state = state,
                                    favouriteKeys = favouriteKeys,
                                    isCompact = isCompact,
                                    onRetry = { vm.load() },
                                    onAmbientItemChange = { appViewModel.updateAmbientBackdrop(it) },
                                    onTrendingLoaded = { appViewModel.updateNotificationsFromTrending(it) },
                                    onPlayClick = { appViewModel.openPlayer(it) },
                                    onToggleFavourite = { appViewModel.toggleFavourite(it) },
                                    onOpenDetail = { openDetail(it.mediaType, it.id) },
                                    onSeeAllMovies = { navigateToTab(GiiDestination.MOVIES) },
                                    onSeeAllSeries = { navigateToTab(GiiDestination.SERIES) }
                                )
                            }

                            composable(GiiDestination.MOVIES.route) {
                                val vm: LibraryViewModel = viewModel(
                                    key = "library_movies",
                                    factory = LibraryViewModel.factory(
                                        ServiceLocator.repository,
                                        LibraryCategory.MOVIES
                                    )
                                )
                                val state by vm.state.collectAsStateWithLifecycle()
                                val filter by vm.selectedFilter.collectAsStateWithLifecycle()
                                LibraryScreen(
                                    category = LibraryCategory.MOVIES,
                                    selectedFilter = filter,
                                    availableFilters = vm.availableFilters,
                                    state = state,
                                    favouriteKeys = favouriteKeys,
                                    isCompact = isCompact,
                                    onSelectFilter = { vm.selectFilter(it) },
                                    onRetry = { vm.retry() },
                                    onOpenDetail = { openDetail(it.mediaType, it.id) },
                                    onAmbientItemChange = { appViewModel.updateAmbientBackdrop(it) }
                                )
                            }

                            composable(GiiDestination.SERIES.route) {
                                val vm: LibraryViewModel = viewModel(
                                    key = "library_series",
                                    factory = LibraryViewModel.factory(
                                        ServiceLocator.repository,
                                        LibraryCategory.SERIES
                                    )
                                )
                                val state by vm.state.collectAsStateWithLifecycle()
                                val filter by vm.selectedFilter.collectAsStateWithLifecycle()
                                LibraryScreen(
                                    category = LibraryCategory.SERIES,
                                    selectedFilter = filter,
                                    availableFilters = vm.availableFilters,
                                    state = state,
                                    favouriteKeys = favouriteKeys,
                                    isCompact = isCompact,
                                    onSelectFilter = { vm.selectFilter(it) },
                                    onRetry = { vm.retry() },
                                    onOpenDetail = { openDetail(it.mediaType, it.id) },
                                    onAmbientItemChange = { appViewModel.updateAmbientBackdrop(it) }
                                )
                            }

                            composable(GiiDestination.FAVOURITES.route) {
                                FavouritesScreen(
                                    activeProfile = activeProfile,
                                    items = favouriteItems,
                                    favouriteKeys = favouriteKeys,
                                    isCompact = isCompact,
                                    onOpenDetail = { openDetail(it.mediaType, it.id) },
                                    onAmbientItemChange = { appViewModel.updateAmbientBackdrop(it) },
                                    onExploreHome = { navigateToTab(GiiDestination.HOME) }
                                )
                            }

                            composable(GiiDestination.SEARCH.route) {
                                val vm: SearchViewModel = viewModel(
                                    factory = SearchViewModel.factory(ServiceLocator.repository)
                                )
                                val query by vm.query.collectAsStateWithLifecycle()
                                val results by vm.results.collectAsStateWithLifecycle()
                                SearchScreen(
                                    query = query,
                                    suggestions = vm.suggestions,
                                    resultsState = results,
                                    favouriteKeys = favouriteKeys,
                                    isCompact = isCompact,
                                    onQueryChange = { vm.updateQuery(it) },
                                    onSuggestionClick = { vm.submitSuggestion(it) },
                                    onRetry = { vm.retry() },
                                    onOpenDetail = { openDetail(it.mediaType, it.id) },
                                    onAmbientItemChange = { appViewModel.updateAmbientBackdrop(it) }
                                )
                            }

                            composable(
                                route = ROUTE_DETAIL,
                                arguments = listOf(
                                    navArgument("mediaType") { type = NavType.StringType },
                                    navArgument("mediaId") { type = NavType.IntType }
                                )
                            ) { entry ->
                                val typeArg = MediaType.fromWire(entry.arguments?.getString("mediaType"))
                                val idArg = entry.arguments?.getInt("mediaId") ?: 0
                                val vm: DetailViewModel = viewModel(
                                    key = "detail_${typeArg.wireValue}_$idArg",
                                    factory = DetailViewModel.factory(
                                        ServiceLocator.repository,
                                        typeArg,
                                        idArg
                                    )
                                )
                                val state by vm.state.collectAsStateWithLifecycle()
                                DetailScreen(
                                    state = state,
                                    favouriteKeys = favouriteKeys,
                                    isCompact = isCompact,
                                    onBack = { navController.popBackStack() },
                                    onRetry = { vm.load() },
                                    onPlayClick = { appViewModel.openPlayer(it) },
                                    onToggleFavourite = { appViewModel.toggleFavourite(it) },
                                    onOpenSimilar = { openDetail(it.mediaType, it.id) },
                                    onAmbientItemChange = { appViewModel.updateAmbientBackdrop(it) }
                                )
                            }
                        }
                    }

                    if (isCompact) {
                        GiiCompactBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = navigateToTab
                        )
                    }
                }
            }

            // Confirmation toast pill
            ConfirmationToastPill(
                message = toastMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isCompact) 78.dp else 24.dp)
            )
        }

        // Log Out / Profile Picker gate
        AnimatedVisibility(
            visible = isLoggedOut,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(200))
        ) {
            ProfilePickerScreen(
                activeProfile = activeProfile,
                onSelectProfile = { appViewModel.selectProfile(it) }
            )
        }

        // Fullscreen Media3-ready playback overlay
        AnimatedVisibility(
            visible = activePlayerItem != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180))
        ) {
            activePlayerItem?.let { item ->
                PlayerOverlay(
                    item = item,
                    onClose = { appViewModel.closePlayer() }
                )
            }
        }
    }
}
