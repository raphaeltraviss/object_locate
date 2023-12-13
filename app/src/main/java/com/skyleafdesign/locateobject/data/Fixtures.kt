package com.skyleafdesign.locateobject.data

import com.skyleafdesign.locateobject.domain.DetectionSession
import kotlin.math.exp
import kotlin.random.Random

internal object Fixtures {

  private const val THUMBNAIL_RESOLUTION = 48
  private const val SESSION_COUNT = 15
  private const val HOUR_MILLIS = 60L * 60L * 1000L
  private const val SESSION_LENGTH_MILLIS = 30L * 1000L

  val sessions: List<DetectionSession> by lazy {
    val now = System.currentTimeMillis()
    List(SESSION_COUNT) { i ->
      val rand = Random(i.toLong())
      val start = now - i * 3L * HOUR_MILLIS - rand.nextLong(0L, HOUR_MILLIS)
      val thumbnail = generateBump(rand)

      DetectionSession(
        id = (i + 1).toLong(),
        startTime = start,
        endTime = start + SESSION_LENGTH_MILLIS,
        peakConfidence = thumbnail.max(),
        averageConfidence = thumbnail.average().toFloat(),
        thumbnailValues = thumbnail
      )
    }
  }

  private fun generateBump(rand: Random): List<Float> {
    val center = rand.nextDouble() * (THUMBNAIL_RESOLUTION - 16) + 8
    val sigma = 4.0 + rand.nextDouble() * 4.0
    val peakHeight = 0.5 + rand.nextDouble() * 0.5

    return List(THUMBNAIL_RESOLUTION) { i ->
      val dx = i - center
      val gaussian = exp(-(dx * dx) / (2.0 * sigma * sigma))
      val noise = (rand.nextDouble() - 0.5) * 0.06
      (gaussian * peakHeight + noise).coerceIn(0.0, 1.0).toFloat()
    }
  }
}
