package com.example.artopia.feature.profile.data.mapper

import com.example.artopia.core.network.dto.ProfileDto
import com.example.artopia.feature.profile.domain.model.UserProfile

fun ProfileDto.toUserProfile(): UserProfile {
    return UserProfile(
        id = id,
        name = fullName,
        handle = handle ?: "@${fullName.lowercase().replace(" ", "")}",
        bio = bio,
        avatarUrl = avatarUrl,
        isVerified = isVerified,
        artworksCount = artworksCount,
        followersCount = followersCount,
        bidsCount = bidsCount
    )
}
