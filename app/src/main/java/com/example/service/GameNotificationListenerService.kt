package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.GameShieldApplication

class GameNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val controller = runCatching { GameShieldApplication.getController(this) }.getOrNull()
            ?: return
        val session = controller.sessionState.value
        if (!session.isGameModeActive) return

        val cfg = controller.config.value
        val notification = sbn.notification ?: return
        val category = notification.category

        if (category == Notification.CATEGORY_CALL && cfg.blockIncomingCalls) {
            runCatching { cancelNotification(sbn.key) }
            controller.incrementBlockedCall()
            return
        }

        val isSystemAlert = category == Notification.CATEGORY_ALARM ||
            category == Notification.CATEGORY_STOPWATCH

        if (cfg.blockNotifications && !sbn.isOngoing && !isSystemAlert) {
            runCatching { cancelNotification(sbn.key) }
            controller.incrementBlockedNotification()
        }
    }

    override fun onListenerDisconnected() {
        isConnected = false
        super.onListenerDisconnected()
    }

    companion object {
        @Volatile
        var isConnected: Boolean = false
            private set
    }
}
