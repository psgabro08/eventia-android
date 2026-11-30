package com.eventia.app.data.repository

import com.eventia.app.data.remote.EventiaApi
import com.eventia.app.data.remote.toDomain
import com.eventia.app.domain.model.Event
import com.eventia.app.domain.model.Venue
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VenuesRepository @Inject constructor(
    private val api: EventiaApi
) {
    suspend fun getVenues(): Resource<List<Venue>> {
        return safeApiCall(
            apiCall = { api.getVenues() },
            mapper = { list -> list.map { it.toDomain() } }
        )
    }

    suspend fun getVenueDetail(id: Int): Resource<Venue> {
        return safeApiCall(
            apiCall = { api.getVenueDetail(id) },
            mapper = { it.toDomain() }
        )
    }

    suspend fun getVenueEvents(id: Int): Resource<List<Event>> {
        return safeApiCall(
            apiCall = { api.getVenueEvents(id) },
            mapper = { list -> list.map { it.toDomain() } }
        )
    }
}