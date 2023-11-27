package com.skyleafdesign.locateobject.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DetectionDao {

  @Insert
  suspend fun insertSession(session: DetectionSessionEntity): Long

  @Insert
  suspend fun insertSamples(samples: List<SampleEntity>)

  @Query("SELECT * FROM detection_sessions ORDER BY startTime DESC")
  fun getSessions(): Flow<List<DetectionSessionEntity>>

  @Query("SELECT * FROM samples WHERE sessionId = :id ORDER BY timestamp ASC")
  fun getSamples(id: Long): Flow<List<SampleEntity>>
}
