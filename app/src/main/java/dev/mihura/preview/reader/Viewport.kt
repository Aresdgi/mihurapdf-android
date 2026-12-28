package dev.mihura.preview.reader

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.max
import kotlin.math.min

class Viewport {
    var scale by mutableFloatStateOf(1f)
        private set
    var offset by mutableStateOf(Offset.Zero)
        private set
    var frame = Size.Zero
        private set
    private var sheet = Size.Zero

    fun fit(area: Size, aspect: Float, margin: Float): Size {
        frame = area
        val width = min(area.width - margin * 2, (area.height - margin * 2) * aspect).coerceAtLeast(1f)
        sheet = Size(width, width / aspect)
        return sheet
    }

    fun zoomTo(value: Float, focus: Offset = Offset.Zero, pan: Offset = Offset.Zero) {
        val next = value.coerceIn(1f, 5f)
        val proposed = (offset - focus) * (next / scale) + focus + pan
        val limitX = max(0f, (sheet.width * next - frame.width) / 2)
        val limitY = max(0f, (sheet.height * next - frame.height) / 2)
        offset = Offset(proposed.x.coerceIn(-limitX, limitX), proposed.y.coerceIn(-limitY, limitY))
        scale = next
    }
}
