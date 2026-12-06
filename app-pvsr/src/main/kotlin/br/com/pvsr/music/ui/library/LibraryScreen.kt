// PVSR Music — Biblioteca real: playlists, artistas, álbuns e curtidas
// do YouTube Music e do Spotify, depois do login por cookie.
package br.com.pvsr.music.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pvsr.music.R
import br.com.pvsr.music.data.PlaylistRef
import br.com.pvsr.music.data.Track
import br.com.pvsr.music.data.formatDuration
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted

private val LibraryGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))
private val LikedGradient = listOf(Color(0xFF8E24AA), Color(0xFF311B92))

@Composable
fun LibraryScreen(onLoginClick: () -> Unit) {
    val viewModel: LibraryViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val tab by viewModel.tab.collectAsState()
    val playError by viewModel.playError.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.library_title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Curtidas locais (coração): aparecem sempre, até sem login.
        item {
            Text(
                text = stringResource(R.string.library_local_favorites),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (favorites.isEmpty()) {
                Text(
                    text = stringResource(R.string.library_no_local_favorites),
                    color = PvsrOnSurfaceMuted,
                    fontSize = 14.sp,
                )
            } else {
                favorites.forEach { track ->
                    SongRow(
                        track = track,
                        onClick = { viewModel.play(track, favorites) },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (!playError.isNullOrBlank()) {
            item {
                Text(
                    text = playError ?: "",
                    color = Color(0xFFFF8A80),
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        when (val state = uiState) {
            is LibraryUiState.NotLoggedIn -> {
                item {
                    Text(
                        text = stringResource(R.string.library_placeholder),
                        color = PvsrOnSurfaceMuted,
                        fontSize = 14.sp,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onLoginClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PvsrGreen),
                    ) {
                        Text(
                            text = stringResource(R.string.library_login_button),
                            color = Color.Black,
                        )
                    }
                }
            }
            is LibraryUiState.Loading -> {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                    ) {
                        CircularProgressIndicator(color = PvsrGreen)
                    }
                }
            }
            is LibraryUiState.Error -> {
                item {
                    Text(
                        text = state.message ?: stringResource(R.string.error_loading),
                        color = Color(0xFFFF8A80),
                        fontSize = 14.sp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.load() },
                        colors = ButtonDefaults.buttonColors(containerColor = PvsrGreen),
                    ) {
                        Text(text = stringResource(R.string.retry), color = Color.Black)
                    }
                }
            }
            is LibraryUiState.Success -> {
                item {
                    LazyRow {
                        items(
                            listOf(
                                LibraryTab.PLAYLISTS to R.string.chip_playlists,
                                LibraryTab.ARTISTS to R.string.chip_artists,
                                LibraryTab.ALBUMS to R.string.chip_albums,
                                LibraryTab.LIKED to R.string.chip_liked,
                            ),
                        ) { (itemTab, labelRes) ->
                            val selected = tab == itemTab
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (selected) PvsrGreen else PvsrCard)
                                    .clickable { viewModel.selectTab(itemTab) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    color = if (selected) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                when (tab) {
                    LibraryTab.PLAYLISTS -> {
                        if (state.playlists.isEmpty() && state.spotifyPlaylists.isEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.search_empty),
                                    color = PvsrOnSurfaceMuted,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                        items(state.playlists, key = { it.playlistId }) { playlist ->
                            PlaylistRow(
                                playlist = playlist,
                                onClick = { viewModel.playPlaylist(playlist) },
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        if (state.spotifyPlaylists.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.library_spotify_playlists),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                            items(state.spotifyPlaylists, key = { "sp-${it.spotifyId}" }) { playlist ->
                                PlaylistRow(
                                    playlist = playlist,
                                    onClick = { viewModel.playPlaylist(playlist) },
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                    LibraryTab.ARTISTS -> {
                        items(state.artists, key = { it.id }) { artist ->
                            TrackRow(
                                title = artist.title,
                                subtitle = "",
                                gradient = LibraryGradient,
                                iconRes = R.drawable.ic_music_note,
                                imageUrl = artist.thumbnail,
                                onClick = { viewModel.playArtist(artist.id) },
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                    LibraryTab.ALBUMS -> {
                        items(state.albums, key = { it.playlistId }) { album ->
                            PlaylistRow(
                                playlist = album,
                                onClick = { viewModel.playPlaylist(album) },
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                    LibraryTab.LIKED -> {
                        item {
                            Text(
                                text = stringResource(R.string.library_liked_songs),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        items(state.likedSongs, key = { it.videoId }) { track ->
                            SongRow(
                                track = track,
                                onClick = { viewModel.play(track, state.likedSongs) },
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistRow(playlist: PlaylistRef, onClick: () -> Unit) {
    TrackRow(
        title = playlist.title,
        subtitle = playlist.subtitle ?: "",
        gradient = LibraryGradient,
        iconRes = R.drawable.ic_music_note,
        imageUrl = playlist.thumbnailUrl,
        onClick = onClick,
    )
}

@Composable
private fun SongRow(track: Track, onClick: () -> Unit) {
    TrackRow(
        title = track.title,
        subtitle = listOfNotNull(
            track.artist.takeIf { it.isNotBlank() },
            track.album,
            formatDuration(track.durationSeconds).takeIf { it.isNotBlank() },
        ).joinToString(" • "),
        gradient = LikedGradient,
        iconRes = R.drawable.ic_heart,
        imageUrl = track.thumbnailUrl,
        onClick = onClick,
    )
}
