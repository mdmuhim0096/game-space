package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shieldDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gameshield_prefs"
)

class ShieldPreferencesRepository(private val context: Context) {

    private object Keys {
        val BLOCK_NOTIFICATIONS = booleanPreferencesKey("block_notifications")
        val BLOCK_INCOMING_CALLS = booleanPreferencesKey("block_incoming_calls")
        val CALL_BLOCK_MODE = stringPreferencesKey("call_block_mode")
        val BLOCK_GESTURES = booleanPreferencesKey("block_gestures")
        val BLOCK_BACK_BUTTON = booleanPreferencesKey("block_back_button")
        val AUTO_DETECT_ENABLED = booleanPreferencesKey("auto_detect_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val FLOATING_EDGE = stringPreferencesKey("floating_edge")
        val LEFT_EDGE_GUARD = booleanPreferencesKey("left_edge_guard")
        val RIGHT_EDGE_GUARD = booleanPreferencesKey("right_edge_guard")
        val BOTTOM_EDGE_GUARD = booleanPreferencesKey("bottom_edge_guard")
        val EDGE_GUARD_WIDTH_DP = intPreferencesKey("edge_guard_width_dp")
        val SIDE_GUARD_HEIGHT_PERCENT = intPreferencesKey("side_guard_height_percent")
        val BOTTOM_GUARD_HEIGHT_DP = intPreferencesKey("bottom_guard_height_dp")
    }

    val configFlow: Flow<ShieldConfig> = context.shieldDataStore.data.map { prefs ->
        ShieldConfig(
            blockNotifications = prefs[Keys.BLOCK_NOTIFICATIONS] ?: true,
            blockIncomingCalls = prefs[Keys.BLOCK_INCOMING_CALLS] ?: true,
            callBlockMode = runCatching {
                CallBlockMode.valueOf(prefs[Keys.CALL_BLOCK_MODE] ?: CallBlockMode.SILENCE_AND_HIDE.name)
            }.getOrDefault(CallBlockMode.SILENCE_AND_HIDE),
            blockGestures = prefs[Keys.BLOCK_GESTURES] ?: true,
            blockBackButton = prefs[Keys.BLOCK_BACK_BUTTON] ?: true,
            autoDetectEnabled = prefs[Keys.AUTO_DETECT_ENABLED] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            floatingButtonEdge = runCatching {
                FloatingEdge.valueOf(prefs[Keys.FLOATING_EDGE] ?: FloatingEdge.RIGHT.name)
            }.getOrDefault(FloatingEdge.RIGHT),
            leftEdgeGuard = prefs[Keys.LEFT_EDGE_GUARD] ?: true,
            rightEdgeGuard = prefs[Keys.RIGHT_EDGE_GUARD] ?: true,
            bottomEdgeGuard = prefs[Keys.BOTTOM_EDGE_GUARD] ?: true,
            edgeGuardWidthDp = (prefs[Keys.EDGE_GUARD_WIDTH_DP] ?: 20).coerceIn(8, 48),
            sideGuardHeightPercent = (prefs[Keys.SIDE_GUARD_HEIGHT_PERCENT] ?: 65).coerceIn(30, 90),
            bottomGuardHeightDp = (prefs[Keys.BOTTOM_EDGE_GUARD_HEIGHT_DP] ?: 24).coerceIn(8, 48)
        )
    }

    suspend fun updateConfig(transform: (ShieldConfig) -> ShieldConfig) {
        context.shieldDataStore.edit { prefs ->
            val current = ShieldConfig(
                blockNotifications = prefs[Keys.BLOCK_NOTIFICATIONS] ?: true,
                blockIncomingCalls = prefs[Keys.BLOCK_INCOMING_CALLS] ?: true,
                callBlockMode = runCatching {
                    CallBlockMode.valueOf(prefs[Keys.CALL_BLOCK_MODE] ?: CallBlockMode.SILENCE_AND_HIDE.name)
                }.getOrDefault(CallBlockMode.SILENCE_AND_HIDE),
                blockGestures = prefs[Keys.BLOCK_GESTURES] ?: true,
                blockBackButton = prefs[Keys.BLOCK_BACK_BUTTON] ?: true,
                autoDetectEnabled = prefs[Keys.AUTO_DETECT_ENABLED] ?: true,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                floatingButtonEdge = runCatching {
                    FloatingEdge.valueOf(prefs[Keys.FLOATING_EDGE] ?: FloatingEdge.RIGHT.name)
                }.getOrDefault(FloatingEdge.RIGHT),
                leftEdgeGuard = prefs[Keys.LEFT_EDGE_GUARD] ?: true,
                rightEdgeGuard = prefs[Keys.RIGHT_EDGE_GUARD] ?: true,
                bottomEdgeGuard = prefs[Keys.BOTTOM_EDGE_GUARD] ?: true,
                edgeGuardWidthDp = (prefs[Keys.EDGE_GUARD_WIDTH_DP] ?: 20).coerceIn(8, 48),
                sideGuardHeightPercent = (prefs[Keys.SIDE_GUARD_HEIGHT_PERCENT] ?: 65).coerceIn(30, 90),
                bottomGuardHeightDp = (prefs[Keys.BOTTOM_EDGE_GUARD_HEIGHT_DP] ?: 24).coerceIn(8, 48)
            )
            val updated = transform(current)
            prefs[Keys.BLOCK_NOTIFICATIONS] = updated.blockNotifications
            prefs[Keys.BLOCK_INCOMING_CALLS] = updated.blockIncomingCalls
            prefs[Keys.CALL_BLOCK_MODE] = updated.callBlockMode.name
            prefs[Keys.BLOCK_GESTURES] = updated.blockGestures
            prefs[Keys.BLOCK_BACK_BUTTON] = updated.blockBackButton
            prefs[Keys.AUTO_DETECT_ENABLED] = updated.autoDetectEnabled
            prefs[Keys.KEEP_SCREEN_ON] = updated.keepScreenOn
            prefs[Keys.FLOATING_EDGE] = updated.floatingButtonEdge.name
            prefs[Keys.LEFT_EDGE_GUARD] = updated.leftEdgeGuard
            prefs[Keys.RIGHT_EDGE_GUARD] = updated.rightEdgeGuard
            prefs[Keys.BOTTOM_EDGE_GUARD] = updated.bottomEdgeGuard
            prefs[Keys.EDGE_GUARD_WIDTH_DP] = updated.edgeGuardWidthDp.coerceIn(8, 48)
            prefs[Keys.SIDE_GUARD_HEIGHT_PERCENT] = updated.sideGuardHeightPercent.coerceIn(30, 90)
            prefs[Keys.BOTTOM_EDGE_GUARD_HEIGHT_DP] = updated.bottomGuardHeightDp.coerceIn(8, 48)
        }
    }
}
