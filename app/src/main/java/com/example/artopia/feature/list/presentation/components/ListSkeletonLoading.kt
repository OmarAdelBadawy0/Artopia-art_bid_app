package com.example.artopia.feature.list.presentation.components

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.artopia.ui.components.skeleton.SkeletonBox
import com.example.artopia.ui.components.skeleton.SkeletonText

@Composable
fun ListSkeletonLoading(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // List Header Skeleton
        Column {
            SkeletonText(modifier = Modifier.width(140.dp), height = 28.dp)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonText(modifier = Modifier.width(220.dp), height = 14.dp)
        }

        // Paid Artworks Section Skeleton
        Column {
            SkeletonText(modifier = Modifier.width(120.dp), height = 20.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(2) {
                    SkeletonBox(
                        modifier = Modifier
                            .width(140.dp)
                            .height(170.dp),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }

        // Wishlist Section Skeleton
        Column {
            SkeletonText(modifier = Modifier.width(100.dp), height = 20.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp),
                    shape = RoundedCornerShape(18.dp)
                )
                SkeletonBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp),
                    shape = RoundedCornerShape(18.dp)
                )
            }
        }
    }
}
