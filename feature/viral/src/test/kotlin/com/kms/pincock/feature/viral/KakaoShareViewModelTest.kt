package com.kms.pincock.feature.viral

import com.kms.pincock.core.data.seed.SeedSessions
import com.kms.pincock.core.model.SessionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KakaoShareViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(sessionId: String): KakaoShareViewModel {
        val handle = androidx.lifecycle.SavedStateHandle(mapOf("sessionId" to sessionId))
        return KakaoShareViewModel(
            savedStateHandle = handle,
            sessionRepository = FakeSessionRepo(),
            groupRepository = FakeGroupRepo(),
        )
    }

    @Test
    fun `known session emits Success with correct groupName`() = runBlocking {
        val vm = buildViewModel("s_hongdae")
        val state = vm.uiState.first { it !is KakaoShareUiState.Loading }
        assertTrue(state is KakaoShareUiState.Success)
        val success = state as KakaoShareUiState.Success
        assertEquals("s_hongdae", success.session.id)
        assertEquals("대학 친구들", success.groupName)
    }

    @Test
    fun `unknown session emits Error`() = runBlocking {
        val vm = buildViewModel("s_does_not_exist")
        val state = vm.uiState.first { it !is KakaoShareUiState.Loading }
        assertTrue(state is KakaoShareUiState.Error)
    }

    @Test
    fun `session attendee and totalMembers are preserved`() = runBlocking {
        val vm = buildViewModel("s_hongdae")
        val state = vm.uiState.first { it !is KakaoShareUiState.Loading } as KakaoShareUiState.Success
        assertEquals(5, state.session.attendeeCount)
        assertEquals(6, state.session.totalMembers)
    }

    @Test
    fun `session with CONFIRMED status maps to Success`() = runBlocking {
        val confirmed = SeedSessions.BUKHAN
        val handle = androidx.lifecycle.SavedStateHandle(mapOf("sessionId" to confirmed.id))
        val vm = KakaoShareViewModel(handle, FakeSessionRepo(), FakeGroupRepo())
        val state = vm.uiState.first { it !is KakaoShareUiState.Loading }
        assertTrue(state is KakaoShareUiState.Success)
        assertEquals(SessionStatus.CONFIRMED, (state as KakaoShareUiState.Success).session.status)
    }
}
