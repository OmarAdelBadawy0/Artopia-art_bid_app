package com.example.artopia.feature.studio

import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.feature.studio.domain.model.CreationStatus
import com.example.artopia.feature.studio.domain.repository.StudioRepository
import com.example.artopia.feature.studio.domain.usecase.GetStudioDataUseCase
import com.example.artopia.feature.studio.domain.usecase.StudioFormValidator
import com.example.artopia.feature.studio.domain.usecase.UploadCreationUseCase
import com.example.artopia.feature.studio.presentation.viewmodel.StudioUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StudioViewModelTest {

    private lateinit var studioRepository: FakeStudioRepository
    private lateinit var getStudioDataUseCase: GetStudioDataUseCase
    private lateinit var uploadCreationUseCase: UploadCreationUseCase

    @Before
    fun setUp() {
        studioRepository = FakeStudioRepository()
        getStudioDataUseCase = GetStudioDataUseCase(studioRepository)
        uploadCreationUseCase = UploadCreationUseCase(studioRepository)
    }

    @Test
    fun `getStudioDataUseCase calculates total sales only from completed sales`() = runBlocking {
        val result = getStudioDataUseCase()
        assertTrue(result.isSuccess)
        val data = result.getOrThrow()
        assertEquals(2, data.totalArtworksCount)
        assertEquals(1850.0, data.totalSalesAmount!!, 0.01)
        assertNull(data.followersCount)
        assertEquals(2, data.creations.size)
    }

    @Test
    fun `uploadCreationUseCase uploads artwork successfully`() = runBlocking {
        val result = uploadCreationUseCase("Golden Horizons", 1250.0, imageBytes = null, imageUrl = null)
        assertTrue(result.isSuccess)
        assertEquals(3, studioRepository.uploadedCreations.size)
        assertEquals("Golden Horizons", studioRepository.uploadedCreations.last().title)
        assertEquals(CreationStatus.IN_REVIEW, studioRepository.uploadedCreations.last().status)
    }

    @Test
    fun `StudioFormValidator validates title and price inputs correctly`() {
        val validator = StudioFormValidator()

        val invalidResult = validator("", "-10")
        assertFalse(invalidResult.isValid)
        assertEquals("Title is required", invalidResult.titleError)
        assertEquals("Enter a valid positive price", invalidResult.priceError)

        val validResult = validator("Sunset Bay", "450.0")
        assertTrue(validResult.isValid)
        assertEquals(450.0, validResult.parsedPrice!!, 0.01)
    }

    @Test
    fun `getStudioDataUseCase returns empty creations successfully`() = runBlocking {
        studioRepository.shouldReturnEmpty = true
        val result = getStudioDataUseCase()
        assertTrue(result.isSuccess)
        val data = result.getOrThrow()
        assertEquals(0, data.totalArtworksCount)
        assertEquals(0.0, data.totalSalesAmount!!, 0.01)
        assertTrue(data.creations.isEmpty())
    }

    @Test
    fun `getStudioDataUseCase propagates repository failure`() = runBlocking {
        studioRepository.shouldFail = true
        val result = getStudioDataUseCase()
        assertTrue(result.isFailure)
    }

    @Test
    fun `StudioUiState initial defaults are neutral`() {
        val state = StudioUiState()
        assertFalse(state.isLoading)
        assertEquals(0, state.totalArtworksCount)
        assertEquals("$0", state.totalSalesFormatted)
        assertEquals("0", state.followersFormatted)
        assertTrue(state.creations.isEmpty())
    }
}

private class FakeStudioRepository : StudioRepository {
    var shouldFail = false
    var shouldReturnEmpty = false

    val uploadedCreations = mutableListOf(
        CreationItem("1", "Mona Grace", "$1,850", CreationStatus.SOLD, imageUrl = null),
        CreationItem("2", "Golden Tide", "$1,100", CreationStatus.PUBLISHED, imageUrl = null)
    )

    override suspend fun getCreations(): Result<List<CreationItem>> {
        if (shouldFail) {
            return Result.failure(Exception("Supabase network error"))
        }
        if (shouldReturnEmpty) {
            return Result.success(emptyList())
        }
        return Result.success(uploadedCreations)
    }

    override suspend fun uploadCreation(
        title: String,
        price: Double,
        imageBytes: ByteArray?,
        imageUrl: String?
    ): Result<Unit> {
        if (shouldFail) {
            return Result.failure(Exception("Upload failed"))
        }
        uploadedCreations.add(
            CreationItem(
                id = (uploadedCreations.size + 1).toString(),
                title = title,
                price = "$${price.toInt()}",
                status = CreationStatus.IN_REVIEW,
                imageUrl = imageUrl
            )
        )
        return Result.success(Unit)
    }

    override suspend fun createAuctionFromCreation(
        creationId: String,
        startingPrice: Double,
        estimatedMin: Double,
        estimatedMax: Double,
        endsAt: String
    ): Result<Unit> {
        if (shouldFail) {
            return Result.failure(Exception("Creation error"))
        }
        return Result.success(Unit)
    }
}
