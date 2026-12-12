package com.pawfect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawfect.app.data.local.NotificationHelper
import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.model.AdoptionStatusResponseDto
import com.pawfect.app.data.model.NotificationDto
import com.pawfect.app.data.repository.AdoptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdoptionTrackerUiState(
    val isLoading: Boolean = true,
    val applications: List<AdoptionStatusResponseDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList(),
    val error: String? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && applications.isEmpty()
}

/**
 * Backs the adopter-side "My adoptions" screen.
 */
@HiltViewModel
class AdoptionTrackerViewModel @Inject constructor(
    private val adoptionRepository: AdoptionRepository,
    private val sessionManager: SessionManager,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdoptionTrackerUiState())
    val uiState: StateFlow<AdoptionTrackerUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val userId = sessionManager.currentSession()?.userId
            if (userId.isNullOrBlank()) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Please sign in to view your adoptions.")
                }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val applications = adoptionRepository.getMyApplications()
                val notifications = runCatching { adoptionRepository.getNotifications() }
                    .getOrDefault(emptyList())
                    .filter { it.title.contains("Approved", ignoreCase = true) }
                notificationHelper.notifyUnreadAdopterUpdates(notifications)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        applications = applications,
                        notifications = notifications,
                        error = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.localizedMessage
                            ?: "Could not load your adoptions. Please try again."
                    )
                }
            }
        }
    }

    fun markApplicationNotificationsRead(applicationId: String) {
        val unreadForApp = _uiState.value.notifications.filter {
            !it.read && it.applicationId == applicationId
        }
        if (unreadForApp.isEmpty()) return
        viewModelScope.launch {
            unreadForApp.forEach { notif ->
                runCatching { adoptionRepository.markNotificationRead(notif.id) }
            }
            _uiState.update { state ->
                val updated = state.notifications.map { n ->
                    if (n.applicationId == applicationId) n.copy(read = true) else n
                }
                state.copy(notifications = updated)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
