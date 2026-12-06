// PVSR Music — resolução da URL de áudio de uma faixa do YouTube Music.
//
// CORREÇÃO (05/12, bug "carrega para sempre e depois dá erro"):
// a versão anterior tentava UM único cliente — WEB_REMIX — sem login e
// sem poToken. O WEB_REMIX é cliente web: o YouTube exige poToken tanto
// na chamada do player (serviceIntegrityDimensions) quanto na URL do
// áudio (parâmetro pot=). Sem login o app não tem poToken nenhum, então
// a URL vinha sem pot=, o googlevideo devolvia 403 e o ExoPlayer ficava
// carregando até dar erro. O catálogo e a busca funcionavam porque
// browse/search não precisam de poToken — só a reprodução precisa.
//
// O YumaPlayer original NUNCA usa o WEB_REMIX sozinho para usuário
// anônimo: a ordem dele (PlaybackFallbackLadderResolver /
// PlaybackClientSelector) é VISIONOS primeiro (fast path), depois os
// clientes sem login (ANDROID_VR_NO_AUTH, IOS, ANDROID_MUSIC...) e o
// WEB_REMIX só por último — e só com login + poToken completo. Este
// arquivo replica essa escada, usando só as APIs públicas do :core:
// YouTube.player / YouTube.visitorData / NewPipeUtils /
// PlayerFormatResolver. Também confere o playabilityStatus (o original
// descarta respostas LOGIN_REQUIRED/ERROR e tenta o próximo cliente),
// tenta os formatos um a um (o original não desiste no primeiro que
// falha) e remenda o cver da URL com a versão do cliente usado (o
// original faz isso em PlaybackStreamUrlDecipher.findUrlOrNull, para
// evitar 403 por versão divergente).
package br.com.pvsr.music.playback

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.YouTubeClient
import moe.rukamori.archivetune.innertube.models.response.PlayerResponse
import moe.rukamori.archivetune.innertube.network.PlaybackAuthState
import moe.rukamori.archivetune.innertube.pages.NewPipeUtils
import moe.rukamori.archivetune.innertube.playback.PlayerFormatResolver

object StreamResolver {
    /**
     * Resolve a URL de áudio tocável para um videoId do YouTube Music.
     * Tenta os clientes na mesma ordem do YumaPlayer original e devolve
     * a primeira URL que resolve. Lança exceção com o motivo de cada
     * tentativa quando nenhum cliente entrega áudio.
     */
    suspend fun resolveStreamUrl(videoId: String): String = withContext(Dispatchers.IO) {
        val authState = ensureVisitorData()
        val canUseLoggedInPlayback = authState.hasPlaybackLoginContext
        val signatureTimestamp = NewPipeUtils.getSignatureTimestamp(videoId).getOrNull()

        val failures = mutableListOf<String>()
        for (client in playbackClientOrder(authState)) {
            val result = runCatching {
                resolveWithClient(videoId, client, signatureTimestamp, authState, canUseLoggedInPlayback)
            }
            val url = result.getOrNull()
            if (url != null) return@withContext url
            failures += result.exceptionOrNull()?.message ?: describe(client)
        }
        throw IllegalStateException(
            "Não consegui tocar esta música. Tentado: ${failures.joinToString("; ")}. " +
                "Se continuar, cole o cookie do YouTube Music na tela de Contas.",
        )
    }

    /**
     * Garante um visitorData antes de qualquer chamada ao player — é o
     * que o original faz em PlaybackAuthCoordinator.ensureVisitorDataReady.
     * Sem ele a chamada nem carrega o cabeçalho X-Goog-Visitor-Id.
     */
    private suspend fun ensureVisitorData(): PlaybackAuthState {
        var authState = YouTube.currentPlaybackAuthState()
        if (!authState.visitorData.isNullOrBlank()) return authState
        val fetched = YouTube.visitorData().getOrNull()?.takeIf { it.isNotBlank() }
        if (fetched != null) {
            YouTube.visitorData = fetched
            authState = YouTube.currentPlaybackAuthState()
        }
        return authState
    }

    /**
     * Ordem de clientes do original para usuário anônimo
     * (PlaybackClientSelector.buildStreamClientOrder): VISIONOS primeiro,
     * depois os clientes que não precisam de login, e o WEB_REMIX só no
     * fim — e só com login + poToken completo (a mesma condição do
     * hasCompleteWebPlaybackPoToken do original).
     */
    private fun playbackClientOrder(authState: PlaybackAuthState): List<YouTubeClient> =
        buildList {
            add(YouTubeClient.VISIONOS)
            add(YouTubeClient.ANDROID_VR_NO_AUTH)
            add(YouTubeClient.IOS)
            add(YouTubeClient.ANDROID_MUSIC)
            if (hasCompleteWebPoToken(authState)) {
                add(YouTubeClient.WEB_REMIX)
            }
        }

    private fun hasCompleteWebPoToken(authState: PlaybackAuthState): Boolean =
        authState.webClientPoTokenEnabled &&
            !authState.resolvePlayerPoToken(YouTubeClient.WEB_REMIX).isNullOrBlank() &&
            !authState.resolveGvsPoToken(YouTubeClient.WEB_REMIX).isNullOrBlank()

    private fun describe(client: YouTubeClient): String =
        "${client.clientName}@${client.clientVersion}"

    private suspend fun resolveWithClient(
        videoId: String,
        client: YouTubeClient,
        signatureTimestamp: Int?,
        authState: PlaybackAuthState,
        canUseLoggedInPlayback: Boolean,
    ): String {
        val response = YouTube.player(
            videoId = videoId,
            playlistId = null,
            client = client,
            signatureTimestamp = signatureTimestamp,
            poToken = null,
            // Igual ao original: login só quando há contexto de login.
            // Com setLogin=true sem cookie o pedido não muda, mas o
            // original nunca liga o login para anônimo.
            setLogin = canUseLoggedInPlayback,
            authState = authState,
        ).getOrNull() ?: throw IllegalStateException("${describe(client)}: sem resposta do YouTube")

        val status = response.playabilityStatus
        if (status.status != "OK") {
            val reason = status.reason?.takeIf { it.isNotBlank() } ?: status.status
            throw IllegalStateException("${describe(client)}: $reason")
        }

        val formats = audioFormatCandidates(response)
        if (formats.isEmpty()) {
            throw IllegalStateException("${describe(client)}: sem formato de áudio")
        }

        var lastError: String? = null
        for (format in formats) {
            val url = NewPipeUtils.getStreamUrl(
                format = format,
                videoId = videoId,
                client = client,
                authState = authState,
            ).getOrNull()
            if (url != null) return patchClientVersion(url, client.clientVersion)
            lastError = "itag ${format.itag} sem URL"
        }
        throw IllegalStateException("${describe(client)}: ${lastError ?: "sem URL de áudio"}")
    }

    /**
     * Candidatos de áudio na ordem do original
     * (PlaybackFormatSelector.selectAudioFormatCandidates): primeiro os
     * formatos com URL direta, depois o Opus 251, depois os demais por
     * bitrate. Formatos sem URL e sem cifra são descartados.
     */
    private fun audioFormatCandidates(
        response: PlayerResponse,
    ): List<PlayerResponse.StreamingData.Format> {
        val formats = PlayerFormatResolver.getAdaptiveAudioFormats(response.streamingData)
            .filter { it.bitrate > 0 && (it.url != null || it.signatureCipher != null || it.cipher != null) }
        val directFirst = formats.sortedWith(
            compareByDescending<PlayerResponse.StreamingData.Format> { it.url != null }
                .thenByDescending { it.itag == ITAG_OPUS_160K }
                .thenByDescending { it.mimeType.contains("opus", ignoreCase = true) }
                .thenByDescending { it.bitrate },
        )
        return directFirst
    }

    /**
     * Remenda o parâmetro cver da URL com a versão do cliente usado —
     * a mesma regra de StreamClientUtils.patchClientVersion do original
     * ("preventing version mismatch 403 errors").
     */
    private fun patchClientVersion(url: String, clientVersion: String): String {
        if (!url.contains("cver=")) return url
        return url.replace(Regex("cver=[^&]+"), "cver=$clientVersion")
    }

    private const val ITAG_OPUS_160K = 251
}
