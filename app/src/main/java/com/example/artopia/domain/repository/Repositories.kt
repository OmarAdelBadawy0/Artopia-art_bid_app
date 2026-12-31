package com.example.artopia.domain.repository

import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.model.Category
import com.example.artopia.feature.auction.domain.model.BidHistory
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.studio.domain.model.CreationItem

interface AuthRepository {
    suspend fun signUp(email: String, password: String, fullName: String): Result<Unit>
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signOut()
}

interface AuctionRepository {
    suspend fun getCategories(): Result<List<Category>>
    suspend fun getTrendingAuctions(): Result<List<AuctionItem>>
    suspend fun getAuctionDetail(auctionId: String): Result<AuctionItem>
    suspend fun getBidHistory(auctionId: String): Result<List<BidHistory>>
    suspend fun placeBid(auctionId: String, amount: Double, userName: String): Result<Unit>
    suspend fun buyNow(auctionId: String): Result<Unit>
}

interface ListRepository {
    suspend fun getPaidArtworks(): Result<List<PaidArtwork>>
    suspend fun getWishlistItems(): Result<List<AuctionItem>>
}

interface StudioRepository {
    suspend fun getCreations(): Result<List<CreationItem>>
}

interface ProfileRepository {
    suspend fun getUserProfile(): Result<UserProfile>
}
