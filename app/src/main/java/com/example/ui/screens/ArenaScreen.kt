package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameProfile
import com.example.ui.GameShieldUiState
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberEmeraldContainer
import com.example.ui.theme.CyberEmeraldDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ExitCrimson
import com.example.ui.theme.ExitCrimsonContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalAmberContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.InstalledAppInfo
import com.example.util.InstalledAppsScanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaScreen(
    uiState: GameShieldUiState,
    onLaunchGame: (GameProfile) -> Unit,
    onToggleManualMode: () -> Unit,
    onExitGameMode: () -> Unit,
    onToggleAutoDetect: (Boolean) -> Unit,
    onAutoScanGames: () -> Unit,
    onAddGame: (InstalledAppInfo) -> Unit,
    onRemoveGame: (String) -> Unit,
    onOpenSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddSheet by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeroCommandBanner(
                    uiState = uiState,
                    onToggleManualMode = onToggleManualMode,
                    onExitGameMode = onExitGameMode
                )
            }

            item {
                AutoDetectBannerCard(
                    uiState = uiState,
                    onToggleAutoDetect = onToggleAutoDetect,
                    onOpenSetup = onOpenSetup
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Game Launcher",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Method 1: Launch from here with full shield",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onAutoScanGames,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("scan_games_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.auto_scan_games),
                                tint = ElectricCyan
                            )
                        }
                        FilledTonalButton(
                            onClick = { showAddSheet = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CyberEmeraldContainer,
                                contentColor = CyberEmerald
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_games_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.add_games))
                        }
                    }
                }
            }

            if (uiState.games.isEmpty()) {
                item {
                    EmptyGamesCard(
                        onAutoScanGames = onAutoScanGames,
                        onOpenPicker = { showAddSheet = true }
                    )
                }
            } else {
                items(uiState.games, key = { it.packageName }) { game ->
                    GameLauncherCard(
                        game = game,
                        isCurrentlyActive = uiState.session.isGameModeActive &&
                            uiState.session.activeGamePackage == game.packageName,
                        onLaunch = { onLaunchGame(game) },
                        onRemove = { onRemoveGame(game.packageName) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showAddSheet) {
        AddGamesBottomSheet(
            installedApps = uiState.installedApps,
            addedPackages = uiState.games.map { it.packageName }.toSet(),
            onAddGame = onAddGame,
            onRemoveGame = onRemoveGame,
            onDismiss = { showAddSheet = false }
        )
    }
}

@Composable
private fun HeroCommandBanner(
    uiState: GameShieldUiState,
    onToggleManualMode: () -> Unit,
    onExitGameMode: () -> Unit
) {
    val isActive = uiState.session.isGameModeActive
    val borderColor by animateColorAsState(
        targetValue = if (isActive) CyberEmerald else ObsidianOutline,
        label = "hero_border"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_arena_hero),
                contentDescription = "GameShield Arena Backdrop",
                contentScale = ContentScale.Crop,
                alpha = 0.55f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.94f),
                                ObsidianSurface.copy(alpha = 0.78f),
                                ObsidianSurface.copy(alpha = 0.55f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isActive) CyberEmerald else TextMuted)
                        )
                        Text(
                            text = if (isActive) "GAME MODE ACTIVE" else "SHIELD STANDBY",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) CyberEmerald else TextSecondary
                        )
                    }

                    val phoneTag = uiState.deviceInfo?.let {
                        if (it.isGamingBrandedPhone) "Gaming + Universal" else "Universal Engine"
                    } ?: "Universal Engine"

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ElectricCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = phoneTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isActive) {
                            uiState.session.activeGameName ?: "Protected Session"
                        } else {
                            "Zero-Distraction Gaming"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isActive) {
                            "Blocked ${uiState.session.totalBlockedCount} distractions • Floating EXIT active"
                        } else {
                            "Blocks notifications, calls, gestures & back key on any Android phone."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShieldMiniPill(
                        icon = Icons.Default.NotificationsOff,
                        label = "Notifs",
                        enabled = uiState.config.blockNotifications,
                        modifier = Modifier.weight(1f)
                    )
                    ShieldMiniPill(
                        icon = Icons.Default.CallEnd,
                        label = "Calls",
                        enabled = uiState.config.blockIncomingCalls,
                        modifier = Modifier.weight(1f)
                    )
                    ShieldMiniPill(
                        icon = Icons.Default.Swipe,
                        label = "Gestures",
                        enabled = uiState.config.blockGestures,
                        modifier = Modifier.weight(1f)
                    )
                    ShieldMiniPill(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        label = "Back",
                        enabled = uiState.config.blockBackButton,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isActive) {
                    Button(
                        onClick = onExitGameMode,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExitCrimson,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("hero_exit_game_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ONE-TAP EXIT GAME MODE",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Button(
                        onClick = onToggleManualMode,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberEmerald,
                            contentColor = CyberEmeraldDark
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("arm_game_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ARM GAME MODE NOW",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShieldMiniPill(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (enabled) CyberEmeraldContainer else ObsidianSurfaceHigh
    val tint = if (enabled) CyberEmerald else TextMuted
    val stroke = if (enabled) CyberEmerald.copy(alpha = 0.45f) else ObsidianOutline

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, stroke),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AutoDetectBannerCard(
    uiState: GameShieldUiState,
    onToggleAutoDetect: (Boolean) -> Unit,
    onOpenSetup: () -> Unit
) {
    val hasDetector = uiState.permissions.isAccessibilityEnabled || uiState.permissions.hasUsageStatsAccess
    val needsPermissions = uiState.permissions.coreReadyCount < uiState.permissions.totalCoreCount

    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricCyanContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                    }
                    Column {
                        Text(
                            text = "Method 2: Auto-Detect Games",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (hasDetector) {
                                "Opening any added game activates shields automatically"
                            } else {
                                "Enable Accessibility or Usage Access in Setup"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = uiState.config.autoDetectEnabled,
                    onCheckedChange = onToggleAutoDetect,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberEmeraldDark,
                        checkedTrackColor = CyberEmerald
                    ),
                    modifier = Modifier.testTag("auto_detect_switch")
                )
            }

            AnimatedVisibility(visible = needsPermissions || (!hasDetector && uiState.config.autoDetectEnabled)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TacticalAmberContainer,
                    border = BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${uiState.permissions.coreReadyCount}/${uiState.permissions.totalCoreCount} system shields granted",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacticalAmber,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onOpenSetup,
                            border = BorderStroke(1.dp, TacticalAmber),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_setup_from_banner_button")
                        ) {
                            Text(
                                text = "Finish Setup",
                                style = MaterialTheme.typography.labelLarge,
                                color = TacticalAmber
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameLauncherCard(
    game: GameProfile,
    isCurrentlyActive: Boolean,
    onLaunch: () -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val iconBitmap = remember(game.packageName) {
        InstalledAppsScanner.getAppIconBitmap(context, game.packageName)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrentlyActive) CyberEmerald else ObsidianOutline
        ),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.packageName}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = "${game.appName} icon",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = CyberEmerald
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = game.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isCurrentlyActive) {
                        "Shield Active Now"
                    } else if (game.totalSessions > 0) {
                        "${game.totalSessions} shielded session${if (game.totalSessions == 1) "" else "s"}"
                    } else {
                        "Ready for Shielded Launch"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCurrentlyActive) CyberEmerald else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("remove_game_${game.packageName}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Remove ${game.appName}",
                    tint = TextMuted
                )
            }

            Button(
                onClick = onLaunch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberEmerald,
                    contentColor = CyberEmeraldDark
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("launch_game_${game.packageName}")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.launch_game),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyGamesCard(
    onAutoScanGames: () -> Unit,
    onOpenPicker: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(CyberEmeraldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = "No Games Added Yet",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Add your games so you can launch them with shields OR let GameShield auto-activate whenever you open them from your home screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onAutoScanGames,
                    border = BorderStroke(1.dp, ElectricCyan),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("empty_scan_games_button")
                ) {
                    Text(
                        text = "Auto-Scan",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = onOpenPicker,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberEmerald,
                        contentColor = CyberEmeraldDark
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("empty_add_games_button")
                ) {
                    Text(
                        text = "Pick Apps",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGamesBottomSheet(
    installedApps: List<InstalledAppInfo>,
    addedPackages: Set<String>,
    onAddGame: (InstalledAppInfo) -> Unit,
    onRemoveGame: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var gamesOnly by remember { mutableStateOf(false) }

    val filtered = remember(installedApps, query, gamesOnly) {
        installedApps.filter { app ->
            val matchesFilter = !gamesOnly || app.isLikelyGame
            val matchesQuery = query.isBlank() ||
                app.appName.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Add Games & Apps",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Select any game or app to protect via Launcher or Auto-Detect.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search installed apps...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberEmerald,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_search_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !gamesOnly,
                    onClick = { gamesOnly = false },
                    label = { Text("All Apps (${installedApps.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberEmeraldContainer,
                        selectedLabelColor = CyberEmerald
                    ),
                    modifier = Modifier.testTag("filter_all_apps_chip")
                )
                FilterChip(
                    selected = gamesOnly,
                    onClick = { gamesOnly = true },
                    label = {
                        Text("Detected Games (${installedApps.count { it.isLikelyGame }})")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberEmeraldContainer,
                        selectedLabelColor = CyberEmerald
                    ),
                    modifier = Modifier.testTag("filter_games_only_chip")
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val isAdded = addedPackages.contains(app.packageName)
                    val context = LocalContext.current
                    val iconBitmap = remember(app.packageName) {
                        InstalledAppsScanner.getAppIconBitmap(context, app.packageName)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurfaceHigh)
                            .border(
                                width = 1.dp,
                                color = if (isAdded) CyberEmerald.copy(alpha = 0.5f) else ObsidianOutline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap,
                                contentDescription = "${app.appName} icon",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (app.isLikelyGame) "Game" else "App",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (app.isLikelyGame) CyberEmerald else TextMuted
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                if (isAdded) onRemoveGame(app.packageName) else onAddGame(app)
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (isAdded) CyberEmerald else ObsidianSurface,
                                contentColor = if (isAdded) CyberEmeraldDark else TextPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("picker_toggle_${app.packageName}")
                        ) {
                            Icon(
                                imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAdded) "Added" else "Add")
                        }
                    }
                }
            }
        }
    }
}
