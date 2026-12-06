// PVSR Music — Início IGUAL ao mockup de referência.
//
// Estrutura fixa, sempre nesta ordem: saudação, "Feito para você" em
// grade 2x2, "Tocando agora em alta" com as músicas mais virais. Os
// títulos das seções são fixos — o que muda é só o conteúdo, que vem
// de verdade do YouTube Music (playlists da Início e paradas oficiais).
// "Ver tudo" expande a seção e vira "Ver menos"; o "..." de cada
// música abre o menu (Tocar agora / Curtir).
package br.com.pvsr.music.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pvsr.music.R
import br.com.pvsr.music.data.formatDuration
import br.com.pvsr.music.ui.common.PlaylistCard
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted
import java.time.LocalTime

private val CardGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))
private val SongGradient = listOf(Color(0xFF00695C), Color(0xFF0B3D1E))

private const val GRID_COLLAPSED_COUNT = 4
private const val TRENDING_COLLAPSED_COUNT = 5
private const val TRENDING_EXPANDED_COUNT = 20

@Composable
fun HomeScreen() {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val playError by viewModel.playError.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    var gridExpanded by remember { mutableStateOf(false) }
    var trendingExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(greetingRes()),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
            )
            Text(
                text = stringResource(R.string.greeting_question),
                color = PvsrOnSurfaceMuted,
                fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.height(24.dp))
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
            is HomeUiState.Loading -> {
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
            is HomeUiState.Error -> {
                item {
                    Text(
                        text = stringResource(R.string.home_error),
                        color = Color.White,
                        fontSize = 15.sp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.load() },
                        colors = ButtonDefaults.buttonColors(containerColor = PvsrGreen),
                    ) {
                        Text(text = stringResource(R.string.retry), color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            is HomeUiState.Success -> {
                if (state.madeForYou.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = stringResource(R.string.section_made_for_you),
                            expanded = gridExpanded,
                            onToggleExpand = { gridExpanded = !gridExpanded },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        // Grade fixa 2x2, como no mockup: os 4 primeiros
                        // cartões em 2 colunas, sem rolagem horizontal. A
                        // Início continua rolando verticalmente como um todo.
                        val gridCards = if (gridExpanded) {
                            state.madeForYou
                        } else {
                            state.madeForYou.take(GRID_COLLAPSED_COUNT)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            gridCards.chunked(2).forEach { row ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    row.forEach { card ->
                                        PlaylistCard(
                                            title = card.title,
                                            subtitle = card.subtitle ?: "",
                                            gradient = CardGradient,
                                            iconRes = R.drawable.ic_music_note,
                                            imageUrl = card.thumbnailUrl,
                                            modifier = Modifier.weight(1f),
                                            onClick = { viewModel.playPlaylist(card) },
                                        )
                                    }
                                    if (row.size < 2) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                if (state.trending.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = stringResource(R.string.section_trending),
                            expanded = trendingExpanded,
                            onToggleExpand = { trendingExpanded = !trendingExpanded },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val tracks = if (trendingExpanded) {
                            state.trending.take(TRENDING_EXPANDED_COUNT)
                        } else {
                            state.trending.take(TRENDING_COLLAPSED_COUNT)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            tracks.forEach { track ->
                                TrackRow(
                                    title = track.title,
                                    subtitle = listOfNotNull(
                                        track.artist.takeIf { it.isNotBlank() },
                                        track.album,
                                        formatDuration(track.durationSeconds).takeIf { it.isNotBlank() },
                                    ).joinToString(" • "),
                                    gradient = SongGradient,
                                    iconRes = R.drawable.ic_music_note,
                                    imageUrl = track.thumbnailUrl,
                                    isFavorite = favoriteIds.contains(track.videoId),
                                    onToggleFavorite = { viewModel.toggleFavorite(track) },
                                    onClick = { viewModel.play(track, state.trending) },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

/** Título da seção à esquerda e "Ver tudo" / "Ver menos" em verde à direita. */
@Composable
private fun SectionHeader(
    title: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(if (expanded) R.string.see_less else R.string.see_all),
            color = PvsrGreen,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            modifier = Modifier.clickable { onToggleExpand() },
        )
    }
}

/** Saudação por horário — à noite mostra "Boa noite,", como na referência. */
private fun greetingRes(): Int {
    val hour = LocalTime.now().hour
    return when (hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..17 -> R.string.greeting_afternoon
        else -> R.string.greeting_evening
    }
}
