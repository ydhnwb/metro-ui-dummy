package com.ydhnwb.windowsui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Filters the dummy library as you type. */
@Composable
fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onPick: (Song) -> Unit,
    onOpenArtist: (String) -> Unit,
) {
    val term = query.trim()
    fun matches(text: String) = term.isNotEmpty() && text.contains(term, ignoreCase = true)

    val artists = DummyData.artists.filter(::matches)
    val albums = DummyData.albums.filter { matches(it.title) }
    val songs = DummyData.songs.filter { matches(it.title) }

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            MetroText("MUSIC", size = 15.sp, weight = FontWeight.SemiBold)
            MetroText("search", Modifier.padding(bottom = 8.dp), size = 52.sp)
            SearchBox(query, onQueryChange)
        }

        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp)) {
            when {
                term.isEmpty() -> item {
                    MetroText("find artists, albums and songs", color = Metro.Subtle)
                }
                artists.isEmpty() && albums.isEmpty() && songs.isEmpty() -> item {
                    MetroText("no results for \"$term\"", color = Metro.Subtle, maxLines = 2)
                }
            }

            if (artists.isNotEmpty()) {
                item { SectionTitle("artists") }
                items(artists) { artist ->
                    val album = DummyData.albums.first { it.artist == artist }
                    Result(album, artist, "artist", term) { onOpenArtist(artist) }
                }
            }
            if (albums.isNotEmpty()) {
                item { SectionTitle("albums") }
                items(albums) { album ->
                    Result(album, album.title, album.artist, term) {
                        onPick(DummyData.songs.first { it.album == album })
                    }
                }
            }
            if (songs.isNotEmpty()) {
                item { SectionTitle("songs") }
                items(songs) { song ->
                    Result(song.album, song.title, song.album.artist, term) { onPick(song) }
                }
            }
        }
    }
}

/** The flat white Windows Phone text box. */
@Composable
private fun SearchBox(query: String, onQueryChange: (String) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    // Open the keyboard only for a fresh search, not when coming back to old results.
    LaunchedEffect(Unit) { if (query.isEmpty()) focusRequester.requestFocus() }

    Row(
        Modifier.fillMaxWidth().background(Color.White),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .padding(12.dp),
            singleLine = true,
            textStyle = TextStyle(color = Color.Black, fontSize = 20.sp),
            cursorBrush = SolidColor(Metro.Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        )
        if (query.isNotEmpty()) {
            MetroText(
                "✕",
                Modifier.tiltClickable { onQueryChange("") }.padding(horizontal = 14.dp, vertical = 8.dp),
                size = 20.sp,
                color = Color.Black,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    MetroText(text, Modifier.padding(top = 12.dp, bottom = 4.dp), size = 30.sp, color = Metro.Accent)
}

@Composable
private fun Result(album: Album, title: String, subtitle: String, term: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .tiltClickable(onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlbumArt(album, Modifier.size(56.dp))
        Column {
            Highlighted(title, term)
            MetroText(subtitle, size = 14.sp, color = Metro.Subtle)
        }
    }
}

/** Paints the part of [text] that matched the search in the accent colour. */
@Composable
private fun Highlighted(text: String, term: String) {
    val start = text.indexOf(term, ignoreCase = true)
    BasicText(
        text = buildAnnotatedString {
            append(text)
            if (start >= 0) addStyle(SpanStyle(color = Metro.Accent), start, start + term.length)
        },
        style = TextStyle(color = Metro.Foreground, fontSize = 22.sp, fontWeight = FontWeight.Light),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
