package com.kms.pincock.feature.viral

import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.MemoryRepository
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.data.seed.SeedSessions
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.Stage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

internal class FakeSessionRepo(private val sessions: List<Session> = SeedSessions.ALL) :
    SessionRepository {
    override fun observeSession(id: String): Flow<Session?> =
        flowOf(sessions.firstOrNull { it.id == id })
    override fun observeSessionsForGroup(groupId: String) =
        flowOf(sessions.filter { it.groupId == groupId })
    override fun observeStagesForSession(sessionId: String): Flow<List<Stage>> =
        flowOf(emptyList())
    override suspend fun createSession(groupId: String, title: String, emoji: String): Session =
        throw UnsupportedOperationException()
    override suspend fun confirmStage(stageId: String, winningPlaceId: String) = Unit
    override suspend fun setSessionDate(sessionId: String, date: LocalDate, time: LocalTime?) = Unit
}

internal class FakeGroupRepo(private val groups: List<Group> = SeedGroups.ALL) : GroupRepository {
    override fun observeGroups() = flowOf(groups)
    override fun observeGroup(id: String) = flowOf(groups.firstOrNull { it.id == id })
    override suspend fun createGroup(name: String, emoji: String): Group =
        throw UnsupportedOperationException()
}

internal class FakeMemoryRepo(private val memories: List<Memory> = SeedMemories.ALL) :
    MemoryRepository {
    override fun observeMemories(groupId: String?): Flow<List<Memory>> =
        flowOf(if (groupId == null) memories else memories.filter { it.groupId == groupId })
    override fun observeMemory(id: String) = flowOf(memories.firstOrNull { it.id == id })
    override fun observeMemoriesGroupedByGroup() = flowOf(memories.groupBy { it.groupId })
}
