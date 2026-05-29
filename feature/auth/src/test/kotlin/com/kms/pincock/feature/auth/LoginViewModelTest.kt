package com.kms.pincock.feature.auth

import com.kms.pincock.core.data.fake.FakeAuthRepository
import com.kms.pincock.core.data.fake.FakePincockData
import com.kms.pincock.core.model.AuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun build(): Pair<LoginViewModel, FakeAuthRepository> {
        val auth = FakeAuthRepository(FakePincockData())
        return LoginViewModel(auth) to auth
    }

    @Test
    fun `signIn populates current user and invokes callback`() = runTest {
        val (vm, auth) = build()
        assertNull(auth.currentUser.first()) // logged-out by default

        var loggedIn = false
        vm.signIn(AuthProvider.KAKAO) { loggedIn = true }

        assertTrue(loggedIn)
        assertNotNull(auth.currentUser.first())
        assertEquals("지우", auth.currentUser.first()?.name)
    }

    @Test
    fun `each provider resolves to a distinct user`() = runTest {
        val (vmKakao, authKakao) = build()
        vmKakao.signIn(AuthProvider.KAKAO) {}
        val kakaoName = authKakao.currentUser.first()?.name

        val (vmNaver, authNaver) = build()
        vmNaver.signIn(AuthProvider.NAVER) {}
        val naverName = authNaver.currentUser.first()?.name

        assertEquals("지우", kakaoName)
        assertEquals("민지", naverName)
    }

    @Test
    fun `signOut clears current user`() = runTest {
        val (vm, auth) = build()
        vm.signIn(AuthProvider.APPLE) {}
        assertNotNull(auth.currentUser.first())

        auth.signOut()
        assertNull(auth.currentUser.first())
    }
}
