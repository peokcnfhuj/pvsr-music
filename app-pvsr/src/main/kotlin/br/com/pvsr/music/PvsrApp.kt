// PVSR Music — Application.
//
// Na abertura: registra os motores de decifra (QuickJS + Rhino), fixa o
// locale do YouTube Music em pt-BR, instala o atualizador de hashes do
// Spotify, restaura as sessões salvas (cookie do YouTube, sp_dc do
// Spotify) e cria os repositórios usados pelas telas.
package br.com.pvsr.music

import android.app.Application
import br.com.pvsr.music.cipher.CipherInit
import br.com.pvsr.music.data.FavoritesStore
import br.com.pvsr.music.data.SessionStore
import br.com.pvsr.music.data.SpotifyRepository
import br.com.pvsr.music.data.YouTubeRepository
import br.com.pvsr.music.playback.PlayerRepository
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.YouTubeLocale
import moe.rukamori.archivetune.spotify.Spotify
import moe.rukamori.archivetune.spotify.SpotifyGraphqlClient
import moe.rukamori.archivetune.spotify.SpotifyHashDiscovery
import moe.rukamori.archivetune.spotify.SpotifyHashRefresher
import java.io.File

class PvsrApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    lateinit var sessionStore: SessionStore
        private set
    lateinit var favoritesStore: FavoritesStore
        private set
    lateinit var youTubeRepository: YouTubeRepository
        private set
    lateinit var spotifyRepository: SpotifyRepository
        private set
    lateinit var playerRepository: PlayerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        CipherInit.init(this)
        YouTube.locale = YouTubeLocale(gl = "BR", hl = "pt")
        installSpotifyHashRefresher()

        sessionStore = SessionStore(this)
        favoritesStore = FavoritesStore(this)
        youTubeRepository = YouTubeRepository(sessionStore)
        spotifyRepository = SpotifyRepository(sessionStore, youTubeRepository)
        playerRepository = PlayerRepository(this, spotifyRepository, youTubeRepository, applicationScope)

        youTubeRepository.restoreSession()
        applicationScope.launch {
            // Busca o visitorData em segundo plano para a primeira música
            // não pagar esse custo (não faz nada se já houver um salvo).
            runCatching { youTubeRepository.ensureVisitorData() }
            runCatching { spotifyRepository.ensureToken() }
        }
    }

    private fun installSpotifyHashRefresher() {
        Spotify.hashRefresher = SpotifyHashRefresher(
            discovery = SpotifyHashDiscovery(
                fetch = { url ->
                    SpotifyGraphqlClient.gqlClient.get(url) {
                        header(HttpHeaders.Accept, "*/*")
                    }.bodyAsText()
                },
            ),
            store = File(filesDir, "spotify_gql_hashes.json"),
        )
    }
}
