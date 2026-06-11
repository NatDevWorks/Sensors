package com.example.myapplication

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null

    private val gravity = FloatArray(3)
    private val magnetic = FloatArray(3)

    private lateinit var tiltText: TextView
    private lateinit var compassText: TextView
    private lateinit var statusText: TextView

    private var hasGravity = false
    private var hasMagnetic = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tiltText = findViewById(R.id.tiltText)
        compassText = findViewById(R.id.compassText)
        statusText = findViewById(R.id.statusText)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        statusText.text = "Accelerometer: ${accelerometer != null}\nMagnetometer: ${magnetometer != null}"
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                gravity[0] = event.values[0]
                gravity[1] = event.values[1]
                gravity[2] = event.values[2]
                hasGravity = true

                tiltText.text = """
                    Tilt Sensor
                    
                    X Tilt: ${event.values[0].roundToInt()}
                    Y Tilt: ${event.values[1].roundToInt()}
                    Z Force: ${event.values[2].roundToInt()}
                """.trimIndent()
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                magnetic[0] = event.values[0]
                magnetic[1] = event.values[1]
                magnetic[2] = event.values[2]
                hasMagnetic = true
            }
        }

        if (hasGravity && hasMagnetic) {
            updateCompass()
        }
    }

    private fun updateCompass() {
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val success = SensorManager.getRotationMatrix(
            rotationMatrix,
            null,
            gravity,
            magnetic
        )

        if (success) {
            SensorManager.getOrientation(rotationMatrix, orientation)

            var degrees = Math.toDegrees(orientation[0].toDouble()).roundToInt()

            if (degrees < 0) {
                degrees += 360
            }

            val direction = when (degrees) {
                in 337..360, in 0..22 -> "North"
                in 23..67 -> "North-East"
                in 68..112 -> "East"
                in 113..157 -> "South-East"
                in 158..202 -> "South"
                in 203..247 -> "South-West"
                in 248..292 -> "West"
                else -> "North-West"
            }

            compassText.text = """
                Compass Sensor
                
                Direction: $direction
                Degrees: $degrees°
            """.trimIndent()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this project
    }
}