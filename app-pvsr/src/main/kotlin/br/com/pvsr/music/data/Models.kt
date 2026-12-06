// PVSR Music — modelos de UI.
//
// Um só modelo de faixa para as duas fontes: o YouTube Music toca o áudio
// e o Spotify é só catálogo (o áudio de uma faixa achada pelo Spotify vem
// do YouTube Music, casando título + artista — ver SpotifyRepository).
package br.com.pvsr.music.data

enum class TrackSource {
    YOUTUBE_MUSIC,
    SPOTIFY,
}

data class Track(
    /** videoId do YouTube Music — é o que o player resolve para tocar. */
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationSeconds: Int?,
    val thumbnailUrl: String?,
    val source: TrackSource = TrackSource.YOUTUBE_MUSIC,
    /** id da faixa no Spotify, quando ela veio de lá (para exibir a origem). */
    val spotifyId: String? = null,
)

enum class CardKind {
    PLAYLIST,
    ALBUM,
}

data class PlaylistRef(
    /** id aceito por YouTube.playlist() / YouTube.albumSongs(). */
    val playlistId: String,
    val title: String,
    val subtitle: String?,
    val thumbnailUrl: String?,
    val kind: CardKind,
    val source: TrackSource = TrackSource.YOUTUBE_MUSIC,
    val spotifyId: String? = null,
)

data class HomeSection(
    val title: String,
    val songs: List<Track>,
    val cards: List<PlaylistRef>,
)

fun formatDuration(seconds: Int?): String {
    if (seconds == null || seconds <= 0) return ""
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
