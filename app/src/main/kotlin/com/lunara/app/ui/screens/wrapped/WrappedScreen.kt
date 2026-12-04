/**
 * Ankit Khatri KC (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0
 */

package com.lunara.app.ui.screens.wrapped

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lunara.app.LocalNavController
import com.lunara.app.R
import com.lunara.app.ui.component.LocalBottomSheetPageState
import com.lunara.app.ui.menu.ShareStorySheet
import com.lunara.app.ui.screens.wrapped.WrappedConstants
import com.lunara.app.ui.screens.wrapped.LocalWrappedManager
import com.lunara.app.utils.ShareLinks
import com.lunara.app.utils.ShareStoryImage
import com.lunara.app.ui.screens.wrapped.WrappedScreenType
import com.lunara.app.ui.screens.wrapped.WrappedState
import com.lunara.app.ui.screens.wrapped.pages.ConclusionPage
import com.lunara.app.ui.screens.wrapped.pages.WrappedIntro
import com.lunara.app.ui.screens.wrapped.pages.WrappedMinutesScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedMinutesTease
import com.lunara.app.ui.screens.wrapped.pages.WrappedTop5AlbumsScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTop5ArtistsScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTop5SongsScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTopAlbumScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTopArtistScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTopSongScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTotalAlbumsScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTotalArtistsScreen
import com.lunara.app.ui.screens.wrapped.pages.WrappedTotalSongsScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private enum class WrappedShareKind {
    Minutes,
    TopSongs,
    TopArtists,
}

sealed class WrappedScreenType {
    object Welcome : WrappedScreenType()

    object MinutesTease : WrappedScreenType()

    object MinutesReveal : WrappedScreenType()

    object TotalSongs : WrappedScreenType()

    object TopSongReveal : WrappedScreenType()

    object Top5Songs : WrappedScreenType()

    object TotalAlbums : WrappedScreenType()

    object TopAlbumReveal : WrappedScreenType()

    object Top5Albums : WrappedScreenType()

    object TotalArtists : WrappedScreenType()

    object TopArtistReveal : WrappedScreenType()

    object Top5Artists : WrappedScreenType()

    object Conclusion : WrappedScreenType()
}

@Composable
fun WrappedScreen() {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val manager = remember { provideWrappedManager(context) }

    CompositionLocalProvider(LocalWrappedManager provides manager) {
        WrappedScreenContent()
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WrappedScreenContent() {
    val navController = LocalNavController.current
    val onClose: () -> Unit = {
        navController.previousBackStackEntry?.savedStateHandle?.set("wrapped_seen", true)
        navController.popBackStack()
    }
    BackHandler(onBack = onClose)

    val messagePairSaver =
        Saver<MessagePair, List<Any>>(
            save = { listOf(it.range.first, it.range.last, it.tease, it.reveal) },
            restore = {
                MessagePair(
                    range = (it[0] as Long)..(it[1] as Long),
                    tease = it[2] as String,
                    reveal = it[3] as String,
                )
            },
        )
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val manager = LocalWrappedManager.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    val audioService = remember { WrappedAudioService(view.context) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        val window = (view.context as android.app.Activity).window
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.hide(WindowInsetsCompat.Type.systemBars())

        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> {
                        audioService.pause()
                    }

                    Lifecycle.Event.ON_RESUME -> {
                        audioService.resume()
                    }

                    else -> {}
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioService.release()
        }
    }

    val screens =
        remember {
            listOf(
                WrappedScreenType.Welcome,
                WrappedScreenType.MinutesTease,
                WrappedScreenType.MinutesReveal,
                WrappedScreenType.TotalSongs,
                WrappedScreenType.TopSongReveal,
                WrappedScreenType.Top5Songs,
                WrappedScreenType.TotalAlbums,
                WrappedScreenType.TopAlbumReveal,
                WrappedScreenType.Top5Albums,
                WrappedScreenType.TotalArtists,
                WrappedScreenType.TopArtistReveal,
                WrappedScreenType.Top5Artists,
                WrappedScreenType.Conclusion,
            )
        }
    val pagerState = rememberPagerState(pageCount = { screens.size })
    val state by manager.state.collectAsStateWithLifecycle()
    val isMuted by audioService.isMuted.collectAsStateWithLifecycle()
    val shareKind =
        when (screens.getOrNull(pagerState.currentPage)) {
            WrappedScreenType.MinutesReveal -> WrappedShareKind.Minutes
            WrappedScreenType.Top5Songs -> WrappedShareKind.TopSongs
            WrappedScreenType.Top5Artists -> WrappedShareKind.TopArtists
            else -> null
        }
    val messagePair =
        rememberSaveable(state.totalMinutes, saver = messagePairSaver) {
            WrappedRepository.getMessage(state.totalMinutes)
        }

    LaunchedEffect(Unit, state.period) {
        manager.prepare(state.period)
    }

    LaunchedEffect(pagerState, state.trackMap) {
        if (state.trackMap.isEmpty()) return@LaunchedEffect

        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { page ->
            val screen = screens.getOrNull(page)
            audioService.playTrack(state.trackMap[screen])
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(painterResource(R.drawable.arrow_back), stringResource(R.string.back_button_desc), tint = Color.White)
                    }
                },
                actions = {
                    if (state.isDataReady && shareKind != null) {
                        IconButton(
                            onClick = {
                                val topSong = state.topSongs.firstOrNull()
                                val topArtist = state.topArtists.firstOrNull()
                                when (shareKind) {
                                    WrappedShareKind.Minutes -> bottomSheetPageState.show {
                                        ShareStorySheet(
                                            coverArtUrl = topSong?.thumbnailUrl,
                                            title = "${state.totalMinutes} minutes listened",
                                            artist = "My year in music",
                                            link = topSong?.let { ShareLinks.song(it.id) } ?: ShareLinks.SITE,
                                            kindLabel = "LUNARA WRAPPED ${WrappedConstants.year()} · MINUTES",
                                            useWrappedTypography = true,
                                        )
                                    }
                                    WrappedShareKind.TopSongs -> topSong?.let { song ->
                                        bottomSheetPageState.show {
                                            ShareStorySheet(
                                                coverArtUrl = song.thumbnailUrl,
                                                title = "Top Songs",
                                                artist = "",
                                                link = ShareLinks.song(song.id),
                                                kindLabel = "YOUR TOP SONGS",
                                                useWrappedTypography = true,
                                                wrappedEntries = state.topSongs.take(5).map { top ->
                                                    ShareStoryImage.Entry(
                                                        title = top.title,
                                                        subtitle = top.artists.joinToString(", ") { it.name }.ifBlank { top.artistName.orEmpty() },
                                                        coverArtUrl = top.thumbnailUrl,
                                                    )
                                                },
                                                wrappedFooterLabel = "Lunara Wrapped ${WrappedConstants.year()}",
                                            )
                                        }
                                    }
                                    WrappedShareKind.TopArtists -> topArtist?.let { artist ->
                                        bottomSheetPageState.show {
                                            ShareStorySheet(
                                                coverArtUrl = artist.artist.thumbnailUrl,
                                                title = "Top Artists",
                                                artist = "",
                                                link = ShareLinks.artist(artist.artist.id),
                                                kindLabel = "YOUR TOP ARTISTS",
                                                useWrappedTypography = true,
                                                wrappedEntries = state.topArtists.take(5).map { top ->
                                                    ShareStoryImage.Entry(
                                                        title = top.artist.name,
                                                        subtitle = "${((top.timeListened ?: 0) / 60000).coerceAtLeast(0)} minutes listened",
                                                        coverArtUrl = top.artist.thumbnailUrl,
                                                    )
                                                },
                                                wrappedFooterLabel = "Lunara Wrapped ${WrappedConstants.year()}",
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.share),
                                contentDescription = stringResource(R.string.wrapped_story_share),
                                tint = Color(0xFF14251C),
                            )
                        }
                    }
                    IconButton(onClick = { audioService.toggleMute() }) {
                        val icon = if (isMuted) R.drawable.volume_off else R.drawable.volume_up
                        Icon(painterResource(icon), "Mute", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        containerColor = Color.Black,
    ) { paddingValues ->
        VerticalPager(
            state = pagerState,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) { page ->
            when (screens[page]) {
                is WrappedScreenType.Welcome -> {
                    val introTrackId = state.trackMap[WrappedScreenType.Welcome]
                    val introTrack = state.topSongs.firstOrNull { it.id == introTrackId }
                    WrappedIntro(
                        onNext = { scope.launch { pagerState.animateScrollToPage(page = 1) } },
                        introTrack = introTrack,
                    )
                }

                is WrappedScreenType.MinutesTease -> {
                    WrappedMinutesTease(
                        messagePair = messagePair,
                        onNavigateForward = { scope.launch { pagerState.animateScrollToPage(page = 2) } },
                        isDataReady = state.isDataReady,
                    )
                }

                is WrappedScreenType.MinutesReveal -> {
                    WrappedMinutesScreen(
                        messagePair = messagePair,
                        totalMinutes = state.totalMinutes,
                        listeningAgeYears = state.listeningAgeYears,
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.MinutesReveal),
                    )
                }

                is WrappedScreenType.TotalSongs -> {
                    WrappedTotalSongsScreen(
                        uniqueSongCount = state.uniqueSongCount,
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.TotalSongs),
                    )
                }

                is WrappedScreenType.TopSongReveal -> {
                    WrappedTopSongScreen(
                        topSong = state.topSongs.firstOrNull(),
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.TopSongReveal),
                    )
                }

                is WrappedScreenType.Top5Songs -> {
                    WrappedTop5SongsScreen(
                        topSongs = state.topSongs.take(5),
                    )
                }

                is WrappedScreenType.TotalAlbums -> {
                    WrappedTotalAlbumsScreen(
                        uniqueAlbumCount = state.totalAlbums,
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.TotalAlbums),
                    )
                }

                is WrappedScreenType.TopAlbumReveal -> {
                    WrappedTopAlbumScreen(
                        topAlbum = state.topAlbum,
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.TopAlbumReveal),
                    )
                }

                is WrappedScreenType.Top5Albums -> {
                    WrappedTop5AlbumsScreen(
                        topAlbums = state.top5Albums,
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.Top5Albums),
                    )
                }

                is WrappedScreenType.TotalArtists -> {
                    WrappedTotalArtistsScreen(
                        uniqueArtistCount = state.uniqueArtistCount,
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.TotalArtists),
                    )
                }

                is WrappedScreenType.TopArtistReveal -> {
                    WrappedTopArtistScreen(
                        topArtist = state.topArtists.firstOrNull(),
                        isVisible = pagerState.currentPage == screens.indexOf(WrappedScreenType.TopArtistReveal),
                    )
                }

                is WrappedScreenType.Top5Artists -> {
                    WrappedTop5ArtistsScreen(
                        topArtists = state.topArtists,
                    )
                }

                is WrappedScreenType.Conclusion -> {
                    ConclusionPage(onClose = onClose)
                }
            }
        }
    }
}
