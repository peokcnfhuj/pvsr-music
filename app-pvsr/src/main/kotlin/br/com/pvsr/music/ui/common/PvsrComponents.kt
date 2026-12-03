package br.com.pvsr.music.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pvsr.music.R
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrGreenBright
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted
import br.com.pvsr.music.ui.theme.PvsrSurface

/**
 * Marca do PVSR Music: círculo verde com três barras de som pretas.
 * Ecoa o logo da referência (barras de som dentro do círculo verde).
 */
@Composable
fun PvsrLogoMark(size: Dp = 40.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(PvsrGreen),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(size * 0.28f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black),
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(size * 0.45f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black),
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(size * 0.34f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black),
            )
        }
    }
}

/**
 * Cabeçalho da marca, igual ao da referência: cartão arredondado com o logo
 * e "PVSR Music" à esquerda e o avatar à direita. Fica no topo de todas as
 * telas (topBar do Scaffold).
 */
@Composable
fun BrandHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PvsrSurface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            PvsrLogoMark(40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF535353)),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_person),
                    contentDescription = null,
                    tint = Color(0xFF121212),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/**
 * Capa de playlist/faixa desenhada em código: gradiente + ícone grande
 * translúcido. Sem imagens externas — as capas reais chegam com os dados
 * na Fase 2.
 */
@Composable
fun CoverArt(
    gradient: List<Color>,
    @DrawableRes iconRes: Int,
    size: Dp,
    corner: Dp = 8.dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(Brush.linearGradient(colors = gradient)),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.35f),
            modifier = Modifier.size(size * 0.45f),
        )
    }
}

/** Botão redondo verde grande de play, igual ao da referência. */
@Composable
fun GreenPlayButton(size: Dp = 56.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(PvsrGreenBright),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_play),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

/** Cartão de playlist da grade "Feito para você". */
@Composable
fun PlaylistCard(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PvsrCard)
            .padding(10.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(colors = gradient)),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(56.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            color = PvsrOnSurfaceMuted,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Linha de faixa da seção "Tocando agora em alta" / listas. */
@Composable
fun TrackRow(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    @DrawableRes iconRes: Int,
    showPlayButton: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PvsrCard)
            .padding(12.dp),
    ) {
        CoverArt(
            gradient = gradient,
            iconRes = iconRes,
            size = 56.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = PvsrOnSurfaceMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showPlayButton) {
            Spacer(modifier = Modifier.width(12.dp))
            GreenPlayButton(56.dp)
        }
    }
}
