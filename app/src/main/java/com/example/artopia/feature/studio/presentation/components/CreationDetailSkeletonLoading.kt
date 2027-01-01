package com.example.artopia.feature.studio.presentation.components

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
fun CreationDetailSkeletonLoading(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Bar Icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonCircle(size = 44.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBox(modifier = Modifier.width(60.dp).height(36.dp), shape = RoundedCornerShape(18.dp))
                SkeletonBox(modifier = Modifier.width(70.dp).height(36.dp), shape = RoundedCornerShape(18.dp))
            }
        }

        // Large Image Frame
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            shape = RoundedCornerShape(20.dp)
        )

        // Title & Price
        Column {
            SkeletonText(modifier = Modifier.fillMaxWidth(0.65f), height = 28.dp)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonText(modifier = Modifier.width(90.dp), height = 22.dp)
        }

        // Medium & Dimensions Metadata Card
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        )

        // Description Lines
        Column {
            SkeletonText(modifier = Modifier.width(100.dp), height = 18.dp)
            Spacer(modifier = Modifier.height(8.dp))
            SkeletonText(modifier = Modifier.fillMaxWidth(0.9f), height = 14.dp)
            Spacer(modifier = Modifier.height(4.dp))
            SkeletonText(modifier = Modifier.fillMaxWidth(0.7f), height = 14.dp)
        }
    }
}
