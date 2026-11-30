package com.eventia.app.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String)

data class AuthResponseDto(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String
)

data class CategoryDto(
    val id: Int,
    val name: String
)

data class VenueDto(
    val id: Int,
    val name: String,
    val address: String?,
    val description: String?,
    @SerializedName("openingHours") val openingHours: String?,
    @SerializedName("imageUrl") val imageUrl: String?,
    val lat: Double?,
    val lng: Double?,
    @SerializedName("upcomingEventsCount") val upcomingEventsCount: Int?
)

data class EventDto(
    val id: Int,
    val title: String,
    val summary: String?,
    val description: String?,
    @SerializedName("startsAt") val startsAt: String,
    val category: CategoryDto?,
    @SerializedName("imageUrl") val imageUrl: String?,
    val venue: VenueDto?,
    val capacity: Int?,
    @SerializedName("availableSpots") val availableSpots: Int?,
    @SerializedName("isAttending") val isAttending: Boolean?
)

data class ApiErrorDto(
    val message: String? = null,
    val errors: Map<String, List<String>>? = null,
    val fields: Map<String, String>? = null
)