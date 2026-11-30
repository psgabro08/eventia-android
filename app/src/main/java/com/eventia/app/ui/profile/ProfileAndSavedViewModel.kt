package com.eventia.app.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventia.app.data.repository.AuthRepository
import com.eventia.app.data.repository.EventsRepository
import com.eventia.app.data.repository.Resource
import com.eventia.app.domain.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedUiState(
    val isLoadingAttendances: Boolean = true,
    val myAttendances: List<Event> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class ProfileAndSavedViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val eventsRepository: EventsRepository
) : ViewModel() {

    val currentUser = authRepository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val favoriteIds = eventsRepository.observeFavoriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteEvents = combine(
        eventsRepository.observeCachedEvents(),
        eventsRepository.observeFavoriteIds()
    ) { cached, favIds ->
        cached.filter { favIds.contains(it.id) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var savedState by mutableStateOf(SavedUiState())
        private set

    init {
        loadMyAttendances()
    }

    fun loadMyAttendances() {
        viewModelScope.launch {
            savedState = savedState.copy(isLoadingAttendances = true, errorMessage = null)
            when (val result = eventsRepository.getMyAttendances()) {
                is Resource.Success -> {
                    savedState = SavedUiState(
                        isLoadingAttendances = false,
                        myAttendances = result.data
                    )
                }
                is Resource.Error -> {
                    savedState = SavedUiState(
                        isLoadingAttendances = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun toggleFavorite(eventId: Int) {
        viewModelScope.launch {
            eventsRepository.toggleFavorite(eventId)
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }
}