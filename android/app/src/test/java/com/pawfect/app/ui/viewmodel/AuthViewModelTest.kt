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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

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

    @Test
    fun previousSignUpStep_doesNotStepBelowStepOne() {
        coEvery { repository.signup(any()) } returns AuthResponseDto(
            userId = "u1", name = "Ada", email = "ada@example.com", token = "token_u1"
        )
        every { repository.currentSession() } returns testSession()

        val vm = AuthViewModel(repository)
        vm.startSignUpAccount("Ada", "ada@example.com", "password123")
        assertEquals(1, vm.uiState.value.signUpStep)

        vm.previousSignUpStep()
        assertEquals(1, vm.uiState.value.signUpStep)

        vm.submitHousingAnswer("House with Yard")
        assertEquals(2, vm.uiState.value.signUpStep)

        vm.previousSignUpStep()
        assertEquals(1, vm.uiState.value.signUpStep)
    }

    @Test
    fun startSignUpAccount_surfacesDuplicateEmailError() {
        val errorBody = """{"detail":"An account with 'ada@example.com' already exists. Please log in with that email instead."}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { repository.signup(any()) } throws HttpException(Response.error<AuthResponseDto>(409, errorBody))

        val vm = AuthViewModel(repository)
        vm.startSignUpAccount("Ada", "ada@example.com", "password123")

        assertFalse(vm.uiState.value.isLoading)
        assertEquals(0, vm.uiState.value.signUpStep)
        assertTrue(vm.uiState.value.error?.contains("already exists", ignoreCase = true) == true)
    }
}
