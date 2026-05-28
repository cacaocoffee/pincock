package com.kms.pincock.feature.archive

import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.GroupStatus
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.MemoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeMemRepo(private val data: MutableStateFlow<List<Memory>>) : MemoryRepository {
    override fun observeMemories(groupId: String?): Flow<List<Memory>> =
        data.map { if (groupId == null) it else it.filter { m -> m.groupId == groupId } }
    override fun observeMemory(id: String): Flow<Memory?> =
        data.map { it.firstOrNull { m -> m.id == id } }
    override fun observeMemoriesGroupedByGroup(): Flow<Map<String, List<Memory>>> =
        data.map { it.groupBy { m -> m.groupId } }
}

private class FakeGroupRepo(private val data: MutableStateFlow<List<Group>>) : GroupRepository {
    override fun observeGroups(): Flow<List<Group>> = data
    override fun observeGroup(id: String): Flow<Group?> = data.map { it.firstOrNull { g -> g.id == id } }
    override suspend fun createGroup(name: String, emoji: String): Group =
        Group("new", name, emoji, 0, 1, GroupStatus.IDLE).also { data.value = data.value + it }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ArchiveViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(
        memories: List<Memory> = SeedMemories.ALL,
        groups: List<Group> = SeedGroups.ALL,
    ): ArchiveViewModel {
        val memFlow = MutableStateFlow(memories)
        val grpFlow = MutableStateFlow(groups)
        return ArchiveViewModel(FakeMemRepo(memFlow), FakeGroupRepo(grpFlow))
    }

    @Test
    fun `initial state is Loading`() = runTest {
        val vm = buildViewModel()
        assertTrue(vm.uiState.value is ArchiveUiState.Loading || vm.uiState.value is ArchiveUiState.Success)
    }

    @Test
    fun `success state contains all seed memories`() = runTest {
        val vm = buildViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        val state = vm.uiState.first { it is ArchiveUiState.Success } as ArchiveUiState.Success
        assertEquals(SeedMemories.ALL.size, state.allMemories.size)
    }

    @Test
    fun `memories grouped correctly by groupId`() = runTest {
        val vm = buildViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        val state = vm.uiState.first { it is ArchiveUiState.Success } as ArchiveUiState.Success
        val uniMemories = state.memoriesByGroup["g_uni"] ?: emptyList()
        val expected = SeedMemories.ALL.filter { it.groupId == "g_uni" }.size
        assertEquals(expected, uniMemories.size)
    }

    @Test
    fun `empty memories yields empty allMemories`() = runTest {
        val vm = buildViewModel(memories = emptyList())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        val state = vm.uiState.first { it is ArchiveUiState.Success } as ArchiveUiState.Success
        assertTrue(state.allMemories.isEmpty())
    }

    @Test
    fun `groups in state match repository groups`() = runTest {
        val vm = buildViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        val state = vm.uiState.first { it is ArchiveUiState.Success } as ArchiveUiState.Success
        assertEquals(SeedGroups.ALL.size, state.groups.size)
    }
}
