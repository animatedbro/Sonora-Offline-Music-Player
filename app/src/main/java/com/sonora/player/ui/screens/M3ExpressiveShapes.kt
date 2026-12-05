package com.sonora.player.ui.screens

import android.content.Context
import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.graphics.shapes.rectangle
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlin.math.abs

object M3ExpressiveShapes {
    val Circle: RoundedPolygon = RoundedPolygon.circle(
        numVertices = 12
    ).normalized()

    val Squircle: RoundedPolygon = RoundedPolygon.rectangle(
        width = 1f,
        height = 1f,
        rounding = CornerRounding(radius = 0.24f, smoothing = 0.6f)
    ).normalized()

    val Cookie4Sided: RoundedPolygon = RoundedPolygon.star(
        numVerticesPerRadius = 4,
        radius = 1f,
        innerRadius = 0.78f,
        rounding = CornerRounding(radius = 0.24f, smoothing = 0.5f),
        innerRounding = CornerRounding(radius = 0.24f, smoothing = 0.5f)
    ).normalized()

    val Cookie9Sided: RoundedPolygon = RoundedPolygon.star(
        numVerticesPerRadius = 9,
        radius = 1f,
        innerRadius = 0.80f,
        rounding = CornerRounding(radius = 0.18f, smoothing = 0.5f),
        innerRounding = CornerRounding(radius = 0.18f, smoothing = 0.5f)
    ).normalized()

    val Sunny: RoundedPolygon = RoundedPolygon.star(
        numVerticesPerRadius = 8,
        radius = 1f,
        innerRadius = 0.72f,
        rounding = CornerRounding(radius = 0.16f, smoothing = 0.4f),
        innerRounding = CornerRounding(radius = 0.16f, smoothing = 0.4f)
    ).normalized()

    val SoftBurst: RoundedPolygon = RoundedPolygon.star(
        numVerticesPerRadius = 10,
        radius = 1f,
        innerRadius = 0.82f,
        rounding = CornerRounding(radius = 0.16f, smoothing = 0.5f),
        innerRounding = CornerRounding(radius = 0.16f, smoothing = 0.5f)
    ).normalized()

    private val HaloChoices = listOf(Cookie4Sided, Cookie9Sided, Sunny, SoftBurst)

    fun haloShapeForSong(songId: Long): RoundedPolygon {
        val index = (abs(songId) % HaloChoices.size).toInt()
        return HaloChoices[index]
    }
}

class MorphShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotationDegrees: Float = 0f
) : Shape {
    private val androidPath = AndroidPath()
    private val matrix = Matrix()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        androidPath.rewind()
        morph.toPath(progress = progress.coerceIn(0f, 1f), path = androidPath)
        matrix.reset()
        if (rotationDegrees != 0f) {
            matrix.postRotate(rotationDegrees, 0.5f, 0.5f)
        }
        matrix.postScale(size.width, size.height)
        androidPath.transform(matrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

class PolygonShape(
    private val polygon: RoundedPolygon,
    private val rotationDegrees: Float = 0f
) : Shape {
    private val androidPath = AndroidPath()
    private val matrix = Matrix()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        androidPath.rewind()
        polygon.toPath(androidPath)
        matrix.reset()
        if (rotationDegrees != 0f) {
            matrix.postRotate(rotationDegrees, 0.5f, 0.5f)
        }
        matrix.postScale(size.width, size.height)
        androidPath.transform(matrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReduceMotionEnabled(context) }
}

fun isReduceMotionEnabled(context: Context): Boolean {
    return runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)
}

@Composable
fun rememberHaloRotationState(
    isPlaying: Boolean,
    reduceMotion: Boolean
): State<Float> {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    val isResumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isPlaying, isResumed, reduceMotion) {
        if (!isPlaying || !isResumed || reduceMotion) {
            rotation.stop()
            return@LaunchedEffect
        }
        while (true) {
            val start = rotation.value % 360f
            rotation.snapTo(start)
            rotation.animateTo(
                targetValue = start + 360f,
                animationSpec = tween(durationMillis = 40_000, easing = LinearEasing)
            )
        }
    }

    return rotation.asState()
}

object M3ExpressiveMotion {
    fun <T> fastSpatialSpec(): SpringSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = 800f
    )

    fun <T> defaultSpatialSpec(): SpringSpec<T> = spring(
        dampingRatio = 0.68f,
        stiffness = 380f
    )
}
