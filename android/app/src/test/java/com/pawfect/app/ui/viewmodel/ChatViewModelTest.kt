package com.pawfect.app.ui.viewmodel

import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.model.SseChatEvent
import com.pawfect.app.data.repository.ChatRepository
import com.pawfect.app.testSession
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val chatRepository = mockk<ChatRepository>(relaxed = true)
    private val sessionManager = mockk<SessionManager>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { sessionManager.currentSession() } returns testSession()
        every { sessionManager.chatSessionId() } returns "sid"
        every { sessionManager.conversationJson() } returns null
        every { sessionManager.quickRepliesJson() } returns null
        every { sessionManager.matchResultsJson() } returns null
        every { sessionManager.isChatComplete() } returns false
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun sendMessage_resetsTypingWhenStreamEndsSilently() {
        every { chatRepository.streamChat("sid", "hello", "u1") } returns flowOf(
            SseChatEvent.Typing("thinking"),
            SseChatEvent.Token("Hi")
        )

        val vm = ChatViewModel(chatRepository, sessionManager)
        vm.sendMessage("hello")

        assertFalse(vm.uiState.value.isTyping)
        val last = vm.uiState.value.messages.last()
        assertEquals("Hi", last.text)
        assertFalse(last.isStreaming)
    }

    @Test
    fun sendMessage_clearsTypingOnErrorEvent() {
        every { chatRepository.streamChat("sid", "hello", "u1") } returns flowOf(
            SseChatEvent.Typing("thinking"),
            SseChatEvent.Error(RuntimeException("boom"))
        )

        val vm = ChatViewModel(chatRepository, sessionManager)
        vm.sendMessage("hello")

        assertFalse(vm.uiState.value.isTyping)
        assertFalse(vm.uiState.value.messages.last().isStreaming)
    }

    @Test
    fun sendMessage_marksCompleteOnDone() {
        every { chatRepository.streamChat("sid", "hello", "u1") } returns flowOf(
            SseChatEvent.Typing("thinking"),
            SseChatEvent.Token("Hi"),
            SseChatEvent.Done("Hi there!", true)
        )

        val vm = ChatViewModel(chatRepository, sessionManager)
        vm.sendMessage("hello")

        assertFalse(vm.uiState.value.isTyping)
        assertTrue(vm.uiState.value.isComplete)
    }

    @Test
    fun sendMessage_ignoresBlankText() {
        val vm = ChatViewModel(chatRepository, sessionManager)
        vm.sendMessage("   ")

        assertFalse(vm.uiState.value.isTyping)
        assertEquals(1, vm.uiState.value.messages.size)
    }
}
