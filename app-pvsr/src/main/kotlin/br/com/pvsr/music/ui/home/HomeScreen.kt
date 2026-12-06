// PVSR Music — Início com dados REAIS do YouTube Music.
//
// As seções vêm do YouTube.home(): títulos, músicas e playlists de
// verdade, com capas reais. Tocar numa música toca o áudio; tocar num
// cartão de playlist/álbum toca as músicas dele. Sem login também
// funciona (conteúdo anônimo); nada aqui é lista fixa.
package br.com.pvsr.music.ui.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pvsr.music.R
import br.com.pvsr.music.data.HomeSection
import br.com.pvsr.music.data.PlaylistRef
import br.com.pvsr.music.data.formatDuration
import br.com.pvsr.music.ui.common.PlaylistCard
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted
import java.time.LocalTime

private val CardGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))
private val SongGradient = listOf(Color(0xFF00695C), Color(0xFF0B3D1E))

@Composable
fun HomeScreen() {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val playError by viewModel.playError.collectAsState()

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
                state.sections.forEach { section ->
                    item {
                        SectionBlock(
                            section = section,
                            onPlayTrack = { track -> viewModel.play(track, section.songs) },
                            onPlayPlaylist = { playlist -> viewModel.playPlaylist(playlist) },
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionBlock(
    section: HomeSection,
    onPlayTrack: (br.com.pvsr.music.data.Track) -> Unit,
    onPlayPlaylist: (PlaylistRef) -> Unit,
) {
    Text(
        text = section.title,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
    )
    Spacer(modifier = Modifier.height(12.dp))
    if (section.cards.isNotEmpty()) {
        if (section.title.equals("Feito para você", ignoreCase = true)) {
            // Grade fixa 2×2, como no mockup: os 4 primeiros cartões em
            // 2 colunas, sem rolagem horizontal. A Início continua
            // rolando verticalmente como um todo.
            val gridCards = section.cards.take(4)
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
                                onClick = { onPlayPlaylist(card) },
                            )
                        }
                        if (row.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(section.cards, key = { it.playlistId + it.title }) { card ->
                    PlaylistCard(
                        title = card.title,
                        subtitle = card.subtitle ?: "",
                        gradient = CardGradient,
                        iconRes = R.drawable.ic_music_note,
                        imageUrl = card.thumbnailUrl,
                        modifier = Modifier.fillParentMaxWidth(0.45f),
                        onClick = { onPlayPlaylist(card) },
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
    section.songs.forEach { track ->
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
            onClick = { onPlayTrack(track) },
        )
        Spacer(modifier = Modifier.height(12.dp))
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
