package com.skyleafdesign.locateobject.sensor

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class MagnetometerSensorSource @Inject constructor() : SensorSource {

  override fun readings(): Flow<SensorReading> = emptyFlow()
}
