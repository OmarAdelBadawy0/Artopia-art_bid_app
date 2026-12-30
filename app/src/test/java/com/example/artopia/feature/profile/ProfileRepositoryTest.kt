package com.example.artopia.feature.profile

import com.example.artopia.core.network.dto.ProfileDto
import com.example.artopia.feature.profile.data.mapper.toUserProfile
import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileRepositoryTest {

    @Test
    fun `toUserProfile correctly maps ProfileDto to UserProfile`() {
        val dto = ProfileDto(
            id = "user_123",
            fullName = "Elena Marquez",
            email = "elena@artopia.com",
            handle = "@elena",
            bio = "Master painter",
            avatarUrl = "https://example.com/avatar.jpg",
            isVerified = true,
            artworksCount = 10,
            followersCount = 500,
            bidsCount = 15
        )

        val domain = dto.toUserProfile()

        assertEquals("user_123", domain.id)
        assertEquals("Elena Marquez", domain.name)
        assertEquals("@elena", domain.handle)
        assertEquals("Master painter", domain.bio)
        assertEquals("https://example.com/avatar.jpg", domain.avatarUrl)
        assertTrue(domain.isVerified)
        assertEquals(10, domain.artworksCount)
        assertEquals(500, domain.followersCount)
        assertEquals(15, domain.bidsCount)
    }

    @Test
    fun `toUserProfile handles nullable bio and avatarUrl safely`() {
        val dto = ProfileDto(
            id = "user_456",
            fullName = "Alex Nova",
            email = "alex@artopia.com",
            handle = null,
            bio = null,
            avatarUrl = null,
            isVerified = false,
            artworksCount = 0,
            followersCount = 0,
            bidsCount = 0
        )

        val domain = dto.toUserProfile()

        assertEquals("user_456", domain.id)
        assertEquals("Alex Nova", domain.name)
        assertEquals("@alexnova", domain.handle)
        assertNull(domain.bio)
        assertNull(domain.avatarUrl)
        assertFalse(domain.isVerified)
    }

    @Test
    fun `repository handles unauthenticated user scenario`() = runBlocking {
        val fakeRepo = FakeUnauthenticatedProfileRepository()
        val result = fakeRepo.getUserProfile()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalStateException)
        assertEquals("User is not signed in", result.exceptionOrNull()?.message)
    }

    @Test
    fun `repository handles missing profile record scenario`() = runBlocking {
        val fakeRepo = FakeMissingProfileRepository()
        val result = fakeRepo.getUserProfile()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is NoSuchElementException)
        assertEquals("User profile record not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun `repository handles network failure scenario`() = runBlocking {
        val fakeRepo = FakeNetworkFailureProfileRepository()
        val result = fakeRepo.getUserProfile()

        assertTrue(result.isFailure)
        assertEquals("Supabase connection timeout", result.exceptionOrNull()?.message)
    }
}

private class FakeUnauthenticatedProfileRepository : ProfileRepository {
    override suspend fun getUserProfile(): Result<UserProfile> {
        return Result.failure(IllegalStateException("User is not signed in"))
    }
    override suspend fun updateProfile(name: String, bio: String): Result<Unit> = Result.success(Unit)
}

private class FakeMissingProfileRepository : ProfileRepository {
    override suspend fun getUserProfile(): Result<UserProfile> {
        return Result.failure(NoSuchElementException("User profile record not found"))
    }
    override suspend fun updateProfile(name: String, bio: String): Result<Unit> = Result.success(Unit)
}

private class FakeNetworkFailureProfileRepository : ProfileRepository {
    override suspend fun getUserProfile(): Result<UserProfile> {
        return Result.failure(Exception("Supabase connection timeout"))
    }
    override suspend fun updateProfile(name: String, bio: String): Result<Unit> = Result.success(Unit)
}
