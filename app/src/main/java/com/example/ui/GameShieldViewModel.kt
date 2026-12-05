package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.GameShieldApplication
import com.example.data.ActivationSource
import com.example.data.CallBlockMode
import com.example.data.DeviceCompatibilityInfo
import com.example.data.FloatingEdge
import com.example.data.GameProfile
import com.example.data.PermissionSnapshot
import com.example.data.SessionState
import com.example.data.ShieldConfig
import com.example.util.InstalledAppInfo
import com.example.util.InstalledAppsScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameShieldUiState(
    val config: ShieldConfig = ShieldConfig(),
    val games: List<GameProfile> = emptyList(),
    val session: SessionState = SessionState(),
    val permissions: PermissionSnapshot = PermissionSnapshot(),
    val deviceInfo: DeviceCompatibilityInfo? = null,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isScanningApps: Boolean = false,
    val statusBannerMessage: String? = null
)

class GameShieldViewModel(application: Application) : AndroidViewModel(application) {

    private val controller = GameShieldApplication.getController(application)
    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isScanningApps = MutableStateFlow(false)
    private val _statusBannerMessage = MutableStateFlow<String?>(null)

    private data class PickerAux(
        val installedApps: List<InstalledAppInfo>,
        val isScanning: Boolean,
        val bannerMessage: String?
    )

    private val auxFlow = combine(
        _installedApps,
        _isScanningApps,
        _statusBannerMessage
    ) { apps, scanning, msg ->
        PickerAux(apps, scanning, msg)
    }

    val uiState: StateFlow<GameShieldUiState> = combine(
        controller.config,
        controller.games,
        controller.sessionState,
        controller.permissions,
        auxFlow
    ) { cfg, games, session, perms, aux ->
        GameShieldUiState(
            config = cfg,
            games = games,
            session = session,
            permissions = perms,
            deviceInfo = controller.deviceInfo,
            installedApps = aux.installedApps,
            isScanningApps = aux.isScanning,
            statusBannerMessage = aux.bannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameShieldUiState(deviceInfo = controller.deviceInfo)
    )

    init {
        viewModelScope.launch {
            controller.autoScanAndImportGames()
            refreshInstalledApps()
        }
    }

    fun refreshPermissions() {
        controller.refreshPermissions()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isScanningApps.value = true
            _installedApps.value = InstalledAppsScanner.scanLaunchableApps(getApplication())
            _isScanningApps.value = false
        }
    }

    fun autoScanAndImportGames() {
        viewModelScope.launch {
            _isScanningApps.value = true
            val importedCount = controller.autoScanAndImportGames()
            _installedApps.value = InstalledAppsScanner.scanLaunchableApps(getApplication())
            _isScanningApps.value = false
            _statusBannerMessage.value = if (importedCount > 0) {
                "Added $importedCount detected game${if (importedCount == 1) "" else "s"}."
            } else {
                "All detected games are already in your Arena."
            }
        }
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun addGame(app: InstalledAppInfo) {
        controller.addGame(app)
    }

    fun removeGame(packageName: String) {
        controller.removeGame(packageName)
    }

    fun launchGame(game: GameProfile) {
        val launched = controller.launchGameWithShield(game.packageName, game.appName)
        if (!launched) {
            _statusBannerMessage.value = "Could not open ${game.appName}. Check if it is still installed."
        }
    }

    fun toggleManualGameMode() {
        if (uiState.value.session.isGameModeActive) {
            controller.exitGameMode(isManualExit = true)
        } else {
            controller.activateGameMode(
                packageName = null,
                appName = "Manual Shield",
                source = ActivationSource.MANUAL
            )
        }
    }

    fun exitGameMode() {
        controller.exitGameMode(isManualExit = true)
    }

    fun setBlockNotifications(enabled: Boolean) {
        controller.updateConfig { it.copy(blockNotifications = enabled) }
    }

    fun setBlockIncomingCalls(enabled: Boolean) {
        controller.updateConfig { it.copy(blockIncomingCalls = enabled) }
    }

    fun setCallBlockMode(mode: CallBlockMode) {
        controller.updateConfig { it.copy(callBlockMode = mode) }
    }

    fun setBlockGestures(enabled: Boolean) {
        controller.updateConfig { it.copy(blockGestures = enabled) }
    }

    fun setBlockBackButton(enabled: Boolean) {
        controller.updateConfig { it.copy(blockBackButton = enabled) }
    }

    fun setLeftEdgeGuard(enabled: Boolean) {
        controller.updateConfig { it.copy(leftEdgeGuard = enabled) }
    }

    fun setRightEdgeGuard(enabled: Boolean) {
        controller.updateConfig { it.copy(rightEdgeGuard = enabled) }
    }

    fun setBottomEdgeGuard(enabled: Boolean) {
        controller.updateConfig { it.copy(bottomEdgeGuard = enabled) }
    }

    fun setEdgeGuardWidth(widthDp: Int) {
        controller.updateConfig { it.copy(edgeGuardWidthDp = widthDp.coerceIn(8, 48)) }
    }

    fun setSideGuardHeight(percent: Int) {
        controller.updateConfig { it.copy(sideGuardHeightPercent = percent.coerceIn(30, 90)) }
    }

    fun setBottomGuardHeight(heightDp: Int) {
        controller.updateConfig { it.copy(bottomGuardHeightDp = heightDp.coerceIn(8, 48)) }
    }

    fun setAutoDetectEnabled(enabled: Boolean) {
        controller.updateConfig { it.copy(autoDetectEnabled = enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        controller.updateConfig { it.copy(keepScreenOn = enabled) }
    }

    fun setFloatingButtonEdge(edge: FloatingEdge) {
        controller.updateConfig { it.copy(floatingButtonEdge = edge) }
    }
}
