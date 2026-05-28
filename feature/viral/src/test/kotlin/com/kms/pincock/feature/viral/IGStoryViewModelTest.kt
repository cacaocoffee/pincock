package com.kms.pincock.feature.viral

import com.kms.pincock.core.data.seed.SeedMemories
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
class IGStoryViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(groupId: String): IGStoryViewModel {
        val handle = androidx.lifecycle.SavedStateHandle(mapOf("groupId" to groupId))
        return IGStoryViewModel(
            savedStateHandle = handle,
            groupRepository = FakeGroupRepo(),
            memoryRepository = FakeMemoryRepo(),
        )
    }

    @Test
    fun `known group emits Success`() = runBlocking {
        val vm = buildViewModel("g_uni")
        val state = vm.uiState.first { it !is IGStoryUiState.Loading }
        assertTrue(state is IGStoryUiState.Success)
    }

    @Test
    fun `unknown group emits Error`() = runBlocking {
        val vm = buildViewModel("g_nonexistent")
        val state = vm.uiState.first { it !is IGStoryUiState.Loading }
        assertTrue(state is IGStoryUiState.Error)
    }

    @Test
    fun `meetingCount equals number of memories for group`() = runBlocking {
        val vm = buildViewModel("g_uni")
        val state = vm.uiState.first { it !is IGStoryUiState.Loading } as IGStoryUiState.Success
        val expected = SeedMemories.ALL.count { it.groupId == "g_uni" }
        assertEquals(expected, state.stats.meetingCount)
    }

    @Test
    fun `photoCount is sum of all memory photoCount for group`() = runBlocking {
        val vm = buildViewModel("g_uni")
        val state = vm.uiState.first { it !is IGStoryUiState.Loading } as IGStoryUiState.Success
        val expected = SeedMemories.ALL.filter { it.groupId == "g_uni" }.sumOf { it.photoCount }
        assertEquals(expected, state.stats.photoCount)
    }

    @Test
    fun `group with no memories has meetingCount zero and avgRating zero`() = runBlocking {
        val handle = androidx.lifecycle.SavedStateHandle(mapOf("groupId" to "g_book"))
        val vm = IGStoryViewModel(
            savedStateHandle = handle,
            groupRepository = FakeGroupRepo(),
            memoryRepository = FakeMemoryRepo(emptyList()),
        )
        val state = vm.uiState.first { it !is IGStoryUiState.Loading } as IGStoryUiState.Success
        assertEquals(0, state.stats.meetingCount)
        assertEquals(0f, state.stats.avgRating)
    }

    @Test
    fun `group name is surfaced in Success state`() = runBlocking {
        val vm = buildViewModel("g_hike")
        val state = vm.uiState.first { it !is IGStoryUiState.Loading } as IGStoryUiState.Success
        assertEquals("주말 등산", state.group.name)
    }
}
