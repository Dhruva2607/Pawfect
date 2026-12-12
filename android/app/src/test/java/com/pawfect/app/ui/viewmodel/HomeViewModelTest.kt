package com.pawfect.app.ui.viewmodel

import com.pawfect.app.data.local.NotificationHelper
import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.repository.AdoptionRepository
import com.pawfect.app.data.repository.PetRepository
import com.pawfect.app.testNotification
import com.pawfect.app.testPet
import com.pawfect.app.testSession
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val petRepository = mockk<PetRepository>(relaxed = true)
    private val adoptionRepository = mockk<AdoptionRepository>(relaxed = true)
    private val sessionManager = mockk<SessionManager>(relaxed = true)
    private val notificationHelper = mockk<NotificationHelper>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadPets_populatesPetsAndUnreadCount() {
        every { sessionManager.currentSession() } returns testSession(district = "Indiranagar")
        coEvery { petRepository.listPets(district = "Indiranagar") } returns listOf(testPet())
        coEvery { adoptionRepository.getNotifications() } returns listOf(testNotification())

        val vm = HomeViewModel(petRepository, adoptionRepository, sessionManager, notificationHelper)

        assertFalse(vm.uiState.value.isLoading)
        assertEquals(1, vm.uiState.value.pets.size)
        assertEquals(1, vm.uiState.value.unreadCount)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun loadPets_setsErrorOnFailure() {
        every { sessionManager.currentSession() } returns null
        coEvery { petRepository.listPets(district = null) } throws RuntimeException("network down")

        val vm = HomeViewModel(petRepository, adoptionRepository, sessionManager, notificationHelper)

        assertFalse(vm.uiState.value.isLoading)
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun refreshNotifications_keepsOnlyApprovedNotifications() {
        every { sessionManager.currentSession() } returns testSession()
        coEvery { petRepository.listPets(district = null) } returns listOf(testPet())
        val reviewNotif = testNotification(id = "n_rev").copy(title = "Application in review for Rex")
        val approvedNotif = testNotification(id = "n_app").copy(title = "Adoption Approved for Rex!")
        coEvery { adoptionRepository.getNotifications() } returns listOf(reviewNotif, approvedNotif)

        val vm = HomeViewModel(petRepository, adoptionRepository, sessionManager, notificationHelper)
        vm.refreshNotifications()

        assertEquals(1, vm.uiState.value.notifications.size)
        assertEquals("n_app", vm.uiState.value.notifications.first().id)
        assertEquals(1, vm.uiState.value.unreadCount)
    }
}
