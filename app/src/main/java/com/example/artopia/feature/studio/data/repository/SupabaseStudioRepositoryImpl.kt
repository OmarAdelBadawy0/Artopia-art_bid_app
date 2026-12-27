package com.example.artopia.feature.studio.data.repository

import com.example.artopia.core.network.dto.CreationDto
import com.example.artopia.feature.studio.data.mapper.toCreationItem
import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.feature.studio.domain.repository.StudioRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseStudioRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : StudioRepository {

    override suspend fun getCreations(): Result<List<CreationItem>> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to view studio creations")

            val dtos = supabaseClient.postgrest["creations"]
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeList<CreationDto>()

            dtos.mapIndexed { idx, dto ->
                dto.toCreationItem(fallbackIndex = idx)
            }
        }
    }
}
