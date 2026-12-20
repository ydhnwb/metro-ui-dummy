package com.ydhnwb.windowsui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Metro {
    val Background = Color.Black
    val Foreground = Color.White
    val Subtle = Color(0xFF999999)
    val Chrome = Color(0xFF1F1F1F)

    /** Swap this for any Windows Phone accent: cyan 0xFF1BA1E2, lime 0xFFA4C400... */
    val Accent = Color(0xFFD80073)
}

@Composable
fun MetroText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 18.sp,
    color: Color = Metro.Foreground,
    weight: FontWeight = FontWeight.Light,
    maxLines: Int = 1,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size,
            fontWeight = weight,
            fontFamily = FontFamily.SansSerif,
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The Windows Phone "tilt": the pressed item leans toward your finger. */
@Composable
fun Modifier.tiltClickable(onClick: () -> Unit): Modifier {
    val interactions = remember { MutableInteractionSource() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var press by remember { mutableStateOf<Offset?>(null) }

    LaunchedEffect(interactions) {
        interactions.interactions.collect {
            press = (it as? PressInteraction.Press)?.pressPosition
        }
    }

    // -1..1 from the center of the item
    val x = press?.let { (it.x / size.width.coerceAtLeast(1)) * 2f - 1f } ?: 0f
    val y = press?.let { (it.y / size.height.coerceAtLeast(1)) * 2f - 1f } ?: 0f
    val tiltY by animateFloatAsState(x * 8f, label = "tiltY")
    val tiltX by animateFloatAsState(-y * 8f, label = "tiltX")
    val scale by animateFloatAsState(if (press != null) 0.97f else 1f, label = "tiltScale")

    return this
        .onSizeChanged { size = it }
        .graphicsLayer {
            rotationX = tiltX
            rotationY = tiltY
            scaleX = scale
            scaleY = scale
        }
        .clickable(interactionSource = interactions, indication = null, onClick = onClick)
}

/** Generated cover art, so the project needs no image assets. */
@Composable
fun AlbumArt(album: Album, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        clipRect {
            drawRect(Brush.linearGradient(album.colors, Offset.Zero, Offset(size.width, size.height)))
            val seed = album.title.length
            drawCircle(
                color = Color.White.copy(alpha = 0.18f),
                radius = size.width * 0.45f,
                center = Offset(size.width * (seed % 5) / 4f, size.height * 0.3f),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.22f),
                radius = size.width * 0.32f,
                center = Offset(size.width * 0.7f, size.height * (seed % 3 + 2) / 4f),
            )
        }
    }
}

enum class Glyph { Play, Pause, Previous, Next, Shuffle, Repeat, List, Search }

/** The outlined round button used all over Windows Phone. */
@Composable
fun CircleButton(
    glyph: Glyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    diameter: Dp = 48.dp,
    selected: Boolean = false,
) {
    val color = if (selected) Metro.Accent else Metro.Foreground
    Box(
        modifier = modifier
            .semantics { contentDescription = glyph.name }
            .tiltClickable(onClick)
            .size(diameter)
            .border(2.dp, color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(diameter * 0.42f)) { drawGlyph(glyph, color) }
    }
}

private fun DrawScope.drawGlyph(glyph: Glyph, color: Color) {
    val w = size.width
    val h = size.height
    val line = w * 0.11f

    fun stroke(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(color, Offset(w * x1, h * y1), Offset(w * x2, h * y2), line)

    fun triangle(left: Float, right: Float) = drawPath(
        Path().apply {
            moveTo(w * left, h * 0.1f)
            lineTo(w * right, h * 0.5f)
            lineTo(w * left, h * 0.9f)
            close()
        },
        color,
    )

    fun bar(left: Float, width: Float) =
        drawRect(color, Offset(w * left, h * 0.1f), Size(w * width, h * 0.8f))

    when (glyph) {
        Glyph.Play -> triangle(0.2f, 0.95f)
        Glyph.Pause -> {
            bar(0.18f, 0.22f)
            bar(0.6f, 0.22f)
        }
        Glyph.Previous -> {
            bar(0.08f, 0.14f)
            triangle(0.92f, 0.22f)
        }
        Glyph.Next -> {
            triangle(0.08f, 0.78f)
            bar(0.78f, 0.14f)
        }
        Glyph.Shuffle -> {
            stroke(0f, 0.2f, 0.25f, 0.2f)
            stroke(0.25f, 0.2f, 0.75f, 0.8f)
            stroke(0.72f, 0.8f, 1f, 0.8f)
            stroke(0f, 0.8f, 0.25f, 0.8f)
            stroke(0.25f, 0.8f, 0.75f, 0.2f)
            stroke(0.72f, 0.2f, 1f, 0.2f)
        }
        Glyph.Repeat -> {
            drawRect(color, Offset(w * 0.05f, h * 0.2f), Size(w * 0.9f, h * 0.6f), style = Stroke(line))
            // break the top edge and add an arrow head
            drawRect(Metro.Chrome, Offset(w * 0.35f, 0f), Size(w * 0.35f, h * 0.35f))
            drawPath(
                Path().apply {
                    moveTo(w * 0.4f, 0f)
                    lineTo(w * 0.7f, h * 0.2f)
                    lineTo(w * 0.4f, h * 0.4f)
                    close()
                },
                color,
            )
        }
        Glyph.Search -> {
            drawCircle(color, w * 0.32f, Offset(w * 0.6f, h * 0.4f), style = Stroke(line))
            stroke(0.38f, 0.62f, 0.02f, 0.98f)
        }
        Glyph.List -> {
            stroke(0f, 0.2f, 1f, 0.2f)
            stroke(0f, 0.5f, 1f, 0.5f)
            stroke(0f, 0.8f, 1f, 0.8f)
        }
    }
}
