package br.com.pvsr.music

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.pvsr.music.ui.common.BrandHeader
import br.com.pvsr.music.ui.common.CoverImage
import br.com.pvsr.music.ui.home.HomeScreen
import br.com.pvsr.music.ui.library.LibraryScreen
import br.com.pvsr.music.ui.login.LoginScreen
import br.com.pvsr.music.ui.player.PlayerScreen
import br.com.pvsr.music.ui.player.PlayerViewModel
import br.com.pvsr.music.ui.search.SearchScreen
import br.com.pvsr.music.ui.theme.PVSRMusicTheme
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrGreenBright
import br.com.pvsr.music.update.AppUpdate
import br.com.pvsr.music.update.UpdateChecker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PVSRMusicTheme {
                MainScreen()
            }
        }
    }
}

private sealed class Destination(val route: String, val labelRes: Int, val iconRes: Int) {
    data object Home : Destination("home", R.string.nav_home, R.drawable.ic_home)
    data object Search : Destination("search", R.string.nav_search, R.drawable.ic_search)
    data object Library : Destination("library", R.string.nav_library, R.drawable.ic_library)
}

private const val PlayerRoute = "player"
private const val LoginRoute = "login"

@Composable
private fun MainScreen() {
    val navController = rememberNavController()
    val destinations = listOf(Destination.Home, Destination.Search, Destination.Library)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isMainTab = destinations.any { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }
    val playerViewModel: PlayerViewModel = viewModel()

    RequestNotificationPermission()

    /** Aviso de atualização: confere a release mais recente no GitHub ao
     *  abrir o app. Nunca trava nada — sem rede, só não aparece. */
    val context = LocalContext.current
    val updateScope = rememberCoroutineScope()
    var pendingUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var updateDownloading by remember { mutableStateOf(false) }
    var updateDownloadError by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val found = UpdateChecker.checkForUpdate()
        if (found != null && !UpdateChecker.wasDismissed(context, found.version)) {
            pendingUpdate = found
        }
    }

    /** Troca de aba guardando o estado da aba anterior (volta como estava). */
    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            if (isMainTab) {
                BrandHeader(onSearchClick = { navigateToTab(Destination.Search.route) })
            }
        },
        bottomBar = {
            if (isMainTab) {
                Column {
                    MiniPlayer(
                        playerViewModel = playerViewModel,
                        onOpenPlayer = { navController.navigate(PlayerRoute) },
                    )
                    NavigationBar(containerColor = Color.Black) {
                        destinations.forEach { destination ->
                            val selected =
                                currentDestination?.hierarchy?.any { it.route == destination.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(destination.route) },
                                icon = {
                                    Icon(
                                        painter = painterResource(destination.iconRes),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                                label = { Text(stringResource(destination.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = PvsrGreen,
                                    selectedIconColor = PvsrGreen,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.surface,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destination.Home.route) { HomeScreen() }
            composable(Destination.Search.route) { SearchScreen() }
            composable(Destination.Library.route) {
                LibraryScreen(onLoginClick = { navController.navigate(LoginRoute) })
            }
            composable(PlayerRoute) {
                PlayerScreen(onBack = { navController.popBackStack() })
            }
            composable(LoginRoute) {
                LoginScreen(onBack = { navController.popBackStack() })
            }
        }

        pendingUpdate?.let { appUpdate ->
            UpdateDialog(
                update = appUpdate,
                downloading = updateDownloading,
                downloadError = updateDownloadError,
                onDismiss = {
                    UpdateChecker.markDismissed(context, appUpdate.version)
                    pendingUpdate = null
                },
                onDownload = {
                    updateDownloading = true
                    updateDownloadError = false
                    updateScope.launch {
                        val apk = UpdateChecker.downloadApk(context, appUpdate)
                        updateDownloading = false
                        if (apk != null) {
                            UpdateChecker.markDismissed(context, appUpdate.version)
                            pendingUpdate = null
                            UpdateChecker.installApk(context, apk)
                        } else {
                            updateDownloadError = true
                        }
                    }
                },
            )
        }
    }
}

/** Mini-player de verdade: mostra a faixa tocando e o play/pause funciona.
 *  Barra verde flutuante, igual ao mockup de referência: fundo verde
 *  #1DB954, texto preto, coração (curtir de verdade, salvo no aparelho)
 *  e botão redondo preto com o ícone verde. */
@Composable
private fun MiniPlayer(playerViewModel: PlayerViewModel, onOpenPlayer: () -> Unit) {
    val track by playerViewModel.currentTrack.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val favoriteIds by playerViewModel.favoritesStore.favoriteIds.collectAsState()
    val current = track ?: return
    val isFavorite = current.videoId.isNotBlank() && favoriteIds.contains(current.videoId)
    Surface(
        color = PvsrGreen,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
            .clickable { onOpenPlayer() },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            CoverImage(
                imageUrl = current.thumbnailUrl,
                gradient = listOf(Color(0xFF00695C), Color(0xFF0B3D1E)),
                iconRes = R.drawable.ic_music_note,
                modifier = Modifier.size(48.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = current.title,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = current.artist,
                    color = Color.Black.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = { playerViewModel.toggleFavorite(current) },
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    painter = painterResource(
                        if (isFavorite) R.drawable.ic_heart else R.drawable.ic_heart_outline,
                    ),
                    contentDescription = stringResource(
                        if (isFavorite) R.string.menu_unfavorite else R.string.menu_favorite,
                    ),
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .clickable { playerViewModel.togglePlayPause() },
            ) {
                Icon(
                    painter = painterResource(
                        if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                    ),
                    contentDescription = null,
                    tint = PvsrGreenBright,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/** Android 13+ exige pedir a permissão para mostrar a notificação do player. */
@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* O player funciona sem a notificação; só some o controle dela. */ }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** Aviso de nova versão: baixa o APK e abre o instalador do sistema.
 *  A atualização instala por cima — não precisa desinstalar. */
@Composable
private fun UpdateDialog(
    update: AppUpdate,
    downloading: Boolean,
    downloadError: Boolean,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.update_title)) },
        text = {
            Column {
                Text(stringResource(R.string.update_message, update.version))
                if (downloadError) {
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.update_error),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDownload, enabled = !downloading) {
                if (downloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.update_downloading))
                } else {
                    Text(stringResource(R.string.update_download))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !downloading) {
                Text(stringResource(R.string.update_later))
            }
        },
    )
}
