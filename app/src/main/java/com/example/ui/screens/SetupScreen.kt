package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.GameShieldUiState
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberEmeraldContainer
import com.example.ui.theme.CyberEmeraldDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalAmberContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.PermissionChecker

@Composable
fun SetupScreen(
    uiState: GameShieldUiState,
    onRefreshPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val perms = uiState.permissions

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { onRefreshPermissions() }
    )

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { onRefreshPermissions() }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Universal Device Setup",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Grant only the shields you want. Works on standard and gaming phones alike.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            uiState.deviceInfo?.let { info ->
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ElectricCyanContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = ElectricCyan
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${info.manufacturer} ${info.model}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (info.isGamingBrandedPhone) {
                                            "Gaming Phone Detected • Universal Guards Active"
                                        } else {
                                            "Standard Android Phone • Full Gaming Mode Ready"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberEmerald
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SpecBadge("Android ${info.androidVersion}", Modifier.weight(1f))
                                SpecBadge(info.navigationModeLabel, Modifier.weight(1.4f))
                                SpecBadge("${info.refreshRateHz}Hz • ${info.totalRamGb}", Modifier.weight(1.1f))
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Core Shields Readiness",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${perms.coreReadyCount} / ${perms.totalCoreCount} Ready",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (perms.coreReadyCount == perms.totalCoreCount) {
                                    CyberEmerald
                                } else {
                                    TacticalAmber
                                }
                            )
                        }
                        LinearProgressIndicator(
                            progress = {
                                perms.coreReadyCount.toFloat() / perms.totalCoreCount.toFloat()
                            },
                            color = CyberEmerald,
                            trackColor = ObsidianSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            item {
                PermissionCard(
                    icon = Icons.Default.Layers,
                    title = "Floating Exit & Gesture Guard",
                    description = "Required to display the One-Tap EXIT button and block accidental side/bottom edge swipes.",
                    granted = perms.canDrawOverlays,
                    badgeText = if (perms.canDrawOverlays) "Active" else "Required",
                    testTag = "perm_overlay_button",
                    onClick = { PermissionChecker.openOverlaySettings(context) }
                )
            }

            item {
                PermissionCard(
                    icon = Icons.Default.DoNotDisturbOn,
                    title = "Do Not Disturb Policy",
                    description = "Silences incoming call ringtones and hides heads-up notification popups automatically.",
                    granted = perms.isDndPolicyGranted,
                    badgeText = if (perms.isDndPolicyGranted) "Active" else "Required",
                    testTag = "perm_dnd_button",
                    onClick = { PermissionChecker.openDndPolicySettings(context) }
                )
            }

            item {
                PermissionCard(
                    icon = Icons.Default.NotificationsActive,
                    title = "Notification Blocker Service",
                    description = "Dismisses incoming alert banners and call popups while your game session is active.",
                    granted = perms.isNotificationListenerEnabled,
                    badgeText = if (perms.isNotificationListenerEnabled) "Active" else "Required",
                    testTag = "perm_notif_listener_button",
                    onClick = { PermissionChecker.openNotificationListenerSettings(context) }
                )
            }

            item {
                PermissionCard(
                    icon = Icons.Default.AccessibilityNew,
                    title = "Back Key Lock & Instant Auto-Detect",
                    description = "Blocks hardware/3-button Back presses and instantly detects when you open any added game.",
                    granted = perms.isAccessibilityEnabled,
                    badgeText = if (perms.isAccessibilityEnabled) "Active" else "Required",
                    testTag = "perm_accessibility_button",
                    onClick = { PermissionChecker.openAccessibilitySettings(context) }
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                item {
                    PermissionCard(
                        icon = Icons.Default.CallEnd,
                        title = "Call Auto-Reject Role (Optional)",
                        description = "Lets GameShield auto-reject calls instead of only silencing them during Game Mode.",
                        granted = perms.isCallScreeningRoleHeld,
                        badgeText = if (perms.isCallScreeningRoleHeld) "Active" else "Optional",
                        testTag = "perm_call_screening_button",
                        onClick = {
                            val roleIntent = PermissionChecker.buildCallScreeningRoleIntent(context)
                            if (roleIntent != null) {
                                roleLauncher.launch(roleIntent)
                            }
                        }
                    )
                }
            }

            item {
                PermissionCard(
                    icon = Icons.Default.QueryStats,
                    title = "Usage Access Fallback (Optional)",
                    description = "Alternative game auto-detection method if you prefer not to turn on Accessibility.",
                    granted = perms.hasUsageStatsAccess,
                    badgeText = if (perms.hasUsageStatsAccess) "Active" else "Optional",
                    testTag = "perm_usage_stats_button",
                    onClick = { PermissionChecker.openUsageAccessSettings(context) }
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    PermissionCard(
                        icon = Icons.Default.VerifiedUser,
                        title = "Service Status Notification",
                        description = "Allows showing the persistent Game Mode bar with a quick notification Exit button.",
                        granted = perms.hasPostNotifications,
                        badgeText = if (perms.hasPostNotifications) "Active" else "Recommended",
                        testTag = "perm_post_notifications_button",
                        onClick = {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SpecBadge(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    badgeText: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (granted) CyberEmerald.copy(alpha = 0.45f) else ObsidianOutline
        ),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (granted) CyberEmeraldContainer else ObsidianSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (granted) Icons.Default.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (granted) CyberEmerald else ElectricCyan
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (granted) CyberEmeraldContainer else TacticalAmberContainer,
                    contentColor = if (granted) CyberEmerald else TacticalAmber
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(testTag)
            ) {
                Text(
                    text = if (granted) "Active" else badgeText,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
