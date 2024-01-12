package com.skyleafdesign.locateobject.ui.detect

import com.skyleafdesign.locateobject.domain.GraphPoint

data class DetectUiState(
  val isDetecting: Boolean = false,
  val points: List<GraphPoint> = emptyList(),
  val currentConfidence: Float = 0f,
  val currentRawValue: Float = 0f
)
