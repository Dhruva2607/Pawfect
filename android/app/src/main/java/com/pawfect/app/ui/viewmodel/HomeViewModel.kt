package com.pawfect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawfect.app.data.local.NotificationHelper
import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.model.NotificationDto
import com.pawfect.app.data.model.PetDto
import com.pawfect.app.data.repository.AdoptionRepository
import com.pawfect.app.data.repository.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val pets: List<PetDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList(),
    val unreadCount: Int = 0,
    val isRefreshingNotifications: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val petRepository: PetRepository,
    private val adoptionRepository: AdoptionRepository,
    private val sessionManager: SessionManager,
    private val notificationHelper: NotificationHelper
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadPets()
    }

    fun loadPets() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val session = sessionManager.currentSession()
                val pets = petRepository.listPets(district = session?.district)
                val notifs = if (session != null) {
                    runCatching { adoptionRepository.getNotifications() }
                        .getOrDefault(emptyList())
                        .filter { it.title.contains("Approved", ignoreCase = true) }
                } else {
                    emptyList()
                }
                notificationHelper.notifyUnreadAdopterUpdates(notifs)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        pets = pets,
                        notifications = notifs,
                        unreadCount = notifs.count { !it.read },
                        error = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.localizedMessage ?: "Could not load pets. Check your connection and retry."
                    )
                }
            }
        }
    }

    fun refreshNotifications() {
        val session = sessionManager.currentSession() ?: return
        _uiState.update { it.copy(isRefreshingNotifications = true) }
        viewModelScope.launch {
            try {
                val notifs = runCatching { adoptionRepository.getNotifications() }
                    .getOrDefault(emptyList())
                    .filter { it.title.contains("Approved", ignoreCase = true) }
                notificationHelper.notifyUnreadAdopterUpdates(notifs)
                _uiState.update {
                    it.copy(
                        notifications = notifs,
                        unreadCount = notifs.count { n -> !n.read },
                        isRefreshingNotifications = false
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { it.copy(isRefreshingNotifications = false) }
            }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            runCatching { adoptionRepository.markNotificationRead(notifId) }.onSuccess {
                _uiState.update { state ->
                    val updated = state.notifications.map {
                        if (it.id == notifId) it.copy(read = true) else it
                    }
                    state.copy(notifications = updated, unreadCount = updated.count { !it.read })
                }
            }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            runCatching { adoptionRepository.markAllNotificationsRead() }.onSuccess {
                _uiState.update { state ->
                    val updated = state.notifications.map { it.copy(read = true) }
                    state.copy(notifications = updated, unreadCount = 0)
                }
            }
        }
    }
}
