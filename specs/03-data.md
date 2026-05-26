# Spec 03 — :core:model + :core:data

> 이슈: #13 [1.4] :core:model + :core:data — Repository + Fake
> 작성일: 2026-05-26

## 목표

mock 데이터를 한 곳에 모아 Flow로 노출. Repository 인터페이스 5종 + Fake 구현 + Hilt DataModule. 모든 화면이 같은 시드 데이터를 보고 일관된 상태 변화를 관찰.

## 도메인 모델 (`:core:model`)

`kotlinx-serialization` `@Serializable`. 모든 ID는 `String` (UUID 또는 슬러그).

```kotlin
// User.kt
@Serializable
data class User(val id: String, val name: String, val avatarSeed: Int)

// Group.kt
@Serializable
data class Group(
    val id: String,
    val name: String,
    val emoji: String,
    val seed: Int,                       // illustration palette index
    val memberCount: Int,
    val status: GroupStatus,
    val unread: Int = 0,
    val nextSessionId: String? = null,   // forward ref to Session
)
enum class GroupStatus { ACTIVE, CONFIRMED, IDLE }

// Session.kt
@Serializable
data class Session(
    val id: String,
    val groupId: String,
    val title: String,
    val emoji: String,
    val date: LocalDate,                 // kotlinx-datetime
    val startTime: LocalTime?,           // null if not yet decided
    val status: SessionStatus,
    val attendeeCount: Int,
    val totalMembers: Int,
    val stageIds: List<String>,
)
enum class SessionStatus { PLANNING, VOTING, CONFIRMED, COMPLETED }

// Stage.kt — 1차 · 2차 · 3차
@Serializable
data class Stage(
    val id: String,
    val sessionId: String,
    val order: Int,                      // 1, 2, 3, …
    val category: String,                // 식사 / 술 / 카페
    val emoji: String,
    val time: LocalTime?,
    val status: StageStatus,
    val placeIds: List<String>,
)
enum class StageStatus { EMPTY, VOTING, CONFIRMED }

// Place.kt
@Serializable
data class Place(
    val id: String,
    val stageId: String,
    val name: String,
    val tag: String,
    val emoji: String,
    val seed: Int,
    val proposedBy: String,              // user.name
    val kakaoUrl: String? = null,
    val upvotes: Int = 0,
    val downvotes: Int = 0,
)

// Memory.kt — 아카이브
@Serializable
data class Memory(
    val id: String,
    val sessionId: String,
    val groupId: String,
    val groupName: String,
    val groupSeed: Int,
    val date: LocalDate,
    val time: LocalTime,
    val placeName: String,
    val placeEmoji: String,
    val placeSeed: Int,
    val attendeeCount: Int,
    val photoCount: Int,
    val note: String,
    val moodRating: Int,                 // 1~5 stars
)

// Vote.kt — 향후 확장용, MVP는 Place.upvotes/downvotes로 충분
```

`LocalDate` / `LocalTime` 은 `kotlinx-datetime` 의존 추가 필요. **단**: 지금은 java.time 사용 가능 (minSdk 24+에서 desugaring 자동). 일단 java.time 으로 가고 직렬화 어댑터는 필요시 추가.

→ 결정: **java.time 사용**, 직렬화 시 `kotlinx-serialization` 자체 어댑터 없으므로 `@Serializable(with = …)` 커스텀 — 또는 필드를 `String` ISO 포맷으로 저장. 가장 단순한 길은 **`String` ISO** + 도메인 read site에서 `LocalDate.parse(…)` 호출.

→ 더 단순한 길: kotlinx-datetime을 catalog에 추가. minSdk 24 호환.

**최종**: kotlinx-datetime 추가 (작고 안전).

## Repository 인터페이스 (`:core:data`)

```kotlin
interface GroupRepository {
    fun observeGroups(): Flow<List<Group>>
    fun observeGroup(id: String): Flow<Group?>
    suspend fun createGroup(name: String, emoji: String): Group
}

interface SessionRepository {
    fun observeSession(id: String): Flow<Session?>
    fun observeSessionsForGroup(groupId: String): Flow<List<Session>>
    suspend fun createSession(groupId: String, title: String, emoji: String): Session
    suspend fun confirmStage(stageId: String, winningPlaceId: String)
    suspend fun setSessionDate(sessionId: String, date: LocalDate, time: LocalTime?)
}

interface PlaceRepository {
    fun observePlacesForStage(stageId: String): Flow<List<Place>>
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
enum class AuthProvider { KAKAO, NAVER, APPLE }
```

## Fake 구현

`FakePincockData` — single source of truth. 내부에 `MutableStateFlow<List<Group>>` 등으로 보관 → 각 Repository fake가 `data.groups.asStateFlow().map { it.filter { … } }` 로 노출.

시드 데이터는 디자인 캔버스(`screens-home.jsx`, `screens-stages.jsx`, `screens-archive.jsx`)에서 그대로 가져옴:

- **Groups**: 대학 친구들 🍻 · 주말 등산 🥾 · 독서모임 📚 · 회사 점심 🥗 · 가족 🏡
- **Sessions**: 홍대 모임 (대학 친구들, 5/24 토 19:00), 북한산 (주말 등산, 5/26 일 06:30), 회사 점심 (내일 12:30)
- **Stages** (홍대 모임 안): 1차 식사 🍽 19:00 · 2차 술 🍷 21:00 · 3차 카페 ☕ 23:00 (empty)
- **Places** (1차): 망원 파스타, 연남 한식다이닝, 홍대 스시 / (2차): 연남 와인바, 홍대 이자카야
- **Memories**: 6개 (연남 와인바 / 망원 파스타 / 북한산 / 뚝섬 / 강남 이자카야 / 안산 자락길)

```kotlin
@Singleton
class FakePincockData @Inject constructor() {
    val currentUser = MutableStateFlow<User?>(SeedUsers.JIWOO)
    val groups = MutableStateFlow(SeedGroups.ALL)
    val sessions = MutableStateFlow(SeedSessions.ALL)
    val stages = MutableStateFlow(SeedStages.ALL)
    val places = MutableStateFlow(SeedPlaces.ALL)
    val memories = MutableStateFlow(SeedMemories.ALL)
}
```

## Hilt 모듈

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds @Singleton abstract fun bindGroupRepo(impl: FakeGroupRepository): GroupRepository
    @Binds @Singleton abstract fun bindSessionRepo(impl: FakeSessionRepository): SessionRepository
    @Binds @Singleton abstract fun bindPlaceRepo(impl: FakePlaceRepository): PlaceRepository
    @Binds @Singleton abstract fun bindMemoryRepo(impl: FakeMemoryRepository): MemoryRepository
    @Binds @Singleton abstract fun bindAuthRepo(impl: FakeAuthRepository): AuthRepository
}
```

## 단위 테스트

`core/data/src/test/kotlin/…/FakeGroupRepositoryTest.kt`:
- `observeGroups() emits 5 seeded groups`
- `createGroup() appends + observeGroups() re-emits 6`

Turbine 사용:
```kotlin
@Test fun observeGroups_emitsSeed() = runTest {
    repo.observeGroups().test {
        val groups = awaitItem()
        assertThat(groups).hasSize(5)
        cancelAndIgnoreRemainingEvents()
    }
}
```

## 추가 의존성 (libs.versions.toml)

- `kotlinx-datetime = "0.6.1"` → `org.jetbrains.kotlinx:kotlinx-datetime`
- `kotlinx-coroutines-android = "1.8.1"` (이미 있는지 확인) — Flow를 위해

## 작업 순서

1. `libs.versions.toml` 에 `kotlinx-datetime` 추가
2. `:core:common` — `Dispatchers` qualifier (`@Qualifier annotation class IoDispatcher`)
3. `:core:model` — 7 data class + enum
4. `:core:data` — Repository 인터페이스 5개
5. `:core:data` — `seed/Seed*.kt` 파일들 (디자인 시드 데이터)
6. `:core:data` — `FakePincockData` + 5 fake repository
7. `:core:data` — `DataModule` Hilt 바인딩
8. `:core:data:src/test` — Turbine 테스트 1~2개
9. `./gradlew :core:data:assembleDebug :core:data:test` 검증
10. 커밋 + push + close #13

## Edge cases

- **kotlinx-datetime + serialization** — `@Contextual` 또는 빌트인 LocalDate serializer 사용. `kotlinx-datetime` 0.6은 LocalDate를 자체적으로 직렬화 가능 (`LocalDateIso8601Serializer`).
- **Flow를 collect 안 하는 fake** — `MutableStateFlow` 라서 자동으로 cold/hot 전환 처리됨. `.asStateFlow()` 로 외부 노출.
- **Hilt + KSP + JavaTime** — 이미 :core:data에 hilt + ksp 추가됨. 빌드 OK 확인됨.
- **Group→Session→Stage→Place 카스케이드 삭제** — MVP는 mock이라 skip.

## 검증

```bash
./gradlew :core:model:assembleDebug   # 모델 컴파일
./gradlew :core:data:assembleDebug    # Hilt 바인딩 컴파일
./gradlew :core:data:test             # Turbine 테스트 통과
./gradlew :app:assembleDebug          # 전체 통합 빌드
```

## 후속

[1.5] `:core:ui` 가 이 모델을 직접 import 함. `GroupBlob(group: Group)` 같은 시그니처.
[1.6] `:app` Navigation이 `groupId: String` 파라미터를 Route에 받음.
