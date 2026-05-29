package com.kms.pincock.feature.viral

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShareTextTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `kakao shareText includes group name and session title`() = runTest {
        val vm = KakaoShareViewModel(
            SavedStateHandle(mapOf("sessionId" to "s_hongdae")),
            FakeSessionRepo(),
            FakeGroupRepo(),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.uiState.first { it is KakaoShareUiState.Success }

        val text = vm.shareText()
        assertTrue(text.contains("대학 친구들"))
        assertTrue(text.contains("홍대 모임"))
    }

    @Test
    fun `ig shareText includes group name and meeting count`() = runTest {
        val vm = IGStoryViewModel(
            SavedStateHandle(mapOf("groupId" to "g_uni")),
            FakeGroupRepo(),
            FakeMemoryRepo(),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.uiState.first { it is IGStoryUiState.Success }

        val text = vm.shareText()
        assertTrue(text.contains("대학 친구들"))
        assertTrue(text.contains("3번")) // g_uni has 3 seeded memories
    }
}
