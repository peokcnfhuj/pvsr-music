// PVSR Music — ViewModel da tela de Contas: login colando cookie.
// YouTube Music: cookie (+ poToken opcional). Spotify: sp_dc.
// O app nunca pede senha — só os cookies, guardados criptografados.
package br.com.pvsr.music.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.pvsr.music.PvsrApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginState {
    data object Idle : LoginState
    data object Loading : LoginState
    data class Connected(val accountName: String) : LoginState
    data class Error(val message: String?) : LoginState
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val app get() = getApplication<PvsrApp>()
    private val youTubeRepository get() = app.youTubeRepository
    private val spotifyRepository get() = app.spotifyRepository

    private val _youTubeState = MutableStateFlow<LoginState>(LoginState.Idle)
    val youTubeState: StateFlow<LoginState> = _youTubeState.asStateFlow()

    private val _spotifyState = MutableStateFlow<LoginState>(LoginState.Idle)
    val spotifyState: StateFlow<LoginState> = _spotifyState.asStateFlow()

    init {
        refreshStates()
    }

    fun refreshStates() {
        _youTubeState.value = if (youTubeRepository.hasLogin()) {
            LoginState.Connected(youTubeRepository.accountName() ?: "YouTube Music")
        } else {
            LoginState.Idle
        }
        _spotifyState.value = if (spotifyRepository.hasLogin()) {
            LoginState.Connected(spotifyRepository.accountName() ?: "Spotify")
        } else {
            LoginState.Idle
        }
    }

    fun connectYouTube(cookie: String, poToken: String?) {
        _youTubeState.value = LoginState.Loading
        viewModelScope.launch {
            runCatching { youTubeRepository.connectWithCookie(cookie, poToken) }
                .onSuccess { name -> _youTubeState.value = LoginState.Connected(name) }
                .onFailure { error -> _youTubeState.value = LoginState.Error(error.message) }
        }
    }

    fun disconnectYouTube() {
        youTubeRepository.disconnect()
        _youTubeState.value = LoginState.Idle
    }

    fun connectSpotify(spDc: String) {
        _spotifyState.value = LoginState.Loading
        viewModelScope.launch {
            runCatching { spotifyRepository.connectWithSpDc(spDc) }
                .onSuccess { name -> _spotifyState.value = LoginState.Connected(name) }
                .onFailure { error -> _spotifyState.value = LoginState.Error(error.message) }
        }
    }

    fun disconnectSpotify() {
        spotifyRepository.disconnect()
        _spotifyState.value = LoginState.Idle
    }
}
