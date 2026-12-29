package com.example.artopia.feature.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.feature.auth.contract.AuthIntent
import com.example.artopia.feature.auth.contract.AuthMode
import com.example.artopia.feature.auth.contract.AuthUiState
import com.example.artopia.feature.auth.presentation.components.AuthTextField
import com.example.artopia.feature.auth.presentation.components.SocialAuthButtonsRow
import com.example.artopia.ui.theme.artopiaColors

@Composable
fun SignInContent(
    uiState: AuthUiState,
    onIntent: (AuthIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = MaterialTheme.artopiaColors

    // High contrast warm dark text colors optimized for light background image
    val titleColor = Color(0xFF1C1713)
    val subtitleColor = Color(0xFF4A4137)
    val taglineColor = Color(0xFF5E5448)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Top Brand Header
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                customColors.brandGold.copy(alpha = 0.35f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = stringResource(id = R.string.brand_logo_desc),
                tint = customColors.brandGold,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(id = R.string.brand_name),
            fontSize = 32.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = titleColor
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(id = R.string.brand_tagline_everyone),
            fontSize = 14.sp,
            color = taglineColor
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Headline & Subtitle
        Text(
            text = stringResource(id = R.string.welcome_back),
            fontSize = 28.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Medium,
            color = titleColor
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(id = R.string.sign_in_subtitle),
            fontSize = 14.sp,
            color = subtitleColor,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Text Fields
        AuthTextField(
            value = uiState.signInEmail,
            onValueChange = { onIntent(AuthIntent.OnSignInEmailChanged(it)) },
            hint = stringResource(id = R.string.email_or_username_hint),
            leadingIcon = Icons.Outlined.Mail,
            error = uiState.signInEmailError
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthTextField(
            value = uiState.signInPassword,
            onValueChange = { onIntent(AuthIntent.OnSignInPasswordChanged(it)) },
            hint = stringResource(id = R.string.password_hint),
            leadingIcon = Icons.Outlined.Lock,
            error = uiState.signInPasswordError,
            isPassword = true,
            isPasswordVisible = uiState.isSignInPasswordVisible,
            onTogglePasswordVisibility = { onIntent(AuthIntent.OnToggleSignInPasswordVisibility) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Forgot Password
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = stringResource(id = R.string.forgot_password),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = customColors.brandGoldDark,
                modifier = Modifier
                    .clickable { onIntent(AuthIntent.OnForgotPasswordClicked) }
                    .padding(vertical = 4.dp)
            )
        }

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE53935).copy(alpha = 0.12f))
                    .border(1.dp, Color(0xFFE53935).copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.errorMessage,
                    color = Color(0xFFE53935),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Primary Action Button (Sign In ->)
        val buttonBackground = Color(0xFF28231E)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(buttonBackground)
                .clickable(enabled = !uiState.isLoading) { onIntent(AuthIntent.OnSignInSubmit) },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.sign_in_button),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFD3C6B5)
            )
            Text(
                text = stringResource(id = R.string.or_continue_with),
                fontSize = 13.sp,
                color = Color(0xFF6E6356),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFD3C6B5)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Social Buttons
        SocialAuthButtonsRow(
            onGoogleClick = { onIntent(AuthIntent.OnGoogleAuthClicked) },
            onInstagramClick = { onIntent(AuthIntent.OnInstagramAuthClicked) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom link: Don't have an account? Sign Up
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.dont_have_account) + " ",
                fontSize = 14.sp,
                color = subtitleColor
            )
            Text(
                text = stringResource(id = R.string.sign_up_link),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = customColors.brandGoldDark,
                modifier = Modifier.clickable { onIntent(AuthIntent.OnSwitchAuthMode(AuthMode.SIGN_UP)) }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
