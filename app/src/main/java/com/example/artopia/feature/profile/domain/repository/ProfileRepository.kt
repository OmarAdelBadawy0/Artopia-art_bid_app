package com.example.artopia.feature.profile.domain.repository

import com.example.artopia.feature.profile.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getUserProfile(): Result<UserProfile>
    suspend fun updateProfile(name: String, bio: String): Result<Unit>
}
