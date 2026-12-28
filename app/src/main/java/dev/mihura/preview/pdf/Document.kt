package dev.mihura.preview.pdf

import android.graphics.Bitmap
import android.net.Uri

sealed interface Document {
    val title: String

    data object Guide : Document {
        const val file = "primeros-pasos.pdf"
        override val title = "Primeros pasos.pdf"
    }

    data object Edition : Document {
        const val file = "edicion.pdf"
        override val title = "Diploma de inocente.pdf"
    }

    data class UserFile(val uri: Uri, override val title: String) : Document
}

data class Page(
    val document: Document,
    val index: Int,
    val count: Int,
    val bitmap: Bitmap,
) {
    val title get() = document.title
}
