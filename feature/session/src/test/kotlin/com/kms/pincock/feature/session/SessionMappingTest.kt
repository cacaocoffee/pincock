package com.kms.pincock.feature.session

import com.kms.pincock.core.model.StageStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionMappingTest {

    @Test
    fun placeItem_score_is_upvotes_minus_downvotes() {
        val item = PlaceItem("p", "n", "t", "🍝", 0, "지우", upvotes = 4, downvotes = 1)
        assertEquals(3, item.score)
    }

    @Test
    fun topPlaceId_picks_highest_score() {
        val state = StagesAUiState(
            places = listOf(
                PlaceItem("a", "A", "t", "🍝", 0, "x", 2, 2), // 0
                PlaceItem("b", "B", "t", "🍱", 0, "y", 5, 1), // 4
                PlaceItem("c", "C", "t", "🍣", 0, "z", 3, 0), // 3
            ),
        )
        assertEquals("b", state.topPlaceId)
    }

    @Test
    fun topPlaceId_is_null_when_no_places() {
        assertNull(StagesAUiState().topPlaceId)
    }

    @Test
    fun stageRowItem_topPlace_uses_score() {
        val row = StageRowItem(
            id = "s", order = 1, category = "식사", emoji = "🍽", time = "19:00",
            status = StageStatus.VOTING,
            places = listOf(
                PlaceItem("a", "A", "t", "🍝", 0, "x", 1, 0), // 1
                PlaceItem("b", "B", "t", "🍱", 0, "y", 4, 0), // 4
            ),
        )
        assertEquals("b", row.topPlace?.id)
    }

    @Test
    fun whenUiState_respondedCount_counts_available_members() {
        val state = WhenUiState(
            members = listOf(
                MemberResponse("지우", true),
                MemberResponse("민지", true),
                MemberResponse("하늘", false),
            ),
        )
        assertEquals(2, state.respondedCount)
    }

    @Test
    fun sessionCreate_canCreate_requires_nonblank_title_and_not_creating() {
        assertTrue(SessionCreateUiState(title = "모임").canCreate)
        assertFalse(SessionCreateUiState(title = "   ").canCreate)
        assertFalse(SessionCreateUiState(title = "모임", creating = true).canCreate)
    }

    @Test
    fun placeAdd_canSubmit_requires_nonblank_url() {
        assertTrue(PlaceAddUiState(url = "https://x").canSubmit)
        assertFalse(PlaceAddUiState(url = "").canSubmit)
        assertFalse(PlaceAddUiState(url = "https://x", submitting = true).canSubmit)
    }
}
