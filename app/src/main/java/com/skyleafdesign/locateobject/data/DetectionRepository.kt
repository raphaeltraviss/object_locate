package com.skyleafdesign.locateobject.data

import com.skyleafdesign.locateobject.domain.DetectionCalculator
import com.skyleafdesign.locateobject.domain.DetectionSession
import com.skyleafdesign.locateobject.domain.GraphPoint
import com.skyleafdesign.locateobject.sensor.SensorSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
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

  fun getSessions(): Flow<List<DetectionSession>> =
    dao.getSessions().map { rows -> rows.map { it.toDomain() } }

  fun getSession(id: Long): Flow<DetectionSession?> =
    // TODO: add `@Query("SELECT * FROM detection_sessions WHERE id = :id")` to DetectionDao
    //       and map a single row here. Returning empty for now so callers compile.
    flowOf(null)

  fun getSamples(id: Long): Flow<List<GraphPoint>> =
    dao.getSamples(id).map { rows ->
      rows.map { GraphPoint(timestampMillis = it.timestamp, confidence = it.value) }
    }

  suspend fun saveSession(session: DetectionSession, samples: List<GraphPoint>) {
    // TODO: insert DetectionSessionEntity, capture returned rowId, then insert
    //       SampleEntity rows tagged with that sessionId. Wrap in a @Transaction
    //       dao method once both writes are needed atomically.
  }

  private fun DetectionSessionEntity.toDomain(): DetectionSession =
    DetectionSession(
      id = id,
      startTime = startTime,
      endTime = endTime,
      peakConfidence = peakConfidence,
      averageConfidence = averageConfidence,
      // TODO: parse thumbnailJson into List<Float> once a JSON lib is chosen
      //       (likely kotlinx.serialization). Empty list keeps thumbnails
      //       blank but doesn't break the sessions list.
      thumbnailValues = emptyList()
    )
}
