package com.pawfect.app.data.repository

import androidx.core.util.PatternsCompat
import com.pawfect.app.data.model.*
import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.remote.PawFectApiService
import com.pawfect.app.data.remote.PawFectSseClient
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

fun isValidEmailAddress(email: String): Boolean =
    PatternsCompat.EMAIL_ADDRESS.matcher(email.trim().lowercase()).matches()

fun extractApiErrorMessage(error: Throwable, fallback: String): String {
    if (error is HttpException) {
        val raw = runCatching { error.response()?.errorBody()?.string() }.getOrNull()
        if (!raw.isNullOrBlank()) {
            val jsonDetail = runCatching { JSONObject(raw).optString("detail") }.getOrNull()
            if (!jsonDetail.isNullOrBlank()) return jsonDetail
            val regexDetail = Regex(""""detail"\s*:\s*"((?:[^"\\]|\\.)*)"""")
                .find(raw)
                ?.groupValues
                ?.getOrNull(1)
                ?.replace("\\\"", "\"")
            if (!regexDetail.isNullOrBlank()) return regexDetail
        }
    }
    return error.localizedMessage?.takeIf { !it.startsWith("HTTP ") } ?: fallback
}

val DEFAULT_SERVICE_DISTRICTS: List<String> = listOf(
    "Indiranagar",
    "Koramangala",
    "Jayanagar",
    "HSR Layout",
    "Malleshwaram",
    "Whitefield",
    "Electronic City",
    "Kanakapura",
    "Hebbal",
    "Yelahanka",
    "Hosur",
    "Ramanagara",
    "Tumakuru",
    "Mysuru"
)

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: PawFectApiService,
    private val sessionManager: SessionManager
) {
    fun currentSession() = sessionManager.currentSession()

    suspend fun getDistricts(): List<String> = runCatching {
        apiService.getDistricts().districts.ifEmpty { DEFAULT_SERVICE_DISTRICTS }
    }.getOrDefault(DEFAULT_SERVICE_DISTRICTS)

    suspend fun login(request: AuthRequestDto): AuthResponseDto =
        apiService.login(request).also(sessionManager::saveSession)

    suspend fun signup(request: AuthRequestDto): AuthResponseDto =
        apiService.signup(request).also(sessionManager::saveSession)

    suspend fun updateProfileAnswer(userId: String, request: UserProfileUpdateDto): UserProfileDto {
        val updated = apiService.updateUserProfile(userId, request)
        val current = sessionManager.currentSession()
        if (current != null) {
            sessionManager.updateSession(
                name = updated.name,
                email = updated.email,
                housingType = updated.housingType ?: current.housingType,
                hasChildren = updated.hasChildren ?: current.hasChildren,
                hasOtherPets = updated.hasOtherPets ?: current.hasOtherPets,
                energyBudget = updated.energyBudget ?: current.energyBudget,
                district = updated.district ?: current.district
            )
        }
        return updated
    }

    suspend fun generateAndSaveProfile(userId: String): GeneratedProfileResponseDto =
        apiService.generateUserProfile(userId)

    fun logout() = sessionManager.logout()
}

/**
 * Pet Repository: fetches static pet details and user favorites.
 * [FROM MARKDOWN: Step 3.1, Step 3.2, and Step 4.1]
 */
@Singleton
class PetRepository @Inject constructor(
    private val apiService: PawFectApiService
) {
    suspend fun listPets(
        species: String? = null,
        size: String? = null,
        goodWithKids: Boolean? = null,
        district: String? = null
    ): List<PetDto> {
        return apiService.listPets(species, size, goodWithKids, district = district)
    }

    suspend fun getPet(id: String, district: String? = null): PetDto {
        return apiService.getPet(id, district = district)
    }

    suspend fun getSavedPets(userId: String): List<PetDto> {
        return apiService.getSavedPets(userId)
    }

    suspend fun toggleFavorite(userId: String, petId: String): FavoriteToggleResponseDto {
        return apiService.toggleFavorite(userId, petId)
    }

    suspend fun directEval(request: DirectEvalRequestDto): DirectEvalResponseDto {
        return apiService.directEval(request)
    }

    suspend fun getUserProfile(userId: String): UserProfileDto {
        return apiService.getUserProfile(userId)
    }

    suspend fun getDistricts(): List<String> = runCatching {
        apiService.getDistricts().districts.ifEmpty { DEFAULT_SERVICE_DISTRICTS }
    }.getOrDefault(DEFAULT_SERVICE_DISTRICTS)

    suspend fun updateUserProfile(
        userId: String,
        request: UserProfileUpdateDto
    ): UserProfileDto = apiService.updateUserProfile(userId, request)
}

/**
 * Chat Repository: handles conversational counselor SSE streaming & JSON messaging.
 * [FROM MARKDOWN: Step 3.1 & Section 4]
 */
@Singleton
class ChatRepository @Inject constructor(
    private val apiService: PawFectApiService,
    private val sseClient: PawFectSseClient,
    @Named("BaseUrl") private val baseUrl: String
) {
    fun streamChat(sessionId: String, message: String, userId: String? = null): Flow<SseChatEvent> {
        return sseClient.streamChatMessage(baseUrl, sessionId, message, userId)
    }

    suspend fun sendChatMessage(sessionId: String, message: String, userId: String? = null): ChatResponseDto {
        return apiService.sendChatMessage(ChatRequestDto(sessionId, message, userId, stream = false))
    }

}

/**
 * Adoption Repository: handles application submission and status.
 * [FROM MARKDOWN: Step 3.2]
 */
@Singleton
class AdoptionRepository @Inject constructor(
    private val apiService: PawFectApiService
) {
    suspend fun applyAdoption(request: AdoptionApplyRequestDto): AdoptionStatusResponseDto {
        return apiService.applyAdoption(request)
    }

    suspend fun getAdoptionStatus(applicationId: String): AdoptionStatusResponseDto {
        return apiService.getAdoptionStatus(applicationId)
    }

    /** All applications submitted by the signed-in adopter, newest first. */
    suspend fun getMyApplications(skip: Int = 0, limit: Int = 50): List<AdoptionStatusResponseDto> {
        return apiService.getMyApplications(skip = skip, limit = limit)
    }

    suspend fun getUserPetApplication(userId: String, petId: String): AdoptionStatusResponseDto? {
        return try {
            apiService.getUserPetApplication(userId, petId)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getNotifications(unreadOnly: Boolean = false): List<NotificationDto> =
        apiService.getNotifications(unreadOnly = unreadOnly)

    suspend fun getUnreadNotificationCount(): Int =
        apiService.getUnreadNotificationCount().unreadCount

    suspend fun markNotificationRead(notifId: String): NotificationDto =
        apiService.markNotificationRead(notifId)

    suspend fun markAllNotificationsRead() {
        apiService.markAllNotificationsRead()
    }
}
