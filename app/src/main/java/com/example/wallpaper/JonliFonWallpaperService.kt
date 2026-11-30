package com.example.wallpaper

import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.data.PreferencesRepository
import com.example.data.UserSettingsState
import com.example.data.WallpaperCatalog
import com.example.data.WallpaperCategory
import com.example.engine.InteractiveParticleSystem
import com.example.engine.WallpaperSceneEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class JonliFonWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = JonliFonEngine()

    inner class JonliFonEngine : Engine() {
        private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private val particles = InteractiveParticleSystem(2026)
        private var settings = UserSettingsState()
        private var renderJob: Job? = null
        private var prefetchJob: Job? = null
        private var pointerXNorm = 0.5f
        private var pointerYNorm = 0.5f
        private var surfaceWidth = 1080f
        private var surfaceHeight = 1920f
        private var isVisibleSurface = false

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            val repo = PreferencesRepository(applicationContext)
            serviceScope.launch {
                repo.settingsFlow.collectLatest { latest ->
                    settings = latest
                    prefetchJob?.cancel()
                    prefetchJob = serviceScope.launch(Dispatchers.IO) {
                        val wp = WallpaperCatalog.findById(latest.selectedWallpaperId)
                        WallpaperSceneEngine.loadOrFetchPhotoBitmap(applicationContext, wp)
                    }
                }
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width.toFloat().coerceAtLeast(1f)
            surfaceHeight = height.toFloat().coerceAtLeast(1f)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isVisibleSurface = visible
            if (visible) {
                startRenderLoop()
            } else {
                renderJob?.cancel()
            }
        }

        override fun onTouchEvent(event: MotionEvent?) {
            if (event != null && (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_MOVE)) {
                pointerXNorm = (event.x / surfaceWidth).coerceIn(0f, 1f)
                pointerYNorm = (event.y / surfaceHeight).coerceIn(0f, 1f)
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    val wallpaper = WallpaperCatalog.findById(settings.selectedWallpaperId)
                    val density = (surfaceWidth / 380f).coerceIn(1f, 3f)
                    particles.spawnClickAnimation(
                        x = event.x,
                        y = event.y,
                        effect = settings.clickEffect,
                        accentColor = wallpaper.accentColor.toInt(),
                        density = density
                    )
                }
            }
            super.onTouchEvent(event)
        }

        private fun startRenderLoop() {
            renderJob?.cancel()
            renderJob = serviceScope.launch {
                var lastNanos = System.nanoTime()
                val startNanos = lastNanos
                while (isActive && isVisibleSurface) {
                    val now = System.nanoTime()
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
                    val elapsed = (now - startNanos) / 1_000_000_000f
                    lastNanos = now

                    val wallpaper = WallpaperCatalog.findById(settings.selectedWallpaperId)
                    particles.step(
                        dtSec = dt,
                        atmosphere = wallpaper.atmosphere,
                        snowIntensity = settings.snowIntensity,
                        snowSpeed = settings.snowSpeed
                    )

                    val holder = surfaceHolder
                    val canvas = try {
                        holder.lockCanvas()
                    } catch (_: Throwable) {
                        null
                    }
                    if (canvas != null) {
                        try {
                            val w = canvas.width.toFloat()
                            val h = canvas.height.toFloat()
                            val density = (w / 380f).coerceIn(1f, 3f)
                            val bmp = WallpaperSceneEngine.getCachedOrFallbackBitmap(applicationContext, wallpaper)
                            WallpaperSceneEngine.drawPhotoCover(
                                canvas = canvas,
                                photo = bmp,
                                width = w,
                                height = h,
                                pointerXNorm = pointerXNorm,
                                pointerYNorm = pointerYNorm,
                                subtleParallax = wallpaper.category == WallpaperCategory.LIVE
                            )
                            if (wallpaper.category != WallpaperCategory.STATIC) {
                                particles.drawAtmosphereLayer(
                                    canvas = canvas,
                                    width = w,
                                    height = h,
                                    density = density,
                                    atmosphere = wallpaper.atmosphere,
                                    snowIntensity = settings.snowIntensity,
                                    timeSec = elapsed
                                )
                            }
                            particles.drawClickBursts(canvas, density)
                        } finally {
                            try {
                                holder.unlockCanvasAndPost(canvas)
                            } catch (_: Throwable) {
                            }
                        }
                    }
                    delay(16L)
                }
            }
        }

        override fun onDestroy() {
            renderJob?.cancel()
            prefetchJob?.cancel()
            serviceScope.cancel()
            super.onDestroy()
        }
    }
}
