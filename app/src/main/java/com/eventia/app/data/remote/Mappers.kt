package com.eventia.app.data.remote

import com.eventia.app.domain.model.Category
import com.eventia.app.domain.model.Event
import com.eventia.app.domain.model.User
import com.eventia.app.domain.model.Venue
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun UserDto.toDomain() = User(id = id, name = name, email = email)

fun CategoryDto.toDomain() = Category(id = id, name = name)

fun VenueDto.toDomain() = Venue(
    id = id,
    name = name,
    address = address ?: "Dirección no especificada",
    description = description,
    openingHours = openingHours,
    imageUrl = imageUrl,
    lat = lat,
    lng = lng,
    upcomingEventsCount = upcomingEventsCount ?: 0
)

fun EventDto.toDomain(): Event {
    val parsedDate = runCatching {
        ZonedDateTime.parse(startsAt).withZoneSameInstant(ZoneId.systemDefault())
    }.getOrNull()

    val formatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale("es", "ES"))
    val formatted = parsedDate?.format(formatter)?.replaceFirstChar { it.uppercase() } ?: startsAt
    val isPast = parsedDate?.isBefore(ZonedDateTime.now()) ?: false

    return Event(
        id = id,
        title = title,
        summary = summary ?: "",
        description = description,
        startsAtRaw = startsAt,
        formattedDate = formatted,
        isPast = isPast,
        category = category?.toDomain(),
        imageUrl = imageUrl,
        venue = venue?.toDomain(),
        capacity = capacity ?: 0,
        availableSpots = availableSpots ?: 0,
        isAttending = isAttending ?: false
    )
}