package com.eventia.app.di

import android.content.Context
import androidx.room.Room
import com.eventia.app.data.local.EventiaDao
import com.eventia.app.data.local.EventiaDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): EventiaDatabase {
        return Room.databaseBuilder(
            context,
            EventiaDatabase::class.java,
            "eventia_db"
        ).build()
    }

    @Provides
    fun provideEventiaDao(database: EventiaDatabase): EventiaDao {
        return database.eventiaDao()
    }
}