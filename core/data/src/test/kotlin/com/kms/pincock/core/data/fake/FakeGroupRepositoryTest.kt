package com.kms.pincock.core.data.fake

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class FakeGroupRepositoryTest {

    private val data = FakePincockData()
    private val repo = FakeGroupRepository(data)

    @Test
    fun observeGroups_emitsSeedGroups() = runTest {
        repo.observeGroups().test {
            val groups = awaitItem()
            assertThat(groups).hasSize(5)
            assertThat(groups.map { it.name }).containsExactly(
                "대학 친구들", "주말 등산", "독서모임", "회사 점심", "가족"
            ).inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun createGroup_appendsAndReemits() = runTest {
        repo.observeGroups().test {
            assertThat(awaitItem()).hasSize(5)
            repo.createGroup("새 그룹", "✨")
            val updated = awaitItem()
            assertThat(updated).hasSize(6)
            assertThat(updated.last().name).isEqualTo("새 그룹")
            cancelAndIgnoreRemainingEvents()
        }
    }
}
