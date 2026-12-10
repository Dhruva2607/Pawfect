package com.pawfect.app.data.repository

import com.pawfect.app.data.remote.PawFectApiService
import com.pawfect.app.testAdoptionStatus
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AdoptionRepositoryTest {

    private val api = mockk<PawFectApiService>(relaxed = true)

    @Test
    fun getUserPetApplication_returnsNullWhenBodyIsNull() = runBlocking {
        coEvery { api.getUserPetApplication("u1", "p1") } throws IllegalStateException("null body")

        val repo = AdoptionRepository(api)
        assertNull(repo.getUserPetApplication("u1", "p1"))
    }

    @Test
    fun getUserPetApplication_returnsDtoWhenPresent() = runBlocking {
        coEvery { api.getUserPetApplication("u1", "p1") } returns testAdoptionStatus("app1", "apply")

        val repo = AdoptionRepository(api)
        assertNotNull(repo.getUserPetApplication("u1", "p1"))
    }
}
