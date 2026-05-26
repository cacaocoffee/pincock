package com.kms.pincock.core.data.seed

import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.GroupStatus
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.model.Place
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.SessionStatus
import com.kms.pincock.core.model.Stage
import com.kms.pincock.core.model.StageStatus
import com.kms.pincock.core.model.User
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/* ----- Users ------------------------------------------------------------- */

object SeedUsers {
    val JIWOO = User(id = "u_jiwoo", name = "지우", avatarSeed = 0)
    val MINJI = User(id = "u_minji", name = "민지", avatarSeed = 1)
    val HYERIN = User(id = "u_hyerin", name = "혜린", avatarSeed = 2)
    val DOHYUN = User(id = "u_dohyun", name = "도현", avatarSeed = 3)
    val GYEONGSU = User(id = "u_gyeongsu", name = "경수", avatarSeed = 4)
    val HANEUL = User(id = "u_haneul", name = "하늘", avatarSeed = 5)
    val ALL = listOf(JIWOO, MINJI, HYERIN, DOHYUN, GYEONGSU, HANEUL)
}

/* ----- Groups ------------------------------------------------------------ */

object SeedGroups {
    val UNI_FRIENDS = Group("g_uni", "대학 친구들", "🍻", seed = 0, memberCount = 6,
        status = GroupStatus.ACTIVE, unread = 2, nextSessionId = "s_hongdae")
    val WEEKEND_HIKE = Group("g_hike", "주말 등산", "🥾", seed = 2, memberCount = 4,
        status = GroupStatus.CONFIRMED, unread = 0, nextSessionId = "s_bukhan")
    val BOOK_CLUB = Group("g_book", "독서모임", "📚", seed = 5, memberCount = 5,
        status = GroupStatus.IDLE)
    val WORK_LUNCH = Group("g_work", "회사 점심", "🥗", seed = 3, memberCount = 8,
        status = GroupStatus.ACTIVE, unread = 1, nextSessionId = "s_lunch")
    val FAMILY = Group("g_family", "가족", "🏡", seed = 4, memberCount = 5,
        status = GroupStatus.IDLE)
    val ALL = listOf(UNI_FRIENDS, WEEKEND_HIKE, BOOK_CLUB, WORK_LUNCH, FAMILY)
}

/* ----- Sessions ---------------------------------------------------------- */

object SeedSessions {
    val HONGDAE = Session(
        id = "s_hongdae", groupId = "g_uni",
        title = "홍대 모임", emoji = "🍻",
        date = LocalDate(2026, 5, 24),
        startTime = LocalTime(19, 0),
        status = SessionStatus.VOTING,
        attendeeCount = 5, totalMembers = 6,
        stageIds = listOf("st_hongdae_1", "st_hongdae_2", "st_hongdae_3"),
    )
    val BUKHAN = Session(
        id = "s_bukhan", groupId = "g_hike",
        title = "북한산 백운대", emoji = "🥾",
        date = LocalDate(2026, 5, 26),
        startTime = LocalTime(6, 30),
        status = SessionStatus.CONFIRMED,
        attendeeCount = 4, totalMembers = 4,
        stageIds = emptyList(),
    )
    val LUNCH = Session(
        id = "s_lunch", groupId = "g_work",
        title = "강남 점심", emoji = "🥗",
        date = LocalDate(2026, 5, 27),
        startTime = LocalTime(12, 30),
        status = SessionStatus.PLANNING,
        attendeeCount = 8, totalMembers = 8,
        stageIds = emptyList(),
    )
    val ALL = listOf(HONGDAE, BUKHAN, LUNCH)
}

/* ----- Stages (홍대 모임만 다단계 데이터) -------------------------------- */

object SeedStages {
    val HONGDAE_1 = Stage(
        id = "st_hongdae_1", sessionId = "s_hongdae",
        order = 1, category = "식사", emoji = "🍽",
        time = LocalTime(19, 0),
        status = StageStatus.VOTING,
        placeIds = listOf("p_pasta", "p_korean", "p_sushi"),
    )
    val HONGDAE_2 = Stage(
        id = "st_hongdae_2", sessionId = "s_hongdae",
        order = 2, category = "술", emoji = "🍷",
        time = LocalTime(21, 0),
        status = StageStatus.VOTING,
        placeIds = listOf("p_wine", "p_izakaya"),
    )
    val HONGDAE_3 = Stage(
        id = "st_hongdae_3", sessionId = "s_hongdae",
        order = 3, category = "카페", emoji = "☕",
        time = LocalTime(23, 0),
        status = StageStatus.EMPTY,
        placeIds = emptyList(),
    )
    val ALL = listOf(HONGDAE_1, HONGDAE_2, HONGDAE_3)
}

/* ----- Places ------------------------------------------------------------ */

object SeedPlaces {
    val PASTA = Place("p_pasta", "st_hongdae_1", "망원 파스타", "🍝 이탈리안", "🍝",
        seed = 1, proposedBy = "민지", upvotes = 4, downvotes = 1)
    val KOREAN = Place("p_korean", "st_hongdae_1", "연남 한식다이닝", "🍚 한식", "🍱",
        seed = 0, proposedBy = "지우", upvotes = 3, downvotes = 0)
    val SUSHI = Place("p_sushi", "st_hongdae_1", "홍대 스시", "🍣 일식", "🍣",
        seed = 4, proposedBy = "도현", upvotes = 2, downvotes = 2)
    val WINE = Place("p_wine", "st_hongdae_2", "연남동 와인바", "🍷 와인바", "🍷",
        seed = 0, proposedBy = "혜린", upvotes = 4, downvotes = 0)
    val IZAKAYA = Place("p_izakaya", "st_hongdae_2", "홍대 이자카야", "🍶 이자카야", "🍶",
        seed = 2, proposedBy = "경수", upvotes = 3, downvotes = 1)
    val ALL = listOf(PASTA, KOREAN, SUSHI, WINE, IZAKAYA)
}

/* ----- Memories (Archive 시드) ------------------------------------------ */

object SeedMemories {
    val ALL = listOf(
        Memory("m_wine524", "s_archive1", "g_uni", "대학 친구들", 0,
            LocalDate(2026, 5, 24), LocalTime(19, 0),
            "연남동 와인바", "🍷", placeSeed = 0,
            attendeeCount = 5, photoCount = 12,
            note = "🍷 첫 와인바 성공!", moodRating = 5),
        Memory("m_pasta510", "s_archive2", "g_work", "회사 점심", 3,
            LocalDate(2026, 5, 10), LocalTime(12, 30),
            "망원 파스타", "🍝", placeSeed = 1,
            attendeeCount = 4, photoCount = 5,
            note = "바질 파스타 ❤︎", moodRating = 4),
        Memory("m_bukhan427", "s_archive3", "g_hike", "주말 등산", 2,
            LocalDate(2026, 4, 27), LocalTime(6, 30),
            "북한산 백운대", "🥾", placeSeed = 2,
            attendeeCount = 4, photoCount = 8,
            note = "정상에서 라면 🍜", moodRating = 5),
        Memory("m_han413", "s_archive4", "g_uni", "대학 친구들", 0,
            LocalDate(2026, 4, 13), LocalTime(14, 0),
            "뚝섬 한강공원", "🌸", placeSeed = 0,
            attendeeCount = 6, photoCount = 28,
            note = "벚꽃 막바지", moodRating = 5),
        Memory("m_iz322", "s_archive5", "g_uni", "대학 친구들", 0,
            LocalDate(2026, 3, 22), LocalTime(20, 0),
            "강남 이자카야", "🍶", placeSeed = 1,
            attendeeCount = 5, photoCount = 4,
            note = "하이볼 5잔...", moodRating = 3),
        Memory("m_ansan315", "s_archive6", "g_hike", "주말 등산", 2,
            LocalDate(2026, 3, 15), LocalTime(11, 0),
            "안산 자락길", "🌳", placeSeed = 2,
            attendeeCount = 3, photoCount = 6,
            note = "봄 산책", moodRating = 4),
    )
}
