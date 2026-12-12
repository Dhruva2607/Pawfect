package com.pawfect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.model.AdoptionApplyRequestDto
import com.pawfect.app.data.model.AdoptionStatusResponseDto
import com.pawfect.app.data.model.PetDto
import com.pawfect.app.data.repository.AdoptionRepository
import com.pawfect.app.data.repository.PetRepository
import com.pawfect.app.data.repository.extractApiErrorMessage
import com.pawfect.app.data.repository.isValidEmailAddress
import com.pawfect.app.ui.components.AdoptionStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdoptionUiState(
    val isLoading: Boolean = false,
    val pet: PetDto? = null,
    val currentStep: AdoptionStep = AdoptionStep.REVIEW,
    val applicantName: String = "",
    val applicantEmail: String = "",
    val applicantPhone: String = "",
    val housingDetails: String = "",
    val householdMembers: String = "",
    val notes: String = "",
    val applicationResult: AdoptionStatusResponseDto? = null,
    val isRefreshingStatus: Boolean = false,
    val isSubmitted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdoptionViewModel @Inject constructor(
    private val adoptionRepository: AdoptionRepository,
    private val petRepository: PetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdoptionUiState())
    val uiState: StateFlow<AdoptionUiState> = _uiState.asStateFlow()

    fun loadPet(petId: String) {
        viewModelScope.launch {
            try {
                val pet = petRepository.getPet(petId)
                val session = sessionManager.currentSession()
                val existingApp = session?.let {
                    adoptionRepository.getUserPetApplication(it.userId, petId)
                }
                if (existingApp != null) {
                    _uiState.update {
                        it.copy(
                            pet = pet,
                            applicantName = session.name,
                            applicantEmail = session.email,
                            applicationResult = existingApp,
                            isSubmitted = true,
                            currentStep = mapStageToStep(existingApp.stageStatus),
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            pet = pet,
                            applicantName = session?.name.orEmpty(),
                            applicantEmail = session?.email.orEmpty(),
                            isSubmitted = false,
                            applicationResult = null,
                            error = null
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.localizedMessage ?: "Could not load this pet.")
                }
            }
        }
    }

    fun setStep(step: AdoptionStep) {
        _uiState.update { it.copy(currentStep = step) }
    }

    fun refreshApplicationStatus() {
        val applicationId = _uiState.value.applicationResult?.applicationId ?: return
        _uiState.update { it.copy(isRefreshingStatus = true, error = null) }
        viewModelScope.launch {
            try {
                val response = adoptionRepository.getAdoptionStatus(applicationId)
                _uiState.update {
                    it.copy(
                        applicationResult = response,
                        currentStep = mapStageToStep(response.stageStatus),
                        isRefreshingStatus = false,
                        error = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshingStatus = false,
                        error = error.localizedMessage ?: "Could not refresh application status."
                    )
                }
            }
        }
    }

    fun submitApplication(
        petId: String,
        applicantName: String,
        applicantEmail: String,
        applicantPhone: String,
        housingDetails: String,
        householdMembers: String,
        notes: String
    ) {
        if (_uiState.value.isSubmitted || _uiState.value.isLoading) {
            return
        }
        val session = sessionManager.currentSession()
        val normalizedEmail = applicantEmail.trim().lowercase()
        if (applicantName.isBlank() || normalizedEmail.isBlank()) {
            _uiState.update { it.copy(error = "Name and email are required to apply.") }
            return
        }
        if (!isValidEmailAddress(normalizedEmail)) {
            _uiState.update { it.copy(error = "Enter a valid email address.") }
            return
        }
        if (session == null) {
            _uiState.update { it.copy(error = "Sign in before submitting an adoption application.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val resp = adoptionRepository.applyAdoption(
                    AdoptionApplyRequestDto(
                        userId = session.userId,
                        petId = petId,
                        applicantName = applicantName.trim(),
                        applicantEmail = normalizedEmail,
                        applicantPhone = applicantPhone.trim().takeIf { it.isNotEmpty() },
                        housingDetails = housingDetails.trim(),
                        householdMembers = householdMembers.trim(),
                        notes = notes.trim()
                    )
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentStep = AdoptionStep.APPLY,
                        applicationResult = resp,
                        isSubmitted = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val isConflict = e.message?.contains("409") == true || e.message?.contains("already submitted", ignoreCase = true) == true
                if (isConflict) {
                    val existingApp = adoptionRepository.getUserPetApplication(session.userId, petId)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true,
                            currentStep = AdoptionStep.APPLY,
                            applicationResult = existingApp ?: it.applicationResult,
                            error = "You have already submitted an adoption application for this pet."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = extractApiErrorMessage(e, "Could not submit the application. Please try again.")
                        )
                    }
                }
            }
        }
    }

    private fun mapStageToStep(stageStatus: String?): AdoptionStep = when (stageStatus?.lowercase()) {
        "match" -> AdoptionStep.MATCH
        "review" -> AdoptionStep.REVIEW
        "adopt" -> AdoptionStep.APPLY
        else -> AdoptionStep.APPLY
    }
}
