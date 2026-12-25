package com.example.artopia.feature.profile.domain.model

data class UserProfile(
    val id: String,
    val name: String,
    val handle: String? = null,
    val bio: String? = null,
    val avatarUrl: String? = null,
    val isVerified: Boolean = false,
    val artworksCount: Int = 0,
    val followersCount: Int = 0,
    val bidsCount: Int = 0
)
