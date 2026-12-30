package com.example.artopia.feature.profile.domain.usecase

import com.example.artopia.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(name: String, bio: String): Result<Unit> {
        return repository.updateProfile(name, bio)
    }
}
