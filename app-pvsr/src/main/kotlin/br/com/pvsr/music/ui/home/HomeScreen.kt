package br.com.pvsr.music.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pvsr.music.R
import br.com.pvsr.music.ui.common.PlaylistCard
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted
import java.time.LocalTime

// Capas em gradiente (código, sem imagens): as capas reais chegam com os
// dados na Fase 2. Cada playlist tem sua cor, como na referência.
private val LikedGradient = listOf(Color(0xFF8E24AA), Color(0xFF311B92))
private val DiscoverGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))
private val RockGradient = listOf(Color(0xFFFF7043), Color(0xFF5D1A0A))
private val LofiGradient = listOf(Color(0xFF8D6E63), Color(0xFF3E2723))
private val RadarGradient = listOf(Color(0xFF1B5E20), Color(0xFF0B3D1E))
private val LevitarGradient = listOf(Color(0xFF00695C), Color(0xFF0B3D1E))

@Composable
fun HomeScreen() {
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
        item {
            Text(
                text = stringResource(R.string.section_made_for_you),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                PlaylistCard(
                    title = stringResource(R.string.playlist_liked),
                    subtitle = stringResource(R.string.playlist_liked_sub),
                    gradient = LikedGradient,
                    iconRes = R.drawable.ic_heart,
                    modifier = Modifier.weight(1f),
                )
                PlaylistCard(
                    title = stringResource(R.string.playlist_discover),
                    subtitle = stringResource(R.string.playlist_discover_sub),
                    gradient = DiscoverGradient,
                    iconRes = R.drawable.ic_music_note,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                PlaylistCard(
                    title = stringResource(R.string.playlist_rock),
                    subtitle = stringResource(R.string.playlist_rock_sub),
                    gradient = RockGradient,
                    iconRes = R.drawable.ic_music_note,
                    modifier = Modifier.weight(1f),
                )
                PlaylistCard(
                    title = stringResource(R.string.playlist_lofi),
                    subtitle = stringResource(R.string.playlist_lofi_sub),
                    gradient = LofiGradient,
                    iconRes = R.drawable.ic_music_note,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Text(
                text = stringResource(R.string.section_trending),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        item {
            TrackRow(
                title = stringResource(R.string.track_radar),
                subtitle = stringResource(R.string.track_radar_sub),
                gradient = RadarGradient,
                iconRes = R.drawable.ic_music_note,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrackRow(
                title = stringResource(R.string.track_levitar),
                subtitle = stringResource(R.string.track_levitar_sub),
                gradient = LevitarGradient,
                iconRes = R.drawable.ic_music_note,
                showPlayButton = true,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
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
