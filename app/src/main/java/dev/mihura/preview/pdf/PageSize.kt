package dev.mihura.preview.pdf

import kotlin.math.min
import kotlin.math.sqrt

data class PageSize(val width: Int, val height: Int)

/** Bound both dimensions and memory even for a very long or very wide PDF. */
fun rasterSize(width: Int, height: Int): PageSize {
    require(width > 0 && height > 0)
    val longEdge = 3600.0 / maxOf(width, height)
    val budget = sqrt(4_000_000.0 / width / height)
    val scale = min(longEdge, budget)
    return PageSize(
        (width * scale).toInt().coerceAtLeast(1),
        (height * scale).toInt().coerceAtLeast(1),
    )
}
