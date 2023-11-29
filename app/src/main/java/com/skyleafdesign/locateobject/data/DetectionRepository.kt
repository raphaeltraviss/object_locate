package com.skyleafdesign.locateobject.data

import com.skyleafdesign.locateobject.domain.DetectionCalculator
import com.skyleafdesign.locateobject.domain.GraphPoint
import com.skyleafdesign.locateobject.sensor.SensorSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DetectionRepository @Inject constructor(
  private val sensorSource: SensorSource,
  private val dao: DetectionDao,
  private val calculator: DetectionCalculator
) {

  fun observeDetection(): Flow<GraphPoint> =
    sensorSource.readings().map { reading ->
      GraphPoint(
        timestampMillis = reading.timestampMillis,
        confidence = calculator.confidence(reading.rawValue)
      )
    }
}
