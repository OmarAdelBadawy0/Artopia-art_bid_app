package com.example.artopia.feature.profile

import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.profile.domain.repository.ProfileRepository
import com.example.artopia.feature.profile.domain.usecase.GetUserProfileUseCase
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

import com.example.artopia.feature.profile.domain.usecase.UpdateProfileUseCase

class ProfileViewModelTest {

    private lateinit var profileRepository: FakeProfileRepository
    private lateinit var getUserProfileUseCase: GetUserProfileUseCase
    private lateinit var updateProfileUseCase: UpdateProfileUseCase

    @Before
    fun setUp() {
        profileRepository = FakeProfileRepository()
        getUserProfileUseCase = GetUserProfileUseCase(profileRepository)
        updateProfileUseCase = UpdateProfileUseCase(profileRepository)
    }

    @Test
    fun `getUserProfileUseCase returns profile successfully`() = runBlocking {
        val result = getUserProfileUseCase()
        val profile = result.getOrNull()
        assertEquals("Omar Adel", profile?.name)
        assertEquals(1200, profile?.followersCount)
    }

    @Test
    fun `ProfileUiState default values are correctly initialized`() {
        val state = ProfileUiState()
        assertFalse(state.isLoading)
        assertNull(state.profile)
    }
}

private class FakeProfileRepository : ProfileRepository {
    override suspend fun getUserProfile(): Result<UserProfile> {
        return Result.success(
            UserProfile(
                id = "1",
                name = "Omar Adel",
                handle = "@omaradel",
                bio = "Art collector, sculptor & painter based in Alexandria.",
                isVerified = true,
                artworksCount = 24,
                followersCount = 1200,
                bidsCount = 28
            )
        )
    }

    override suspend fun updateProfile(name: String, bio: String): Result<Unit> = Result.success(Unit)
}
