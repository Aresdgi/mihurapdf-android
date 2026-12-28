package dev.mihura.preview.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Ink = Color(0xff191914)
val Paper = Color(0xfffffef8)
val Sun = Color(0xffffdc45)
val Desk = Color(0xffeaeae5)
val Grey = Color(0xff62635c)
val Hairline = Color(0xffd6d7cf)

enum class Glyph { Index, Prev, Next, Minus, Plus, Back, Close, Replay, Save, Page }

@Composable
fun Symbol(glyph: Glyph, color: Color = Ink, modifier: Modifier = Modifier) {
    Canvas(modifier.size(23.dp)) {
        scale(size.minDimension / 24f, Offset.Zero) {
            val pen = Stroke(1.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun path(vararg points: Int) {
                val stroke = Path().apply {
                    moveTo(points[0].toFloat(), points[1].toFloat())
                    for (i in 2 until points.size step 2) lineTo(points[i].toFloat(), points[i + 1].toFloat())
                }
                drawPath(stroke, color, style = pen)
            }
            when (glyph) {
                Glyph.Index -> for (y in listOf(5, 12, 19)) {
                    drawCircle(color, 1.5f, Offset(3.5f, y.toFloat()))
                    path(9, y, 21, y)
                }
                Glyph.Prev -> path(14, 5, 7, 12, 14, 19)
                Glyph.Next -> path(10, 5, 17, 12, 10, 19)
                Glyph.Minus -> path(5, 12, 19, 12)
                Glyph.Plus -> { path(5, 12, 19, 12); path(12, 5, 12, 19) }
                Glyph.Close -> { path(5, 5, 19, 19); path(5, 19, 19, 5) }
                Glyph.Back -> { path(11, 5, 4, 12, 11, 19); path(4, 12, 21, 12) }
                Glyph.Save -> {
                    path(12, 3, 12, 15)
                    path(7, 10, 12, 15, 17, 10)
                    path(4, 15, 4, 20, 20, 20, 20, 15)
                }
                Glyph.Page -> {
                    path(5, 2, 14, 2, 19, 7, 19, 22, 5, 22, 5, 2)
                    path(14, 2, 14, 7, 19, 7)
                    path(9, 12, 15, 12)
                    path(9, 16, 13, 16)
                }
                Glyph.Replay -> {
                    drawArc(color, -125f, 302f, false, Offset(3.9f, 4f), Size(16f, 16f), style = pen)
                    path(8, 2, 4, 6, 9, 8)
                }
            }
        }
    }
}

@Composable
fun ToolButton(glyph: Glyph, label: String, enabled: Boolean = true, click: () -> Unit) {
    IconButton(onClick = click, enabled = enabled, modifier = Modifier.semantics { contentDescription = label }) {
        Symbol(glyph, if (enabled) Ink else Ink.copy(alpha = .25f))
    }
}

@Composable
fun Action(
    label: String,
    glyph: Glyph,
    modifier: Modifier = Modifier,
    background: Color = Ink,
    color: Color = Paper,
    compact: Boolean = false,
    click: () -> Unit,
) {
    Box(modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Surface(
            onClick = click,
            shape = RoundedCornerShape(50),
            color = background,
            contentColor = color,
        ) {
            Row(
                Modifier.heightIn(min = if (compact) 42.dp else 54.dp)
                    .padding(horizontal = if (compact) 16.dp else 26.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
            ) {
                Symbol(glyph, color, Modifier.size(if (compact) 19.dp else 21.dp))
                Text(label, fontWeight = FontWeight.Bold, fontSize = if (compact) 15.sp else 17.sp)
            }
        }
    }
}
