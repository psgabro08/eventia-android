package com.eventia.app.ui.events

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventia.app.data.repository.EventsRepository
import com.eventia.app.data.repository.Resource
import com.eventia.app.domain.model.Category
import com.eventia.app.domain.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventsCatalogUiState(
    val isLoading: Boolean = true,
    val events: List<Event> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",
    val isFromCache: Boolean = false,
    val errorMessage: String? = null
)

data class EventDetailUiState(
    val isLoading: Boolean = true,
    val event: Event? = null,
    val isFromCache: Boolean = false,
    val errorMessage: String? = null,
    val isActionLoading: Boolean = false,
    val actionFeedback: String? = null
)

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val eventsRepository: EventsRepository
) : ViewModel() {

    var catalogState by mutableStateOf(EventsCatalogUiState())
        private set

    var detailState by mutableStateOf(EventDetailUiState())
        private set

    val favoriteIds = eventsRepository.observeFavoriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private var searchJob: Job? = null

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            catalogState = catalogState.copy(isLoading = true, errorMessage = null)
            val catResult = eventsRepository.getCategories()
            if (catResult is Resource.Success) {
                catalogState = catalogState.copy(categories = catResult.data)
            }
            fetchEvents()
        }
    }

    fun onSearchQueryChange(query: String) {
        catalogState = catalogState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            fetchEvents()
        }
    }

    fun onCategorySelect(categoryId: Int?) {
        val newId = if (catalogState.selectedCategoryId == categoryId) null else categoryId
        catalogState = catalogState.copy(selectedCategoryId = newId)
        viewModelScope.launch {
            fetchEvents()
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            fetchEvents()
        }
    }

    private suspend fun fetchEvents() {
        catalogState = catalogState.copy(isLoading = true, errorMessage = null)
        when (val result = eventsRepository.getEvents(
            query = catalogState.searchQuery,
            categoryId = catalogState.selectedCategoryId
        )) {
            is Resource.Success -> {
                catalogState = catalogState.copy(
                    isLoading = false,
                    events = result.data,
                    isFromCache = result.isFromCache,
                    errorMessage = null
                )
            }
            is Resource.Error -> {
                catalogState = catalogState.copy(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    fun toggleFavorite(eventId: Int) {
        viewModelScope.launch {
            eventsRepository.toggleFavorite(eventId)
        }
    }

    fun loadEventDetail(eventId: Int) {
        viewModelScope.launch {
            detailState = EventDetailUiState(isLoading = true)
            when (val result = eventsRepository.getEventDetail(eventId)) {
                is Resource.Success -> {
                    detailState = EventDetailUiState(
                        isLoading = false,
                        event = result.data,
                        isFromCache = result.isFromCache
                    )
                }
                is Resource.Error -> {
                    detailState = EventDetailUiState(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun toggleAttendance(event: Event) {
        viewModelScope.launch {
            detailState = detailState.copy(isActionLoading = true, actionFeedback = null)
            val result = if (event.isAttending) {
                eventsRepository.cancelAttendance(event.id)
            } else {
                eventsRepository.attendEvent(event.id)
            }
            when (result) {
                is Resource.Success -> {
                    val msg = if (result.data.isAttending) "¡Cupo confirmado!" else "Inscripción cancelada"
                    detailState = detailState.copy(
                        isActionLoading = false,
                        event = result.data,
                        actionFeedback = msg
                    )
                    fetchEvents() // Mantiene sincronizada la lista principal
                }
                is Resource.Error -> {
                    detailState = detailState.copy(
                        isActionLoading = false,
                        actionFeedback = result.message
                    )
                }
            }
        }
    }

    fun clearActionFeedback() {
        detailState = detailState.copy(actionFeedback = null)
    }
}
