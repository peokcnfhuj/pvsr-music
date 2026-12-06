// PVSR Music — resolução da URL de áudio de uma faixa do YouTube Music.
//
// Caminho do áudio: YouTube.player() (cliente WEB_REMIX) -> formatos de
// áudio adaptativos -> melhor formato (Opus 251 de preferência, senão o
// de maior bitrate) -> NewPipeUtils.getStreamUrl(), que decifra a
// assinatura via CipherBridge (QuickJS, com fallback Rhino + NewPipe
// Extractor) e anexa o poToken quando preciso. A URL final vai para o
// ExoPlayer — nada aqui toca áudio do Spotify.
package br.com.pvsr.music.playback

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.YouTubeClient
import moe.rukamori.archivetune.innertube.pages.NewPipeUtils
import moe.rukamori.archivetune.innertube.playback.PlayerFormatResolver

object StreamResolver {
    /**
     * Resolve a URL de áudio tocável para um videoId do YouTube Music.
     * Lança exceção se não houver formato de áudio ou se a decifra falhar.
     */
    suspend fun resolveStreamUrl(videoId: String): String = withContext(Dispatchers.IO) {
        val signatureTimestamp = NewPipeUtils.getSignatureTimestamp(videoId).getOrNull()
        val response = YouTube.player(
            videoId = videoId,
            playlistId = null,
            client = YouTubeClient.WEB_REMIX,
            signatureTimestamp = signatureTimestamp,
            poToken = null,
            setLogin = true,
            authState = YouTube.currentPlaybackAuthState(),
        ).getOrThrow()
        val formats = PlayerFormatResolver.getAdaptiveAudioFormats(response.streamingData)
        require(formats.isNotEmpty()) { "Sem formato de áudio para $videoId" }
        val format = formats.firstOrNull { it.itag == ITAG_OPUS_160K }
            ?: formats.firstOrNull { it.mimeType.contains("opus", ignoreCase = true) }
            ?: formats.maxByOrNull { it.bitrate }
            ?: throw IllegalStateException("Sem formato de áudio para $videoId")
        NewPipeUtils.getStreamUrl(
            format = format,
            videoId = videoId,
            client = YouTubeClient.WEB_REMIX,
        ).getOrThrow()
    }

    private const val ITAG_OPUS_160K = 251
}
