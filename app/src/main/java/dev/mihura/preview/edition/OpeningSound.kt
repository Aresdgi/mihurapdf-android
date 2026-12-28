package dev.mihura.preview.edition

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.util.Log
import dev.mihura.preview.R

/** One short, foreground-only cue. Never change device volume or interrupt a call. */
class OpeningSound(private val context: Context) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(attributes)
        .setOnAudioFocusChangeListener { change -> if (change < 0) stop() }
        .build()
    private var player: MediaPlayer? = null
    private var held = false

    fun play() {
        stop()
        try {
            // The ringer can be silent while the media stream is audible.
            // Let Android apply the user's media volume, routing and Do Not Disturb policy.
            if (audio.mode == AudioManager.MODE_IN_CALL || audio.mode == AudioManager.MODE_IN_COMMUNICATION) return
            held = audio.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if (!held) {
                Log.i("OpeningSound", "Media focus unavailable")
                return
            }
            val cue = MediaPlayer()
            player = cue
            cue.setAudioAttributes(attributes)
            context.resources.openRawResourceFd(R.raw.estreno).use { cue.setDataSource(it) }
            cue.setOnPreparedListener {
                if (player === it) {
                    try {
                        it.start()
                    } catch (error: IllegalStateException) {
                        Log.w("OpeningSound", "Could not start playback", error)
                        stop()
                    }
                }
            }
            cue.setOnCompletionListener { if (player === it) stop() }
            cue.setOnErrorListener { failed, what, extra ->
                Log.w("OpeningSound", "Playback error ($what, $extra)")
                if (player === failed) stop()
                true
            }
            cue.prepareAsync()
        } catch (error: Exception) {
            Log.w("OpeningSound", "Could not prepare playback", error)
            stop()
        }
    }

    fun stop() {
        player?.release()
        player = null
        if (held) audio.abandonAudioFocusRequest(focus)
        held = false
    }
}
