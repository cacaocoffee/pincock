package com.kms.pincock.feature.home

import com.kms.pincock.core.data.fake.FakeAuthRepository
import com.kms.pincock.core.data.fake.FakeGroupRepository
import com.kms.pincock.core.data.fake.FakePincockData
import com.kms.pincock.core.data.fake.FakeSessionRepository
import com.kms.pincock.core.data.seed.SeedGroups
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeCreateGroupTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `createGroup appends a new group observable via the repository`() = runTest {
        val data = FakePincockData()
        val groupRepo = FakeGroupRepository(data)
        val vm = HomeViewModel(FakeAuthRepository(data), groupRepo, FakeSessionRepository(data))

        vm.createGroup("새 모임", "🎉")

        val groups = groupRepo.observeGroups().first()
        assertEquals(SeedGroups.ALL.size + 1, groups.size)
        assertEquals("새 모임", groups.last().name)
        assertEquals("🎉", groups.last().emoji)
    }
}
