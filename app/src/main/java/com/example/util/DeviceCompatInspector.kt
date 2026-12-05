package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.view.Display
import com.example.data.DeviceCompatibilityInfo
import java.util.Locale
import kotlin.math.roundToInt

object DeviceCompatInspector {

    private val gamingBrands = setOf(
        "asus", "rog", "nubia", "redmagic", "blackshark", "iqoo", "realme", "lenovo"
    )

    fun inspect(context: Context): DeviceCompatibilityInfo {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val model = Build.MODEL
        val androidVersion = Build.VERSION.RELEASE
        val apiLevel = Build.VERSION.SDK_INT

        val navModeInt = runCatching {
            Settings.Secure.getInt(context.contentResolver, "navigation_mode")
        }.getOrDefault(-1)

        val (navLabel, isGesture) = when (navModeInt) {
            2 -> "Gesture Navigation" to true
            1 -> "2-Button Navigation" to false
            0 -> "3-Button Navigation" to false
            else -> "Adaptive Navigation" to true
        }

        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshRate = display?.mode?.refreshRate?.roundToInt() ?: 60

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val ramGb = if (memInfo.totalMem > 0L) {
            val gb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
            String.format(Locale.US, "%.1f GB", gb)
        } else {
            "Standard"
        }

        val brandLower = "${Build.MANUFACTURER} ${Build.BRAND} ${Build.MODEL}".lowercase(Locale.US)
        val isGamingBrand = gamingBrands.any { brandLower.contains(it) }

        return DeviceCompatibilityInfo(
            manufacturer = manufacturer,
            model = model,
            androidVersion = androidVersion,
            apiLevel = apiLevel,
            navigationModeLabel = navLabel,
            isGestureNav = isGesture,
            refreshRateHz = refreshRate,
            totalRamGb = ramGb,
            isGamingBrandedPhone = isGamingBrand
        )
    }
}
