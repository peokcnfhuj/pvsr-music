// PVSR Music — Contas: login colando o cookie.
// YouTube Music: cookie (+ poToken opcional). Spotify: sp_dc.
// O app nunca pede senha — só os cookies, guardados criptografados
// neste aparelho. Ao conectar, o campo colado é limpo da tela.
package br.com.pvsr.music.ui.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pvsr.music.R
import br.com.pvsr.music.ui.theme.PvsrCard
import br.com.pvsr.music.ui.theme.PvsrGreen
import br.com.pvsr.music.ui.theme.PvsrOnSurfaceMuted

@Composable
fun LoginScreen(onBack: () -> Unit) {
    val viewModel: LoginViewModel = viewModel()
    val youTubeState by viewModel.youTubeState.collectAsState()
    val spotifyState by viewModel.spotifyState.collectAsState()

    var youTubeCookie by remember { mutableStateOf("") }
    var youTubePoToken by remember { mutableStateOf("") }
    var spotifySpDc by remember { mutableStateOf("") }

    // Ao conectar, limpa o que foi colado — o cookie não fica na tela.
    LaunchedEffect(youTubeState) {
        if (youTubeState is LoginState.Connected) {
            youTubeCookie = ""
            youTubePoToken = ""
        }
    }
    LaunchedEffect(spotifyState) {
        if (spotifyState is LoginState.Connected) {
            spotifySpDc = ""
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        item {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = stringResource(R.string.login_title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_never_password),
                color = PvsrOnSurfaceMuted,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Text(
                text = stringResource(R.string.login_youtube_title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_youtube_steps),
                color = PvsrOnSurfaceMuted,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AccountStatus(state = youTubeState, connectedRes = R.string.login_youtube_connected)
            Spacer(modifier = Modifier.height(12.dp))
            if (youTubeState !is LoginState.Connected) {
                TextField(
                    value = youTubeCookie,
                    onValueChange = { youTubeCookie = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.login_youtube_cookie_hint),
                            color = PvsrOnSurfaceMuted,
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = youTubePoToken,
                    onValueChange = { youTubePoToken = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.login_youtube_potoken_hint),
                            color = PvsrOnSurfaceMuted,
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.connectYouTube(
                            youTubeCookie.trim(),
                            youTubePoToken.trim().ifBlank { null },
                        )
                    },
                    enabled = youTubeCookie.isNotBlank() && youTubeState !is LoginState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = PvsrGreen),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.login_youtube_connect),
                        color = Color.Black,
                    )
                }
            } else {
                OutlinedButton(
                    onClick = { viewModel.disconnectYouTube() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.login_disconnect),
                        color = Color.White,
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }

        item {
            Text(
                text = stringResource(R.string.login_spotify_title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_spotify_steps),
                color = PvsrOnSurfaceMuted,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AccountStatus(state = spotifyState, connectedRes = R.string.login_spotify_connected)
            Spacer(modifier = Modifier.height(12.dp))
            if (spotifyState !is LoginState.Connected) {
                TextField(
                    value = spotifySpDc,
                    onValueChange = { spotifySpDc = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.login_spotify_spdc_hint),
                            color = PvsrOnSurfaceMuted,
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.connectSpotify(spotifySpDc.trim()) },
                    enabled = spotifySpDc.isNotBlank() && spotifyState !is LoginState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = PvsrGreen),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.login_spotify_connect),
                        color = Color.Black,
                    )
                }
            } else {
                OutlinedButton(
                    onClick = { viewModel.disconnectSpotify() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.login_disconnect),
                        color = Color.White,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AccountStatus(state: LoginState, @androidx.annotation.StringRes connectedRes: Int) {
    when (state) {
        is LoginState.Loading -> {
            Column {
                CircularProgressIndicator(color = PvsrGreen, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.login_connecting),
                    color = PvsrOnSurfaceMuted,
                    fontSize = 13.sp,
                )
            }
        }
        is LoginState.Connected -> {
            Text(
                text = stringResource(connectedRes) + " • " + state.accountName,
                color = PvsrGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        is LoginState.Error -> {
            Text(
                text = state.message ?: stringResource(R.string.login_error_cookie),
                color = Color(0xFFFF8A80),
                fontSize = 13.sp,
            )
        }
        is LoginState.Idle -> {
            Text(
                text = stringResource(R.string.login_not_connected),
                color = PvsrOnSurfaceMuted,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun fieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = PvsrCard,
    unfocusedContainerColor = PvsrCard,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    cursorColor = PvsrGreen,
)
