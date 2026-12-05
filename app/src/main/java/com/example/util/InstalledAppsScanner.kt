package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isLikelyGame: Boolean
)

object InstalledAppsScanner {

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    private val knownGameKeywords = listOf(
        "pubg", "bgmi", "freefire", "dts.freefire", "codm", "callofduty",
        "mobilelegends", "genshin", "honkai", "roblox", "minecraft", "brawlstars",
        "clashroyale", "clashofclans", "valorant", "wildrift", "leagueoflegends",
        "asphalt", "ea.gp", "supercell", "gameloft", "mihoyo", "hoyoverse",
        "tencent.ig", "garena", "activision", "mojang", "niantic", "ea.game"
    )

    suspend fun scanLaunchableApps(context: Context): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    mainIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }

            val seen = HashSet<String>()
            val result = ArrayList<InstalledAppInfo>(resolveInfos.size)

            for (ri in resolveInfos) {
                val activityInfo = ri.activityInfo ?: continue
                val pkg = activityInfo.packageName ?: continue
                if (pkg == context.packageName || !seen.add(pkg)) continue

                val appInfo = activityInfo.applicationInfo
                val label = ri.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
                    ?: pkg

                val isCategoryGame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category == ApplicationInfo.CATEGORY_GAME
                } else {
                    false
                }
                @Suppress("DEPRECATION")
                val isLegacyFlagGame = (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
                val lowerPkg = pkg.lowercase()
                val matchesKnownPattern = knownGameKeywords.any { lowerPkg.contains(it) }

                result.add(
                    InstalledAppInfo(
                        packageName = pkg,
                        appName = label,
                        isLikelyGame = isCategoryGame || isLegacyFlagGame || matchesKnownPattern
                    )
                )
            }

            result.sortedWith(
                compareByDescending<InstalledAppInfo> { it.isLikelyGame }
                    .thenBy { it.appName.lowercase() }
            )
        }

    fun getAppIconBitmap(context: Context, packageName: String): ImageBitmap? {
        iconCache[packageName]?.let { return it }
        return runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bitmap = drawableToBitmap(drawable, 96)
            val imageBitmap = bitmap.asImageBitmap()
            iconCache[packageName] = imageBitmap
            imageBitmap
        }.getOrNull()
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else sizePx
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else sizePx
        val bitmap = Bitmap.createBitmap(
            sizePx.coerceAtLeast(1),
            sizePx.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
