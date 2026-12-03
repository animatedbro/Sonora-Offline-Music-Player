package com.sonora.player.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sonora.player.data.preferences.BottomNavStyle
import com.sonora.player.data.preferences.ScreenTransitionStyle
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
import com.sonora.player.ui.screens.IntroRouletteScreen
import com.sonora.player.ui.screens.MiniWrappedScreen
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
    data object MiniWrapped : SonoraRoute("mini_wrapped")
    data object IntroRoulette : SonoraRoute("intro_roulette")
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
                            progressBarStyle = prefs.progressBarStyle,
                            miniPlayerArch = prefs.miniPlayerArch,
                            visualizerStyle = prefs.visualizerStyle
                        )
                    }
                    SonoraStyledBottomBar(
                        style = prefs.bottomNavStyle,
                        tabs = tabs,
                        currentRoute = currentRoute,
                        onSelectTab = { routeStr ->
                            navController.navigate(routeStr) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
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
                enterTransition = {
                    when (prefs.screenTransitionStyle) {
                        ScreenTransitionStyle.GENTLE_FADE -> fadeIn(tween(340))
                        ScreenTransitionStyle.BOUNCY_POP_ZOOM -> fadeIn(tween(240)) + scaleIn(tween(260), initialScale = 0.90f)
                        ScreenTransitionStyle.DIAGONAL_SLASH_WIPE -> slideInHorizontally(tween(220)) { it } + fadeIn(tween(180))
                        ScreenTransitionStyle.VERTICAL_CURTAIN -> slideInVertically(tween(280)) { it / 3 } + fadeIn(tween(220))
                        else -> fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 12 }
                    }
                },
                exitTransition = {
                    when (prefs.screenTransitionStyle) {
                        ScreenTransitionStyle.GENTLE_FADE -> fadeOut(tween(280))
                        ScreenTransitionStyle.BOUNCY_POP_ZOOM -> fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.94f)
                        ScreenTransitionStyle.DIAGONAL_SLASH_WIPE -> slideOutHorizontally(tween(220)) { -it / 3 } + fadeOut(tween(180))
                        ScreenTransitionStyle.VERTICAL_CURTAIN -> fadeOut(tween(200))
                        else -> fadeOut(tween(220)) + slideOutHorizontally(tween(220)) { -it / 16 }
                    }
                },
                popEnterTransition = {
                    when (prefs.screenTransitionStyle) {
                        ScreenTransitionStyle.GENTLE_FADE -> fadeIn(tween(300))
                        ScreenTransitionStyle.BOUNCY_POP_ZOOM -> fadeIn(tween(220)) + scaleIn(tween(240), initialScale = 0.94f)
                        else -> fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 12 }
                    }
                },
                popExitTransition = {
                    when (prefs.screenTransitionStyle) {
                        ScreenTransitionStyle.GENTLE_FADE -> fadeOut(tween(260))
                        ScreenTransitionStyle.VERTICAL_CURTAIN -> slideOutVertically(tween(260)) { it / 3 } + fadeOut(tween(200))
                        else -> fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 12 }
                    }
                }
            ) {
                composable(SonoraRoute.Home.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onOpenSearch = { navController.navigate(SonoraRoute.Search.route) },
                        onOpenInsights = { navController.navigate(SonoraRoute.Insights.route) },
                        onOpenSettings = { navController.navigate(SonoraRoute.Settings.route) },
                        onOpenWrapped = { navController.navigate(SonoraRoute.Wrapped.create(LocalDate.now().year)) },
                        onOpenDailyPack = { navController.navigate(SonoraRoute.DailyPack.route) },
                        onOpenAlbum = { id -> navController.navigate(SonoraRoute.AlbumDetail.create(id)) },
                        onOpenMiniWrapped = { navController.navigate(SonoraRoute.MiniWrapped.route) },
                        onOpenIntroRoulette = { navController.navigate(SonoraRoute.IntroRoulette.route) }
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
                        onOpenMiniWrapped = { navController.navigate(SonoraRoute.MiniWrapped.route) },
                        onOpenIntroRoulette = { navController.navigate(SonoraRoute.IntroRoulette.route) },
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
                        onOpenMiniWrapped = { navController.navigate(SonoraRoute.MiniWrapped.route) },
                        onOpenIntroRoulette = { navController.navigate(SonoraRoute.IntroRoulette.route) },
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
                composable(SonoraRoute.MiniWrapped.route) {
                    MiniWrappedScreen(viewModel = viewModel, onClose = { navController.popBackStack() })
                }
                composable(SonoraRoute.IntroRoulette.route) {
                    IntroRouletteScreen(viewModel = viewModel, onClose = { navController.popBackStack() })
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


@Composable
private fun SonoraStyledBottomBar(
    style: BottomNavStyle,
    tabs: List<BottomTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface

    when (style) {
        BottomNavStyle.DEFAULT -> {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab.route.route) },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes)) }
                    )
                }
            }
        }
        BottomNavStyle.FLOATING_CAPSULE -> {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, primary.copy(alpha = 0.35f)),
                tonalElevation = 10.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route.route
                        val iconScale by animateFloatAsState(if (selected) 1.18f else 1.0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "navPop")
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onSelectTab(tab.route.route) }.padding(horizontal = 8.dp)
                        ) {
                            Icon(tab.icon, contentDescription = stringResource(tab.labelRes), tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.scale(iconScale))
                            if (selected) {
                                Spacer(Modifier.height(3.dp))
                                Box(modifier = Modifier.size(6.dp).background(primary, CircleShape))
                            }
                        }
                    }
                }
            }
        }
        BottomNavStyle.SHARP_EDITORIAL_RAIL -> {
            Column(modifier = Modifier.fillMaxWidth().background(surface)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route.route
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onSelectTab(tab.route.route) }.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                stringResource(tab.labelRes).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Serif,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(modifier = Modifier.width(24.dp).height(2.dp).background(if (selected) primary else Color.Transparent))
                        }
                    }
                }
            }
        }
        BottomNavStyle.BUBBLY_POP_DOCK -> {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route.route
                        Surface(
                            onClick = { onSelectTab(tab.route.route) },
                            shape = CircleShape,
                            color = if (selected) primary else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = if (selected) 14.dp else 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(tab.icon, contentDescription = stringResource(tab.labelRes), tint = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                                if (selected) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(tab.labelRes), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
        BottomNavStyle.SKEWED_HUD_BAR -> {
            val slant = GenericShape { sz, _ ->
                moveTo(14f, 0f); lineTo(sz.width, 0f); lineTo(sz.width - 14f, sz.height); lineTo(0f, sz.height); close()
            }
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF0A0B10)).padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route.route
                    Surface(
                        onClick = { onSelectTab(tab.route.route) },
                        shape = slant,
                        color = if (selected) primary else Color.White.copy(alpha = 0.08f)
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = if (selected) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp).size(20.dp)
                        )
                    }
                }
            }
        }
        BottomNavStyle.MINIMAL_DOT_STRIP -> {
            Row(
                modifier = Modifier.fillMaxWidth().background(surface).padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route.route
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onSelectTab(tab.route.route) }.padding(8.dp)
                    ) {
                        Icon(tab.icon, contentDescription = stringResource(tab.labelRes), tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        if (selected) {
                            Spacer(Modifier.height(4.dp))
                            Box(modifier = Modifier.size(width = 14.dp, height = 3.dp).background(primary, CircleShape))
                        }
                    }
                }
            }
        }
    }
}
