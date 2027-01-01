package com.example.artopia.feature.studio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.ui.theme.artopiaClickable
import com.example.artopia.ui.theme.artopiaColors

@Composable
fun StudioDimensionsInputField(
    width: String,
    onWidthChanged: (String) -> Unit,
    height: String,
    onHeightChanged: (String) -> Unit,
    unit: String,
    onUnitChanged: (String) -> Unit,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Dimensions (Width × Height)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Width Input
            OutlinedTextField(
                value = width,
                onValueChange = onWidthChanged,
                placeholder = { Text("Width") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = errorMessage != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = customColors.brandGold,
                    unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.4f),
                    focusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface
                ),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "×",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurfaceVariant
            )

            // Height Input
            OutlinedTextField(
                value = height,
                onValueChange = onHeightChanged,
                placeholder = { Text("Height") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = errorMessage != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = customColors.brandGold,
                    unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.4f),
                    focusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface
                ),
                shape = RoundedCornerShape(14.dp)
            )

            // Unit Selector Toggle (cm / inches)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                UnitChip(
                    text = "cm",
                    isSelected = unit.equals("cm", ignoreCase = true),
                    onClick = { onUnitChanged("cm") }
                )
                UnitChip(
                    text = "in",
                    isSelected = unit.equals("inches", ignoreCase = true) || unit.equals("in", ignoreCase = true),
                    onClick = { onUnitChanged("inches") }
                )
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color(0xFFE53935),
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun UnitChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

    val bg = if (isSelected) customColors.brandGold else Color.Transparent
    val textColor = if (isSelected) Color(0xFF14100C) else colorScheme.onSurface

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .artopiaClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}
