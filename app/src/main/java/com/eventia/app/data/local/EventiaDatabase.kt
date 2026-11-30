package com.eventia.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEventEntity::class, CachedEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EventiaDatabase : RoomDatabase() {
    abstract fun eventiaDao(): EventiaDao
}