// PVSR Music — Pesquisar de verdade: YouTube Music + catálogo do
// Spotify, com resultados tocáveis. O Spotify só cataloga: o áudio de
// qualquer faixa — inclusive a achada no Spotify — vem do YouTube Music.
package br.com.pvsr.music.ui.search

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import br.com.pvsr.music.data.Track
import br.com.pvsr.music.data.formatDuration
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted

private val SearchGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))

/** Atalhos de categoria — cada um roda uma busca de verdade. */
private val CategoryPresets = listOf(
    R.string.search_category_music to "música popular",
    R.string.search_category_podcasts to "podcast",
    R.string.search_category_live to "ao vivo",
    R.string.search_category_charts to "paradas de sucesso",
    R.string.search_category_releases to "lançamentos 2026",
    R.string.search_category_genres to "rock",
)

@Composable
fun SearchScreen() {
    val viewModel: SearchViewModel = viewModel()
    val query by viewModel.query.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.search_title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = query,
                onValueChange = { viewModel.onQueryChange(it) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = PvsrOnSurfaceMuted,
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = PvsrCard,
                    unfocusedContainerColor = PvsrCard,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = PvsrGreen,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.search_placeholder),
                color = PvsrOnSurfaceMuted,
                fontSize = 12.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            LazyRow {
                items(CategoryPresets) { (labelRes, term) ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(PvsrCard)
                            .clickable { viewModel.searchPreset(term) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            color = Color.White,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        when (val state = uiState) {
            is SearchUiState.Idle -> {
                item {
                    Text(
                        text = stringResource(R.string.search_browse),
                        color = PvsrOnSurfaceMuted,
                        fontSize = 14.sp,
                    )
                }
            }
            is SearchUiState.Loading -> {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                    ) {
                        CircularProgressIndicator(color = PvsrGreen)
                    }
                }
            }
            is SearchUiState.Error -> {
                item {
                    Text(
                        text = state.message ?: stringResource(R.string.error_loading),
                        color = Color(0xFFFF8A80),
                        fontSize = 14.sp,
                    )
                }
            }
            is SearchUiState.Success -> {
                if (state.youTubeTracks.isEmpty() && state.spotifyTracks.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.search_empty),
                            color = PvsrOnSurfaceMuted,
                            fontSize = 14.sp,
                        )
                    }
                }
                if (state.youTubeTracks.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.search_section_youtube),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    items(state.youTubeTracks, key = { it.videoId }) { track ->
                        ResultRow(
                            track = track,
                            onClick = { viewModel.play(track, state.youTubeTracks) },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                if (state.spotifyTracks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.search_section_spotify),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                        Text(
                            text = stringResource(R.string.search_spotify_note),
                            color = PvsrOnSurfaceMuted,
                            fontSize = 12.sp,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    items(state.spotifyTracks, key = { "sp-${it.spotifyId}" }) { track ->
                        ResultRow(
                            track = track,
                            badge = "Spotify",
                            onClick = { viewModel.play(track, state.spotifyTracks) },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(track: Track, badge: String? = null, onClick: () -> Unit) {
    TrackRow(
        title = track.title,
        subtitle = listOfNotNull(
            track.artist.takeIf { it.isNotBlank() },
            track.album,
            formatDuration(track.durationSeconds).takeIf { it.isNotBlank() },
        ).joinToString(" • "),
        gradient = SearchGradient,
        iconRes = R.drawable.ic_music_note,
        imageUrl = track.thumbnailUrl,
        badge = badge,
        onClick = onClick,
    )
}
