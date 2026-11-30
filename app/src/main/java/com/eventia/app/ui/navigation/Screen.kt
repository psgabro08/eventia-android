package com.eventia.app.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Main : Screen("main")

    // Pestañas de la barra inferior
    data object Events : Screen("tab_events")
    data object Venues : Screen("tab_venues")
    data object Saved : Screen("tab_saved")
    data object Profile : Screen("tab_profile")

    // Pantallas de detalle
    data object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: Int) = "event_detail/$eventId"
    }
    data object VenueDetail : Screen("venue_detail/{venueId}") {
        fun createRoute(venueId: Int) = "venue_detail/$venueId"
    }
}