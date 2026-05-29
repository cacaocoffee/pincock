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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionInteractionTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /* ----- PlaceAdd: real URL input ----- */

    @Test
    fun `onUrlChange updates url and enables submit`() {
        val vm = PlaceAddViewModel("st_hongdae_3", FakePlaceRepository(FakePincockData()))
        assertFalse(vm.state.value.canSubmit) // blank url
        vm.onUrlChange("https://place.map.kakao.com/999")
        assertEquals("https://place.map.kakao.com/999", vm.state.value.url)
        assertTrue(vm.state.value.canSubmit)
    }

    @Test
    fun `submit proposes place to the stage and resets state`() = runTest {
        val data = FakePincockData()
        val placeRepo = FakePlaceRepository(data)
        val vm = PlaceAddViewModel("st_hongdae_3", placeRepo)
        vm.onUrlChange("https://place.map.kakao.com/999")

        var done = false
        vm.submit { done = true }

        assertTrue(done)
        assertEquals("", vm.state.value.url) // reset after submit
        val places = placeRepo.observePlacesForStage("st_hongdae_3").first()
        assertTrue(places.any { it.kakaoUrl == "https://place.map.kakao.com/999" })
    }

    /* ----- StagesA: prev/next stage navigation ----- */

    @Test
    fun `selectStage switches the active stage`() = runTest {
        val data = FakePincockData()
        val vm = StagesAViewModel(
            SavedStateHandle(mapOf("sessionId" to "s_hongdae")),
            FakeSessionRepository(data),
            FakePlaceRepository(data),
            FakeGroupRepository(data),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        val initial = vm.state.first { it.activeStageId != null }
        assertEquals("st_hongdae_1", initial.activeStageId) // first by order
        assertEquals(1, initial.activeOrder)

        vm.selectStage("st_hongdae_2")
        val after = vm.state.first { it.activeStageId == "st_hongdae_2" }
        assertEquals(2, after.activeOrder)
    }
}
