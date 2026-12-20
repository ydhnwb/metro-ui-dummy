package com.ydhnwb.windowsui.player

import androidx.compose.ui.graphics.Color

data class Album(val title: String, val artist: String, val colors: List<Color>)

data class Song(val title: String, val album: Album, val seconds: Int)

data class Mix(val title: String, val subtitle: String, val color: Color)

/** Everything here is made up; nothing actually plays. */
object DummyData {
    val albums = listOf(
        Album("Night Transit", "Arclight Avenue", listOf(Color(0xFF1B1464), Color(0xFF12CBC4))),
        Album("Paper Satellites", "Mira Vale", listOf(Color(0xFFEE5A24), Color(0xFFFFC312))),
        Album("Low Tide Radio", "The Harbor Lines", listOf(Color(0xFF006266), Color(0xFFA3CB38))),
        Album("Glass Weather", "Juno Park", listOf(Color(0xFF833471), Color(0xFFFDA7DF))),
        Album("Concrete Bloom", "Kelana", listOf(Color(0xFF6F1E51), Color(0xFFED4C67))),
        Album("Signal Lost", "Monochrome Fox", listOf(Color(0xFF2C3A47), Color(0xFF9AECDB))),
    )

    val songs = listOf(
        Song("After the Last Train", albums[0], 214),
        Song("Sodium Lights", albums[0], 187),
        Song("Orbit Me", albums[1], 201),
        Song("Folded Maps", albums[1], 243),
        Song("Breakwater", albums[2], 229),
        Song("Salt on the Dial", albums[2], 196),
        Song("Forecast", albums[3], 208),
        Song("Umbrella Season", albums[3], 175),
        Song("Kota Pagi", albums[4], 232),
        Song("Rooftop Garden", albums[4], 190),
        Song("Static Bloom", albums[5], 256),
        Song("Dead Channel", albums[5], 183),
    )

    val artists: List<String> = albums.map { it.artist }.sorted()

    val mixes = listOf(
        Mix("play me", "made from your music", Color(0xFFD80073)),
        Mix("morning commute", "42 songs", Color(0xFF1BA1E2)),
        Mix("deep focus", "no words, just flow", Color(0xFF00ABA9)),
        Mix("rainy day", "soft and slow", Color(0xFF6A00FF)),
        Mix("indo indie", "fresh this week", Color(0xFFFA6800)),
        Mix("workout", "faster, louder", Color(0xFF60A917)),
    )
}
