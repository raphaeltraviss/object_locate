package com.skyleafdesign.locateobject.domain

import javax.inject.Inject

class DetectionCalculator @Inject constructor() {

  fun confidence(rawValue: Float): Float {
    val baseline = 50f
    val threshold = 100f
    return ((rawValue - baseline) / threshold).coerceIn(0f, 1f)
  }
}
