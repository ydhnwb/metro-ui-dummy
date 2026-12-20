package com.ydhnwb.windowsui.player

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NowPlayingScreen(player: PlayerState, onBack: () -> Unit, onOpenArtist: (String) -> Unit) {
    val song = player.song

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 468.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            MetroText("NOW PLAYING", size = 15.sp, weight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            MetroText(
                song.album.artist.uppercase(),
                Modifier.tiltClickable { onOpenArtist(song.album.artist) },
                size = 30.sp,
            )
            MetroText(song.album.title, size = 18.sp, color = Metro.Subtle)
            Spacer(Modifier.height(16.dp))
            AlbumArt(song.album, Modifier.widthIn(max = 420.dp).fillMaxWidth().aspectRatio(1f))

            Box(
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Metro.Chrome),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(player.elapsed / song.seconds.toFloat())
                        .fillMaxHeight()
                        .background(Metro.Accent),
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), Arrangement.SpaceBetween) {
                MetroText(formatTime(player.elapsed), size = 14.sp)
                MetroText("-" + formatTime(song.seconds - player.elapsed), size = 14.sp, color = Metro.Subtle)
            }

            Spacer(Modifier.height(8.dp))
            MetroText(song.title, size = 28.sp, maxLines = 2)

            Row(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                Arrangement.SpaceEvenly,
                Alignment.CenterVertically,
            ) {
                CircleButton(Glyph.Previous, player::previous, diameter = 64.dp)
                CircleButton(if (player.playing) Glyph.Pause else Glyph.Play, player::toggle, diameter = 80.dp)
                CircleButton(Glyph.Next, player::next, diameter = 64.dp)
            }

            // Up next, fading out like the Xbox Music queue
            (1..4).forEach { step ->
                val upcoming = player.queue[(player.index + step) % player.queue.size]
                MetroText(
                    upcoming.title,
                    Modifier
                        .fillMaxWidth()
                        .tiltClickable { player.play(upcoming) }
                        .padding(vertical = 6.dp),
                    size = 20.sp,
                    color = Metro.Foreground.copy(alpha = 0.7f - step * 0.12f),
                )
            }
        }
        AppBar(player, onBack)
    }
}

/** The Windows Phone application bar: round buttons, and "..." to reveal labels and a menu. */
@Composable
private fun AppBar(player: PlayerState, onBack: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxWidth()
            .background(Metro.Chrome)
            .animateContentSize(),
    ) {
        Box(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Row(Modifier.align(Alignment.Center), Arrangement.spacedBy(28.dp)) {
                AppBarButton(Glyph.Shuffle, "shuffle", expanded, player.shuffle) { player.shuffle = !player.shuffle }
                AppBarButton(Glyph.Repeat, "repeat", expanded, player.repeat) { player.repeat = !player.repeat }
                AppBarButton(Glyph.List, "collection", expanded, false, onBack)
            }
            MetroText(
                "•••",
                Modifier
                    .align(Alignment.TopEnd)
                    .tiltClickable { expanded = !expanded }
                    .padding(horizontal = 16.dp),
                size = 16.sp,
            )
        }
        if (expanded) {
            listOf("add to playlist", "pin to start", "settings").forEach { item ->
                MetroText(
                    item,
                    Modifier
                        .fillMaxWidth()
                        .tiltClickable { expanded = false }
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    size = 22.sp,
                )
            }
        }
    }
}

@Composable
private fun AppBarButton(glyph: Glyph, label: String, showLabel: Boolean, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircleButton(glyph, onClick, diameter = 40.dp, selected = selected)
        if (showLabel) MetroText(label, Modifier.padding(top = 4.dp), size = 11.sp)
    }
}
