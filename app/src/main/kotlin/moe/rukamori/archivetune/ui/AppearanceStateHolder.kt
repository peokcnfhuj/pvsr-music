package moe.rukamori.archivetune.ui

import android.graphics.Color
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.data.repository.SettingsRepository
import moe.rukamori.archivetune.ui.state.PlayerUiState

class AppearanceStateHolder(
    private val coroutineScope: CoroutineScope,
    private val settingsRepository: SettingsRepository,
    private val uiStateProvider: () -> PlayerUiState,
    private val updateUiState: ((PlayerUiState) -> PlayerUiState) -> Unit,
) {
    @Volatile
    private var hasExtractedColors = false

    // PVSR Music: acento do tocador sempre verde #1DB954 — nunca muda com a capa do álbum.
    private val pvsrGreen = Color.parseColor("#1DB954")

    init {
        updateUiState { current ->
            current.copy(
                isBlurBackgroundEnabled = settingsRepository.isBlurBackgroundEnabled(),
                isAutoDownloadEnabled = settingsRepository.isAutoDownloadLyricsEnabled(),
                isImmersiveEnabled = settingsRepository.isImmersiveEnabled(),
                showCodecInfo = settingsRepository.isShowCodecInfoEnabled(),
                isAlbumCoverGlowEnabled = settingsRepository.isAlbumCoverGlowEnabled(),
                isLiveBackgroundEnabled = settingsRepository.isLiveBackgroundEnabled(),
                shouldShowWelcome = settingsRepository.isFirstLaunch(),
            )
        }

        coroutineScope.launch {
            val colors = settingsRepository.playerColorsFlow
                .catch { }
                .firstOrNull() ?: return@launch

            if (!hasExtractedColors && (colors.vibrant != null || colors.darkMuted != null || colors.gradient != null)) {
                updateUiState { current ->
                    val isDefault = current.vibrantColor == Color.WHITE &&
                        current.darkMutedColor == Color.parseColor("#282828") &&
                        current.gradientColor == Color.parseColor("#121212")
                    if (isDefault && !hasExtractedColors) {
                        current.copy(
                            vibrantColor = pvsrGreen,
                            darkMutedColor = colors.darkMuted ?: current.darkMutedColor,
                            gradientColor = colors.gradient ?: current.gradientColor,
                        )
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun setAutoDownloadEnabled(enabled: Boolean) {
        settingsRepository.setAutoDownloadLyricsEnabled(enabled)
        updateUiState { it.copy(isAutoDownloadEnabled = enabled) }
    }

    fun toggleAutoDownload() {
        setAutoDownloadEnabled(!uiStateProvider().isAutoDownloadEnabled)
    }

    fun setBlurBackgroundEnabled(enabled: Boolean) {
        settingsRepository.setBlurBackgroundEnabled(enabled)
        updateUiState { it.copy(isBlurBackgroundEnabled = enabled) }
    }

    fun setImmersiveEnabled(enabled: Boolean) {
        settingsRepository.setImmersiveEnabled(enabled)
        updateUiState { it.copy(isImmersiveEnabled = enabled) }
    }

    fun dismissWelcome() {
        settingsRepository.setFirstLaunch(false)
        updateUiState { it.copy(shouldShowWelcome = false) }
    }

    fun toggleCodecInfo() {
        val newValue = !uiStateProvider().showCodecInfo
        settingsRepository.setShowCodecInfoEnabled(newValue)
        updateUiState { it.copy(showCodecInfo = newValue) }
    }

    fun toggleAlbumCoverGlow() {
        val newValue = !uiStateProvider().isAlbumCoverGlowEnabled
        settingsRepository.setAlbumCoverGlowEnabled(newValue)
        updateUiState { it.copy(isAlbumCoverGlowEnabled = newValue) }
    }

    fun toggleLiveBackground() {
        val newValue = !uiStateProvider().isLiveBackgroundEnabled
        settingsRepository.setLiveBackgroundEnabled(newValue)
        updateUiState { it.copy(isLiveBackgroundEnabled = newValue) }
    }

    fun updateColors(vibrant: Int, darkMuted: Int, gradient: Int) {
        hasExtractedColors = true
        updateUiState {
            it.copy(
                vibrantColor = pvsrGreen,
                darkMutedColor = darkMuted,
                gradientColor = gradient,
            )
        }
        coroutineScope.launch {
            settingsRepository.savePlayerColors(pvsrGreen, darkMuted, gradient)
        }
    }

    fun resetColors() {
        updateUiState {
            it.copy(
                vibrantColor = pvsrGreen,
                darkMutedColor = Color.parseColor("#282828"),
                gradientColor = Color.parseColor("#121212"),
            )
        }
    }
}
