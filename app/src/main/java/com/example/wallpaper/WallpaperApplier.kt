package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.WallpaperItem
import com.example.engine.WallpaperSceneEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WallpaperApplier {

    suspend fun applyStaticWallpaper(context: Context, item: WallpaperItem): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val manager = WallpaperManager.getInstance(context)
                val metrics = context.resources.displayMetrics
                val w = metrics.widthPixels.coerceIn(720, 1440)
                val h = metrics.heightPixels.coerceIn(1280, 2960)
                val bitmap = WallpaperSceneEngine.renderStaticBitmap(context, item, w, h)
                try {
                    manager.setBitmap(bitmap)
                } finally {
                    bitmap.recycle()
                }
                Unit
            }
        }

    suspend fun restoreDefaultSystemWallpaper(context: Context): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                WallpaperManager.getInstance(context).clear()
                Unit
            }
        }

    fun launchLiveWallpaperChooser(context: Context): Boolean {
        return try {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, JonliFonWallpaperService::class.java)
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun launchSelfUninstall(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
