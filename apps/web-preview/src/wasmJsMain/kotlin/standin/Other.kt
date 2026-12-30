package app.lockdin.audio
import android.content.Context
import androidx.compose.runtime.*
object MusicApps { fun eligiblePackages(c: Context) = setOf("com.spotify.music", "com.google.android.apps.youtube.music", "com.google.android.youtube") }
/** Shows the controls working; the recordings aren't bundled in the preview, so there's no sound. */
object StudyPlayer { var isPlaying by mutableStateOf(false); var trackTitle by mutableStateOf<String?>(null); var loaded by mutableStateOf<AudioCollection?>(null); var sessionVolume by mutableFloatStateOf(-1f); var previewing by mutableStateOf<AudioCollection?>(null); private var n = 0
    fun reset() { isPlaying = false; previewing = null; sessionVolume = -1f; trackTitle = null; loaded = null }
    private fun load(c: AudioCollection) { if (loaded != c) { loaded = c; n = 0 }; trackTitle = c.tracks[n % c.tracks.size].title }
    fun toggle(c: Context, a: ProfileAudio) { load(a.collection); isPlaying = !isPlaying }; fun play(c: Context, a: ProfileAudio) { load(a.collection); isPlaying = true }
    fun next() { loaded?.let { n++; trackTitle = it.tracks[n % it.tracks.size].title } }; fun hasNext(c: AudioCollection) = c.tracks.size > 1
    fun setVolume(v: Float) { sessionVolume = v }; fun switchTo(c: Context, a: ProfileAudio) = play(c, a)
    fun preview(c: Context, a: AudioCollection, volume: Float) { previewing = a }; fun stopPreview() { previewing = null } }
