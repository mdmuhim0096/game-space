package com.example.data

enum class CallBlockMode {
    SILENCE_AND_HIDE,
    AUTO_REJECT
}

enum class FloatingEdge {
    LEFT,
    RIGHT
}

enum class ActivationSource {
    NONE,
    LAUNCHER,
    AUTO_DETECT,
    MANUAL
}

data class ShieldConfig(
    val blockNotifications: Boolean = true,
    val blockIncomingCalls: Boolean = true,
    val callBlockMode: CallBlockMode = CallBlockMode.SILENCE_AND_HIDE,
    val blockGestures: Boolean = true,
    val blockBackButton: Boolean = true,
    val autoDetectEnabled: Boolean = true,
    val keepScreenOn: Boolean = false,
    val floatingButtonEdge: FloatingEdge = FloatingEdge.RIGHT,
    val leftEdgeGuard: Boolean = true,
    val rightEdgeGuard: Boolean = true,
    val bottomEdgeGuard: Boolean = true,
    val edgeGuardWidthDp: Int = 20,
    val sideGuardHeightPercent: Int = 65,
    val bottomGuardHeightDp: Int = 24
)

data class SessionState(
    val isGameModeActive: Boolean = false,
    val activeGamePackage: String? = null,
    val activeGameName: String? = null,
    val activationSource: ActivationSource = ActivationSource.NONE,
    val sessionStartedAt: Long = 0L,
    val blockedNotificationsCount: Int = 0,
    val blockedCallsCount: Int = 0,
    val blockedBackPressesCount: Int = 0,
    val blockedGesturesCount: Int = 0,
    val manuallyExitedPackage: String? = null
) {
    val totalBlockedCount: Int
        get() = blockedNotificationsCount + blockedCallsCount + blockedBackPressesCount + blockedGesturesCount
}

data class PermissionSnapshot(
    val canDrawOverlays: Boolean = false,
    val isDndPolicyGranted: Boolean = false,
    val isNotificationListenerEnabled: Boolean = false,
    val isAccessibilityEnabled: Boolean = false,
    val hasUsageStatsAccess: Boolean = false,
    val isCallScreeningRoleHeld: Boolean = false,
    val hasPostNotifications: Boolean = true
) {
    val coreReadyCount: Int
        get() = listOf(
            canDrawOverlays,
            isDndPolicyGranted,
            isNotificationListenerEnabled,
            isAccessibilityEnabled
        ).count { it }

    val totalCoreCount: Int = 4
}

data class DeviceCompatibilityInfo(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val navigationModeLabel: String,
    val isGestureNav: Boolean,
    val refreshRateHz: Int,
    val totalRamGb: String,
    val isGamingBrandedPhone: Boolean
)
