package com.skyleafdesign.locateobject.domain

data class DetectionSession(
  val id: Long,
  val startTime: Long,
  val endTime: Long?,
  val peakConfidence: Float,
  val averageConfidence: Float,
  val thumbnailValues: List<Float>
)
