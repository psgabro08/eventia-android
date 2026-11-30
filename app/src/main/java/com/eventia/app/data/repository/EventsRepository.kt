package com.eventia.app.data.repository

import com.eventia.app.data.local.EventiaDao
import com.eventia.app.data.local.FavoriteEventEntity
import com.eventia.app.data.local.toCachedEntity
import com.eventia.app.data.local.toDomain
import com.eventia.app.data.remote.EventiaApi
import com.eventia.app.data.remote.toDomain
import com.eventia.app.domain.model.Category
import com.eventia.app.domain.model.Event
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventsRepository @Inject constructor(
    private val api: EventiaApi,
    private val dao: EventiaDao
) {
    fun observeFavoriteIds(): Flow<Set<Int>> =
        dao.observeFavoriteIds().map { it.toSet() }

    fun observeCachedEvents(): Flow<List<Event>> =
        dao.observeCachedEvents().map { list -> list.map { it.toDomain() } }

    suspend fun toggleFavorite(eventId: Int) {
        if (dao.isFavorite(eventId)) {
            dao.removeFavorite(eventId)
        } else {
            dao.addFavorite(FavoriteEventEntity(eventId))
        }
    }

    suspend fun getCategories(): Resource<List<Category>> {
        return safeApiCall(
            apiCall = { api.getCategories() },
            mapper = { list -> list.map { it.toDomain() } }
        )
    }

    suspend fun getEvents(query: String? = null, categoryId: Int? = null): Resource<List<Event>> {
        val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
        val networkResult = safeApiCall(
            apiCall = { api.getEvents(query = cleanQuery, categoryId = categoryId) },
            mapper = { list -> list.map { it.toDomain() } }
        )

        return when (networkResult) {
            is Resource.Success -> {
                if (cleanQuery == null && categoryId == null) {
                    dao.insertCachedEvents(networkResult.data.map { it.toCachedEntity() })
                }
                networkResult
            }
            is Resource.Error -> {
                val cached = dao.observeCachedEvents().first().map { it.toDomain() }
                val filtered = cached.filter { event ->
                    val matchesCategory = categoryId == null || event.category?.id == categoryId
                    val matchesQuery = cleanQuery == null ||
                            event.title.contains(cleanQuery, ignoreCase = true) ||
                            event.summary.contains(cleanQuery, ignoreCase = true)
                    matchesCategory && matchesQuery
                }
                if (filtered.isNotEmpty()) {
                    Resource.Success(filtered, isFromCache = true)
                } else {
                    networkResult
                }
            }
        }
    }

    suspend fun getEventDetail(id: Int): Resource<Event> {
        val networkResult = safeApiCall(
            apiCall = { api.getEventDetail(id) },
            mapper = { it.toDomain() }
        )
        return when (networkResult) {
            is Resource.Success -> {
                dao.insertCachedEvents(listOf(networkResult.data.toCachedEntity()))
                networkResult
            }
            is Resource.Error -> {
                val cached = dao.getCachedEventById(id)?.toDomain()
                if (cached != null) {
                    Resource.Success(cached, isFromCache = true)
                } else {
                    networkResult
                }
            }
        }
    }

    suspend fun attendEvent(eventId: Int): Resource<Event> {
        val result = safeApiCall(
            apiCall = { api.attendEvent(eventId) },
            mapper = { it.toDomain() }
        )
        if (result is Resource.Success) {
            dao.insertCachedEvents(listOf(result.data.toCachedEntity()))
        }
        return result
    }

    suspend fun cancelAttendance(eventId: Int): Resource<Event> {
        val result = safeApiCall(
            apiCall = { api.cancelAttendance(eventId) },
            mapper = { it.toDomain() }
        )
        if (result is Resource.Success) {
            dao.insertCachedEvents(listOf(result.data.toCachedEntity()))
        }
        return result
    }

    suspend fun getMyAttendances(): Resource<List<Event>> {
        return safeApiCall(
            apiCall = { api.getMyAttendances() },
            mapper = { list -> list.map { it.toDomain() } }
        )
    }
}