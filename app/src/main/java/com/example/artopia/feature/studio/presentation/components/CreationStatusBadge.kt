package com.example.artopia.feature.studio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.feature.studio.domain.model.CreationStatus

@Composable
fun CreationStatusBadge(
    status: CreationStatus,
    modifier: Modifier = Modifier
) {
    val statusBg = when (status) {
        CreationStatus.PUBLISHED -> Color(0xFF4CAF50).copy(alpha = 0.2f)
        CreationStatus.SOLD -> Color(0xFF8D6E63).copy(alpha = 0.25f)
        CreationStatus.IN_REVIEW -> Color(0xFFFFB300).copy(alpha = 0.2f)
        CreationStatus.REJECTED -> Color(0xFFE53935).copy(alpha = 0.2f)
        CreationStatus.DRAFT -> Color(0xFF9E9E9E).copy(alpha = 0.2f)
    }

    val statusTextCol = when (status) {
        CreationStatus.PUBLISHED -> Color(0xFF4CAF50)
        CreationStatus.SOLD -> Color(0xFFFFB300)
        CreationStatus.IN_REVIEW -> Color(0xFFFFB300)
        CreationStatus.REJECTED -> Color(0xFFE53935)
        CreationStatus.DRAFT -> Color(0xFFB0BEC5)
    }

    val statusText = when (status) {
        CreationStatus.PUBLISHED -> stringResource(id = R.string.status_published)
        CreationStatus.SOLD -> stringResource(id = R.string.status_sold)
        CreationStatus.IN_REVIEW -> stringResource(id = R.string.status_in_review)
        CreationStatus.REJECTED -> "Rejected"
        CreationStatus.DRAFT -> stringResource(id = R.string.status_draft)
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(statusBg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "• $statusText",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = statusTextCol
        )
    }
}
