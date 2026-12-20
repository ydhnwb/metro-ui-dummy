package com.ydhnwb.windowsui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val pivots = listOf("mixes", "songs", "albums", "artists")

@Composable
fun CollectionScreen(player: PlayerState, onOpenNowPlaying: () -> Unit, onOpenSearch: () -> Unit, onOpenArtist: (String) -> Unit) {
    val pager = rememberPagerState { pivots.size }
    val play: (Song) -> Unit = {
        player.play(it)
        onOpenNowPlaying()
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically,
        ) {
            MetroText("MUSIC", size = 15.sp, weight = FontWeight.SemiBold)
            CircleButton(Glyph.Search, onOpenSearch, diameter = 40.dp)
        }
        PivotHeader(pager, pivots)
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            when (page) {
                0 -> Mixes(onPick = { play(player.queue.random()) })
                1 -> Songs(player, play)
                2 -> Albums(onPick = { album -> play(player.queue.first { it.album == album }) })
                else -> Artists(onPick = onOpenArtist)
            }
        }
        MiniPlayer(player, onOpenNowPlaying)
    }
}

/** Big lowercase titles that slide along with the pages. */
@Composable
fun PivotHeader(pager: PagerState, pivots: List<String>) {
    val scope = rememberCoroutineScope()
    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, bottom = 8.dp)
            .clipToBounds(),
        content = {
            // The list is repeated so there is always a title peeking in from the right.
            repeat(pivots.size * 2) { i ->
                val page = i % pivots.size
                MetroText(
                    pivots[page],
                    Modifier
                        .tiltClickable { scope.launch { pager.animateScrollToPage(page) } }
                        .padding(end = 24.dp),
                    size = 52.sp,
                    color = if (i == pager.currentPage) Metro.Foreground else Metro.Foreground.copy(alpha = 0.35f),
                )
            }
        },
    ) { measurables, constraints ->
        val titles = measurables.map { it.measure(Constraints()) }
        val starts = titles.runningFold(0) { x, title -> x + title.width }
        val position = (pager.currentPage + pager.currentPageOffsetFraction)
            .coerceIn(0f, pivots.lastIndex.toFloat())
        val from = position.toInt()
        val to = (from + 1).coerceAtMost(pivots.lastIndex)
        val scroll = starts[from] + (starts[to] - starts[from]) * (position - from)

        layout(constraints.maxWidth, titles.maxOf { it.height }) {
            titles.forEachIndexed { i, title ->
                title.place(starts[i] - scroll.roundToInt(), 0)
            }
        }
    }
}

@Composable
private fun Mixes(onPick: () -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(DummyData.mixes) { mix ->
            LiveTile(mix, DummyData.mixes.indexOf(mix), onPick)
        }
    }
}

/** A tile that flips between its name and a description every few seconds. */
@Composable
private fun LiveTile(mix: Mix, order: Int, onClick: () -> Unit) {
    var flipped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1500L + order * 900L)
        while (true) {
            flipped = !flipped
            delay(5000)
        }
    }
    val angle by animateFloatAsState(if (flipped) 180f else 0f, tween(600), label = "flip")
    val back = angle > 90f

    Box(
        Modifier
            .tiltClickable(onClick)
            .aspectRatio(1f)
            .graphicsLayer {
                rotationX = if (back) angle - 180f else angle
                cameraDistance = 16f * density
            }
            .background(mix.color)
            .padding(10.dp),
    ) {
        if (back) {
            MetroText(mix.subtitle, Modifier.align(Alignment.TopStart), size = 22.sp, maxLines = 3)
        }
        MetroText(
            mix.title,
            Modifier.align(Alignment.BottomStart),
            size = 16.sp,
            weight = FontWeight.Normal,
        )
    }
}

@Composable
private fun Songs(player: PlayerState, onPick: (Song) -> Unit) {
    val groups = remember {
        player.queue.sortedBy { it.title }.groupBy { it.title.first().lowercaseChar() }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp)) {
        item {
            Row(
                Modifier
                    .tiltClickable {
                        player.shuffle = true
                        onPick(player.queue.random())
                    }
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleButton(
                    Glyph.Shuffle,
                    onClick = {
                        player.shuffle = true
                        onPick(player.queue.random())
                    },
                )
                MetroText("shuffle all", Modifier.padding(start = 14.dp), size = 26.sp)
            }
        }
        groups.forEach { (letter, inGroup) ->
            item { LetterTile(letter) }
            items(inGroup) { song ->
                val current = song == player.song
                Column(
                    Modifier
                        .fillMaxWidth()
                        .tiltClickable { onPick(song) }
                        .padding(vertical = 8.dp),
                ) {
                    MetroText(song.title, size = 22.sp, color = if (current) Metro.Accent else Metro.Foreground)
                    MetroText(song.album.artist, size = 15.sp, color = Metro.Subtle)
                }
            }
        }
    }
}

/** The accent-bordered letter squares that split long lists. */
@Composable
private fun LetterTile(letter: Char) {
    Box(
        Modifier
            .padding(vertical = 8.dp)
            .size(56.dp)
            .border(2.dp, Metro.Accent)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        Alignment.BottomStart,
    ) {
        MetroText(letter.toString(), size = 32.sp, color = Metro.Accent)
    }
}

@Composable
private fun Albums(onPick: (Album) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(DummyData.albums) { album ->
            Column(Modifier.tiltClickable { onPick(album) }) {
                AlbumArt(album, Modifier.fillMaxWidth().aspectRatio(1f))
                Spacer(Modifier.height(6.dp))
                MetroText(album.title, size = 18.sp)
                MetroText(album.artist, size = 14.sp, color = Metro.Subtle)
            }
        }
    }
}

@Composable
private fun Artists(onPick: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp)) {
        items(DummyData.artists) { artist ->
            val album = DummyData.albums.first { it.artist == artist }
            Row(
                Modifier
                    .fillMaxWidth()
                    .tiltClickable { onPick(artist) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlbumArt(album, Modifier.size(72.dp))
                Spacer(Modifier.width(14.dp))
                MetroText(artist, size = 24.sp)
            }
        }
    }
}

@Composable
private fun MiniPlayer(player: PlayerState, onOpen: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Metro.Chrome)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).tiltClickable(onOpen),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlbumArt(player.song.album, Modifier.size(52.dp))
            Column(Modifier.padding(horizontal = 12.dp)) {
                MetroText(player.song.title, size = 18.sp)
                MetroText(player.song.album.artist, size = 13.sp, color = Metro.Subtle)
            }
        }
        CircleButton(if (player.playing) Glyph.Pause else Glyph.Play, player::toggle, diameter = 44.dp)
    }
}
