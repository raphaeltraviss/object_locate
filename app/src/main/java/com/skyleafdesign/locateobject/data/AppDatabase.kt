package com.skyleafdesign.locateobject.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
  entities = [DetectionSessionEntity::class, SampleEntity::class],
  version = 1,
  exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun detectionDao(): DetectionDao
}
