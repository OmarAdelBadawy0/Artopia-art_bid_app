package com.example.artopia.core.di

import com.example.artopia.core.data.repository.AuctionRepository
import com.example.artopia.core.data.repository.AuthRepository
import com.example.artopia.core.data.repository.SupabaseAuctionRepositoryImpl
import com.example.artopia.core.data.repository.SupabaseAuthRepositoryImpl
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
        impl: SupabaseAuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAuctionRepository(
        impl: SupabaseAuctionRepositoryImpl
    ): AuctionRepository
}
