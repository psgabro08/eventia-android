package com.eventia.app.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface EventiaApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponseDto>

    @GET("me")
    suspend fun getMe(): Response<UserDto>

    @GET("categories")
    suspend fun getCategories(): Response<List<CategoryDto>>

    @GET("events")
    suspend fun getEvents(
        @Query("q") query: String? = null,
        @Query("category") categoryId: Int? = null
    ): Response<List<EventDto>>

    @GET("events/{id}")
    suspend fun getEventDetail(@Path("id") id: Int): Response<EventDto>

    @GET("venues")
    suspend fun getVenues(): Response<List<VenueDto>>

    @GET("venues/{id}")
    suspend fun getVenueDetail(@Path("id") id: Int): Response<VenueDto>

    @GET("venues/{id}/events")
    suspend fun getVenueEvents(@Path("id") id: Int): Response<List<EventDto>>

    @POST("events/{id}/attendance")
    suspend fun attendEvent(@Path("id") id: Int): Response<EventDto>

    @DELETE("events/{id}/attendance")
    suspend fun cancelAttendance(@Path("id") id: Int): Response<EventDto>

    @GET("me/attendances")
    suspend fun getMyAttendances(): Response<List<EventDto>>
}