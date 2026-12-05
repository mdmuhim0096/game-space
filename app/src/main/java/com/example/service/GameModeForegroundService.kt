package com.example.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.GameShieldApplication
import com.example.MainActivity
import com.example.R
import com.example.data.FloatingEdge
import com.example.data.ShieldConfig
import com.example.util.PermissionChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameModeForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var monitorJob: Job? = null
    private var windowManager: WindowManager? = null

    private var exitPillView: View? = null
    private var exitPillParams: WindowManager.LayoutParams? = null
    private var leftGuardView: View? = null
    private var rightGuardView: View? = null
    private var bottomGuardView: View? = null

    private var lastShownEdge: FloatingEdge? = null
    private var lastKeepScreenOn: Boolean? = null
    private var lastGuardSettings: List<Any>? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_EXIT_GAME_MODE -> {
                val controller = GameShieldApplication.getController(this)
                controller.exitGameMode(isManualExit = true)
                Toast.makeText(this, "Game Mode Exited", Toast.LENGTH_SHORT).show()
                return START_NOT_STICKY
            }
        }

        val controller = GameShieldApplication.getController(this)
        val session = controller.sessionState.value
        val cfg = controller.config.value

        val needsMonitor = cfg.autoDetectEnabled &&
            !GameAccessibilityService.isServiceRunning &&
            PermissionChecker.hasUsageStatsPermission(this)

        if (!session.isGameModeActive && !needsMonitor) {
            removeAllOverlays()
            stopForegroundCompat()
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundCompat(buildNotification(session.isGameModeActive, session.activeGameName))

        if (session.isGameModeActive) {
            syncOverlays(cfg)
        } else {
            removeAllOverlays()
        }

        if (needsMonitor) {
            ensureUsageMonitorRunning()
        } else {
            monitorJob?.cancel()
            monitorJob = null
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        monitorJob?.cancel()
        removeAllOverlays()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun stopForegroundCompat() {
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun ensureUsageMonitorRunning() {
        if (monitorJob?.isActive == true) return
        monitorJob = serviceScope.launch {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
            while (isActive) {
                if (powerManager?.isInteractive != false && usageStatsManager != null) {
                    val now = System.currentTimeMillis()
                    val events = runCatching {
                        usageStatsManager.queryEvents(now - 5_000L, now)
                    }.getOrNull()
                    if (events != null) {
                        val event = UsageEvents.Event()
                        var latestPkg: String? = null
                        var latestTs = 0L
                        while (events.hasNextEvent()) {
                            events.getNextEvent(event)
                            val isForegroundEvent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
                            } else {
                                @Suppress("DEPRECATION")
                                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                            }
                            if (isForegroundEvent && event.timeStamp >= latestTs) {
                                latestTs = event.timeStamp
                                latestPkg = event.packageName
                            }
                        }
                        if (latestPkg != null) {
                            GameShieldApplication.getController(this@GameModeForegroundService)
                                .onForegroundPackageChanged(latestPkg)
                        }
                    }
                }
                delay(1200L)
            }
        }
    }

    private fun syncOverlays(cfg: ShieldConfig) {
        if (!PermissionChecker.canDrawOverlays(this)) {
            removeAllOverlays()
            return
        }

        if (cfg.blockGestures && (cfg.leftEdgeGuard || cfg.rightEdgeGuard || cfg.bottomEdgeGuard)) {
            ensureEdgeGuards(cfg)
        } else {
            removeEdgeGuards()
            lastGuardSettings = null
        }

        if (lastShownEdge != cfg.floatingButtonEdge || lastKeepScreenOn != cfg.keepScreenOn) {
            removeExitPill()
            lastShownEdge = cfg.floatingButtonEdge
            lastKeepScreenOn = cfg.keepScreenOn
        }
        ensureExitPill(cfg)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun ensureEdgeGuards(cfg: ShieldConfig) {
        val wm = windowManager ?: return
        val settings = listOf(
            cfg.leftEdgeGuard, cfg.rightEdgeGuard, cfg.bottomEdgeGuard,
            cfg.edgeGuardWidthDp, cfg.sideGuardHeightPercent, cfg.bottomGuardHeightDp
        )
        if (lastGuardSettings != settings) {
            removeEdgeGuards()
            lastGuardSettings = settings
        }

        val edgeWidthPx = dpToPx(cfg.edgeGuardWidthDp.coerceIn(8, 48))
        val sideHeightPx = (resources.displayMetrics.heightPixels *
            (cfg.sideGuardHeightPercent.coerceIn(30, 90) / 100f)).toInt()
        val bottomWidthPx = (resources.displayMetrics.widthPixels * 0.58f).toInt()
        val bottomHeightPx = dpToPx(cfg.bottomGuardHeightDp.coerceIn(8, 48))

        if (cfg.leftEdgeGuard && leftGuardView == null) {
            val view = createEdgeGuardView(isHorizontal = false)
            val params = overlayLayoutParams(
                width = edgeWidthPx,
                height = sideHeightPx,
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
            )
            runCatching { wm.addView(view, params); leftGuardView = view }
        }

        if (cfg.rightEdgeGuard && rightGuardView == null) {
            val view = createEdgeGuardView(isHorizontal = false)
            val params = overlayLayoutParams(
                width = edgeWidthPx,
                height = sideHeightPx,
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
            )
            runCatching { wm.addView(view, params); rightGuardView = view }
        }

        if (cfg.bottomEdgeGuard && bottomGuardView == null) {
            val view = createEdgeGuardView(isHorizontal = true)
            val params = overlayLayoutParams(
                width = bottomWidthPx,
                height = bottomHeightPx,
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            )
            runCatching { wm.addView(view, params); bottomGuardView = view }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createEdgeGuardView(isHorizontal: Boolean): View {
        val view = View(this).apply {
            val bg = GradientDrawable().apply {
                setColor(Color.argb(14, 0, 229, 163))
                cornerRadius = dpToPx(8).toFloat()
            }
            background = bg
            contentDescription = if (isHorizontal) {
                "Bottom gesture guard active"
            } else {
                "Side back gesture guard active"
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            view.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                v.systemGestureExclusionRects = listOf(Rect(0, 0, v.width, v.height))
            }
        }

        var lastHintAt = 0L
        view.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                GameShieldApplication.getController(this).incrementBlockedGesture()
                v.background = GradientDrawable().apply {
                    setColor(Color.argb(64, 0, 229, 163))
                    cornerRadius = dpToPx(8).toFloat()
                }
                v.postDelayed({
                    v.background = GradientDrawable().apply {
                        setColor(Color.argb(14, 0, 229, 163))
                        cornerRadius = dpToPx(8).toFloat()
                    }
                }, 280L)
                val now = System.currentTimeMillis()
                if (now - lastHintAt > 3000L) {
                    lastHintAt = now
                    Toast.makeText(
                        this,
                        "Gesture Guarded • Tap EXIT button to leave Game Mode",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            true
        }
        return view
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun ensureExitPill(cfg: ShieldConfig) {
        if (exitPillView != null) return
        val wm = windowManager ?: return

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(12), dpToPx(9), dpToPx(14), dpToPx(9))
            elevation = dpToPx(8).toFloat()
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E6111722"))
                setStroke(dpToPx(1), Color.parseColor("#FFFF4D5A"))
                cornerRadius = dpToPx(24).toFloat()
            }
            contentDescription = getString(R.string.exit_game_mode)
        }

        val statusDot = View(this).apply {
            val size = dpToPx(9)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                marginEnd = dpToPx(7)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#FF00E5A3"))
            }
        }

        val label = TextView(this).apply {
            text = "EXIT"
            setTextColor(Color.parseColor("#FFFF4D5A"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }

        container.addView(statusDot)
        container.addView(label)

        val gravityHorizontal = if (cfg.floatingButtonEdge == FloatingEdge.LEFT) {
            Gravity.START
        } else {
            Gravity.END
        }

        val params = overlayLayoutParams(
            width = WindowManager.LayoutParams.WRAP_CONTENT,
            height = WindowManager.LayoutParams.WRAP_CONTENT,
            gravity = gravityHorizontal or Gravity.TOP,
            keepScreenOn = cfg.keepScreenOn
        ).apply {
            x = dpToPx(8)
            y = (resources.displayMetrics.heightPixels * 0.22f).toInt()
        }

        var initialY = 0
        var initialTouchY = 0f
        var isDrag = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialY = params.y
                    initialTouchY = event.rawY
                    isDrag = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val deltaY = (event.rawY - initialTouchY).toInt()
                    if (abs(deltaY) > dpToPx(6)) {
                        isDrag = true
                        val maxY = (resources.displayMetrics.heightPixels - dpToPx(100)).coerceAtLeast(dpToPx(60))
                        params.y = (initialY + deltaY).coerceIn(dpToPx(36), maxY)
                        runCatching { wm.updateViewLayout(container, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!isDrag) {
                        GameShieldApplication.getController(this).exitGameMode(isManualExit = true)
                        Toast.makeText(this, "Game Mode Exited", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                else -> false
            }
        }

        runCatching {
            wm.addView(container, params)
            exitPillView = container
            exitPillParams = params
        }
    }

    private fun overlayLayoutParams(
        width: Int,
        height: Int,
        gravity: Int,
        keepScreenOn: Boolean = false
    ): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN

        if (keepScreenOn) {
            flags = flags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        }

        return WindowManager.LayoutParams(
            width,
            height,
            type,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun removeAllOverlays() {
        removeEdgeGuards()
        removeExitPill()
    }

    private fun removeEdgeGuards() {
        val wm = windowManager ?: return
        listOf(leftGuardView, rightGuardView, bottomGuardView).forEach { v ->
            if (v != null) {
                runCatching { wm.removeViewImmediate(v) }
            }
        }
        leftGuardView = null
        rightGuardView = null
        bottomGuardView = null
        lastGuardSettings = null
    }

    private fun removeExitPill() {
        val wm = windowManager ?: return
        exitPillView?.let { v ->
            runCatching { wm.removeViewImmediate(v) }
        }
        exitPillView = null
        exitPillParams = null
    }

    private fun buildNotification(isActive: Boolean, gameName: String?): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            100,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val exitIntent = PendingIntent.getService(
            this,
            101,
            Intent(this, GameModeForegroundService::class.java).apply {
                action = ACTION_EXIT_GAME_MODE
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isActive) {
            "GameShield Active • ${gameName ?: "Game Mode"}"
        } else {
            "GameShield Auto-Detect Ready"
        }

        val text = if (isActive) {
            "Notifications, calls, and accidental gestures are shielded."
        } else {
            "Waiting for you to launch a tracked game."
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        if (isActive) {
            builder.addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.exit_game_mode),
                exitIntent
            )
        }

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.fgs_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.fgs_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    companion object {
        private const val CHANNEL_ID = "gameshield_mode_channel"
        private const val NOTIFICATION_ID = 7001
        private const val ACTION_SYNC_STATE = "com.example.action.SYNC_STATE"
        private const val ACTION_START_MONITOR = "com.example.action.START_MONITOR"
        private const val ACTION_EXIT_GAME_MODE = "com.example.action.EXIT_GAME_MODE"

        fun syncState(context: Context) {
            val intent = Intent(context, GameModeForegroundService::class.java).apply {
                action = ACTION_SYNC_STATE
            }
            startServiceCompat(context, intent)
        }

        fun startBackgroundMonitor(context: Context) {
            val intent = Intent(context, GameModeForegroundService::class.java).apply {
                action = ACTION_START_MONITOR
            }
            startServiceCompat(context, intent)
        }

        private fun startServiceCompat(context: Context, intent: Intent) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }
}
