package com.sonora.player.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sonora.player.R
import com.sonora.player.data.repository.SmartPlaylistType
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.MiniPlayerBar
import com.sonora.player.ui.screens.AlbumDetailScreen
import com.sonora.player.ui.screens.ArtistDetailScreen
import com.sonora.player.ui.screens.DailyPackScreen
import com.sonora.player.ui.screens.GenreDetailScreen
import com.sonora.player.ui.screens.GenresScreen
import com.sonora.player.ui.screens.HomeScreen
import com.sonora.player.ui.screens.InsightsScreen
import com.sonora.player.ui.screens.LibraryScreen
import com.sonora.player.ui.screens.NowPlayingScreen
import com.sonora.player.ui.screens.PlaylistDetailScreen
import com.sonora.player.ui.screens.ReelsScreen
import com.sonora.player.ui.screens.SearchScreen
import com.sonora.player.ui.screens.SettingsScreen
import com.sonora.player.ui.screens.SongsScreen
import com.sonora.player.ui.screens.WrappedScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.LocalDate

sealed class SonoraRoute(val route: String) {
    data object Home : SonoraRoute("home")
    data object Reels : SonoraRoute("reels")
    data object Songs : SonoraRoute("songs")
    data object Library : SonoraRoute("library")
    data object Genres : SonoraRoute("genres")
    data object Search : SonoraRoute("search")
    data object NowPlaying : SonoraRoute("now_playing")
    data object Insights : SonoraRoute("insights")
    data object Settings : SonoraRoute("settings")
    data object DailyPack : SonoraRoute("daily_pack")
    data object Wrapped : SonoraRoute("wrapped/{year}") {
        fun create(year: Int) = "wrapped/$year"
    }
    data object PlaylistDetail : SonoraRoute("playlist/{id}") {
        fun create(id: Long) = "playlist/$id"
    }
    data object SmartPlaylist : SonoraRoute("smart_playlist/{type}") {
        fun create(type: SmartPlaylistType) = "smart_playlist/${type.name}"
    }
    data object GenreDetail : SonoraRoute("genre/{name}") {
        fun create(name: String) = "genre/${URLEncoder.encode(name, "UTF-8")}"
    }
    data object AlbumDetail : SonoraRoute("album/{id}") {
        fun create(id: Long) = "album/$id"
    }
    data object ArtistDetail : SonoraRoute("artist/{name}") {
        fun create(name: String) = "artist/${URLEncoder.encode(name, "UTF-8")}"
    }
}

private data class BottomTab(val route: SonoraRoute, val labelRes: Int, val icon: ImageVector)

@Composable
fun SonoraAppScaffold(
    viewModel: SonoraMainViewModel,
    initialWrappedYear: Int? = null
) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val playbackState by viewModel.playbackState.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val dailyPack by viewModel.dailyPack.collectAsState()
    val todayKey = LocalDate.now().toString()

    androidx.compose.runtime.LaunchedEffect(prefs.dailyPackEnabled, prefs.lastOpenedPackDate, dailyPack.size) {
        if (initialWrappedYear == null &&
            prefs.dailyPackEnabled &&
            dailyPack.isNotEmpty() &&
            prefs.lastOpenedPackDate != todayKey &&
            currentRoute == SonoraRoute.Home.route
        ) {
            navController.navigate(SonoraRoute.DailyPack.route)
        }
    }

    val tabs = listOf(
        BottomTab(SonoraRoute.Home, R.string.nav_home, Icons.Rounded.Home),
        BottomTab(SonoraRoute.Reels, R.string.nav_reels, Icons.Rounded.SlowMotionVideo),
        BottomTab(SonoraRoute.Songs, R.string.nav_songs, Icons.Rounded.MusicNote),
        BottomTab(SonoraRoute.Library, R.string.nav_library, Icons.Rounded.LibraryMusic),
        BottomTab(SonoraRoute.Genres, R.string.nav_genres, Icons.Rounded.Category)
    )

    val topLevelRoutes = tabs.map { it.route.route }.toSet()
    val showBottomBar = currentRoute in topLevelRoutes ||
        currentRoute?.startsWith("playlist") == true ||
        currentRoute?.startsWith("smart_playlist") == true ||
        currentRoute?.startsWith("genre") == true ||
        currentRoute?.startsWith("album") == true ||
        currentRoute?.startsWith("artist") == true
    val showMiniPlayer = showBottomBar && currentRoute != SonoraRoute.Reels.route && playbackState.currentSong != null

    val startDestination = if (initialWrappedYear != null) {
        SonoraRoute.Wrapped.create(initialWrappedYear)
    } else SonoraRoute.Home.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    if (showMiniPlayer) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                            onSkipNext = { viewModel.playbackController.skipNext() },
                            onOpenNowPlaying = { navController.navigate(SonoraRoute.NowPlaying.route) },
                            nowPlayingStyle = prefs.nowPlayingStyle,
                            progressBarStyle = prefs.progressBarStyle
                        )
                    }
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 12 } },
                exitTransition = { fadeOut(tween(220)) + slideOutHorizontally(tween(220)) { -it / 16 } },
                popEnterTransition = { fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 12 } },
                popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 12 } }
            ) {
                composable(SonoraRoute.Home.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onOpenSearch = { navController.navigate(SonoraRoute.Search.route) },
                        onOpenInsights = { navController.navigate(SonoraRoute.Insights.route) },
                        onOpenSettings = { navController.navigate(SonoraRoute.Settings.route) },
                        onOpenWrapped = { navController.navigate(SonoraRoute.Wrapped.create(LocalDate.now().year)) },
                        onOpenDailyPack = { navController.navigate(SonoraRoute.DailyPack.route) },
                        onOpenAlbum = { id -> navController.navigate(SonoraRoute.AlbumDetail.create(id)) }
                    )
                }
                composable(SonoraRoute.Reels.route) {
                    ReelsScreen(
                        viewModel = viewModel,
                        onOpenNowPlaying = { navController.navigate(SonoraRoute.NowPlaying.route) }
                    )
                }
                composable(SonoraRoute.Songs.route) {
                    SongsScreen(
                        viewModel = viewModel,
                        onOpenSearch = { navController.navigate(SonoraRoute.Search.route) }
                    )
                }
                composable(SonoraRoute.Library.route) {
                    LibraryScreen(
                        viewModel = viewModel,
                        onOpenSearch = { navController.navigate(SonoraRoute.Search.route) },
                        onOpenPlaylist = { id -> navController.navigate(SonoraRoute.PlaylistDetail.create(id)) },
                        onOpenSmartPlaylist = { type -> navController.navigate(SonoraRoute.SmartPlaylist.create(type)) },
                        onOpenAlbum = { id -> navController.navigate(SonoraRoute.AlbumDetail.create(id)) },
                        onOpenArtist = { name -> navController.navigate(SonoraRoute.ArtistDetail.create(name)) }
                    )
                }
                composable(SonoraRoute.Genres.route) {
                    GenresScreen(
                        viewModel = viewModel,
                        onOpenSearch = { navController.navigate(SonoraRoute.Search.route) },
                        onOpenGenre = { name -> navController.navigate(SonoraRoute.GenreDetail.create(name)) }
                    )
                }
                composable(SonoraRoute.Search.route) {
                    SearchScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenAlbum = { id -> navController.navigate(SonoraRoute.AlbumDetail.create(id)) },
                        onOpenArtist = { name -> navController.navigate(SonoraRoute.ArtistDetail.create(name)) },
                        onOpenGenre = { name -> navController.navigate(SonoraRoute.GenreDetail.create(name)) },
                        onOpenPlaylist = { id -> navController.navigate(SonoraRoute.PlaylistDetail.create(id)) }
                    )
                }
                composable(SonoraRoute.NowPlaying.route) {
                    NowPlayingScreen(
                        viewModel = viewModel,
                        onDismiss = { navController.popBackStack() }
                    )
                }
                composable(SonoraRoute.Insights.route) {
                    InsightsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(SonoraRoute.DailyPack.route) {
                    DailyPackScreen(
                        viewModel = viewModel,
                        onFinishToHome = { navController.popBackStack() }
                    )
                }
                composable(SonoraRoute.Settings.route) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onPreviewWrapped = { yr -> navController.navigate(SonoraRoute.Wrapped.create(yr)) }
                    )
                }
                composable(
                    route = SonoraRoute.Wrapped.route,
                    arguments = listOf(navArgument("year") { type = NavType.IntType })
                ) { entry ->
                    val yr = entry.arguments?.getInt("year") ?: LocalDate.now().year
                    WrappedScreen(
                        viewModel = viewModel,
                        year = yr,
                        onClose = { navController.popBackStack() }
                    )
                }
                composable(
                    route = SonoraRoute.PlaylistDetail.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("id")
                    PlaylistDetailScreen(
                        viewModel = viewModel,
                        playlistId = id,
                        smartType = null,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = SonoraRoute.SmartPlaylist.route,
                    arguments = listOf(navArgument("type") { type = NavType.StringType })
                ) { entry ->
                    val typeName = entry.arguments?.getString("type")
                    val type = typeName?.let { runCatching { SmartPlaylistType.valueOf(it) }.getOrNull() }
                    PlaylistDetailScreen(
                        viewModel = viewModel,
                        playlistId = null,
                        smartType = type,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = SonoraRoute.GenreDetail.route,
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { entry ->
                    val raw = entry.arguments?.getString("name") ?: ""
                    val decoded = URLDecoder.decode(raw, "UTF-8")
                    GenreDetailScreen(
                        viewModel = viewModel,
                        genreName = decoded,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = SonoraRoute.AlbumDetail.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    AlbumDetailScreen(
                        viewModel = viewModel,
                        albumId = id,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = SonoraRoute.ArtistDetail.route,
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { entry ->
                    val raw = entry.arguments?.getString("name") ?: ""
                    val decoded = URLDecoder.decode(raw, "UTF-8")
                    ArtistDetailScreen(
                        viewModel = viewModel,
                        artistName = decoded,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
