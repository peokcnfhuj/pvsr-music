// PVSR Music — curtidas locais (coração do mini-player e das faixas).
//
// Guarda as músicas curtidas neste aparelho, em SharedPreferences comum
// (não é dado de login, então não precisa de criptografia). A lista fica
// na memória como StateFlow para o coração reagir na hora, e é salva no
// disco a cada toque — fechar o app não perde as curtidas.
package br.com.pvsr.music.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavoritesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("pvsr_favorites", Context.MODE_PRIVATE)

    private val _favoriteIds = MutableStateFlow(readIds())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _favorites = MutableStateFlow(readFavorites())
    val favorites: StateFlow<List<Track>> = _favorites.asStateFlow()

    fun isFavorite(videoId: String): Boolean =
        videoId.isNotBlank() && _favoriteIds.value.contains(videoId)

    /** Liga/desliga a curtida de uma faixa e salva na hora. */
    fun toggle(track: Track) {
        if (track.videoId.isBlank()) return
        val ids = _favoriteIds.value.toMutableSet()
        val list = _favorites.value.toMutableList()
        if (ids.contains(track.videoId)) {
            ids.remove(track.videoId)
            list.removeAll { it.videoId == track.videoId }
        } else {
            ids.add(track.videoId)
            list.add(0, track)
        }
        prefs.edit()
            .putStringSet(KEY_IDS, ids)
            .putStringSet(KEY_TRACKS, list.map { it.encode() }.toSet())
            .apply()
        _favoriteIds.value = ids
        _favorites.value = list
    }

    private fun readIds(): Set<String> =
        prefs.getStringSet(KEY_IDS, emptySet())?.toSet() ?: emptySet()

    private fun readFavorites(): List<Track> =
        prefs.getStringSet(KEY_TRACKS, emptySet()).orEmpty().mapNotNull { it.decodeTrack() }

    /** Um campo por linha, separados por \u001F (nunca aparece em título). */
    private fun Track.encode(): String = listOf(
        videoId,
        title,
        artist,
        album ?: "",
        durationSeconds?.toString() ?: "",
        thumbnailUrl ?: "",
    ).joinToString(SEP)

    private fun String.decodeTrack(): Track? {
        val parts = split(SEP)
        if (parts.size != 6) return null
        return Track(
            videoId = parts[0].takeIf { it.isNotBlank() } ?: return null,
            title = parts[1],
            artist = parts[2],
            album = parts[3].takeIf { it.isNotBlank() },
            durationSeconds = parts[4].toIntOrNull(),
            thumbnailUrl = parts[5].takeIf { it.isNotBlank() },
        )
    }

    companion object {
        private const val KEY_IDS = "favorite_ids"
        private const val KEY_TRACKS = "favorite_tracks"
        private const val SEP = "\u001F"
    }
}
