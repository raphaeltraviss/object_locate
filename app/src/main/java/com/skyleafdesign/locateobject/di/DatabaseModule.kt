package com.skyleafdesign.locateobject.di

import android.content.Context
import androidx.room.Room
import com.skyleafdesign.locateobject.data.AppDatabase
import com.skyleafdesign.locateobject.data.DetectionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

  @Provides
  @Singleton
  fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
    Room.databaseBuilder(context, AppDatabase::class.java, "detector.db").build()

  @Provides
  fun provideDetectionDao(db: AppDatabase): DetectionDao = db.detectionDao()
}
