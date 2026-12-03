package br.com.pvsr.music.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pvsr.music.R
import br.com.pvsr.music.ui.common.TrackRow
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted

// Mesmos gradientes da Início — a mesma playlist tem a mesma capa em
// todas as telas.
private val LikedGradient = listOf(Color(0xFF8E24AA), Color(0xFF311B92))
private val DiscoverGradient = listOf(Color(0xFF1DB954), Color(0xFF0B3D1E))
private val RockGradient = listOf(Color(0xFFFF7043), Color(0xFF5D1A0A))
private val LofiGradient = listOf(Color(0xFF8D6E63), Color(0xFF3E2723))
private val RadarGradient = listOf(Color(0xFF1B5E20), Color(0xFF0B3D1E))

@Composable
fun LibraryScreen() {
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
                fontSize = 24.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilterChip(
                    text = stringResource(R.string.chip_playlists),
                    selected = true,
                )
                FilterChip(
                    text = stringResource(R.string.chip_artists),
                    selected = false,
                )
                FilterChip(
                    text = stringResource(R.string.chip_albums),
                    selected = false,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            TrackRow(
                title = stringResource(R.string.playlist_liked),
                subtitle = stringResource(R.string.playlist_liked_sub),
                gradient = LikedGradient,
                iconRes = R.drawable.ic_heart,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrackRow(
                title = stringResource(R.string.playlist_discover),
                subtitle = stringResource(R.string.playlist_discover_sub),
                gradient = DiscoverGradient,
                iconRes = R.drawable.ic_music_note,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrackRow(
                title = stringResource(R.string.playlist_rock),
                subtitle = stringResource(R.string.playlist_rock_sub),
                gradient = RockGradient,
                iconRes = R.drawable.ic_music_note,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrackRow(
                title = stringResource(R.string.playlist_lofi),
                subtitle = stringResource(R.string.playlist_lofi_sub),
                gradient = LofiGradient,
                iconRes = R.drawable.ic_music_note,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrackRow(
                title = stringResource(R.string.track_radar),
                subtitle = stringResource(R.string.track_radar_sub),
                gradient = RadarGradient,
                iconRes = R.drawable.ic_music_note,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.library_placeholder),
                color = PvsrOnSurfaceMuted,
                fontSize = 12.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) PvsrGreen else PvsrCard)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            color = if (selected) Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}
