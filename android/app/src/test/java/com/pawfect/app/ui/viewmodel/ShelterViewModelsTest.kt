package com.pawfect.app.ui.viewmodel

import com.pawfect.app.data.repository.ShelterRepository
import com.pawfect.app.testPet
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShelterViewModelsTest {

    private val repo = mockk<ShelterRepository>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun dashboardRefresh_setsErrorWhenStatsFail() {
        coEvery { repo.getStats() } returns Result.failure(RuntimeException("boom"))
        coEvery { repo.getApplications() } returns Result.success(emptyList())
        coEvery { repo.getNotifications(unreadOnly = true) } returns Result.success(emptyList())

        val vm = ShelterDashboardViewModel(repo)

        assertFalse(vm.uiState.value.isLoading)
        assertEquals("boom", vm.uiState.value.error)
    }

    @Test
    fun petsLoadPets_populatesPets() {
        coEvery { repo.getMyPets(null) } returns Result.success(listOf(testPet()))

        val vm = ShelterPetsViewModel(repo)

        assertEquals(1, vm.uiState.value.pets.size)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun notificationsRefresh_setsErrorOnFailure() {
        coEvery { repo.getNotifications() } returns Result.failure(RuntimeException("down"))

        val vm = ShelterNotificationsViewModel(repo)

        assertEquals("down", vm.uiState.value.error)
    }
}
