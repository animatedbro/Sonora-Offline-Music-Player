package com.sonora.player

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import kotlin.math.sqrt
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.BackgroundAtmosphereOverlay
import com.sonora.player.ui.navigation.SonoraAppScaffold
import com.sonora.player.ui.screens.OnboardingScreen
import com.sonora.player.ui.theme.SonoraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: SonoraMainViewModel by viewModels()
    private var sensorManager: SensorManager? = null
    private var lastShakeTimeMs: Long = 0L

    private val shakeListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (!viewModel.preferences.value.shakeToSkip) return
            val gForce = sqrt(
                event.values[0] * event.values[0] +
                event.values[1] * event.values[1] +
                event.values[2] * event.values[2]
            ) / SensorManager.GRAVITY_EARTH
            val now = System.currentTimeMillis()
            if (gForce > 2.35f && now - lastShakeTimeMs > 1200L) {
                lastShakeTimeMs = now
                viewModel.playbackController.skipNext()
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemStatusBar()

        val initialWrappedYear = intent?.getIntExtra("open_wrapped_year", -1)?.takeIf { it > 0 }

        setContent {
            val prefs by viewModel.effectivePreferences.collectAsState()
            var hasPermission by remember { mutableStateOf(checkAudioPermission()) }

            LaunchedEffect(hasPermission) {
                if (hasPermission) {
                    viewModel.onPermissionGrantedAndScan(forceFull = false)
                }
            }

            DisposableEffect(prefs.shakeToSkip) {
                if (prefs.shakeToSkip) {
                    val sm = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
                    sensorManager = sm
                    sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { accel ->
                        sm.registerListener(shakeListener, accel, SensorManager.SENSOR_DELAY_NORMAL)
                    }
                }
                onDispose {
                    sensorManager?.unregisterListener(shakeListener)
                }
            }

            SonoraTheme(themeMode = prefs.themeMode, appColorScheme = prefs.appColorScheme, appFontStyle = prefs.appFontStyle, appSkin = prefs.appSkin) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .displayCutoutPadding()
                ) {
                    BackgroundAtmosphereOverlay(atmosphere = prefs.backgroundAtmosphere)
                    if (!hasPermission) {
                        OnboardingScreen(
                            onPermissionGranted = {
                                hasPermission = true
                            }
                        )
                    } else {
                        SonoraAppScaffold(
                            viewModel = viewModel,
                            initialWrappedYear = initialWrappedYear
                        )
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemStatusBar()
    }

    private fun hideSystemStatusBar() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }

    override fun onStart() {
        super.onStart()
        viewModel.playbackController.setUiForeground(true)
        if (viewModel.preferences.value.shakeToSkip) {
            val sm = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            sensorManager = sm
            sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { accel ->
                sm.registerListener(shakeListener, accel, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
        viewModel.checkReelsReshuffleOnForeground()
    }

    override fun onStop() {
        super.onStop()
        viewModel.playbackController.setUiForeground(false)
        sensorManager?.unregisterListener(shakeListener)
        viewModel.onAppBackgrounded()
    }

    private fun checkAudioPermission(): Boolean {
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED
    }
}
