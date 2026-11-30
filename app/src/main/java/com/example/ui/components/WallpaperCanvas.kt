package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.ClickEffectType
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.engine.InteractiveParticleSystem
import kotlinx.coroutines.isActive

@Composable
fun InteractiveWallpaperCanvas(
    item: WallpaperItem,
    clickEffect: ClickEffectType,
    snowIntensity: Float,
    snowSpeed: Float = 1.45f,
    animateContinuously: Boolean,
    interactiveTouch: Boolean,
    modifier: Modifier = Modifier,
    onBackgroundTap: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val densityPx = LocalDensity.current.density
    val particleSystem = remember(item.seed) { InteractiveParticleSystem(item.seed) }
    var elapsedSec by remember(item.id) { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableIntStateOf(0) }

    val shouldAnimate = animateContinuously &&
        (item.category != WallpaperCategory.STATIC || interactiveTouch)

    LaunchedEffect(item.id, shouldAnimate, snowIntensity, snowSpeed) {
        if (!shouldAnimate) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                elapsedSec += dt
                particleSystem.step(
                    dtSec = dt,
                    atmosphere = item.atmosphere,
                    snowIntensity = snowIntensity,
                    snowSpeed = snowSpeed
                )
                frameTick++
            }
        }
    }

    val touchMod = if (interactiveTouch) {
        Modifier.pointerInput(item.id, clickEffect, densityPx) {
            detectTapGestures { offset ->
                particleSystem.spawnClickAnimation(
                    x = offset.x,
                    y = offset.y,
                    effect = clickEffect,
                    accentColor = item.accentColor.toInt(),
                    density = densityPx
                )
                onBackgroundTap?.invoke()
            }
        }
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize().then(touchMod)) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(item.photoUrl)
                .crossfade(true)
                .build(),
            placeholder = painterResource(id = R.drawable.img_hero_aurora_winter),
            error = painterResource(id = R.drawable.img_hero_aurora_winter),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (animateContinuously) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tick = frameTick
                val timeNow = if (tick >= 0) elapsedSec else elapsedSec
                drawIntoCanvas { canvas ->
                    val native = canvas.nativeCanvas
                    if (item.category != WallpaperCategory.STATIC) {
                        particleSystem.drawAtmosphereLayer(
                            canvas = native,
                            width = size.width,
                            height = size.height,
                            density = densityPx,
                            atmosphere = item.atmosphere,
                            snowIntensity = snowIntensity,
                            timeSec = timeNow
                        )
                    }
                    if (interactiveTouch) {
                        particleSystem.drawClickBursts(native, densityPx)
                    }
                }
            }
        }
    }
}
