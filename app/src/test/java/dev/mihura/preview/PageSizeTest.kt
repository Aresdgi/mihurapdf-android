package dev.mihura.preview

import dev.mihura.preview.pdf.rasterSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PageSizeTest {
    @Test fun standardPaperPreservesAspect() {
        for ((w, h) in listOf(600 to 820, 612 to 792, 1024 to 768, 1000 to 1000)) {
            val size = rasterSize(w, h)
            assertEquals(w.toDouble() / h, size.width.toDouble() / size.height, .001)
        }
    }

    @Test fun extremeDimensionsStayWithinPixelAndTextureLimits() {
        for (width in listOf(1, 80, 600, 10000, Int.MAX_VALUE)) {
            for (height in listOf(1, 25, 820, 10000, Int.MAX_VALUE)) {
                val size = rasterSize(width, height)
                assertTrue(size.width in 1..3600)
                assertTrue(size.height in 1..3600)
                assertTrue(size.width.toLong() * size.height <= 4_000_000L)
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidPageCannotAllocateBitmap() { rasterSize(1, 0) }
}
