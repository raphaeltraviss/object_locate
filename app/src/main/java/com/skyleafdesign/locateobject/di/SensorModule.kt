package com.skyleafdesign.locateobject.di

import android.content.Context
import android.hardware.SensorManager
import com.skyleafdesign.locateobject.sensor.MagnetometerSensorSource
import com.skyleafdesign.locateobject.sensor.SensorSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SensorModule {

  @Binds
  @Singleton
  abstract fun bindSensorSource(impl: MagnetometerSensorSource): SensorSource

  companion object {

    @Provides
    @Singleton
    fun provideSensorManager(@ApplicationContext context: Context): SensorManager =
      context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
  }
}
