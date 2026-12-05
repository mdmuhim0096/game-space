package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CallBlockMode
import com.example.data.FloatingEdge
import com.example.ui.GameShieldUiState
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberEmeraldContainer
import com.example.ui.theme.CyberEmeraldDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ExitCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalAmberContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShieldsScreen(
    uiState: GameShieldUiState,
    onSetBlockNotifications: (Boolean) -> Unit,
    onSetBlockIncomingCalls: (Boolean) -> Unit,
    onSetCallBlockMode: (CallBlockMode) -> Unit,
    onSetBlockGestures: (Boolean) -> Unit,
    onSetLeftEdgeGuard: (Boolean) -> Unit,
    onSetRightEdgeGuard: (Boolean) -> Unit,
    onSetBottomEdgeGuard: (Boolean) -> Unit,
    onSetEdgeGuardWidth: (Int) -> Unit,
    onSetSideGuardHeight: (Int) -> Unit,
    onSetBottomGuardHeight: (Int) -> Unit,
    onSetBlockBackButton: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetFloatingEdge: (FloatingEdge) -> Unit,
    onExitGameMode: () -> Unit,
    onOpenSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.config
    val perms = uiState.permissions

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
                        text = "Shield Controls",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Realme-style distraction locks engineered to work on every Android phone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            if (uiState.session.isGameModeActive) {
                item {
                    Button(
                        onClick = onExitGameMode,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExitCrimson,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("shields_exit_game_mode_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EXIT GAME MODE NOW", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item {
                TelemetryRow(uiState = uiState)
            }

            item {
                ShieldToggleCard(
                    icon = Icons.Default.NotificationsOff,
                    title = "Block Notifications",
                    subtitle = "Suppress heads-up banners, popups & turn on Game DND while playing.",
                    checked = cfg.blockNotifications,
                    onCheckedChange = onSetBlockNotifications,
                    readyStatus = if (perms.isDndPolicyGranted && perms.isNotificationListenerEnabled) {
                        "Full Shield Ready"
                    } else {
                        "Needs DND / Listener"
                    },
                    isReady = perms.isDndPolicyGranted && perms.isNotificationListenerEnabled,
                    onPermissionTap = onOpenSetup,
                    testTag = "toggle_block_notifications"
                )
            }

            item {
                ShieldToggleCard(
                    icon = Icons.Default.CallEnd,
                    title = "Block Incoming Calls",
                    subtitle = "Silence ringtones, hide incoming call popups, or auto-reject calls.",
                    checked = cfg.blockIncomingCalls,
                    onCheckedChange = onSetBlockIncomingCalls,
                    readyStatus = when {
                        cfg.callBlockMode == CallBlockMode.AUTO_REJECT && !perms.isCallScreeningRoleHeld ->
                            "Grant Call Screening"
                        perms.isDndPolicyGranted -> "Ready"
                        else -> "Needs DND Access"
                    },
                    isReady = perms.isDndPolicyGranted &&
                        (cfg.callBlockMode == CallBlockMode.SILENCE_AND_HIDE || perms.isCallScreeningRoleHeld),
                    onPermissionTap = onOpenSetup,
                    testTag = "toggle_block_calls"
                ) {
                    AnimatedVisibility(visible = cfg.blockIncomingCalls) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = cfg.callBlockMode == CallBlockMode.SILENCE_AND_HIDE,
                                onClick = { onSetCallBlockMode(CallBlockMode.SILENCE_AND_HIDE) },
                                label = { Text("Silence & Hide") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberEmeraldContainer,
                                    selectedLabelColor = CyberEmerald
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("call_mode_silence")
                            )
                            FilterChip(
                                selected = cfg.callBlockMode == CallBlockMode.AUTO_REJECT,
                                onClick = { onSetCallBlockMode(CallBlockMode.AUTO_REJECT) },
                                label = { Text("Auto-Reject") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberEmeraldContainer,
                                    selectedLabelColor = CyberEmerald
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("call_mode_reject")
                            )
                        }
                    }
                }
            }

            item {
                ShieldToggleCard(
                    icon = Icons.Default.Swipe,
                    title = "Block Gesture Navigation",
                    subtitle = "Places invisible edge shields on Left, Right & Bottom bars to prevent accidental swipes.",
                    checked = cfg.blockGestures,
                    onCheckedChange = onSetBlockGestures,
                    readyStatus = if (perms.canDrawOverlays) "Overlay Ready" else "Needs Overlay Access",
                    isReady = perms.canDrawOverlays,
                    onPermissionTap = onOpenSetup,
                    testTag = "toggle_block_gestures"
                ) {
                    Text("Protected edges", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    EdgeGuardSwitch("Left edge", cfg.leftEdgeGuard, onSetLeftEdgeGuard)
                    EdgeGuardSwitch("Right edge", cfg.rightEdgeGuard, onSetRightEdgeGuard)
                    EdgeGuardSwitch("Bottom edge", cfg.bottomEdgeGuard, onSetBottomEdgeGuard)

                    Text("Side guard thickness: ${cfg.edgeGuardWidthDp} dp", color = TextSecondary)
                    Slider(
                        value = cfg.edgeGuardWidthDp.toFloat(),
                        onValueChange = { onSetEdgeGuardWidth(it.toInt()) },
                        valueRange = 8f..48f,
                        steps = 19
                    )
                    Text("Side guard height: ${cfg.sideGuardHeightPercent}%", color = TextSecondary)
                    Slider(
                        value = cfg.sideGuardHeightPercent.toFloat(),
                        onValueChange = { onSetSideGuardHeight(it.toInt()) },
                        valueRange = 30f..90f,
                        steps = 11
                    )
                    Text("Bottom guard thickness: ${cfg.bottomGuardHeightDp} dp", color = TextSecondary)
                    Slider(
                        value = cfg.bottomGuardHeightDp.toFloat(),
                        onValueChange = { onSetBottomGuardHeight(it.toInt()) },
                        valueRange = 8f..48f,
                        steps = 19
                    )
                    Text(
                        "These touch-blocking strips can also block game controls placed directly against the screen edges.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalAmber
                    )
                }
            }

            item {
                ShieldToggleCard(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    title = "Block Back Button",
                    subtitle = "Locks hardware & 3-button Back presses while gaming. Use Floating EXIT to leave.",
                    checked = cfg.blockBackButton,
                    onCheckedChange = onSetBlockBackButton,
                    readyStatus = if (perms.isAccessibilityEnabled) {
                        "Key Filter Ready"
                    } else {
                        "Needs Accessibility"
                    },
                    isReady = perms.isAccessibilityEnabled,
                    onPermissionTap = onOpenSetup,
                    testTag = "toggle_block_back_button"
                )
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "One-Button Exit & Comfort",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = cfg.floatingButtonEdge == FloatingEdge.LEFT,
                                onClick = { onSetFloatingEdge(FloatingEdge.LEFT) },
                                label = { Text("Exit Pill: Left Edge") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyanContainer,
                                    selectedLabelColor = ElectricCyan
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exit_edge_left")
                            )
                            FilterChip(
                                selected = cfg.floatingButtonEdge == FloatingEdge.RIGHT,
                                onClick = { onSetFloatingEdge(FloatingEdge.RIGHT) },
                                label = { Text("Exit Pill: Right Edge") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyanContainer,
                                    selectedLabelColor = ElectricCyan
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exit_edge_right")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BrightnessHigh,
                                    contentDescription = null,
                                    tint = ElectricCyan
                                )
                                Column {
                                    Text(
                                        text = "Keep Screen Awake",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Prevents screen timeout during active sessions",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = cfg.keepScreenOn,
                                onCheckedChange = onSetKeepScreenOn,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberEmeraldDark,
                                    checkedTrackColor = CyberEmerald
                                ),
                                modifier = Modifier.testTag("toggle_keep_screen_on")
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun EdgeGuardSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyberEmeraldDark,
                checkedTrackColor = CyberEmerald
            )
        )
    }
}

@Composable
private fun TelemetryRow(uiState: GameShieldUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatBox(
            label = "Notifs Blocked",
            value = uiState.session.blockedNotificationsCount.toString(),
            accent = CyberEmerald,
            modifier = Modifier.weight(1f)
        )
        StatBox(
            label = "Calls Guarded",
            value = uiState.session.blockedCallsCount.toString(),
            accent = ElectricCyan,
            modifier = Modifier.weight(1f)
        )
        StatBox(
            label = "Keys & Swipes",
            value = (uiState.session.blockedBackPressesCount + uiState.session.blockedGesturesCount).toString(),
            accent = TacticalAmber,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ShieldToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    readyStatus: String,
    isReady: Boolean,
    onPermissionTap: () -> Unit,
    testTag: String,
    extraContent: @Composable () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (checked) CyberEmerald.copy(alpha = 0.45f) else ObsidianOutline
        ),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (checked) CyberEmeraldContainer else ObsidianSurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) CyberEmerald else TextSecondary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberEmeraldDark,
                        checkedTrackColor = CyberEmerald
                    ),
                    modifier = Modifier.testTag(testTag)
                )
            }

            if (checked) {
                Surface(
                    onClick = { if (!isReady) onPermissionTap() },
                    shape = RoundedCornerShape(50),
                    color = if (isReady) CyberEmeraldContainer else TacticalAmberContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isReady) CyberEmerald.copy(alpha = 0.4f) else TacticalAmber.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = if (isReady) "✓ $readyStatus" else "! $readyStatus • Tap to Enable",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isReady) CyberEmerald else TacticalAmber,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            extraContent()
        }
    }
}
