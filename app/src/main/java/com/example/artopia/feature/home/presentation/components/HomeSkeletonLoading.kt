package com.example.artopia.feature.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.artopia.ui.components.skeleton.SkeletonBox
import com.example.artopia.ui.components.skeleton.SkeletonCircle
import com.example.artopia.ui.components.skeleton.SkeletonText

@Composable
fun HomeSkeletonLoading(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Top Bar Skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonCircle(size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                SkeletonText(modifier = Modifier.width(120.dp), height = 22.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SkeletonCircle(size = 44.dp)
                SkeletonCircle(size = 44.dp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Hero Headline Lines
        SkeletonText(modifier = Modifier.fillMaxWidth(0.85f), height = 32.dp)
        Spacer(modifier = Modifier.height(8.dp))
        SkeletonText(modifier = Modifier.fillMaxWidth(0.6f), height = 32.dp)

        Spacer(modifier = Modifier.height(28.dp))

        // Categories Header Skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonText(modifier = Modifier.width(100.dp), height = 20.dp)
            SkeletonText(modifier = Modifier.width(60.dp), height = 14.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category Chips Row Skeleton
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                SkeletonBox(
                    modifier = Modifier
                        .width(90.dp)
                        .height(38.dp),
                    shape = RoundedCornerShape(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Trending Header Skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonText(modifier = Modifier.width(140.dp), height = 20.dp)
            SkeletonText(modifier = Modifier.width(60.dp), height = 14.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Staggered Grid Cards Skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SkeletonBox(modifier = Modifier.fillMaxWidth().height(260.dp), shape = RoundedCornerShape(20.dp))
                SkeletonBox(modifier = Modifier.fillMaxWidth().height(160.dp), shape = RoundedCornerShape(20.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SkeletonBox(modifier = Modifier.fillMaxWidth().height(160.dp), shape = RoundedCornerShape(20.dp))
                SkeletonBox(modifier = Modifier.fillMaxWidth().height(260.dp), shape = RoundedCornerShape(20.dp))
            }
        }
    }
}
