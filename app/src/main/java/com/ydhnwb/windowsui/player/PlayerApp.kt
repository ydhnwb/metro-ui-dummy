package com.ydhnwb.windowsui.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay

@Composable
fun PlayerApp() {
    val player = remember { PlayerState() }
    // A tiny back stack; the last entry is the page on screen.
    var stack by rememberSaveable { mutableStateOf(arrayListOf(COLLECTION)) }
    val screen = stack.last()
    var query by rememberSaveable { mutableStateOf("") }
    // Keeps each page's pivot and scroll position while another page is showing.
    val pages = rememberSaveableStateHolder()

    fun open(page: String) {
        // Going to a page that is already in the stack returns to it instead of stacking a copy.
        val at = stack.indexOf(page)
        stack = ArrayList(if (at >= 0) stack.take(at + 1) else stack + page)
    }

    fun back() {
        pages.removeState(screen)
        stack = ArrayList(stack.dropLast(1))
    }

    fun play(song: Song) {
        player.play(song)
        open(NOW_PLAYING)
    }

    fun openArtist(name: String) = open(ARTIST + name)

    LaunchedEffect(player.playing) {
        while (player.playing) {
            delay(1000)
            player.tick()
        }
    }
    BackHandler(enabled = stack.size > 1) { back() }

    // "Turnstile" page transition: the new page swings in from its left edge.
    val turn = remember { Animatable(0f) }
    LaunchedEffect(screen) {
        turn.snapTo(1f)
        turn.animateTo(0f, tween(350, easing = FastOutSlowInEasing))
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Metro.Background)
            .systemBarsPadding(),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    rotationY = -70f * turn.value
                    alpha = 1f - turn.value
                },
        ) {
            pages.SaveableStateProvider(screen) {
                when (screen) {
                    COLLECTION -> CollectionScreen(
                        player,
                        onOpenNowPlaying = { open(NOW_PLAYING) },
                        onOpenSearch = {
                            query = ""
                            pages.removeState(SEARCH)
                            open(SEARCH)
                        },
                        onOpenArtist = ::openArtist,
                    )
                    SEARCH -> SearchScreen(
                        query,
                        onQueryChange = { query = it },
                        onPick = ::play,
                        onOpenArtist = ::openArtist,
                    )
                    NOW_PLAYING -> NowPlayingScreen(player, onBack = { open(COLLECTION) }, onOpenArtist = ::openArtist)
                    else -> ArtistScreen(screen.removePrefix(ARTIST), player, onPlay = ::play)
                }
            }
        }
    }
}

private const val COLLECTION = "collection"
private const val SEARCH = "search"
private const val NOW_PLAYING = "now-playing"
private const val ARTIST = "artist:"

@Preview
@Composable
private fun PlayerAppPreview() {
    PlayerApp()
}
