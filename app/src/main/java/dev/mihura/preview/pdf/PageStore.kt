package dev.mihura.preview.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import java.io.Closeable
import java.io.File
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext

/** PdfRenderer permits only one open page. Confine the document and all closes to one thread. */
class PageStore(private val context: Context) : Closeable {
    private val executor = Executors.newSingleThreadExecutor()
    private val worker = executor.asCoroutineDispatcher()
    private var current: OpenFile? = null

    private class OpenFile(val document: Document, val renderer: PdfRenderer)

    suspend fun render(document: Document, index: Int): Page = withContext(worker) {
        val file = current?.takeIf { it.document == document } ?: open(document)
        val result = try {
            val count = file.renderer.pageCount
            require(index in 0 until count)
            file.renderer.openPage(index).use { page ->
                val size = rasterSize(page.width, page.height)
                val bitmap = createBitmap(size.width, size.height)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                Page(document, index, count, bitmap)
            }
        } catch (problem: Exception) {
            if (current !== file) file.renderer.close()
            throw problem
        }
        if (current !== file) {
            current?.renderer?.close()
            current = file
        }
        result
    }

    private fun open(document: Document): OpenFile {
        val input = asset(document.file)
        // PdfRenderer takes ownership of the descriptor only if construction succeeds.
        return try {
            OpenFile(document, PdfRenderer(input))
        } catch (problem: Exception) {
            input.close()
            throw problem
        }
    }

    private fun asset(name: String): ParcelFileDescriptor {
        val temp = File.createTempFile("guide-", ".pdf", context.cacheDir)
        try {
            context.assets.open(name).use { source ->
                temp.outputStream().use { source.copyTo(it) }
            }
            return ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY)
        } finally {
            temp.delete()
        }
    }

    override fun close() {
        executor.execute {
            current?.renderer?.close()
            current = null
        }
        worker.close()
    }
}
