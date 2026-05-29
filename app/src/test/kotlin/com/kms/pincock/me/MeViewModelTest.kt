package com.kms.pincock.me

import com.kms.pincock.core.data.fake.FakeAuthRepository
import com.kms.pincock.core.data.fake.FakePincockData
import com.kms.pincock.core.data.seed.SeedUsers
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MeViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `userName reflects signed-in user`() = runTest {
        val data = FakePincockData()
        data.currentUser.value = SeedUsers.JIWOO
        val vm = MeViewModel(FakeAuthRepository(data))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals("지우", vm.uiState.first { it.userName == "지우" }.userName)
    }

    @Test
    fun `signOut clears current user and fires callback`() = runTest {
        val data = FakePincockData()
        data.currentUser.value = SeedUsers.JIWOO
        val auth = FakeAuthRepository(data)
        val vm = MeViewModel(auth)

        var done = false
        vm.signOut { done = true }

        assertTrue(done)
        assertNull(auth.currentUser.first())
    }

    @Test
    fun `userName falls back to guest when logged out`() = runTest {
        val vm = MeViewModel(FakeAuthRepository(FakePincockData())) // logged out
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals("게스트", vm.uiState.first().userName)
    }
}
