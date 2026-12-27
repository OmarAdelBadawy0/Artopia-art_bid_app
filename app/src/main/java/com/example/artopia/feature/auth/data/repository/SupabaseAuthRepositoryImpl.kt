package com.example.artopia.feature.auth.data.repository

import com.example.artopia.core.network.dto.ProfileDto
import com.example.artopia.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseAuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override suspend fun signUp(email: String, password: String, fullName: String): Result<Unit> {
        return runCatching {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val user = supabaseClient.auth.currentUserOrNull()
            if (user != null) {
                supabaseClient.postgrest["profiles"].insert(
                    ProfileDto(
                        id = user.id,
                        fullName = fullName,
                        email = email
                    )
                )
            }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        return runCatching {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    override suspend fun signOut() {
        runCatching {
            supabaseClient.auth.signOut()
        }
    }
}
