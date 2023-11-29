package com.skyleafdesign.locateobject.di

import com.skyleafdesign.locateobject.sensor.MagnetometerSensorSource
import com.skyleafdesign.locateobject.sensor.SensorSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SensorModule {

  @Binds
  @Singleton
  abstract fun bindSensorSource(impl: MagnetometerSensorSource): SensorSource
}
