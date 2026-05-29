package com.kms.pincock.core.data.fake

import com.kms.pincock.core.data.repository.AuthRepository
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.MemoryRepository
import com.kms.pincock.core.data.repository.PlaceRepository
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.data.seed.SeedUsers
import com.kms.pincock.core.model.AuthProvider
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.GroupStatus
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.model.Place
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.SessionStatus
import com.kms.pincock.core.model.Stage
import com.kms.pincock.core.model.StageStatus
import com.kms.pincock.core.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

private fun makeId(prefix: String): String =
    "${prefix}_${Random.nextInt(10_000, 99_999)}"

@Singleton
class FakeGroupRepository @Inject constructor(
    private val data: FakePincockData,
) : GroupRepository {
    override fun observeGroups(): Flow<List<Group>> = data.groups

    override fun observeGroup(id: String): Flow<Group?> =
        data.groups.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun createGroup(name: String, emoji: String): Group {
        val new = Group(
            id = makeId("g"),
            name = name,
            emoji = emoji,
            seed = data.groups.value.size % 8,
            memberCount = 1,
            status = GroupStatus.IDLE,
        )
        data.groups.value = data.groups.value + new
        return new
    }
}

@Singleton
class FakeSessionRepository @Inject constructor(
    private val data: FakePincockData,
) : SessionRepository {
    override fun observeSession(id: String): Flow<Session?> =
        data.sessions.map { list -> list.firstOrNull { it.id == id } }

    override fun observeSessionsForGroup(groupId: String): Flow<List<Session>> =
        data.sessions.map { list -> list.filter { it.groupId == groupId } }

    override fun observeStagesForSession(sessionId: String): Flow<List<Stage>> =
        data.stages.map { list -> list.filter { it.sessionId == sessionId }.sortedBy { it.order } }

    override suspend fun createSession(groupId: String, title: String, emoji: String): Session {
        val new = Session(
            id = makeId("s"),
            groupId = groupId,
            title = title,
            emoji = emoji,
            date = LocalDate(2026, 6, 1),
            startTime = null,
            status = SessionStatus.PLANNING,
            attendeeCount = 0,
            totalMembers = data.groups.value.first { it.id == groupId }.memberCount,
            stageIds = emptyList(),
        )
        data.sessions.value = data.sessions.value + new
        return new
    }

    override suspend fun confirmStage(stageId: String, winningPlaceId: String) {
        data.stages.value = data.stages.value.map { st ->
            if (st.id == stageId) {
                st.copy(status = StageStatus.CONFIRMED, winningPlaceId = winningPlaceId)
            } else st
        }
    }

    override suspend fun setSessionDate(sessionId: String, date: LocalDate, time: LocalTime?) {
        data.sessions.value = data.sessions.value.map { s ->
            if (s.id == sessionId) s.copy(date = date, startTime = time) else s
        }
    }
}

@Singleton
class FakePlaceRepository @Inject constructor(
    private val data: FakePincockData,
) : PlaceRepository {
    override fun observePlacesForStage(stageId: String): Flow<List<Place>> =
        data.places.map { list -> list.filter { it.stageId == stageId } }

    override fun observePlace(id: String): Flow<Place?> =
        data.places.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun proposePlaceByUrl(stageId: String, url: String): Place {
        val currentUser = data.currentUser.value?.name ?: "(unknown)"
        val new = Place(
            id = makeId("p"),
            stageId = stageId,
            name = "새 장소",
            tag = "🆕 신규",
            emoji = "📍",
            seed = data.places.value.size % 5,
            proposedBy = currentUser,
            kakaoUrl = url,
        )
        data.places.value = data.places.value + new
        // Also append to the stage's placeIds.
        data.stages.value = data.stages.value.map { st ->
            if (st.id == stageId) st.copy(placeIds = st.placeIds + new.id) else st
        }
        return new
    }

    override suspend fun vote(placeId: String, upvote: Boolean) {
        data.places.value = data.places.value.map { p ->
            if (p.id != placeId) p
            else if (upvote) p.copy(upvotes = p.upvotes + 1)
            else p.copy(downvotes = p.downvotes + 1)
        }
    }
}

@Singleton
class FakeMemoryRepository @Inject constructor(
    private val data: FakePincockData,
) : MemoryRepository {
    override fun observeMemories(groupId: String?): Flow<List<Memory>> =
        data.memories.map { list ->
            if (groupId == null) list else list.filter { it.groupId == groupId }
        }

    override fun observeMemory(id: String): Flow<Memory?> =
        data.memories.map { list -> list.firstOrNull { it.id == id } }

    override fun observeMemoriesGroupedByGroup(): Flow<Map<String, List<Memory>>> =
        data.memories.map { list -> list.groupBy { it.groupId } }
}

@Singleton
class FakeAuthRepository @Inject constructor(
    private val data: FakePincockData,
) : AuthRepository {
    override val currentUser: Flow<User?> = data.currentUser

    override suspend fun signIn(provider: AuthProvider): Result<User> {
        // Mock: each provider resolves to a distinct seeded user (no real SDK).
        val user = when (provider) {
            AuthProvider.KAKAO -> SeedUsers.JIWOO
            AuthProvider.NAVER -> SeedUsers.MINJI
            AuthProvider.APPLE -> SeedUsers.HANEUL
        }
        data.currentUser.value = user
        return Result.success(user)
    }

    override suspend fun signOut() {
        data.currentUser.value = null
    }
}
