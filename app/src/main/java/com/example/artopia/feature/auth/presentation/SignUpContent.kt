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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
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
fun SignUpContent(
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
        Spacer(modifier = Modifier.height(24.dp))

        // Top Brand Header
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(52.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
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
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = R.string.brand_name),
            fontSize = 30.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = titleColor
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = stringResource(id = R.string.brand_tagline_everyone),
            fontSize = 13.sp,
            color = taglineColor
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Headline & Subtitle
        Text(
            text = stringResource(id = R.string.create_your_account),
            fontSize = 26.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Medium,
            color = titleColor
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(id = R.string.join_community),
            fontSize = 14.sp,
            color = subtitleColor,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Form Fields
        AuthTextField(
            value = uiState.signUpFullName,
            onValueChange = { onIntent(AuthIntent.OnSignUpFullNameChanged(it)) },
            hint = stringResource(id = R.string.full_name_hint),
            leadingIcon = Icons.Outlined.Person,
            error = uiState.signUpFullNameError
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            value = uiState.signUpEmail,
            onValueChange = { onIntent(AuthIntent.OnSignUpEmailChanged(it)) },
            hint = stringResource(id = R.string.email_address_hint),
            leadingIcon = Icons.Outlined.Mail,
            error = uiState.signUpEmailError
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            value = uiState.signUpPassword,
            onValueChange = { onIntent(AuthIntent.OnSignUpPasswordChanged(it)) },
            hint = stringResource(id = R.string.password_hint),
            leadingIcon = Icons.Outlined.Lock,
            error = uiState.signUpPasswordError,
            isPassword = true,
            isPasswordVisible = uiState.isSignUpPasswordVisible,
            onTogglePasswordVisibility = { onIntent(AuthIntent.OnToggleSignUpPasswordVisibility) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            value = uiState.signUpConfirmPassword,
            onValueChange = { onIntent(AuthIntent.OnSignUpConfirmPasswordChanged(it)) },
            hint = stringResource(id = R.string.confirm_password_hint),
            leadingIcon = Icons.Outlined.Lock,
            error = uiState.signUpConfirmPasswordError,
            isPassword = true,
            isPasswordVisible = uiState.isSignUpConfirmPasswordVisible,
            onTogglePasswordVisibility = { onIntent(AuthIntent.OnToggleSignUpConfirmPasswordVisibility) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Terms of Service Checkbox Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val checkboxBorder = if (uiState.termsError != null) Color(0xFFE53935) else if (uiState.termsAccepted) customColors.brandGoldDark else Color(0xFFB8A996)
            val checkboxBg = if (uiState.termsAccepted) customColors.brandGoldDark else Color.Transparent

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(checkboxBg)
                    .border(1.5.dp, checkboxBorder, CircleShape)
                    .clickable { onIntent(AuthIntent.OnTermsAcceptedChanged(!uiState.termsAccepted)) },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.termsAccepted) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = stringResource(id = R.string.i_agree_to) + stringResource(id = R.string.terms_of_service),
                    fontSize = 13.sp,
                    color = customColors.brandGoldDark,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = stringResource(id = R.string.and_text) + stringResource(id = R.string.privacy_policy),
                    fontSize = 13.sp,
                    color = customColors.brandGoldDark,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (uiState.termsError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.termsError,
                color = Color(0xFFE53935),
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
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

        Spacer(modifier = Modifier.height(18.dp))

        // Primary Action Button (Create Account ->)
        val buttonBackground = Color(0xFF28231E)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(27.dp))
                .clip(RoundedCornerShape(27.dp))
                .background(buttonBackground)
                .clickable(enabled = !uiState.isLoading) { onIntent(AuthIntent.OnSignUpSubmit) },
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
                        text = stringResource(id = R.string.create_account_button),
                        fontSize = 16.sp,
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

        Spacer(modifier = Modifier.height(18.dp))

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
                text = stringResource(id = R.string.or_sign_up_with),
                fontSize = 12.sp,
                color = Color(0xFF6E6356),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFD3C6B5)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Social Buttons
        SocialAuthButtonsRow(
            onGoogleClick = { onIntent(AuthIntent.OnGoogleAuthClicked) },
            onInstagramClick = { onIntent(AuthIntent.OnInstagramAuthClicked) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom link: Already have an account? Sign In
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.already_have_account) + " ",
                fontSize = 14.sp,
                color = subtitleColor
            )
            Text(
                text = stringResource(id = R.string.sign_in_link),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = customColors.brandGoldDark,
                modifier = Modifier.clickable { onIntent(AuthIntent.OnSwitchAuthMode(AuthMode.SIGN_IN)) }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
