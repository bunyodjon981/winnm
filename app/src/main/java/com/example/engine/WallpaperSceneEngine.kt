package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.example.R
import com.example.data.WallpaperItem
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max

object WallpaperSceneEngine {

    @Volatile
    private var cachedBitmapId: Int = -1
    @Volatile
    private var cachedBitmap: Bitmap? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun loadOrFetchPhotoBitmap(context: Context, item: WallpaperItem): Bitmap {
        cachedBitmap?.let { bmp ->
            if (cachedBitmapId == item.id && !bmp.isRecycled) {
                return bmp
            }
        }

        val cacheDir = File(context.cacheDir, "wallpaper_photos").apply { mkdirs() }
        val localFile = File(cacheDir, "wall_${item.id}.jpg")

        if (!localFile.exists() || localFile.length() < 4096L) {
            try {
                val conn = (URL(item.photoUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 10000
                    instanceFollowRedirects = true
                }
                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    conn.inputStream.use { input ->
                        FileOutputStream(localFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                conn.disconnect()
            } catch (_: Throwable) {
            }
        }

        val decoded = if (localFile.exists() && localFile.length() > 4096L) {
            BitmapFactory.decodeFile(localFile.absolutePath)
        } else {
            null
        } ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_hero_aurora_winter)

        cachedBitmapId = item.id
        cachedBitmap = decoded
        return decoded
    }

    fun getCachedOrFallbackBitmap(context: Context, item: WallpaperItem): Bitmap {
        cachedBitmap?.let { bmp ->
            if (cachedBitmapId == item.id && !bmp.isRecycled) {
                return bmp
            }
        }
        val cacheDir = File(context.cacheDir, "wallpaper_photos")
        val localFile = File(cacheDir, "wall_${item.id}.jpg")
        val decoded = if (localFile.exists() && localFile.length() > 4096L) {
            BitmapFactory.decodeFile(localFile.absolutePath)
        } else {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_hero_aurora_winter)
        }
        cachedBitmapId = item.id
        cachedBitmap = decoded
        return decoded
    }

    fun renderStaticBitmap(context: Context, item: WallpaperItem, width: Int, height: Int): Bitmap {
        val photo = loadOrFetchPhotoBitmap(context, item)
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        drawPhotoCover(canvas, photo, width.toFloat(), height.toFloat(), 0.5f, 0.5f, false)
        return out
    }

    fun drawPhotoCover(
        canvas: Canvas,
        photo: Bitmap,
        width: Float,
        height: Float,
        pointerXNorm: Float,
        pointerYNorm: Float,
        subtleParallax: Boolean
    ) {
        if (photo.isRecycled || photo.width <= 0 || photo.height <= 0) return
        val scale = max(width / photo.width.toFloat(), height / photo.height.toFloat()) *
            (if (subtleParallax) 1.04f else 1.0f)
        val drawW = photo.width * scale
        val drawH = photo.height * scale
        var left = (width - drawW) * 0.5f
        var top = (height - drawH) * 0.5f
        if (subtleParallax) {
            left += (0.5f - pointerXNorm) * (drawW - width) * 0.65f
            top += (0.5f - pointerYNorm) * (drawH - height) * 0.65f
        }
        val src = Rect(0, 0, photo.width, photo.height)
        val dst = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(photo, src, dst, paint)
    }
}
