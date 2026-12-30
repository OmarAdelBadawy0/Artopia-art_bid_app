package com.example.artopia.domain

import com.example.artopia.domain.repository.FavoriteRepository
import com.example.artopia.domain.usecase.LoadFavoritesUseCase
import com.example.artopia.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.artopia.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FavoriteRepositoryTest {

    private lateinit var fakeRepository: FakeFavoriteRepository
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase
    private lateinit var observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase
    private lateinit var loadFavoritesUseCase: LoadFavoritesUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeFavoriteRepository()
        toggleFavoriteUseCase = ToggleFavoriteUseCase(fakeRepository)
        observeFavoriteIdsUseCase = ObserveFavoriteIdsUseCase(fakeRepository)
        loadFavoritesUseCase = LoadFavoritesUseCase(fakeRepository)
    }

    @Test
    fun `loadFavorites loads favorite auction IDs into StateFlow`() = runBlocking {
        val result = loadFavoritesUseCase()
        assertTrue(result.isSuccess)
        val favoriteSet = observeFavoriteIdsUseCase().value
        assertTrue("golden-tide" in favoriteSet)
        assertTrue("bold-gaze" in favoriteSet)
    }

    @Test
    fun `toggleFavorite toggles favorite state and updates StateFlow`() = runBlocking {
        loadFavoritesUseCase()
        val toggleResult = toggleFavoriteUseCase("golden-tide")
        assertTrue(toggleResult.isSuccess)
        assertFalse(toggleResult.getOrThrow()) // Unfavorited

        val currentSet = observeFavoriteIdsUseCase().value
        assertFalse("golden-tide" in currentSet)
    }

    @Test
    fun `toggleFavorite rolls back state when network operation fails`() = runBlocking {
        loadFavoritesUseCase()
        fakeRepository.shouldFail = true

        val toggleResult = toggleFavoriteUseCase("golden-tide")
        assertTrue(toggleResult.isFailure)

        val currentSet = observeFavoriteIdsUseCase().value
        assertTrue("golden-tide" in currentSet) // Preserved
    }
}

private class FakeFavoriteRepository : FavoriteRepository {
    var shouldFail = false
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    override val favoriteAuctionIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    override suspend fun loadFavorites(): Result<Set<String>> {
        val initialSet = setOf("golden-tide", "bold-gaze")
        _favoriteIds.value = initialSet
        return Result.success(initialSet)
    }

    override suspend fun toggleFavorite(auctionId: String): Result<Boolean> {
        val currentSet = _favoriteIds.value
        val isCurrentlyFav = auctionId in currentSet
        val newSet = if (isCurrentlyFav) currentSet - auctionId else currentSet + auctionId

        _favoriteIds.value = newSet

        if (shouldFail) {
            _favoriteIds.value = currentSet // Rollback
            return Result.failure(Exception("Supabase network error"))
        }

        return Result.success(!isCurrentlyFav)
    }
}
