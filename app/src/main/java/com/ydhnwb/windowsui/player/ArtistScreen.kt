package com.ydhnwb.windowsui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val tabs = listOf("songs", "albums", "about")

@Composable
fun ArtistScreen(artist: String, player: PlayerState, onPlay: (Song) -> Unit) {
    val pager = rememberPagerState { tabs.size }
    val albums = DummyData.albums.filter { it.artist == artist }
    val songs = DummyData.songs.filter { it.album.artist == artist }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            MetroText(artist.uppercase(), size = 15.sp, weight = FontWeight.SemiBold)
        }
        PivotHeader(pager, tabs)
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp)) {
                when (page) {
                    0 -> {
                        item {
                            Row(
                                Modifier.padding(bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircleButton(Glyph.Play, onClick = { onPlay(songs.first()) })
                                MetroText("play all", Modifier.padding(start = 14.dp), size = 26.sp)
                            }
                        }
                        items(songs) { song ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .tiltClickable { onPlay(song) }
                                    .padding(vertical = 8.dp),
                            ) {
                                val current = song == player.song
                                MetroText(song.title, size = 22.sp, color = if (current) Metro.Accent else Metro.Foreground)
                                MetroText(formatTime(song.seconds), size = 15.sp, color = Metro.Subtle)
                            }
                        }
                    }
                    1 -> items(albums) { album ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .tiltClickable { onPlay(songs.first { it.album == album }) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AlbumArt(album, Modifier.size(120.dp))
                            MetroText(album.title, size = 24.sp, maxLines = 2)
                        }
                    }
                    else -> item {
                        MetroText(
                            "$artist is a made-up act for this demo. They write songs for late buses, " +
                                "quiet rooftops and phones with very square tiles.",
                            size = 20.sp,
                            maxLines = Int.MAX_VALUE,
                        )
                    }
                }
            }
        }
    }
}
