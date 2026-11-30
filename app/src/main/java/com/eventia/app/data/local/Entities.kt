package com.eventia.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.eventia.app.domain.model.Category
import com.eventia.app.domain.model.Event
import com.eventia.app.domain.model.Venue

@Entity(tableName = "favorite_events")
data class FavoriteEventEntity(
    @PrimaryKey val eventId: Int,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_events")
data class CachedEventEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val summary: String,
    val description: String?,
    val startsAtRaw: String,
    val formattedDate: String,
    val isPast: Boolean,
    val categoryId: Int?,
    val categoryName: String?,
    val imageUrl: String?,
    val venueId: Int?,
    val venueName: String?,
    val venueAddress: String?,
    val venueLat: Double?,
    val venueLng: Double?,
    val capacity: Int,
    val availableSpots: Int,
    val isAttending: Boolean
)

fun Event.toCachedEntity() = CachedEventEntity(
    id = id,
    title = title,
    summary = summary,
    description = description,
    startsAtRaw = startsAtRaw,
    formattedDate = formattedDate,
    isPast = isPast,
    categoryId = category?.id,
    categoryName = category?.name,
    imageUrl = imageUrl,
    venueId = venue?.id,
    venueName = venue?.name,
    venueAddress = venue?.address,
    venueLat = venue?.lat,
    venueLng = venue?.lng,
    capacity = capacity,
    availableSpots = availableSpots,
    isAttending = isAttending
)

fun CachedEventEntity.toDomain() = Event(
    id = id,
    title = title,
    summary = summary,
    description = description,
    startsAtRaw = startsAtRaw,
    formattedDate = formattedDate,
    isPast = isPast,
    category = if (categoryId != null && categoryName != null) Category(categoryId, categoryName) else null,
    imageUrl = imageUrl,
    venue = if (venueId != null && venueName != null) {
        Venue(
            id = venueId,
            name = venueName,
            address = venueAddress ?: "",
            description = null,
            openingHours = null,
            imageUrl = null,
            lat = venueLat,
            lng = venueLng
        )
    } else null,
    capacity = capacity,
    availableSpots = availableSpots,
    isAttending = isAttending
)