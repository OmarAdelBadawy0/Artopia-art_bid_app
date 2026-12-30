package com.example.artopia.feature.home.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R

@Composable
fun HomeHeroSection(
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Text(
        text = stringResource(id = R.string.find_your_next_masterpiece),
        fontSize = 36.sp,
        lineHeight = 44.sp,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        color = colorScheme.onBackground,
        modifier = modifier.padding(horizontal = 24.dp)
    )
}
