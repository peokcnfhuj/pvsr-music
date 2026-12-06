// PVSR Music — fila e controle de reprodução.
//
// O PlayerRepository é o dono da fila e o único que fala com o
// MediaController (que por sua vez fala com o PvsrPlayerService). O áudio
// de cada faixa é resolvido na hora de tocar (a URL expira), e uma faixa
// do Spotify é casada com o YouTube Music antes de resolver.
//
// O que ele garante: tocar, pausar, próximo, anterior, buscar na faixa,
// repetir (tudo / uma / desligado), aleatório, avançar sozinho ao fim da
// faixa e expor o estado para o mini-player e para a tela do tocador.
package br.com.pvsr.music.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import br.com.pvsr.music.data.SpotifyRepository
import br.com.pvsr.music.data.Track
import br.com.pvsr.music.data.TrackSource
import br.com.pvsr.music.data.YouTubeRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class RepeatMode {
    OFF,
    ALL,
    ONE,
}

class PlayerRepository(
    private val context: Context,
    private val spotifyRepository: SpotifyRepository,
    private val youTubeRepository: YouTubeRepository,
    private val applicationScope: CoroutineScope,
) {
    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _queue = MutableStateFlow<List<Track>>(emptyList())
    val queue: StateFlow<List<Track>> = _queue.asStateFlow()

    private val _queueIndex = MutableStateFlow(-1)
    val queueIndex: StateFlow<Int> = _queueIndex.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val controllerDeferred = CompletableDeferred<MediaController>()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _isBuffering.value = playbackState == Player.STATE_BUFFERING
            if (playbackState == Player.STATE_ENDED) {
                onTrackEnded()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _isBuffering.value = false
            _isPlaying.value = false
            // A mensagem crua do ExoPlayer ("Source error") não diz nada na
            // tela; mostra o que realmente aconteceu (ex.: "Response code:
            // 403") para o próximo teste dizer exatamente o que falhou.
            val detail = error.message?.takeIf { it.isNotBlank() }
                ?: "erro ${error.errorCode}"
            _error.value = "Erro ao tocar: $detail. Tente outra música."
        }
    }

    init {
        connectController()
        applicationScope.launch {
            val controller = awaitController() ?: return@launch
            while (true) {
                delay(POSITION_POLL_MS)
                _positionMs.value = controller.currentPosition.coerceAtLeast(0L)
                val duration = controller.duration
                _durationMs.value = if (duration > 0) duration else 0L
            }
        }
    }

    /** Toca uma faixa com uma fila (a faixa vira a atual). */
    fun play(track: Track, queue: List<Track>) {
        val effectiveQueue = if (queue.contains(track)) queue else listOf(track) + queue
        _queue.value = effectiveQueue
        playIndex(effectiveQueue.indexOf(track))
    }

    fun playIndex(index: Int) {
        val queue = _queue.value
        if (index !in queue.indices) return
        _queueIndex.value = index
        val track = queue[index]
        _currentTrack.value = track
        _error.value = null
        _isBuffering.value = true
        applicationScope.launch {
            try {
                val playable = resolvePlayable(track)
                // Garante o visitorData antes de resolver o áudio (não faz
                // nada quando já existe um).
                youTubeRepository.ensureVisitorData()
                val url = StreamResolver.resolveStreamUrl(playable.videoId)
                val controller = awaitController() ?: return@launch
                val mediaItem = MediaItem.Builder()
                    .setUri(url)
                    .setMediaId(playable.videoId)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(playable.title)
                            .setArtist(playable.artist)
                            .setAlbumTitle(playable.album)
                            .setArtworkUri(playable.thumbnailUrl?.let { Uri.parse(it) })
                            .build(),
                    )
                    .build()
                mainHandler.post {
                    controller.setMediaItem(mediaItem)
                    controller.prepare()
                    controller.play()
                }
            } catch (e: Exception) {
                _isBuffering.value = false
                _isPlaying.value = false
                _error.value = e.message ?: "Não foi possível tocar"
            }
        }
    }

    fun togglePlayPause() {
        applicationScope.launch {
            val controller = awaitController() ?: return@launch
            mainHandler.post {
                if (controller.isPlaying) controller.pause() else controller.play()
            }
        }
    }

    fun next() {
        val queue = _queue.value
        if (queue.isEmpty()) return
        val current = _queueIndex.value
        val nextIndex = when {
            _shuffleEnabled.value && queue.size > 1 -> {
                var candidate = current
                while (candidate == current) candidate = queue.indices.random()
                candidate
            }
            current + 1 < queue.size -> current + 1
            _repeatMode.value == RepeatMode.ALL -> 0
            else -> return
        }
        playIndex(nextIndex)
    }

    fun previous() {
        val queue = _queue.value
        if (queue.isEmpty()) return
        if (_positionMs.value > PREVIOUS_RESTART_THRESHOLD_MS) {
            seekTo(0L)
            return
        }
        val previousIndex = (_queueIndex.value - 1).coerceAtLeast(0)
        playIndex(previousIndex)
    }

    fun seekTo(positionMs: Long) {
        applicationScope.launch {
            val controller = awaitController() ?: return@launch
            mainHandler.post { controller.seekTo(positionMs) }
        }
    }

    fun cycleRepeat() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun toggleShuffle() {
        _shuffleEnabled.value = !_shuffleEnabled.value
    }

    fun clearError() {
        _error.value = null
    }

    private fun onTrackEnded() {
        if (_repeatMode.value == RepeatMode.ONE) {
            playIndex(_queueIndex.value)
        } else {
            next()
        }
    }

    /**
     * Uma faixa do Spotify não tem videoId: casa com o YouTube Music
     * antes de resolver o áudio. Faixa do YouTube Music vai direto.
     */
    private suspend fun resolvePlayable(track: Track): Track {
        if (track.source == TrackSource.SPOTIFY && track.videoId.isBlank()) {
            return spotifyRepository.matchToYouTube(track)
        }
        return track
    }

    private suspend fun awaitController(): MediaController? =
        try {
            controllerDeferred.await()
        } catch (e: Exception) {
            null
        }

    private fun connectController() {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, PvsrPlayerService::class.java),
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        future.addListener(
            {
                try {
                    val controller = future.get()
                    controller.addListener(playerListener)
                    _isPlaying.value = controller.isPlaying
                    controllerDeferred.complete(controller)
                } catch (e: Exception) {
                    _error.value = e.message ?: "Não foi possível ligar o tocador"
                    controllerDeferred.completeExceptionally(e)
                }
            },
            { command -> mainHandler.post(command) },
        )
    }

    companion object {
        private const val POSITION_POLL_MS = 500L
        private const val PREVIOUS_RESTART_THRESHOLD_MS = 3_000L
    }
}
