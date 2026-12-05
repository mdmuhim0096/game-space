package com.example.service

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.example.GameShieldApplication

class GameAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceRunning = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val controller = runCatching { GameShieldApplication.getController(this) }.getOrNull()
            ?: return
        controller.onForegroundPackageChanged(pkg)
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null) return super.onKeyEvent(event)
        val controller = runCatching { GameShieldApplication.getController(this) }.getOrNull()
            ?: return super.onKeyEvent(event)

        val session = controller.sessionState.value
        val cfg = controller.config.value

        if (!session.isGameModeActive) {
            return super.onKeyEvent(event)
        }

        val shouldBlockBack = cfg.blockBackButton && event.keyCode == KeyEvent.KEYCODE_BACK
        val shouldBlockRecents = cfg.blockGestures && event.keyCode == KeyEvent.KEYCODE_APP_SWITCH

        if (shouldBlockBack || shouldBlockRecents) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                if (shouldBlockBack) {
                    controller.incrementBlockedBackPress()
                } else {
                    controller.incrementBlockedGesture()
                }
            }
            return true
        }

        return super.onKeyEvent(event)
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        isServiceRunning = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isServiceRunning: Boolean = false
            private set
    }
}
