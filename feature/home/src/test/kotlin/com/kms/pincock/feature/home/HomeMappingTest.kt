package com.kms.pincock.feature.home

import androidx.lifecycle.SavedStateHandle
import com.kms.pincock.core.data.fake.FakeAuthRepository
import com.kms.pincock.core.data.fake.FakeGroupRepository
import com.kms.pincock.core.data.fake.FakePincockData
import com.kms.pincock.core.data.fake.FakeSessionRepository
import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedSessions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toLocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMappingTest {

    private fun newData() = FakePincockData()

    @Test
    fun `home maps groups and resolves hero next session`() = runBlocking {
        val data = newData()
        val vm = HomeViewModel(
            FakeAuthRepository(data),
            FakeGroupRepository(data),
            FakeSessionRepository(data),
        )
        val state = vm.uiState.first { it.groups.isNotEmpty() && it.nextSession != null }

        assertEquals("지우", state.userName)
        assertEquals(SeedGroups.ALL.size, state.groups.size)
        // First group with a nextSessionId is UNI_FRIENDS → HONGDAE.
        assertEquals(SeedSessions.HONGDAE.id, state.nextSession?.id)
        assertEquals(SeedGroups.UNI_FRIENDS.id, state.nextSessionGroup?.id)
        assertTrue(!state.isEmpty)
    }

    @Test
    fun `group detail filters sessions for the group`() = runBlocking {
        val data = newData()
        val vm = GroupDetailViewModel(
            SavedStateHandle(mapOf(GROUP_ID_ARG to SeedGroups.UNI_FRIENDS.id)),
            FakeGroupRepository(data),
            FakeSessionRepository(data),
        )
        val state = vm.uiState.first { it.group != null }

        assertEquals(SeedGroups.UNI_FRIENDS.id, state.group?.id)
        assertTrue(state.sessions.all { it.groupId == SeedGroups.UNI_FRIENDS.id })
        assertTrue(state.sessions.any { it.id == SeedSessions.HONGDAE.id })
    }

    @Test
    fun `date label formats weekday and time`() {
        // 2026-05-24 is a Sunday.
        val label = SeedSessions.HONGDAE.dateLabel()
        assertEquals("5/24 (일) 19:00", label)
    }

    @Test
    fun `d-day label is relative to today`() {
        val today = kotlinx.datetime.Clock.System.now()
            .toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).date
        assertEquals("D-DAY", dDayLabel(today))
        assertEquals("D-3", dDayLabel(LocalDate.fromEpochDays(today.toEpochDays() + 3)))
    }
}
