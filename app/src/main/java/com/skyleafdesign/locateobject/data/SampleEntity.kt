package com.skyleafdesign.locateobject.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "samples",
  indices = [Index("sessionId")]
)
data class SampleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sessionId: Long,
  val timestamp: Long,
  val value: Float
)
