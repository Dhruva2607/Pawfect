package com.pawfect.app.ui.viewmodel

import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.model.DirectEvalResponseDto
import com.pawfect.app.data.repository.PetRepository
import com.pawfect.app.testPet
import com.pawfect.app.testSession
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompatibilityViewModelTest {

    private val petRepository = mockk<PetRepository>(relaxed = true)
    private val sessionManager = mockk<SessionManager>(relaxed = true)

    private fun eval(petId: String = "p1") = DirectEvalResponseDto(
        petId = petId,
        petName = "Rex",
        compatibilityScore = 80,
        reasoningSummary = "Good fit"
    )

    @Test
    fun evaluatePet_performsLiveEvaluationAndPersists() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { sessionManager.matchResultsJson() } returns null
        every { sessionManager.currentSession() } returns testSession()
        every { sessionManager.chatSessionId() } returns "sid"
        coEvery { petRepository.getPet("p1") } returns testPet("p1")
        coEvery { petRepository.directEval(any()) } returns eval()

        val vm = CompatibilityViewModel(petRepository, sessionManager)
        vm.evaluatePet("p1")

        assertFalse(vm.uiState.value.isLoading)
        assertNotNull(vm.uiState.value.pet)
        assertEquals(80, vm.uiState.value.evaluation?.compatibilityScore)
        Dispatchers.resetMain()
    }

    @Test
    fun evaluatePet_ignoresSecondCallWhileFirstInFlight() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        every { sessionManager.matchResultsJson() } returns null
        every { sessionManager.currentSession() } returns testSession()
        every { sessionManager.chatSessionId() } returns "sid"
        coEvery { petRepository.getPet("p1") } returns testPet("p1")
        coEvery { petRepository.directEval(any()) } returns eval()

        val vm = CompatibilityViewModel(petRepository, sessionManager)
        vm.evaluatePet("p1")
        assertTrue(vm.uiState.value.isLoading)

        vm.evaluatePet("p1") // guarded: first call is still in flight
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { petRepository.directEval(any()) }
        assertFalse(vm.uiState.value.isLoading)
        Dispatchers.resetMain()
    }
}
