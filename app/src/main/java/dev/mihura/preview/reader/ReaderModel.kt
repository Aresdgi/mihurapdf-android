package dev.mihura.preview.reader

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.mihura.preview.pdf.Document
import dev.mihura.preview.pdf.Page
import dev.mihura.preview.pdf.PageStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val FINAL_PAGE_INDEX = 3
private const val PREFS = "reader"
private const val KEY_LAST_URI = "last_uri"
private const val KEY_LAST_PAGE = "last_page"

class ReaderModel(app: Application) : AndroidViewModel(app) {
    private val store = PageStore(app)
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private var job: Job? = null
    private var titleJob: Job? = null

    var page by mutableStateOf<Page?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    var run by mutableIntStateOf(0)
        private set

    private var openingStarted: Long? = null

    private var cuePlayed = false

    init {
        val lastUri = prefs.getString(KEY_LAST_URI, null)?.let(Uri::parse)
        if (lastUri != null) {
            openUserFile(lastUri, prefs.getInt(KEY_LAST_PAGE, 0), fallbackToGuide = true)
        } else {
            open(Document.Guide)
        }
    }

    /** Opens a PDF picked by the user or handed over by another app. */
    fun openExternal(uri: Uri) {
        val app = getApplication<Application>()
        try {
            app.contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        } catch (_: SecurityException) {
            // The grant may be temporary (typical for "open with"). The PDF
            // still opens now; it just may not be there on the next launch.
        }
        openUserFile(uri, 0, fallbackToGuide = false)
    }

    private fun openUserFile(uri: Uri, index: Int, fallbackToGuide: Boolean) {
        titleJob?.cancel()
        busy = true
        titleJob = viewModelScope.launch {
            val title = withContext(Dispatchers.IO) { displayName(uri) }
            open(Document.UserFile(uri, title), index, fallbackToGuide)
        }
    }

    private fun displayName(uri: Uri): String {
        val app = getApplication<Application>()
        try {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (column >= 0) cursor.getString(column)?.takeIf { it.isNotBlank() }
                            ?.let { return it }
                    }
                }
        } catch (_: Exception) {
            // Fall through to the path segment below.
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "Documento.pdf"
    }

    // A paused or recreated activity must never restart the jingle by itself.
    fun consumeCue(): Boolean {
        if (cuePlayed) return false
        cuePlayed = true
        return true
    }

    fun elapsedMillis(): Long = openingStarted?.let { SystemClock.uptimeMillis() - it } ?: 0L

    fun markOpeningStarted() {
        if (openingStarted == null) openingStarted = SystemClock.uptimeMillis()
    }

    fun present() {
        val current = page ?: return
        if (current.document != Document.Guide || current.index != FINAL_PAGE_INDEX) return
        openingStarted = null
        cuePlayed = false
        playing = true
        run++
    }

    fun dismiss() {
        playing = false
    }

    fun showDiploma() {
        dismiss()
        open(Document.Edition)
    }

    fun returnToGuide() {
        open(Document.Guide, if (page?.document == Document.Edition) FINAL_PAGE_INDEX else 0)
    }

    fun turnTo(index: Int) {
        val current = page ?: return
        if (busy || playing || index !in 0 until current.count || index == current.index) return
        open(current.document, index)
    }

    private fun open(document: Document, index: Int = 0, fallbackToGuide: Boolean = false) {
        job?.cancel()
        val previous = page
        busy = true
        job = viewModelScope.launch {
            try {
                page = store.render(document, index)
                if (document is Document.UserFile) remember(document.uri, index)
                // Only a turn within the guide counts. Returning from the diploma is silent.
                if (previous?.document == Document.Guide && document == Document.Guide &&
                    index == FINAL_PAGE_INDEX
                ) present()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (fallbackToGuide) {
                    forget()
                    open(Document.Guide)
                } else {
                    message = if (document is Document.UserFile) {
                        "No se ha podido abrir el PDF. Puede estar protegido con contraseña o dañado."
                    } else {
                        "No se ha podido cargar la página."
                    }
                }
            } finally {
                if (isActive) busy = false
            }
        }
    }

    private fun remember(uri: Uri, index: Int) {
        // Only remember documents we can actually reopen next launch. A
        // temporary "open with" grant would just bounce back to the guide
        // and wipe the previous remembered document.
        val app = getApplication<Application>()
        val persisted = app.contentResolver.persistedUriPermissions
            .any { it.uri == uri && it.isReadPermission }
        if (!persisted) return
        prefs.edit().putString(KEY_LAST_URI, uri.toString()).putInt(KEY_LAST_PAGE, index).apply()
    }

    private fun forget() {
        prefs.edit().remove(KEY_LAST_URI).remove(KEY_LAST_PAGE).apply()
    }

    fun saveEdition(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            try {
                withContext(Dispatchers.IO) {
                    require(uri.scheme == "content")
                    checkNotNull(app.contentResolver.openOutputStream(uri, "wt")).use { output ->
                        app.assets.open(Document.Edition.file).use { it.copyTo(output) }
                    }
                }
                message = "Diploma guardado"
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                message = "No se ha podido guardar el diploma."
            }
        }
    }

    fun clearMessage() { message = null }

    override fun onCleared() { store.close() }
}
