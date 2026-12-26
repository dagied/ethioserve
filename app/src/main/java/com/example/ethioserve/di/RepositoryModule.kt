package com.example.ethioserve.di

import com.example.ethioserve.feature_auth.data.repository.FakeAuthRepositoryImpl
import com.example.ethioserve.feature_auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FakeAuthRepositoryImpl
    ): AuthRepository
}
