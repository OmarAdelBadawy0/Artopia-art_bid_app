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
    fun `uploadCreationUseCase uploads artwork with description, medium, and dimensions successfully`() = runBlocking {
        val result = uploadCreationUseCase(
            title = "Golden Horizons",
            description = "Original oil painting depicting coastal sunset",
            price = 1250.0,
            medium = "Oil on Linen",
            dimensions = "120 × 90 cm",
            year = "2025",
            imageBytes = null,
            imageUrl = null
        )
        assertTrue(result.isSuccess)
        assertEquals(3, studioRepository.uploadedCreations.size)
        assertEquals("Golden Horizons", studioRepository.uploadedCreations.last().title)
        assertEquals(CreationStatus.IN_REVIEW, studioRepository.uploadedCreations.last().status)
    }

    @Test
    fun `StudioFormValidator validates title, description, medium, and dimensions correctly`() {
        val validator = StudioFormValidator()

        val invalidResult = validator(
            title = "",
            description = "",
            priceStr = "-10",
            medium = "",
            widthStr = "0",
            heightStr = "-5",
            unit = "cm"
        )
        assertFalse(invalidResult.isValid)
        assertEquals("Title is required", invalidResult.titleError)
        assertEquals("Description is required", invalidResult.descriptionError)
        assertEquals("Enter a valid positive price", invalidResult.priceError)
        assertEquals("Medium is required (e.g. Oil on Canvas)", invalidResult.mediumError)
        assertEquals("Enter valid positive dimensions", invalidResult.dimensionsError)

        val validResult = validator(
            title = "Sunset Bay",
            description = "Beautiful landscape painting",
            priceStr = "450.0",
            medium = "Acrylic",
            widthStr = "80",
            heightStr = "60",
            unit = "cm"
        )
        assertTrue(validResult.isValid)
        assertEquals(450.0, validResult.parsedPrice!!, 0.01)
        assertEquals("80 × 60 cm", validResult.formattedDimensions)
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

    override suspend fun getCreationDetail(creationId: String): Result<CreationItem> {
        if (shouldFail) {
            return Result.failure(Exception("Creation not found"))
        }
        val found = uploadedCreations.find { it.id == creationId }
            ?: uploadedCreations.firstOrNull()
            ?: return Result.failure(Exception("Creation not found"))
        return Result.success(found)
    }

    override suspend fun updateCreation(
        creationId: String,
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String,
        categoryId: String?,
        imageBytes: ByteArray?,
        imageUrl: String?
    ): Result<Unit> {
        if (shouldFail) {
            return Result.failure(Exception("Update failed"))
        }
        val idx = uploadedCreations.indexOfFirst { it.id == creationId }
        if (idx != -1) {
            uploadedCreations[idx] = uploadedCreations[idx].copy(
                title = title,
                price = "$${price.toInt()}",
                description = description,
                medium = medium,
                dimensions = dimensions,
                categoryId = categoryId
            )
        }
        return Result.success(Unit)
    }

    override suspend fun deleteCreation(creationId: String, imageUrl: String?): Result<Unit> {
        if (shouldFail) {
            return Result.failure(Exception("Delete failed"))
        }
        uploadedCreations.removeAll { it.id == creationId }
        return Result.success(Unit)
    }

    override suspend fun uploadCreation(
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String,
        categoryId: String?,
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
