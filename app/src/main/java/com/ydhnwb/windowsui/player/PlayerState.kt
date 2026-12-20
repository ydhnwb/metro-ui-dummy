package com.ydhnwb.windowsui.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Fake playback: a counter that ticks up. No audio. */
class PlayerState(val queue: List<Song> = DummyData.songs) {
    var index by mutableIntStateOf(0)
        private set
    var elapsed by mutableIntStateOf(0)
        private set
    var playing by mutableStateOf(false)
        private set
    var shuffle by mutableStateOf(false)
    var repeat by mutableStateOf(false)

    val song: Song get() = queue[index]

    fun play(song: Song) {
        index = queue.indexOf(song).coerceAtLeast(0)
        elapsed = 0
        playing = true
    }

    fun toggle() {
        playing = !playing
    }

    fun next() {
        index = if (shuffle) {
            (queue.indices - index).random()
        } else {
            (index + 1) % queue.size
        }
        elapsed = 0
    }

    fun previous() {
        if (elapsed <= 3) index = (index - 1 + queue.size) % queue.size
        elapsed = 0
    }

    fun tick() {
        when {
            elapsed < song.seconds -> elapsed++
            repeat -> elapsed = 0
            else -> next()
        }
    }
}

fun formatTime(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
