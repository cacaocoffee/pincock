package com.kms.pincock.feature.session

import com.kms.pincock.core.data.fake.FakePincockData
import com.kms.pincock.core.data.fake.FakePlaceRepository
import com.kms.pincock.core.data.fake.FakeSessionRepository
import com.kms.pincock.core.model.StageStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionRepoFlowTest {

    private fun newData() = FakePincockData()

    @Test
    fun observeStages_returns_seeded_hongdae_stages_in_order() = runBlocking {
        val repo = FakeSessionRepository(newData())
        val stages = repo.observeStagesForSession("s_hongdae").first()
        assertEquals(3, stages.size)
        assertEquals(listOf(1, 2, 3), stages.map { it.order })
    }

    @Test
    fun vote_increments_upvotes_observable() = runBlocking {
        val data = newData()
        val placeRepo = FakePlaceRepository(data)
        val before = placeRepo.observePlace("p_pasta").first()!!
        placeRepo.vote("p_pasta", upvote = true)
        val after = placeRepo.observePlace("p_pasta").first()!!
        assertEquals(before.upvotes + 1, after.upvotes)
    }

    @Test
    fun proposePlaceByUrl_adds_place_to_stage() = runBlocking {
        val data = newData()
        val placeRepo = FakePlaceRepository(data)
        val sizeBefore = placeRepo.observePlacesForStage("st_hongdae_3").first().size
        placeRepo.proposePlaceByUrl("st_hongdae_3", "https://place.map.kakao.com/1")
        val after = placeRepo.observePlacesForStage("st_hongdae_3").first()
        assertEquals(sizeBefore + 1, after.size)
        assertEquals("https://place.map.kakao.com/1", after.last().kakaoUrl)
    }

    @Test
    fun confirmStage_sets_status_and_winner() = runBlocking {
        val repo = FakeSessionRepository(newData())
        repo.confirmStage("st_hongdae_1", "p_pasta")
        val stage = repo.observeStagesForSession("s_hongdae").first().first { it.id == "st_hongdae_1" }
        assertEquals(StageStatus.CONFIRMED, stage.status)
        assertEquals("p_pasta", stage.winningPlaceId)
    }

    @Test
    fun createSession_appends_observable_session() = runBlocking {
        val repo = FakeSessionRepository(newData())
        val created = repo.createSession("g_uni", "테스트 모임", "🍻")
        val observed = repo.observeSession(created.id).first()
        assertNotNull(observed)
        assertEquals("테스트 모임", observed!!.title)
    }

    @Test
    fun setSessionDate_updates_session_date() = runBlocking {
        val repo = FakeSessionRepository(newData())
        repo.setSessionDate("s_lunch", kotlinx.datetime.LocalDate(2026, 6, 15), kotlinx.datetime.LocalTime(18, 0))
        val session = repo.observeSession("s_lunch").first()!!
        assertEquals(kotlinx.datetime.LocalDate(2026, 6, 15), session.date)
        assertEquals(kotlinx.datetime.LocalTime(18, 0), session.startTime)
    }

    @Test
    fun localTime_formatHm_pads_to_two_digits() {
        assertEquals("06:30", kotlinx.datetime.LocalTime(6, 30).formatHm())
        assertEquals("19:00", kotlinx.datetime.LocalTime(19, 0).formatHm())
    }
}
