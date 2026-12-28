package dev.mihura.preview.reader

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.mihura.preview.pdf.Page
import kotlin.math.abs
import kotlin.math.min

@Composable
fun PaperView(page: Page, view: Viewport, modifier: Modifier, turnTo: (Int) -> Unit) {
    val bitmap = remember(page) { page.bitmap.asImageBitmap() }
    val density = LocalDensity.current
    val turn = rememberUpdatedState(turnTo)
    BoxWithConstraints(
        modifier.clipToBounds()
            .pointerInput(view) {
                detectTapGestures(onDoubleTap = { position ->
                    view.zoomTo(if (view.scale > 1f) 1f else 2.5f, position - size.centerOffset())
                })
            }
            .pointerInput(view) {
                awaitEachGesture {
                    val start = awaitFirstDown(requireUnconsumed = false).position
                    var end = start
                    var transforming = false
                    do {
                        val event = awaitPointerEvent()
                        val distance = (event.changes.first().position - start).getDistance()
                        if (event.changes.size > 1 || (view.scale > 1f && distance > viewConfiguration.touchSlop)) {
                            transforming = true
                        }
                        if (transforming) {
                            val focus = event.calculateCentroid(useCurrent = false)
                            if (focus != Offset.Unspecified) {
                                view.zoomTo(view.scale * event.calculateZoom(), focus - size.centerOffset(), event.calculatePan())
                            }
                            event.changes.forEach { it.consume() }
                        } else {
                            end = event.changes.first().position
                        }
                    } while (event.changes.any { it.pressed })
                    val delta = end - start
                    if (!transforming && abs(delta.x) > 44.dp.toPx() && abs(delta.x) > abs(delta.y)) {
                        turn.value(page.index + if (delta.x < 0) 1 else -1)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val area = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val margin = with(density) { min(18.dp.toPx(), area.minDimension * .045f) }
        val sheet = view.fit(area, bitmap.width.toFloat() / bitmap.height, margin)
        LaunchedEffect(area) { view.zoomTo(view.scale) }
        Image(
            bitmap = bitmap,
            contentDescription = "${page.title}, página ${page.index + 1} de ${page.count}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .requiredSize(with(density) { sheet.width.toDp() }, with(density) { sheet.height.toDp() })
                .graphicsLayer {
                    scaleX = view.scale
                    scaleY = view.scale
                    translationX = view.offset.x
                    translationY = view.offset.y
                }
                .shadow(3.dp, RoundedCornerShape(2.dp)),
        )
    }
}

private fun androidx.compose.ui.unit.IntSize.centerOffset() = Offset(width / 2f, height / 2f)
