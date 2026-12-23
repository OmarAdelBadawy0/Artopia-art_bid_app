package com.example.artopia.feature.auth

import com.example.artopia.feature.auth.domain.usecase.SignInUseCase
import com.example.artopia.feature.auth.domain.usecase.SignUpUseCase
import com.example.artopia.feature.auth.domain.usecase.ValidateEmailUseCase
import com.example.artopia.feature.auth.domain.usecase.ValidateFullNameUseCase
import com.example.artopia.feature.auth.domain.usecase.ValidatePasswordUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthViewModelTest {

    private lateinit var validateEmailUseCase: ValidateEmailUseCase
    private lateinit var validatePasswordUseCase: ValidatePasswordUseCase
    private lateinit var validateFullNameUseCase: ValidateFullNameUseCase

    @Before
    fun setUp() {
        validateEmailUseCase = ValidateEmailUseCase()
        validatePasswordUseCase = ValidatePasswordUseCase()
        validateFullNameUseCase = ValidateFullNameUseCase()
    }

    @Test
    fun `validateEmail returns error when email is empty`() {
        val result = validateEmailUseCase("")
        assertEquals("Email or username is required", result)
    }

    @Test
    fun `validateEmail returns null for valid input`() {
        val result = validateEmailUseCase("user@example.com")
        assertNull(result)
    }

    @Test
    fun `validatePassword returns error when short`() {
        val result = validatePasswordUseCase("123")
        assertEquals("Password must be at least 6 characters", result)
    }

    @Test
    fun `validatePassword returns null for valid password`() {
        val result = validatePasswordUseCase("secret123")
        assertNull(result)
    }

    @Test
    fun `validateFullName returns error when blank`() {
        val result = validateFullNameUseCase(" ")
        assertEquals("Full name is required", result)
    }
}
