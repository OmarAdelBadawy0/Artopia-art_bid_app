package com.example.artopia.feature.profile.domain.usecase

import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): Result<UserProfile> {
        return repository.getUserProfile()
    }
}
