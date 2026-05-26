package com.kms.pincock.core.data.di

import com.kms.pincock.core.data.fake.FakeAuthRepository
import com.kms.pincock.core.data.fake.FakeGroupRepository
import com.kms.pincock.core.data.fake.FakeMemoryRepository
import com.kms.pincock.core.data.fake.FakePlaceRepository
import com.kms.pincock.core.data.fake.FakeSessionRepository
import com.kms.pincock.core.data.repository.AuthRepository
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.MemoryRepository
import com.kms.pincock.core.data.repository.PlaceRepository
import com.kms.pincock.core.data.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds @Singleton
    abstract fun bindGroupRepository(impl: FakeGroupRepository): GroupRepository

    @Binds @Singleton
    abstract fun bindSessionRepository(impl: FakeSessionRepository): SessionRepository

    @Binds @Singleton
    abstract fun bindPlaceRepository(impl: FakePlaceRepository): PlaceRepository

    @Binds @Singleton
    abstract fun bindMemoryRepository(impl: FakeMemoryRepository): MemoryRepository

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: FakeAuthRepository): AuthRepository
}
