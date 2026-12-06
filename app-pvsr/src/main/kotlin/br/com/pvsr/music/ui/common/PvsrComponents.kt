package br.com.pvsr.music.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pvsr.music.R
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrGreenBright
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted
import coil3.compose.AsyncImage

/**
 * Marca DENTRO do app: onda de som verde (barrinhas, ic_waveform.xml),
 * igual ao mockup de referência. Nada de círculo, nada da nota Pmusic
 * no cabeçalho — a logo Pmusic (nota) só é o ícone do aplicativo na
 * tela inicial do celular, nunca dentro do app.
 */
@Composable
fun PvsrLogoMark(size: Dp = 40.dp) {
    Image(
        painter = painterResource(R.drawable.ic_waveform),
        contentDescription = stringResource(R.string.app_name),
        modifier = Modifier.size(size),
    )
}

/**
 * Cabeçalho da marca, igual ao do mockup: onda de som verde + "PVSR
 * Music" à esquerda e a lupa de busca e o avatar à direita, direto
 * sobre o fundo preto — sem cartão cinza atrás.
 * Fica no topo de todas as telas (topBar do Scaffold).
 */
@Composable
fun BrandHeader(onSearchClick: (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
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
        if (onSearchClick != null) {
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.search_title),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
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

/**
 * Capa de playlist/faixa desenhada em código: gradiente + ícone grande
 * translúcido. É o fundo de reserva do CoverImage quando não há foto.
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

/**
 * Capa real: foto da capa (URL do YouTube Music / Spotify) por cima do
 * gradiente. Sem URL, vira o CoverArt de gradiente. O gradiente fica
 * atrás também enquanto a foto carrega ou se ela falhar.
 */
@Composable
fun CoverImage(
    imageUrl: String?,
    gradient: List<Color>,
    @DrawableRes iconRes: Int,
    modifier: Modifier,
    corner: Dp = 8.dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(Brush.linearGradient(colors = gradient)),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.35f),
            modifier = Modifier.size(28.dp),
        )
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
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

/** Cartão de playlist da grade "Feito para você", igual ao do mockup:
 *  capa quadrada centralizada dentro do cartão e título e subtítulo
 *  centralizados embaixo dela. */
@Composable
fun PlaylistCard(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PvsrCard)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
    ) {
        CoverImage(
            imageUrl = imageUrl,
            gradient = gradient,
            iconRes = iconRes,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(12.dp),
            corner = 8.dp,
        )
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Text(
            text = subtitle,
            color = PvsrOnSurfaceMuted,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

/** Linha de faixa da seção "Tocando agora em alta" / listas.
 *  Com onToggleFavorite, mostra o "..." do mockup, que abre o menu
 *  (Tocar agora / Curtir ou Descurtir). Sem ele, a linha fica como
 *  antes — por isso as outras telas não mudam nada. */
@Composable
fun TrackRow(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    @DrawableRes iconRes: Int,
    showPlayButton: Boolean = false,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    badge: String? = null,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PvsrCard)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(12.dp),
    ) {
        CoverImage(
            imageUrl = imageUrl,
            gradient = gradient,
            iconRes = iconRes,
            modifier = Modifier.size(56.dp),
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
            if (!badge.isNullOrBlank()) {
                Text(
                    text = badge,
                    color = PvsrGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (showPlayButton) {
            Spacer(modifier = Modifier.width(12.dp))
            GreenPlayButton(56.dp)
        }
        if (onToggleFavorite != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = stringResource(R.string.more_options),
                        tint = PvsrOnSurfaceMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    if (onClick != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_play_now)) },
                            onClick = {
                                menuExpanded = false
                                onClick()
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (isFavorite) R.string.menu_unfavorite
                                    else R.string.menu_favorite,
                                ),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleFavorite()
                        },
                    )
                }
            }
        }
    }
}
