package dev.mihura.preview.edition

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import dev.mihura.preview.ui.Ink
import dev.mihura.preview.ui.Paper
import dev.mihura.preview.ui.Sun
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private val Vermilion = Color(0xfff74c34)
private val Blue = Color(0xff334bce)
private val PartyColors = listOf(Paper, Ink, Vermilion, Blue)
private val cut = Stroke(3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun silhouette() = Path().apply {
    moveTo(-13f, -26f)
    arcTo(Rect(-45f, -114f, 45f, -24f), 107f, 326f, false)
    lineTo(14f, -19f)
    lineTo(86f, -47f)
    lineTo(99f, -18f)
    lineTo(31f, 11f)
    lineTo(68f, 81f)
    lineTo(32f, 99f)
    lineTo(0f, 46f)
    lineTo(-32f, 99f)
    lineTo(-68f, 81f)
    lineTo(-31f, 11f)
    lineTo(-99f, -18f)
    lineTo(-86f, -47f)
    lineTo(-14f, -19f)
    close()
}

private fun DrawScope.figure(outline: Path, time: Float, energy: Float) {
    translate(6f, 7f) { drawPath(outline, Ink) }
    drawPath(outline, Paper)
    clipPath(outline) {
        drawRect(Color(0xffeeeee8), Offset(0f, -120f), Size(110f, 240f))
        drawLine(Color(0xffd7d6ce), Offset(0f, -110f), Offset(0f, 46f), 1.3f)
    }
    drawPath(outline, Ink, style = cut)
    // A tiny heart cut from the same red paper as the streamers.
    val heart = Path().apply {
        moveTo(0f, 13f)
        cubicTo(-24f, -1f, -8f, -14f, 0f, -5f)
        cubicTo(8f, -14f, 24f, -1f, 0f, 13f)
    }
    drawPath(heart, Vermilion)
    drawArc(Ink, 24f, 132f, false, Offset(-12f, -61f), Size(24f, 20f), style = cut)
    val blink = abs(time - 1.5f) < .08f || abs(time - 3.1f) < .1f
    val bounce = sin(time * 12f) * energy
    translate(0f, bounce * 3f) {
        drawLine(Ink, Offset(-11f, -75f), Offset(11f, -75f), 6f)
        for (side in listOf(-1, 1)) {
            val lens = Offset(side * 24f, -73f)
            drawCircle(Sun, 22f, lens)
            drawCircle(Ink, 22f, lens, style = cut)
            drawCircle(Paper, 16.4f, lens)
            drawCircle(Ink, 16.4f, lens, style = Stroke(1.7f))
            val eye = lens + Offset(1.5f + bounce * 2f, 0f)
            if (blink && side == 1) {
                drawArc(Ink, 200f, 140f, false, eye - Offset(8f, 4f), Size(16f, 14f), style = cut)
            } else {
                drawOval(Ink, eye - Offset(5f, 8f), Size(10f, 16f))
                drawCircle(Paper, 1.8f, eye + Offset(1.5f, -3.5f))
            }
        }
    }
}

private fun DrawScope.spark(x: Float, y: Float, radius: Float, color: Color = Ink) {
    translate(x, y) {
        val shape = Path().apply {
            moveTo(0f, -radius)
            quadraticTo(radius * .07f, -radius * .07f, radius, 0f)
            quadraticTo(radius * .07f, radius * .07f, 0f, radius)
            quadraticTo(-radius * .07f, radius * .07f, -radius, 0f)
            quadraticTo(-radius * .07f, -radius * .07f, 0f, -radius)
            close()
        }
        drawPath(shape, color)
    }
}

@Composable
fun PaperFigure(modifier: Modifier, elapsed: () -> Float) {
    val outline = remember { silhouette() }
    Canvas(modifier) {
        val time = elapsed()
        val energy = ((4.1f - time) / .9f).coerceIn(0f, 1f)
        val wave = sin(time * 8.1f) * energy
        val jump = abs(wave) * 24f
        val unit = min(size.width / 352f, size.height / 296f)
        translate(center.x, center.y + 4f * unit) {
            scale(unit, Offset.Zero) {
                drawOval(Ink.copy(.16f), Offset(-62f + jump, 117f), Size(124f - jump * 2, 13f))
                spark(-131f, -57f, 21f + wave * 4)
                spark(-107f, -95f, 9f, Paper)
                spark(121f, -77f, 24f - wave * 4, Paper)
                spark(141f, -49f, 10f)
                spark(119f, 58f, 16f)
                spark(-115f, 63f, 12f, Paper)
                for (side in listOf(-1f, 1f)) {
                    rotate(-10f, Offset.Zero) {
                        for (i in -1..1) {
                            drawLine(Ink, Offset(115f * side, -12f + 9f * i),
                                Offset(side * (136f - abs(i) * 6), -12f + 15f * i), 3.8f, StrokeCap.Round)
                        }
                    }
                }
                translate(0f, 7f - jump) {
                    rotate(-10f + 15f * wave, Offset.Zero) { figure(outline, time, energy) }
                }
            }
        }
    }
}

private class Scrap(random: Random, index: Int) {
    val side = if (index % 2 == 0) -1f else 1f
    val delay = random.nextFloat() * .32f + if (index > 65) 1.35f else 0f
    val speed = random.nextFloat() * .85f + .22f
    val rise = random.nextFloat() * 1.5f + .44f
    val phase = random.nextFloat() * 2f * PI.toFloat()
    val color = PartyColors.random(random)
    val width = 4f + random.nextFloat() * 5.5f
}

@Composable
fun Confetti(modifier: Modifier, elapsed: () -> Float) {
    val pieces = remember { Random(2812).let { source -> List(98) { Scrap(source, it) } } }
    Canvas(modifier) {
        val seconds = elapsed()
        if (seconds > 4.7f) return@Canvas
        val unit = min(size.width, size.height) / 400f
        for (piece in pieces) {
            val t = seconds - piece.delay
            if (t <= 0f) continue
            val x = size.width * (.5f + piece.side * (.49f - piece.speed * t / (1f + t))) +
                14f * unit * sin(piece.phase + 6f * t)
            val y = size.height * (.78f - piece.rise * t + .86f * t * t)
            if (y > size.height + 25f || y < -25f) continue
            // Let the words stay legible when the confetti falls across the text.
            val overType = if (size.width > size.height) x in size.width * .56f..size.width * .9f
                else y > size.height * .46f && x in size.width * .13f..size.width * .87f
            val color = if (overType) piece.color.copy(alpha = .16f) else piece.color
            val middle = Offset(x, y)
            val w = piece.width * unit
            val h = (1.1f + cos(piece.phase + t * 10f)) * w
            rotate(piece.phase * 60f + piece.side * t * 310f, middle) {
                drawRect(color, middle - Offset(w / 2, h / 2), Size(w, h))
            }
        }
    }
}
