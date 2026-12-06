package br.com.pvsr.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Verde Spotify, fixo como cor da marca. Sem cor dinâmica por capa de álbum:
// foi a cor dinâmica que deixou o botão azul no app antigo (rebrand).
val PvsrGreen = Color(0xFF1DB954)
val PvsrGreenBright = Color(0xFF1ED760)
// Preto espacial: fundo preto puro, como no mockup de referência.
val PvsrBackground = Color(0xFF000000)
val PvsrSurface = Color(0xFF1E1E1E)
val PvsrCard = Color(0xFF282828)
val PvsrOnBackground = Color(0xFFFFFFFF)
val PvsrOnSurfaceMuted = Color(0xFFB3B3B3)

private val PvsrColorScheme = darkColorScheme(
    primary = PvsrGreen,
    onPrimary = Color.Black,
    secondary = PvsrGreen,
    onSecondary = Color.Black,
    background = PvsrBackground,
    onBackground = PvsrOnBackground,
    surface = PvsrSurface,
    onSurface = PvsrOnBackground,
    surfaceVariant = PvsrSurface,
    onSurfaceVariant = PvsrOnSurfaceMuted,
    surfaceContainer = PvsrCard,
    surfaceContainerHigh = PvsrCard,
)

@Composable
fun PVSRMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PvsrColorScheme,
        content = content,
    )
}
