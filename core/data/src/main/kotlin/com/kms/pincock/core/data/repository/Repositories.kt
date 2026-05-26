package com.kms.pincock.core.data.repository

import com.kms.pincock.core.model.AuthProvider
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.model.Place
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.Stage
import com.kms.pincock.core.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

interface GroupRepository {
    fun observeGroups(): Flow<List<Group>>
    fun observeGroup(id: String): Flow<Group?>
    suspend fun createGroup(name: String, emoji: String): Group
}

interface SessionRepository {
    fun observeSession(id: String): Flow<Session?>
    fun observeSessionsForGroup(groupId: String): Flow<List<Session>>
    fun observeStagesForSession(sessionId: String): Flow<List<Stage>>
    suspend fun createSession(groupId: String, title: String, emoji: String): Session
    suspend fun confirmStage(stageId: String, winningPlaceId: String)
    suspend fun setSessionDate(sessionId: String, date: LocalDate, time: LocalTime?)
}

interface PlaceRepository {
    fun observePlacesForStage(stageId: String): Flow<List<Place>>
    fun observePlace(id: String): Flow<Place?>
    suspend fun proposePlaceByUrl(stageId: String, url: String): Place
    suspend fun vote(placeId: String, upvote: Boolean)
}

interface MemoryRepository {
    fun observeMemories(groupId: String? = null): Flow<List<Memory>>
    fun observeMemory(id: String): Flow<Memory?>
    fun observeMemoriesGroupedByGroup(): Flow<Map<String, List<Memory>>>
}

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun signIn(provider: AuthProvider): Result<User>
    suspend fun signOut()
}
