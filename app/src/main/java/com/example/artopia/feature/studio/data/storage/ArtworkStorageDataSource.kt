package com.example.artopia.feature.studio.data.storage

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import javax.inject.Inject
import javax.inject.Singleton

interface ArtworkStorageDataSource {
    suspend fun uploadArtworkImage(userId: String, creationId: String, imageBytes: ByteArray): String
    suspend fun deleteArtworkImage(userId: String, creationId: String)
}

@Singleton
class SupabaseArtworkStorageDataSourceImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : ArtworkStorageDataSource {

    override suspend fun uploadArtworkImage(
        userId: String,
        creationId: String,
        imageBytes: ByteArray
    ): String {
        val filePath = "$userId/$creationId.jpg"
        supabaseClient.storage["artworks"].upload(filePath, imageBytes) {
            upsert = true
        }
        return supabaseClient.storage["artworks"].publicUrl(filePath)
    }

    override suspend fun deleteArtworkImage(userId: String, creationId: String) {
        val filePath = "$userId/$creationId.jpg"
        runCatching {
            supabaseClient.storage["artworks"].delete(filePath)
        }
    }
}
