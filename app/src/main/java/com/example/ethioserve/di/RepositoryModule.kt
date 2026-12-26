package com.example.ethioserve.di

import com.example.ethioserve.feature_auth.data.repository.FakeAuthRepositoryImpl
import com.example.ethioserve.feature_auth.domain.repository.AuthRepository
import com.example.ethioserve.feature_customer.data.repository.FakeCustomerRepositoryImpl
import com.example.ethioserve.feature_customer.domain.repository.CustomerRepository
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

    @Binds
    @Singleton
    abstract fun bindCustomerRepository(
        impl: FakeCustomerRepositoryImpl
    ): CustomerRepository
}
