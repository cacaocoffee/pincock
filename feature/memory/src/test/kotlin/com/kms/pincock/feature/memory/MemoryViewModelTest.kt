package com.kms.pincock.feature.memory

import androidx.lifecycle.SavedStateHandle
import com.kms.pincock.core.data.repository.MemoryRepository
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.model.Memory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeMemRepo(private val data: MutableStateFlow<List<Memory>>) : MemoryRepository {
    override fun observeMemories(groupId: String?): Flow<List<Memory>> =
        data.map { if (groupId == null) it else it.filter { m -> m.groupId == groupId } }
    override fun observeMemory(id: String): Flow<Memory?> =
        data.map { it.firstOrNull { m -> m.id == id } }
    override fun observeMemoriesGroupedByGroup(): Flow<Map<String, List<Memory>>> =
        data.map { it.groupBy { m -> m.groupId } }
}

class MemoryViewModelTest {

    private fun buildViewModel(
        memoryId: String,
        memories: List<Memory> = SeedMemories.ALL,
    ): MemoryViewModel {
        val repo = FakeMemRepo(MutableStateFlow(memories))
        val handle = SavedStateHandle(mapOf("memoryId" to memoryId))
        return MemoryViewModel(repo, handle)
    }

    @Test
    fun `known id resolves to Success`() = runTest {
        val target = SeedMemories.ALL.first()
        val vm = buildViewModel(target.id)
        val state = vm.uiState.first { it !is MemoryUiState.Loading }
        assertTrue(state is MemoryUiState.Success)
        assertEquals(target.id, (state as MemoryUiState.Success).memory.id)
    }

    @Test
    fun `unknown id yields NotFound`() = runTest {
        val vm = buildViewModel("no_such_id")
        val state = vm.uiState.first { it !is MemoryUiState.Loading }
        assertTrue(state is MemoryUiState.NotFound)
    }

    @Test
    fun `memory fields match seed data`() = runTest {
        val target = SeedMemories.ALL.first()
        val vm = buildViewModel(target.id)
        val state = vm.uiState.first { it is MemoryUiState.Success } as MemoryUiState.Success
        assertEquals(target.placeName, state.memory.placeName)
        assertEquals(target.groupName, state.memory.groupName)
        assertEquals(target.moodRating, state.memory.moodRating)
    }

    @Test
    fun `empty repository yields NotFound`() = runTest {
        val vm = buildViewModel("m_wine524", memories = emptyList())
        val state = vm.uiState.first { it !is MemoryUiState.Loading }
        assertTrue(state is MemoryUiState.NotFound)
    }
}
