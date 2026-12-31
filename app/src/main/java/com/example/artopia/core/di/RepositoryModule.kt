package com.example.artopia.core.di

import com.example.artopia.data.repository.SupabaseFavoriteRepositoryImpl
import com.example.artopia.domain.repository.AuctionRepository
import com.example.artopia.domain.repository.AuthRepository
import com.example.artopia.domain.repository.FavoriteRepository
import com.example.artopia.feature.auth.data.repository.SupabaseAuthRepositoryImpl
import com.example.artopia.feature.home.data.repository.SupabaseAuctionRepositoryImpl
import com.example.artopia.feature.list.data.repository.SupabaseListRepositoryImpl
import com.example.artopia.feature.list.domain.repository.ListRepository
import com.example.artopia.feature.livebids.data.repository.SupabaseLiveBidsRepositoryImpl
import com.example.artopia.feature.livebids.domain.repository.LiveBidsRepository
import com.example.artopia.feature.profile.data.repository.SupabaseProfileRepositoryImpl
import com.example.artopia.feature.profile.domain.repository.ProfileRepository
import com.example.artopia.feature.studio.data.repository.SupabaseStudioRepositoryImpl
import com.example.artopia.feature.studio.data.storage.ArtworkStorageDataSource
import com.example.artopia.feature.studio.data.storage.SupabaseArtworkStorageDataSourceImpl
import com.example.artopia.feature.studio.domain.repository.StudioRepository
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

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        impl: SupabaseFavoriteRepositoryImpl
    ): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindLiveBidsRepository(
        impl: SupabaseLiveBidsRepositoryImpl
    ): LiveBidsRepository

    @Binds
    @Singleton
    abstract fun bindListRepository(
        impl: SupabaseListRepositoryImpl
    ): ListRepository

    @Binds
    @Singleton
    abstract fun bindStudioRepository(
        impl: SupabaseStudioRepositoryImpl
    ): StudioRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: SupabaseProfileRepositoryImpl
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindArtworkStorageDataSource(
        impl: SupabaseArtworkStorageDataSourceImpl
    ): ArtworkStorageDataSource
}
