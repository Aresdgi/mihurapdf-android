package dev.mihura.preview.edition

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mihura.preview.R
import dev.mihura.preview.ui.Action
import dev.mihura.preview.ui.Glyph
import dev.mihura.preview.ui.Ink
import dev.mihura.preview.ui.Paper
import dev.mihura.preview.ui.Sun
import dev.mihura.preview.ui.ToolButton

/** Lift the lower right corner of the guide, leaving a diagonal fold as it turns. */
private fun Modifier.turnPage(seconds: () -> Float) = drawWithContent {
    val progress = (seconds() / .38f).coerceIn(0f, 1f)
    if (progress >= 1f) {
        drawContent()
    } else {
        val w = size.width
        val h = size.height
        val edge = (w + h) * (1f - progress)
        val visible = Path().apply {
            moveTo(0f, edge)
            lineTo(edge, 0f)
            lineTo(w + h, 0f)
            lineTo(w + h, w + h)
            lineTo(0f, w + h)
            close()
        }
        clipPath(visible) {
            this@drawWithContent.drawContent()
            val a = Offset(0f, edge)
            val b = Offset(edge, 0f)
            drawLine(Ink.copy(.13f), a, b, 46.dp.toPx())
            drawLine(Paper, a, b, 40.dp.toPx())
        }
    }
}

@Composable
fun Opening(
    elapsedMillis: Long,
    onReady: () -> Unit,
    dismiss: () -> Unit,
    replay: () -> Unit,
    certificate: () -> Unit,
) {
    BackHandler(onBack = dismiss)
    val animate = remember { ValueAnimator.areAnimatorsEnabled() }
    val frame = if (animate) elapsedMillis.coerceIn(0L, 5000L).toInt() else 5000
    val clock = remember { Animatable(frame / 1000f) }
    LaunchedEffect(Unit) {
        // Lift just the corner for a few rendered frames. A slow first draw should
        // never consume the turn or start the soundtrack before the page is visible.
        if (frame == 0) {
            for (i in 1..6) {
                withFrameNanos { }
                clock.snapTo(i * .005f)
            }
        }
        onReady()
        if (frame < 5000) clock.animateTo(5f, tween(5000 - frame, easing = LinearEasing))
    }
    val largeType = LocalDensity.current.fontScale > 1.15f
    val time = { clock.value }
    Box(Modifier.fillMaxSize().turnPage(time).background(Sun).pointerInput(Unit) { detectTapGestures { } }) {
        Confetti(Modifier.fillMaxSize(), time)
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 22.dp, end = 10.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "28 DE DICIEMBRE",
                    Modifier.weight(1f),
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                    fontSize = if (largeType) 12.sp else 14.sp, letterSpacing = .8.sp, color = Ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                ToolButton(Glyph.Close, "Ir al lector", click = dismiss)
            }
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val wide = maxWidth >= 570.dp && maxWidth > maxHeight * 1.05f
                val large = maxWidth >= 640.dp && maxHeight >= 700.dp
                if (wide) {
                    Row(
                        Modifier.widthIn(max = 1250.dp).fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PaperFigure(Modifier.weight(1f).heightIn(max = 520.dp).fillMaxSize(), time)
                        Message(
                            Modifier.weight(1.2f).verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
                            small = this@BoxWithConstraints.maxHeight < 420.dp || largeType,
                            large = large, replay = replay, certificate = certificate,
                        )
                    }
                } else {
                    val compact = maxHeight < 660.dp || maxWidth < 360.dp || largeType
                    val reserved = when {
                        largeType -> 415.dp
                        compact -> 335.dp
                        else -> 405.dp
                    }
                    val figure = minOf(maxHeight * .40f, maxHeight - reserved).coerceIn(104.dp, 490.dp)
                    Column(
                        Modifier.widthIn(max = 650.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PaperFigure(Modifier.fillMaxWidth().height(figure), time)
                        Spacer(Modifier.height(if (compact) 4.dp else 14.dp))
                        Message(Modifier.fillMaxWidth(), compact, large, replay, certificate)
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(
    modifier: Modifier, small: Boolean, large: Boolean, replay: () -> Unit, certificate: () -> Unit,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val target = when {
                large -> 81.sp
                small -> 46.sp
                else -> 62.sp
            }
            val limit = with(LocalDensity.current) { (maxWidth * .20f).toSp() }
            val titleSize = if (target.value > limit.value) limit else target
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Black)) { append("¡Inocente,\n") }
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append("inocente!") }
                },
                modifier = Modifier.semantics { heading() },
                fontFamily = FontFamily.Serif, color = Ink,
                fontSize = titleSize, lineHeight = titleSize * .97f, letterSpacing = titleSize * -.05f,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(if (small) 10.dp else 20.dp))
        Text(
            "PDF  ·  Parecía De Fiar", fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center,
            fontSize = if (small) 18.sp else if (large) 25.sp else 20.sp, letterSpacing = (-.35).sp,
        )
        Spacer(Modifier.height(7.dp))
        Text(
            "${stringResource(R.string.app_name)} sigue en desarrollo.\nEl diploma sí te lo has ganado.",
            fontSize = if (small) 16.sp else if (large) 22.sp else 18.sp,
            lineHeight = if (small) 21.sp else if (large) 30.sp else 25.sp,
            color = Ink, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(if (small) 17.dp else 28.dp))
        Action("Ver mi diploma", Glyph.Page, click = certificate)
        Action("Repetir", Glyph.Replay, background = Sun, color = Ink, compact = true, click = replay)
    }
}
