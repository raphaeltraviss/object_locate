package com.skyleafdesign.locateobject.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import kotlin.math.sqrt

class MagnetometerSensorSource @Inject constructor(
  private val sensorManager: SensorManager
) : SensorSource {

  private val magnetometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

  init {
    Log.i(TAG, "magnetometer present: ${magnetometer != null} (${magnetometer?.name ?: "n/a"})")
  }

  override fun readings(): Flow<SensorReading> = callbackFlow {
    val sensor = magnetometer
    if (sensor == null) {
      Log.w(TAG, "no magnetometer; closing flow")
      close()
      return@callbackFlow
    }

    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        val v = event.values
        val magnitude = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
        trySend(
          SensorReading(
            timestampMillis = event.timestamp / 1_000_000L,
            rawValue = magnitude
          )
        )
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    val handlerThread = HandlerThread(THREAD_NAME).apply { start() }
    val handler = Handler(handlerThread.looper)
    val registered = sensorManager.registerListener(
      listener, sensor, SensorManager.SENSOR_DELAY_GAME, handler
    )
    if (!registered) {
      Log.w(TAG, "registerListener returned false; sensor unavailable")
      handlerThread.quitSafely()
      close()
      return@callbackFlow
    }

    awaitClose {
      sensorManager.unregisterListener(listener)
      handlerThread.quitSafely()
    }
  }

  companion object {
    private const val TAG = "MagnetometerSensor"
    private const val THREAD_NAME = "magnetometer-sensor"
  }
}
