package com.example.artopia.feature.profile.data.repository

import com.example.artopia.core.network.dto.ProfileDto
import com.example.artopia.feature.profile.data.mapper.toUserProfile
import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.profile.domain.repository.ProfileRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseProfileRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : ProfileRepository {

    override suspend fun getUserProfile(): Result<UserProfile> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User is not signed in")

            val profileDto = supabaseClient.postgrest["profiles"]
                .select {
                    filter { eq("id", user.id) }
                }
                .decodeSingleOrNull<ProfileDto>()
                ?: throw NoSuchElementException("User profile not found")

            profileDto.toUserProfile()
        }
    }

    override suspend fun updateProfile(name: String, bio: String): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User is not signed in")

            supabaseClient.postgrest["profiles"].update(
                mapOf(
                    "full_name" to name,
                    "bio" to bio
                )
            ) {
                filter { eq("id", user.id) }
            }
        }
    }
}
