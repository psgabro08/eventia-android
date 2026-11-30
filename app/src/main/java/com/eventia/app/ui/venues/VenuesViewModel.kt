package com.eventia.app.ui.venues

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventia.app.data.repository.Resource
import com.eventia.app.data.repository.VenuesRepository
import com.eventia.app.domain.model.Event
import com.eventia.app.domain.model.Venue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VenuesListUiState(
    val isLoading: Boolean = true,
    val venues: List<Venue> = emptyList(),
    val errorMessage: String? = null
)

data class VenueDetailUiState(
    val isLoading: Boolean = true,
    val venue: Venue? = null,
    val venueEvents: List<Event> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class VenuesViewModel @Inject constructor(
    private val venuesRepository: VenuesRepository
) : ViewModel() {

    var listState by mutableStateOf(VenuesListUiState())
        private set

    var detailState by mutableStateOf(VenueDetailUiState())
        private set

    init {
        loadVenues()
    }

    fun loadVenues() {
        viewModelScope.launch {
            listState = listState.copy(isLoading = true, errorMessage = null)
            when (val result = venuesRepository.getVenues()) {
                is Resource.Success -> {
                    listState = VenuesListUiState(isLoading = false, venues = result.data)
                }
                is Resource.Error -> {
                    listState = VenuesListUiState(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun loadVenueDetail(venueId: Int) {
        viewModelScope.launch {
            detailState = VenueDetailUiState(isLoading = true)
            val venueResult = venuesRepository.getVenueDetail(venueId)
            val eventsResult = venuesRepository.getVenueEvents(venueId)

            when (venueResult) {
                is Resource.Success -> {
                    detailState = VenueDetailUiState(
                        isLoading = false,
                        venue = venueResult.data,
                        venueEvents = (eventsResult as? Resource.Success)?.data ?: emptyList()
                    )
                }
                is Resource.Error -> {
                    detailState = VenueDetailUiState(
                        isLoading = false,
                        errorMessage = venueResult.message
                    )
                }
            }
        }
    }
}
