package com.kms.pincock.feature.session

import androidx.lifecycle.SavedStateHandle
import com.kms.pincock.core.data.fake.FakeGroupRepository
import com.kms.pincock.core.data.fake.FakePincockData
import com.kms.pincock.core.data.fake.FakePlaceRepository
import com.kms.pincock.core.data.fake.FakeSessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmedShareTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `confirmed exposes share text and event begin time`() = runTest {
        val data = FakePincockData()
        val vm = ConfirmedViewModel(
            SavedStateHandle(mapOf("sessionId" to "s_hongdae", "stageId" to "st_hongdae_1")),
            FakeSessionRepository(data),
            FakePlaceRepository(data),
            FakeGroupRepository(data),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        val state = vm.state.first { !it.loading }
        assertTrue(state.shareText.contains(state.placeName))
        assertNotNull(state.eventEpochMillis) // s_hongdae has startTime 19:00
    }
}
