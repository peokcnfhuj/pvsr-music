// PVSR Music — ViewModel do tocador: só expõe o PlayerRepository para a UI.
package br.com.pvsr.music.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import br.com.pvsr.music.PvsrApp
import br.com.pvsr.music.data.Track
import br.com.pvsr.music.playback.PlayerRepository
import br.com.pvsr.music.playback.RepeatMode

class PlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val app get() = getApplication<PvsrApp>()
    val player: PlayerRepository get() = app.playerRepository

    val currentTrack get() = player.currentTrack
    val isPlaying get() = player.isPlaying
    val isBuffering get() = player.isBuffering
    val positionMs get() = player.positionMs
    val durationMs get() = player.durationMs
    val queue get() = player.queue
    val queueIndex get() = player.queueIndex
    val error get() = player.error
    val repeatMode get() = player.repeatMode
    val shuffleEnabled get() = player.shuffleEnabled

    val favoritesStore get() = app.favoritesStore

    /** Liga/desliga o coração da faixa tocando (curtida salva no aparelho). */
    fun toggleFavorite(track: Track) = favoritesStore.toggle(track)

    fun togglePlayPause() = player.togglePlayPause()
    fun next() = player.next()
    fun previous() = player.previous()
    fun seekTo(positionMs: Long) = player.seekTo(positionMs)
    fun cycleRepeat() = player.cycleRepeat()
    fun toggleShuffle() = player.toggleShuffle()
    fun playIndex(index: Int) = player.playIndex(index)
    fun clearError() = player.clearError()

    fun repeatLabel(mode: RepeatMode): String = when (mode) {
        RepeatMode.OFF -> "Repetir desligado"
        RepeatMode.ALL -> "Repetir tudo"
        RepeatMode.ONE -> "Repetir uma"
    }

    /** A faixa veio do Spotify? O áudio dela vem do YouTube Music. */
    fun audioSourceNote(track: Track?): String? =
        if (track?.source == br.com.pvsr.music.data.TrackSource.SPOTIFY) {
            "Áudio: YouTube Music"
        } else {
            null
        }
}
