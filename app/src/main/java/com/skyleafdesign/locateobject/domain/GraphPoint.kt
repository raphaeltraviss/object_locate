package com.skyleafdesign.locateobject.domain

data class GraphPoint(
  val timestampMillis: Long,
  val confidence: Float,
  val rawValue: Float = 0f
)
