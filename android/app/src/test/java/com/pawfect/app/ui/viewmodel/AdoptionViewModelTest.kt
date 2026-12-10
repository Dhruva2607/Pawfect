package com.pawfect.app.ui.viewmodel

import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.repository.AdoptionRepository
import com.pawfect.app.data.repository.PetRepository
import com.pawfect.app.testAdoptionStatus
import com.pawfect.app.testPet
import com.pawfect.app.testSession
import com.pawfect.app.ui.components.AdoptionStep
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdoptionViewModelTest {

    private val adoptionRepository = mockk<AdoptionRepository>(relaxed = true)
    private val petRepository = mockk<PetRepository>(relaxed = true)
    private val sessionManager = mockk<SessionManager>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadPet_marksSubmittedWhenApplicationExists() {
        every { sessionManager.currentSession() } returns testSession()
        coEvery { petRepository.getPet("p1") } returns testPet("p1")
        coEvery { adoptionRepository.getUserPetApplication("u1", "p1") } returns testAdoptionStatus("app1", "review")

        val vm = AdoptionViewModel(adoptionRepository, petRepository, sessionManager)
        vm.loadPet("p1")

        assertTrue(vm.uiState.value.isSubmitted)
        assertEquals(AdoptionStep.REVIEW, vm.uiState.value.currentStep)
    }

    @Test
    fun submitApplication_requiresNameAndEmail() {
        every { sessionManager.currentSession() } returns testSession()

        val vm = AdoptionViewModel(adoptionRepository, petRepository, sessionManager)
        vm.submitApplication("p1", "", "ada@example.com", "", "", "", "")

        assertTrue(vm.uiState.value.isLoading == false)
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun submitApplication_marksSubmittedOnSuccess() {
        every { sessionManager.currentSession() } returns testSession()
        coEvery { adoptionRepository.applyAdoption(any()) } returns testAdoptionStatus("app1", "apply")

        val vm = AdoptionViewModel(adoptionRepository, petRepository, sessionManager)
        vm.submitApplication("p1", "Ada", "ada@example.com", "123", "", "", "")

        assertTrue(vm.uiState.value.isSubmitted)
        assertNotNull(vm.uiState.value.applicationResult)
    }
}
