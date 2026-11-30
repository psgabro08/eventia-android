package com.eventia.app.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String
)

data class Category(
    val id: Int,
    val name: String
)

data class Venue(
    val id: Int,
    val name: String,
    val address: String,
    val description: String?,
    val openingHours: String?,
    val imageUrl: String?,
    val lat: Double?,
    val lng: Double?,
    val upcomingEventsCount: Int = 0
) {
    val hasValidCoordinates: Boolean
        get() = lat != null && lng != null && lat in -90.0..90.0 && lng in -180.0..180.0
}

data class Event(
    val id: Int,
    val title: String,
    val summary: String,
    val description: String?,
    val startsAtRaw: String,
    val formattedDate: String,
    val isPast: Boolean,
    val category: Category?,
    val imageUrl: String?,
    val venue: Venue?,
    val capacity: Int,
    val availableSpots: Int,
    val isAttending: Boolean = false
)