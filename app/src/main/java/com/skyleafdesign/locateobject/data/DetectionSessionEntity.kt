package com.skyleafdesign.locateobject.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "detection_sessions")
data class DetectionSessionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val startTime: Long,
  val endTime: Long?,
  val peakConfidence: Float,
  val averageConfidence: Float,
  val thumbnailJson: String
)
