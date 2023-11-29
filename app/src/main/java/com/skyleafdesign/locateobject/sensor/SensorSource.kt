package com.skyleafdesign.locateobject.sensor

import kotlinx.coroutines.flow.Flow

interface SensorSource {
  fun readings(): Flow<SensorReading>
}

data class SensorReading(
  val timestampMillis: Long,
  val rawValue: Float
)
