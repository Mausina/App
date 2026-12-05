package ie.atu.mystuff.ui

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs
import kotlin.math.sqrt

private const val EARTH_GRAVITY = 9.81f
private const val SMOOTHING = 0.7f

// The light sensor reads the brightness in lux, null means this phone has no such sensor
@Composable
fun rememberLightLevel(): Float? {
    val context = LocalContext.current
    var level by remember { mutableStateOf<Float?>(null) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                level = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose { manager?.unregisterListener(listener) }
    }

    return level
}

// The accelerometer always feels gravity, so the movement is how far the reading is from it
@Composable
fun rememberMovementLevel(): Float {
    val context = LocalContext.current
    var level by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val force = sqrt(x * x + y * y + z * z)
                // One reading jumps a lot, so the new value only moves the old one a little
                level = level * SMOOTHING + abs(force - EARTH_GRAVITY) * (1f - SMOOTHING)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose { manager?.unregisterListener(listener) }
    }

    return level
}
