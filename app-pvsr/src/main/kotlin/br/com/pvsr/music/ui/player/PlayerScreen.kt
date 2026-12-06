// PVSR Music — Tela do tocador: capa grande, barra de progresso,
// play/pause, avançar/voltar, repetir, aleatório e a fila.
package br.com.pvsr.music.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pvsr.music.R
import br.com.pvsr.music.data.formatDuration
import br.com.pvsr.music.playback.RepeatMode
import br.com.pvsr.music.ui.common.CoverImage
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted

private val PlayerGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))

@Composable
fun PlayerScreen(onBack: () -> Unit) {
    val viewModel: PlayerViewModel = viewModel()
    val track by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isBuffering by viewModel.isBuffering.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val queueIndex by viewModel.queueIndex.collectAsState()
    val error by viewModel.error.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            CoverImage(
                imageUrl = track?.thumbnailUrl,
                gradient = PlayerGradient,
                iconRes = R.drawable.ic_music_note,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                corner = 16.dp,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = track?.title ?: stringResource(R.string.player_unknown),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )
            Text(
                text = track?.artist ?: "",
                color = PvsrOnSurfaceMuted,
                fontSize = 16.sp,
            )
            viewModel.audioSourceNote(track)?.let { note ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note,
                    color = PvsrGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            val duration = durationMs.coerceAtLeast(1L)
            Slider(
                value = positionMs.coerceIn(0L, duration).toFloat(),
                onValueChange = { viewModel.seekTo(it.toLong()) },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = PvsrGreen,
                    activeTrackColor = PvsrGreen,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = formatDuration((positionMs / 1000).toInt()),
                    color = PvsrOnSurfaceMuted,
                    fontSize = 12.sp,
                )
                Text(
                    text = formatDuration((durationMs / 1000).toInt()),
                    color = PvsrOnSurfaceMuted,
                    fontSize = 12.sp,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = { viewModel.toggleShuffle() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_shuffle),
                        contentDescription = stringResource(
                            if (shuffleEnabled) R.string.player_shuffle_on else R.string.player_shuffle_off,
                        ),
                        tint = if (shuffleEnabled) PvsrGreen else Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                IconButton(onClick = { viewModel.previous() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_skip_previous),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
                IconButton(
                    onClick = { viewModel.togglePlayPause() },
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(PvsrGreen),
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            modifier = Modifier.size(32.dp),
                        )
                    } else {
                        Icon(
                            painter = painterResource(
                                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                            ),
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
                IconButton(onClick = { viewModel.next() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_skip_next),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
                IconButton(onClick = { viewModel.cycleRepeat() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_repeat),
                        contentDescription = viewModel.repeatLabel(repeatMode),
                        tint = if (repeatMode == RepeatMode.OFF) Color.White else PvsrGreen,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            if (isBuffering) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.player_loading),
                    color = PvsrOnSurfaceMuted,
                    fontSize = 13.sp,
                )
            }
            if (!error.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error ?: "",
                    color = Color(0xFFFF8A80),
                    fontSize = 13.sp,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (queue.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.player_queue),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            itemsIndexed(queue, key = { index, item -> "$index-${item.videoId}-${item.spotifyId}" }) { index, item ->
                TrackRow(
                    title = item.title,
                    subtitle = listOfNotNull(
                        item.artist.takeIf { it.isNotBlank() },
                        formatDuration(item.durationSeconds).takeIf { it.isNotBlank() },
                    ).joinToString(" • "),
                    gradient = PlayerGradient,
                    iconRes = R.drawable.ic_music_note,
                    imageUrl = item.thumbnailUrl,
                    badge = if (index == queueIndex) "Tocando" else null,
                    onClick = { viewModel.playIndex(index) },
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
