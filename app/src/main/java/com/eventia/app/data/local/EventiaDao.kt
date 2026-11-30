package com.eventia.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EventiaDao {
    // --- Favoritos ---
    @Query("SELECT eventId FROM favorite_events")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEventEntity)

    @Query("DELETE FROM favorite_events WHERE eventId = :eventId")
    suspend fun removeFavorite(eventId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_events WHERE eventId = :eventId)")
    suspend fun isFavorite(eventId: Int): Boolean

    // --- Caché offline ---
    @Query("SELECT * FROM cached_events ORDER BY startsAtRaw ASC")
    fun observeCachedEvents(): Flow<List<CachedEventEntity>>

    @Query("SELECT * FROM cached_events WHERE id = :id LIMIT 1")
    suspend fun getCachedEventById(id: Int): CachedEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedEvents(events: List<CachedEventEntity>)

    @Query("DELETE FROM cached_events")
    suspend fun clearCachedEvents()
}