package dev.foyer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import dev.foyer.domain.Film
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.*
import kotlin.random.Random

@Composable
fun Poster(film: Film, modifier: Modifier) {
    Box(modifier) {
        Print(film.id, Modifier.matchParentSize())
        film.poster?.let {
            AsyncImage(it, stringResource(Res.string.poster), Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        }
    }
}

private data class Palette(val sky: Color, val horizon: Color, val sun: Color, val ink: Color)

private val palettes = listOf(
    Palette(Color(0xff174b70), Color(0xffffae71), Color(0xffffedba), Color(0xff071e35)),
    Palette(Color(0xff0d1034), Color(0xff896fdb), Color(0xffffac91), Color(0xff160f35)),
    Palette(Color(0xff078789), Color(0xffffda8e), Color(0xffffefb8), Color(0xff083132)),
    Palette(Color(0xff842447), Color(0xffff8c59), Color(0xffffdb84), Color(0xff271532)),
    Palette(Color(0xff5d2f99), Color(0xffec6995), Color(0xffffca8a), Color(0xff171134)),
    Palette(Color(0xff194d65), Color(0xff72dfcc), Color(0xfffff5bc), Color(0xff092438))
)

/** A small series of screen prints, also used when a remote poster is unavailable. */
@Composable
private fun Print(id: Int, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val scale = min(w, h)
        val seed = Random(id)
        val (sky, horizon, sun, ink) = palettes[(id - 1) % palettes.size]
        val scene = (id - 1) % 6
        fun point(x: Float, y: Float) = Offset(w * x, h * y)
        fun line(color: Color, x: Float, y: Float, x2: Float, y2: Float, width: Float) =
            drawLine(color, point(x, y), point(x2, y2), width * scale)
        fun shape(color: Color, vararg points: Pair<Float, Float>) {
            val path = Path()
            points.forEachIndexed { index, (x, y) ->
                if (index == 0) path.moveTo(x * w, y * h) else path.lineTo(x * w, y * h)
            }
            path.close()
            drawPath(path, color)
        }

        drawRect(Brush.verticalGradient(0f to sky, .68f to horizon, 1f to ink))
        repeat(58) {
            drawCircle(sun.copy(alpha = seed.nextFloat() * .7f), scale * .003f,
                point(seed.nextFloat(), seed.nextFloat() * .54f))
        }
        val cx = if (id > 6) .28f + seed.nextFloat() * .38f else listOf(.35f,.48f,.68f,.65f,.4f,.42f)[scene]
        val cy = if (scene == 1) .38f else .43f
        val radius = scale * (if (scene == 1) .32f else .21f)
        for (i in 3 downTo 1) drawCircle(sun.copy(.08f), radius * (1f + i * .14f), point(cx, cy))
        drawCircle(sun, radius, point(cx, cy))
        if (scene == 1) {
            drawCircle(Brush.linearGradient(listOf(sky, ink)), radius * .95f, point(cx - .045f, cy - .024f))
            line(sun, .05f, .55f, .98f, .23f, .004f)
            line(Color.White, .2f, .2f, .32f, .165f, .005f)
        }
        for (layer in 0..2) {
            val base = .55f + layer * .085f
            val peaks = (0..10).map {
                (it * .1f) to (base - seed.nextFloat() * (if (scene == 5) .32f else .13f))
            }
            shape(ink.copy(.25f + layer * .22f), 0f to 1f, *peaks.toTypedArray(), 1f to 1f)
        }

        when (scene) {
            0, 2 -> {
                drawRect(Brush.verticalGradient(listOf(horizon, ink), h * .65f, h), point(0f,.65f), Size(w,h*.35f))
                repeat(100) {
                    val y = .66f + seed.nextFloat() * .34f
                    val x = cx + (seed.nextFloat() - .5f) * (y - .45f)
                    line(sun.copy(.53f),x,y,x + seed.nextFloat() * .12f,y,.004f)
                }
                if (scene == 0) {
                    shape(ink,.52f to .78f,.68f to .66f,.84f to .68f,1f to .6f,1f to 1f,.14f to 1f)
                    shape(ink,.68f to .7f,.72f to .37f,.78f to .37f,.82f to .7f)
                    drawRect(sun,point(.72f,.33f),Size(.06f*w,.045f*h))
                    shape(ink,.68f to .33f,.75f to .27f,.82f to .33f)
                    shape(sun.copy(.45f),.73f to .333f,0f to .28f,0f to .42f,.73f to .37f)
                    repeat(3) { line(sun,.742f,.43f+it*.07f,.742f,.45f+it*.07f,.012f) }
                } else {
                    shape(ink,.14f to .39f,.35f to .48f,.35f to .75f,0f to .87f,0f to .45f)
                    drawRect(horizon,point(.12f,.56f),Size(.1f*w,.13f*h))
                    line(ink,.6f,.63f,.6f,.81f,.008f)
                    shape(sun,.62f to .64f,.62f to .79f,.76f to .79f)
                    line(ink,.52f,.81f,.77f,.81f,.023f)
                }
            }
            3 -> {
                line(ink,-.02f,.75f,1.1f,.58f,.065f)
                repeat(10) {
                    val x = it * .12f
                    val y = .75f - .15f * x
                    line(ink,x,y,x,1f,.026f)
                    line(ink,x,y-.08f,x+.11f,y-.096f,.095f)
                    line(sun,x+.01f,y-.08f,x+.09f,y-.09f,.022f)
                }
            }
            4 -> {
                repeat(21) {
                    val x = it * .05f
                    val y = .54f + seed.nextFloat() * .28f
                    drawRect(ink,point(x,y),Size(w*.06f,h*.5f))
                    repeat(7) { j -> if (seed.nextBoolean()) line(sun,x+.01f,y+.02f+j*.035f,x+.03f,y+.02f+j*.035f,.008f) }
                }
                line(ink,.65f,.35f,.58f,.82f,.02f)
                line(ink,.65f,.35f,.72f,.82f,.02f)
                repeat(4) {
                    drawCircle(sun.copy(.7f),scale*(it+1)*.059f,point(.65f,.35f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(scale*.006f))
                }
            }
            else -> {
                for (i in 0..22) {
                    val x = seed.nextFloat()
                    val y = .6f + seed.nextFloat() * .27f
                    shape(ink,x to y,x-.09f to 1f,x+.09f to 1f)
                }
            }
        }
        if (scene == 1 || scene == 5) {
            shape(ink,0f to .83f,.52f to .7f,1f to .9f,1f to 1f,0f to 1f)
            drawCircle(sun,scale*.023f,point(.52f,.56f))
            line(ink,.52f,.585f,.52f,.685f,.055f)
            line(ink,.52f,.66f,.49f,.73f,.02f)
            line(ink,.52f,.66f,.55f,.73f,.02f)
        }
        repeat(850) {
            drawCircle(Color.White.copy(.06f),scale * .003f,point(seed.nextFloat(),seed.nextFloat()))
        }
    }
}
