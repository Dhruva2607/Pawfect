package com.pawfect.app.data.model

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiDtoSerializationTest {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun petResponseDecodesBackendFields() {
        val pet = json.decodeFromString<PetDto>(
            """
            {
              "_id": "pet_123",
              "name": "Milo",
              "species": "dog",
              "breed": "Mixed",
              "age_months": 24,
              "gender": "Male",
              "size": "medium",
              "energy_level": 3,
              "good_with_kids": true,
              "good_with_other_pets": false,
              "housing_requirement": "apartment",
              "bio_text": "Friendly and calm.",
              "photo_url": "https://example.com/milo.jpg"
            }
            """.trimIndent()
        )

        assertEquals("pet_123", pet.id)
        assertEquals(24, pet.ageMonths)
        assertEquals("https://example.com/milo.jpg", pet.photoUrl)
    }

    @Test
    fun authRequestEncodesBackendFieldNames() {
        val request = AuthRequestDto(
            email = "adopter@example.com",
            password = "secure-password",
            name = "Alex",
            housingType = "house_with_yard",
            hasChildren = true,
            hasOtherPets = false,
            energyBudget = 4
        )

        val encoded = json.encodeToJsonElement(AuthRequestDto.serializer(), request).jsonObject

        assertEquals("house_with_yard", encoded.getValue("housing_type").jsonPrimitive.content)
        assertEquals("true", encoded.getValue("has_children").jsonPrimitive.content)
        assertEquals("false", encoded.getValue("has_other_pets").jsonPrimitive.content)
        assertEquals("4", encoded.getValue("energy_budget").jsonPrimitive.content)
    }

    @Test
    fun authResponseDecodesBackendUserAndPreferenceFields() {
        val response = json.decodeFromString<AuthResponseDto>(
            """
            {
              "user_id": "user_alex",
              "name": "Alex",
              "email": "adopter@example.com",
              "token": "token_user_alex",
              "housing_type": "apartment",
              "has_children": false,
              "has_other_pets": true,
              "energy_budget": 2,
              "saved_pets": []
            }
            """.trimIndent()
        )

        assertEquals("user_alex", response.userId)
        assertEquals(true, response.hasOtherPets)
        assertEquals(2, response.energyBudget)
    }

    @Test
    fun petAndAuthDistrictFieldsDecodeAndEncodeCorrectly() {
        val pet = json.decodeFromString<PetDto>(
            """
            {
              "_id": "pet_loc_1",
              "name": "Kaju",
              "species": "dog",
              "breed": "Beagle",
              "age_months": 18,
              "gender": "Female",
              "size": "small",
              "energy_level": 3,
              "good_with_kids": true,
              "good_with_other_pets": true,
              "housing_requirement": "apartment",
              "bio_text": "Gentle dog.",
              "shelter_district": "Indiranagar",
              "distance_km": 4.2
            }
            """.trimIndent()
        )
        assertEquals("Indiranagar", pet.shelterDistrict)
        assertEquals(4.2, pet.distanceKm ?: 0.0, 0.001)

        val signupReq = ShelterSignupRequestDto(
            name = "Nearby Shelter",
            email = "nearby@shelter.org",
            password = "Password123!",
            contactPhone = "+91-9876543210",
            address = "10 Main Rd",
            district = "Whitefield",
            city = "Bengaluru",
            state = "Karnataka"
        )
        val encoded = json.encodeToJsonElement(ShelterSignupRequestDto.serializer(), signupReq).jsonObject
        assertEquals("Whitefield", encoded.getValue("district").jsonPrimitive.content)

        val districts = json.decodeFromString<DistrictsResponseDto>(
            """{"districts":["Indiranagar","Whitefield"]}"""
        )
        assertEquals(listOf("Indiranagar", "Whitefield"), districts.districts)

        val approval = json.decodeFromString<AdoptionStatusResponseDto>(
            """
            {
              "application_id": "app_9",
              "user_id": "u_9",
              "pet_id": "p_9",
              "pet_name": "Milo",
              "shelter_id": "s_1",
              "shelter_name": "Indiranagar Paws",
              "shelter_address": "44, 12th Main Road",
              "shelter_district": "Indiranagar",
              "shelter_phone": "+91-80-5550-0101",
              "shelter_operating_hours": "09:00 AM - 06:00 PM",
              "shelter_latitude": 12.9716,
              "shelter_longitude": 77.6412,
              "thank_you_message": "Thank you for adopting Milo!",
              "stage_status": "adopt",
              "applicant_name": "Aarav",
              "submitted_at": "2026-11-28T09:00:00Z",
              "updated_at": "2026-11-29T10:00:00Z"
            }
            """.trimIndent()
        )
        assertEquals("44, 12th Main Road", approval.shelterAddress)
        assertEquals("09:00 AM - 06:00 PM", approval.shelterOperatingHours)
        assertEquals("+91-80-5550-0101", approval.shelterPhone)
        assertEquals("Thank you for adopting Milo!", approval.thankYouMessage)
    }
}
