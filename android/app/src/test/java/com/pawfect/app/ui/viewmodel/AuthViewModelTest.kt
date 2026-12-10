package com.pawfect.app.ui.viewmodel

import com.pawfect.app.data.model.AuthResponseDto
import com.pawfect.app.data.repository.AuthRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val repository = mockk<AuthRepository>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_rejectsInvalidEmail() {
        val vm = AuthViewModel(repository)
        vm.login("not-an-email", "password")
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun login_rejectsShortPassword() {
        val vm = AuthViewModel(repository)
        vm.login("ada@example.com", "123")
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun login_setsSessionOnSuccess() {
        coEvery { repository.login(any()) } returns AuthResponseDto(
            userId = "u1", name = "Ada", email = "ada@example.com", token = "token_u1"
        )
        every { repository.currentSession() } returns testSession()

        val vm = AuthViewModel(repository)
        vm.login("ada@example.com", "password")

        assertFalse(vm.uiState.value.isLoading)
        assertNotNull(vm.uiState.value.session)
    }
}
