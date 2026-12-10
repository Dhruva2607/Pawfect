package com.pawfect.app

import com.pawfect.app.data.local.UserSession
import com.pawfect.app.data.model.AdoptionStatusResponseDto
import com.pawfect.app.data.model.NotificationDto
import com.pawfect.app.data.model.PetDto

fun testPet(id: String = "p1", name: String = "Rex", species: String = "dog") = PetDto(
    id = id,
    name = name,
    species = species,
    breed = "Labrador",
    ageMonths = 24,
    gender = "Male",
    size = "large",
    energyLevel = 4,
    goodWithKids = true,
    goodWithOtherPets = true,
    housingRequirement = "house",
    bioText = "Friendly companion."
)

fun testSession(userId: String = "u1", district: String? = null) = UserSession(
    userId = userId,
    name = "Ada",
    email = "ada@example.com",
    token = "token_u1",
    housingType = "apartment",
    hasChildren = false,
    hasOtherPets = true,
    energyBudget = 3,
    district = district
)

fun testNotification(id: String = "n1", applicationId: String? = "app1", read: Boolean = false) = NotificationDto(
    id = id,
    recipientRole = "adopter",
    recipientId = "u1",
    type = "approval",
    title = "Approved",
    message = "Your application was approved.",
    applicationId = applicationId,
    read = read,
    createdAt = "2026-01-01T00:00:00Z"
)

fun testAdoptionStatus(applicationId: String = "app1", stageStatus: String = "apply") = AdoptionStatusResponseDto(
    applicationId = applicationId,
    userId = "u1",
    petId = "p1",
    stageStatus = stageStatus,
    applicantName = "Ada",
    submittedAt = "2026-01-01T00:00:00Z",
    updatedAt = "2026-01-01T00:00:00Z"
)
