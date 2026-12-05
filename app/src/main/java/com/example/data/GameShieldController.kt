package com.example.data

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.service.GameAccessibilityService
import com.example.service.GameModeForegroundService
import com.example.util.DeviceCompatInspector
import com.example.util.InstalledAppInfo
import com.example.util.InstalledAppsScanner
import com.example.util.PermissionChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameShieldController(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val gameDao = AppDatabase.getInstance(appContext).gameDao()
    private val prefsRepo = ShieldPreferencesRepository(appContext)

    val config: StateFlow<ShieldConfig> = prefsRepo.configFlow
        .stateIn(scope, SharingStarted.Eagerly, ShieldConfig())

    val games: StateFlow<List<GameProfile>> = gameDao.observeAllGames()
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionChecker.snapshot(appContext))
    val permissions: StateFlow<PermissionSnapshot> = _permissions.asStateFlow()

    val deviceInfo: DeviceCompatibilityInfo by lazy {
        DeviceCompatInspector.inspect(appContext)
    }

    @Volatile
    private var trackedPackagesCache: Set<String> = emptySet()

    private var savedInterruptionFilter: Int? = null
    private var savedNotificationPolicy: NotificationManager.Policy? = null

    private val transientSystemPackages = setOf(
        "com.android.systemui",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.inputmethod.latin",
        "com.google.android.inputmethod.latin"
    )

    init {
        scope.launch {
            games.collect { list ->
                trackedPackagesCache = list.map { it.packageName }.toSet()
            }
        }
        scope.launch {
            config.collect { latestConfig ->
                if (_sessionState.value.isGameModeActive) {
                    applyDndIfNeeded(latestConfig)
                    GameModeForegroundService.syncState(appContext)
                } else if (latestConfig.autoDetectEnabled &&
                    trackedPackagesCache.isNotEmpty() &&
                    !GameAccessibilityService.isServiceRunning &&
                    PermissionChecker.hasUsageStatsPermission(appContext)
                ) {
                    GameModeForegroundService.startBackgroundMonitor(appContext)
                }
            }
        }
    }

    fun refreshPermissions() {
        _permissions.value = PermissionChecker.snapshot(appContext)
    }

    fun isTrackedGame(packageName: String): Boolean = trackedPackagesCache.contains(packageName)

    fun updateConfig(transform: (ShieldConfig) -> ShieldConfig) {
        scope.launch {
            prefsRepo.updateConfig(transform)
        }
    }

    suspend fun autoScanAndImportGames(): Int {
        val scanned = InstalledAppsScanner.scanLaunchableApps(appContext)
        val existing = gameDao.getAllPackageNamesOnce().toSet()
        val detectedGames = scanned
            .filter { it.isLikelyGame && !existing.contains(it.packageName) }
            .map {
                GameProfile(
                    packageName = it.packageName,
                    appName = it.appName,
                    isAutoDetectedGame = true
                )
            }
        if (detectedGames.isNotEmpty()) {
            gameDao.insertIfAbsent(detectedGames)
        }
        return detectedGames.size
    }

    fun addGame(app: InstalledAppInfo) {
        scope.launch {
            gameDao.upsertGame(
                GameProfile(
                    packageName = app.packageName,
                    appName = app.appName,
                    isAutoDetectedGame = app.isLikelyGame
                )
            )
        }
    }

    fun removeGame(packageName: String) {
        scope.launch {
            gameDao.deleteByPackage(packageName)
        }
    }

    fun launchGameWithShield(packageName: String, appName: String): Boolean {
        val launchIntent = appContext.packageManager.getLaunchIntentForPackage(packageName)
            ?: return false

        activateGameMode(
            packageName = packageName,
            appName = appName,
            source = ActivationSource.LAUNCHER
        )
        scope.launch {
            gameDao.recordSession(packageName, System.currentTimeMillis())
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            appContext.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun activateGameMode(
        packageName: String? = null,
        appName: String? = null,
        source: ActivationSource = ActivationSource.MANUAL
    ) {
        val wasActive = _sessionState.value.isGameModeActive
        _sessionState.update { current ->
            if (wasActive) {
                current.copy(
                    activeGamePackage = packageName ?: current.activeGamePackage,
                    activeGameName = appName ?: current.activeGameName,
                    manuallyExitedPackage = null
                )
            } else {
                SessionState(
                    isGameModeActive = true,
                    activeGamePackage = packageName,
                    activeGameName = appName ?: "Game Mode",
                    activationSource = source,
                    sessionStartedAt = System.currentTimeMillis(),
                    manuallyExitedPackage = null
                )
            }
        }
        applyDndIfNeeded(config.value)
        GameModeForegroundService.syncState(appContext)
    }

    fun exitGameMode(isManualExit: Boolean = true) {
        val activePkg = _sessionState.value.activeGamePackage
        _sessionState.update { current ->
            current.copy(
                isGameModeActive = false,
                activeGamePackage = null,
                activeGameName = null,
                activationSource = ActivationSource.NONE,
                manuallyExitedPackage = if (isManualExit) activePkg else null
            )
        }
        restoreDndIfSaved()
        GameModeForegroundService.syncState(appContext)
    }

    fun onForegroundPackageChanged(packageName: String) {
        if (packageName.isBlank()) return
        if (transientSystemPackages.contains(packageName)) return
        if (packageName == appContext.packageName) return

        val currentConfig = config.value
        val currentSession = _sessionState.value

        if (isTrackedGame(packageName)) {
            if (!currentSession.isGameModeActive &&
                currentConfig.autoDetectEnabled &&
                currentSession.manuallyExitedPackage != packageName
            ) {
                val appName = games.value.firstOrNull { it.packageName == packageName }?.appName
                    ?: packageName
                activateGameMode(
                    packageName = packageName,
                    appName = appName,
                    source = ActivationSource.AUTO_DETECT
                )
                scope.launch {
                    gameDao.recordSession(packageName, System.currentTimeMillis())
                }
            }
        } else {
            if (currentSession.manuallyExitedPackage != null) {
                _sessionState.update { it.copy(manuallyExitedPackage = null) }
            }
            if (currentSession.isGameModeActive &&
                currentSession.activationSource == ActivationSource.AUTO_DETECT
            ) {
                exitGameMode(isManualExit = false)
            }
        }
    }

    fun incrementBlockedNotification() {
        _sessionState.update { it.copy(blockedNotificationsCount = it.blockedNotificationsCount + 1) }
    }

    fun incrementBlockedCall() {
        _sessionState.update { it.copy(blockedCallsCount = it.blockedCallsCount + 1) }
    }

    fun incrementBlockedBackPress() {
        _sessionState.update { it.copy(blockedBackPressesCount = it.blockedBackPressesCount + 1) }
    }

    fun incrementBlockedGesture() {
        _sessionState.update { it.copy(blockedGesturesCount = it.blockedGesturesCount + 1) }
    }

    private fun applyDndIfNeeded(cfg: ShieldConfig) {
        if (!PermissionChecker.isDndPolicyGranted(appContext)) return
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (!cfg.blockNotifications && !cfg.blockIncomingCalls) {
            restoreDndIfSaved()
            return
        }

        if (savedInterruptionFilter == null) {
            savedInterruptionFilter = nm.currentInterruptionFilter
            savedNotificationPolicy = nm.notificationPolicy
        }

        val priorityCategories = buildIntFlag(
            NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS,
            if (!cfg.blockIncomingCalls) NotificationManager.Policy.PRIORITY_CATEGORY_CALLS else 0
        )

        val suppressedEffects = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            NotificationManager.Policy.SUPPRESSED_EFFECT_FULL_SCREEN_INTENT or
                NotificationManager.Policy.SUPPRESSED_EFFECT_PEEK or
                NotificationManager.Policy.SUPPRESSED_EFFECT_STATUS_BAR or
                NotificationManager.Policy.SUPPRESSED_EFFECT_AMBIENT
        } else {
            @Suppress("DEPRECATION")
            NotificationManager.Policy.SUPPRESSED_EFFECT_SCREEN_ON
        }

        runCatching {
            nm.notificationPolicy = NotificationManager.Policy(
                priorityCategories,
                NotificationManager.Policy.PRIORITY_SENDERS_ANY,
                NotificationManager.Policy.PRIORITY_SENDERS_ANY,
                suppressedEffects
            )
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        }
    }

    private fun restoreDndIfSaved() {
        val previousFilter = savedInterruptionFilter ?: return
        val previousPolicy = savedNotificationPolicy
        savedInterruptionFilter = null
        savedNotificationPolicy = null

        if (!PermissionChecker.isDndPolicyGranted(appContext)) return
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        runCatching {
            if (previousPolicy != null) {
                nm.notificationPolicy = previousPolicy
            }
            nm.setInterruptionFilter(previousFilter)
        }
    }

    private fun buildIntFlag(a: Int, b: Int): Int = a or b
}
